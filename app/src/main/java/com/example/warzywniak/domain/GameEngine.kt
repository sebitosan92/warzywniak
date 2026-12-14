package com.example.warzywniak.domain

import com.example.warzywniak.data.CozyCatalog
import com.example.warzywniak.data.ThemeCatalog
import com.example.warzywniak.model.BoardSaveState
import com.example.warzywniak.model.BoosterType
import com.example.warzywniak.model.OrderRequirement
import com.example.warzywniak.model.OrderState
import com.example.warzywniak.model.ShopUpgrades
import com.example.warzywniak.model.ThemeConfig
import com.example.warzywniak.model.TileObstacle
import com.example.warzywniak.model.TileState
import com.example.warzywniak.model.TileTreasure
import com.example.warzywniak.model.TutorialStep
import com.example.warzywniak.model.UpgradeType
import com.example.warzywniak.model.WheelPrizeType
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sqrt
import kotlin.random.Random

sealed interface MoveOutcome {
    data class Merged(
        val newState: BoardSaveState,
        val fromIndex: Int,
        val toIndex: Int,
        val newLevel: Int,
        val isNewDiscovery: Boolean,
        val isSpecialDiscovery: Boolean,
        val unlockedSemiLocked: Boolean = false,
        val revealedIndices: List<Int> = emptyList(),
        val coinsEarned: Int = 0,
        val wasLuckyJump: Boolean = false,
        val treasureWildFound: Boolean = false,
        val treasureCoinsFound: Int = 0,
        val caughtLadybug: Boolean = false,
        val spawnedBubbleIndex: Int? = null,
        val autoPoppedBubbleCoins: Int = 0,
        val clearedObstacleCount: Int = 0,
        val gemsEarned: Int = 0,
        val shatteredIce: Boolean = false
    ) : MoveOutcome

    data class Moved(
        val newState: BoardSaveState,
        val fromIndex: Int,
        val toIndex: Int
    ) : MoveOutcome

    data object Rejected : MoveOutcome
}

sealed interface SpawnOutcome {
    data class Spawned(
        val newState: BoardSaveState,
        val index: Int,
        val level: Int,
        val spawnedLadybugIndex: Int? = null,
        val autoPoppedBubbleCoins: Int = 0
    ) : SpawnOutcome

    data class BoardFullWithPair(
        val pairIndices: Pair<Int, Int>
    ) : SpawnOutcome

    data class BoardFullNoPairs(
        val orderReady: Boolean
    ) : SpawnOutcome

    data object OutOfEnergy : SpawnOutcome
}

data class DeliverOutcome(
    val newState: BoardSaveState,
    val consumedIndices: List<Int>,
    val unlockedCellIndex: Int?,
    val revealedIndices: List<Int> = emptyList(),
    val coinsEarned: Int = 0,
    val completedFinalOrderNow: Boolean,
    val treasureCoinsFound: Int = 0,
    val treasureWildFound: Boolean = false,
    val completedLoveOrder: Boolean = false,
    val gemsEarned: Int = 0
)

enum class OrderSlotRole {
    BALANCED,
    COMFORT,
    CHALLENGE
}

data class ChapterDef(
    val id: Int,
    val title: String,
    val startStageNumber: Int,
    val endStageNumber: Int,
    val boardSize: Int,
    val perkDescription: String,
    val orderCoinMultiplier: Float
)

data class StageClaimOutcome(
    val newState: BoardSaveState,
    val completedStageNumber: Int,
    val bonusCoins: Int,
    val carriedItemsCount: Int,
    val starsEarned: Int = 3,
    val gemsEarned: Int = 1,
    val bonusBooster: BoosterType? = null
)

data class ShovelOutcome(
    val newState: BoardSaveState,
    val revealedIndices: List<Int>,
    val treasureCoinsFound: Int,
    val treasureWildFound: Boolean
)

data class BoosterOutcome(
    val newState: BoardSaveState,
    val affectedIndices: List<Int>,
    val coinsEarned: Int,
    val gemsEarned: Int,
    val unlockedCell: Boolean
)

data class DailyChestOutcome(
    val newState: BoardSaveState,
    val coinsEarned: Int,
    val gemsEarned: Int,
    val bonusBooster: BoosterType
)

data class WheelSpinOutcome(
    val newState: BoardSaveState,
    val prize: WheelPrizeType,
    val sliceIndex: Int
)

data class StageLayout(
    val grid: List<Int?>,
    val tileStates: List<TileState>,
    val tileTreasures: List<TileTreasure>,
    val boardSize: Int,
    val tileObstacles: List<TileObstacle> = List(grid.size) { TileObstacle.NONE }
)

private data class TreasureResolution(
    val coinsGranted: Int = 0,
    val wildFound: Boolean = false
)

/**
 * Czysta logika gry merge-2 oddzielona od warstwy renderowania UI.
 */
object GameEngine {
    const val BOARD_SIZE = 7
    const val CELL_COUNT = BOARD_SIZE * BOARD_SIZE
    const val BACKPACK_CAPACITY = 5
    const val WILD_CARD_LEVEL = -1
    const val TOTAL_STAGES = 50
    const val ENERGY_REGEN_INTERVAL_MS = 20_000L
    const val WHEEL_COIN_COST = 75
    const val WHEEL_GEM_COST = 3
    const val ENERGY_REFILL_COINS_COST = 30
    const val ENERGY_REFILL_GEMS_COST = 2
    const val PRICE_BOOSTER_SHOVEL_COINS = 65
    const val PRICE_BOOSTER_WATERING_COINS = 80
    const val PRICE_BOOSTER_FERTILIZER_COINS = 95
    const val PRICE_BOOSTER_SHOVEL_GEMS = 3
    const val PRICE_BOOSTER_WATERING_GEMS = 4
    const val PRICE_BOOSTER_FERTILIZER_GEMS = 4
    const val MULTIPLIER_X2_COST = 5
    const val PRICE_WILD_CARD = 90
    const val PRICE_SHOVEL = 65
    const val PRICE_SUPPLY_LVL3 = 40
    const val PRICE_SUPPLY_LVL4 = 75
    const val PRICE_X3_PACK = 110
    const val X3_PACK_CHARGES = 8
    const val TREASURE_COIN_BONUS = 75
    const val LADYBUG_COIN_BONUS = 35
    const val BUBBLE_FREE_POP_COINS = 15

    fun bubbleBuyCost(level: Int): Int = level * 12

    val BACKPACK_UPGRADE_COSTS = listOf(120, 240, 400, 600)
    val BASKET_UPGRADE_COSTS = listOf(150, 280, 450, 700)
    val PRICING_UPGRADE_COSTS = listOf(150, 300, 500, 800)
    val LUCKY_UPGRADE_COSTS = listOf(220, 450, 750)

    private val semiLockedItemCycle = listOf(1, 2, 1, 2, 3, 2, 1, 3)
    private val coveredItemCycle = listOf(1, 2, 3, 4, 2, 3, 1, 4)

    val chapters: List<ChapterDef> = listOf(
        ChapterDef(
            id = 1,
            title = "Mały Stragan",
            startStageNumber = 1,
            endStageNumber = 5,
            boardSize = 6,
            perkDescription = "Spokojny start • Plansza 6×6",
            orderCoinMultiplier = 1.0f
        ),
        ChapterDef(
            id = 2,
            title = "Słoneczny Ogród",
            startStageNumber = 6,
            endStageNumber = 12,
            boardSize = 7,
            perkDescription = "Więcej światła • Plansza 7×7",
            orderCoinMultiplier = 1.0f
        ),
        ChapterDef(
            id = 3,
            title = "Targowisko",
            startStageNumber = 13,
            endStageNumber = 20,
            boardSize = 8,
            perkDescription = "+10% monet za zamówienia • Plansza 8×8",
            orderCoinMultiplier = 1.10f
        ),
        ChapterDef(
            id = 4,
            title = "Szklarnia",
            startStageNumber = 21,
            endStageNumber = 30,
            boardSize = 8,
            perkDescription = "Słoneczna szklarnia • +10% monet",
            orderCoinMultiplier = 1.10f
        ),
        ChapterDef(
            id = 5,
            title = "Złoty Sad",
            startStageNumber = 31,
            endStageNumber = 40,
            boardSize = 9,
            perkDescription = "Wielka plansza 9×9 • +15% monet",
            orderCoinMultiplier = 1.15f
        ),
        ChapterDef(
            id = 6,
            title = "Wielki Jarmark",
            startStageNumber = 41,
            endStageNumber = 50,
            boardSize = 9,
            perkDescription = "Prestiżowe zlecenia • +25% monet",
            orderCoinMultiplier = 1.25f
        )
    )

    fun chapterForStage(stageIndex: Int): ChapterDef {
        val stageNum = stageIndex.coerceIn(0, TOTAL_STAGES - 1) + 1
        return chapters.firstOrNull { stageNum in it.startStageNumber..it.endStageNumber } ?: chapters.first()
    }

    fun boardSizeForStage(stageIndex: Int): Int = when (stageIndex.coerceIn(0, TOTAL_STAGES - 1)) {
        in 0..4 -> 6
        in 5..11 -> 7
        in 12..29 -> 8
        else -> 9
    }

    fun chapterNameForStage(stageIndex: Int): String = chapterForStage(stageIndex).title

    fun chapterPerkDescription(stageIndex: Int): String = chapterForStage(stageIndex).perkDescription

    fun chapterCoinBonusMultiplier(stageIndex: Int): Float = chapterForStage(stageIndex).orderCoinMultiplier

    fun totalStarsFromMap(stageStars: Map<Int, Int>, fallbackTotal: Int = 0): Int =
        if (stageStars.size == TOTAL_STAGES) stageStars.values.sum()
        else maxOf(stageStars.values.sum(), fallbackTotal).coerceAtMost(TOTAL_STAGES * 3)

    fun isGreenhouseStage(stageIndex: Int): Boolean =
        stageIndex.coerceIn(0, TOTAL_STAGES - 1) in 20..29

    fun stageTargetFor(stageIndex: Int): Int =
        (22 + stageIndex.coerceIn(0, TOTAL_STAGES - 1) * 6).coerceAtMost(320)

    fun stageBonusCoinsFor(stageIndex: Int): Int =
        80 + stageIndex.coerceIn(0, TOTAL_STAGES - 1) * 25

    fun stageParMovesFor(stageIndex: Int): Int =
        24 + stageIndex.coerceIn(0, TOTAL_STAGES - 1) * 2

    fun starsForMoves(movesUsed: Int, parMoves: Int): Int = when {
        movesUsed <= parMoves -> 3
        movesUsed <= (parMoves * 14) / 10 -> 2
        else -> 1
    }

    val stageTargets: List<Int> = List(TOTAL_STAGES) { stageTargetFor(it) }
    val stageBonusCoins: List<Int> = List(TOTAL_STAGES) { stageBonusCoinsFor(it) }

    fun indexOf(row: Int, col: Int, boardSize: Int = BOARD_SIZE): Int = row * boardSize + col
    fun rowOf(index: Int, boardSize: Int = BOARD_SIZE): Int = index / boardSize
    fun colOf(index: Int, boardSize: Int = BOARD_SIZE): Int = index % boardSize

    private fun orthogonalNeighbors(index: Int, boardSize: Int): List<Int> {
        val r = rowOf(index, boardSize)
        val c = colOf(index, boardSize)
        val neighbors = ArrayList<Int>(4)
        if (r > 0) neighbors.add(indexOf(r - 1, c, boardSize))
        if (r < boardSize - 1) neighbors.add(indexOf(r + 1, c, boardSize))
        if (c > 0) neighbors.add(indexOf(r, c - 1, boardSize))
        if (c < boardSize - 1) neighbors.add(indexOf(r, c + 1, boardSize))
        return neighbors
    }

    private fun hasAdjacentOpen(tileStates: List<TileState>, index: Int, boardSize: Int): Boolean =
        orthogonalNeighbors(index, boardSize).any { tileStates[it] == TileState.OPEN }

    private fun distSqToCenter(index: Int, boardSize: Int): Int {
        val center2 = boardSize - 1
        val dr = 2 * rowOf(index, boardSize) - center2
        val dc = 2 * colOf(index, boardSize) - center2
        return dr * dr + dc * dc
    }

