package com.yukiteka.shared.validation

import com.yukiteka.shared.json.LibraryJson
import com.yukiteka.shared.model.LibraryDocument
import com.yukiteka.shared.model.PublicationKind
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
            decodeExample().copy(schemaVersion = 3),
        )
        assertTrue(issues.any { it.field == "schemaVersion" && it.code == ValidationCode.UNSUPPORTED_VERSION })
    }

    @Test
    fun collectionReferenceMustExist() {
        val document = decodeExample()
        val special = document.publications.single { it.collectionId != null }
        val broken = document.copy(
            publications = document.publications.map { publication ->
                if (publication.id == special.id) {
                    publication.copy(collectionId = "bbbbbbbb-cccc-4ddd-8eee-ffffffffffff")
                } else {
                    publication
                }
            },
        )
        val issues = LibraryValidator.validate(broken)
        assertTrue(issues.any { it.field.endsWith("collectionId") && it.code == ValidationCode.INVALID_RELATION })
    }

    @Test
    fun collectionReferenceMustTargetACollection() {
        val document = decodeExample()
        val collection = document.publications.single { it.kind == PublicationKind.COLLECTION }
        val special = document.publications.single { it.collectionId != null }
        val broken = document.copy(
            publications = document.publications.map { publication ->
                when (publication.id) {
                    collection.id -> publication.copy(
                        kind = PublicationKind.SINGLE,
                        totalPublished = null,
                        units = emptyList(),
                    )
                    special.id -> publication.copy(collectionId = collection.id)
                    else -> publication
                }
            },
        )
        val issues = LibraryValidator.validate(broken)
        assertTrue(issues.any { it.field.endsWith("collectionId") && it.code == ValidationCode.INVALID_RELATION })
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
