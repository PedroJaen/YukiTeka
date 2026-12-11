package com.yukiteka.shared.validation

import com.yukiteka.shared.json.LibraryJson
import com.yukiteka.shared.model.LibraryDocument
import org.junit.Assert.assertTrue
import org.junit.Test

class LibraryValidatorTest {
    @Test
    fun duplicatePublicationIdsAreRejected() {
        val document = decodeExample()
        val duplicated = document.copy(
            publications = document.publications + document.publications.first(),
        )
        val issues = LibraryValidator.validate(duplicated)
        assertTrue(issues.any { it.code == ValidationCode.DUPLICATE_ID })
    }

    @Test
    fun unsupportedSchemaVersionIsRejected() {
        val issues = LibraryValidator.validate(
            decodeExample().copy(schemaVersion = 2),
        )
        assertTrue(issues.any { it.field == "schemaVersion" && it.code == ValidationCode.UNSUPPORTED_VERSION })
    }

    @Test
    fun libraryIdMustBeUuid() {
        val issues = LibraryValidator.validate(
            decodeExample().copy(libraryId = "library"),
        )
        assertTrue(issues.any { it.field == "libraryId" })
    }

    private fun decodeExample(): LibraryDocument =
        LibraryJson.decode(
            checkNotNull(javaClass.getResourceAsStream("/examples/library.example.json"))
                .bufferedReader(Charsets.UTF_8)
                .use { it.readText() },
        )
}
