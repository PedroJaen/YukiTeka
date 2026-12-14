package com.yukiteka.shared.search

import java.text.Normalizer
import java.util.Locale

/**
 * Builds the normalized form used by derived search indexes.
 *
 * The original value is never modified. Normalization only applies to search
 * and sort columns so that comparisons ignore case and combining diacritics
 * while still preserving the user's text.
 */
object SearchNormalizer {
    private val WHITESPACE = Regex("\\s+")

    fun normalize(value: String): String {
        val decomposed = Normalizer.normalize(value, Normalizer.Form.NFD)
        val withoutMarks = buildString(decomposed.length) {
            var previousBase: Char? = null
            for (character in decomposed) {
                val type = Character.getType(character)
                val isMark = type == Character.NON_SPACING_MARK.toInt() ||
                    type == Character.COMBINING_SPACING_MARK.toInt() ||
                    type == Character.ENCLOSING_MARK.toInt()
                if (isMark && previousBase != null && previousBase.isDiacriticBase()) {
                    continue
                }
                append(character)
                if (!isMark) {
                    previousBase = character
                }
            }
        }
        return Normalizer.normalize(withoutMarks, Normalizer.Form.NFC)
            .lowercase(Locale.ROOT)
            .replace(WHITESPACE, " ")
            .trim()
    }

    /**
     * Diacritics are stripped only from scripts where they are normally
     * optional for reading. Arabic, Hebrew and Indic combining marks change
     * the word itself and must be preserved.
     */
    private fun Char.isDiacriticBase(): Boolean =
        when (Character.UnicodeScript.of(code)) {
            Character.UnicodeScript.LATIN,
            Character.UnicodeScript.GREEK,
            Character.UnicodeScript.CYRILLIC,
            -> true

            else -> false
        }

    /**
     * Splits a search expression into normalized tokens.
     *
     * Every token must match for a publication to be considered a result.
     */
    fun tokenize(value: String): List<String> =
        normalize(value)
            .split(' ')
            .filter { it.isNotEmpty() }
            .distinct()
}
