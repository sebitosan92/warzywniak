package com.example.warzywniak

import com.example.warzywniak.data.CozyCatalog
import com.example.warzywniak.data.ThemeCatalog
import com.example.warzywniak.domain.GameEngine
import com.example.warzywniak.domain.MoveOutcome
import com.example.warzywniak.domain.SpawnOutcome
import com.example.warzywniak.model.BoosterType
import com.example.warzywniak.model.CozyProfileState
import com.example.warzywniak.model.OrderRequirement
import com.example.warzywniak.model.OrderState
import com.example.warzywniak.model.ShopUpgrades
import com.example.warzywniak.model.TileObstacle
import com.example.warzywniak.model.TileState
import com.example.warzywniak.model.TileTreasure
import com.example.warzywniak.model.TutorialStep
import com.example.warzywniak.model.UpgradeType
import com.example.warzywniak.model.WheelPrizeType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import kotlin.random.Random

class GameEngineTest {

    private val warzywniak = ThemeCatalog.byId(ThemeCatalog.WARZYWNIAK_ID)
    private val swiateczna = ThemeCatalog.byId(ThemeCatalog.SWIATECZNA_ID)
    private val kawiarnia = ThemeCatalog.byId(ThemeCatalog.KAWIARNIA_ID)
    private val kwiaciarnia = ThemeCatalog.byId(ThemeCatalog.KWIACIARNIA_ID)

    @Test
    fun initialBoardUsesStage0SixBySixLayoutWithTwoParallelOrders() {
        val state = GameEngine.createInitialBoardState(warzywniak, tutorialAlreadyDone = false)
        assertEquals(6, state.boardSize)
        assertEquals(36, state.cellCount)
        assertEquals(36, state.grid.size)
        assertEquals(36, state.tileStates.size)
        assertEquals(36, state.tileTreasures.size)
        assertEquals(8, state.tileStates.count { it == TileState.OPEN })
        assertEquals(12, state.tileStates.count { it == TileState.SEMI_LOCKED })
        assertEquals(16, state.tileStates.count { it == TileState.COVERED })
        assertEquals(8, state.unlocked.count { it })
        assertEquals(TutorialStep.DRAG_MERGE, state.tutorialStep)

        assertEquals(2, state.orders.size)
        assertTrue(state.currentOrder.isTutorialOrder)
        assertEquals(2, state.orders[0].targetLevel)
        assertEquals(1, state.orders[0].requiredCount)
        assertEquals(3, state.orders[1].targetLevel)
        assertEquals(1, state.orders[1].requiredCount)

        assertEquals(0, state.stageIndex)
        assertEquals(0, state.stageProgress)
        assertEquals(22, state.stageTarget)
        assertEquals(0, state.coins)
        assertEquals(1, state.spawnMultiplier)
        assertEquals(0, state.x3SpawnsLeft)
        assertTrue(state.backpack.isEmpty())

        val c1 = GameEngine.indexOf(3, 2, 6)
        val c2 = GameEngine.indexOf(3, 3, 6)
        assertEquals(1, state.grid[c1])
        assertEquals(1, state.grid[c2])
        assertEquals(
            2,
            (0 until state.cellCount).count {
                state.tileStates[it] == TileState.OPEN && state.grid[it] != null
            }
        )
        for (idx in 0 until state.cellCount) {
            when (state.tileStates[idx]) {
                TileState.SEMI_LOCKED -> assertTrue(state.grid[idx]!! in 1..3)
                TileState.COVERED -> assertTrue(state.grid[idx]!! in 1..4)
                TileState.OPEN -> Unit
            }
        }
    }

    @Test
    fun tutorialMergeAndDeliverUnlocksNewCellAndFinishesTutorial() {
        val initial = GameEngine.createInitialBoardState(warzywniak, tutorialAlreadyDone = false)
        val c1 = GameEngine.indexOf(3, 2, 6)
        val c2 = GameEngine.indexOf(3, 3, 6)

        val mergeOutcome = GameEngine.moveOrMerge(initial, c1, c2, warzywniak)
        assertTrue(mergeOutcome is MoveOutcome.Merged)
        mergeOutcome as MoveOutcome.Merged
        assertEquals(2, mergeOutcome.newLevel)
        assertTrue(mergeOutcome.isNewDiscovery)
        assertFalse(mergeOutcome.unlockedSemiLocked)
        assertFalse(mergeOutcome.wasLuckyJump)
        assertEquals(4, mergeOutcome.coinsEarned)
        assertEquals(4, mergeOutcome.newState.coins)
        assertEquals(1, mergeOutcome.newState.stageProgress)
        assertEquals(1, mergeOutcome.newState.totalMerges)
        assertNull(mergeOutcome.newState.grid[c1])
        assertEquals(2, mergeOutcome.newState.grid[c2])
        assertEquals(TutorialStep.DELIVER_ORDER, mergeOutcome.newState.tutorialStep)
        assertTrue(GameEngine.canDeliverOrder(mergeOutcome.newState, orderIndex = 0))

        val deliverOutcome = GameEngine.deliverOrder(mergeOutcome.newState, warzywniak, orderIndex = 0, random = Random(42))
        assertNotNull(deliverOutcome)
        deliverOutcome!!
        assertNull(deliverOutcome.newState.grid[c2])
        assertEquals(9, deliverOutcome.newState.tileStates.count { it == TileState.OPEN })
        assertNotNull(deliverOutcome.unlockedCellIndex)
        assertTrue(deliverOutcome.revealedIndices.isNotEmpty())
        assertEquals(20, deliverOutcome.coinsEarned)
        assertEquals(24, deliverOutcome.newState.coins)
        assertEquals(6, deliverOutcome.newState.stageProgress)
        assertEquals(TutorialStep.DONE, deliverOutcome.newState.tutorialStep)
        assertEquals(2, deliverOutcome.newState.orders.size)
        assertNotEquals(deliverOutcome.newState.orders[0].targetLevel, deliverOutcome.newState.orders[1].targetLevel)
    }

    @Test
    fun mergeOntoSemiLockedUnlocksTileAndRevealsAdjacentCoveredTiles() {
        val initial = GameEngine.createInitialBoardState(warzywniak, tutorialAlreadyDone = true)
        val openIdx = GameEngine.indexOf(2, 1, 6)
        val semiLockedIdx = GameEngine.indexOf(1, 1, 6)
        val coveredNeighborIdx = GameEngine.indexOf(0, 1, 6)

        assertEquals(TileState.OPEN, initial.tileStates[openIdx])
        assertEquals(TileState.SEMI_LOCKED, initial.tileStates[semiLockedIdx])
        assertEquals(TileState.COVERED, initial.tileStates[coveredNeighborIdx])

        val semiLevel = initial.grid[semiLockedIdx]!!
        val preparedGrid = initial.grid.toMutableList().apply {
            this[openIdx] = semiLevel
        }
        val prepared = initial.copy(grid = preparedGrid)

        // Cannot drag FROM semi-locked onto open, or onto covered
        assertEquals(
            MoveOutcome.Rejected,
            GameEngine.moveOrMerge(prepared, semiLockedIdx, openIdx, warzywniak)
        )
        assertEquals(
            MoveOutcome.Rejected,
            GameEngine.moveOrMerge(prepared, openIdx, coveredNeighborIdx, warzywniak)
        )

        val outcome = GameEngine.moveOrMerge(prepared, openIdx, semiLockedIdx, warzywniak)
        assertTrue(outcome is MoveOutcome.Merged)
        outcome as MoveOutcome.Merged

        val expectedNewLevel = semiLevel + 1
        assertTrue(outcome.unlockedSemiLocked)
        assertEquals(expectedNewLevel, outcome.newLevel)
        assertNull(outcome.newState.grid[openIdx])
        assertEquals(expectedNewLevel, outcome.newState.grid[semiLockedIdx])
        assertEquals(TileState.OPEN, outcome.newState.tileStates[semiLockedIdx])
        assertTrue(coveredNeighborIdx in outcome.revealedIndices)
        assertEquals(TileState.SEMI_LOCKED, outcome.newState.tileStates[coveredNeighborIdx])
        assertNotNull(outcome.newState.grid[coveredNeighborIdx])
        assertEquals(expectedNewLevel * 3 + 5, outcome.coinsEarned)
        assertEquals(3, outcome.newState.stageProgress)
        assertEquals(1, outcome.newState.totalMerges)
    }

    @Test
    fun moveToEmptyLockedOrDifferentItemBehavesProperly() {
        val initial = GameEngine.createInitialBoardState(warzywniak, tutorialAlreadyDone = true)
        val c1 = GameEngine.indexOf(3, 2, 6)
        val emptyOpen = GameEngine.indexOf(2, 2, 6)
        val moved = GameEngine.moveOrMerge(initial, c1, emptyOpen, warzywniak)
        assertTrue(moved is MoveOutcome.Moved)
        moved as MoveOutcome.Moved
        assertNull(moved.newState.grid[c1])
        assertEquals(1, moved.newState.grid[emptyOpen])

        val semiLockedDifferentLevel = (0 until initial.cellCount).first {
            moved.newState.tileStates[it] == TileState.SEMI_LOCKED && moved.newState.grid[it] != 1
        }
        val coveredSameLevel = (0 until initial.cellCount).first {
            moved.newState.tileStates[it] == TileState.COVERED && moved.newState.grid[it] == 1
        }

        assertEquals(MoveOutcome.Rejected, GameEngine.moveOrMerge(moved.newState, emptyOpen, semiLockedDifferentLevel, warzywniak))
        assertEquals(MoveOutcome.Rejected, GameEngine.moveOrMerge(moved.newState, emptyOpen, coveredSameLevel, warzywniak))

        val merged = GameEngine.moveOrMerge(moved.newState, emptyOpen, GameEngine.indexOf(3, 3, 6), warzywniak)
        assertTrue(merged is MoveOutcome.Merged)
        val stateWithLevel2 = (merged as MoveOutcome.Merged).newState
        val withLevel1 = GameEngine.spawnFromGenerator(stateWithLevel2, warzywniak, Random(1)) as SpawnOutcome.Spawned
        val lvl1Idx = withLevel1.index
        val diffOutcome = GameEngine.moveOrMerge(withLevel1.newState, lvl1Idx, GameEngine.indexOf(3, 3, 6), warzywniak)
        assertEquals(MoveOutcome.Rejected, diffOutcome)
    }

    @Test
    fun allFourThemesHave12LevelsAndKwiaciarniaWorksEndToEnd() {
        assertEquals(4, ThemeCatalog.allThemes.size)
        assertEquals(12, warzywniak.items.size)
        assertEquals(12, warzywniak.maxLevel)
        assertEquals((1..12).toList(), warzywniak.items.map { it.level })
        assertEquals("Czosnek", warzywniak.itemForLevel(5)?.name)
        assertEquals("veg_garlic", warzywniak.itemForLevel(5)?.artworkKey)
        assertEquals("Pieczarki", warzywniak.itemForLevel(6)?.name)
        assertEquals("veg_mushroom", warzywniak.itemForLevel(6)?.artworkKey)
        assertEquals("Ogórek", warzywniak.itemForLevel(7)?.name)
        assertEquals("veg_cucumber", warzywniak.itemForLevel(7)?.artworkKey)
        assertEquals("Bakłażan", warzywniak.itemForLevel(8)?.name)
        assertEquals("veg_eggplant", warzywniak.itemForLevel(8)?.artworkKey)
        assertEquals("Arbuz", warzywniak.itemForLevel(11)?.name)
        assertEquals("veg_watermelon", warzywniak.itemForLevel(11)?.artworkKey)
        assertEquals("Złoty kosz warzyw", warzywniak.itemForLevel(12)?.name)
        assertEquals("veg_basket", warzywniak.itemForLevel(12)?.artworkKey)

        assertEquals(12, swiateczna.items.size)
        assertEquals(12, swiateczna.maxLevel)
        assertEquals((1..12).toList(), swiateczna.items.map { it.level })
        assertEquals(11, swiateczna.specialDiscoveryLevel)
        assertEquals("Laska cukrowa", swiateczna.itemForLevel(2)?.name)
        assertEquals("Gorące kakao", swiateczna.itemForLevel(6)?.name)
        assertEquals("Sanie Mikołaja", swiateczna.itemForLevel(11)?.name)
        assertEquals("Pełny worek Mikołaja", swiateczna.itemForLevel(12)?.name)

        assertEquals(12, kawiarnia.items.size)
        assertEquals(12, kawiarnia.maxLevel)
        assertEquals((1..12).toList(), kawiarnia.items.map { it.level })
        assertEquals("Matcha Latte", kawiarnia.itemForLevel(6)?.name)
        assertEquals("Makaroniki", kawiarnia.itemForLevel(7)?.name)
        assertEquals("Kotek przy imbryku", kawiarnia.itemForLevel(11)?.name)
        assertEquals("Królewska kocia uczta", kawiarnia.itemForLevel(12)?.name)

        assertEquals(12, kwiaciarnia.items.size)
        assertEquals(12, kwiaciarnia.maxLevel)
        assertEquals((1..12).toList(), kwiaciarnia.items.map { it.level })
        assertEquals("Kwiaciarnia Różana", kwiaciarnia.name)
        assertEquals("Złota konewka", kwiaciarnia.generatorName)
        assertEquals("gen_watering_can", kwiaciarnia.generatorArtworkKey)
        assertEquals("Nasionko", kwiaciarnia.itemForLevel(1)?.name)
        assertEquals("Różowa róża", kwiaciarnia.itemForLevel(7)?.name)
        assertEquals("Królewski Bukiet Narzeczonej", kwiaciarnia.itemForLevel(12)?.name)
        assertEquals("flw_bridal_bouquet", kwiaciarnia.itemForLevel(12)?.artworkKey)

        assertTrue(ThemeCatalog.isSeasonallyHighlighted(swiateczna, Calendar.DECEMBER))
        assertFalse(ThemeCatalog.isSeasonallyHighlighted(swiateczna, Calendar.JULY))

        val xmasBase = GameEngine.createInitialBoardState(swiateczna, tutorialAlreadyDone = true)
        val a = GameEngine.indexOf(2, 2, xmasBase.boardSize)
        val b = GameEngine.indexOf(2, 3, xmasBase.boardSize)
        val prepGrid = xmasBase.grid.toMutableList().apply {
            this[a] = 10
            this[b] = 10
        }
        val xmasReady = xmasBase.copy(grid = prepGrid, highestDiscoveredLevel = 10)
        val sleighMerge = GameEngine.moveOrMerge(xmasReady, a, b, swiateczna) as MoveOutcome.Merged
        assertEquals(11, sleighMerge.newLevel)
        assertTrue(sleighMerge.isNewDiscovery)
        assertTrue(sleighMerge.isSpecialDiscovery)

        val flowerBase = GameEngine.createInitialBoardState(kwiaciarnia, tutorialAlreadyDone = true)
        assertEquals(ThemeCatalog.KWIACIARNIA_ID, flowerBase.themeId)
        assertTrue(flowerBase.orders.all { it.customerQuote.isNotEmpty() && !it.isLoveOrder })
    }