    private fun isStageOpenCell(stageIndex: Int, row: Int, col: Int): Boolean {
        val normalized = stageIndex.coerceIn(0, TOTAL_STAGES - 1)
        return when (normalized) {
            // 6x6 stages (0..4)
            0 -> row in 2..3 && col in 1..4 // 2x4 central court (8 open)
            1 -> (row in 1..4 && col in 2..3) || (row in 2..3 && col in 1..4) // Fat cross (12 open)
            2 -> (row in 2..3 && col in 1..4) || (row == 1 && col in 2..3) // Arch court (10 open)
            3 -> row in 1..4 && col in 1..3 // 4x3 garden bed (12 open)
            4 -> row in 1..4 && col in 1..4 && !((row == 1 || row == 4) && (col == 1 || col == 4)) // Rounded square (12 open)

            // 7x7 stages (5..11)
            5 -> abs(row - 3) + abs(col - 3) <= 2 // Diamond (13 open)
            6 -> row in 2..4 && col in 1..5 // Wide 3x5 court (15 open)
            7 -> row in 1..5 && col in 2..4 && !(row == 3 && col == 3) // Pillar courtyard (14 open)
            8 -> (row in 1..5 && col == 3) || (row in 2..4 && col in 1..5) // Plus garden (17 open)
            9 -> row in 1..4 && col in 1..4 // 4x4 sunlit patch (16 open)
            10 -> row in 2..5 && col in 1..4 // Offset 4x4 patch (16 open)
            11 -> (row in 2..4 && (col in 1..2 || col in 4..5)) || (row == 3 && col == 3) // Twin rooms bridged (13 open)

            // 8x8 stages (12..29)
            in 12..29 -> when ((normalized - 12) % 8) {
                0 -> row in 2..5 && col in 2..5 // Central 4x4 court (16 open)
                1 -> (row in 1..6 && col in 3..4) || (row in 3..4 && col in 2..5) // Fat cross (16 open)
                2 -> row in 2..5 && col in 1..6 && !((row == 2 || row == 5) && (col == 1 || col == 6)) // Greenhouse hall (20 open)
                3 -> row in 1..6 && col in 2..5 && !(row in 3..4 && col in 3..4) // Atrium ring (20 open)
                4 -> (abs(2 * row - 7) + abs(2 * col - 7) <= 4) ||
                    (row in 2..5 && col in 2..5) ||
                    (row in 3..4 && (col == 1 || col == 6)) // Octagon + wings (20 open)
                5 -> row in 1..5 && col in 2..5 // 5x4 plot (20 open)
                6 -> row in 2..5 && col in 1..5 // 4x5 plot (20 open)
                else -> (row in 2..5 && (col in 1..2 || col in 5..6)) || (row in 3..4 && col in 3..4) // Twin wings + bridge (20 open)
            }

            // 9x9 stages (30..49 - Złoty Sad i Wielki Jarmark)
            else -> when ((normalized - 30) % 7) {
                0 -> row in 2..6 && col in 2..6 // Central 5x5 square (25 open)
                1 -> (row in 2..6 && col in 3..5) || (row in 3..5 && col in 2..6) // Grand cross (21 open)
                2 -> abs(row - 4) + abs(col - 4) <= 3 // Big diamond (25 open)
                3 -> row in 2..6 && col in 2..6 && !(row == 4 && col == 4) // Courtyard around center (24 open)
                4 -> (row in 2..6 && col in 2..6 && !(row in 3..5 && col in 3..5)) ||
                    (row == 4 && col in 3..5) // Grand ring with bridge (19 open)
                5 -> (row in 2..6 && (col in 2..3 || col in 5..6)) || (row in 3..5 && col == 4) // Twin orchards (23 open)
                else -> row in 1..5 && col in 2..6 && !((row == 1 || row == 5) && (col == 2 || col == 6)) // Fairground pavilion (21 open)
            }
        }
    }

    fun buildStageLayout(
        stageIndex: Int,
        theme: ThemeConfig
    ): StageLayout {
        val normalizedStage = stageIndex.mod(TOTAL_STAGES)
        val size = boardSizeForStage(normalizedStage)
        val count = size * size

        val tileStates = MutableList(count) { idx ->
            val r = rowOf(idx, size)
            val c = colOf(idx, size)
            if (isStageOpenCell(normalizedStage, r, c)) TileState.OPEN else TileState.COVERED
        }

        for (idx in 0 until count) {
            if (tileStates[idx] == TileState.OPEN) continue
            if (orthogonalNeighbors(idx, size).any { tileStates[it] == TileState.OPEN }) {
                tileStates[idx] = TileState.SEMI_LOCKED
            }
        }

        val grid = MutableList<Int?>(count) { idx ->
            val r = rowOf(idx, size)
            val c = colOf(idx, size)
            val seed = r * size + c + normalizedStage * 3
            when (tileStates[idx]) {
                TileState.OPEN -> null
                TileState.SEMI_LOCKED ->
                    semiLockedItemCycle[seed.mod(semiLockedItemCycle.size)].coerceAtMost(theme.maxLevel)
                TileState.COVERED ->
                    coveredItemCycle[seed.mod(coveredItemCycle.size)].coerceAtMost(theme.maxLevel)
            }
        }

        val starterIndices = mutableSetOf<Int>()
        val mid = size / 2
        val preferredA = indexOf(mid, mid - 1, size)
        val preferredB = indexOf(mid, mid, size)
        if (tileStates[preferredA] == TileState.OPEN && tileStates[preferredB] == TileState.OPEN) {
            grid[preferredA] = 1
            grid[preferredB] = 1
            starterIndices.add(preferredA)
            starterIndices.add(preferredB)
        } else {
            var placed = false
            for (idx in 0 until count) {
                if (tileStates[idx] != TileState.OPEN) continue
                val adjOpen = orthogonalNeighbors(idx, size).firstOrNull { tileStates[it] == TileState.OPEN }
                if (adjOpen != null) {
                    grid[idx] = 1
                    grid[adjOpen] = 1
                    starterIndices.add(idx)
                    starterIndices.add(adjOpen)
                    placed = true
                    break
                }
            }
            if (!placed) {
                val openCells = (0 until count).filter { tileStates[it] == TileState.OPEN }
                if (openCells.size >= 2) {
                    grid[openCells[0]] = 1
                    grid[openCells[1]] = 1
                    starterIndices.add(openCells[0])
                    starterIndices.add(openCells[1])
                }
            }
        }

        val tileObstacles = MutableList(count) { TileObstacle.NONE }
        if (normalizedStage >= 1) {
            val openCount = tileStates.count { it == TileState.OPEN }
            val minCleanEmpty = if (normalizedStage in 1..4) 5 else 6
            val desiredObstacles = when (normalizedStage) {
                in 1..2 -> 2
                in 3..4 -> 3
                in 5..8 -> 3
                in 9..11 -> 4
                in 12..17 -> 4
                in 18..23 -> 5
                in 24..41 -> 6
                else -> 7
            }
            val obstacleCount = desiredObstacles.coerceAtMost((openCount - starterIndices.size - minCleanEmpty).coerceAtLeast(0))
            val outerOpenCandidates = (0 until count)
                .filter { tileStates[it] == TileState.OPEN && it !in starterIndices }
                .sortedWith(
                    compareByDescending<Int> { idx ->
                        orthogonalNeighbors(idx, size).count { tileStates[it] != TileState.OPEN }
                    }
                        .thenByDescending { distSqToCenter(it, size) }
                        .thenBy { it }
                )

            val gentlePool = listOf(TileObstacle.WEEDS, TileObstacle.CRACKED_CRATE)
            val variedPool = listOf(
                TileObstacle.CRACKED_CRATE,
                TileObstacle.FROZEN_ICE,
                TileObstacle.WEEDS,
                TileObstacle.STONE_BOULDER,
                TileObstacle.CATERPILLAR
            )

            for (i in 0 until obstacleCount) {
                val targetIdx = outerOpenCandidates.getOrNull(i) ?: break
                val obs = if (normalizedStage in 1..4) {
                    gentlePool[(i + normalizedStage) % gentlePool.size]
                } else {
                    variedPool[(i + normalizedStage) % variedPool.size]
                }
                tileObstacles[targetIdx] = obs
                when (obs) {
                    TileObstacle.FROZEN_ICE -> {
                        grid[targetIdx] = ((i + normalizedStage) % 3 + 1).coerceAtMost(theme.maxLevel)
                    }
                    TileObstacle.CATERPILLAR -> {
                        grid[targetIdx] = ((i + normalizedStage) % 2 + 1).coerceAtMost(theme.maxLevel)
                    }
                    else -> {
                        grid[targetIdx] = null
                    }
                }
            }
        }

        val tileTreasures = MutableList(count) { TileTreasure.NONE }
        val topLeft = 0
        val topRight = size - 1
        val bottomLeft = count - size
        val bottomRight = count - 1

        when (normalizedStage) {
            in 3..6 -> {
                if (tileStates[topLeft] != TileState.OPEN) tileTreasures[topLeft] = TileTreasure.COIN_POUCH
                if (tileStates[bottomRight] != TileState.OPEN) tileTreasures[bottomRight] = TileTreasure.COIN_POUCH
            }
            in 7..10 -> {
                if (tileStates[topLeft] != TileState.OPEN) tileTreasures[topLeft] = TileTreasure.COIN_POUCH
                if (tileStates[topRight] != TileState.OPEN) tileTreasures[topRight] = TileTreasure.COIN_POUCH
                if (tileStates[bottomLeft] != TileState.OPEN) tileTreasures[bottomLeft] = TileTreasure.COIN_POUCH
                if (tileStates[bottomRight] != TileState.OPEN) tileTreasures[bottomRight] = TileTreasure.WILD_CARD
            }
            in 11..29 -> {
                if (tileStates[topLeft] != TileState.OPEN) tileTreasures[topLeft] = TileTreasure.WILD_CARD
                if (tileStates[bottomRight] != TileState.OPEN) tileTreasures[bottomRight] = TileTreasure.WILD_CARD
                if (tileStates[topRight] != TileState.OPEN) tileTreasures[topRight] = TileTreasure.COIN_POUCH
                if (tileStates[bottomLeft] != TileState.OPEN) tileTreasures[bottomLeft] = TileTreasure.COIN_POUCH
            }
            in 30..49 -> {
                if (tileStates[topLeft] != TileState.OPEN) tileTreasures[topLeft] = TileTreasure.WILD_CARD
                if (tileStates[bottomRight] != TileState.OPEN) tileTreasures[bottomRight] = TileTreasure.WILD_CARD
                if (tileStates[topRight] != TileState.OPEN) tileTreasures[topRight] = TileTreasure.WILD_CARD
                if (tileStates[bottomLeft] != TileState.OPEN) tileTreasures[bottomLeft] = TileTreasure.COIN_POUCH
            }
        }

        return StageLayout(
            grid = grid,
            tileStates = tileStates,
            tileTreasures = tileTreasures,
            boardSize = size,
            tileObstacles = tileObstacles
        )
    }

    fun nextCellToUnlock(state: BoardSaveState): Int? =
        nextCellToUnlock(state.tileStates, state.boardSize)

    fun nextCellToUnlock(
        tileStates: List<TileState>,
        boardSize: Int = sqrt(tileStates.size.toDouble()).toInt().coerceAtLeast(1)
    ): Int? {
        val count = boardSize * boardSize
        if (tileStates.size < count) return null
        val semiLocked = (0 until count).filter { tileStates[it] == TileState.SEMI_LOCKED }
        if (semiLocked.isNotEmpty()) {
            return semiLocked.minWithOrNull(
                compareBy<Int> { distSqToCenter(it, boardSize) }
                    .thenBy { if (hasAdjacentOpen(tileStates, it, boardSize)) 0 else 1 }
                    .thenBy { it }
            )
        }
        val covered = (0 until count).filter { tileStates[it] == TileState.COVERED }
        if (covered.isEmpty()) return null
        val adjacentCovered = covered.filter { hasAdjacentOpen(tileStates, it, boardSize) }
        val pool = adjacentCovered.ifEmpty { covered }
        return pool.minWithOrNull(compareBy<Int> { distSqToCenter(it, boardSize) }.thenBy { it })
    }

    fun createInitialOrders(
        showTutorial: Boolean,
        maxLevel: Int,
        themeId: String = ThemeCatalog.WARZYWNIAK_ID,
        random: Random = Random.Default
    ): List<OrderState> {
        val (cust0, quote0, love0) = CozyCatalog.pickCustomerForOrder(
            themeId = themeId,
            isSpecial = false,
            completedOrdersCount = 0,
            random = random
        )
        val firstOrder = OrderState(
            targetLevel = 2.coerceAtMost(maxLevel),
            requiredCount = 1,
            isFinalOrder = false,
            isTutorialOrder = showTutorial,
            isSpecialOrder = false,
            customerId = cust0,
            customerQuote = quote0,
            isLoveOrder = love0
        )
        val (cust1, quote1, love1) = CozyCatalog.pickCustomerForOrder(
            themeId = themeId,
            isSpecial = false,
            completedOrdersCount = 1,
            random = random,
            excludeCustomerId = cust0
        )
        val secondTarget = 3.coerceAtMost(maxLevel)
        val secondOrder = OrderState(
            targetLevel = secondTarget,
            requiredCount = 1,
            isFinalOrder = false,
            isTutorialOrder = false,
            isSpecialOrder = false,
            customerId = cust1,
            customerQuote = quote1,
            isLoveOrder = love1
        )
        return listOf(firstOrder, secondOrder)
    }

