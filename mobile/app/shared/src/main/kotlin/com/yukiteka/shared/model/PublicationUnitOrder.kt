package com.yukiteka.shared.model

/**
 * Canonical display order for the units of a collection.
 *
 * The stored order is not significant: the user interface always sorts units
 * with this comparator so that numbered [UnitType.MAIN] volumes appear first
 * and [UnitType.EXTRA] units appear afterwards as text.
 */
object PublicationUnitOrder {
    val comparator: Comparator<PublicationUnit> = Comparator { first, second ->
        compare(first.type, first.label, second.type, second.label)
    }

    /**
     * Compares two units by type and label.
     *
     * Numbered main units are ordered numerically. Main units without a numeric
     * label follow the numbered ones and are ordered as text. Extras are always
     * ordered as text, ignoring case for the first comparison.
     */
    fun compare(
        firstType: UnitType,
        firstLabel: String,
        secondType: UnitType,
        secondLabel: String,
    ): Int {
        if (firstType != secondType) {
            return firstType.ordinal.compareTo(secondType.ordinal)
        }
        return when (firstType) {
            UnitType.MAIN -> compareMainLabels(firstLabel, secondLabel)
            UnitType.EXTRA -> compareText(firstLabel, secondLabel)
        }
    }

    private fun compareMainLabels(first: String, second: String): Int {
        val firstNumber = first.trim().toIntOrNull()
        val secondNumber = second.trim().toIntOrNull()
        return when {
            firstNumber != null && secondNumber != null -> firstNumber.compareTo(secondNumber)
            firstNumber != null -> -1
            secondNumber != null -> 1
            else -> compareText(first, second)
        }
    }

    private fun compareText(first: String, second: String): Int {
        val firstText = first.trim()
        val secondText = second.trim()
        val ignoringCase = firstText.compareTo(secondText, ignoreCase = true)
        return if (ignoringCase != 0) ignoringCase else firstText.compareTo(secondText)
    }
}