    @Test
    fun dynamicBoardSizesAndCornerTreasuresAcrossAll50Stages() {
        assertEquals(50, GameEngine.TOTAL_STAGES)
        assertEquals(50, GameEngine.stageTargets.size)
        assertEquals(50, GameEngine.stageBonusCoins.size)

        for (stage in 0 until GameEngine.TOTAL_STAGES) {
            val expectedSize = when (stage) {
                in 0..4 -> 6
                in 5..11 -> 7
                in 12..29 -> 8
                else -> 9
            }
            assertEquals(expectedSize, GameEngine.boardSizeForStage(stage))
            val layout = GameEngine.buildStageLayout(stage, warzywniak)
            assertEquals(expectedSize, layout.boardSize)
            val count = expectedSize * expectedSize
            assertEquals(count, layout.grid.size)
            assertEquals(count, layout.tileStates.size)
            assertEquals(count, layout.tileTreasures.size)
            assertEquals(count, layout.tileObstacles.size)

            val openCount = layout.tileStates.count { it == TileState.OPEN }
            assertTrue("Stage $stage openCount=$openCount", openCount in 8..25)
            assertTrue(layout.tileStates.any { it == TileState.SEMI_LOCKED })
            assertTrue(layout.tileStates.any { it == TileState.COVERED })

            val starterOnes = (0 until count).filter {
                layout.tileStates[it] == TileState.OPEN &&
                    layout.grid[it] == 1 &&
                    layout.tileObstacles[it] == TileObstacle.NONE
            }
            assertEquals("Stage $stage starterOnes", 2, starterOnes.size)
            val r0 = GameEngine.rowOf(starterOnes[0], expectedSize)
            val c0 = GameEngine.colOf(starterOnes[0], expectedSize)
            val r1 = GameEngine.rowOf(starterOnes[1], expectedSize)
            val c1 = GameEngine.colOf(starterOnes[1], expectedSize)
            assertEquals(1, kotlin.math.abs(r0 - r1) + kotlin.math.abs(c0 - c1))

            val cleanEmptyOpen = (0 until count).count { idx ->
                layout.tileStates[idx] == TileState.OPEN &&
                    layout.grid[idx] == null &&
                    layout.tileObstacles[idx] == TileObstacle.NONE
            }
            when (stage) {
                0 -> {
                    assertTrue(layout.tileObstacles.all { it == TileObstacle.NONE })
                    assertTrue(cleanEmptyOpen >= 6)
                }
                in 1..4 -> {
                    val obsCount = layout.tileObstacles.count { it != TileObstacle.NONE }
                    assertTrue("Stage $stage obsCount=$obsCount", obsCount in 2..3)
                    assertTrue(
                        layout.tileObstacles.all {
                            it == TileObstacle.NONE || it == TileObstacle.WEEDS || it == TileObstacle.CRACKED_CRATE
                        }
                    )
                    assertTrue("Stage $stage cleanEmpty=$cleanEmptyOpen", cleanEmptyOpen >= 5)
                }
                else -> {
                    val obsCount = layout.tileObstacles.count { it != TileObstacle.NONE }
                    assertTrue("Stage $stage obsCount=$obsCount", obsCount >= 3)
                    assertTrue("Stage $stage cleanEmpty=$cleanEmptyOpen", cleanEmptyOpen >= 6)
                }
            }

            when (stage) {
                in 0..2 -> {
                    assertTrue(layout.tileTreasures.all { it == TileTreasure.NONE })
                }
                in 3..6 -> {
                    assertEquals(TileTreasure.COIN_POUCH, layout.tileTreasures[0])
                    assertEquals(TileTreasure.COIN_POUCH, layout.tileTreasures[count - 1])
                    assertEquals(2, layout.tileTreasures.count { it != TileTreasure.NONE })
                }
                in 7..10 -> {
                    assertEquals(TileTreasure.COIN_POUCH, layout.tileTreasures[0])
                    assertEquals(TileTreasure.COIN_POUCH, layout.tileTreasures[expectedSize - 1])
                    assertEquals(TileTreasure.COIN_POUCH, layout.tileTreasures[count - expectedSize])
                    assertEquals(TileTreasure.WILD_CARD, layout.tileTreasures[count - 1])
                    assertEquals(4, layout.tileTreasures.count { it != TileTreasure.NONE })
                }
                in 11..29 -> {
                    assertEquals(TileTreasure.WILD_CARD, layout.tileTreasures[0])
                    assertEquals(TileTreasure.WILD_CARD, layout.tileTreasures[count - 1])
                    assertEquals(TileTreasure.COIN_POUCH, layout.tileTreasures[expectedSize - 1])
                    assertEquals(TileTreasure.COIN_POUCH, layout.tileTreasures[count - expectedSize])
                    assertEquals(4, layout.tileTreasures.count { it != TileTreasure.NONE })
                }
                else -> {
                    assertEquals(TileTreasure.WILD_CARD, layout.tileTreasures[0])
                    assertEquals(TileTreasure.WILD_CARD, layout.tileTreasures[expectedSize - 1])
                    assertEquals(TileTreasure.WILD_CARD, layout.tileTreasures[count - 1])
                    assertEquals(TileTreasure.COIN_POUCH, layout.tileTreasures[count - expectedSize])
                    assertEquals(4, layout.tileTreasures.count { it != TileTreasure.NONE })
                }
            }
        }
    }

    @Test
    fun wildCardMergesWithOpenAndSemiLockedItemsRespectingMaxLevel() {
        val base = GameEngine.createInitialBoardState(warzywniak, tutorialAlreadyDone = true)
        val openA = GameEngine.indexOf(2, 1, 6)
        val openB = GameEngine.indexOf(2, 2, 6)
        val openMax = GameEngine.indexOf(2, 3, 6)
        val semiIdx = GameEngine.indexOf(1, 1, 6)
        val semiLevel = base.grid[semiIdx]!!

        val grid = base.grid.toMutableList().apply {
            this[openA] = GameEngine.WILD_CARD_LEVEL
            this[openB] = 4
            this[openMax] = warzywniak.maxLevel
            this[GameEngine.indexOf(3, 2, 6)] = GameEngine.WILD_CARD_LEVEL
            this[GameEngine.indexOf(3, 3, 6)] = null
        }
        val state = base.copy(grid = grid)

        // WILD onto OPEN item
        assertTrue(GameEngine.canMerge(state, openA, openB, warzywniak.maxLevel))
        val mergeForward = GameEngine.moveOrMerge(state, openA, openB, warzywniak) as MoveOutcome.Merged
        assertEquals(5, mergeForward.newLevel)
        assertNull(mergeForward.newState.grid[openA])
        assertEquals(5, mergeForward.newState.grid[openB])

        // Normal item onto OPEN WILD
        val secondWild = GameEngine.indexOf(3, 2, 6)
        assertTrue(GameEngine.canMerge(mergeForward.newState, openB, secondWild, warzywniak.maxLevel))
        val mergeReverse = GameEngine.moveOrMerge(mergeForward.newState, openB, secondWild, warzywniak) as MoveOutcome.Merged
        assertEquals(6, mergeReverse.newLevel)
        assertEquals(6, mergeReverse.newState.grid[secondWild])

        // WILD onto SEMI_LOCKED item
        val stateWithWild = state.copy(
            grid = state.grid.toMutableList().apply {
                this[openA] = GameEngine.WILD_CARD_LEVEL
            }
        )
        assertTrue(GameEngine.canMerge(stateWithWild, openA, semiIdx, warzywniak.maxLevel))
        val semiMerge = GameEngine.moveOrMerge(stateWithWild, openA, semiIdx, warzywniak) as MoveOutcome.Merged
        assertTrue(semiMerge.unlockedSemiLocked)
        assertEquals(semiLevel + 1, semiMerge.newLevel)
        assertEquals(TileState.OPEN, semiMerge.newState.tileStates[semiIdx])

        // Two WILD cards cannot merge; WILD cannot merge with maxLevel
        assertFalse(GameEngine.canMerge(state, openA, secondWild, warzywniak.maxLevel))
        assertFalse(GameEngine.canMerge(state, openA, openMax, warzywniak.maxLevel))
        assertFalse(GameEngine.canMerge(state, openMax, openA, warzywniak.maxLevel))

        // findAnyValidPair matches WILD + mergeable item, and rejects WILD + maxLevel-only board
        val openIndices = (0 until base.cellCount).filter { base.tileStates[it] == TileState.OPEN }
        val wildAndMaxGrid = base.grid.toMutableList()
        openIndices.forEachIndexed { idx, cell ->
            wildAndMaxGrid[cell] = if (idx == 0) GameEngine.WILD_CARD_LEVEL else warzywniak.maxLevel
        }
        val wildWithSemiState = base.copy(grid = wildAndMaxGrid)
        val semiPair = GameEngine.findAnyValidPair(wildWithSemiState, warzywniak.maxLevel)
        assertNotNull(semiPair)
        assertTrue(GameEngine.canMerge(wildWithSemiState, semiPair!!.first, semiPair.second, warzywniak.maxLevel))

        // If semi-locked cells are also maxLevel, no pair exists even with WILD on OPEN
        val lockedAllMaxGrid = wildAndMaxGrid.toMutableList()
        for (i in 0 until base.cellCount) {
            if (base.tileStates[i] == TileState.SEMI_LOCKED) lockedAllMaxGrid[i] = warzywniak.maxLevel
        }
        assertNull(GameEngine.findAnyValidPair(base.copy(grid = lockedAllMaxGrid), warzywniak.maxLevel))
    }

    @Test
    fun twoParallelOrdersDeliverSecondOrderAvoidsDuplicateAndScalesSpecialOrder() {
        val base = GameEngine.createInitialBoardState(warzywniak, tutorialAlreadyDone = true)
        val order0 = OrderState(targetLevel = 4, requiredCount = 1, isSpecialOrder = false)
        val order1 = OrderState(targetLevel = 5, requiredCount = 1, isSpecialOrder = true)
        val open0 = GameEngine.indexOf(2, 1, 6)
        val open1 = GameEngine.indexOf(2, 2, 6)
        val grid = base.grid.toMutableList().apply {
            this[open0] = 4
            this[open1] = 5
        }
        val state = base.copy(
            grid = grid,
            orders = listOf(order0, order1),
            highestDiscoveredLevel = 6,
            shopUpgrades = ShopUpgrades(pricingLevel = 1) // 1.20x coins
        )

        assertTrue(GameEngine.canDeliverOrder(state, orderIndex = 0))
        assertTrue(GameEngine.canDeliverOrder(state, orderIndex = 1))
        assertFalse(GameEngine.canDeliverOrder(state, orderIndex = 2))

        val outcome = GameEngine.deliverOrder(state, warzywniak, orderIndex = 1, random = Random(10))
        assertNotNull(outcome)
        outcome!!

        // Consumed only level 5 (order 1), order 0 stays intact
        assertEquals(4, outcome.newState.grid[open0])
        assertNull(outcome.newState.grid[open1])
        assertEquals(order0, outcome.newState.orders[0])
        assertNotEquals(order0.targetLevel, outcome.newState.orders[1].targetLevel)

        // Coins: 5 * 10 * 1 * 1.4f * 1.2f = 84
        assertEquals(84, outcome.coinsEarned)
        assertEquals(84, outcome.newState.coins)
        // Special order adds +8 stageProgress
        assertEquals(8, outcome.newState.stageProgress)
    }

