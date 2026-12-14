package com.example.warzywniak

import com.example.warzywniak.data.ThemeCatalog
import com.example.warzywniak.domain.*
import com.example.warzywniak.model.*
import kotlin.random.Random
import org.junit.Assert.*
import org.junit.Test

class CampaignTest {
    private val theme = ThemeCatalog.allThemes.first()

    @Test fun zenDoesNotRefillOrSpendEnergy() {
        val board = GameEngine.replayBoard(theme, 0).copy(energy = 0, lastEnergyTimestampMs = 123L)
        assertEquals(SpawnOutcome.OutOfEnergy, GameEngine.spawnFromGenerator(board, theme))
        val next = (GameEngine.spawnFromGenerator(board, theme, zen = true) as SpawnOutcome.Spawned).newState
        assertEquals(0, next.energy)
        assertEquals(123L, next.lastEnergyTimestampMs)
    }

    @Test fun crossingTargetLocksScoreAndLaterMovesStillUpdateStatistics() {
        val initial = GameEngine.replayBoard(theme, 0)
        val cells = initial.tileStates.indices.filter { initial.tileStates[it] == TileState.OPEN }
        val board = initial.copy(grid = initial.grid.mapIndexed { i, level -> if (i in cells) 1 else level },
            stageProgress = initial.stageTarget - 1, stageMovesUsed = initial.stageParMoves - 1)
        val won = (GameEngine.moveOrMerge(board, cells[0], cells[1], theme) as MoveOutcome.Merged).newState
        val later = (GameEngine.moveOrMerge(won, cells[2], cells[3], theme) as MoveOutcome.Merged).newState
        assertEquals(2, later.mergeCounts[2])
        assertEquals(initial.stageParMoves, later.stageMovesUsed)
        assertEquals(3, GameEngine.claimStageReward(later, theme)!!.starsEarned)
    }

    @Test fun replayOnlyChangesBestStars() {
        val campaign = GameEngine.replayBoard(theme, 3).copy(stageStars = mapOf(1 to 1, 2 to 3, 3 to 2),
            totalStarsEarned = 6, coins = 789)
        val replay = GameEngine.replayBoard(theme, 0).copy(stageProgress = 100)
        val result = GameEngine.recordReplay(campaign, replay)
        assertEquals(campaign.copy(stageStars = campaign.stageStars + (1 to 3), totalStarsEarned = 8), result)
        assertEquals(result, GameEngine.recordReplay(result, replay.copy(stageMovesUsed = 999)))
    }

    @Test fun nextCampaignDoesNotCountTheSameStarsTwice() {
        val board = GameEngine.replayBoard(theme, 0).copy(stageProgress = 22,
            totalStarsEarned = 150, stageStars = (1..50).associateWith { 3 })
        assertEquals(150, GameEngine.claimStageReward(board, theme)!!.newState.totalStarsEarned)
        assertEquals(150, GameEngine.totalStarsFromMap(board.stageStars, 306))
    }

    @Test fun playEveryStageWithoutPurchases() {
        for (world in ThemeCatalog.allThemes) {
            for (continuous in listOf(false, true)) {
                var campaign = GameEngine.createInitialBoardState(world, tutorialAlreadyDone = true)
                val moves = mutableListOf<Int>()
                for (index in 0 until GameEngine.TOTAL_STAGES) {
                    val rng = Random(42 + index)
                    var board = if (continuous) campaign else GameEngine.replayBoard(world, index)
                    assertEquals(index, board.stageIndex)
                    var actions = 0
                    while (!GameEngine.canClaimStageReward(board) && actions++ < 2500) {
                        val slot = board.orders.indices.firstOrNull { GameEngine.canDeliverOrder(board, it) }
                        val pair = GameEngine.findAnyValidPair(board, world.maxLevel)
                        board = when {
                            slot != null -> GameEngine.deliverOrder(board, world, slot, rng)!!.newState
                            pair != null -> (GameEngine.moveOrMerge(board, pair.first, pair.second, world, rng)
                                as MoveOutcome.Merged).newState
                            board.bubbleIndex != null -> GameEngine.popMagicBubbleForCoins(board)!!
                            GameEngine.isBoardFull(board) -> GameEngine.deleteItem(board,
                                board.grid.indices.first { GameEngine.canDragFromCell(board, it) })
                            else -> (GameEngine.spawnFromGenerator(board, world, rng, zen = true)
                                as SpawnOutcome.Spawned).newState
                        }
                    }
                    assertTrue("${world.id} stage ${index + 1}", GameEngine.canClaimStageReward(board))
                    moves += board.stageMovesUsed
                    campaign = GameEngine.claimStageReward(board, world, rng)!!.newState
                }
                val threeStars = moves.indices.count { moves[it] <= GameEngine.stageParMovesFor(it) }
                println("${world.id} continuous=$continuous threeStars=$threeStars moves: $moves")
                assertEquals(0, campaign.stageIndex)
            }
        }
    }
}