    fun createInitialBoardState(
        theme: ThemeConfig,
        tutorialAlreadyDone: Boolean
    ): BoardSaveState {
        val layout = buildStageLayout(stageIndex = 0, theme = theme)
        val showTutorial = theme.id == ThemeCatalog.WARZYWNIAK_ID && !tutorialAlreadyDone

        return BoardSaveState(
            themeId = theme.id,
            boardSize = layout.boardSize,
            grid = layout.grid,
            tileStates = layout.tileStates,
            tileTreasures = layout.tileTreasures,
            tileObstacles = layout.tileObstacles,
            highestDiscoveredLevel = 1,
            orders = createInitialOrders(
                showTutorial = showTutorial,
                maxLevel = theme.maxLevel,
                themeId = theme.id
            ),
            completedOrdersCount = 0,
            finalOrderCompleted = false,
            tutorialStep = if (showTutorial) TutorialStep.DRAG_MERGE else TutorialStep.DONE,
            backpack = emptyList(),
            coins = 0,
            stageIndex = 0,
            stageProgress = 0,
            stageTarget = stageTargetFor(0),
            stageMovesUsed = 0,
            stageParMoves = stageParMovesFor(0),
            spawnMultiplier = 1,
            x3SpawnsLeft = 0,
            shopUpgrades = ShopUpgrades(),
            totalMerges = 0
        )
    }

    fun isEmptyOpenCell(state: BoardSaveState, idx: Int): Boolean =
        isEmptyOpenCell(state.tileStates, state.grid, idx, state.bubbleIndex, state.tileObstacles)

    private fun isEmptyOpenCell(
        tileStates: List<TileState>,
        grid: List<Int?>,
        idx: Int,
        bubbleIndex: Int?,
        tileObstacles: List<TileObstacle> = emptyList()
    ): Boolean =
        idx in tileStates.indices &&
            idx in grid.indices &&
            tileStates[idx] == TileState.OPEN &&
            grid[idx] == null &&
            bubbleIndex != idx &&
            tileObstacles.getOrElse(idx) { TileObstacle.NONE } == TileObstacle.NONE

    fun canDragFromCell(state: BoardSaveState, idx: Int): Boolean =
        idx in 0 until state.cellCount &&
            state.tileStates[idx] == TileState.OPEN &&
            state.grid[idx] != null &&
            state.tileObstacles.getOrElse(idx) { TileObstacle.NONE } == TileObstacle.NONE

    fun canMerge(
        state: BoardSaveState,
        fromIndex: Int,
        toIndex: Int,
        maxLevel: Int
    ): Boolean {
        if (fromIndex == toIndex) return false
        val count = state.cellCount
        if (fromIndex !in 0 until count || toIndex !in 0 until count) return false
        if (fromIndex == state.bubbleIndex || toIndex == state.bubbleIndex) return false
        if (!canDragFromCell(state, fromIndex)) return false
        val toState = state.tileStates[toIndex]
        if (toState != TileState.OPEN && toState != TileState.SEMI_LOCKED) return false
        val toObstacle = state.tileObstacles.getOrElse(toIndex) { TileObstacle.NONE }
        if (toObstacle != TileObstacle.NONE && toObstacle != TileObstacle.FROZEN_ICE) return false
        val fromItem = state.grid[fromIndex] ?: return false
        val toItem = state.grid[toIndex] ?: return false
        return when {
            fromItem == WILD_CARD_LEVEL -> toItem in 1 until maxLevel
            toItem == WILD_CARD_LEVEL ->
                toState == TileState.OPEN && toObstacle == TileObstacle.NONE && fromItem in 1 until maxLevel
            else -> fromItem == toItem && fromItem in 1 until maxLevel
        }
    }

    fun canMoveToEmpty(
        state: BoardSaveState,
        fromIndex: Int,
        toIndex: Int
    ): Boolean {
        if (fromIndex == toIndex) return false
        val count = state.cellCount
        if (fromIndex !in 0 until count || toIndex !in 0 until count) return false
        if (!canDragFromCell(state, fromIndex)) return false
        return isEmptyOpenCell(state, toIndex)
    }

    private fun revealAdjacentCoveredTiles(
        tileStates: MutableList<TileState>,
        grid: MutableList<Int?>,
        unlockedIndex: Int,
        boardSize: Int,
        maxLevel: Int
    ): List<Int> {
        val revealed = mutableListOf<Int>()
        for (adj in orthogonalNeighbors(unlockedIndex, boardSize)) {
            if (tileStates[adj] == TileState.COVERED) {
                tileStates[adj] = TileState.SEMI_LOCKED
                if (grid[adj] == null) {
                    val fallbackLevel = if ((rowOf(adj, boardSize) + colOf(adj, boardSize)) % 2 == 0) 1 else 2
                    grid[adj] = fallbackLevel.coerceAtMost(maxLevel)
                }
                revealed.add(adj)
            }
        }
        return revealed
    }

    private fun resolveTileTreasure(
        tileIndex: Int,
        tileTreasures: MutableList<TileTreasure>,
        tileStates: List<TileState>,
        grid: MutableList<Int?>,
        backpack: MutableList<Int>,
        backpackCapacity: Int,
        bubbleIndex: Int? = null,
        tileObstacles: List<TileObstacle> = emptyList()
    ): TreasureResolution {
        val treasure = tileTreasures.getOrElse(tileIndex) { TileTreasure.NONE }
        if (treasure == TileTreasure.NONE) return TreasureResolution()
        tileTreasures[tileIndex] = TileTreasure.NONE
        return when (treasure) {
            TileTreasure.NONE -> TreasureResolution()
            TileTreasure.COIN_POUCH -> TreasureResolution(coinsGranted = TREASURE_COIN_BONUS, wildFound = false)
            TileTreasure.WILD_CARD -> {
                if (backpack.size < backpackCapacity) {
                    backpack.add(WILD_CARD_LEVEL)
                    TreasureResolution(coinsGranted = 0, wildFound = true)
                } else {
                    val emptyOpen = grid.indices.firstOrNull { idx ->
                        isEmptyOpenCell(tileStates, grid, idx, bubbleIndex, tileObstacles)
                    }
                    if (emptyOpen != null) {
                        grid[emptyOpen] = WILD_CARD_LEVEL
                        TreasureResolution(coinsGranted = 0, wildFound = true)
                    } else {
                        TreasureResolution(coinsGranted = PRICE_WILD_CARD, wildFound = true)
                    }
                }
            }
        }
    }

    private fun normalizedTreasures(state: BoardSaveState): MutableList<TileTreasure> {
        val count = state.cellCount
        return MutableList(count) { idx ->
            state.tileTreasures.getOrElse(idx) { TileTreasure.NONE }
        }
    }

    private fun normalizedObstacles(state: BoardSaveState): MutableList<TileObstacle> {
        val count = state.cellCount
        return MutableList(count) { idx ->
            state.tileObstacles.getOrElse(idx) { TileObstacle.NONE }
        }
    }

