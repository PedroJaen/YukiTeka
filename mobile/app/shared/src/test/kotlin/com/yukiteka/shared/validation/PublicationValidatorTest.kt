package com.yukiteka.shared.validation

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
import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PublicationValidatorTest {
    @Test
    fun validPublicationHasNoIssues() {
        val issues = PublicationValidator.validate(validPublication())
        assertTrue(issues.toString(), issues.isEmpty())
    }

    @Test
    fun unicodeTitleIsAccepted() {
        val publication = validPublication().copy(title = "夜は短し歩けよ乙女 — Наука и жизнь")
        assertTrue(PublicationValidator.validate(publication).isEmpty())
    }

    @Test
    fun blankTitleIsRejected() {
        val issues = PublicationValidator.validate(validPublication().copy(title = "   "))
        assertTrue(issues.any { it.field == "title" && it.code == ValidationCode.REQUIRED })
    }

    @Test
    fun invalidIsbnChecksumIsRejected() {
        val issues = PublicationValidator.validate(validPublication().copy(isbn = "978-84-376-0494-8"))
        assertTrue(issues.any { it.field == "isbn" && it.code == ValidationCode.INVALID_CHECKSUM })
    }

    @Test
    fun validIsbn10AndIsbn13AreAccepted() {
        val isbn10 = validPublication().copy(isbn = "0-306-40615-2")
        val isbn13 = validPublication().copy(isbn = "9780306406157")
        assertTrue(PublicationValidator.validate(isbn10).isEmpty())
        assertTrue(PublicationValidator.validate(isbn13).isEmpty())
    }

    @Test
    fun invalidIssnChecksumIsRejected() {
        val issues = PublicationValidator.validate(validPublication().copy(issn = "0028-1264"))
        assertTrue(issues.any { it.field == "issn" && it.code == ValidationCode.INVALID_CHECKSUM })
    }

    @Test
    fun partialDateRejectsInvalidDay() {
        val issues = PublicationValidator.validate(
            validPublication().copy(publicationDate = PartialDate(2024, 2, 30)),
        )
        assertTrue(issues.any { it.field == "publicationDate.day" })
    }

    @Test
    fun partialDateAcceptsLeapDay() {
        val publication = validPublication().copy(publicationDate = PartialDate(2024, 2, 29))
        assertTrue(PublicationValidator.validate(publication).isEmpty())
    }

    @Test
    fun dayWithoutMonthIsRejected() {
        val issues = PublicationValidator.validate(
            validPublication().copy(publicationDate = PartialDate(2024, day = 8)),
        )
        assertTrue(issues.any { it.field == "publicationDate.day" })
    }

    @Test
    fun duplicateTagsAreRejected() {
        val issues = PublicationValidator.validate(
            validPublication().copy(tags = listOf("fantasía", "fantasía")),
        )
        assertTrue(issues.any { it.field == "tags" && it.code == ValidationCode.DUPLICATE_VALUE })
    }

    @Test
    fun coverUrlRequiresHttps() {
        val issues = PublicationValidator.validate(
            validPublication().copy(cover = Cover(CoverKind.URL, url = "http://example.com/cover.jpg")),
        )
        assertTrue(issues.any { it.field == "cover.url" && it.code == ValidationCode.INVALID_FORMAT })
    }

    @Test
    fun embeddedCoverRejectsPathTraversal() {
        val issues = PublicationValidator.validate(
            validPublication().copy(cover = Cover(CoverKind.EMBEDDED, fileName = "covers/../secret.jpg")),
        )
        assertTrue(issues.any { it.field == "cover.fileName" && it.code == ValidationCode.INVALID_FORMAT })
    }

    @Test
    fun conflictCopyCannotReferenceItself() {
        val publication = validPublication()
        val issues = PublicationValidator.validate(publication.copy(conflictOf = publication.id))
        assertTrue(issues.any { it.field == "conflictOf" && it.code == ValidationCode.INVALID_RELATION })
    }

    @Test
    fun ratingMustBeBetweenOneAndFive() {
        val issues = PublicationValidator.validate(validPublication().copy(rating = 6))
        assertTrue(issues.any { it.field == "rating" && it.code == ValidationCode.OUT_OF_RANGE })
    }

    @Test
    fun updatedAtCannotBeEarlierThanCreatedAt() {
        val publication = validPublication().copy(
            createdAt = Instant.parse("2026-12-11T10:00:00Z"),
            updatedAt = Instant.parse("2026-12-10T10:00:00Z"),
        )
        val issues = PublicationValidator.validate(publication)
        assertTrue(issues.any { it.field == "updatedAt" && it.code == ValidationCode.INVALID_RELATION })
    }

    @Test
    fun duplicateAuthorsAreDetected() {
        val issues = PublicationValidator.validate(
            validPublication().copy(authors = listOf("Author", "Author")),
        )
        assertEquals(
            1,
            issues.count { it.field == "authors" && it.code == ValidationCode.DUPLICATE_VALUE },
        )
    }

    @Test
    fun validCollectionHasNoIssues() {
        assertTrue(PublicationValidator.validate(validCollection()).isEmpty())
    }

    @Test
    fun collectionTotalMustBePositive() {
        val issues = PublicationValidator.validate(validCollection().copy(totalPublished = 0))
        assertTrue(issues.any { it.field == "totalPublished" && it.code == ValidationCode.OUT_OF_RANGE })
    }

    @Test
    fun numberedMainUnitRequiresANumberWhenATotalIsSet() {
        val issues = PublicationValidator.validate(
            validCollection().copy(
                units = listOf(
                    validUnit("1"),
                    validUnit("Extra", type = UnitType.MAIN),
                ),
            ),
        )
        assertTrue(issues.any { it.field == "units[1].label" && it.code == ValidationCode.INVALID_FORMAT })
    }

    @Test
    fun mainUnitCannotExceedThePublishedTotal() {
        val issues = PublicationValidator.validate(
            validCollection().copy(
                totalPublished = 2,
                units = listOf(validUnit("1"), validUnit("3")),
            ),
        )
        assertTrue(issues.any { it.field == "units[1].label" && it.code == ValidationCode.OUT_OF_RANGE })
    }

    @Test
    fun duplicateUnitLabelsAreRejected() {
        val issues = PublicationValidator.validate(
            validCollection().copy(units = listOf(validUnit("1"), validUnit("1"))),
        )
        assertTrue(issues.any { it.field == "units" && it.code == ValidationCode.DUPLICATE_VALUE })
    }

    @Test
    fun ownedUnitRequiresAFormat() {
        val issues = PublicationValidator.validate(
            validCollection().copy(
                units = listOf(validUnit("1").copy(formats = emptySet())),
            ),
        )
        assertTrue(issues.any { it.field == "units[0].formats" && it.code == ValidationCode.REQUIRED })
    }

    @Test
    fun unownedUnitCannotDeclareFormats() {
        val issues = PublicationValidator.validate(
            validCollection().copy(
                units = listOf(validUnit("1").copy(owned = false)),
            ),
        )
        assertTrue(
            issues.any { it.field == "units[0].formats" && it.code == ValidationCode.INVALID_RELATION },
        )
    }

    @Test
    fun collectionStatusMustMatchTheUnitSummary() {
        val issues = PublicationValidator.validate(validCollection().copy(status = ReadingStatus.READ))
        assertTrue(issues.any { it.field == "status" && it.code == ValidationCode.INVALID_RELATION })
    }

    @Test
    fun standalonePublicationCannotDefineUnitsOrATotal() {
        val issues = PublicationValidator.validate(
            validPublication().copy(
                totalPublished = 3,
                units = listOf(validUnit("1")),
            ),
        )
        assertTrue(issues.any { it.field == "totalPublished" })
        assertTrue(issues.any { it.field == "units" })
    }

    @Test
    fun collectionCannotBelongToAnotherCollection() {
        val issues = PublicationValidator.validate(
            validCollection().copy(collectionId = "b2c3d4e5-f6a7-4b8c-9d0e-1f2a3b4c5d6e"),
        )
        assertTrue(issues.any { it.field == "collectionId" && it.code == ValidationCode.INVALID_RELATION })
    }

    private fun validCollection(): Publication = Publication(
        id = "c3d4e5f6-a7b8-4c9d-0e1f-2a3b4c5d6e7f",
        title = "Maga Tsuki",
        authors = listOf("Varios autores"),
        type = PublicationType.MAGAZINE,
        status = ReadingStatus.READING,
        createdAt = Instant.parse("2026-12-01T09:00:00Z"),
        updatedAt = Instant.parse("2026-12-11T09:00:00Z"),
        revision = 1,
        kind = PublicationKind.COLLECTION,
        totalPublished = 3,
        units = listOf(
            validUnit("1", status = ReadingStatus.READ),
            validUnit("2", status = ReadingStatus.READING),
        ),
    )

    private fun validUnit(
        label: String,
        type: UnitType = UnitType.MAIN,
        status: ReadingStatus = ReadingStatus.UNREAD,
    ) = PublicationUnit(
        label = label,
        type = type,
        owned = true,
        formats = setOf(UnitFormat.PHYSICAL),
        status = status,
    )

    private fun validPublication(): Publication = Publication(
        id = "a1b2c3d4-e5f6-4a7b-8c9d-0e1f2a3b4c5d",
        title = "El nombre del viento",
        authors = listOf("Patrick Rothfuss"),
        type = PublicationType.BOOK,
        status = ReadingStatus.READ,
        createdAt = Instant.parse("2026-12-01T09:00:00Z"),
        updatedAt = Instant.parse("2026-12-11T09:00:00Z"),
        revision = 1,
    )
}
