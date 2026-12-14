package com.yukiteka.shared.search

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SearchNormalizerTest {
    @Test
    fun removesDiacriticsAndLowercasesLatinText() {
        assertEquals(
            "gabriel garcia marquez",
            SearchNormalizer.normalize("Gabriel García Márquez"),
        )
    }

    @Test
    fun keepsCjkCharactersIntact() {
        assertEquals(
            "鋼の錬金術師 1",
            SearchNormalizer.normalize("鋼の錬金術師 1"),
        )
    }

    @Test
    fun keepsCyrillicCharactersIntact() {
        assertEquals(
            "мастер и маргарита",
            SearchNormalizer.normalize("Мастер и Маргарита"),
        )
    }

    @Test
    fun keepsArabicCharactersIntact() {
        assertEquals(
            "مئة عام من العزلة",
            SearchNormalizer.normalize("مئة عام من العزلة"),
        )
    }

    @Test
    fun collapsesWhitespaceAndTrims() {
        assertEquals(
            "one piece 1",
            SearchNormalizer.normalize("  One   Piece\t1  "),
        )
    }

    @Test
    fun tokenizeSplitsAndDeduplicates() {
        assertEquals(
            listOf("garcia", "marquez"),
            SearchNormalizer.tokenize("García  García Márquez"),
        )
    }

    @Test
    fun normalizeIsIdempotent() {
        val once = SearchNormalizer.normalize("Astérix le Gaulois")
        assertEquals(once, SearchNormalizer.normalize(once))
        assertTrue(once.startsWith("asterix"))
    }
}