    @Test
    fun stageClaimCarryoverPlacesTopItemsKeepsTwoEmptyAndSellsOverflow() {
        val base = GameEngine.createInitialBoardState(warzywniak, tutorialAlreadyDone = true)
        assertFalse(GameEngine.canClaimStageReward(base))
        assertNull(GameEngine.claimStageReward(base, warzywniak))

        // Stage 0 -> Stage 1 (6x6 with 12 OPEN cells: 2 starter + 10 empty -> keeps 2 empty -> max 8 carried)
        val stage0Ready = base.copy(
            grid = base.grid.toMutableList().apply {
                this[GameEngine.indexOf(2, 1, 6)] = 6
                this[GameEngine.indexOf(2, 2, 6)] = 4
                this[GameEngine.indexOf(2, 3, 6)] = GameEngine.WILD_CARD_LEVEL
                this[GameEngine.indexOf(2, 4, 6)] = 1 // level 1 not carried
            },
            stageProgress = base.stageTarget,
            coins = 50,
            backpack = listOf(5, 7),
            highestDiscoveredLevel = 6
        )
        val claim1 = GameEngine.claimStageReward(stage0Ready, warzywniak, Random(1))!!
        assertEquals(1, claim1.completedStageNumber)
        assertEquals(3, claim1.carriedItemsCount)
        assertEquals(GameEngine.stageBonusCoinsFor(0), claim1.bonusCoins)
        assertEquals(50 + GameEngine.stageBonusCoinsFor(0), claim1.newState.coins)
        assertEquals(1, claim1.newState.stageIndex)
        assertEquals(0, claim1.newState.stageProgress)
        assertEquals(GameEngine.stageTargetFor(1), claim1.newState.stageTarget)
        assertEquals(listOf(5, 7), claim1.newState.backpack)

        val openInStage1 = (0 until claim1.newState.cellCount).filter { claim1.newState.tileStates[it] == TileState.OPEN }
        val openEmptyInStage1 = openInStage1.count { claim1.newState.grid[it] == null }
        assertTrue(openEmptyInStage1 >= 2)
        val openItemsInStage1 = openInStage1.mapNotNull { claim1.newState.grid[it] }
        assertTrue(GameEngine.WILD_CARD_LEVEL in openItemsInStage1)
        assertTrue(6 in openItemsInStage1)
        assertTrue(4 in openItemsInStage1)

        // Overflow test: Stage 1 (12 OPEN) -> Stage 2 (10 OPEN: 2 starter + 2 obstacles + 6 empty -> keeps 2 empty -> max 4 carried)
        // stage1Ready has 7 high-value items on board and 2 items in backpack (3 free backpack slots).
        // 4 items go onto the board, and the 3 overflow items spill safely into backpack!
        val stage1CleanOpen = (0 until claim1.newState.cellCount).filter {
            claim1.newState.tileStates[it] == TileState.OPEN &&
                claim1.newState.tileObstacles[it] == TileObstacle.NONE
        }
        val overflowGrid = claim1.newState.grid.toMutableList()
        val itemsToPack = listOf(GameEngine.WILD_CARD_LEVEL, 9, 8, 7, 5, 3, 2)
        itemsToPack.forEachIndexed { idx, lvl ->
            overflowGrid[stage1CleanOpen[idx]] = lvl
        }
        val stage1Ready = claim1.newState.copy(
            grid = overflowGrid,
            stageProgress = claim1.newState.stageTarget,
            coins = 100
        )
        val claim2 = GameEngine.claimStageReward(stage1Ready, warzywniak, Random(2))!!
        assertEquals(2, claim2.completedStageNumber)
        assertEquals(4, claim2.carriedItemsCount)
        assertEquals(listOf(5, 7, 5, 3, 2), claim2.newState.backpack)
        assertEquals(GameEngine.stageBonusCoinsFor(1), claim2.bonusCoins)
        assertEquals(100 + GameEngine.stageBonusCoinsFor(1), claim2.newState.coins)
        assertEquals(claim2.starsEarned, claim2.newState.stageStars[2])

        // When backpack is already FULL, overflow converts to salvage coins
        val fullBackpackOverflowReady = stage1Ready.copy(
            backpack = listOf(1, 2, 3, 4, 5),
            coins = 100
        )
        val claim2FullBackpack = GameEngine.claimStageReward(fullBackpackOverflowReady, warzywniak, Random(2))!!
        // Unplaced items: 5, 3, 2 -> (5 + 3 + 2) * 4 = 40 coins
        val expectedBonus = GameEngine.stageBonusCoinsFor(1) + 40
        assertEquals(expectedBonus, claim2FullBackpack.bonusCoins)
        assertEquals(100 + expectedBonus, claim2FullBackpack.newState.coins)

        val openInStage2 = (0 until claim2.newState.cellCount).filter { claim2.newState.tileStates[it] == TileState.OPEN }
        assertEquals(2, openInStage2.count { GameEngine.isEmptyOpenCell(claim2.newState, it) })
        val placedItems = openInStage2
            .filter { claim2.newState.tileObstacles[it] == TileObstacle.NONE }
            .mapNotNull { claim2.newState.grid[it] }
        assertTrue(GameEngine.WILD_CARD_LEVEL in placedItems)
        assertTrue(9 in placedItems)
        assertTrue(8 in placedItems)
        assertTrue(7 in placedItems)

        // Stage claim clears any active ladybug and magic bubble
        val dirtyStageState = claim1.newState.copy(
            stageProgress = claim1.newState.stageTarget,
            ladybugIndex = stage1CleanOpen[0],
            ladybugMovesLeft = 4,
            bubbleIndex = stage1CleanOpen.last(),
            bubbleLevel = 5,
            bubbleMovesLeft = 6
        )
        val cleanedClaim = GameEngine.claimStageReward(dirtyStageState, warzywniak, Random(5))!!
        assertNull(cleanedClaim.newState.ladybugIndex)
        assertEquals(0, cleanedClaim.newState.ladybugMovesLeft)
        assertNull(cleanedClaim.newState.bubbleIndex)
        assertEquals(0, cleanedClaim.newState.bubbleLevel)
        assertEquals(0, cleanedClaim.newState.bubbleMovesLeft)

        // Wrap around stage 49 -> stage 0 with 6x6 layout and completedStageNumber = 50
        val stage49Layout = GameEngine.buildStageLayout(49, warzywniak)
        val stage49State = claim2.newState.copy(
            boardSize = stage49Layout.boardSize,
            grid = stage49Layout.grid,
            tileStates = stage49Layout.tileStates,
            tileTreasures = stage49Layout.tileTreasures,
            tileObstacles = stage49Layout.tileObstacles,
            stageIndex = 49,
            stageProgress = GameEngine.stageTargetFor(49),
            stageTarget = GameEngine.stageTargetFor(49),
            coins = 0
        )
        val wrapped = GameEngine.claimStageReward(stage49State, warzywniak, Random(3))!!
        assertEquals(50, wrapped.completedStageNumber)
        assertEquals(0, wrapped.newState.stageIndex)
        assertEquals(6, wrapped.newState.boardSize)
        assertEquals(GameEngine.stageBonusCoinsFor(49), wrapped.bonusCoins)
    }

    @Test
    fun shopPurchasesWildCardSupplyX3PackAndShovelWithCornerTreasures() {
        val base = GameEngine.createInitialBoardState(warzywniak, tutorialAlreadyDone = true)
        assertNull(GameEngine.buyWildCard(base))
        assertNull(GameEngine.buySupplyItem(base, 3, GameEngine.PRICE_SUPPLY_LVL3))
        assertNull(GameEngine.buyX3Pack(base))

        val rich = base.copy(coins = 500)
        val afterWild = GameEngine.buyWildCard(rich)!!
        assertEquals(500 - GameEngine.PRICE_WILD_CARD, afterWild.coins)
        assertTrue(afterWild.grid.any { it == GameEngine.WILD_CARD_LEVEL })

        val afterSupply = GameEngine.buySupplyItem(afterWild, 4, GameEngine.PRICE_SUPPLY_LVL4)!!
        assertEquals(afterWild.coins - GameEngine.PRICE_SUPPLY_LVL4, afterSupply.coins)
        assertTrue(afterSupply.grid.any { it == 4 })
        assertEquals(4, afterSupply.highestDiscoveredLevel)

        val afterPack = GameEngine.buyX3Pack(afterSupply)!!
        assertEquals(afterSupply.coins - GameEngine.PRICE_X3_PACK, afterPack.coins)
        assertEquals(GameEngine.X3_PACK_CHARGES, afterPack.x3SpawnsLeft)

        // Priority 1: x3SpawnsLeft spawns level 3..4 without charging x2 coins (use stage 7 for 9+ empty slots)
        val stage7ForPack = GameEngine.buildStageLayout(7, warzywniak)
        var cur = afterPack.copy(
            boardSize = stage7ForPack.boardSize,
            grid = stage7ForPack.grid,
            tileStates = stage7ForPack.tileStates,
            tileTreasures = stage7ForPack.tileTreasures,
            tileObstacles = stage7ForPack.tileObstacles,
            stageIndex = 7,
            spawnMultiplier = 2
        )
        val coinsBeforeSpawns = cur.coins
        for (expectedLeft in (GameEngine.X3_PACK_CHARGES - 1) downTo 0) {
            val res = GameEngine.spawnFromGenerator(cur, warzywniak, Random(expectedLeft + 5)) as SpawnOutcome.Spawned
            assertTrue(res.level in 3..4)
            assertEquals(coinsBeforeSpawns, res.newState.coins)
            assertEquals(expectedLeft, res.newState.x3SpawnsLeft)
            cur = res.newState
        }

        // Buying Wild Card or Supply when board is full falls back to backpack, and returns null when both are full
        val fullOpenGrid = base.grid.toMutableList()
        for (i in 0 until base.cellCount) {
            if (base.tileStates[i] == TileState.OPEN && fullOpenGrid[i] == null) {
                fullOpenGrid[i] = 1
            }
        }
        val fullBoardRich = base.copy(grid = fullOpenGrid, coins = 300)
        val wildInBackpack = GameEngine.buyWildCard(fullBoardRich)!!
        assertEquals(listOf(GameEngine.WILD_CARD_LEVEL), wildInBackpack.backpack)
        val supplyInBackpack = GameEngine.buySupplyItem(wildInBackpack, 3, GameEngine.PRICE_SUPPLY_LVL3)!!
        assertEquals(listOf(GameEngine.WILD_CARD_LEVEL, 3), supplyInBackpack.backpack)

        val fullEverything = fullBoardRich.copy(backpack = listOf(1, 2, 3, 4, 5))
        assertNull(GameEngine.buyWildCard(fullEverything))
        assertNull(GameEngine.buySupplyItem(fullEverything, 3, GameEngine.PRICE_SUPPLY_LVL3))

        // Shovel on 7x7 corner COIN_POUCH (stage 5 is 7x7)
        val stage5Layout = GameEngine.buildStageLayout(5, warzywniak)
        val stage5State = base.copy(
            boardSize = stage5Layout.boardSize,
            grid = stage5Layout.grid,
            tileStates = stage5Layout.tileStates,
            tileTreasures = stage5Layout.tileTreasures,
            tileObstacles = stage5Layout.tileObstacles,
            stageIndex = 5,
            coins = 100
        )
        // Cannot dig already OPEN tile
        assertNull(GameEngine.useShovelOnTile(stage5State, GameEngine.indexOf(3, 3, 7), warzywniak.maxLevel))

        val pouchShovel = GameEngine.useShovelOnTile(stage5State, 0, warzywniak.maxLevel)!!
        assertEquals(TileState.OPEN, pouchShovel.newState.tileStates[0])
        assertEquals(TileTreasure.NONE, pouchShovel.newState.tileTreasures[0])
        assertEquals(GameEngine.TREASURE_COIN_BONUS, pouchShovel.treasureCoinsFound)
        assertFalse(pouchShovel.treasureWildFound)
        assertEquals(100 - GameEngine.PRICE_SHOVEL + GameEngine.TREASURE_COIN_BONUS, pouchShovel.newState.coins)
        assertTrue(pouchShovel.revealedIndices.containsAll(listOf(1, 7)))

        // Shovel on 8x8 corner WILD_CARD: backpack first, then open cell, then +90 coins fallback (stage 12 is 8x8)
        val stage12Layout = GameEngine.buildStageLayout(12, warzywniak)
        val stage12State = base.copy(
            boardSize = stage12Layout.boardSize,
            grid = stage12Layout.grid,
            tileStates = stage12Layout.tileStates,
            tileTreasures = stage12Layout.tileTreasures,
            tileObstacles = stage12Layout.tileObstacles,
            stageIndex = 12,
            coins = 100
        )
        val cornerWildIdx = stage12State.cellCount - 1
        val wildToBackpack = GameEngine.useShovelOnTile(stage12State, cornerWildIdx, warzywniak.maxLevel)!!
        assertTrue(wildToBackpack.treasureWildFound)
        assertEquals(0, wildToBackpack.treasureCoinsFound)
        assertEquals(listOf(GameEngine.WILD_CARD_LEVEL), wildToBackpack.newState.backpack)

        val fullBackpackState = stage12State.copy(backpack = listOf(1, 2, 3, 4, 5))
        val wildToBoard = GameEngine.useShovelOnTile(fullBackpackState, cornerWildIdx, warzywniak.maxLevel)!!
        assertTrue(wildToBoard.treasureWildFound)
        assertEquals(0, wildToBoard.treasureCoinsFound)
        assertTrue(wildToBoard.newState.grid.any { it == GameEngine.WILD_CARD_LEVEL })

        val fullBoardGrid = fullBackpackState.grid.toMutableList()
        for (i in 0 until fullBackpackState.cellCount) {
            if (GameEngine.isEmptyOpenCell(fullBackpackState, i)) {
                fullBoardGrid[i] = 1
            }
        }
        val completelyFullState = fullBackpackState.copy(grid = fullBoardGrid)
        val wildToCoins = GameEngine.useShovelOnTile(completelyFullState, cornerWildIdx, warzywniak.maxLevel)!!
        assertTrue(wildToCoins.treasureWildFound)
        assertEquals(GameEngine.PRICE_WILD_CARD, wildToCoins.treasureCoinsFound)
        assertEquals(100 - GameEngine.PRICE_SHOVEL + GameEngine.PRICE_WILD_CARD, wildToCoins.newState.coins)
    }