    fun moveOrMerge(
        state: BoardSaveState,
        fromIndex: Int,
        toIndex: Int,
        theme: ThemeConfig,
        random: Random = Random.Default
    ): MoveOutcome {
        if (canMerge(state, fromIndex, toIndex, theme.maxLevel)) {
            val fromItem = state.grid[fromIndex] ?: return MoveOutcome.Rejected
            val toItem = state.grid[toIndex] ?: return MoveOutcome.Rejected
            val baseResultLevel = (
                if (fromItem == WILD_CARD_LEVEL) {
                    toItem
                } else if (toItem == WILD_CARD_LEVEL) {
                    fromItem
                } else {
                    fromItem
                }
                ) + 1

            val luckyChance = state.shopUpgrades.luckyDoubleJumpChance
            val wasLuckyJump = luckyChance > 0f &&
                baseResultLevel < theme.maxLevel &&
                random.nextFloat() < luckyChance
            val newLevel = if (wasLuckyJump) baseResultLevel + 1 else baseResultLevel

            val updatedGrid = state.grid.toMutableList()
            updatedGrid[fromIndex] = null
            updatedGrid[toIndex] = newLevel

            val wasSemiLocked = state.tileStates[toIndex] == TileState.SEMI_LOCKED
            val updatedTileStates = state.tileStates.toMutableList()
            val updatedTreasures = normalizedTreasures(state)
            val updatedObstacles = normalizedObstacles(state)
            val updatedBackpack = state.backpack.toMutableList()

            var obstacleBonusCoins = 0
            var obstacleGemsEarned = 0
            var clearedObstacleCount = 0
            var shatteredIce = false

            if (updatedObstacles[toIndex] == TileObstacle.FROZEN_ICE) {
                updatedObstacles[toIndex] = TileObstacle.NONE
                obstacleBonusCoins += 20
                clearedObstacleCount += 1
                shatteredIce = true
            }

            for (adj in orthogonalNeighbors(toIndex, state.boardSize)) {
                when (updatedObstacles[adj]) {
                    TileObstacle.STONE_BOULDER -> {
                        updatedObstacles[adj] = TileObstacle.STONE_CRACKED
                    }
                    TileObstacle.STONE_CRACKED -> {
                        updatedObstacles[adj] = TileObstacle.NONE
                        obstacleBonusCoins += 25
                        obstacleGemsEarned += 1
                        clearedObstacleCount += 1
                    }
                    TileObstacle.CRACKED_CRATE -> {
                        updatedObstacles[adj] = TileObstacle.NONE
                        if (updatedGrid[adj] == null) {
                            updatedGrid[adj] = 2.coerceAtMost(theme.maxLevel)
                        }
                        obstacleBonusCoins += 15
                        clearedObstacleCount += 1
                    }
                    TileObstacle.WEEDS -> {
                        updatedObstacles[adj] = TileObstacle.NONE
                        if (updatedGrid[adj] == null) {
                            updatedGrid[adj] = 1.coerceAtMost(theme.maxLevel)
                        }
                        obstacleBonusCoins += 12
                        clearedObstacleCount += 1
                    }
                    TileObstacle.CATERPILLAR -> {
                        updatedObstacles[adj] = TileObstacle.NONE
                        obstacleBonusCoins += 20
                        clearedObstacleCount += 1
                    }
                    TileObstacle.FROZEN_ICE, TileObstacle.NONE -> Unit
                }
            }

            val caughtBug = state.ladybugIndex != null &&
                (fromIndex == state.ladybugIndex || toIndex == state.ladybugIndex)
            var nextLadybugIndex: Int? = null
            var nextLadybugMovesLeft = 0
            var ladybugBonusCoins = 0
            var nextX3SpawnsLeft = state.x3SpawnsLeft

            if (caughtBug) {
                ladybugBonusCoins = LADYBUG_COIN_BONUS
                nextX3SpawnsLeft += 1
            } else if (state.ladybugIndex != null) {
                val remainingMoves = state.ladybugMovesLeft - 1
                val bugIdx = state.ladybugIndex
                if (remainingMoves > 0 && bugIdx in 0 until state.cellCount && updatedGrid[bugIdx] != null) {
                    nextLadybugIndex = bugIdx
                    nextLadybugMovesLeft = remainingMoves
                }
            }

            var nextBubbleIndex: Int? = null
            var nextBubbleLevel = 0
            var nextBubbleMovesLeft = 0
            var autoPoppedBubbleCoins = 0
            if (state.bubbleIndex != null) {
                val remainingBubbleMoves = state.bubbleMovesLeft - 1
                if (remainingBubbleMoves <= 0) {
                    autoPoppedBubbleCoins = BUBBLE_FREE_POP_COINS
                } else {
                    nextBubbleIndex = state.bubbleIndex
                    nextBubbleLevel = state.bubbleLevel
                    nextBubbleMovesLeft = remainingBubbleMoves
                }
            }

            val revealedIndices: List<Int>
            val treasureRes: TreasureResolution
            if (wasSemiLocked) {
                updatedTileStates[toIndex] = TileState.OPEN
                revealedIndices = revealAdjacentCoveredTiles(
                    tileStates = updatedTileStates,
                    grid = updatedGrid,
                    unlockedIndex = toIndex,
                    boardSize = state.boardSize,
                    maxLevel = theme.maxLevel
                )
                treasureRes = resolveTileTreasure(
                    tileIndex = toIndex,
                    tileTreasures = updatedTreasures,
                    tileStates = updatedTileStates,
                    grid = updatedGrid,
                    backpack = updatedBackpack,
                    backpackCapacity = state.shopUpgrades.backpackCapacity,
                    bubbleIndex = nextBubbleIndex,
                    tileObstacles = updatedObstacles
                )
            } else {
                revealedIndices = emptyList()
                treasureRes = TreasureResolution()
            }

            var spawnedBubbleIndex: Int? = null
            if (nextBubbleIndex == null && newLevel in 4..(theme.maxLevel - 2)) {
                val emptyOpen = (0 until state.cellCount).filter { idx ->
                    isEmptyOpenCell(updatedTileStates, updatedGrid, idx, null, updatedObstacles)
                }
                if (emptyOpen.size >= 2 && random.nextFloat() < 0.26f) {
                    val adjEmpty = orthogonalNeighbors(toIndex, state.boardSize).filter { it in emptyOpen }
                    val chosenCell = if (adjEmpty.isNotEmpty()) {
                        adjEmpty[random.nextInt(adjEmpty.size)]
                    } else {
                        emptyOpen[random.nextInt(emptyOpen.size)]
                    }
                    nextBubbleIndex = chosenCell
                    nextBubbleLevel = newLevel
                    nextBubbleMovesLeft = 10
                    spawnedBubbleIndex = chosenCell
                }
            }

            val baseCoins = if (wasSemiLocked) newLevel * 3 + 5 else newLevel * 2
            val scaledCoins = (baseCoins * state.shopUpgrades.coinMultiplier)
                .roundToInt()
                .coerceAtLeast(1) + treasureRes.coinsGranted + ladybugBonusCoins + obstacleBonusCoins
            val progressGain = if (wasSemiLocked) 3 else 1

            val isNewDiscovery = newLevel > state.highestDiscoveredLevel
            val newHighest = maxOf(state.highestDiscoveredLevel, newLevel)
            val isSpecialDiscovery = isNewDiscovery && theme.specialDiscoveryLevel == newLevel

            val nextTutorialStep = if (state.tutorialStep == TutorialStep.DRAG_MERGE && newLevel >= 2) {
                TutorialStep.DELIVER_ORDER
            } else {
                state.tutorialStep
            }

            val updatedState = state.copy(
                grid = updatedGrid,
                tileStates = updatedTileStates,
                tileTreasures = updatedTreasures,
                tileObstacles = updatedObstacles,
                backpack = updatedBackpack,
                highestDiscoveredLevel = newHighest,
                tutorialStep = nextTutorialStep,
                coins = state.coins + scaledCoins + autoPoppedBubbleCoins,
                gems = state.gems + obstacleGemsEarned,
                stageProgress = state.stageProgress + progressGain,
                stageMovesUsed = state.stageMovesUsed + if (canClaimStageReward(state)) 0 else 1,
                dailyHarvestProgress = state.dailyHarvestProgress + 1,
                x3SpawnsLeft = nextX3SpawnsLeft,
                totalMerges = state.totalMerges + 1,
                mergeCounts = state.mergeCounts + (newLevel to ((state.mergeCounts[newLevel] ?: 0) + 1)),
                ladybugIndex = nextLadybugIndex,
                ladybugMovesLeft = nextLadybugMovesLeft,
                bubbleIndex = nextBubbleIndex,
                bubbleLevel = nextBubbleLevel,
                bubbleMovesLeft = nextBubbleMovesLeft
            )

            return MoveOutcome.Merged(
                newState = updatedState,
                fromIndex = fromIndex,
                toIndex = toIndex,
                newLevel = newLevel,
                isNewDiscovery = isNewDiscovery,
                isSpecialDiscovery = isSpecialDiscovery,
                unlockedSemiLocked = wasSemiLocked,
                revealedIndices = revealedIndices,
                coinsEarned = scaledCoins,
                wasLuckyJump = wasLuckyJump,
                treasureWildFound = treasureRes.wildFound,
                treasureCoinsFound = treasureRes.coinsGranted,
                caughtLadybug = caughtBug,
                spawnedBubbleIndex = spawnedBubbleIndex,
                autoPoppedBubbleCoins = autoPoppedBubbleCoins,
                clearedObstacleCount = clearedObstacleCount,
                gemsEarned = obstacleGemsEarned,
                shatteredIce = shatteredIce
            )
        }

        if (canMoveToEmpty(state, fromIndex, toIndex)) {
            val item = state.grid[fromIndex] ?: return MoveOutcome.Rejected
            val updatedGrid = state.grid.toMutableList()
            updatedGrid[fromIndex] = null
            updatedGrid[toIndex] = item
            val movedLadybugIndex = if (state.ladybugIndex == fromIndex) toIndex else state.ladybugIndex
            return MoveOutcome.Moved(
                newState = state.copy(
                    grid = updatedGrid,
                    stageMovesUsed = state.stageMovesUsed + if (canClaimStageReward(state)) 0 else 1,
                    ladybugIndex = movedLadybugIndex
                ),
                fromIndex = fromIndex,
                toIndex = toIndex
            )
        }

        return MoveOutcome.Rejected
    }

    fun spawnFromGenerator(
        state: BoardSaveState,
        theme: ThemeConfig,
        random: Random = Random.Default,
        nowEpochMs: Long = System.currentTimeMillis(),
        zen: Boolean = false
    ): SpawnOutcome {
        val emptyOpen = (0 until state.cellCount).filter { idx ->
            isEmptyOpenCell(state, idx)
        }

        if (emptyOpen.isEmpty()) {
            val pair = findAnyValidPair(state, theme.maxLevel)
            return if (pair != null) {
                SpawnOutcome.BoardFullWithPair(pair)
            } else {
                SpawnOutcome.BoardFullNoPairs(
                    orderReady = state.orders.indices.any { canDeliverOrder(state, it) }
                )
            }
        }

        val energyCost = when {
            zen -> 0
            state.x3SpawnsLeft > 0 -> 0
            state.spawnMultiplier == 2 && state.coins >= MULTIPLIER_X2_COST -> 2
            else -> 1
        }
        if (state.energy < energyCost) {
            return SpawnOutcome.OutOfEnergy
        }

        val targetCell = emptyOpen[random.nextInt(emptyOpen.size)]
        val basketLevel = state.shopUpgrades.basketLevel

        val spawnedLevel: Int
        val updatedCoins: Int
        val updatedMultiplier: Int
        val updatedX3SpawnsLeft: Int

        when {
            state.x3SpawnsLeft > 0 -> {
                spawnedLevel = (if (random.nextFloat() < 0.70f) 3 else 4).coerceAtMost(theme.maxLevel)
                updatedCoins = state.coins
                updatedMultiplier = state.spawnMultiplier
                updatedX3SpawnsLeft = state.x3SpawnsLeft - 1
            }
            state.spawnMultiplier == 2 && state.coins >= MULTIPLIER_X2_COST -> {
                val level4Chance = (basketLevel * 0.08f).coerceAtMost(0.40f)
                val level3Chance = (0.55f + basketLevel * 0.02f).coerceAtMost(0.75f)
                val roll = random.nextFloat()
                spawnedLevel = when {
                    roll < level4Chance -> 4
                    roll < level4Chance + level3Chance -> 3
                    else -> 2
                }.coerceAtMost(theme.maxLevel)
                updatedCoins = state.coins - MULTIPLIER_X2_COST
                updatedMultiplier = if (updatedCoins >= MULTIPLIER_X2_COST) 2 else 1
                updatedX3SpawnsLeft = 0
            }
            else -> {
                val level3Chance = (basketLevel * 0.04f).coerceAtMost(0.50f)
                val level2Chance = if (state.highestDiscoveredLevel >= 3 || basketLevel > 0) {
                    (0.20f + basketLevel * 0.08f).coerceAtMost(0.80f)
                } else {
                    0f
                }
                val roll = random.nextFloat()
                spawnedLevel = when {
                    roll < level3Chance -> 3
                    roll < level3Chance + level2Chance -> 2
                    else -> 1
                }.coerceAtMost(theme.maxLevel)
                updatedCoins = state.coins
                updatedMultiplier = 1
                updatedX3SpawnsLeft = 0
            }
        }

        val updatedGrid = state.grid.toMutableList()
        updatedGrid[targetCell] = spawnedLevel
        val updatedHighest = maxOf(state.highestDiscoveredLevel, spawnedLevel)

        var nextLadybugIndex: Int? = null
        var nextLadybugMovesLeft = 0
        if (state.ladybugIndex != null) {
            val remaining = state.ladybugMovesLeft - 1
            val bugIdx = state.ladybugIndex
            if (remaining > 0 && bugIdx in 0 until state.cellCount && updatedGrid[bugIdx] != null) {
                nextLadybugIndex = bugIdx
                nextLadybugMovesLeft = remaining
            }
        }

        var nextBubbleIndex: Int? = null
        var nextBubbleLevel = 0
        var nextBubbleMovesLeft = 0
        var autoPoppedBubbleCoins = 0
        if (state.bubbleIndex != null) {
            val remaining = state.bubbleMovesLeft - 1
            if (remaining <= 0) {
                autoPoppedBubbleCoins = BUBBLE_FREE_POP_COINS
            } else {
                nextBubbleIndex = state.bubbleIndex
                nextBubbleLevel = state.bubbleLevel
                nextBubbleMovesLeft = remaining
            }
        }

        var spawnedLadybugIndex: Int? = null
        if (nextLadybugIndex == null && state.totalMerges >= 3) {
            val ladybugCandidates = (0 until state.cellCount).filter { idx ->
                state.tileStates[idx] == TileState.OPEN &&
                    state.tileObstacles.getOrElse(idx) { TileObstacle.NONE } == TileObstacle.NONE &&
                    idx != nextBubbleIndex &&
                    (updatedGrid[idx] ?: 0) in 1 until theme.maxLevel
            }
            if (ladybugCandidates.isNotEmpty() && random.nextFloat() < 0.16f) {
                val chosenBugCell = ladybugCandidates[random.nextInt(ladybugCandidates.size)]
                nextLadybugIndex = chosenBugCell
                nextLadybugMovesLeft = 8
                spawnedLadybugIndex = chosenBugCell
            }
        }

        val nextEnergy = (state.energy - energyCost).coerceAtLeast(0)
        val nextEnergyTimestamp = when {
            energyCost == 0 -> state.lastEnergyTimestampMs
            nextEnergy >= state.maxEnergy -> 0L
            state.energy >= state.maxEnergy || state.lastEnergyTimestampMs <= 0L -> nowEpochMs
            else -> state.lastEnergyTimestampMs
        }

        return SpawnOutcome.Spawned(
            newState = state.copy(
                grid = updatedGrid,
                highestDiscoveredLevel = updatedHighest,
                coins = updatedCoins + autoPoppedBubbleCoins,
                energy = nextEnergy,
                lastEnergyTimestampMs = nextEnergyTimestamp,
                spawnMultiplier = updatedMultiplier,
                x3SpawnsLeft = updatedX3SpawnsLeft,
                ladybugIndex = nextLadybugIndex,
                ladybugMovesLeft = nextLadybugMovesLeft,
                bubbleIndex = nextBubbleIndex,
                bubbleLevel = nextBubbleLevel,
                bubbleMovesLeft = nextBubbleMovesLeft
            ),
            index = targetCell,
            level = spawnedLevel,
            spawnedLadybugIndex = spawnedLadybugIndex,
            autoPoppedBubbleCoins = autoPoppedBubbleCoins
        )
    }

