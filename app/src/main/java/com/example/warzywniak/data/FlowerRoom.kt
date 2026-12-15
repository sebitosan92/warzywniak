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

object CafeRoom : RoomCatalog() {
    val labels = listOf("Ekspres", "Kanapa", "Lampy", "Drapak")
    private fun variants(key: String, vararg names: String) = names.mapIndexed { i,name ->
        DecorationDef("cafe_${key}_$i", name, "", listOf(0,1250,4000)[i])
    }
    override val slots = listOf(
        variants("machine","Miętowy","Wiśniowy","Perłowy"),
        variants("sofa","Turkusowa","Różowa","Karmelowa"),
        variants("lamp","Miedziane","Szklane","Złote"),
        variants("tower","Drewniany","Pluszowy","Wiklinowy")
    )
}

object CafeEvening {
    const val cost = 1500
    const val duration = 5
    fun available(coins: Int, remaining: Int) = remaining == 0 && coins >= cost
    fun delivered(profile: com.example.warzywniak.model.CozyProfileState): com.example.warzywniak.model.CozyProfileState {
        if (profile.cafeRemaining <= 0) return profile
        val last = profile.cafeRemaining == 1
        val picture = CafeRoom.slots.indices.joinToString("") { CafeRoom.index(profile.activeDecorations,it).toString() }
        return profile.copy(cafeRemaining = profile.cafeRemaining-1,
            cafeEvenings = profile.cafeEvenings + if (last) 1 else 0,
            cafePhotos = if (last) profile.cafePhotos + picture else profile.cafePhotos)
    }
}
