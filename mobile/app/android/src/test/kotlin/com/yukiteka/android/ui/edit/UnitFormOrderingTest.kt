package com.yukiteka.android.ui.edit

import com.yukiteka.shared.model.UnitType
import org.junit.Assert.assertEquals
import org.junit.Test

class UnitFormOrderingTest {
    @Test
    fun nextMainLabelFollowsTheHighestNumberedVolume() {
        val units = listOf(
            UnitForm(label = "1"),
            UnitForm(label = "7"),
            UnitForm(label = "Guide", type = UnitType.EXTRA),
        )

        assertEquals("8", nextMainLabel(units))
    }

    @Test
    fun nextMainLabelStartsAtOneWithoutMainUnits() {
        val units = listOf(UnitForm(label = "Guide", type = UnitType.EXTRA))

        assertEquals("1", nextMainLabel(units))
    }

    @Test
    fun bulkAddNumbersVolumesConsecutively() {
        val units = listOf(
            UnitForm(label = "1"),
            UnitForm(label = "3"),
            UnitForm(label = "Guide", type = UnitType.EXTRA),
        )

        val result = addMainUnits(units, 3)

        assertEquals(
            listOf("1", "3", "Guide", "4", "5", "6"),
            result.map { it.label },
        )
        assertEquals(3, result.count { it.type == UnitType.MAIN && it.label in setOf("4", "5", "6") })
    }

    @Test
    fun bulkAddIgnoresNonPositiveCounts() {
        val units = listOf(UnitForm(label = "1"))

        assertEquals(units, addMainUnits(units, 0))
        assertEquals(units, addMainUnits(units, -2))
    }

    @Test
    fun formUnitsUseTheSameOrderAsTheDomain() {
        val units = listOf(
            UnitForm(label = "Extra", type = UnitType.EXTRA),
            UnitForm(label = "10"),
            UnitForm(label = "2"),
            UnitForm(label = "1"),
        )

        assertEquals(
            listOf("1", "2", "10", "Extra"),
            units.sortedWith(unitFormOrder).map { it.label },
        )
    }
}