    fun syncOfflineEnergyAndDaily(
        state: BoardSaveState,
        nowEpochMs: Long,
        currentEpochDay: Long
    ): BoardSaveState {
        val dailyReset = state.dailyEpochDay != 0L && currentEpochDay > state.dailyEpochDay
        val nextDailyProgress = if (dailyReset) 0 else state.dailyHarvestProgress
        val nextEpochDay = if (state.dailyEpochDay == 0L || dailyReset) currentEpochDay else state.dailyEpochDay

        val nextEnergy: Int
        val nextTimestamp: Long
        if (state.energy >= state.maxEnergy) {
            nextEnergy = state.energy
            nextTimestamp = 0L
        } else if (state.lastEnergyTimestampMs <= 0L) {
            nextEnergy = state.energy
            nextTimestamp = nowEpochMs
        } else if (nowEpochMs > state.lastEnergyTimestampMs) {
            val elapsed = nowEpochMs - state.lastEnergyTimestampMs
            val gained = (elapsed / ENERGY_REGEN_INTERVAL_MS).toInt()
            if (gained > 0) {
                nextEnergy = (state.energy + gained).coerceAtMost(state.maxEnergy)
                val remainder = elapsed % ENERGY_REGEN_INTERVAL_MS
                nextTimestamp = if (nextEnergy >= state.maxEnergy) 0L else nowEpochMs - remainder
            } else {
                nextEnergy = state.energy
                nextTimestamp = state.lastEnergyTimestampMs
            }
        } else {
            nextEnergy = state.energy
            nextTimestamp = state.lastEnergyTimestampMs
        }

        return if (nextEnergy == state.energy &&
            nextTimestamp == state.lastEnergyTimestampMs &&
            nextDailyProgress == state.dailyHarvestProgress &&
            nextEpochDay == state.dailyEpochDay
        ) {
            state
        } else {
            state.copy(
                energy = nextEnergy,
                lastEnergyTimestampMs = nextTimestamp,
                dailyHarvestProgress = nextDailyProgress,
                dailyEpochDay = nextEpochDay
            )
        }
    }

    fun refillEnergyWithCoins(state: BoardSaveState): BoardSaveState? {
        if (state.coins < ENERGY_REFILL_COINS_COST) return null
        if (state.energy >= state.maxEnergy) return null
        val newCoins = state.coins - ENERGY_REFILL_COINS_COST
        val nextEnergy = (state.energy + 25).coerceAtMost(state.maxEnergy)
        return state.copy(
            coins = newCoins,
            energy = nextEnergy,
            lastEnergyTimestampMs = if (nextEnergy >= state.maxEnergy) 0L else state.lastEnergyTimestampMs,
            spawnMultiplier = if (newCoins >= MULTIPLIER_X2_COST) state.spawnMultiplier else 1
        )
    }

    fun refillEnergyWithGems(state: BoardSaveState): BoardSaveState? {
        if (state.gems < ENERGY_REFILL_GEMS_COST) return null
        if (state.energy >= 100) return null
        val nextEnergy = maxOf(state.maxEnergy, state.energy + 50).coerceAtMost(100)
        return state.copy(
            gems = state.gems - ENERGY_REFILL_GEMS_COST,
            energy = nextEnergy,
            lastEnergyTimestampMs = if (nextEnergy >= state.maxEnergy) 0L else state.lastEnergyTimestampMs
        )
    }

    fun applyBooster(
        state: BoardSaveState,
        type: BoosterType,
        cellIndex: Int,
        theme: ThemeConfig
    ): BoosterOutcome? {
        if (cellIndex !in 0 until state.cellCount) return null
        if (cellIndex == state.bubbleIndex) return null

        val updatedGrid = state.grid.toMutableList()
        val updatedTileStates = state.tileStates.toMutableList()
        val updatedTreasures = normalizedTreasures(state)
        val updatedObstacles = normalizedObstacles(state)
        val updatedBackpack = state.backpack.toMutableList()

        return when (type) {
            BoosterType.SHOVEL -> {
                if (state.shovelBoosterCount <= 0) return null
                val obstacle = updatedObstacles[cellIndex]
                val tileState = updatedTileStates[cellIndex]
                if (obstacle == TileObstacle.NONE && tileState == TileState.OPEN) return null

                var coinsEarned = 0
                var unlockedCell = false
                val affected = linkedSetOf(cellIndex)
                var highest = state.highestDiscoveredLevel

                if (obstacle != TileObstacle.NONE) {
                    updatedObstacles[cellIndex] = TileObstacle.NONE
                    when (obstacle) {
                        TileObstacle.CRACKED_CRATE -> {
                            if (updatedGrid[cellIndex] == null) {
                                val lvl = 2.coerceAtMost(theme.maxLevel)
                                updatedGrid[cellIndex] = lvl
                                highest = maxOf(highest, lvl)
                            }
                        }
                        TileObstacle.WEEDS -> {
                            if (updatedGrid[cellIndex] == null) {
                                updatedGrid[cellIndex] = 1.coerceAtMost(theme.maxLevel)
                            }
                        }
                        else -> Unit
                    }
                    coinsEarned += 25
                } else {
                    updatedTileStates[cellIndex] = TileState.OPEN
                    unlockedCell = true
                    val revealed = revealAdjacentCoveredTiles(
                        tileStates = updatedTileStates,
                        grid = updatedGrid,
                        unlockedIndex = cellIndex,
                        boardSize = state.boardSize,
                        maxLevel = theme.maxLevel
                    )
                    affected.addAll(revealed)
                    val treasureRes = resolveTileTreasure(
                        tileIndex = cellIndex,
                        tileTreasures = updatedTreasures,
                        tileStates = updatedTileStates,
                        grid = updatedGrid,
                        backpack = updatedBackpack,
                        backpackCapacity = state.shopUpgrades.backpackCapacity,
                        bubbleIndex = state.bubbleIndex,
                        tileObstacles = updatedObstacles
                    )
                    coinsEarned += treasureRes.coinsGranted
                }

                val newState = state.copy(
                    grid = updatedGrid,
                    tileStates = updatedTileStates,
                    tileTreasures = updatedTreasures,
                    tileObstacles = updatedObstacles,
                    backpack = updatedBackpack,
                    highestDiscoveredLevel = highest,
                    coins = state.coins + coinsEarned,
                    shovelBoosterCount = state.shovelBoosterCount - 1
                )
                BoosterOutcome(
                    newState = newState,
                    affectedIndices = affected.toList(),
                    coinsEarned = coinsEarned,
                    gemsEarned = 0,
                    unlockedCell = unlockedCell
                )
            }

            BoosterType.WATERING_CAN -> {
                if (state.wateringBoosterCount <= 0) return null
                val tileState = updatedTileStates[cellIndex]
                if (tileState != TileState.OPEN && tileState != TileState.SEMI_LOCKED) return null

                var coinsEarned = 0
                var unlockedCell = false
                val affected = linkedSetOf<Int>()
                var highest = state.highestDiscoveredLevel

                if (tileState == TileState.SEMI_LOCKED) {
                    updatedTileStates[cellIndex] = TileState.OPEN
                    unlockedCell = true
                    affected.add(cellIndex)
                    val revealed = revealAdjacentCoveredTiles(
                        tileStates = updatedTileStates,
                        grid = updatedGrid,
                        unlockedIndex = cellIndex,
                        boardSize = state.boardSize,
                        maxLevel = theme.maxLevel
                    )
                    affected.addAll(revealed)
                    val treasureRes = resolveTileTreasure(
                        tileIndex = cellIndex,
                        tileTreasures = updatedTreasures,
                        tileStates = updatedTileStates,
                        grid = updatedGrid,
                        backpack = updatedBackpack,
                        backpackCapacity = state.shopUpgrades.backpackCapacity,
                        bubbleIndex = state.bubbleIndex,
                        tileObstacles = updatedObstacles
                    )
                    coinsEarned += treasureRes.coinsGranted
                }

                val neighbors = orthogonalNeighbors(cellIndex, state.boardSize)
                for (idx in listOf(cellIndex) + neighbors) {
                    when (updatedObstacles[idx]) {
                        TileObstacle.FROZEN_ICE,
                        TileObstacle.WEEDS,
                        TileObstacle.CATERPILLAR -> {
                            updatedObstacles[idx] = TileObstacle.NONE
                            affected.add(idx)
                            coinsEarned += 10
                        }
                        else -> Unit
                    }
                }

                val sproutLevel = 2.coerceAtMost(theme.maxLevel)
                val emptyNeighbors = neighbors.filter { idx ->
                    isEmptyOpenCell(updatedTileStates, updatedGrid, idx, state.bubbleIndex, updatedObstacles)
                }.take(2)
                for (idx in emptyNeighbors) {
                    updatedGrid[idx] = sproutLevel
                    highest = maxOf(highest, sproutLevel)
                    affected.add(idx)
                }

                val newState = state.copy(
                    grid = updatedGrid,
                    tileStates = updatedTileStates,
                    tileTreasures = updatedTreasures,
                    tileObstacles = updatedObstacles,
                    backpack = updatedBackpack,
                    highestDiscoveredLevel = highest,
                    coins = state.coins + coinsEarned,
                    wateringBoosterCount = state.wateringBoosterCount - 1
                )
                BoosterOutcome(
                    newState = newState,
                    affectedIndices = affected.toList(),
                    coinsEarned = coinsEarned,
                    gemsEarned = 0,
                    unlockedCell = unlockedCell
                )
            }

            BoosterType.FERTILIZER -> {
                if (state.fertilizerBoosterCount <= 0) return null
                if (updatedTileStates[cellIndex] != TileState.OPEN) return null
                if (updatedObstacles[cellIndex] != TileObstacle.NONE) return null
                val currentLevel = updatedGrid[cellIndex] ?: return null
                if (currentLevel !in 1 until theme.maxLevel) return null

                val nextLevel = currentLevel + 1
                updatedGrid[cellIndex] = nextLevel
                val newState = state.copy(
                    grid = updatedGrid,
                    highestDiscoveredLevel = maxOf(state.highestDiscoveredLevel, nextLevel),
                    stageProgress = state.stageProgress + 2,
                    dailyHarvestProgress = state.dailyHarvestProgress + 1,
                    fertilizerBoosterCount = state.fertilizerBoosterCount - 1
                )
                BoosterOutcome(
                    newState = newState,
                    affectedIndices = listOf(cellIndex),
                    coinsEarned = 0,
                    gemsEarned = 0,
                    unlockedCell = false
                )
            }
        }
    }

    fun buyBooster(state: BoardSaveState, type: BoosterType, useGems: Boolean): BoardSaveState? {
        val incrementBooster: (BoardSaveState) -> BoardSaveState = { s ->
            when (type) {
                BoosterType.SHOVEL -> s.copy(shovelBoosterCount = s.shovelBoosterCount + 1)
                BoosterType.WATERING_CAN -> s.copy(wateringBoosterCount = s.wateringBoosterCount + 1)
                BoosterType.FERTILIZER -> s.copy(fertilizerBoosterCount = s.fertilizerBoosterCount + 1)
            }
        }
        return if (useGems) {
            val cost = when (type) {
                BoosterType.SHOVEL -> PRICE_BOOSTER_SHOVEL_GEMS
                BoosterType.WATERING_CAN -> PRICE_BOOSTER_WATERING_GEMS
                BoosterType.FERTILIZER -> PRICE_BOOSTER_FERTILIZER_GEMS
            }
            if (state.gems < cost) return null
            incrementBooster(state.copy(gems = state.gems - cost))
        } else {
            val cost = when (type) {
                BoosterType.SHOVEL -> PRICE_BOOSTER_SHOVEL_COINS
                BoosterType.WATERING_CAN -> PRICE_BOOSTER_WATERING_COINS
                BoosterType.FERTILIZER -> PRICE_BOOSTER_FERTILIZER_COINS
            }
            if (state.coins < cost) return null
            val newCoins = state.coins - cost
            incrementBooster(
                state.copy(
                    coins = newCoins,
                    spawnMultiplier = if (newCoins >= MULTIPLIER_X2_COST) state.spawnMultiplier else 1
                )
            )
        }
    }

    fun buyMagicBubble(state: BoardSaveState): BoardSaveState? {
        val bubbleIdx = state.bubbleIndex ?: return null
        if (bubbleIdx !in 0 until state.cellCount) return null
        if (state.tileStates[bubbleIdx] != TileState.OPEN) return null
        if (state.grid[bubbleIdx] != null) return null
        if (state.bubbleLevel <= 0) return null
        val cost = bubbleBuyCost(state.bubbleLevel)
        if (state.coins < cost) return null

        val updatedGrid = state.grid.toMutableList()
        updatedGrid[bubbleIdx] = state.bubbleLevel
        val newCoins = state.coins - cost
        return state.copy(
            grid = updatedGrid,
            coins = newCoins,
            spawnMultiplier = if (newCoins >= MULTIPLIER_X2_COST) state.spawnMultiplier else 1,
            highestDiscoveredLevel = maxOf(state.highestDiscoveredLevel, state.bubbleLevel),
            bubbleIndex = null,
            bubbleLevel = 0,
            bubbleMovesLeft = 0
        )
    }

    fun popMagicBubbleForCoins(state: BoardSaveState): BoardSaveState? {
        val bubbleIdx = state.bubbleIndex ?: return null
        if (bubbleIdx !in 0 until state.cellCount) return null
        return state.copy(
            coins = state.coins + BUBBLE_FREE_POP_COINS,
            bubbleIndex = null,
            bubbleLevel = 0,
            bubbleMovesLeft = 0
        )
    }

