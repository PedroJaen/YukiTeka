package com.yukiteka.shared.model

import org.junit.Assert.assertEquals
import org.junit.Test

class PublicationUnitOrderTest {
    @Test
    fun mainUnitsComeBeforeExtrasAndAreOrderedNumerically() {
        val units = listOf(
            unit("Extra B", UnitType.EXTRA),
            unit("10"),
            unit("2"),
            unit("Extra A", UnitType.EXTRA),
            unit("1"),
        )

        assertEquals(
            listOf("1", "2", "10", "Extra A", "Extra B"),
            units.sortedWith(PublicationUnitOrder.comparator).map { it.label },
        )
    }

    @Test
    fun nonNumericMainUnitsFollowTheNumberedOnes() {
        val units = listOf(
            unit("Anuario"),
            unit("2"),
            unit("Otra guía"),
            unit("1"),
        )

        assertEquals(
            listOf("1", "2", "Anuario", "Otra guía"),
            units.sortedWith(PublicationUnitOrder.comparator).map { it.label },
        )
    }

    @Test
    fun extrasAreOrderedAsTextIgnoringCase() {
        val units = listOf(
            unit("zeta", UnitType.EXTRA),
            unit("Alpha", UnitType.EXTRA),
            unit("beta", UnitType.EXTRA),
        )

        assertEquals(
            listOf("Alpha", "beta", "zeta"),
            units.sortedWith(PublicationUnitOrder.comparator).map { it.label },
        )
    }

    private fun unit(
        label: String,
        type: UnitType = UnitType.MAIN,
    ) = PublicationUnit(
        label = label,
        type = type,
        owned = true,
        formats = setOf(UnitFormat.PHYSICAL),
        status = ReadingStatus.UNREAD,
    )
}
