package com.yukiteka.shared.json

import com.yukiteka.shared.model.Checksum
import com.yukiteka.shared.model.Generator
import com.yukiteka.shared.model.LibraryDocument
import com.yukiteka.shared.validation.LibraryValidator
import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class LibraryJsonTest {
    @Test
    fun exampleDecodesAndValidates() {
        val document = decodeExample()
        val issues = LibraryValidator.validate(document)
        assertTrue(issues.toString(), issues.isEmpty())
        assertEquals(7, document.publications.size)
    }

    @Test
    fun collectionRoundTripPreservesUnitsAndReferences() {
        val original = decodeExample()
        val roundTripped = LibraryJson.decode(LibraryJson.encode(original))
        val collection = roundTripped.publications.single { it.totalPublished == 12 }
        assertEquals(6, collection.units.size)
        assertEquals(
            listOf("1", "2", "3", "4", "5", "Guía de personajes"),
            collection.units.map { it.label },
        )
        assertEquals(
            listOf("6", "7", "8", "9", "10", "11", "12"),
            collection.let { com.yukiteka.shared.model.CollectionProgress.from(it)?.missingLabels },
        )
        val special = roundTripped.publications.single { it.collectionId != null }
        assertEquals(collection.id, special.collectionId)
    }

    @Test
    fun encodeDecodeRoundTripPreservesData() {
        val original = decodeExample()
        val roundTripped = LibraryJson.decode(LibraryJson.encode(original))
        assertEquals(original, roundTripped)
    }

    @Test
    fun checksumIsDeterministic() {
        val publications = decodeExample().publications
        assertEquals(
            LibraryChecksum.compute(publications),
            LibraryChecksum.compute(publications),
        )
    }

    @Test
    fun checksumChangesWhenContentChanges() {
        val publications = decodeExample().publications
        val changed = publications.toMutableList().apply {
            this[0] = this[0].copy(title = "Otro título")
        }
        assertFalse(
            LibraryChecksum.compute(publications) == LibraryChecksum.compute(changed),
        )
    }

    @Test
    fun checksumMatchesDocumentWithChecksum() {
        val document = decodeExample()
        val withChecksum = document.copy(
            checksum = Checksum(value = LibraryChecksum.compute(document.publications)),
        )
        assertTrue(LibraryChecksum.matches(withChecksum))
        assertFalse(
            LibraryChecksum.matches(
                withChecksum.copy(publications = withChecksum.publications.drop(1)),
            ),
        )
    }

    @Test
    fun checksumIgnoresCustomFieldInsertionOrder() {
        val publication = decodeExample().publications.first()
        val first = publication.copy(
            customFields = linkedMapOf("Autoría" to "Uno", "a" to "Dos"),
        )
        val second = publication.copy(
            customFields = linkedMapOf("a" to "Dos", "Autoría" to "Uno"),
        )
        assertEquals(
            LibraryChecksum.compute(listOf(first)),
            LibraryChecksum.compute(listOf(second)),
        )
    }

    @Test
    fun checksumIsStableForUnicodeContent() {
        val publication = decodeExample().publications.first().copy(
            title = "夜は短し歩けよ乙女",
            customFields = mapOf("Ключ" to "Значение"),
        )
        assertEquals(
            LibraryChecksum.compute(listOf(publication)),
            LibraryChecksum.compute(listOf(publication.copy())),
        )
    }

    @Test
    fun unknownPropertyThrowsLibraryJsonException() {
        assertThrows(LibraryJsonException::class.java) {
            LibraryJson.decode(
                exampleText.replace(
                    "\"libraryId\":",
                    "\"unexpected\": true,\n  \"libraryId\":",
                ),
            )
        }
    }

    @Test
    fun invalidJsonThrowsLibraryJsonException() {
        assertThrows(LibraryJsonException::class.java) {
            LibraryJson.decode("{ not json")
        }
    }

    @Test
    fun unsupportedFormatThrowsLibraryJsonException() {
        assertThrows(LibraryJsonException::class.java) {
            LibraryJson.decode(exampleText.replace("yukiteka-library", "other-library"))
        }
    }

    @Test
    fun missingRequiredFieldThrowsLibraryJsonException() {
        assertThrows(LibraryJsonException::class.java) {
            LibraryJson.decode(
                """
                {
                  "format": "yukiteka-library",
                  "schemaVersion": 2,
                  "minReaderVersion": 2,
                  "libraryId": "0f0f5c4e-4b1a-4b7e-9c6a-2f6d0f1a9b3c",
                  "createdAt": "2026-12-01T09:00:00Z",
                  "updatedAt": "2026-12-01T09:00:00Z"
                }
                """.trimIndent(),
            )
        }
    }

    @Test
    fun emptyLibraryEncodesAndDecodes() {
        val library = LibraryDocument(
            libraryId = "0f0f5c4e-4b1a-4b7e-9c6a-2f6d0f1a9b3c",
            generator = Generator(com.yukiteka.shared.model.GeneratorApp.ANDROID, "0.1.0"),
            createdAt = Instant.parse("2026-12-01T09:00:00Z"),
            updatedAt = Instant.parse("2026-12-01T09:00:00Z"),
            publications = emptyList(),
        )
        val decoded = LibraryJson.decode(LibraryJson.encode(library))
        assertEquals(library, decoded)
    }

    private fun decodeExample(): LibraryDocument =
        LibraryJson.decode(exampleText)

    private companion object {
        val exampleText: String by lazy {
            checkNotNull(LibraryJsonTest::class.java.getResourceAsStream("/examples/library.example.json")) {
                "Missing example resource"
            }.bufferedReader(Charsets.UTF_8).use { it.readText() }
        }
    }
}
