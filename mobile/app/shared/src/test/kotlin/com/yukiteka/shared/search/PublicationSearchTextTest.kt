package com.yukiteka.shared.search

import com.yukiteka.shared.model.PartialDate
import com.yukiteka.shared.model.Publication
import com.yukiteka.shared.model.PublicationDraft
import com.yukiteka.shared.model.PublicationKind
import com.yukiteka.shared.model.PublicationType
import com.yukiteka.shared.model.PublicationUnit
import com.yukiteka.shared.model.ReadingStatus
import com.yukiteka.shared.model.UnitFormat
import com.yukiteka.shared.model.UnitType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant

class PublicationSearchTextTest {
    private val publication = Publication(
        id = "f47ac10b-58cc-4372-a567-0e02b2c3d479",
        title = "Cien años de soledad",
        authors = listOf("Gabriel García Márquez"),
        publisher = "Sudamericana",
        publicationDate = PartialDate(1967),
        type = PublicationType.BOOK,
        language = "es",
        isbn = "9780306406157",
        description = "Una saga familiar en Macondo.",
        notes = "Nota privada que no debe indexarse.",
        status = ReadingStatus.READ,
        tags = listOf("Realismo mágico"),
        customFields = mapOf("Edición" to "Conmemorativa"),
        createdAt = Instant.parse("2026-01-01T00:00:00Z"),
        updatedAt = Instant.parse("2026-01-01T00:00:00Z"),
        revision = 1,
    )

    @Test
    fun indexesTheMainSearchableFields() {
        val text = PublicationSearchText.from(publication)

        assertTrue(text.contains("cien anos de soledad"))
        assertTrue(text.contains("gabriel garcia marquez"))
        assertTrue(text.contains("sudamericana"))
        assertTrue(text.contains("9780306406157"))
        assertTrue(text.contains("realismo magico"))
        assertTrue(text.contains("conmemorativa"))
        assertTrue(text.contains("macondo"))
    }

    @Test
    fun excludesPersonalNotes() {
        val text = PublicationSearchText.from(publication)

        assertFalse(text.contains("nota privada"))
    }

    @Test
    fun indexesCollectionUnitLabels() {
        val collection = publication.copy(
            title = "Maga Tsuki",
            kind = PublicationKind.COLLECTION,
            totalPublished = 3,
            units = listOf(
                PublicationUnit(
                    label = "Guía de personajes",
                    type = UnitType.EXTRA,
                    formats = setOf(UnitFormat.DIGITAL),
                ),
            ),
        )

        val text = PublicationSearchText.from(collection)

        assertTrue(text.contains("guia de personajes"))
    }

    @Test
    fun draftAndPublicationProduceTheSameText() {
        val draft = PublicationDraft(
            title = publication.title,
            originalTitle = publication.originalTitle,
            authors = publication.authors,
            publisher = publication.publisher,
            volume = publication.volume,
            publicationDate = publication.publicationDate,
            type = publication.type,
            language = publication.language,
            isbn = publication.isbn,
            issn = publication.issn,
            pageCount = publication.pageCount,
            description = publication.description,
            notes = publication.notes,
            cover = publication.cover,
            status = publication.status,
            rating = publication.rating,
            tags = publication.tags,
            customFields = publication.customFields,
        )

        assertEquals(
            PublicationSearchText.from(publication),
            PublicationSearchText.from(draft),
        )
    }
}