    @Test
    fun permanentShopUpgradesScaleBackpackBasketPricingAndLuckyMerge() {
        val base = GameEngine.createInitialBoardState(warzywniak, tutorialAlreadyDone = true).copy(coins = 5000)

        // Backpack capacity 5 -> 7 -> 9 -> 11 -> 13 -> maxed
        var state = base
        assertEquals(5, state.shopUpgrades.backpackCapacity)
        for (cost in GameEngine.BACKPACK_UPGRADE_COSTS) {
            assertEquals(cost, GameEngine.upgradeCost(state.shopUpgrades, UpgradeType.BACKPACK))
            state = GameEngine.buyPermanentUpgrade(state, UpgradeType.BACKPACK)!!
        }
        assertNull(GameEngine.upgradeCost(state.shopUpgrades, UpgradeType.BACKPACK))
        assertNull(GameEngine.buyPermanentUpgrade(state, UpgradeType.BACKPACK))
        assertEquals(13, state.shopUpgrades.backpackCapacity)

        // Pricing upgrade scales merge coins (level 2 merge: base 4 * 1.40 = 6 coins at pricingLevel 2)
        state = GameEngine.buyPermanentUpgrade(state, UpgradeType.PRICING)!!
        state = GameEngine.buyPermanentUpgrade(state, UpgradeType.PRICING)!!
        assertEquals(1.40f, state.shopUpgrades.coinMultiplier, 0.001f)
        val c1 = GameEngine.indexOf(3, 2, 6)
        val c2 = GameEngine.indexOf(3, 3, 6)
        val pricedMerge = GameEngine.moveOrMerge(state, c1, c2, warzywniak) as MoveOutcome.Merged
        assertEquals(6, pricedMerge.coinsEarned)

        // Basket upgrade increases level 2 & 3 spawns even on stage 0 with highestDiscovered = 1
        var basketState = base
        repeat(GameEngine.BASKET_UPGRADE_COSTS.size) {
            basketState = GameEngine.buyPermanentUpgrade(basketState, UpgradeType.BASKET)!!
        }
        assertEquals(4, basketState.shopUpgrades.basketLevel)
        var sawLvl2 = false
        var sawLvl3 = false
        val rng = Random(999)
        repeat(80) {
            val res = GameEngine.spawnFromGenerator(basketState, warzywniak, rng) as SpawnOutcome.Spawned
            if (res.level == 2) sawLvl2 = true
            if (res.level == 3) sawLvl3 = true
        }
        assertTrue(sawLvl2)
        assertTrue(sawLvl3)

        // Lucky merge upgrade can jump +2 instead of +1 when random < luckyDoubleJumpChance
        var luckyState = base
        repeat(GameEngine.LUCKY_UPGRADE_COSTS.size) {
            luckyState = GameEngine.buyPermanentUpgrade(luckyState, UpgradeType.LUCKY)!!
        }
        assertEquals(0.15f, luckyState.shopUpgrades.luckyDoubleJumpChance, 0.001f)
        // Find a Random seed where nextFloat() < 0.15f
        val luckySeed = (0..100).first { Random(it).nextFloat() < 0.15f }
        val luckyMerge = GameEngine.moveOrMerge(luckyState, c1, c2, warzywniak, Random(luckySeed)) as MoveOutcome.Merged
        assertTrue(luckyMerge.wasLuckyJump)
        assertEquals(3, luckyMerge.newLevel)

        // Lucky jump never exceeds maxLevel
        val nearMaxGrid = luckyState.grid.toMutableList().apply {
            this[c1] = warzywniak.maxLevel - 1
            this[c2] = warzywniak.maxLevel - 1
        }
        val cappedMerge = GameEngine.moveOrMerge(
            luckyState.copy(grid = nearMaxGrid),
            c1,
            c2,
            warzywniak,
            Random(luckySeed)
        ) as MoveOutcome.Merged
        assertFalse(cappedMerge.wasLuckyJump)
        assertEquals(warzywniak.maxLevel, cappedMerge.newLevel)
    }

    @Test
    fun maxLevelCannotMergeFurtherAndCanCompleteFinalOrder() {
        val base = GameEngine.createInitialBoardState(warzywniak, tutorialAlreadyDone = true)
        val i1 = GameEngine.indexOf(2, 2, 6)
        val i2 = GameEngine.indexOf(2, 3, 6)
        val grid = base.grid.toMutableList().apply {
            this[i1] = warzywniak.maxLevel
            this[i2] = warzywniak.maxLevel
        }
        val state = base.copy(
            grid = grid,
            highestDiscoveredLevel = warzywniak.maxLevel,
            orders = listOf(
                OrderState(targetLevel = warzywniak.maxLevel, requiredCount = 1, isFinalOrder = true),
                OrderState(targetLevel = 4, requiredCount = 1)
            )
        )

        assertEquals(MoveOutcome.Rejected, GameEngine.moveOrMerge(state, i1, i2, warzywniak))

        val deliver = GameEngine.deliverOrder(state, warzywniak, orderIndex = 0, random = Random(7))
        assertNotNull(deliver)
        deliver!!
        assertTrue(deliver.completedFinalOrderNow)
        assertTrue(deliver.newState.finalOrderCompleted)
        assertEquals(warzywniak.maxLevel * 10, deliver.coinsEarned)
        assertTrue(deliver.newState.currentOrder.requiredCount >= 1)
    }

    @Test
    fun fullBoardHighlightsOpenOrSemiLockedPairAndAllowsDeletionWhenNoPairs() {
        val base = GameEngine.createInitialBoardState(kawiarnia, tutorialAlreadyDone = true)
        val noPairGrid = base.grid.toMutableList()
        val openIndices = (0 until base.cellCount).filter { base.tileStates[it] == TileState.OPEN }
        openIndices.forEachIndexed { idx, cell ->
            noPairGrid[cell] = if (idx == 0) 4 else kawiarnia.maxLevel
        }
        val noPairState = base.copy(grid = noPairGrid, highestDiscoveredLevel = kawiarnia.maxLevel)
        assertNull(GameEngine.findAnyValidPair(noPairState, kawiarnia.maxLevel))
        assertTrue(GameEngine.spawnFromGenerator(noPairState, kawiarnia, Random(1)) is SpawnOutcome.BoardFullNoPairs)

        val semiLockedTarget = GameEngine.indexOf(1, 1, 6)
        val semiLevel = noPairState.grid[semiLockedTarget]!!
        val withSemiPairGrid = noPairGrid.toMutableList().apply {
            this[openIndices[0]] = semiLevel
        }
        val withSemiPairState = noPairState.copy(grid = withSemiPairGrid)
        val foundPair = GameEngine.findAnyValidPair(withSemiPairState, kawiarnia.maxLevel)
        assertNotNull(foundPair)
        assertTrue(GameEngine.canMerge(withSemiPairState, foundPair!!.first, foundPair.second, kawiarnia.maxLevel))
        assertTrue(GameEngine.spawnFromGenerator(withSemiPairState, kawiarnia, Random(1)) is SpawnOutcome.BoardFullWithPair)

        val ignoredSemiDelete = GameEngine.deleteItem(noPairState, semiLockedTarget)
        assertEquals(noPairState, ignoredSemiDelete)

        val afterDelete = GameEngine.deleteItem(noPairState, openIndices[0])
        assertNull(afterDelete.grid[openIndices[0]])
        assertFalse(GameEngine.isBoardFull(afterDelete))
        assertEquals(noPairState.coins + 8, afterDelete.coins) // level 4 -> max(2, 4*2) = 8 salvage coins
    }

    @Test
    fun backpackStoreRetrieveAndCapacityChecksWorkProperly() {
        val base = GameEngine.createInitialBoardState(warzywniak, tutorialAlreadyDone = true)
        val openIndices = (0 until base.cellCount).filter { base.tileStates[it] == TileState.OPEN }
        val prepGrid = base.grid.toMutableList()
        for (i in 0 until 6) {
            prepGrid[openIndices[i]] = i + 1
        }
        var state = base.copy(grid = prepGrid)

        assertEquals(state, GameEngine.storeInBackpack(state, GameEngine.indexOf(1, 1, 6)))
        assertEquals(state, GameEngine.storeInBackpack(state, -1))

        for (i in 0 until GameEngine.BACKPACK_CAPACITY) {
            state = GameEngine.storeInBackpack(state, openIndices[i])
            assertNull(state.grid[openIndices[i]])
        }
        assertEquals(listOf(1, 2, 3, 4, 5), state.backpack)

        val fullAttempt = GameEngine.storeInBackpack(state, openIndices[5])
        assertEquals(state, fullAttempt)
        assertEquals(6, fullAttempt.grid[openIndices[5]])

        val targetCell = openIndices[0]
        val retrievedSpecific = GameEngine.retrieveFromBackpack(state, 1, targetCellIndex = targetCell)
        assertEquals(2, retrievedSpecific.grid[targetCell])
        assertEquals(listOf(1, 3, 4, 5), retrievedSpecific.backpack)

        assertEquals(
            retrievedSpecific,
            GameEngine.retrieveFromBackpack(retrievedSpecific, 0, targetCellIndex = targetCell)
        )
        assertEquals(
            retrievedSpecific,
            GameEngine.retrieveFromBackpack(retrievedSpecific, 0, targetCellIndex = GameEngine.indexOf(0, 0, 6))
        )

        val retrievedAuto = GameEngine.retrieveFromBackpack(retrievedSpecific, 0)
        assertEquals(listOf(3, 4, 5), retrievedAuto.backpack)
        assertEquals(1, retrievedAuto.grid[openIndices[1]])

        val fullGrid = retrievedAuto.grid.toMutableList()
        openIndices.forEach { idx ->
            if (fullGrid[idx] == null) fullGrid[idx] = 1
        }
        val fullState = retrievedAuto.copy(grid = fullGrid)
        assertEquals(fullState, GameEngine.retrieveFromBackpack(fullState, 0))
    }

