package com.yukiteka.android.data

import com.yukiteka.shared.model.Cover
import com.yukiteka.shared.model.CoverKind
import com.yukiteka.shared.model.PartialDate
import com.yukiteka.shared.model.Publication
import com.yukiteka.shared.model.PublicationKind
import com.yukiteka.shared.model.PublicationType
import com.yukiteka.shared.model.PublicationUnit
import com.yukiteka.shared.model.ReadingStatus
import com.yukiteka.shared.model.UnitFormat
import com.yukiteka.shared.model.UnitType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant

class PublicationMapperTest {
    private val publication = Publication(
        id = "f47ac10b-58cc-4372-a567-0e02b2c3d479",
        title = "Cien años de soledad",
        originalTitle = "Cien años de soledad",
        authors = listOf("Gabriel García Márquez"),
        publisher = "Sudamericana",
        volume = "1",
        publicationDate = PartialDate(year = 1967, month = 5, day = 30),
        type = PublicationType.BOOK,
        language = "es",
        isbn = "9780306406157",
        issn = "0378-5955",
        pageCount = 471,
        description = "Una saga familiar en Macondo.",
        notes = "Notas personales.",
        cover = Cover(kind = CoverKind.URL, url = "https://example.com/cover.jpg"),
        status = ReadingStatus.READ,
        rating = 5,
        tags = listOf("realismo mágico", "clásico"),
        customFields = mapOf("Edición" to "Conmemorativa"),
        createdAt = Instant.parse("2026-12-12T10:15:30.123Z"),
        updatedAt = Instant.parse("2026-12-12T11:16:31.456Z"),
        revision = 3,
        lastModifiedBy = "android",
        deletedAt = null,
        conflictOf = null,
    )

    @Test
    fun roundTripPreservesEveryField() {
        val restored = publication.toEntity().toDomain()

        assertEquals(publication, restored)
    }

    @Test
    fun entityStoresNormalizedDerivedColumns() {
        val entity = publication.toEntity()

        assertEquals("cien anos de soledad", entity.titleSort)
        assertTrue(entity.searchText.contains("gabriel garcia marquez"))
        assertTrue(entity.searchText.contains("realismo magico"))
        assertEquals(1967, entity.publicationYear)
        assertEquals(5, entity.publicationMonth)
        assertEquals(30, entity.publicationDay)
        assertEquals(publication.updatedAt.toEpochMilli(), entity.updatedAtMillis)
        assertEquals(publication.createdAt.toEpochMilli(), entity.createdAtMillis)
    }

    @Test
    fun embeddedCoverRoundTrips() {
        val withEmbeddedCover = publication.copy(
            cover = Cover(kind = CoverKind.EMBEDDED, fileName = "covers/cover.png"),
        )

        assertEquals(withEmbeddedCover, withEmbeddedCover.toEntity().toDomain())
    }

    @Test
    fun tombstoneRoundTrips() {
        val deleted = publication.copy(deletedAt = Instant.parse("2026-12-13T08:00:00Z"))

        val restored = deleted.toEntity().toDomain()

        assertEquals(deleted, restored)
        assertEquals(
            deleted.deletedAt!!.toEpochMilli(),
            deleted.toEntity().deletedAtMillis,
        )
    }

    @Test
    fun partialDateWithYearOnlyRoundTrips() {
        val yearOnly = publication.copy(
            publicationDate = PartialDate(year = 1984),
            cover = null,
        )

        assertEquals(yearOnly, yearOnly.toEntity().toDomain())
    }

    @Test
    fun collectionRoundTripsUnits() {
        val collection = publication.copy(
            kind = PublicationKind.COLLECTION,
            totalPublished = 3,
            units = listOf(
                PublicationUnit(
                    label = "1",
                    type = UnitType.MAIN,
                    owned = true,
                    formats = setOf(UnitFormat.DIGITAL, UnitFormat.PHYSICAL),
                    status = ReadingStatus.READ,
                ),
                PublicationUnit(
                    label = "Guía",
                    type = UnitType.EXTRA,
                    owned = false,
                    formats = emptySet(),
                    status = ReadingStatus.UNREAD,
                ),
            ),
        )

        assertEquals(collection, collection.toEntity().toDomain())
    }

    @Test
    fun specialKeepsItsCollectionReference() {
        val collection = publication.copy(
            kind = PublicationKind.COLLECTION,
            totalPublished = 3,
        )
        val special = publication.copy(
            id = "b2c3d4e5-f6a7-4b8c-9d0e-1f2a3b4c5d6e",
            kind = PublicationKind.SINGLE,
            collectionId = collection.id,
        )

        assertEquals(collection.id, special.toEntity().toDomain().collectionId)
        assertEquals(special, special.toEntity().toDomain())
    }
}
