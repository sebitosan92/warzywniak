package com.example.warzywniak.domain

import com.example.warzywniak.data.ThemeCatalog
import com.example.warzywniak.model.*

enum class Building(val label: String, val costs: List<Int>) {
    WAREHOUSE("Magazyn", listOf(5000,7500,12000)),
    GREENHOUSE("Szklarnia", listOf(8000,12000,18000)),
    WORKSHOP("Warsztat", listOf(12000,18000,25000));

    fun level(town: TownState) = when (this) {
        WAREHOUSE -> town.warehouse
        GREENHOUSE -> town.greenhouse
        WORKSHOP -> town.workshop
    }
}

enum class Crop(val level: Int, val minutes: Int, val tool: String, val icon: String) {
    TOMATO(2,5,"Łopatka","SHOVEL"),
    PEPPER(3,15,"Konewka","WATERING_CAN"),
    CARROT(4,30,"Nawóz","FERTILIZER")
}

sealed interface TownAction {
    data class BuyMachine(val machine: Machine): TownAction
    data class Produce(val recipe: Recipe): TownAction
    data class Dispatch(val batch: Batch, val contract: Boolean): TownAction
    data class Build(val building: Building, val expectedLevel: Int): TownAction
    data class Deposit(val level: Int): TownAction
    data class Withdraw(val level: Int): TownAction
    data class Plant(val crop: Crop): TownAction
    data object Collect: TownAction
    data class Craft(val crop: Crop): TownAction
}

data class TownResult(val board: BoardSaveState, val town: TownState, val message: String)

object Town {
    fun apply(board: BoardSaveState, town: TownState, action: TownAction, now: Long): TownResult {
        if (board.tutorialStep != TutorialStep.DONE)
            return TownResult(board,town,"Najpierw ukończ samouczek.")
        val market = ThemeCatalog.WARZYWNIAK_ID
        val stock = town.stock[board.themeId].orEmpty()
        fun reject(reason: String) = TownResult(board,town,reason)
        fun movable(level: Int) = board.grid.indices.firstOrNull {
            board.grid[it] == level && GameEngine.canDragFromCell(board,it)
        }
        fun remove(index: Int) = board.copy(grid=board.grid.toMutableList().apply { set(index,null) })
        fun useCrop() = if (town.quantity == 1) town.copy(crop=0,quantity=0,readyAt=0)
            else town.copy(quantity=town.quantity-1)
        fun place(level: Int, next: TownState): TownResult {
            val empty = board.grid.indices.firstOrNull { GameEngine.isEmptyOpenCell(board,it) }
                ?: return reject("Zwolnij pole na planszy. Produkt czeka na odbiór.")
            return TownResult(board.copy(grid=board.grid.toMutableList().apply { set(empty,level) },
                highestDiscoveredLevel=maxOf(board.highestDiscoveredLevel,level)),next,"Produkt jest na planszy.")
        }
        return when (action) {
            is TownAction.BuyMachine, is TownAction.Produce, is TownAction.Dispatch ->
                ProductionEngine.apply(board,town,action,now)
            is TownAction.Build -> {
                val building = action.building
                val level = building.level(town)
                if (level != action.expectedLevel) return reject("Poziom budynku już się zmienił.")
                val price = building.costs.getOrNull(level) ?: return reject("Maksymalny poziom.")
                if (board.coins < price) return reject("Brakuje ${price-board.coins} monet.")
                val next = when (building) {
                    Building.WAREHOUSE -> town.copy(warehouse=level+1)
                    Building.GREENHOUSE -> town.copy(greenhouse=level+1)
                    Building.WORKSHOP -> town.copy(workshop=level+1)
                }
                val coins = board.coins-price
                TownResult(board.copy(coins=coins,spawnMultiplier=if (coins < GameEngine.MULTIPLIER_X2_COST) 1
                    else board.spawnMultiplier),next,"${building.label} • poziom ${level+1}")
            }
            is TownAction.Deposit -> {
                if (stock.size >= town.capacity) return reject("Brak wolnego miejsca w magazynie.")
                val from = movable(action.level) ?: return reject("Nie ma takiego produktu na wolnym polu.")
                TownResult(remove(from),town.copy(stock=town.stock+(board.themeId to (stock+action.level))),
                    "Przeniesiono do magazynu.")
            }
            is TownAction.Withdraw -> {
                if (action.level !in stock) return reject("Nie ma takiego produktu w magazynie.")
                val items = stock-action.level
                place(action.level,town.copy(stock=if (items.isEmpty()) town.stock-board.themeId
                    else town.stock+(board.themeId to items)))
            }
            is TownAction.Plant -> {
                if (town.greenhouse == 0 || town.quantity > 0) return reject("Potrzebujesz wolnej szklarni.")
                TownResult(board,town.copy(crop=action.crop.level,quantity=town.greenhouse,
                    readyAt=now+action.crop.minutes*60000L),"Posadzono. Uprawa rośnie także po wyjściu z gry.")
            }
            TownAction.Collect -> {
                if (board.themeId != market) return reject("Odbierz plon w Warzywniaku.")
                if (!town.ready(now)) return reject("Plon jeszcze nie dojrzał.")
                place(town.crop,useCrop())
            }
            is TownAction.Craft -> {
                if (town.workshop == 0) return reject("Najpierw zbuduj warsztat.")
                val crop = action.crop
                val stored = town.stock[market].orEmpty()
                val (source,next) = when {
                    town.crop == crop.level && town.ready(now) -> board to useCrop()
                    crop.level in stored -> board to town.copy(stock=if (stored.size==1) town.stock-market
                        else town.stock+(market to (stored-crop.level)))
                    board.themeId == market -> {
                        val index = movable(crop.level) ?: return reject("Brak składnika.")
                        remove(index) to town
                    }
                    else -> return reject("Potrzebujesz plonu lub warzywa w magazynie.")
                }
                val count = town.workshop
                val result = when (crop) {
                    Crop.TOMATO -> source.copy(shovelBoosterCount=source.shovelBoosterCount+count)
                    Crop.PEPPER -> source.copy(wateringBoosterCount=source.wateringBoosterCount+count)
                    Crop.CARROT -> source.copy(fertilizerBoosterCount=source.fertilizerBoosterCount+count)
                }
                TownResult(result,next,"${crop.tool} ×$count • dodano do zapasów.")
            }
        }
    }
}