    @Test
    fun multiplierX2SpendsCoinsAndFallsBackToX1WhenInsufficient() {
        val base = GameEngine.createInitialBoardState(warzywniak, tutorialAlreadyDone = true)

        assertEquals(1, GameEngine.toggleMultiplier(base).spawnMultiplier)

        val rich = base.copy(coins = 10)
        val toggledOn = GameEngine.toggleMultiplier(rich)
        assertEquals(2, toggledOn.spawnMultiplier)
        assertEquals(1, GameEngine.toggleMultiplier(toggledOn).spawnMultiplier)

        val spawn1 = GameEngine.spawnFromGenerator(toggledOn, warzywniak, Random(11)) as SpawnOutcome.Spawned
        assertTrue(spawn1.level in 2..3)
        assertEquals(5, spawn1.newState.coins)
        assertEquals(2, spawn1.newState.spawnMultiplier)

        val spawn2 = GameEngine.spawnFromGenerator(spawn1.newState, warzywniak, Random(22)) as SpawnOutcome.Spawned
        assertTrue(spawn2.level in 2..3)
        assertEquals(0, spawn2.newState.coins)
        assertEquals(1, spawn2.newState.spawnMultiplier)

        val forcedLowCoins = base.copy(coins = 2, spawnMultiplier = 2)
        val fallbackSpawn = GameEngine.spawnFromGenerator(forcedLowCoins, warzywniak, Random(33)) as SpawnOutcome.Spawned
        assertTrue(fallbackSpawn.level in 1..2)
        assertEquals(2, fallbackSpawn.newState.coins)
        assertEquals(1, fallbackSpawn.newState.spawnMultiplier)
    }

    @Test
    fun generatorSpawnsLevel2OccasionallyAfterLevel3Discovered() {
        val base = GameEngine.createInitialBoardState(warzywniak, tutorialAlreadyDone = true)
            .copy(highestDiscoveredLevel = 3)
        val random = Random(12345)
        var sawLevel1 = false
        var sawLevel2 = false
        repeat(40) {
            val res = GameEngine.spawnFromGenerator(base, warzywniak, random)
            if (res is SpawnOutcome.Spawned) {
                if (res.level == 1) sawLevel1 = true
                if (res.level == 2) sawLevel2 = true
            }
        }
        assertTrue(sawLevel1)
        assertTrue(sawLevel2)
    }

    @Test
    fun ladybugSpawnsTicksAndGrantsBonusCoinsAndX3ChargeWhenCaught() {
        val base = GameEngine.createInitialBoardState(warzywniak, tutorialAlreadyDone = true)
            .copy(totalMerges = 3)

        // Find a deterministic spawn outcome that spawns a ladybug
        var spawnedWithBug: SpawnOutcome.Spawned? = null
        for (seed in 0..200) {
            val outcome = GameEngine.spawnFromGenerator(base, warzywniak, Random(seed))
            if (outcome is SpawnOutcome.Spawned && outcome.spawnedLadybugIndex != null) {
                spawnedWithBug = outcome
                break
            }
        }
        assertNotNull(spawnedWithBug)
        val bugState = spawnedWithBug!!.newState
        val bugIdx = spawnedWithBug.spawnedLadybugIndex!!
        assertEquals(bugIdx, bugState.ladybugIndex)
        assertEquals(8, bugState.ladybugMovesLeft)
        assertEquals(TileState.OPEN, bugState.tileStates[bugIdx])
        assertTrue((bugState.grid[bugIdx] ?: 0) in 1 until warzywniak.maxLevel)

        // Merging unrelated cells decrements ladybugMovesLeft
        val openEmpty = (0 until bugState.cellCount).filter { GameEngine.isEmptyOpenCell(bugState, it) }
        val otherA = openEmpty[0]
        val otherB = openEmpty[1]
        val prepGrid = bugState.grid.toMutableList().apply {
            this[otherA] = 1
            this[otherB] = 1
        }
        val stateBeforeUnrelatedMerge = bugState.copy(grid = prepGrid)
        val unrelatedMerge = GameEngine.moveOrMerge(
            stateBeforeUnrelatedMerge,
            otherA,
            otherB,
            warzywniak,
            Random(1)
        ) as MoveOutcome.Merged
        assertFalse(unrelatedMerge.caughtLadybug)
        assertEquals(bugIdx, unrelatedMerge.newState.ladybugIndex)
        assertEquals(7, unrelatedMerge.newState.ladybugMovesLeft)

        // Merging FROM ladybugIndex catches it (+35 coins, +1 x3 charge)
        val partnerCell = openEmpty[2]
        val bugLevel = unrelatedMerge.newState.grid[bugIdx]!!
        val readyToCatchFrom = unrelatedMerge.newState.copy(
            grid = unrelatedMerge.newState.grid.toMutableList().apply {
                this[partnerCell] = bugLevel
            },
            coins = 10,
            x3SpawnsLeft = 1
        )
        val catchFrom = GameEngine.moveOrMerge(
            readyToCatchFrom,
            bugIdx,
            partnerCell,
            warzywniak,
            Random(1)
        ) as MoveOutcome.Merged
        val expectedNewLevel = bugLevel + 1
        assertTrue(catchFrom.caughtLadybug)
        assertEquals(expectedNewLevel * 2 + GameEngine.LADYBUG_COIN_BONUS, catchFrom.coinsEarned)
        assertEquals(10 + expectedNewLevel * 2 + GameEngine.LADYBUG_COIN_BONUS, catchFrom.newState.coins)
        assertEquals(2, catchFrom.newState.x3SpawnsLeft)
        assertNull(catchFrom.newState.ladybugIndex)
        assertEquals(0, catchFrom.newState.ladybugMovesLeft)

        // Merging ONTO ladybugIndex also catches it
        val readyToCatchTo = readyToCatchFrom
        val catchTo = GameEngine.moveOrMerge(
            readyToCatchTo,
            partnerCell,
            bugIdx,
            warzywniak,
            Random(1)
        ) as MoveOutcome.Merged
        assertTrue(catchTo.caughtLadybug)
        assertEquals(2, catchTo.newState.x3SpawnsLeft)
        assertNull(catchTo.newState.ladybugIndex)

        // Expiration on generator spawn clears ladybug
        val expiringState = readyToCatchFrom.copy(ladybugMovesLeft = 1)
        val afterExpire = GameEngine.spawnFromGenerator(expiringState, warzywniak, Random(99)) as SpawnOutcome.Spawned
        if (afterExpire.spawnedLadybugIndex == null) {
            assertNull(afterExpire.newState.ladybugIndex)
            assertEquals(0, afterExpire.newState.ladybugMovesLeft)
        }
    }

    @Test
    fun magicBubbleSpawnsProtectsCellBuysPopsAndAutoPops() {
        val base = GameEngine.createInitialBoardState(kwiaciarnia, tutorialAlreadyDone = true)
        val openA = GameEngine.indexOf(2, 1, 6)
        val openB = GameEngine.indexOf(2, 2, 6)
        val readyGrid = base.grid.toMutableList().apply {
            this[openA] = 4
            this[openB] = 4
        }
        val readyState = base.copy(grid = readyGrid, highestDiscoveredLevel = 4, coins = 200)

        var bubbleMerge: MoveOutcome.Merged? = null
        for (seed in 0..200) {
            val outcome = GameEngine.moveOrMerge(readyState, openA, openB, kwiaciarnia, Random(seed))
            if (outcome is MoveOutcome.Merged && outcome.spawnedBubbleIndex != null) {
                bubbleMerge = outcome
                break
            }
        }
        assertNotNull(bubbleMerge)
        val bubbleState = bubbleMerge!!.newState
        val bubbleIdx = bubbleMerge.spawnedBubbleIndex!!
        assertEquals(bubbleIdx, bubbleState.bubbleIndex)
        assertEquals(5, bubbleState.bubbleLevel)
        assertEquals(10, bubbleState.bubbleMovesLeft)
        assertNull(bubbleState.grid[bubbleIdx])

        // Bubble cell protection
        assertFalse(GameEngine.isEmptyOpenCell(bubbleState, bubbleIdx))
        assertFalse(GameEngine.canMoveToEmpty(bubbleState, openB, bubbleIdx))
        assertEquals(MoveOutcome.Rejected, GameEngine.moveOrMerge(bubbleState, openB, bubbleIdx, kwiaciarnia))
        assertFalse(GameEngine.canMerge(bubbleState, openB, bubbleIdx, kwiaciarnia.maxLevel))
        val withBackpack = bubbleState.copy(backpack = listOf(1))
        assertEquals(withBackpack, GameEngine.retrieveFromBackpack(withBackpack, 0, targetCellIndex = bubbleIdx))

        // Board full check treats bubble cell as occupied
        val filledGrid = bubbleState.grid.toMutableList()
        for (idx in 0 until bubbleState.cellCount) {
            if (bubbleState.tileStates[idx] == TileState.OPEN && idx != bubbleIdx && filledGrid[idx] == null) {
                filledGrid[idx] = 1
            }
        }
        val onlyBubbleEmptyState = bubbleState.copy(grid = filledGrid, backpack = emptyList())
        assertTrue(GameEngine.isBoardFull(onlyBubbleEmptyState))
        // Wild card / supply purchase goes to backpack instead of overwriting bubble cell
        val boughtWild = GameEngine.buyWildCard(onlyBubbleEmptyState)!!
        assertEquals(listOf(GameEngine.WILD_CARD_LEVEL), boughtWild.backpack)
        assertNull(boughtWild.grid[bubbleIdx])

        // Buy bubble fails if insufficient coins, succeeds with enough coins
        val cost = GameEngine.bubbleBuyCost(5)
        assertEquals(60, cost)
        assertNull(GameEngine.buyMagicBubble(bubbleState.copy(coins = cost - 1)))
        val boughtBubble = GameEngine.buyMagicBubble(bubbleState)!!
        assertEquals(bubbleState.coins - cost, boughtBubble.coins)
        assertEquals(5, boughtBubble.grid[bubbleIdx])
        assertNull(boughtBubble.bubbleIndex)
        assertEquals(0, boughtBubble.bubbleLevel)
        assertEquals(0, boughtBubble.bubbleMovesLeft)

        // Manual pop for coins
        val popped = GameEngine.popMagicBubbleForCoins(bubbleState)!!
        assertEquals(bubbleState.coins + GameEngine.BUBBLE_FREE_POP_COINS, popped.coins)
        assertNull(popped.grid[bubbleIdx])
        assertNull(popped.bubbleIndex)
        assertEquals(0, popped.bubbleLevel)

        // Auto-pop on countdown reaching 0 (via spawn & via merge)
        val expiringBubbleOnSpawn = bubbleState.copy(bubbleMovesLeft = 1, coins = 10)
        val spawnAutoPop = GameEngine.spawnFromGenerator(expiringBubbleOnSpawn, kwiaciarnia, Random(3)) as SpawnOutcome.Spawned
        assertEquals(GameEngine.BUBBLE_FREE_POP_COINS, spawnAutoPop.autoPoppedBubbleCoins)
        assertEquals(10 + GameEngine.BUBBLE_FREE_POP_COINS, spawnAutoPop.newState.coins)
        assertNull(spawnAutoPop.newState.bubbleIndex)

        val pairIdxA = GameEngine.indexOf(3, 1, 6)
        val pairIdxB = GameEngine.indexOf(3, 2, 6)
        val expiringBubbleOnMerge = bubbleState.copy(
            grid = bubbleState.grid.toMutableList().apply {
                this[pairIdxA] = 1
                this[pairIdxB] = 1
            },
            bubbleMovesLeft = 1,
            coins = 20
        )
        val mergeAutoPop = GameEngine.moveOrMerge(
            expiringBubbleOnMerge,
            pairIdxA,
            pairIdxB,
            kwiaciarnia,
            Random(4)
        ) as MoveOutcome.Merged
        assertEquals(GameEngine.BUBBLE_FREE_POP_COINS, mergeAutoPop.autoPoppedBubbleCoins)
        assertEquals(4, mergeAutoPop.coinsEarned)
        assertEquals(20 + 4 + GameEngine.BUBBLE_FREE_POP_COINS, mergeAutoPop.newState.coins)
        assertNull(mergeAutoPop.newState.bubbleIndex)
    }

