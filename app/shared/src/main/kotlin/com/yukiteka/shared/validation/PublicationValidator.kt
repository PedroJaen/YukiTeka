package com.yukiteka.shared.validation

import com.yukiteka.shared.model.Cover
import com.yukiteka.shared.model.CoverKind
import com.yukiteka.shared.model.PartialDate
import com.yukiteka.shared.model.Publication
import java.net.URI
import java.time.YearMonth

object PublicationValidator {
    private val ISBN_PATTERN = Regex("^[0-9Xx-]{10,17}$")
    private val ISSN_PATTERN = Regex("^[0-9Xx-]{8,9}$")

    fun validate(publication: Publication, fieldPrefix: String = ""): List<ValidationIssue> {
        val collector = IssueCollector(fieldPrefix)

        if (publication.id.isBlank()) {
            collector.required("id", "Publication id is required.")
        } else if (!Identifiers.isValidUuid(publication.id)) {
            collector.invalidFormat("id", "Publication id must be a lowercase UUID.")
        }

        val normalizedTitle = publication.title.trim()
        when {
            normalizedTitle.isEmpty() -> collector.required("title", "Title is required.")
            normalizedTitle.length > 512 -> collector.tooLong("title", "Title must not exceed 512 characters.")
        }

        publication.originalTitle?.let {
            if (it.length > 512) {
                collector.tooLong("originalTitle", "Original title must not exceed 512 characters.")
            }
        }

        publication.authors.forEachIndexed { index, author ->
            val field = "authors[$index]"
            when {
                author.trim().isEmpty() -> collector.required(field, "Author must not be blank.")
                author.length > 256 -> collector.tooLong(field, "Author must not exceed 256 characters.")
            }
        }
        publication.authors
            .groupBy { it }
            .filterValues { it.size > 1 }
            .keys
            .forEach { author ->
                collector.duplicate("authors", "Author '$author' is duplicated.")
            }

        publication.publisher?.let {
            if (it.length > 256) {
                collector.tooLong("publisher", "Publisher must not exceed 256 characters.")
            }
        }

        publication.volume?.let {
            when {
                it.trim().isEmpty() -> collector.required("volume", "Volume must not be blank.")
                it.length > 64 -> collector.tooLong("volume", "Volume must not exceed 64 characters.")
            }
        }

        publication.publicationDate?.let { validatePartialDate(it, collector) }

        publication.language?.let {
            if (!Identifiers.isValidBcp47(it)) {
                collector.invalidFormat("language", "Language must be a valid BCP-47 tag.")
            }
        }

        publication.isbn?.let {
            when {
                !ISBN_PATTERN.matches(it) ->
                    collector.invalidFormat("isbn", "ISBN must contain 10 or 13 significant digits.")
                !Identifiers.isValidIsbn(it) ->
                    collector.invalidChecksum("isbn", "ISBN check digit is invalid.")
            }
        }

        publication.issn?.let {
            when {
                !ISSN_PATTERN.matches(it) ->
                    collector.invalidFormat("issn", "ISSN must contain 8 significant characters.")
                !Identifiers.isValidIssn(it) ->
                    collector.invalidChecksum("issn", "ISSN check digit is invalid.")
            }
        }

        publication.pageCount?.let {
            if (it < 1) {
                collector.outOfRange("pageCount", "Page count must be greater than zero.")
            }
        }

        publication.description?.let {
            if (it.length > 10_000) {
                collector.tooLong("description", "Description must not exceed 10000 characters.")
            }
        }

        publication.notes?.let {
            if (it.length > 20_000) {
                collector.tooLong("notes", "Notes must not exceed 20000 characters.")
            }
        }

        publication.cover?.let { validateCover(it, collector) }

        publication.rating?.let {
            if (it !in 1..5) {
                collector.outOfRange("rating", "Rating must be between 1 and 5.")
            }
        }

        publication.tags.forEachIndexed { index, tag ->
            val field = "tags[$index]"
            when {
                tag.trim().isEmpty() -> collector.required(field, "Tag must not be blank.")
                tag.length > 64 -> collector.tooLong(field, "Tag must not exceed 64 characters.")
            }
        }
        publication.tags
            .groupBy { it }
            .filterValues { it.size > 1 }
            .keys
            .forEach { tag ->
                collector.duplicate("tags", "Tag '$tag' is duplicated.")
            }

        publication.customFields.forEach { (key, value) ->
            val field = "customFields.$key"
            when {
                key.isBlank() -> collector.required(field, "Custom field name must not be blank.")
                key.length > 128 -> collector.tooLong(field, "Custom field name must not exceed 128 characters.")
            }
            if (value.length > 2_000) {
                collector.tooLong(field, "Custom field value must not exceed 2000 characters.")
            }
        }

        validateInstant(publication.createdAt.toString(), "createdAt", collector)
        validateInstant(publication.updatedAt.toString(), "updatedAt", collector)
        publication.deletedAt?.let { validateInstant(it.toString(), "deletedAt", collector) }

        if (publication.updatedAt.isBefore(publication.createdAt)) {
            collector.invalidRelation("updatedAt", "Updated time must not be earlier than created time.")
        }

        if (publication.revision < 1) {
            collector.outOfRange("revision", "Revision must be at least 1.")
        }

        publication.lastModifiedBy?.let {
            when {
                it.trim().isEmpty() -> collector.required("lastModifiedBy", "Last modified by must not be blank.")
                it.length > 128 -> collector.tooLong("lastModifiedBy", "Last modified by must not exceed 128 characters.")
            }
        }

        publication.conflictOf?.let {
            if (!Identifiers.isValidUuid(it)) {
                collector.invalidFormat("conflictOf", "Conflict reference must be a lowercase UUID.")
            } else if (it == publication.id) {
                collector.invalidRelation("conflictOf", "A conflict copy cannot reference itself.")
            }
        }

        return collector.issues
    }

