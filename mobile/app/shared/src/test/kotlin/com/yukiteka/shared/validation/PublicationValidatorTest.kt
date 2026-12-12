package com.yukiteka.shared.validation

import com.yukiteka.shared.model.Cover
import com.yukiteka.shared.model.CoverKind
import com.yukiteka.shared.model.PartialDate
import com.yukiteka.shared.model.Publication
import com.yukiteka.shared.model.PublicationType
import com.yukiteka.shared.model.ReadingStatus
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