    @Test
    fun loveOrderSelectionAndDoubleDeliveryRewardWorkCorrectly() {
        // Every 5th order (completedOrdersCount % 5 == 4) and special at completedOrdersCount == 2 return cust_love
        val fifthPick = CozyCatalog.pickCustomerForOrder(ThemeCatalog.WARZYWNIAK_ID, isSpecial = false, completedOrdersCount = 4, Random(1))
        assertEquals("cust_love", fifthPick.first)
        assertTrue(fifthPick.third)
        assertTrue(fifthPick.second.isNotEmpty())

        val specialSecondPick = CozyCatalog.pickCustomerForOrder(ThemeCatalog.KWIACIARNIA_ID, isSpecial = true, completedOrdersCount = 2, Random(1))
        assertEquals("cust_love", specialSecondPick.first)
        assertTrue(specialSecondPick.third)

        val normalPick = CozyCatalog.pickCustomerForOrder(ThemeCatalog.KWIACIARNIA_ID, isSpecial = false, completedOrdersCount = 1, Random(1))
        assertNotEquals("cust_love", normalPick.first)
        assertFalse(normalPick.third)

        // Deliver Love Order: 2.0x coins, +10 stageProgress, +1 x3SpawnsLeft, completedLoveOrder = true
        val base = GameEngine.createInitialBoardState(kwiaciarnia, tutorialAlreadyDone = true)
        val itemCell = GameEngine.indexOf(2, 1, 6)
        val loveOrder = OrderState(
            targetLevel = 4,
            requiredCount = 1,
            customerId = "cust_love",
            customerQuote = "Dla najwspanialszej! ❤️",
            isLoveOrder = true
        )
        val state = base.copy(
            grid = base.grid.toMutableList().apply { this[itemCell] = 4 },
            orders = listOf(loveOrder, OrderState(targetLevel = 3, requiredCount = 1)),
            shopUpgrades = ShopUpgrades(pricingLevel = 1), // 1.20x
            x3SpawnsLeft = 2,
            coins = 10
        )

        val outcome = GameEngine.deliverOrder(state, kwiaciarnia, orderIndex = 0, random = Random(5))!!
        // 4 * 10 * 1 * 2.0f * 1.20f = 96 coins
        assertEquals(96, outcome.coinsEarned)
        assertEquals(106, outcome.newState.coins)
        assertEquals(10, outcome.newState.stageProgress)
        assertEquals(3, outcome.newState.x3SpawnsLeft)
        assertTrue(outcome.completedLoveOrder)
    }

    @Test
    fun cozyCatalogEvaluatesAllTenAchievementsCorrectly() {
        val baseBoard = GameEngine.createInitialBoardState(warzywniak, tutorialAlreadyDone = true)
        val emptyProfile = CozyProfileState()

        assertTrue(
            CozyCatalog.evaluateUnlockedAchievements(
                baseBoard,
                emptyProfile,
                mapOf(ThemeCatalog.WARZYWNIAK_ID to 1)
            ).isEmpty()
        )

        val fullBoard = baseBoard.copy(completedOrdersCount = 3, highestDiscoveredLevel = 10)
        val fullProfile = CozyProfileState(
            ownedDecorations = setOf("decor_cat", "decor_lights", "decor_flowers"),
            totalLadybugsCaught = 1,
            totalBubblesPopped = 1,
            totalTreasuresDug = 1,
            totalLoveNotesRead = 1,
            highestComboEver = 4
        )
        val allUnlocked = CozyCatalog.evaluateUnlockedAchievements(
            fullBoard,
            fullProfile,
            mapOf(ThemeCatalog.KWIACIARNIA_ID to 12)
        )
        assertEquals(10, allUnlocked.size)
        assertEquals(CozyCatalog.achievements.map { it.id }.toSet(), allUnlocked)

        // Already-unlocked achievements persist even when viewing a fresh board
        val preserved = CozyCatalog.evaluateUnlockedAchievements(
            baseBoard,
            emptyProfile.copy(unlockedAchievements = setOf("ach_first_harvest")),
            emptyMap()
        )
        assertTrue("ach_first_harvest" in preserved)
    }

    @Test
    fun fiftyStagesChaptersAndGreenhouseProgressionWorkCorrectly() {
        assertEquals("Mały Stragan", GameEngine.chapterNameForStage(0))
        assertEquals("Mały Stragan", GameEngine.chapterNameForStage(4))
        assertEquals("Słoneczny Ogród", GameEngine.chapterNameForStage(5))
        assertEquals("Słoneczny Ogród", GameEngine.chapterNameForStage(11))
        assertEquals("Targowisko", GameEngine.chapterNameForStage(12))
        assertEquals("Targowisko", GameEngine.chapterNameForStage(19))
        assertEquals("Szklarnia", GameEngine.chapterNameForStage(20))
        assertEquals("Szklarnia", GameEngine.chapterNameForStage(29))
        assertEquals("Złoty Sad", GameEngine.chapterNameForStage(30))
        assertEquals("Złoty Sad", GameEngine.chapterNameForStage(39))
        assertEquals("Wielki Jarmark", GameEngine.chapterNameForStage(40))
        assertEquals("Wielki Jarmark", GameEngine.chapterNameForStage(49))

        for (stage in 0 until GameEngine.TOTAL_STAGES) {
            assertEquals(stage in 20..29, GameEngine.isGreenhouseStage(stage))
            assertEquals((22 + stage * 6).coerceAtMost(320), GameEngine.stageTargetFor(stage))
            assertEquals(80 + stage * 25, GameEngine.stageBonusCoinsFor(stage))
            assertEquals(24 + stage * 2, GameEngine.stageParMovesFor(stage))
        }

        assertEquals(3, GameEngine.starsForMoves(20, 24))
        assertEquals(3, GameEngine.starsForMoves(24, 24))
        assertEquals(2, GameEngine.starsForMoves(30, 24))
        assertEquals(2, GameEngine.starsForMoves(33, 24))
        assertEquals(1, GameEngine.starsForMoves(34, 24))

        // Stages 5..49 collectively feature all 5 obstacle types
        val seenObstacles = mutableSetOf<TileObstacle>()
        for (stage in 5 until GameEngine.TOTAL_STAGES) {
            seenObstacles.addAll(GameEngine.buildStageLayout(stage, warzywniak).tileObstacles)
        }
        assertTrue(TileObstacle.CRACKED_CRATE in seenObstacles)
        assertTrue(TileObstacle.FROZEN_ICE in seenObstacles)
        assertTrue(TileObstacle.WEEDS in seenObstacles)
        assertTrue(TileObstacle.STONE_BOULDER in seenObstacles)
        assertTrue(TileObstacle.CATERPILLAR in seenObstacles)
    }

    @Test
    fun obstaclesBlockDragAndDamageProperlyOnMerge() {
        val base = GameEngine.createInitialBoardState(warzywniak, tutorialAlreadyDone = true)
        val cFrom = GameEngine.indexOf(2, 1, 6)
        val cTo = GameEngine.indexOf(2, 2, 6) // neighbors: (1,2)=SEMI, (3,2)=OPEN, (2,1)=OPEN, (2,3)=OPEN
        val adjNorth = GameEngine.indexOf(1, 2, 6)
        val adjSouth = GameEngine.indexOf(3, 2, 6)
        val adjEast = GameEngine.indexOf(2, 3, 6)
        val farOpen = GameEngine.indexOf(3, 4, 6)

        // Setup: cFrom=2, cTo=2 (FROZEN_ICE), adjEast=STONE_BOULDER, adjSouth=CRACKED_CRATE, adjNorth=OPEN/WEEDS, farOpen=2 (CATERPILLAR)
        val grid = base.grid.toMutableList().apply {
            this[cFrom] = 2
            this[cTo] = 2
            this[adjEast] = null
            this[adjSouth] = null
            this[farOpen] = 2
            this[GameEngine.indexOf(3, 3, 6)] = null
        }
        val tileStates = base.tileStates.toMutableList().apply {
            this[adjNorth] = TileState.OPEN
        }
        grid[adjNorth] = null
        val obstacles = MutableList(base.cellCount) { TileObstacle.NONE }.apply {
            this[cTo] = TileObstacle.FROZEN_ICE
            this[adjEast] = TileObstacle.STONE_BOULDER
            this[adjSouth] = TileObstacle.CRACKED_CRATE
            this[adjNorth] = TileObstacle.WEEDS
            this[farOpen] = TileObstacle.CATERPILLAR
        }

        val state = base.copy(
            grid = grid,
            tileStates = tileStates,
            tileObstacles = obstacles,
            coins = 0,
            gems = 5,
            stageMovesUsed = 0,
            dailyHarvestProgress = 0
        )

        // Cannot drag from FROZEN_ICE or CATERPILLAR, and cannot merge onto CATERPILLAR
        assertFalse(GameEngine.canDragFromCell(state, cTo))
        assertFalse(GameEngine.canDragFromCell(state, farOpen))
        assertEquals(MoveOutcome.Rejected, GameEngine.moveOrMerge(state, cTo, cFrom, warzywniak))
        assertEquals(MoveOutcome.Rejected, GameEngine.moveOrMerge(state, farOpen, cFrom, warzywniak))
        assertFalse(GameEngine.canMerge(state, cFrom, farOpen, warzywniak.maxLevel))

        // Can merge onto FROZEN_ICE, shattering ice and damaging all orthogonal neighbors
        assertTrue(GameEngine.canMerge(state, cFrom, cTo, warzywniak.maxLevel))
        val merge1 = GameEngine.moveOrMerge(state, cFrom, cTo, warzywniak) as MoveOutcome.Merged
        assertTrue(merge1.shatteredIce)
        assertEquals(TileObstacle.NONE, merge1.newState.tileObstacles[cTo])
        assertEquals(TileObstacle.STONE_CRACKED, merge1.newState.tileObstacles[adjEast])
        assertEquals(TileObstacle.NONE, merge1.newState.tileObstacles[adjSouth])
        assertEquals(2, merge1.newState.grid[adjSouth]) // CRACKED_CRATE dropped level 2
        assertEquals(TileObstacle.NONE, merge1.newState.tileObstacles[adjNorth])
        assertEquals(1, merge1.newState.grid[adjNorth]) // WEEDS dropped level 1
        assertEquals(3, merge1.clearedObstacleCount) // ice + crate + weeds
        assertEquals(3 * 2 + 20 + 15 + 12, merge1.coinsEarned)
        assertEquals(1, merge1.newState.stageMovesUsed)
        assertEquals(1, merge1.newState.dailyHarvestProgress)

        // Second merge adjacent to STONE_CRACKED destroys stone (+25 coins, +1 gem) and clears CATERPILLAR
        val stateForStone2 = merge1.newState.copy(
            grid = merge1.newState.grid.toMutableList().apply {
                this[GameEngine.indexOf(2, 4, 6)] = 1
                this[GameEngine.indexOf(3, 3, 6)] = 1
                this[GameEngine.indexOf(3, 4, 6)] = 2 // still has CATERPILLAR
            },
            tileStates = merge1.newState.tileStates.toMutableList().apply {
                this[GameEngine.indexOf(2, 4, 6)] = TileState.OPEN
            }
        )
        // Merge (3,3) -> (2,4) won't work unless adjacent; instead put pair at (3,3) -> (2,4) wait: (2,4) is adjacent to (2,3)=adjEast AND (3,4)=farOpen!
        val merge2 = GameEngine.moveOrMerge(
            stateForStone2,
            GameEngine.indexOf(3, 3, 6),
            GameEngine.indexOf(2, 4, 6),
            warzywniak
        ) as MoveOutcome.Merged
        assertEquals(TileObstacle.NONE, merge2.newState.tileObstacles[adjEast])
        assertEquals(TileObstacle.NONE, merge2.newState.tileObstacles[farOpen])
        assertEquals(2, merge2.newState.grid[farOpen]) // CATERPILLAR cleared, item freed!
        assertTrue(GameEngine.canDragFromCell(merge2.newState, farOpen))
        assertEquals(1, merge2.gemsEarned)
        assertEquals(6, merge2.newState.gems)
        assertEquals(2, merge2.clearedObstacleCount) // stone + caterpillar
        assertEquals(2 * 2 + 25 + 20, merge2.coinsEarned)

        // Move to empty cell increments stageMovesUsed
        val movedOutcome = GameEngine.moveOrMerge(
            merge2.newState,
            farOpen,
            GameEngine.indexOf(3, 3, 6),
            warzywniak
        ) as MoveOutcome.Moved
        assertEquals(merge2.newState.stageMovesUsed + 1, movedOutcome.newState.stageMovesUsed)

        // findAnyValidPair respects FROZEN_ICE (merge target only) and ignores CATERPILLAR
        val pairTestGrid = MutableList<Int?>(base.cellCount) { null }.apply {
            this[cFrom] = 3
            this[cTo] = 3
            this[farOpen] = 4
            this[adjEast] = 4
        }
        val pairTestObs = MutableList(base.cellCount) { TileObstacle.NONE }.apply {
            this[cTo] = TileObstacle.FROZEN_ICE
            this[farOpen] = TileObstacle.CATERPILLAR
            this[adjEast] = TileObstacle.CATERPILLAR
        }
        val pairState = base.copy(
            grid = pairTestGrid,
            tileStates = List(base.cellCount) { idx ->
                if (idx in listOf(cFrom, cTo, farOpen, adjEast)) TileState.OPEN else TileState.COVERED
            },
            tileObstacles = pairTestObs
        )
        val validPair = GameEngine.findAnyValidPair(pairState, warzywniak.maxLevel)
        assertEquals(cFrom to cTo, validPair)
        assertTrue(GameEngine.canMerge(pairState, validPair!!.first, validPair.second, warzywniak.maxLevel))
    }

