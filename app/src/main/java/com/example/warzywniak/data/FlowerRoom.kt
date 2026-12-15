package com.example.warzywniak.data

import com.example.warzywniak.model.DecorationDef

// Ownership and active variants live in the existing profile, independently of lighting.
object FlowerRoom {
    val labels = listOf("Fotel", "Lampa", "Kwiaty", "Dywan")
    private fun group(id: String, names: List<String>) = names.mapIndexed { i, name ->
        DecorationDef("flower_${id}_$i", name, "", listOf(0, 200, 350)[i])
    }
    val slots = listOf(
        group("seat", listOf("Różany", "Szałwiowy", "Wiklinowy")),
        group("light", listOf("Miodowa", "Witrażowa", "Turkusowa")),
        group("basket", listOf("Róże", "Glicynia", "Słoneczniki")),
        group("rug", listOf("Róże", "Listki", "Stokrotki"))
    )
    val options = slots.flatten()
    fun slotFor(id: String) = slots.firstOrNull { group -> group.any { it.id == id } }
    fun selected(active: Set<String>, slot: Int) =
        slots[slot].firstOrNull { it.id in active } ?: slots[slot].first()
    fun select(active: Set<String>, id: String): Set<String> {
        val group = slotFor(id) ?: return active + id
        return (active - group.map { it.id }.toSet()) + id
    }
}
