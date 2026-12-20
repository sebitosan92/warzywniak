package com.example.warzywniak

import com.example.warzywniak.data.ThemeCatalog
import com.example.warzywniak.domain.*
import com.example.warzywniak.model.*
import org.junit.Assert.*
import org.junit.Test

class ProductionTest {
    private val board=GameEngine.replayBoard(ThemeCatalog.byId(ThemeCatalog.KAWIARNIA_ID),0).copy(coins=20000)
    private val veg=ThemeCatalog.WARZYWNIAK_ID
    private val flowers=ThemeCatalog.KWIACIARNIA_ID
    private val now=1000000L
    private val empty=TownState(warehouse=1)
    private fun act(town:TownState, action:TownAction, time:Long=now) = Town.apply(board,town,action,time)

    @Test fun everyRecipeConsumesExactlyItsInputsAndDeliversOnce() {
        for (recipe in Recipe.entries) {
            val stock=(recipe.ingredients+recipe.extra).groupBy({it.world},{it.level})
            val town=empty.copy(stock=stock,production=Production(setOf(Machine.BLENDER,Machine.WRAPPER),deliveries=4))
            val start=act(town,TownAction.Produce(recipe))
            assertEquals(board,start.board)
            assertEquals(1,start.town.stock.values.flatten().size)
            val batch=start.town.production.jobs.getValue(recipe.machine)
            assertEquals(now+recipe.duration,batch.finish)
            val deliver=TownAction.Dispatch(batch,true)
            assertEquals(start.town,act(start.town,deliver,batch.finish-1).town)
            val end=act(start.town,deliver,batch.finish)
            assertTrue(end.town.stock.isEmpty())
            assertEquals(5,end.town.production.deliveries)
            assertEquals(board.coins+recipe.reward,end.board.coins)
            assertEquals(board.gems+3,end.board.gems)
            assertEquals(end.board,Town.apply(end.board,end.town,deliver,batch.finish).board)
        }
    }

    @Test fun missingExtraLeavesSaleAvailable() {
        val town=empty.copy(stock=mapOf(veg to listOf(1,2)))
        val start=act(town,TownAction.Produce(Recipe.SALAD))
        val batch=start.town.production.jobs.getValue(Machine.STOVE)
        val blocked=act(start.town,TownAction.Dispatch(batch,true),batch.finish)
        assertEquals(start.town,blocked.town)
        val sale=act(start.town,TownAction.Dispatch(batch,false),batch.finish)
        assertEquals(0,sale.town.production.deliveries)
        assertEquals(board.coins+Recipe.SALAD.sale,sale.board.coins)
    }

    @Test fun machinesAreIndependentAndRepeatedIngredientsAreRequired() {
        val town=empty.copy(stock=mapOf(veg to listOf(4,1,2,2,3)))
        val buy=TownAction.BuyMachine(Machine.BLENDER)
        val bought=act(town,buy)
        assertEquals(13500,bought.board.coins)
        assertEquals(bought.board,Town.apply(bought.board,bought.town,buy,now).board)
        val juice=TownAction.Produce(Recipe.JUICE)
        assertEquals(bought.town,act(bought.town,juice).town)
        val salad=act(bought.town,TownAction.Produce(Recipe.SALAD))
        assertEquals(salad.town,act(salad.town,TownAction.Produce(Recipe.STEW)).town)
        val parallel=act(salad.town.copy(stock=mapOf(veg to listOf(4,4,4))),juice)
        assertEquals(2,parallel.town.production.jobs.size)
        assertEquals(listOf(4),parallel.town.stock[veg])
    }

    @Test fun lockedMachineAndWrongWorldCannotSupplyIngredients() {
        val town=empty.copy(stock=mapOf(veg to listOf(4,4),flowers to listOf(1,2)))
        assertEquals(town,act(town,TownAction.Produce(Recipe.JUICE)).town)
        assertEquals(town,act(town,TownAction.Produce(Recipe.SALAD)).town)
        val poor=board.copy(coins=6499)
        assertEquals(poor,Town.apply(poor,town,TownAction.BuyMachine(Machine.BLENDER),now).board)
        assertEquals(TownState(),act(TownState(),TownAction.BuyMachine(Machine.BLENDER)).town)
    }
}