    fun findAnyValidPair(state: BoardSaveState, maxLevel: Int): Pair<Int, Int>? {
        var firstWildOpen: Int? = null
        var firstMergeableOpen: Int? = null
        val openByLevel = mutableMapOf<Int, Int>()

        for (idx in 0 until state.cellCount) {
            if (idx == state.bubbleIndex) continue
            if (!canDragFromCell(state, idx)) continue
            val level = state.grid[idx] ?: continue
            if (level == WILD_CARD_LEVEL) {
                if (firstWildOpen == null) firstWildOpen = idx
                continue
            }
            if (level !in 1 until maxLevel) continue
            if (firstMergeableOpen == null) firstMergeableOpen = idx
            val firstIdx = openByLevel[level]
            if (firstIdx != null) {
                return firstIdx to idx
            }
            openByLevel[level] = idx
        }

        if (firstWildOpen != null && firstMergeableOpen != null) {
            return firstWildOpen to firstMergeableOpen
        }

        var firstMergeableTarget: Int? = null
        for (idx in 0 until state.cellCount) {
            if (idx == state.bubbleIndex) continue
            val tileState = state.tileStates[idx]
            val obs = state.tileObstacles.getOrElse(idx) { TileObstacle.NONE }
            val isMergeTarget = (tileState == TileState.SEMI_LOCKED && obs == TileObstacle.NONE) ||
                (tileState == TileState.OPEN && obs == TileObstacle.FROZEN_ICE)
            if (!isMergeTarget) continue
            val level = state.grid[idx] ?: continue
            if (level !in 1 until maxLevel) continue
            if (firstMergeableTarget == null) firstMergeableTarget = idx
            val matchingOpen = openByLevel[level]
            if (matchingOpen != null) {
                return matchingOpen to idx
            }
        }

        if (firstWildOpen != null && firstMergeableTarget != null) {
            return firstWildOpen to firstMergeableTarget
        }

        return null
    }

    fun countItemsOfLevel(state: BoardSaveState, level: Int): Int =
        (0 until state.cellCount).count { idx ->
            state.tileStates[idx] == TileState.OPEN &&
                state.tileObstacles.getOrElse(idx) { TileObstacle.NONE } == TileObstacle.NONE &&
                state.grid[idx] == level
        }

    fun canDeliverOrder(state: BoardSaveState, orderIndex: Int = 0): Boolean {
        val order = state.orders.getOrNull(orderIndex) ?: return false
        return order.allRequirements
            .groupBy { it.targetLevel }
            .all { (lvl, reqs) ->
                countItemsOfLevel(state, lvl) >= reqs.sumOf { it.requiredCount }
            }
    }

    fun deliverOrder(
        state: BoardSaveState,
        theme: ThemeConfig,
        orderIndex: Int = 0,
        random: Random = Random.Default
    ): DeliverOutcome? {
        val order = state.orders.getOrNull(orderIndex) ?: return null
        if (!canDeliverOrder(state, orderIndex)) return null

        val updatedGrid = state.grid.toMutableList()
        val consumedIndices = mutableListOf<Int>()
        for (req in order.allRequirements) {
            val matching = (0 until state.cellCount)
                .filter { idx ->
                    state.tileStates[idx] == TileState.OPEN &&
                        state.tileObstacles.getOrElse(idx) { TileObstacle.NONE } == TileObstacle.NONE &&
                        updatedGrid[idx] == req.targetLevel
                }
                .take(req.requiredCount)
            if (matching.size < req.requiredCount) return null
            matching.forEach { idx ->
                updatedGrid[idx] = null
                consumedIndices.add(idx)
            }
        }

        val updatedTileStates = state.tileStates.toMutableList()
        val updatedTreasures = normalizedTreasures(state)
        val updatedObstacles = normalizedObstacles(state)
        val updatedBackpack = state.backpack.toMutableList()

        val cellToUnlock = nextCellToUnlock(updatedTileStates, state.boardSize)
        val revealedIndices: List<Int>
        val treasureRes: TreasureResolution
        if (cellToUnlock != null) {
            updatedTileStates[cellToUnlock] = TileState.OPEN
            revealedIndices = revealAdjacentCoveredTiles(
                tileStates = updatedTileStates,
                grid = updatedGrid,
                unlockedIndex = cellToUnlock,
                boardSize = state.boardSize,
                maxLevel = theme.maxLevel
            )
            treasureRes = resolveTileTreasure(
                tileIndex = cellToUnlock,
                tileTreasures = updatedTreasures,
                tileStates = updatedTileStates,
                grid = updatedGrid,
                backpack = updatedBackpack,
                backpackCapacity = state.shopUpgrades.backpackCapacity,
                bubbleIndex = state.bubbleIndex,
                tileObstacles = updatedObstacles
            )
        } else {
            revealedIndices = emptyList()
            treasureRes = TreasureResolution()
        }

        val baseCoins = order.allRequirements.sumOf { req -> req.targetLevel * 10 * req.requiredCount }
        val orderMult = when {
            order.isLoveOrder -> 2.0f
            order.isSpecialOrder -> 1.4f
            else -> 1.0f
        }
        val chapterCoinMult = chapterCoinBonusMultiplier(state.stageIndex)
        val scaledOrderCoins = (baseCoins * orderMult * state.shopUpgrades.coinMultiplier * chapterCoinMult)
            .roundToInt()
            .coerceAtLeast(1)
        val totalCoinsEarned = scaledOrderCoins + treasureRes.coinsGranted
        val gemsEarned = order.gemReward
        val progressGain = when {
            order.isLoveOrder -> 10
            order.isSpecialOrder -> 8
            else -> 5
        }
        val nextX3SpawnsLeft = if (order.isLoveOrder) state.x3SpawnsLeft + 1 else state.x3SpawnsLeft
        val nextLadybugIndex = if (state.ladybugIndex != null && updatedGrid[state.ladybugIndex] != null) {
            state.ladybugIndex
        } else {
            null
        }
        val nextLadybugMovesLeft = if (nextLadybugIndex != null) state.ladybugMovesLeft else 0

        val completedNow = order.isFinalOrder && !state.finalOrderCompleted
        val newFinalCompleted = state.finalOrderCompleted || order.isFinalOrder
        val newCompletedCount = state.completedOrdersCount + 1

        val otherTargets = state.orders
            .filterIndexed { idx, _ -> idx != orderIndex }
            .map { it.targetLevel }
            .toSet()
        val otherCustomerId = state.orders
            .filterIndexed { idx, _ -> idx != orderIndex }
            .firstOrNull()
            ?.customerId
        val slotRole = when {
            newCompletedCount < 2 -> OrderSlotRole.BALANCED
            orderIndex == 0 -> OrderSlotRole.COMFORT
            else -> OrderSlotRole.CHALLENGE
        }

        val nextOrder = generateNextOrder(
            grid = updatedGrid,
            tileStates = updatedTileStates,
            highestDiscovered = state.highestDiscoveredLevel,
            completedOrders = newCompletedCount,
            finalCompleted = newFinalCompleted,
            maxLevel = theme.maxLevel,
            random = random,
            excludedLevels = otherTargets,
            themeId = theme.id,
            stageIndex = state.stageIndex,
            slotRole = slotRole,
            excludeCustomerId = otherCustomerId
        )

        val updatedOrders = state.orders.toMutableList().apply {
            this[orderIndex] = nextOrder
        }

        val newTutorialStep = if (state.tutorialStep == TutorialStep.DELIVER_ORDER) {
            TutorialStep.DONE
        } else {
            state.tutorialStep
        }

        val nextEnergy = if (state.energy >= state.maxEnergy) {
            state.energy
        } else {
            (state.energy + 5).coerceAtMost(state.maxEnergy)
        }
        val nextEnergyTimestamp = if (nextEnergy >= state.maxEnergy) 0L else state.lastEnergyTimestampMs

        val newState = state.copy(
            grid = updatedGrid,
            tileStates = updatedTileStates,
            tileTreasures = updatedTreasures,
            backpack = updatedBackpack,
            orders = updatedOrders,
            completedOrdersCount = newCompletedCount,
            finalOrderCompleted = newFinalCompleted,
            tutorialStep = newTutorialStep,
            coins = state.coins + totalCoinsEarned,
            gems = state.gems + gemsEarned,
            energy = nextEnergy,
            lastEnergyTimestampMs = nextEnergyTimestamp,
            stageProgress = state.stageProgress + progressGain,
            x3SpawnsLeft = nextX3SpawnsLeft,
            ladybugIndex = nextLadybugIndex,
            ladybugMovesLeft = nextLadybugMovesLeft
        )

        return DeliverOutcome(
            newState = newState,
            consumedIndices = consumedIndices,
            unlockedCellIndex = cellToUnlock,
            revealedIndices = revealedIndices,
            coinsEarned = totalCoinsEarned,
            completedFinalOrderNow = completedNow,
            treasureCoinsFound = treasureRes.coinsGranted,
            treasureWildFound = treasureRes.wildFound,
            completedLoveOrder = order.isLoveOrder,
            gemsEarned = gemsEarned
        )
    }

    fun storeInBackpack(state: BoardSaveState, fromIndex: Int): BoardSaveState {
        if (!canDragFromCell(state, fromIndex)) return state
        val itemLevel = state.grid[fromIndex] ?: return state
        if (state.backpack.size >= state.shopUpgrades.backpackCapacity) return state

        val updatedGrid = state.grid.toMutableList()
        updatedGrid[fromIndex] = null
        return state.copy(
            grid = updatedGrid,
            backpack = state.backpack + itemLevel
        )
    }

    fun retrieveFromBackpack(
        state: BoardSaveState,
        backpackIndex: Int,
        targetCellIndex: Int? = null
    ): BoardSaveState {
        if (backpackIndex !in state.backpack.indices) return state
        val destCell = if (targetCellIndex != null) {
            if (!isEmptyOpenCell(state, targetCellIndex)) return state
            targetCellIndex
        } else {
            (0 until state.cellCount).firstOrNull { idx ->
                isEmptyOpenCell(state, idx)
            } ?: return state
        }

        val itemLevel = state.backpack[backpackIndex]
        val updatedGrid = state.grid.toMutableList()
        updatedGrid[destCell] = itemLevel
        val updatedBackpack = state.backpack.toMutableList().apply { removeAt(backpackIndex) }

        return state.copy(
            grid = updatedGrid,
            backpack = updatedBackpack
        )
    }

    fun toggleMultiplier(state: BoardSaveState): BoardSaveState {
        val nextMultiplier = if (state.spawnMultiplier == 1) {
            if (state.coins >= MULTIPLIER_X2_COST) 2 else 1
        } else {
            1
        }
        return if (nextMultiplier == state.spawnMultiplier) state else state.copy(spawnMultiplier = nextMultiplier)
    }

    fun canClaimStageReward(state: BoardSaveState): Boolean =
        state.stageProgress >= state.stageTarget

    fun replayBoard(theme: ThemeConfig, index: Int): BoardSaveState {
        require(index in 0 until TOTAL_STAGES)
        val layout = buildStageLayout(index, theme)
        return createInitialBoardState(theme, tutorialAlreadyDone = true).copy(
            boardSize = layout.boardSize, grid = layout.grid, tileStates = layout.tileStates,
            tileTreasures = layout.tileTreasures, tileObstacles = layout.tileObstacles,
            stageIndex = index, stageTarget = stageTargetFor(index), stageParMoves = stageParMovesFor(index)
        )
    }

    fun recordReplay(campaign: BoardSaveState, replay: BoardSaveState): BoardSaveState {
        val number = replay.stageIndex + 1
        require(campaign.themeId == replay.themeId && canClaimStageReward(replay))
        require(number in 1..TOTAL_STAGES && (number <= campaign.stageIndex || number in campaign.stageStars))
        val stars = starsForMoves(replay.stageMovesUsed, replay.stageParMoves)
        val best = campaign.stageStars + (number to maxOf(stars, campaign.stageStars[number] ?: 0))
        return campaign.copy(stageStars = best, totalStarsEarned = totalStarsFromMap(best, campaign.totalStarsEarned))
    }