    private fun validatePartialDate(date: PartialDate, collector: IssueCollector) {
        if (date.year !in 1..9_999) {
            collector.outOfRange("publicationDate.year", "Year must be between 1 and 9999.")
            return
        }
        if (date.day != null && date.month == null) {
            collector.invalidRelation("publicationDate.day", "Day requires a month.")
            return
        }
        if (date.month != null && date.month !in 1..12) {
            collector.outOfRange("publicationDate.month", "Month must be between 1 and 12.")
            return
        }
        if (date.day != null) {
            val maxDay = YearMonth.of(date.year, date.month!!).lengthOfMonth()
            if (date.day !in 1..maxDay) {
                collector.outOfRange("publicationDate.day", "Day is not valid for the selected month and year.")
            }
        }
    }

    private fun validateCover(cover: Cover, collector: IssueCollector) {
        when (cover.kind) {
            CoverKind.NONE -> Unit
            CoverKind.URL -> {
                val url = cover.url
                if (url.isNullOrBlank()) {
                    collector.required("cover.url", "Cover URL is required when the cover kind is URL.")
                } else {
                    val parsed = runCatching { URI(url) }.getOrNull()
                    if (parsed == null || !parsed.scheme.equals("https", ignoreCase = true) || parsed.host.isNullOrBlank()) {
                        collector.invalidFormat("cover.url", "Cover URL must be an absolute HTTPS URL.")
                    }
                }
            }
            CoverKind.EMBEDDED -> {
                val fileName = cover.fileName
                if (fileName.isNullOrBlank()) {
                    collector.required("cover.fileName", "Cover file name is required when the cover kind is EMBEDDED.")
                } else if (!Identifiers.isSafeFileName(fileName)) {
                    collector.invalidFormat("cover.fileName", "Cover file name must be relative and must not contain '..'.")
                }
            }
        }
    }

    private fun validateInstant(value: String, field: String, collector: IssueCollector) {
        if (!Identifiers.isValidUtcDateTime(value)) {
            collector.invalidFormat(field, "Timestamp must be an RFC 3339 UTC date-time with a Z suffix.")
        }
    }
}

internal class IssueCollector(private val prefix: String) {
    val issues = mutableListOf<ValidationIssue>()

    fun required(field: String, message: String) = add(field, ValidationCode.REQUIRED, message)

    fun tooLong(field: String, message: String) = add(field, ValidationCode.TOO_LONG, message)

    fun outOfRange(field: String, message: String) = add(field, ValidationCode.OUT_OF_RANGE, message)

    fun invalidFormat(field: String, message: String) =
        add(field, ValidationCode.INVALID_FORMAT, message)

    fun invalidChecksum(field: String, message: String) =
        add(field, ValidationCode.INVALID_CHECKSUM, message)

    fun invalidRelation(field: String, message: String) =
        add(field, ValidationCode.INVALID_RELATION, message)

    fun duplicate(field: String, message: String) =
        add(field, ValidationCode.DUPLICATE_VALUE, message)

    private fun add(field: String, code: ValidationCode, message: String) {
        issues += ValidationIssue(prefix + field, code, message)
    }
}