    @Test
    fun boostersShovelWateringCanAndFertilizerWorkAndCanBeBought() {
        val base = GameEngine.createInitialBoardState(warzywniak, tutorialAlreadyDone = true)
        val boulderCell = GameEngine.indexOf(2, 1, 6)
        val crateCell = GameEngine.indexOf(2, 2, 6)
        val weedsCell = GameEngine.indexOf(2, 3, 6)
        val iceCell = GameEngine.indexOf(2, 4, 6)
        val caterpillarCell = GameEngine.indexOf(3, 1, 6)
        val semiCell = GameEngine.indexOf(1, 2, 6)
        val fertCell = GameEngine.indexOf(3, 3, 6)

        val grid = base.grid.toMutableList().apply {
            this[boulderCell] = null
            this[crateCell] = null
            this[weedsCell] = null
            this[iceCell] = 3
            this[caterpillarCell] = 2
            this[fertCell] = 4
            this[GameEngine.indexOf(3, 2, 6)] = null
            this[GameEngine.indexOf(3, 4, 6)] = null
        }
        val obstacles = MutableList(base.cellCount) { TileObstacle.NONE }.apply {
            this[boulderCell] = TileObstacle.STONE_BOULDER
            this[crateCell] = TileObstacle.CRACKED_CRATE
            this[weedsCell] = TileObstacle.WEEDS
            this[iceCell] = TileObstacle.FROZEN_ICE
            this[caterpillarCell] = TileObstacle.CATERPILLAR
        }
        val state = base.copy(
            grid = grid,
            tileObstacles = obstacles,
            coins = 300,
            gems = 15,
            shovelBoosterCount = 2,
            wateringBoosterCount = 1,
            fertilizerBoosterCount = 1
        )

        // SHOVEL clears STONE_BOULDER in 1 hit (+25 coins)
        val shovelBoulder = GameEngine.applyBooster(state, BoosterType.SHOVEL, boulderCell, warzywniak)!!
        assertEquals(TileObstacle.NONE, shovelBoulder.newState.tileObstacles[boulderCell])
        assertEquals(25, shovelBoulder.coinsEarned)
        assertFalse(shovelBoulder.unlockedCell)
        assertEquals(1, shovelBoulder.newState.shovelBoosterCount)

        // SHOVEL clears CRACKED_CRATE -> spawns level 2 (+25 coins)
        val shovelCrate = GameEngine.applyBooster(shovelBoulder.newState, BoosterType.SHOVEL, crateCell, warzywniak)!!
        assertEquals(TileObstacle.NONE, shovelCrate.newState.tileObstacles[crateCell])
        assertEquals(2, shovelCrate.newState.grid[crateCell])
        assertEquals(0, shovelCrate.newState.shovelBoosterCount)
        assertNull(GameEngine.applyBooster(shovelCrate.newState, BoosterType.SHOVEL, weedsCell, warzywniak))

        // SHOVEL unlocks SEMI_LOCKED cell
        val shovelSemi = GameEngine.applyBooster(state, BoosterType.SHOVEL, semiCell, warzywniak)!!
        assertTrue(shovelSemi.unlockedCell)
        assertEquals(TileState.OPEN, shovelSemi.newState.tileStates[semiCell])

        // WATERING_CAN on center (2,3) [WEEDS] clears WEEDS at (2,3) & FROZEN_ICE at (2,4), spawns up to 2 level-2 items on empty OPEN neighbors
        val waterRes = GameEngine.applyBooster(state, BoosterType.WATERING_CAN, weedsCell, warzywniak)!!
        assertEquals(TileObstacle.NONE, waterRes.newState.tileObstacles[weedsCell])
        assertEquals(TileObstacle.NONE, waterRes.newState.tileObstacles[iceCell])
        assertEquals(3, waterRes.newState.grid[iceCell]) // frozen item freed
        assertEquals(0, waterRes.newState.wateringBoosterCount)
        // Check empty OPEN neighbors of (2,3): (3,3) has 4, (2,2) has crate, (1,3) is SEMI_LOCKED, (2,4) has 3 -> wait, let's test WATERING_CAN on (3,3) or clear neighbors
        val waterSetup = state.copy(
            grid = state.grid.toMutableList().apply {
                this[GameEngine.indexOf(3, 3, 6)] = 1
                this[GameEngine.indexOf(2, 3, 6)] = null
                this[GameEngine.indexOf(3, 2, 6)] = null
                this[GameEngine.indexOf(3, 4, 6)] = null
            },
            tileObstacles = MutableList(base.cellCount) { TileObstacle.NONE }.apply {
                this[GameEngine.indexOf(2, 3, 6)] = TileObstacle.WEEDS
                this[GameEngine.indexOf(3, 2, 6)] = TileObstacle.NONE
                this[GameEngine.indexOf(3, 4, 6)] = TileObstacle.NONE
            },
            wateringBoosterCount = 1
        )
        val waterSprouts = GameEngine.applyBooster(waterSetup, BoosterType.WATERING_CAN, GameEngine.indexOf(3, 3, 6), warzywniak)!!
        assertEquals(TileObstacle.NONE, waterSprouts.newState.tileObstacles[GameEngine.indexOf(2, 3, 6)])
        val spawnedSproutsCount = listOf(
            GameEngine.indexOf(2, 3, 6),
            GameEngine.indexOf(3, 2, 6),
            GameEngine.indexOf(3, 4, 6)
        ).count { waterSprouts.newState.grid[it] == 2 }
        assertEquals(2, spawnedSproutsCount)

        // WATERING_CAN unlocks SEMI_LOCKED target
        val waterSemi = GameEngine.applyBooster(state, BoosterType.WATERING_CAN, semiCell, warzywniak)!!
        assertTrue(waterSemi.unlockedCell)
        assertEquals(TileState.OPEN, waterSemi.newState.tileStates[semiCell])

        // FERTILIZER upgrades item +1 level, updates highestDiscovered, +2 stageProgress, +1 dailyHarvestProgress
        val fertRes = GameEngine.applyBooster(state, BoosterType.FERTILIZER, fertCell, warzywniak)!!
        assertEquals(5, fertRes.newState.grid[fertCell])
        assertEquals(5, fertRes.newState.highestDiscoveredLevel)
        assertEquals(2, fertRes.newState.stageProgress)
        assertEquals(1, fertRes.newState.dailyHarvestProgress)
        assertEquals(0, fertRes.newState.fertilizerBoosterCount)
        assertNull(GameEngine.applyBooster(state, BoosterType.FERTILIZER, iceCell, warzywniak)) // blocked by ice
        assertNull(GameEngine.applyBooster(state, BoosterType.FERTILIZER, boulderCell, warzywniak)) // empty/blocked

        // Buying boosters with coins and gems
        val boughtShovelCoins = GameEngine.buyBooster(state, BoosterType.SHOVEL, useGems = false)!!
        assertEquals(300 - GameEngine.PRICE_BOOSTER_SHOVEL_COINS, boughtShovelCoins.coins)
        assertEquals(3, boughtShovelCoins.shovelBoosterCount)

        val boughtWaterGems = GameEngine.buyBooster(state, BoosterType.WATERING_CAN, useGems = true)!!
        assertEquals(15 - GameEngine.PRICE_BOOSTER_WATERING_GEMS, boughtWaterGems.gems)
        assertEquals(2, boughtWaterGems.wateringBoosterCount)

        val boughtFertGems = GameEngine.buyBooster(state, BoosterType.FERTILIZER, useGems = true)!!
        assertEquals(15 - GameEngine.PRICE_BOOSTER_FERTILIZER_GEMS, boughtFertGems.gems)
        assertEquals(2, boughtFertGems.fertilizerBoosterCount)

        assertNull(GameEngine.buyBooster(state.copy(coins = 0), BoosterType.SHOVEL, useGems = false))
        assertNull(GameEngine.buyBooster(state.copy(gems = 0), BoosterType.FERTILIZER, useGems = true))
    }

    @Test
    fun multiItemOrdersEnergyCostRegenAndRefillWorkProperly() {
        val base = GameEngine.createInitialBoardState(warzywniak, tutorialAlreadyDone = true)
        val c1 = GameEngine.indexOf(2, 1, 6)
        val c2 = GameEngine.indexOf(2, 2, 6)
        val c3 = GameEngine.indexOf(2, 3, 6)
        val multiOrder = OrderState(
            targetLevel = 4,
            requiredCount = 1,
            isSpecialOrder = true,
            extraRequirements = listOf(OrderRequirement(targetLevel = 2, requiredCount = 2)),
            gemReward = 2
        )
        assertEquals(2, multiOrder.allRequirements.size)

        val readyGrid = base.grid.toMutableList().apply {
            this[c1] = 4
            this[c2] = 2
            this[c3] = 2
        }
        // If one of the required level-2 items is frozen, order cannot be delivered
        val frozenBlockedState = base.copy(
            grid = readyGrid,
            tileObstacles = MutableList(base.cellCount) { idx ->
                if (idx == c3) TileObstacle.FROZEN_ICE else TileObstacle.NONE
            },
            orders = listOf(multiOrder, OrderState(targetLevel = 3, requiredCount = 1)),
            energy = 20,
            gems = 5
        )
        assertEquals(1, GameEngine.countItemsOfLevel(frozenBlockedState, 2))
        assertFalse(GameEngine.canDeliverOrder(frozenBlockedState, 0))

        val deliverReady = frozenBlockedState.copy(
            tileObstacles = List(base.cellCount) { TileObstacle.NONE }
        )
        assertTrue(GameEngine.canDeliverOrder(deliverReady, 0))
        val delivered = GameEngine.deliverOrder(deliverReady, warzywniak, orderIndex = 0, random = Random(7))!!
        assertNull(delivered.newState.grid[c1])
        assertNull(delivered.newState.grid[c2])
        assertNull(delivered.newState.grid[c3])
        // Base coins: (4*10*1 + 2*10*2) = 80 * 1.4 = 112
        assertEquals(112, delivered.coinsEarned)
        assertEquals(2, delivered.gemsEarned)
        assertEquals(7, delivered.newState.gems)
        assertEquals(25, delivered.newState.energy) // +5 energy

        // Energy costs on spawn & OutOfEnergy
        val zeroEnergy = base.copy(energy = 0)
        assertEquals(SpawnOutcome.OutOfEnergy, GameEngine.spawnFromGenerator(zeroEnergy, warzywniak))

        // x3 charge costs 0 energy even when energy == 0
        val freeX3 = zeroEnergy.copy(x3SpawnsLeft = 1)
        val x3Spawn = GameEngine.spawnFromGenerator(freeX3, warzywniak, Random(1)) as SpawnOutcome.Spawned
        assertEquals(0, x3Spawn.newState.energy)

        // x2 multiplier costs 2 energy
        val x2State = base.copy(energy = 5, coins = 20, spawnMultiplier = 2)
        val x2Spawn = GameEngine.spawnFromGenerator(x2State, warzywniak, Random(2)) as SpawnOutcome.Spawned
        assertEquals(3, x2Spawn.newState.energy)
        assertEquals(SpawnOutcome.OutOfEnergy, GameEngine.spawnFromGenerator(base.copy(energy = 1, coins = 20, spawnMultiplier = 2), warzywniak))

        // Offline regen & daily reset
        val lowEnergyState = base.copy(
            energy = 10,
            maxEnergy = 50,
            lastEnergyTimestampMs = 1_000_000L,
            dailyHarvestProgress = 42,
            dailyEpochDay = 100L
        )
        val syncedSameDay = GameEngine.syncOfflineEnergyAndDaily(
            lowEnergyState,
            nowEpochMs = 1_000_000L + 5L * GameEngine.ENERGY_REGEN_INTERVAL_MS + 5_000L,
            currentEpochDay = 100L
        )
        assertEquals(15, syncedSameDay.energy)
        assertEquals(1_000_000L + 5L * GameEngine.ENERGY_REGEN_INTERVAL_MS, syncedSameDay.lastEnergyTimestampMs)
        assertEquals(42, syncedSameDay.dailyHarvestProgress)

        val syncedNextDay = GameEngine.syncOfflineEnergyAndDaily(
            syncedSameDay,
            nowEpochMs = 2_000_000L,
            currentEpochDay = 101L
        )
        assertEquals(0, syncedNextDay.dailyHarvestProgress)
        assertEquals(101L, syncedNextDay.dailyEpochDay)

        // Refill with coins & gems
        val coinRefill = GameEngine.refillEnergyWithCoins(base.copy(energy = 10, coins = 30))!!
        assertEquals(35, coinRefill.energy)
        assertEquals(0, coinRefill.coins)
        assertNull(GameEngine.refillEnergyWithCoins(base.copy(energy = 50, coins = 100)))

        val gemRefill = GameEngine.refillEnergyWithGems(base.copy(energy = 30, gems = 5))!!
        assertEquals(80, gemRefill.energy)
        assertEquals(3, gemRefill.gems)
        val gemCapped = GameEngine.refillEnergyWithGems(base.copy(energy = 70, gems = 5))!!
        assertEquals(100, gemCapped.energy)
        assertNull(GameEngine.refillEnergyWithGems(base.copy(energy = 100, gems = 5)))

        // generateNextOrder creates multi-item special orders with gemReward on stage >= 2 and stage >= 12
        var specialStage2: OrderState? = null
        for (seed in 0..100) {
            val order = GameEngine.generateNextOrder(
                grid = base.grid,
                tileStates = base.tileStates,
                highestDiscovered = 6,
                completedOrders = 5,
                finalCompleted = false,
                maxLevel = warzywniak.maxLevel,
                random = Random(seed),
                themeId = warzywniak.id,
                stageIndex = 2
            )
            if (order.isSpecialOrder) {
                specialStage2 = order
                break
            }
        }
        assertNotNull(specialStage2)
        assertEquals(1, specialStage2!!.extraRequirements.size)
        assertEquals(1, specialStage2.gemReward)
        assertEquals(2, specialStage2.allRequirements.size)

        var specialStage12: OrderState? = null
        for (seed in 0..100) {
            val order = GameEngine.generateNextOrder(
                grid = base.grid,
                tileStates = base.tileStates,
                highestDiscovered = 6,
                completedOrders = 5,
                finalCompleted = false,
                maxLevel = warzywniak.maxLevel,
                random = Random(seed),
                themeId = warzywniak.id,
                stageIndex = 12
            )
            if (order.isSpecialOrder) {
                specialStage12 = order
                break
            }
        }
        assertNotNull(specialStage12)
        assertEquals(2, specialStage12!!.extraRequirements.size)
        assertEquals(2, specialStage12.gemReward)
        assertEquals(3, specialStage12.allRequirements.size)
    }

