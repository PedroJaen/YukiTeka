package com.yukiteka.android.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.yukiteka.R
import com.yukiteka.shared.model.PartialDate
import com.yukiteka.shared.model.PublicationKind
import com.yukiteka.shared.model.PublicationType
import com.yukiteka.shared.model.ReadingStatus
import com.yukiteka.shared.model.UnitFormat
import com.yukiteka.shared.model.UnitType
import com.yukiteka.shared.query.PublicationSort
import com.yukiteka.shared.validation.ValidationCode
import com.yukiteka.shared.validation.ValidationIssue
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

val PublicationType.labelResource: Int
    get() = when (this) {
        PublicationType.BOOK -> R.string.type_book
        PublicationType.COMIC -> R.string.type_comic
        PublicationType.MANGA -> R.string.type_manga
        PublicationType.MAGAZINE -> R.string.type_magazine
        PublicationType.OTHER -> R.string.type_other
    }

val PublicationKind.labelResource: Int
    get() = when (this) {
        PublicationKind.SINGLE -> R.string.kind_single
        PublicationKind.COLLECTION -> R.string.kind_collection
    }

val UnitType.labelResource: Int
    get() = when (this) {
        UnitType.MAIN -> R.string.unit_type_main
        UnitType.EXTRA -> R.string.unit_type_extra
    }

val UnitFormat.labelResource: Int
    get() = when (this) {
        UnitFormat.PHYSICAL -> R.string.unit_format_physical
        UnitFormat.DIGITAL -> R.string.unit_format_digital
    }

val ReadingStatus.labelResource: Int
    get() = when (this) {
        ReadingStatus.UNREAD -> R.string.status_unread
        ReadingStatus.READING -> R.string.status_reading
        ReadingStatus.READ -> R.string.status_read
        ReadingStatus.ABANDONED -> R.string.status_abandoned
    }

val PublicationSort.labelResource: Int
    get() = when (this) {
        PublicationSort.TITLE_ASC -> R.string.sort_title_asc
        PublicationSort.TITLE_DESC -> R.string.sort_title_desc
        PublicationSort.UPDATED_DESC -> R.string.sort_updated_desc
        PublicationSort.CREATED_DESC -> R.string.sort_created_desc
        PublicationSort.RATING_DESC -> R.string.sort_rating_desc
        PublicationSort.PUBLICATION_DATE_DESC -> R.string.sort_publication_date_desc
    }

val ValidationCode.messageResource: Int
    get() = when (this) {
        ValidationCode.REQUIRED -> R.string.validation_required
        ValidationCode.TOO_SHORT -> R.string.validation_too_short
        ValidationCode.TOO_LONG -> R.string.validation_too_long
        ValidationCode.OUT_OF_RANGE -> R.string.validation_out_of_range
        ValidationCode.INVALID_FORMAT -> R.string.validation_invalid_format
        ValidationCode.INVALID_CHECKSUM -> R.string.validation_invalid_checksum
        ValidationCode.INVALID_RELATION -> R.string.validation_invalid_relation
        ValidationCode.DUPLICATE_VALUE -> R.string.validation_duplicate_value
        ValidationCode.DUPLICATE_ID -> R.string.validation_duplicate_id
        ValidationCode.UNSUPPORTED_VERSION -> R.string.validation_unsupported_version
    }

fun List<ValidationIssue>.forField(field: String): List<ValidationIssue> = filter { issue ->
    issue.field == field ||
        issue.field.startsWith("$field[") ||
        issue.field.startsWith("$field.")
}

@Composable
fun validationMessage(issues: List<ValidationIssue>): String? =
    if (issues.isEmpty()) {
        null
    } else {
        issues.map { stringResource(it.code.messageResource) }.distinct().joinToString(" ")
    }

fun formatPartialDate(date: PartialDate, locale: Locale = Locale.getDefault()): String {
    val month = date.month
    val day = date.day
    return when {
        day != null && month != null -> LocalDate.of(date.year, month, day)
            .format(DateTimeFormatter.ofPattern("d MMMM yyyy", locale))

        month != null -> YearMonth.of(date.year, month)
            .format(DateTimeFormatter.ofPattern("LLLL yyyy", locale))

        else -> date.year.toString()
    }
}

fun formatInstant(instant: Instant, locale: Locale = Locale.getDefault()): String =
    DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM)
        .withLocale(locale)
        .withZone(ZoneId.systemDefault())
        .format(instant)

fun formatAuthors(authors: List<String>): String = authors.joinToString(", ")

@Composable
fun ratingLabel(rating: Int?): String =
    rating?.let { stringResource(R.string.rating_value, it) }
        ?: stringResource(R.string.rating_none)
