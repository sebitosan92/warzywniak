package com.example.warzywniak

import com.example.warzywniak.data.*
import com.example.warzywniak.model.CozyProfileState
import org.junit.Assert.*
import org.junit.Test

class CafeTest {
    @Test fun priceAndSlots() {
        val existing = setOf("flower_seat_1","market_cart_2","decor_cat")
        var active = existing
        for ((slot, variants) in CafeRoom.slots.withIndex()) {
            assertEquals(listOf(0,1250,4000), variants.map { it.cost })
            for (variant in variants.reversed()) {
                active = CafeRoom.select(active,variant.id)
                assertEquals(variant,CafeRoom.selected(active,slot))
                assertEquals(variant,CozyCatalog.decorationById(variant.id))
            }
        }
        assertEquals(21000,CafeRoom.options.sumOf { it.cost })
        assertTrue(active.containsAll(existing))
        assertEquals(existing.size+4,active.size)
    }

    @Test fun jazzOnlyOnceAndCollectUniqueSets() {
        assertFalse(CafeEvening.available(1499,0))
        assertTrue(CafeEvening.available(1500,0))
        assertFalse(CafeEvening.available(20000,1))
        var profile = CozyProfileState(activeDecorations=setOf("cafe_sofa_1","decor_cat"))
        repeat(2) {
            profile = profile.copy(cafeRemaining=CafeEvening.duration)
            repeat(4) { profile=CafeEvening.delivered(profile) }
            assertEquals(it,profile.cafeEvenings)
            profile=CafeEvening.delivered(profile)
            assertEquals(it+1,profile.cafeEvenings)
            assertEquals(setOf("0100"),profile.cafePhotos)
            assertSame(profile,CafeEvening.delivered(profile))
        }
    }
}
