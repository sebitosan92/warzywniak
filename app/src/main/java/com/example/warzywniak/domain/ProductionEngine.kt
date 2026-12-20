package com.example.warzywniak.domain

import com.example.warzywniak.model.*

internal object ProductionEngine {
    private fun consume(stock: Map<String,List<Int>>, item: Ingredient): Map<String,List<Int>> {
        val left = stock.getValue(item.world) - item.level
        return if (left.isEmpty()) stock-item.world else stock+(item.world to left)
    }

    fun apply(board: BoardSaveState,town: TownState,action: TownAction,now: Long): TownResult {
        fun reject(reason: String) = TownResult(board,town,reason)
        if (town.warehouse==0) return reject("Najpierw zbuduj magazyn.")
        val factory = town.production
        return when (action) {
            is TownAction.BuyMachine -> {
                val machine = action.machine
                if (factory.unlocked(machine)) return reject("Masz już tę maszynę.")
                if (board.coins < machine.cost) return reject("Za mało monet.")
                val coins = board.coins-machine.cost
                val next = board.copy(coins=coins,spawnMultiplier=if (coins<GameEngine.MULTIPLIER_X2_COST) 1 else board.spawnMultiplier)
                TownResult(next,town.copy(production=factory.copy(owned=factory.owned+machine)),
                    "Zakupiono • ${machine.label}")
            }
            is TownAction.Produce -> {
                val recipe = action.recipe
                if (!factory.unlocked(recipe.machine)) return reject("Kup maszynę.")
                if (recipe.machine in factory.jobs) return reject("Maszyna jest zajęta.")
                if (!recipe.requirementsMet(town)) return reject("Brakuje składników w magazynie.")
                val stock = recipe.ingredients.fold(town.stock,::consume)
                val jobs = factory.jobs+(recipe.machine to Batch(recipe,now+recipe.duration))
                TownResult(board,town.copy(stock=stock,production=factory.copy(jobs=jobs)),
                    "Produkcja trwa także po wyjściu z gry.")
            }
            is TownAction.Dispatch -> {
                val batch = action.batch
                val recipe = batch.recipe
                if (factory.jobs[recipe.machine]!=batch || now<batch.finish) return reject("Produkt nie jest gotowy.")
                if (action.contract && !recipe.extra.available(town)) return reject("Brakuje dodatku do kontraktu.")
                val stock = if (action.contract) consume(town.stock,recipe.extra) else town.stock
                val pay = if (action.contract) recipe.reward else recipe.sale
                val bonus = if (action.contract && factory.nextBonus) 3 else 0
                val next = factory.copy(jobs=factory.jobs-recipe.machine,
                    deliveries=factory.deliveries+if (action.contract) 1 else 0)
                TownResult(board.copy(coins=board.coins+pay,gems=board.gems+bonus),
                    town.copy(stock=stock,production=next),
                    "+$pay monet" + if (bonus>0) " i 3 diamenty za pięć kontraktów!" else "")
            }
            else -> error("Nieobsługiwana czynność w przetwórni")
        }
    }
}
