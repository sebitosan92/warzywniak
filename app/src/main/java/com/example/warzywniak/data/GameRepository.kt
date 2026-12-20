package com.example.warzywniak.data

import android.content.Context
import android.content.SharedPreferences
import com.example.warzywniak.domain.GameEngine
import com.example.warzywniak.model.TownState
import com.example.warzywniak.model.Batch
import com.example.warzywniak.model.Production
import com.example.warzywniak.model.Machine
import com.example.warzywniak.model.Recipe
import com.example.warzywniak.domain.Crop
import com.example.warzywniak.model.AppSettings
import com.example.warzywniak.model.BoardSaveState
import com.example.warzywniak.model.CozyProfileState
import com.example.warzywniak.model.OrderRequirement
import com.example.warzywniak.model.OrderState
import com.example.warzywniak.model.ShopUpgrades
import com.example.warzywniak.model.ThemeConfig
import com.example.warzywniak.model.TileObstacle
import com.example.warzywniak.model.TileState
import com.example.warzywniak.model.TileTreasure
import com.example.warzywniak.model.TutorialStep
import com.example.warzywniak.update.GitHubUpdater
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.sqrt

class GameRepository(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    // A backup never changes the update source or imports arbitrary preference keys.
    fun exportGame(): String {
        val content = JSONObject().apply {
            put("theme", loadActiveThemeId())
            put("tutorial", isTutorialCompleted())
            put("wallet", serializeSharedWallet(loadOrMigrateSharedWallet()))
            put("profile", serializeProfile(loadCozyProfile()))
            for (theme in ThemeCatalog.allThemes) {
                val key = boardKey(theme.id)
                val raw = prefs.getString(key, null) ?: continue
                val board = parseBoardState(raw, theme)
                    ?: prefs.getString(backupKey(key), null)?.let { parseBoardState(it, theme) }
                put(key, serializeBoardState(requireNotNull(board)))
            }
        }.toString()
        return JSONObject().put("format", "warzywniak-1").put("data", content)
            .put("sha256", checksum(content)).toString()
    }

    private fun checksum(data: String) = java.security.MessageDigest.getInstance("SHA-256")
        .digest(data.toByteArray()).joinToString("") { "%02x".format(it) }

    fun importGame(raw: String) {
        val envelope = JSONObject(raw)
        require(envelope.getString("format") == "warzywniak-1")
        val content = envelope.getString("data")
        require(checksum(content) == envelope.getString("sha256"))
        val data = JSONObject(content)
        val active = data.getString("theme")
        require(ThemeCatalog.allThemes.any { it.id == active })
        require(data.has(boardKey(active)))
        val wallet = requireNotNull(parseSharedWallet(data.getString("wallet")))
        val profile = requireNotNull(parseCozyProfile(data.getString("profile")))
        val editor = prefs.edit()
            .putString(KEY_ACTIVE_THEME, active)
            .putBoolean(KEY_TUTORIAL_COMPLETED, data.getBoolean("tutorial"))
        fun replace(key: String, value: String?) {
            editor.putString(key, value).remove(backupKey(key))
        }
        replace(KEY_SHARED_WALLET, serializeSharedWallet(wallet))
        replace(KEY_COZY_PROFILE, serializeProfile(profile))
        for (theme in ThemeCatalog.allThemes) {
            val key = boardKey(theme.id)
            val board = if (data.has(key)) {
                val state = requireNotNull(parseBoardState(data.getString(key), theme))
                require(state.boardSize == GameEngine.boardSizeForStage(state.stageIndex))
                require(state.orders.size == 2 && state.stageTarget > 0)
                serializeBoardState(state)
            } else null
            replace(key, board)
        }
        // Only publish after validating the entire set of worlds.
        editor.apply()
    }

    fun loadActiveThemeId(): String =
        prefs.getString(KEY_ACTIVE_THEME, ThemeCatalog.WARZYWNIAK_ID)
            ?: ThemeCatalog.WARZYWNIAK_ID

    fun saveActiveThemeId(themeId: String) {
        prefs.edit().putString(KEY_ACTIVE_THEME, themeId).apply()
    }

    fun loadSettings(): AppSettings = AppSettings(
        soundEnabled = prefs.getBoolean(KEY_SOUND_ENABLED, true),
        vibrationEnabled = prefs.getBoolean(KEY_VIBRATION_ENABLED, true),
        zen = prefs.getBoolean("zen", false),
        hints = prefs.getBoolean("hints", true),
        lighting = prefs.getString("lighting", "auto") ?: "auto",
        musicVolume = prefs.getInt("musicVolume", 0).coerceIn(0, 100)
    )

    fun saveSettings(settings: AppSettings) {
        prefs.edit()
            .putBoolean("zen", settings.zen)
            .putBoolean("hints", settings.hints)
            .putString("lighting", settings.lighting)
            .putInt("musicVolume", settings.musicVolume)
            .putBoolean(KEY_SOUND_ENABLED, settings.soundEnabled)
            .putBoolean(KEY_VIBRATION_ENABLED, settings.vibrationEnabled)
            .apply()
    }

    fun isTutorialCompleted(): Boolean =
        prefs.getBoolean(KEY_TUTORIAL_COMPLETED, false)

    fun markTutorialCompleted() {
        prefs.edit().putBoolean(KEY_TUTORIAL_COMPLETED, true).apply()
    }

    fun loadGitHubRepo(): String =
        prefs.getString(KEY_GITHUB_REPO, GitHubUpdater.DEFAULT_GITHUB_REPO)
            ?.takeIf { it.isNotBlank() }
            ?: GitHubUpdater.DEFAULT_GITHUB_REPO

    fun saveGitHubRepo(slug: String) {
        val clean = slug.trim().ifBlank { GitHubUpdater.DEFAULT_GITHUB_REPO }
        prefs.edit().putString(KEY_GITHUB_REPO, clean).apply()
    }

    fun loadOrCreateBoardState(theme: ThemeConfig): BoardSaveState {
        val primaryRaw = prefs.getString(boardKey(theme.id), null)
        val parsed = primaryRaw?.let { parseBoardState(it, theme) }
            ?: prefs.getString(backupKey(boardKey(theme.id)), null)?.let { parseBoardState(it, theme) }

        val wallet = loadOrMigrateSharedWallet()
        if (parsed != null) {
            return applySharedWallet(parsed, wallet)
        }
        val initial = applySharedWallet(
            GameEngine.createInitialBoardState(
                theme = theme,
                tutorialAlreadyDone = isTutorialCompleted()
            ),
            wallet
        )
        saveBoardState(initial)
        return initial
    }

    fun resetBoardState(theme: ThemeConfig): BoardSaveState {
        val wallet = loadOrMigrateSharedWallet()
        val fresh = applySharedWallet(
            GameEngine.createInitialBoardState(
                theme = theme,
                tutorialAlreadyDone = isTutorialCompleted()
            ),
            wallet
        )
        saveBoardState(fresh)
        return fresh
    }

    fun saveBoardState(state: BoardSaveState, profile: CozyProfileState? = null) {
        val key = boardKey(state.themeId)
        val prevRaw = prefs.getString(key, null)
        val json = serializeBoardState(state)
        val wallet = extractSharedWallet(state)
        val walletJson = serializeSharedWallet(wallet)
        val prevWalletRaw = prefs.getString(KEY_SHARED_WALLET, null)

        val editor = prefs.edit()
        if (!prevRaw.isNullOrBlank() && prevRaw != json && isValidJsonObject(prevRaw)) {
            editor.putString(backupKey(key), prevRaw)
        }
        if (!prevWalletRaw.isNullOrBlank() && prevWalletRaw != walletJson && isValidJsonObject(prevWalletRaw)) {
            editor.putString(backupKey(KEY_SHARED_WALLET), prevWalletRaw)
        }
        if (profile != null) writeProfile(editor,profile)
        editor.putString(key, json)
            .putString(KEY_SHARED_WALLET, walletJson)
            .apply()
    }

    fun isThemeFinalCompleted(themeId: String): Boolean {
        val raw = prefs.getString(boardKey(themeId), null) ?: return false
        return try {
            JSONObject(raw).optBoolean("finalOrderCompleted", false)
        } catch (_: Exception) {
            false
        }
    }

    fun loadAllHighestDiscovered(): Map<String, Int> =
        ThemeCatalog.allThemes.associate { theme ->
            val raw = prefs.getString(boardKey(theme.id), null)
            val level = if (raw != null) {
                try {
                    JSONObject(raw).optInt("highestDiscoveredLevel", 1).coerceIn(1, theme.maxLevel)
                } catch (_: Exception) {
                    1
                }
            } else {
                1
            }
            theme.id to level
        }

    fun loadCozyProfile(): CozyProfileState {
        val primaryRaw = prefs.getString(KEY_COZY_PROFILE, null)
        val raw = primaryRaw?.takeIf { isValidJsonObject(it) }
            ?: prefs.getString(backupKey(KEY_COZY_PROFILE), null)
            ?: return CozyProfileState()
        return parseCozyProfile(raw) ?: CozyProfileState()
    }

    private fun parseProduction(json: JSONObject?): Production {
        if (json == null) return Production()
        val owned = Machine.entries.filter { it.cost>0 && json.optBoolean(it.name,false) }.toSet()
        val jobs = mutableMapOf<Machine,Batch>()
        val now = System.currentTimeMillis()
        for (recipe in Recipe.entries) {
            val finish = json.optLong(recipe.name,0)
            if (finish>0 && (recipe.machine.cost==0 || recipe.machine in owned)) {
                jobs[recipe.machine] = Batch(recipe,minOf(finish,now+recipe.duration))
            }
        }
        return Production(owned,jobs,json.optInt("deliveries").coerceAtLeast(0))
    }

    private fun parseTown(json: JSONObject?): TownState {
        if (json == null) return TownState()
        val town = TownState(production=parseProduction(json.optJSONObject("production")),
            warehouse=json.optInt("warehouse").coerceIn(0,3),
            greenhouse=json.optInt("greenhouse").coerceIn(0,3),
            workshop=json.optInt("workshop").coerceIn(0,3))
        val stock = buildMap {
            for (theme in ThemeCatalog.allThemes) {
                val row = json.optJSONObject("stock")?.optJSONArray(theme.id) ?: continue
                val levels = List(minOf(row.length(),town.capacity)) { row.optInt(it) }
                    .filter { it in 1..theme.maxLevel || it == GameEngine.WILD_CARD_LEVEL }
                if (levels.isNotEmpty()) put(theme.id,levels)
            }
        }
        val crop = json.optInt("crop")
        val quantity = json.optInt("quantity")
        val ready = json.optLong("readyAt")
        val recipe = Crop.entries.firstOrNull { it.level==crop }
        return if (quantity in 1..town.greenhouse && recipe != null && ready>0)
            town.copy(stock=stock,crop=crop,quantity=quantity,
                readyAt=minOf(ready,System.currentTimeMillis()+recipe.minutes*60000L))
        else town.copy(stock=stock)
    }

    private fun parseCozyProfile(raw: String): CozyProfileState? {
        return try {
            val obj = JSONObject(raw)
            CozyProfileState(
                town = parseTown(obj.optJSONObject("town")),
                ownedDecorations = parseStringSet(obj.optJSONArray("ownedDecorations")),
                cafeRemaining = obj.optInt("cafeRemaining",0).coerceIn(0,CafeEvening.duration),
                cafeEvenings = obj.optInt("cafeEvenings",0).coerceAtLeast(0),
                cafePhotos = parseStringSet(obj.optJSONArray("cafePhotos")).filter { key ->
                    key.length == 4 && key.all { it in '0'..'2' }
                }.toSet(),
                activeDecorations = parseStringSet(obj.optJSONArray("activeDecorations")),
                unlockedAchievements = parseStringSet(obj.optJSONArray("unlockedAchievements")),
                claimedAchievements = parseStringSet(obj.optJSONArray("claimedAchievements")),
                customLoveNote = obj.optString("customLoveNote", ""),
                totalLadybugsCaught = obj.optInt("totalLadybugsCaught", 0).coerceAtLeast(0),
                totalBubblesPopped = obj.optInt("totalBubblesPopped", 0).coerceAtLeast(0),
                totalTreasuresDug = obj.optInt("totalTreasuresDug", 0).coerceAtLeast(0),
                totalLoveNotesRead = obj.optInt("totalLoveNotesRead", 0).coerceAtLeast(0),
                highestComboEver = obj.optInt("highestComboEver", 0).coerceAtLeast(0),
                unlockedLoveNotes = parseStringList(obj.optJSONArray("unlockedLoveNotes")),
                customLoveNotes = parseStringList(obj.optJSONArray("customLoveNotes"))
            )
        } catch (_: Exception) {
            null
        }
    }

    private fun serializeProfile(profile: CozyProfileState) =
        JSONObject().apply {
            put("schemaVersion", SCHEMA_VERSION)
            put("town", JSONObject().apply {
                val town = profile.town
                put("production",JSONObject().apply {
                    put("deliveries",town.production.deliveries)
                    town.production.owned.forEach { put(it.name,true) }
                    town.production.jobs.values.forEach { put(it.recipe.name,it.finish) }
                })
                put("warehouse",town.warehouse)
                put("greenhouse",town.greenhouse)
                put("workshop",town.workshop)
                put("crop",town.crop)
                put("quantity",town.quantity)
                put("readyAt",town.readyAt)
                put("stock",JSONObject().apply {
                    town.stock.forEach { (id,levels) -> put(id,JSONArray(levels)) }
                })
            })
            put("ownedDecorations", JSONArray(profile.ownedDecorations.toList()))
            put("cafeRemaining",profile.cafeRemaining)
            put("cafeEvenings",profile.cafeEvenings)
            put("cafePhotos",JSONArray(profile.cafePhotos.toList()))
            put("activeDecorations", JSONArray(profile.activeDecorations.toList()))
            put("unlockedAchievements", JSONArray(profile.unlockedAchievements.toList()))
            put("claimedAchievements", JSONArray(profile.claimedAchievements.toList()))
            put("customLoveNote", profile.customLoveNote)
            put("totalLadybugsCaught", profile.totalLadybugsCaught)
            put("totalBubblesPopped", profile.totalBubblesPopped)
            put("totalTreasuresDug", profile.totalTreasuresDug)
            put("totalLoveNotesRead", profile.totalLoveNotesRead)
            put("highestComboEver", profile.highestComboEver)
            put("unlockedLoveNotes", JSONArray(profile.unlockedLoveNotes))
            put("customLoveNotes", JSONArray(profile.customLoveNotes))
        }.toString()

    fun saveCozyProfile(profile: CozyProfileState) {
        val editor = prefs.edit()
        writeProfile(editor,profile)
        editor.apply()
    }

    private fun writeProfile(editor: android.content.SharedPreferences.Editor, profile: CozyProfileState) {
        val prevRaw = prefs.getString(KEY_COZY_PROFILE, null)
        val json = serializeProfile(profile)
        if (!prevRaw.isNullOrBlank() && prevRaw != json && isValidJsonObject(prevRaw)) {
            editor.putString(backupKey(KEY_COZY_PROFILE), prevRaw)
        }
        editor.putString(KEY_COZY_PROFILE, json)
    }

    private fun parseStringSet(arr: JSONArray?): Set<String> {
        if (arr == null) return emptySet()
        val result = LinkedHashSet<String>(arr.length())
        for (i in 0 until arr.length()) {
            val value = arr.optString(i, "")
            if (value.isNotBlank()) result.add(value)
        }
        return result
    }

    private fun parseStringList(arr: JSONArray?): List<String> {
        if (arr == null) return emptyList()
        val result = ArrayList<String>(arr.length())
        for (i in 0 until arr.length()) {
            val value = arr.optString(i, "")
            if (value.isNotBlank()) result.add(value)
        }
        return result
    }

    private fun isValidJsonObject(raw: String): Boolean = try {
        JSONObject(raw)
        true
    } catch (_: Exception) {
        false
    }

    private fun serializeBoardState(state: BoardSaveState): String {
        val gridArr = JSONArray()
        state.grid.forEach { level ->
            gridArr.put(level ?: JSONObject.NULL)
        }
        val tileStatesArr = JSONArray()
        state.tileStates.forEach { tileState ->
            tileStatesArr.put(tileState.name)
        }
        val tileTreasuresArr = JSONArray()
        for (idx in 0 until state.cellCount) {
            val treasure = state.tileTreasures.getOrElse(idx) { TileTreasure.NONE }
            tileTreasuresArr.put(treasure.name)
        }
        val tileObstaclesArr = JSONArray()
        for (idx in 0 until state.cellCount) {
            val obstacle = state.tileObstacles.getOrElse(idx) { TileObstacle.NONE }
            tileObstaclesArr.put(obstacle.name)
        }
        val backpackArr = JSONArray()
        state.backpack.forEach { level ->
            backpackArr.put(level)
        }
        val ordersArr = JSONArray()
        state.orders.forEach { order ->
            val extraReqsArr = JSONArray()
            order.extraRequirements.forEach { req ->
                extraReqsArr.put(
                    JSONObject().apply {
                        put("targetLevel", req.targetLevel)
                        put("requiredCount", req.requiredCount)
                    }
                )
            }
            ordersArr.put(
                JSONObject().apply {
                    put("targetLevel", order.targetLevel)
                    put("requiredCount", order.requiredCount)
                    put("isFinalOrder", order.isFinalOrder)
                    put("isTutorialOrder", order.isTutorialOrder)
                    put("isSpecialOrder", order.isSpecialOrder)
                    put("customerId", order.customerId)
                    put("customerQuote", order.customerQuote)
                    put("isLoveOrder", order.isLoveOrder)
                    put("extraRequirements", extraReqsArr)
                    put("gemReward", order.gemReward)
                }
            )
        }
        val upgradesObj = JSONObject().apply {
            put("backpackLevel", state.shopUpgrades.backpackLevel)
            put("basketLevel", state.shopUpgrades.basketLevel)
            put("pricingLevel", state.shopUpgrades.pricingLevel)
            put("luckyMergeLevel", state.shopUpgrades.luckyMergeLevel)
        }
        val stageStarsObj = JSONObject().apply {
            state.stageStars.forEach { (stageNum, stars) ->
                put(stageNum.toString(), stars.coerceIn(1, 3))
            }
        }
        return JSONObject().apply {
            put("schemaVersion", SCHEMA_VERSION)
            put("themeId", state.themeId)
            put("boardSize", state.boardSize)
            put("grid", gridArr)
            put("tileStates", tileStatesArr)
            put("tileTreasures", tileTreasuresArr)
            put("tileObstacles", tileObstaclesArr)
            put("highestDiscoveredLevel", state.highestDiscoveredLevel)
            put("orders", ordersArr)
            put("completedOrdersCount", state.completedOrdersCount)
            put("finalOrderCompleted", state.finalOrderCompleted)
            put("tutorialStep", state.tutorialStep.name)
            put("backpack", backpackArr)
            put("coins", state.coins)
            put("gems", state.gems)
            put("energy", state.energy)
            put("maxEnergy", state.maxEnergy)
            put("lastEnergyTimestampMs", state.lastEnergyTimestampMs)
            put("stageIndex", state.stageIndex)
            put("stageProgress", state.stageProgress)
            put("stageTarget", state.stageTarget)
            put("stageMovesUsed", state.stageMovesUsed)
            put("stageParMoves", state.stageParMoves)
            put("totalStarsEarned", state.totalStarsEarned)
            put("lastStageStars", state.lastStageStars)
            put("spawnMultiplier", state.spawnMultiplier)
            put("x3SpawnsLeft", state.x3SpawnsLeft)
            put("shovelBoosterCount", state.shovelBoosterCount)
            put("wateringBoosterCount", state.wateringBoosterCount)
            put("fertilizerBoosterCount", state.fertilizerBoosterCount)
            put("freeWheelSpins", state.freeWheelSpins)
            put("dailyHarvestProgress", state.dailyHarvestProgress)
            put("dailyHarvestTarget", state.dailyHarvestTarget)
            put("dailyEpochDay", state.dailyEpochDay)
            put("shopUpgrades", upgradesObj)
            put("totalMerges", state.totalMerges)
            put("mergeCounts", JSONObject(state.mergeCounts.mapKeys { it.key.toString() }))
            put("ladybugIndex", state.ladybugIndex ?: JSONObject.NULL)
            put("ladybugMovesLeft", state.ladybugMovesLeft)
            put("bubbleIndex", state.bubbleIndex ?: JSONObject.NULL)
            put("bubbleLevel", state.bubbleLevel)
            put("bubbleMovesLeft", state.bubbleMovesLeft)
            put("stageStars", stageStarsObj)
        }.toString()
    }

    private fun parseGridItem(rawLevel: Int, maxLevel: Int): Int =
        if (rawLevel == GameEngine.WILD_CARD_LEVEL) {
            GameEngine.WILD_CARD_LEVEL
        } else {
            rawLevel.coerceIn(1, maxLevel)
        }

    private fun parseOrder(obj: JSONObject, maxLevel: Int): OrderState {
        val customerId = obj.optString("customerId", "cust_grandma").ifBlank { "cust_grandma" }
        val extraReqsArr = obj.optJSONArray("extraRequirements")
        val extraRequirements = if (extraReqsArr != null) {
            buildList {
                for (i in 0 until extraReqsArr.length()) {
                    val reqObj = extraReqsArr.optJSONObject(i) ?: continue
                    val lvl = reqObj.optInt("targetLevel", 0)
                    val cnt = reqObj.optInt("requiredCount", 1)
                    if (lvl in 1..maxLevel) {
                        add(OrderRequirement(targetLevel = lvl, requiredCount = cnt.coerceAtLeast(1)))
                    }
                }
            }
        } else {
            emptyList()
        }
        return OrderState(
            targetLevel = obj.getInt("targetLevel").coerceIn(1, maxLevel),
            requiredCount = obj.getInt("requiredCount").coerceAtLeast(1),
            isFinalOrder = obj.optBoolean("isFinalOrder", false),
            isTutorialOrder = obj.optBoolean("isTutorialOrder", false),
            isSpecialOrder = obj.optBoolean("isSpecialOrder", false),
            customerId = customerId,
            customerQuote = obj.optString("customerQuote", ""),
            isLoveOrder = obj.optBoolean("isLoveOrder", false),
            extraRequirements = extraRequirements,
            gemReward = obj.optInt("gemReward", 0).coerceAtLeast(0)
        )
    }

    private fun parseBoardState(raw: String, theme: ThemeConfig): BoardSaveState? {
        return try {
            val obj = JSONObject(raw)
            val gridArr = obj.getJSONArray("grid")
            val inferredSize = sqrt(gridArr.length().toDouble()).toInt()
            if (inferredSize < 1 || inferredSize * inferredSize != gridArr.length()) {
                return null
            }
            val boardSize = obj.optInt("boardSize", inferredSize)
            if (boardSize != inferredSize) {
                return null
            }
            val cellCount = boardSize * boardSize

            val parsedGrid = MutableList(cellCount) { idx ->
                if (gridArr.isNull(idx)) null else parseGridItem(gridArr.getInt(idx), theme.maxLevel)
            }

            val tileStates: List<TileState> = when {
                obj.has("tileStates") -> {
                    val statesArr = obj.getJSONArray("tileStates")
                    if (statesArr.length() != cellCount) return null
                    List(cellCount) { idx ->
                        runCatching { TileState.valueOf(statesArr.getString(idx)) }
                            .getOrDefault(TileState.COVERED)
                    }
                }
                obj.has("unlocked") -> {
                    // Graceful migration from legacy boolean unlocked array
                    val unlockedArr = obj.getJSONArray("unlocked")
                    if (unlockedArr.length() != cellCount) return null
                    val openFlags = List(cellCount) { idx -> unlockedArr.getBoolean(idx) }
                    List(cellCount) { idx ->
                        if (openFlags[idx]) {
                            TileState.OPEN
                        } else {
                            val r = GameEngine.rowOf(idx, boardSize)
                            val c = GameEngine.colOf(idx, boardSize)
                            val adjOpen = listOfNotNull(
                                if (r > 0) GameEngine.indexOf(r - 1, c, boardSize) else null,
                                if (r < boardSize - 1) GameEngine.indexOf(r + 1, c, boardSize) else null,
                                if (c > 0) GameEngine.indexOf(r, c - 1, boardSize) else null,
                                if (c < boardSize - 1) GameEngine.indexOf(r, c + 1, boardSize) else null
                            ).any { openFlags[it] }
                            if (parsedGrid[idx] == null) {
                                parsedGrid[idx] = if ((r + c) % 2 == 0) 1 else 2
                            }
                            if (adjOpen) TileState.SEMI_LOCKED else TileState.COVERED
                        }
                    }
                }
                else -> return null
            }

            val tileTreasures: List<TileTreasure> = if (obj.has("tileTreasures")) {
                val treasuresArr = obj.getJSONArray("tileTreasures")
                if (treasuresArr.length() == cellCount) {
                    List(cellCount) { idx ->
                        runCatching { TileTreasure.valueOf(treasuresArr.getString(idx)) }
                            .getOrDefault(TileTreasure.NONE)
                    }
                } else {
                    List(cellCount) { TileTreasure.NONE }
                }
            } else {
                List(cellCount) { TileTreasure.NONE }
            }

            val tileObstacles: List<TileObstacle> = if (obj.has("tileObstacles")) {
                val obstaclesArr = obj.getJSONArray("tileObstacles")
                if (obstaclesArr.length() == cellCount) {
                    List(cellCount) { idx ->
                        runCatching { TileObstacle.valueOf(obstaclesArr.getString(idx)) }
                            .getOrDefault(TileObstacle.NONE)
                    }
                } else {
                    List(cellCount) { TileObstacle.NONE }
                }
            } else {
                List(cellCount) { TileObstacle.NONE }
            }

            val stageIndex = obj.optInt("stageIndex", 0).coerceIn(0, GameEngine.TOTAL_STAGES - 1)
            val highestDiscovered = obj.optInt("highestDiscoveredLevel", 1).coerceIn(1, theme.maxLevel)
            val completedOrders = obj.optInt("completedOrdersCount", 0).coerceAtLeast(0)
            val finalOrderCompleted = obj.optBoolean("finalOrderCompleted", false)

            val parsedOrders: List<OrderState> = when {
                obj.has("orders") -> {
                    val ordersArr = obj.getJSONArray("orders")
                    val list = (0 until ordersArr.length()).map { idx ->
                        parseOrder(ordersArr.getJSONObject(idx), theme.maxLevel)
                    }.toMutableList()
                    if (list.isEmpty()) return null
                    if (list.size == 1) {
                        val secondOrder = GameEngine.generateNextOrder(
                            grid = parsedGrid,
                            tileStates = tileStates,
                            highestDiscovered = highestDiscovered,
                            completedOrders = completedOrders + 1,
                            finalCompleted = finalOrderCompleted || list[0].isFinalOrder,
                            maxLevel = theme.maxLevel,
                            excludedLevels = setOf(list[0].targetLevel),
                            themeId = theme.id,
                            stageIndex = stageIndex
                        )
                        list.add(secondOrder)
                    }
                    list
                }
                obj.has("currentOrder") -> {
                    val order0 = parseOrder(obj.getJSONObject("currentOrder"), theme.maxLevel)
                    val order1 = GameEngine.generateNextOrder(
                        grid = parsedGrid,
                        tileStates = tileStates,
                        highestDiscovered = highestDiscovered,
                        completedOrders = completedOrders + 1,
                        finalCompleted = finalOrderCompleted || order0.isFinalOrder,
                        maxLevel = theme.maxLevel,
                        excludedLevels = setOf(order0.targetLevel),
                        themeId = theme.id,
                        stageIndex = stageIndex
                    )
                    listOf(order0, order1)
                }
                else -> return null
            }

            val stepName = obj.optString("tutorialStep", TutorialStep.DONE.name)
            val tutorialStep = when (stepName) {
                "DRAG_CARROT" -> TutorialStep.DRAG_MERGE
                "DELIVER_CABBAGE" -> TutorialStep.DELIVER_ORDER
                else -> runCatching { TutorialStep.valueOf(stepName) }.getOrDefault(TutorialStep.DONE)
            }

            val upgradesObj = obj.optJSONObject("shopUpgrades")
            val shopUpgrades = if (upgradesObj != null) {
                ShopUpgrades(
                    backpackLevel = upgradesObj.optInt("backpackLevel", 0)
                        .coerceIn(0, GameEngine.BACKPACK_UPGRADE_COSTS.size),
                    basketLevel = upgradesObj.optInt("basketLevel", 0)
                        .coerceIn(0, GameEngine.BASKET_UPGRADE_COSTS.size),
                    pricingLevel = upgradesObj.optInt("pricingLevel", 0)
                        .coerceIn(0, GameEngine.PRICING_UPGRADE_COSTS.size),
                    luckyMergeLevel = upgradesObj.optInt("luckyMergeLevel", 0)
                        .coerceIn(0, GameEngine.LUCKY_UPGRADE_COSTS.size)
                )
            } else {
                ShopUpgrades()
            }

            val backpackArr = obj.optJSONArray("backpack")
            val backpack = if (backpackArr != null) {
                (0 until minOf(backpackArr.length(), shopUpgrades.backpackCapacity))
                    .map { parseGridItem(backpackArr.getInt(it), theme.maxLevel) }
            } else {
                emptyList()
            }

            val stageTarget = obj.optInt("stageTarget", GameEngine.stageTargetFor(stageIndex))
                .coerceAtLeast(1)
            val spawnMultiplier = if (obj.optInt("spawnMultiplier", 1) == 2) 2 else 1
            val x3SpawnsLeft = obj.optInt("x3SpawnsLeft", 0).coerceAtLeast(0)

            val rawLadybugIndex = if (obj.has("ladybugIndex") && !obj.isNull("ladybugIndex")) {
                obj.optInt("ladybugIndex", -1).takeIf { it in 0 until cellCount }
            } else {
                null
            }
            val rawLadybugMoves = obj.optInt("ladybugMovesLeft", 0).coerceAtLeast(0)
            val ladybugIndex = if (rawLadybugIndex != null &&
                rawLadybugMoves > 0 &&
                tileStates[rawLadybugIndex] == TileState.OPEN &&
                tileObstacles[rawLadybugIndex] == TileObstacle.NONE &&
                parsedGrid[rawLadybugIndex] != null
            ) {
                rawLadybugIndex
            } else {
                null
            }
            val ladybugMovesLeft = if (ladybugIndex != null) rawLadybugMoves else 0

            val rawBubbleIndex = if (obj.has("bubbleIndex") && !obj.isNull("bubbleIndex")) {
                obj.optInt("bubbleIndex", -1).takeIf { it in 0 until cellCount }
            } else {
                null
            }
            val rawBubbleLevel = obj.optInt("bubbleLevel", 0).coerceIn(0, theme.maxLevel)
            val rawBubbleMoves = obj.optInt("bubbleMovesLeft", 0).coerceAtLeast(0)
            val bubbleIndex = if (rawBubbleIndex != null &&
                rawBubbleLevel in 1..theme.maxLevel &&
                rawBubbleMoves > 0 &&
                tileStates[rawBubbleIndex] == TileState.OPEN &&
                tileObstacles[rawBubbleIndex] == TileObstacle.NONE &&
                parsedGrid[rawBubbleIndex] == null &&
                rawBubbleIndex != ladybugIndex
            ) {
                rawBubbleIndex
            } else {
                null
            }
            val bubbleLevel = if (bubbleIndex != null) rawBubbleLevel else 0
            val bubbleMovesLeft = if (bubbleIndex != null) rawBubbleMoves else 0

            val maxEnergy = obj.optInt("maxEnergy", 50).coerceAtLeast(10)
            val energy = obj.optInt("energy", 50).coerceIn(0, maxOf(maxEnergy, 100))

            val stageStarsObj = obj.optJSONObject("stageStars")
            val stageStars: Map<Int, Int> = if (stageStarsObj != null) {
                buildMap {
                    val keys = stageStarsObj.keys()
                    while (keys.hasNext()) {
                        val key = keys.next()
                        val stageNum = key.toIntOrNull()
                        val stars = stageStarsObj.optInt(key, 0)
                        if (stageNum != null && stageNum in 1..GameEngine.TOTAL_STAGES && stars in 1..3) {
                            put(stageNum, stars)
                        }
                    }
                }
            } else {
                emptyMap()
            }

            BoardSaveState(
                themeId = theme.id,
                boardSize = boardSize,
                grid = parsedGrid,
                tileStates = tileStates,
                tileTreasures = tileTreasures,
                tileObstacles = tileObstacles,
                highestDiscoveredLevel = highestDiscovered,
                orders = parsedOrders,
                completedOrdersCount = completedOrders,
                finalOrderCompleted = finalOrderCompleted,
                tutorialStep = tutorialStep,
                backpack = backpack,
                coins = obj.optInt("coins", 0).coerceAtLeast(0),
                gems = obj.optInt("gems", 15).coerceAtLeast(0),
                energy = energy,
                maxEnergy = maxEnergy,
                lastEnergyTimestampMs = obj.optLong("lastEnergyTimestampMs", 0L).coerceAtLeast(0L),
                stageIndex = stageIndex,
                stageProgress = obj.optInt("stageProgress", 0).coerceAtLeast(0),
                stageTarget = stageTarget,
                stageMovesUsed = obj.optInt("stageMovesUsed", 0).coerceAtLeast(0),
                stageParMoves = obj.optInt("stageParMoves", GameEngine.stageParMovesFor(stageIndex)).coerceAtLeast(1),
                totalStarsEarned = GameEngine.totalStarsFromMap(
                    stageStars,
                    obj.optInt("totalStarsEarned", 0).coerceAtLeast(0)
                ),
                lastStageStars = obj.optInt("lastStageStars", 3).coerceIn(1, 3),
                spawnMultiplier = spawnMultiplier,
                x3SpawnsLeft = x3SpawnsLeft,
                shovelBoosterCount = obj.optInt("shovelBoosterCount", 2).coerceAtLeast(0),
                wateringBoosterCount = obj.optInt("wateringBoosterCount", 1).coerceAtLeast(0),
                fertilizerBoosterCount = obj.optInt("fertilizerBoosterCount", 2).coerceAtLeast(0),
                freeWheelSpins = obj.optInt("freeWheelSpins", 1).coerceAtLeast(0),
                dailyHarvestProgress = obj.optInt("dailyHarvestProgress", 0).coerceAtLeast(0),
                dailyHarvestTarget = obj.optInt("dailyHarvestTarget", 50).coerceAtLeast(1),
                dailyEpochDay = obj.optLong("dailyEpochDay", 0L).coerceAtLeast(0L),
                shopUpgrades = shopUpgrades,
                totalMerges = obj.optInt("totalMerges", 0).coerceAtLeast(0),
                ladybugIndex = ladybugIndex,
                ladybugMovesLeft = ladybugMovesLeft,
                bubbleIndex = bubbleIndex,
                bubbleLevel = bubbleLevel,
                bubbleMovesLeft = bubbleMovesLeft,
                mergeCounts = (1..theme.maxLevel).associateWith {
                    obj.optJSONObject("mergeCounts")?.optInt(it.toString(), 0) ?: 0
                }.filterValues { it > 0 },
                stageStars = stageStars
            )
        } catch (_: Exception) {
            null
        }
    }

    private data class SharedWallet(
        val coins: Int = 0,
        val gems: Int = 15,
        val energy: Int = 50,
        val maxEnergy: Int = 50,
        val lastEnergyTimestampMs: Long = 0L,
        val freeWheelSpins: Int = 1,
        val shovelBoosterCount: Int = 2,
        val wateringBoosterCount: Int = 1,
        val fertilizerBoosterCount: Int = 2,
        val dailyHarvestProgress: Int = 0,
        val dailyHarvestTarget: Int = 50,
        val dailyEpochDay: Long = 0L,
        val shopUpgrades: ShopUpgrades = ShopUpgrades()
    )

    private fun extractSharedWallet(state: BoardSaveState): SharedWallet = SharedWallet(
        coins = state.coins,
        gems = state.gems,
        energy = state.energy,
        maxEnergy = state.maxEnergy,
        lastEnergyTimestampMs = state.lastEnergyTimestampMs,
        freeWheelSpins = state.freeWheelSpins,
        shovelBoosterCount = state.shovelBoosterCount,
        wateringBoosterCount = state.wateringBoosterCount,
        fertilizerBoosterCount = state.fertilizerBoosterCount,
        dailyHarvestProgress = state.dailyHarvestProgress,
        dailyHarvestTarget = state.dailyHarvestTarget,
        dailyEpochDay = state.dailyEpochDay,
        shopUpgrades = state.shopUpgrades
    )

    private fun applySharedWallet(state: BoardSaveState, wallet: SharedWallet): BoardSaveState =
        state.copy(
            coins = wallet.coins,
            gems = wallet.gems,
            energy = wallet.energy,
            maxEnergy = wallet.maxEnergy,
            lastEnergyTimestampMs = wallet.lastEnergyTimestampMs,
            freeWheelSpins = wallet.freeWheelSpins,
            shovelBoosterCount = wallet.shovelBoosterCount,
            wateringBoosterCount = wallet.wateringBoosterCount,
            fertilizerBoosterCount = wallet.fertilizerBoosterCount,
            dailyHarvestProgress = wallet.dailyHarvestProgress,
            dailyHarvestTarget = wallet.dailyHarvestTarget,
            dailyEpochDay = wallet.dailyEpochDay,
            shopUpgrades = wallet.shopUpgrades,
            spawnMultiplier = if (wallet.coins >= GameEngine.MULTIPLIER_X2_COST) state.spawnMultiplier else 1
        )

    private fun serializeSharedWallet(wallet: SharedWallet): String = JSONObject().apply {
        put("schemaVersion", SCHEMA_VERSION)
        put("coins", wallet.coins)
        put("gems", wallet.gems)
        put("energy", wallet.energy)
        put("maxEnergy", wallet.maxEnergy)
        put("lastEnergyTimestampMs", wallet.lastEnergyTimestampMs)
        put("freeWheelSpins", wallet.freeWheelSpins)
        put("shovelBoosterCount", wallet.shovelBoosterCount)
        put("wateringBoosterCount", wallet.wateringBoosterCount)
        put("fertilizerBoosterCount", wallet.fertilizerBoosterCount)
        put("dailyHarvestProgress", wallet.dailyHarvestProgress)
        put("dailyHarvestTarget", wallet.dailyHarvestTarget)
        put("dailyEpochDay", wallet.dailyEpochDay)
        put("shopUpgrades", JSONObject().apply {
            put("backpackLevel", wallet.shopUpgrades.backpackLevel)
            put("basketLevel", wallet.shopUpgrades.basketLevel)
            put("pricingLevel", wallet.shopUpgrades.pricingLevel)
            put("luckyMergeLevel", wallet.shopUpgrades.luckyMergeLevel)
        })
    }.toString()

    private fun parseSharedWallet(raw: String): SharedWallet? = try {
        val obj = JSONObject(raw)
        val upgradesObj = obj.optJSONObject("shopUpgrades")
        val shopUpgrades = if (upgradesObj != null) {
            ShopUpgrades(
                backpackLevel = upgradesObj.optInt("backpackLevel", 0)
                    .coerceIn(0, GameEngine.BACKPACK_UPGRADE_COSTS.size),
                basketLevel = upgradesObj.optInt("basketLevel", 0)
                    .coerceIn(0, GameEngine.BASKET_UPGRADE_COSTS.size),
                pricingLevel = upgradesObj.optInt("pricingLevel", 0)
                    .coerceIn(0, GameEngine.PRICING_UPGRADE_COSTS.size),
                luckyMergeLevel = upgradesObj.optInt("luckyMergeLevel", 0)
                    .coerceIn(0, GameEngine.LUCKY_UPGRADE_COSTS.size)
            )
        } else {
            ShopUpgrades()
        }
        val maxEnergy = obj.optInt("maxEnergy", 50).coerceAtLeast(10)
        SharedWallet(
            coins = obj.optInt("coins", 0).coerceAtLeast(0),
            gems = obj.optInt("gems", 15).coerceAtLeast(0),
            energy = obj.optInt("energy", 50).coerceIn(0, maxOf(maxEnergy, 100)),
            maxEnergy = maxEnergy,
            lastEnergyTimestampMs = obj.optLong("lastEnergyTimestampMs", 0L).coerceAtLeast(0L),
            freeWheelSpins = obj.optInt("freeWheelSpins", 1).coerceAtLeast(0),
            shovelBoosterCount = obj.optInt("shovelBoosterCount", 2).coerceAtLeast(0),
            wateringBoosterCount = obj.optInt("wateringBoosterCount", 1).coerceAtLeast(0),
            fertilizerBoosterCount = obj.optInt("fertilizerBoosterCount", 2).coerceAtLeast(0),
            dailyHarvestProgress = obj.optInt("dailyHarvestProgress", 0).coerceAtLeast(0),
            dailyHarvestTarget = obj.optInt("dailyHarvestTarget", 50).coerceAtLeast(1),
            dailyEpochDay = obj.optLong("dailyEpochDay", 0L).coerceAtLeast(0L),
            shopUpgrades = shopUpgrades
        )
    } catch (_: Exception) {
        null
    }

    private fun loadOrMigrateSharedWallet(): SharedWallet {
        val existingRaw = prefs.getString(KEY_SHARED_WALLET, null)
        val existingParsed = existingRaw?.let(::parseSharedWallet)
            ?: prefs.getString(backupKey(KEY_SHARED_WALLET), null)?.let(::parseSharedWallet)
        if (existingParsed != null) return existingParsed

        val existingBoards = ThemeCatalog.allThemes.mapNotNull { theme ->
            val raw = prefs.getString(boardKey(theme.id), null)
            raw?.let { parseBoardState(it, theme) }
                ?: prefs.getString(backupKey(boardKey(theme.id)), null)?.let { parseBoardState(it, theme) }
        }
        if (existingBoards.isEmpty()) {
            return SharedWallet()
        }

        val activeBoards = existingBoards.filter {
            it.totalMerges > 0 || it.completedOrdersCount > 0 || it.coins > 0 ||
                it.stageIndex > 0 || it.highestDiscoveredLevel > 1 ||
                it.shopUpgrades != ShopUpgrades()
        }.ifEmpty { listOf(existingBoards.first()) }

        val mergedWallet = if (activeBoards.size == 1) {
            extractSharedWallet(activeBoards.first())
        } else {
            val totalCoins = activeBoards.sumOf { it.coins }
            val gems = mergeCounterWithDefault(activeBoards.map { it.gems }, defaultValue = 15)
            val freeSpins = mergeCounterWithDefault(activeBoards.map { it.freeWheelSpins }, defaultValue = 1)
            val shovels = mergeCounterWithDefault(activeBoards.map { it.shovelBoosterCount }, defaultValue = 2)
            val waterings = mergeCounterWithDefault(activeBoards.map { it.wateringBoosterCount }, defaultValue = 1)
            val fertilizers = mergeCounterWithDefault(activeBoards.map { it.fertilizerBoosterCount }, defaultValue = 2)
            val upgrades = ShopUpgrades(
                backpackLevel = activeBoards.maxOf { it.shopUpgrades.backpackLevel },
                basketLevel = activeBoards.maxOf { it.shopUpgrades.basketLevel },
                pricingLevel = activeBoards.maxOf { it.shopUpgrades.pricingLevel },
                luckyMergeLevel = activeBoards.maxOf { it.shopUpgrades.luckyMergeLevel }
            )
            val latestEpoch = activeBoards.maxOf { it.dailyEpochDay }
            val dailyProgress = activeBoards
                .filter { it.dailyEpochDay == latestEpoch }
                .maxOfOrNull { it.dailyHarvestProgress } ?: 0
            val energySource = activeBoards.maxByOrNull { it.energy } ?: activeBoards.first()

            SharedWallet(
                coins = totalCoins,
                gems = gems,
                energy = activeBoards.maxOf { it.energy },
                maxEnergy = activeBoards.maxOf { it.maxEnergy },
                lastEnergyTimestampMs = if (energySource.energy >= energySource.maxEnergy) 0L else energySource.lastEnergyTimestampMs,
                freeWheelSpins = freeSpins,
                shovelBoosterCount = shovels,
                wateringBoosterCount = waterings,
                fertilizerBoosterCount = fertilizers,
                dailyHarvestProgress = dailyProgress,
                dailyHarvestTarget = activeBoards.maxOf { it.dailyHarvestTarget },
                dailyEpochDay = latestEpoch,
                shopUpgrades = upgrades
            )
        }

        prefs.edit().putString(KEY_SHARED_WALLET, serializeSharedWallet(mergedWallet)).apply()
        return mergedWallet
    }

    private fun mergeCounterWithDefault(values: List<Int>, defaultValue: Int): Int {
        if (values.isEmpty()) return defaultValue
        val maxVal = values.max()
        val extraSurplus = values.sumOf { (it - defaultValue).coerceAtLeast(0) } -
            (maxVal - defaultValue).coerceAtLeast(0)
        return maxVal + extraSurplus.coerceAtLeast(0)
    }

    private fun boardKey(themeId: String): String = "board_state_$themeId"
    private fun backupKey(baseKey: String): String = "${baseKey}_bak"

    companion object {
        private const val SCHEMA_VERSION = 2
        private const val PREFS_NAME = "polacz_w_pare_save_v1"
        private const val KEY_ACTIVE_THEME = "active_theme_id"
        private const val KEY_SOUND_ENABLED = "sound_enabled"
        private const val KEY_VIBRATION_ENABLED = "vibration_enabled"
        private const val KEY_TUTORIAL_COMPLETED = "tutorial_completed"
        private const val KEY_COZY_PROFILE = "cozy_profile_v1"
        private const val KEY_SHARED_WALLET = "shared_wallet_v1"
        private const val KEY_GITHUB_REPO = "github_repo_slug"
    }
}