    @Test
    fun stageClaimStarsDailyChestAndWheelOfFortuneWork() {
        val base = GameEngine.createInitialBoardState(warzywniak, tutorialAlreadyDone = true)

        // 3 stars stage claim
        val ready3Stars = base.copy(
            stageIndex = 0,
            stageProgress = base.stageTarget,
            stageMovesUsed = 20,
            stageParMoves = 24,
            gems = 5,
            energy = 20,
            freeWheelSpins = 1,
            totalStarsEarned = 0
        )
        val claim3 = GameEngine.claimStageReward(ready3Stars, warzywniak, Random(1))!!
        assertEquals(3, claim3.starsEarned)
        assertEquals(3, claim3.gemsEarned)
        assertNotNull(claim3.bonusBooster)
        assertEquals(8, claim3.newState.gems)
        assertEquals(40, claim3.newState.energy)
        assertEquals(2, claim3.newState.freeWheelSpins)
        assertEquals(0, claim3.newState.stageMovesUsed)
        assertEquals(GameEngine.stageParMovesFor(1), claim3.newState.stageParMoves)
        assertEquals(3, claim3.newState.totalStarsEarned)
        assertEquals(3, claim3.newState.lastStageStars)

        // 2 stars stage claim
        val claim2Stars = GameEngine.claimStageReward(
            ready3Stars.copy(stageMovesUsed = 30),
            warzywniak,
            Random(2)
        )!!
        assertEquals(2, claim2Stars.starsEarned)
        assertEquals(2, claim2Stars.gemsEarned)
        assertNull(claim2Stars.bonusBooster)

        // 1 star stage claim
        val claim1Star = GameEngine.claimStageReward(
            ready3Stars.copy(stageMovesUsed = 50),
            warzywniak,
            Random(3)
        )!!
        assertEquals(1, claim1Star.starsEarned)
        assertEquals(1, claim1Star.gemsEarned)
        assertNull(claim1Star.bonusBooster)

        // Daily harvest chest
        assertNull(GameEngine.claimDailyHarvestChest(base.copy(dailyHarvestProgress = 49)))
        val chestReady = base.copy(dailyHarvestProgress = 55, dailyHarvestTarget = 50, coins = 10, gems = 2)
        val chestOutcome = GameEngine.claimDailyHarvestChest(chestReady, Random(10))!!
        assertEquals(120, chestOutcome.coinsEarned)
        assertEquals(3, chestOutcome.gemsEarned)
        assertEquals(130, chestOutcome.newState.coins)
        assertEquals(5, chestOutcome.newState.gems)
        assertEquals(5, chestOutcome.newState.dailyHarvestProgress)

        // Wheel of Fortune: free spin, paid coin spin, paid gem spin, and all 8 prizes reachable
        assertNull(GameEngine.spinWheel(base.copy(freeWheelSpins = 0)))
        assertNull(GameEngine.spinWheel(base.copy(coins = 10), payWithCoins = true))
        assertNull(GameEngine.spinWheel(base.copy(gems = 1), payWithGems = true))

        val freeSpin = GameEngine.spinWheel(base.copy(freeWheelSpins = 1), random = Random(42))!!
        assertEquals(0, freeSpin.newState.freeWheelSpins)
        assertTrue(freeSpin.sliceIndex in WheelPrizeType.entries.indices)

        val coinSpin = GameEngine.spinWheel(base.copy(coins = 100), payWithCoins = true, random = Random(100))!!
        assertEquals(coinSpin.prize, WheelPrizeType.entries[coinSpin.sliceIndex])

        val gemSpin = GameEngine.spinWheel(base.copy(gems = 10), payWithGems = true, random = Random(200))!!
        assertEquals(gemSpin.prize, WheelPrizeType.entries[gemSpin.sliceIndex])

        val seenPrizes = mutableSetOf<WheelPrizeType>()
        var wildSeed = -1
        for (seed in 0..400) {
            val spin = GameEngine.spinWheel(base.copy(freeWheelSpins = 10), random = Random(seed))!!
            seenPrizes.add(spin.prize)
            if (spin.prize == WheelPrizeType.WILD_CARD && wildSeed == -1) {
                wildSeed = seed
            }
        }
        assertEquals(WheelPrizeType.entries.toSet(), seenPrizes)
        assertTrue(wildSeed >= 0)

        // WILD_CARD wheel prize places on board, then backpack, then grants coin fallback
        val wildBoardSpin = GameEngine.spinWheel(base.copy(freeWheelSpins = 1), random = Random(wildSeed))!!
        assertEquals(WheelPrizeType.WILD_CARD, wildBoardSpin.prize)
        assertTrue(wildBoardSpin.newState.grid.any { it == GameEngine.WILD_CARD_LEVEL })

        val fullOpenGrid = base.grid.toMutableList()
        for (i in 0 until base.cellCount) {
            if (GameEngine.isEmptyOpenCell(base, i)) fullOpenGrid[i] = 1
        }
        val wildBackpackSpin = GameEngine.spinWheel(
            base.copy(grid = fullOpenGrid, freeWheelSpins = 1),
            random = Random(wildSeed)
        )!!
        assertEquals(listOf(GameEngine.WILD_CARD_LEVEL), wildBackpackSpin.newState.backpack)

        val wildCoinFallback = GameEngine.spinWheel(
            base.copy(grid = fullOpenGrid, backpack = listOf(1, 2, 3, 4, 5), coins = 10, freeWheelSpins = 1),
            random = Random(wildSeed)
        )!!
        assertEquals(10 + GameEngine.PRICE_WILD_CARD, wildCoinFallback.newState.coins)
    }

    @Test
    fun v11BalanceEnergyRegenNoOpX2YieldWheelCostOrdersAndLoveNotesWork() {
        // 1. WHEEL_COIN_COST is 75
        assertEquals(75, GameEngine.WHEEL_COIN_COST)
        val base = GameEngine.createInitialBoardState(warzywniak, tutorialAlreadyDone = true)
        assertNull(GameEngine.spinWheel(base.copy(coins = 74), payWithCoins = true))
        assertNotNull(GameEngine.spinWheel(base.copy(coins = 75), payWithCoins = true, random = Random(1)))

        // 2. syncOfflineEnergyAndDaily does not mutate full energy state on same day
        val fullAtZeroTs = base.copy(energy = base.maxEnergy, lastEnergyTimestampMs = 0L, dailyEpochDay = 200L)
        val syncedSame = GameEngine.syncOfflineEnergyAndDaily(fullAtZeroTs, nowEpochMs = 99_999_999L, currentEpochDay = 200L)
        assertTrue(syncedSame === fullAtZeroTs)

        // When dropping from full energy, timestamp initializes to nowEpochMs; refilling to full resets it to 0L
        val drained = GameEngine.spawnFromGenerator(fullAtZeroTs, warzywniak, Random(5), nowEpochMs = 5_000_000L) as SpawnOutcome.Spawned
        assertEquals(5_000_000L, drained.newState.lastEnergyTimestampMs)
        val refilledFull = GameEngine.refillEnergyWithCoins(drained.newState.copy(energy = 40, coins = 100))!!
        assertEquals(50, refilledFull.energy)
        assertEquals(0L, refilledFull.lastEnergyTimestampMs)

        // 3. x2 multiplier yields strictly more Level-1 equivalent per energy than x1 for every basketLevel 0..4
        val stage8 = GameEngine.buildStageLayout(12, warzywniak)
        for (basketLvl in 0..4) {
            val baseX1 = GameEngine.createInitialBoardState(warzywniak, tutorialAlreadyDone = true).copy(
                boardSize = stage8.boardSize,
                grid = List(stage8.boardSize * stage8.boardSize) { null },
                tileStates = List(stage8.boardSize * stage8.boardSize) { TileState.OPEN },
                tileTreasures = stage8.tileTreasures,
                tileObstacles = List(stage8.boardSize * stage8.boardSize) { TileObstacle.NONE },
                highestDiscoveredLevel = 5,
                shopUpgrades = ShopUpgrades(basketLevel = basketLvl),
                energy = 100,
                maxEnergy = 100,
                coins = 5000,
                spawnMultiplier = 1
            )
            val baseX2 = baseX1.copy(spawnMultiplier = 2)
            var totalL1EqX1 = 0.0
            var totalEnergyX1 = 0
            var totalL1EqX2 = 0.0
            var totalEnergyX2 = 0
            val trials = 1200
            for (i in 0 until trials) {
                val r1 = GameEngine.spawnFromGenerator(baseX1, warzywniak, Random(i)) as SpawnOutcome.Spawned
                totalL1EqX1 += 1 shl (r1.level - 1)
                totalEnergyX1 += 1

                val r2 = GameEngine.spawnFromGenerator(baseX2, warzywniak, Random(i + 10_000)) as SpawnOutcome.Spawned
                totalL1EqX2 += 1 shl (r2.level - 1)
                totalEnergyX2 += 2
            }
            val effX1 = totalL1EqX1 / totalEnergyX1
            val effX2 = totalL1EqX2 / totalEnergyX2
            assertTrue("basket=$basketLvl effX2=$effX2 <= effX1=$effX1", effX2 > effX1 * 1.15)
        }

        // 4. Parallel customers never repeat and 26+ love notes rotate with custom notes
        assertTrue(CozyCatalog.defaultLoveNotes.size >= 26)
        val picked = mutableSetOf<String>()
        repeat(26) {
            val note = CozyCatalog.pickNextLoveNote(
                seenNotes = picked.toList(),
                customNote = "Mój własny liścik",
                random = Random(it)
            )
            picked.add(note)
        }
        assertTrue(picked.size >= 26)
        val stillDrawsDefaultAfterCustom = CozyCatalog.pickNextLoveNote(
            seenNotes = listOf("Mój własny liścik"),
            customNote = "Mój własny liścik",
            random = Random(7)
        )
        assertNotEquals("Mój własny liścik", stillDrawsDefaultAfterCustom)

        // Never duplicate customers across parallel orders
        for (seed in 0..40) {
            val ord0 = GameEngine.generateNextOrder(
                grid = base.grid,
                tileStates = base.tileStates,
                highestDiscovered = 6,
                completedOrders = 5,
                finalCompleted = false,
                maxLevel = warzywniak.maxLevel,
                random = Random(seed),
                themeId = warzywniak.id,
                slotRole = com.example.warzywniak.domain.OrderSlotRole.COMFORT
            )
            val ord1 = GameEngine.generateNextOrder(
                grid = base.grid,
                tileStates = base.tileStates,
                highestDiscovered = 6,
                completedOrders = 6,
                finalCompleted = false,
                maxLevel = warzywniak.maxLevel,
                random = Random(seed + 100),
                excludedLevels = setOf(ord0.targetLevel),
                themeId = warzywniak.id,
                slotRole = com.example.warzywniak.domain.OrderSlotRole.CHALLENGE,
                excludeCustomerId = ord0.customerId
            )
            assertNotEquals(ord0.customerId, ord1.customerId)
            assertTrue(ord0.targetLevel in 2..6)
        }

        // 5. Chapters & perks
        assertEquals(6, GameEngine.chapters.size)
        assertEquals(1, GameEngine.chapters.first().startStageNumber)
        assertEquals(50, GameEngine.chapters.last().endStageNumber)
        assertTrue(GameEngine.chapterPerkDescription(30).contains("9×9"))
    }
}
