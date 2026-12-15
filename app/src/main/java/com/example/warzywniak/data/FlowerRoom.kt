package com.example.warzywniak.data

import com.example.warzywniak.model.DecorationDef

// Ownership and active variants live in the existing profile, independently of lighting.
private fun group(id: String, names: List<String>) = names.mapIndexed { i, name ->
    DecorationDef("${id}_$i", name, "", listOf(0, 200, 350)[i])
}

object FlowerRoom : RoomCatalog() {
    val labels = listOf("Fotel", "Lampa", "Kwiaty", "Dywan")
    override val slots = listOf(
        group("flower_seat", listOf("Różany", "Szałwiowy", "Wiklinowy")),
        group("flower_light", listOf("Miodowa", "Witrażowa", "Turkusowa")),
        group("flower_basket", listOf("Róże", "Glicynia", "Słoneczniki")),
        group("flower_rug", listOf("Róże", "Listki", "Stokrotki"))
    )
}

object MarketRoom : RoomCatalog() {
    val labels = listOf("Wózek", "Markiza", "Skrzynki", "Lampki")
    override val slots = listOf(
        group("market_cart", listOf("Błękitny", "Czerwony", "Dębowy")),
        group("market_awning", listOf("Zielona", "Wiśniowa", "Błękitna")),
        group("market_crate", listOf("Pomidory", "Sałaty", "Dynie")),
        group("market_lights", listOf("Żarówki", "Lampiony", "Gwiazdki"))
    )
}

sealed class RoomCatalog {
    abstract val slots: List<List<DecorationDef>>
    val options by lazy { slots.flatten() }
    fun index(active: Set<String>, slot: Int) = slots[slot].indexOf(selected(active,slot))
    fun slotFor(id: String) = slots.firstOrNull { group -> group.any { it.id == id } }
    fun selected(active: Set<String>, slot: Int) =
        slots[slot].firstOrNull { it.id in active } ?: slots[slot].first()
    fun select(active: Set<String>, id: String): Set<String> {
        val group = slotFor(id) ?: return active + id
        return (active - group.map { it.id }.toSet()) + id
    }
}
