package com.yukiteka.android.ui.edit

import com.yukiteka.shared.model.PublicationUnitOrder
import com.yukiteka.shared.model.UnitType

/**
 * Orders form units with the same rules used by the collection detail screen.
 */
internal val unitFormOrder: Comparator<UnitForm> = Comparator { first, second ->
    PublicationUnitOrder.compare(first.type, first.label, second.type, second.label)
}

/**
 * Returns the label that the next main volume should use.
 */
internal fun nextMainLabel(units: List<UnitForm>): String {
    val highest = units
        .filter { it.type == UnitType.MAIN }
        .mapNotNull { it.label.trim().toIntOrNull() }
        .maxOrNull() ?: 0
    return (highest + 1).toString()
}

/**
 * Appends [count] main volumes numbered consecutively after the current ones.
 * Non-positive counts leave the list unchanged.
 */
internal fun addMainUnits(units: List<UnitForm>, count: Int): List<UnitForm> {
    if (count <= 0) return units
    val first = nextMainLabel(units).toInt()
    return units + List(count) { offset -> UnitForm(label = (first + offset).toString()) }
}
