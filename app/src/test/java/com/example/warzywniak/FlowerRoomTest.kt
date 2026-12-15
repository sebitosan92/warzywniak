package com.example.warzywniak

import com.example.warzywniak.data.FlowerRoom
import org.junit.Assert.*
import org.junit.Test

class FlowerRoomTest {
    @Test fun changingOneSlotPreservesOthersAndTheCat() {
        var active = setOf("decor_cat")
        for (slot in FlowerRoom.slots.indices) {
            for (option in FlowerRoom.slots[slot]) {
                val before = FlowerRoom.slots.indices.map { FlowerRoom.selected(active,it) }
                active = FlowerRoom.select(active,option.id)
                assertEquals(option, FlowerRoom.selected(active,slot))
                assertEquals(1, FlowerRoom.slots[slot].count { it.id in active })
                assertTrue("decor_cat" in active)
                for (other in before.indices) if (other != slot)
                    assertEquals(before[other],FlowerRoom.selected(active,other))
            }
        }
        assertEquals(12, FlowerRoom.options.map { it.id }.distinct().size)
    }
}