    fun claimStageReward(
        state: BoardSaveState,
        theme: ThemeConfig,
        random: Random = Random.Default
    ): StageClaimOutcome? {
        if (!canClaimStageReward(state)) return null

        val completedStageNumber = state.stageIndex + 1
        val stars = starsForMoves(state.stageMovesUsed, state.stageParMoves)
        val gemsEarned = stars
        val bonusBooster: BoosterType? = if (stars == 3) {
            BoosterType.entries[state.stageIndex.mod(BoosterType.entries.size)]
        } else {
            null
        }

        val carriedItems = (0 until state.cellCount)
            .asSequence()
            .filter { idx ->
                state.tileStates[idx] == TileState.OPEN &&
                    state.tileObstacles.getOrElse(idx) { TileObstacle.NONE } == TileObstacle.NONE
            }
            .mapNotNull { idx -> state.grid[idx] }
            .filter { level -> level == WILD_CARD_LEVEL || level >= 2 }
            .sortedWith(
                compareBy<Int> { if (it == WILD_CARD_LEVEL) 0 else 1 }
                    .thenByDescending { it }
            )
            .toList()

        val nextStageIndex = (state.stageIndex + 1) % TOTAL_STAGES
        val layout = buildStageLayout(nextStageIndex, theme)
        val newGrid = layout.grid.toMutableList()

        val emptyOpen = (0 until layout.boardSize * layout.boardSize).filter { idx ->
            isEmptyOpenCell(layout.tileStates, newGrid, idx, null, layout.tileObstacles)
        }
        val maxCarrySlots = (emptyOpen.size - 2).coerceAtLeast(0)
        val toPlace = carriedItems.take(maxCarrySlots)
        val unplaced = carriedItems.drop(maxCarrySlots)

        toPlace.forEachIndexed { i, level ->
            newGrid[emptyOpen[i]] = level
        }

        val freeBackpackSlots = (state.shopUpgrades.backpackCapacity - state.backpack.size).coerceAtLeast(0)
        val spillToBackpack = unplaced.take(freeBackpackSlots)
        val soldOverflow = unplaced.drop(freeBackpackSlots)
        val updatedBackpack = if (spillToBackpack.isNotEmpty()) state.backpack + spillToBackpack else state.backpack

        val sellCoins = soldOverflow.sumOf { level ->
            if (level == WILD_CARD_LEVEL) 30 else level * 4
        }
        val bonusCoins = stageBonusCoinsFor(state.stageIndex) + sellCoins
        val newCoins = state.coins + bonusCoins

        val order0 = generateNextOrder(
            grid = newGrid,
            tileStates = layout.tileStates,
            highestDiscovered = state.highestDiscoveredLevel,
            completedOrders = state.completedOrdersCount,
            finalCompleted = state.finalOrderCompleted,
            maxLevel = theme.maxLevel,
            random = random,
            themeId = theme.id,
            stageIndex = nextStageIndex,
            slotRole = OrderSlotRole.COMFORT
        )
        val order1 = generateNextOrder(
            grid = newGrid,
            tileStates = layout.tileStates,
            highestDiscovered = state.highestDiscoveredLevel,
            completedOrders = state.completedOrdersCount + 1,
            finalCompleted = state.finalOrderCompleted || order0.isFinalOrder,
            maxLevel = theme.maxLevel,
            random = random,
            excludedLevels = setOf(order0.targetLevel),
            themeId = theme.id,
            stageIndex = nextStageIndex,
            slotRole = OrderSlotRole.CHALLENGE,
            excludeCustomerId = order0.customerId
        )

        val nextEnergy = if (state.energy >= state.maxEnergy) {
            state.energy
        } else {
            (state.energy + 20).coerceAtMost(state.maxEnergy)
        }
        val nextEnergyTimestamp = if (nextEnergy >= state.maxEnergy) 0L else state.lastEnergyTimestampMs
        val prevBestStars = state.stageStars[completedStageNumber] ?: 0
        val nextStageStars = state.stageStars + (completedStageNumber to maxOf(prevBestStars, stars))

        val newState = state.copy(
            boardSize = layout.boardSize,
            grid = newGrid,
            tileStates = layout.tileStates,
            tileTreasures = layout.tileTreasures,
            tileObstacles = layout.tileObstacles,
            backpack = updatedBackpack,
            orders = listOf(order0, order1),
            coins = newCoins,
            gems = state.gems + gemsEarned,
            energy = nextEnergy,
            lastEnergyTimestampMs = nextEnergyTimestamp,
            stageIndex = nextStageIndex,
            stageProgress = 0,
            stageTarget = stageTargetFor(nextStageIndex),
            stageMovesUsed = 0,
            stageParMoves = stageParMovesFor(nextStageIndex),
            totalStarsEarned = totalStarsFromMap(nextStageStars, state.totalStarsEarned + (stars - prevBestStars).coerceAtLeast(0)),
            lastStageStars = stars,
            stageStars = nextStageStars,
            shovelBoosterCount = state.shovelBoosterCount + if (bonusBooster == BoosterType.SHOVEL) 1 else 0,
            wateringBoosterCount = state.wateringBoosterCount + if (bonusBooster == BoosterType.WATERING_CAN) 1 else 0,
            fertilizerBoosterCount = state.fertilizerBoosterCount + if (bonusBooster == BoosterType.FERTILIZER) 1 else 0,
            freeWheelSpins = state.freeWheelSpins + 1,
            spawnMultiplier = if (newCoins >= MULTIPLIER_X2_COST) state.spawnMultiplier else 1,
            tutorialStep = TutorialStep.DONE,
            ladybugIndex = null,
            ladybugMovesLeft = 0,
            bubbleIndex = null,
            bubbleLevel = 0,
            bubbleMovesLeft = 0
        )

        return StageClaimOutcome(
            newState = newState,
            completedStageNumber = completedStageNumber,
            bonusCoins = bonusCoins,
            carriedItemsCount = toPlace.size,
            starsEarned = stars,
            gemsEarned = gemsEarned,
            bonusBooster = bonusBooster
        )
    }

    fun claimDailyHarvestChest(
        state: BoardSaveState,
        random: Random = Random.Default
    ): DailyChestOutcome? {
        if (state.dailyHarvestProgress < state.dailyHarvestTarget) return null
        val coinsEarned = 120
        val gemsEarned = 3
        val bonusBooster = BoosterType.entries[random.nextInt(BoosterType.entries.size)]
        val newState = state.copy(
            coins = state.coins + coinsEarned,
            gems = state.gems + gemsEarned,
            dailyHarvestProgress = (state.dailyHarvestProgress - state.dailyHarvestTarget).coerceAtLeast(0),
            shovelBoosterCount = state.shovelBoosterCount + if (bonusBooster == BoosterType.SHOVEL) 1 else 0,
            wateringBoosterCount = state.wateringBoosterCount + if (bonusBooster == BoosterType.WATERING_CAN) 1 else 0,
            fertilizerBoosterCount = state.fertilizerBoosterCount + if (bonusBooster == BoosterType.FERTILIZER) 1 else 0
        )
        return DailyChestOutcome(
            newState = newState,
            coinsEarned = coinsEarned,
            gemsEarned = gemsEarned,
            bonusBooster = bonusBooster
        )
    }

    fun spinWheel(
        state: BoardSaveState,
        payWithCoins: Boolean = false,
        payWithGems: Boolean = false,
        random: Random = Random.Default
    ): WheelSpinOutcome? {
        if (payWithCoins && payWithGems) return null

        var working = when {
            payWithCoins -> {
                if (state.coins < WHEEL_COIN_COST) return null
                state.copy(coins = state.coins - WHEEL_COIN_COST)
            }
            payWithGems -> {
                if (state.gems < WHEEL_GEM_COST) return null
                state.copy(gems = state.gems - WHEEL_GEM_COST)
            }
            else -> {
                if (state.freeWheelSpins <= 0) return null
                state.copy(freeWheelSpins = state.freeWheelSpins - 1)
            }
        }

        // Weighted distribution across all 8 WheelPrizeType slices
        val weights = intArrayOf(20, 20, 14, 12, 12, 12, 6, 4)
        val totalWeight = weights.sum()
        var roll = random.nextInt(totalWeight)
        var sliceIndex = 0
        for (i in weights.indices) {
            if (roll < weights[i]) {
                sliceIndex = i
                break
            }
            roll -= weights[i]
        }
        val prize = WheelPrizeType.entries[sliceIndex]

        working = when (prize) {
            WheelPrizeType.COINS_100 -> working.copy(coins = working.coins + 100)
            WheelPrizeType.ENERGY_25 -> {
                val nextEnergy = (working.energy + 25).coerceAtMost(100)
                working.copy(
                    energy = nextEnergy,
                    lastEnergyTimestampMs = if (nextEnergy >= working.maxEnergy) 0L else working.lastEnergyTimestampMs
                )
            }
            WheelPrizeType.GEMS_3 -> working.copy(gems = working.gems + 3)
            WheelPrizeType.BOOSTER_SHOVEL -> working.copy(shovelBoosterCount = working.shovelBoosterCount + 1)
            WheelPrizeType.BOOSTER_WATERING -> working.copy(wateringBoosterCount = working.wateringBoosterCount + 1)
            WheelPrizeType.BOOSTER_FERTILIZER -> working.copy(fertilizerBoosterCount = working.fertilizerBoosterCount + 1)
            WheelPrizeType.WILD_CARD -> {
                val emptyOpen = (0 until working.cellCount).firstOrNull { idx ->
                    isEmptyOpenCell(working, idx)
                }
                when {
                    emptyOpen != null -> {
                        val updatedGrid = working.grid.toMutableList().apply { this[emptyOpen] = WILD_CARD_LEVEL }
                        working.copy(grid = updatedGrid)
                    }
                    working.backpack.size < working.shopUpgrades.backpackCapacity -> {
                        working.copy(backpack = working.backpack + WILD_CARD_LEVEL)
                    }
                    else -> {
                        working.copy(coins = working.coins + PRICE_WILD_CARD)
                    }
                }
            }
            WheelPrizeType.COINS_250_JACKPOT -> working.copy(coins = working.coins + 250)
        }

        val finalState = working.copy(
            spawnMultiplier = if (working.coins >= MULTIPLIER_X2_COST) working.spawnMultiplier else 1
        )
        return WheelSpinOutcome(
            newState = finalState,
            prize = prize,
            sliceIndex = sliceIndex
        )
    }

    private fun placePurchasedItem(
        state: BoardSaveState,
        itemLevel: Int,
        cost: Int
    ): BoardSaveState? {
        if (cost < 0 || state.coins < cost) return null
        val emptyOpen = (0 until state.cellCount).firstOrNull { idx ->
            isEmptyOpenCell(state, idx)
        }
        val newCoins = state.coins - cost
        val nextMultiplier = if (newCoins >= MULTIPLIER_X2_COST) state.spawnMultiplier else 1

        return if (emptyOpen != null) {
            val updatedGrid = state.grid.toMutableList()
            updatedGrid[emptyOpen] = itemLevel
            state.copy(
                grid = updatedGrid,
                coins = newCoins,
                spawnMultiplier = nextMultiplier,
                highestDiscoveredLevel = if (itemLevel > 0) {
                    maxOf(state.highestDiscoveredLevel, itemLevel)
                } else {
                    state.highestDiscoveredLevel
                }
            )
        } else if (state.backpack.size < state.shopUpgrades.backpackCapacity) {
            state.copy(
                backpack = state.backpack + itemLevel,
                coins = newCoins,
                spawnMultiplier = nextMultiplier,
                highestDiscoveredLevel = if (itemLevel > 0) {
                    maxOf(state.highestDiscoveredLevel, itemLevel)
                } else {
                    state.highestDiscoveredLevel
                }
            )
        } else {
            null
        }
    }

    fun buyWildCard(state: BoardSaveState): BoardSaveState? =
        placePurchasedItem(state, WILD_CARD_LEVEL, PRICE_WILD_CARD)

    fun buySupplyItem(state: BoardSaveState, level: Int, cost: Int): BoardSaveState? {
        if (level < 1) return null
        return placePurchasedItem(state, level, cost)
    }

    fun buyX3Pack(state: BoardSaveState): BoardSaveState? {
        if (state.coins < PRICE_X3_PACK) return null
        val newCoins = state.coins - PRICE_X3_PACK
        return state.copy(
            coins = newCoins,
            spawnMultiplier = if (newCoins >= MULTIPLIER_X2_COST) state.spawnMultiplier else 1,
            x3SpawnsLeft = state.x3SpawnsLeft + X3_PACK_CHARGES
        )
    }

