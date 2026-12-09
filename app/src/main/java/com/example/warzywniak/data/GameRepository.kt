package com.example.warzywniak.data

import android.content.Context
import android.content.SharedPreferences
import com.example.warzywniak.domain.GameEngine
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

    fun loadActiveThemeId(): String =
        prefs.getString(KEY_ACTIVE_THEME, ThemeCatalog.WARZYWNIAK_ID)
            ?: ThemeCatalog.WARZYWNIAK_ID

    fun saveActiveThemeId(themeId: String) {
        prefs.edit().putString(KEY_ACTIVE_THEME, themeId).apply()
    }

    fun loadSettings(): AppSettings = AppSettings(
        soundEnabled = prefs.getBoolean(KEY_SOUND_ENABLED, true),
        vibrationEnabled = prefs.getBoolean(KEY_VIBRATION_ENABLED, true)
    )

    fun saveSettings(settings: AppSettings) {
        prefs.edit()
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
        val raw = prefs.getString(boardKey(theme.id), null)
        if (raw != null) {
            parseBoardState(raw, theme)?.let { return it }
        }
        val initial = GameEngine.createInitialBoardState(
            theme = theme,
            tutorialAlreadyDone = isTutorialCompleted()
        )
        saveBoardState(initial)
        return initial
    }

    fun resetBoardState(theme: ThemeConfig): BoardSaveState {
        val fresh = GameEngine.createInitialBoardState(
            theme = theme,
            tutorialAlreadyDone = isTutorialCompleted()
        )
        saveBoardState(fresh)
        return fresh
    }

    fun saveBoardState(state: BoardSaveState) {
        val json = serializeBoardState(state)
        prefs.edit().putString(boardKey(state.themeId), json).apply()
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
        val raw = prefs.getString(KEY_COZY_PROFILE, null) ?: return CozyProfileState()
        return try {
            val obj = JSONObject(raw)
            CozyProfileState(
                ownedDecorations = parseStringSet(obj.optJSONArray("ownedDecorations")),
                activeDecorations = parseStringSet(obj.optJSONArray("activeDecorations")),
                unlockedAchievements = parseStringSet(obj.optJSONArray("unlockedAchievements")),
                claimedAchievements = parseStringSet(obj.optJSONArray("claimedAchievements")),
                customLoveNote = obj.optString("customLoveNote", ""),
                totalLadybugsCaught = obj.optInt("totalLadybugsCaught", 0).coerceAtLeast(0),
                totalBubblesPopped = obj.optInt("totalBubblesPopped", 0).coerceAtLeast(0),
                totalTreasuresDug = obj.optInt("totalTreasuresDug", 0).coerceAtLeast(0),
                totalLoveNotesRead = obj.optInt("totalLoveNotesRead", 0).coerceAtLeast(0),
                highestComboEver = obj.optInt("highestComboEver", 0).coerceAtLeast(0)
            )
        } catch (_: Exception) {
            CozyProfileState()
        }
    }

    fun saveCozyProfile(profile: CozyProfileState) {
        val json = JSONObject().apply {
            put("ownedDecorations", JSONArray(profile.ownedDecorations.toList()))
            put("activeDecorations", JSONArray(profile.activeDecorations.toList()))
            put("unlockedAchievements", JSONArray(profile.unlockedAchievements.toList()))
            put("claimedAchievements", JSONArray(profile.claimedAchievements.toList()))
            put("customLoveNote", profile.customLoveNote)
            put("totalLadybugsCaught", profile.totalLadybugsCaught)
            put("totalBubblesPopped", profile.totalBubblesPopped)
            put("totalTreasuresDug", profile.totalTreasuresDug)
            put("totalLoveNotesRead", profile.totalLoveNotesRead)
            put("highestComboEver", profile.highestComboEver)
        }.toString()
        prefs.edit().putString(KEY_COZY_PROFILE, json).apply()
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
        return JSONObject().apply {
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
            put("ladybugIndex", state.ladybugIndex ?: JSONObject.NULL)
            put("ladybugMovesLeft", state.ladybugMovesLeft)
            put("bubbleIndex", state.bubbleIndex ?: JSONObject.NULL)
            put("bubbleLevel", state.bubbleLevel)
            put("bubbleMovesLeft", state.bubbleMovesLeft)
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
                totalStarsEarned = obj.optInt("totalStarsEarned", 0).coerceAtLeast(0),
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
                bubbleMovesLeft = bubbleMovesLeft
            )
        } catch (_: Exception) {
            null
        }
    }

    private fun boardKey(themeId: String): String = "board_state_$themeId"

    companion object {
        private const val PREFS_NAME = "polacz_w_pare_save_v1"
        private const val KEY_ACTIVE_THEME = "active_theme_id"
        private const val KEY_SOUND_ENABLED = "sound_enabled"
        private const val KEY_VIBRATION_ENABLED = "vibration_enabled"
        private const val KEY_TUTORIAL_COMPLETED = "tutorial_completed"
        private const val KEY_COZY_PROFILE = "cozy_profile_v1"
        private const val KEY_GITHUB_REPO = "github_repo_slug"
    }
}
