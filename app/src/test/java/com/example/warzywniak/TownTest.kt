package com.example.warzywniak

import com.example.warzywniak.data.ThemeCatalog
import com.example.warzywniak.domain.*
import com.example.warzywniak.model.*
import org.junit.Assert.*
import org.junit.Test

class TownTest {
    private val theme=ThemeCatalog.byId(ThemeCatalog.WARZYWNIAK_ID)
    private val board=GameEngine.replayBoard(theme,0).copy(coins=20000)
    private val now=1000000L

    @Test fun purchasesAreBoundToQuotedTierAndBudget() {
        for (building in Building.entries) {
            var town=TownState()
            for ((level,cost) in building.costs.withIndex()) {
                val buy=TownAction.Build(building,level)
                val poor=board.copy(coins=cost-1)
                assertEquals(poor,Town.apply(poor,town,buy,now).board)
                val paid=Town.apply(board.copy(coins=cost,spawnMultiplier=2),town,buy,now)
                town=paid.town
                assertEquals(level+1,building.level(town))
                assertEquals(0,paid.board.coins)
                assertEquals(1,paid.board.spawnMultiplier)
                assertEquals(board,Town.apply(board,town,buy,now).board)
            }
            assertEquals(town,Town.apply(board,town,TownAction.Build(building,3),now).town)
        }
    }

    @Test fun storageRespectsWorldAndDoesNotDuplicate() {
        val cell=board.grid.indices.first { GameEngine.isEmptyOpenCell(board,it) }
        val loaded=board.copy(grid=board.grid.toMutableList().apply { set(cell,9) })
        val put=Town.apply(loaded,TownState(warehouse=1),TownAction.Deposit(9),now)
        assertNull(put.board.grid[cell])
        assertEquals(listOf(9),put.town.stock[theme.id])
        val cafe=board.copy(themeId=ThemeCatalog.KAWIARNIA_ID)
        val get=TownAction.Withdraw(9)
        assertEquals(put.town,Town.apply(cafe,put.town,get,now).town)
        val full=board.copy(grid=List(board.cellCount){1})
        assertEquals(put.town,Town.apply(full,put.town,get,now).town)
        val result=Town.apply(put.board,put.town,get,now)
        assertTrue(result.town.stock[theme.id].isNullOrEmpty())
        assertEquals(1,result.board.grid.count { it==9 })
        assertEquals(result.board,Town.apply(result.board,result.town,get,now).board)
    }

    @Test fun harvestWaitsForTimeSpaceAndCorrectWorld() {
        val town=TownState(greenhouse=2)
        val start=Town.apply(board,town,TownAction.Plant(Crop.PEPPER),now)
        assertEquals(now+900000,start.town.readyAt)
        val due=start.town.readyAt
        assertEquals(start.town,Town.apply(board,start.town,TownAction.Collect,due-1).town)
        assertEquals(start.town,Town.apply(board,start.town,TownAction.Plant(Crop.TOMATO),due).town)
        val full=board.copy(grid=List(board.cellCount){1})
        assertEquals(start.town,Town.apply(full,start.town,TownAction.Collect,due).town)
        assertEquals(start.town,Town.apply(board.copy(themeId=ThemeCatalog.KAWIARNIA_ID),start.town,TownAction.Collect,due).town)
        val first=Town.apply(board,start.town,TownAction.Collect,due)
        assertEquals(1,first.town.quantity)
        val second=Town.apply(first.board,first.town,TownAction.Collect,due+5000)
        assertEquals(town,second.town)
        assertEquals(board.grid.count { it==3 }+2,second.board.grid.count { it==3 })
    }

    @Test fun workshopUsesRipeCropThenWarehouseEvenFromCafe() {
        val cafe=board.copy(themeId=ThemeCatalog.KAWIARNIA_ID)
        val town=TownState(workshop=2,greenhouse=1,crop=2,quantity=1,readyAt=now,warehouse=1,
            stock=mapOf(theme.id to listOf(2)))
        val craft=TownAction.Craft(Crop.TOMATO)
        val first=Town.apply(cafe,town,craft,now)
        assertEquals(town.stock,first.town.stock)
        assertEquals(0,first.town.quantity)
        val second=Town.apply(first.board,first.town,craft,now)
        assertEquals(cafe.shovelBoosterCount+4,second.board.shovelBoosterCount)
        assertEquals(cafe.grid,second.board.grid)
        assertEquals(second.board,Town.apply(second.board,second.town,craft,now).board)
    }
}