    fun useShovelOnTile(
        state: BoardSaveState,
        cellIndex: Int,
        maxLevel: Int
    ): ShovelOutcome? {
        if (state.coins < PRICE_SHOVEL) return null
        if (cellIndex !in 0 until state.cellCount) return null
        if (state.tileStates[cellIndex] == TileState.OPEN) return null

        val updatedTileStates = state.tileStates.toMutableList()
        val updatedGrid = state.grid.toMutableList()
        val updatedTreasures = normalizedTreasures(state)
        val updatedObstacles = normalizedObstacles(state)
        val updatedBackpack = state.backpack.toMutableList()

        updatedTileStates[cellIndex] = TileState.OPEN
        val revealedIndices = revealAdjacentCoveredTiles(
            tileStates = updatedTileStates,
            grid = updatedGrid,
            unlockedIndex = cellIndex,
            boardSize = state.boardSize,
            maxLevel = maxLevel
        )
        val treasureRes = resolveTileTreasure(
            tileIndex = cellIndex,
            tileTreasures = updatedTreasures,
            tileStates = updatedTileStates,
            grid = updatedGrid,
            backpack = updatedBackpack,
            backpackCapacity = state.shopUpgrades.backpackCapacity,
            bubbleIndex = state.bubbleIndex,
            tileObstacles = updatedObstacles
        )

        val newCoins = state.coins - PRICE_SHOVEL + treasureRes.coinsGranted
        val newState = state.copy(
            grid = updatedGrid,
            tileStates = updatedTileStates,
            tileTreasures = updatedTreasures,
            backpack = updatedBackpack,
            coins = newCoins,
            spawnMultiplier = if (newCoins >= MULTIPLIER_X2_COST) state.spawnMultiplier else 1
        )

        return ShovelOutcome(
            newState = newState,
            revealedIndices = revealedIndices,
            treasureCoinsFound = treasureRes.coinsGranted,
            treasureWildFound = treasureRes.wildFound
        )
    }

    fun upgradeCost(upgrades: ShopUpgrades, type: UpgradeType): Int? = when (type) {
        UpgradeType.BACKPACK -> BACKPACK_UPGRADE_COSTS.getOrNull(upgrades.backpackLevel)
        UpgradeType.BASKET -> BASKET_UPGRADE_COSTS.getOrNull(upgrades.basketLevel)
        UpgradeType.PRICING -> PRICING_UPGRADE_COSTS.getOrNull(upgrades.pricingLevel)
        UpgradeType.LUCKY -> LUCKY_UPGRADE_COSTS.getOrNull(upgrades.luckyMergeLevel)
    }

    fun buyPermanentUpgrade(state: BoardSaveState, type: UpgradeType): BoardSaveState? {
        val cost = upgradeCost(state.shopUpgrades, type) ?: return null
        if (state.coins < cost) return null

        val updatedUpgrades = when (type) {
            UpgradeType.BACKPACK -> state.shopUpgrades.copy(backpackLevel = state.shopUpgrades.backpackLevel + 1)
            UpgradeType.BASKET -> state.shopUpgrades.copy(basketLevel = state.shopUpgrades.basketLevel + 1)
            UpgradeType.PRICING -> state.shopUpgrades.copy(pricingLevel = state.shopUpgrades.pricingLevel + 1)
            UpgradeType.LUCKY -> state.shopUpgrades.copy(luckyMergeLevel = state.shopUpgrades.luckyMergeLevel + 1)
        }
        val newCoins = state.coins - cost
        return state.copy(
            coins = newCoins,
            spawnMultiplier = if (newCoins >= MULTIPLIER_X2_COST) state.spawnMultiplier else 1,
            shopUpgrades = updatedUpgrades
        )
    }

    fun deleteItem(state: BoardSaveState, index: Int): BoardSaveState {
        if (!canDragFromCell(state, index)) return state
        val removedLevel = state.grid[index] ?: return state
        val salvageCoins = if (removedLevel == WILD_CARD_LEVEL) 15 else maxOf(2, removedLevel * 2)
        val updatedGrid = state.grid.toMutableList()
        updatedGrid[index] = null
        return state.copy(
            grid = updatedGrid,
            coins = state.coins + salvageCoins
        )
    }

    fun isBoardFull(state: BoardSaveState): Boolean =
        (0 until state.cellCount).none { idx ->
            isEmptyOpenCell(state, idx)
        }

    private fun buildSpecialExtrasAndGems(
        isSpecial: Boolean,
        stageIndex: Int,
        highestDiscovered: Int,
        maxLevel: Int,
        primaryTargetLevel: Int,
        random: Random
    ): Pair<List<OrderRequirement>, Int> {
        if (!isSpecial || (stageIndex < 2 && highestDiscovered < 3)) {
            return emptyList<OrderRequirement>() to 0
        }
        val desiredExtras = if (stageIndex >= 12) 2 else 1
        val maxExtraLevel = maxOf(highestDiscovered, 3).coerceIn(2, (maxLevel - 1).coerceAtLeast(2))
        val extraPool = (2..maxExtraLevel).filter { it != primaryTargetLevel }.toMutableList()
        val extras = mutableListOf<OrderRequirement>()
        while (extras.size < desiredExtras && extraPool.isNotEmpty()) {
            val pickedIdx = random.nextInt(extraPool.size)
            val extraLvl = extraPool.removeAt(pickedIdx)
            extras.add(OrderRequirement(targetLevel = extraLvl, requiredCount = 1))
        }
        val gemReward = if (extras.isNotEmpty()) {
            if (stageIndex >= 12) 2 else 1
        } else {
            0
        }
        return extras to gemReward
    }

    fun generateNextOrder(
        grid: List<Int?>,
        tileStates: List<TileState>,
        highestDiscovered: Int,
        completedOrders: Int,
        finalCompleted: Boolean,
        maxLevel: Int,
        random: Random = Random.Default,
        excludedLevels: Set<Int> = emptySet(),
        themeId: String = ThemeCatalog.WARZYWNIAK_ID,
        stageIndex: Int = 0,
        slotRole: OrderSlotRole = OrderSlotRole.BALANCED,
        excludeCustomerId: String? = null
    ): OrderState {
        val cellCount = minOf(grid.size, tileStates.size)
        val hasMaxOnBoard = (0 until cellCount).any {
            tileStates[it] == TileState.OPEN && grid[it] == maxLevel
        }

        if (!finalCompleted &&
            maxLevel !in excludedLevels &&
            (highestDiscovered >= maxLevel ||
                (highestDiscovered >= maxLevel - 1 && completedOrders >= maxLevel) ||
                hasMaxOnBoard)
        ) {
            val (customerId, customerQuote, isLove) = CozyCatalog.pickCustomerForOrder(
                themeId = themeId,
                isSpecial = false,
                completedOrdersCount = completedOrders,
                random = random,
                excludeCustomerId = excludeCustomerId
            )
            return OrderState(
                targetLevel = maxLevel,
                requiredCount = 1,
                isFinalOrder = true,
                isSpecialOrder = false,
                customerId = customerId,
                customerQuote = customerQuote,
                isLoveOrder = isLove
            )
        }

        if (finalCompleted) {
            val minTarget = 3.coerceAtMost(maxLevel)
            val maxComfort = minOf(6, maxLevel).coerceAtLeast(minTarget)
            val allCandidates = when (slotRole) {
                OrderSlotRole.COMFORT -> (minTarget..maxComfort).toList()
                OrderSlotRole.CHALLENGE -> ((minOf(5, maxLevel))..maxLevel).toList()
                OrderSlotRole.BALANCED -> (minTarget..maxLevel).toList()
            }
            val candidates = allCandidates.filter { it !in excludedLevels }.ifEmpty {
                (minTarget..maxLevel).filter { it !in excludedLevels }.ifEmpty { allCandidates }
            }
            val targetLevel = candidates.random(random)
            val count = when {
                slotRole == OrderSlotRole.COMFORT -> if (targetLevel <= 3) 2 else 1
                targetLevel <= 3 -> 2
                targetLevel == 4 -> if (random.nextBoolean()) 2 else 1
                else -> 1
            }
            val isSpecial = when (slotRole) {
                OrderSlotRole.COMFORT -> false
                OrderSlotRole.CHALLENGE -> random.nextFloat() < 0.35f
                OrderSlotRole.BALANCED -> random.nextFloat() < 0.25f
            }
            val (extraRequirements, gemReward) = buildSpecialExtrasAndGems(
                isSpecial = isSpecial,
                stageIndex = stageIndex,
                highestDiscovered = highestDiscovered,
                maxLevel = maxLevel,
                primaryTargetLevel = targetLevel,
                random = random
            )
            val (customerId, customerQuote, isLove) = CozyCatalog.pickCustomerForOrder(
                themeId = themeId,
                isSpecial = isSpecial,
                completedOrdersCount = completedOrders,
                random = random,
                excludeCustomerId = excludeCustomerId
            )
            return OrderState(
                targetLevel = targetLevel,
                requiredCount = count,
                isFinalOrder = false,
                isSpecialOrder = isSpecial,
                customerId = customerId,
                customerQuote = customerQuote,
                isLoveOrder = isLove,
                extraRequirements = extraRequirements,
                gemReward = gemReward
            )
        }

        if (completedOrders <= 1) {
            val baseTarget = 2.coerceAtMost(maxLevel)
            val fallbackTarget = 3.coerceAtMost(maxLevel)
            val targetLevel = if (baseTarget !in excludedLevels) {
                baseTarget
            } else if (fallbackTarget !in excludedLevels) {
                fallbackTarget
            } else {
                baseTarget
            }
            val count = if (completedOrders == 0 && targetLevel == 2) 1 else if (targetLevel <= 2) 2 else 1
            val (customerId, customerQuote, isLove) = CozyCatalog.pickCustomerForOrder(
                themeId = themeId,
                isSpecial = false,
                completedOrdersCount = completedOrders,
                random = random,
                excludeCustomerId = excludeCustomerId
            )
            return OrderState(
                targetLevel = targetLevel,
                requiredCount = count,
                customerId = customerId,
                customerQuote = customerQuote,
                isLoveOrder = isLove
            )
        }

        val comfortCap = minOf(6, maxOf(2, highestDiscovered)).coerceIn(2, maxLevel - 1)
        val rawPool = when (slotRole) {
            OrderSlotRole.COMFORT -> (2..comfortCap).toList()
            OrderSlotRole.CHALLENGE -> {
                val mid = highestDiscovered.coerceIn(2, maxLevel - 1)
                val high = (highestDiscovered + 1).coerceIn(
                    2,
                    if (highestDiscovered >= maxLevel - 1) maxLevel else maxLevel - 1
                )
                listOf(mid, high, high)
            }
            OrderSlotRole.BALANCED -> {
                val low = (highestDiscovered - 1).coerceIn(2, maxLevel - 1)
                val mid = highestDiscovered.coerceIn(2, maxLevel - 1)
                val high = (highestDiscovered + 1).coerceIn(
                    2,
                    if (highestDiscovered >= maxLevel - 1) maxLevel else maxLevel - 1
                )
                listOf(low, mid, mid, high)
            }
        }
        val filtered = rawPool.filter { it !in excludedLevels }
        val pool = if (filtered.isNotEmpty()) {
            filtered
        } else {
            val maxCandidate = (highestDiscovered + 1).coerceIn(2, maxLevel)
            (2..maxCandidate).filter { it !in excludedLevels }.ifEmpty { rawPool }
        }
        val targetLevel = pool.random(random)
        val isFinal = !finalCompleted && targetLevel == maxLevel
        val isSpecial = when (slotRole) {
            OrderSlotRole.COMFORT -> false
            OrderSlotRole.CHALLENGE -> !isFinal && completedOrders >= 2 && random.nextFloat() < 0.35f
            OrderSlotRole.BALANCED -> !isFinal && completedOrders >= 2 && random.nextFloat() < 0.25f
        }
        val count = if (isFinal) {
            1
        } else if (targetLevel <= highestDiscovered - 1 && targetLevel <= 4 && random.nextBoolean()) {
            2
        } else {
            1
        }
        val (extraRequirements, gemReward) = buildSpecialExtrasAndGems(
            isSpecial = isSpecial,
            stageIndex = stageIndex,
            highestDiscovered = highestDiscovered,
            maxLevel = maxLevel,
            primaryTargetLevel = targetLevel,
            random = random
        )
        val (customerId, customerQuote, isLove) = CozyCatalog.pickCustomerForOrder(
            themeId = themeId,
            isSpecial = isSpecial,
            completedOrdersCount = completedOrders,
            random = random,
            excludeCustomerId = excludeCustomerId
        )

        return OrderState(
            targetLevel = targetLevel,
            requiredCount = count,
            isFinalOrder = isFinal,
            isSpecialOrder = isSpecial,
            customerId = customerId,
            customerQuote = customerQuote,
            isLoveOrder = isLove,
            extraRequirements = extraRequirements,
            gemReward = gemReward
        )
    }
}
