package com.yukiteka.shared.validation

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class IdentifiersTest {
    @Test
    fun validatesIsbn10() {
        assertTrue(Identifiers.isValidIsbn("0-306-40615-2"))
        assertTrue(Identifiers.isValidIsbn("0306406152"))
        assertFalse(Identifiers.isValidIsbn("0-306-40615-3"))
    }

    @Test
    fun validatesIsbn13() {
        assertTrue(Identifiers.isValidIsbn("978-84-376-0494-7"))
        assertTrue(Identifiers.isValidIsbn("9780306406157"))
        assertFalse(Identifiers.isValidIsbn("978-84-376-0494-8"))
    }

    @Test
    fun rejectsMalformedIsbn() {
        assertFalse(Identifiers.isValidIsbn("12345"))
        assertFalse(Identifiers.isValidIsbn("978 84 376 0494 7"))
        assertFalse(Identifiers.isValidIsbn("abcdefghij"))
    }

    @Test
    fun validatesIssn() {
        assertTrue(Identifiers.isValidIssn("0028-1263"))
        assertTrue(Identifiers.isValidIssn("00281263"))
        assertFalse(Identifiers.isValidIssn("0028-1264"))
    }

    @Test
    fun validatesBcp47Tags() {
        assertTrue(Identifiers.isValidBcp47("es"))
        assertTrue(Identifiers.isValidBcp47("zh-Hant"))
        assertTrue(Identifiers.isValidBcp47("en-US"))
        assertFalse(Identifiers.isValidBcp47(""))
        assertFalse(Identifiers.isValidBcp47("es_ES"))
    }

    @Test
    fun rejectsUnsafeCoverFileNames() {
        assertTrue(Identifiers.isSafeFileName("covers/cover.jpg"))
        assertFalse(Identifiers.isSafeFileName("/absolute/cover.jpg"))
        assertFalse(Identifiers.isSafeFileName("../cover.jpg"))
        assertFalse(Identifiers.isSafeFileName("covers/../cover.jpg"))
        assertFalse(Identifiers.isSafeFileName("C:\\covers\\cover.jpg"))
    }
}
