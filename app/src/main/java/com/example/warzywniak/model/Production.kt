package com.example.warzywniak.model

import com.example.warzywniak.data.ThemeCatalog.WARZYWNIAK_ID as VEG
import com.example.warzywniak.data.ThemeCatalog.KAWIARNIA_ID as CAFE
import com.example.warzywniak.data.ThemeCatalog.KWIACIARNIA_ID as FLOWERS
import com.example.warzywniak.data.ThemeCatalog.SWIATECZNA_ID as WINTER

enum class Machine(val label: String, val cost: Int, val sprite: Int) {
    STOVE("Kuchnia",0,0), BLENDER("Blender",6500,1), WRAPPER("Pakowarka",9500,2)
}

data class Ingredient(val world: String, val level: Int) {
    fun available(town: TownState) = level in town.stock[world].orEmpty()
}

enum class Recipe(
    val machine: Machine, val label: String, val sprite: Int, val minutes: Int,
    val ingredients: List<Ingredient>, val sale: Int, val contract: String,
    val extra: Ingredient, val reward: Int
) {
    SALAD(Machine.STOVE,"Sałatka",3,3,listOf(Ingredient(VEG,1),Ingredient(VEG,2)),45,
        "Piknik w parku",Ingredient(FLOWERS,3),105),
    STEW(Machine.STOVE,"Leczo",4,10,listOf(Ingredient(VEG,2),Ingredient(VEG,3)),80,
        "Obiad w schronisku",Ingredient(WINTER,6),200),
    JUICE(Machine.BLENDER,"Sok marchewkowy",5,6,listOf(Ingredient(VEG,4),Ingredient(VEG,4)),110,
        "Śniadanie w kawiarni",Ingredient(CAFE,3),180),
    LATTE(Machine.BLENDER,"Lawendowe latte",6,15,listOf(Ingredient(CAFE,3),Ingredient(FLOWERS,5)),140,
        "Podwieczorek",Ingredient(CAFE,7),310),
    BOUQUET(Machine.WRAPPER,"Wiosenny bukiet",7,8,listOf(Ingredient(FLOWERS,3),Ingredient(FLOWERS,4)),100,
        "Przyjęcie weselne",Ingredient(CAFE,8),330),
    HAMPER(Machine.WRAPPER,"Kosz świąteczny",8,5,listOf(Ingredient(WINTER,1),Ingredient(WINTER,2)),55,
        "Jarmark zimowy",Ingredient(FLOWERS,5),170);

    val duration get() = minutes * 60_000L
    fun requirementsMet(town: TownState) = ingredients.groupingBy { it }.eachCount().all { (item,n) ->
        town.stock[item.world].orEmpty().count { it==item.level } >= n
    }
}

data class Batch(val recipe: Recipe, val finish: Long)

data class Production(
    val owned: Set<Machine> = emptySet(),
    val jobs: Map<Machine,Batch> = emptyMap(),
    val deliveries: Int = 0
) {
    fun unlocked(machine: Machine) = machine == Machine.STOVE || machine in owned
    val nextBonus get() = deliveries%5==4
}
