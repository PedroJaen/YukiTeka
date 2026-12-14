package com.yukiteka.android.data

import com.yukiteka.android.data.local.PublicationEntity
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
import com.yukiteka.shared.search.PublicationSearchText
import com.yukiteka.shared.search.SearchNormalizer
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.time.Instant

@Serializable
internal data class CoverPayload(
    val kind: String,
    val url: String? = null,
    val fileName: String? = null,
)

@Serializable
internal data class UnitPayload(
    val label: String,
    val type: String,
    val owned: Boolean,
    val formats: List<String>,
    val status: String,
)

private val json = Json { ignoreUnknownKeys = true }

internal fun Publication.toEntity(): PublicationEntity = PublicationEntity(
    id = id,
    title = title,
    titleSort = SearchNormalizer.normalize(title),
    originalTitle = originalTitle,
    authorsJson = json.encodeToString(authors),
    publisher = publisher,
    volume = volume,
    publicationYear = publicationDate?.year,
    publicationMonth = publicationDate?.month,
    publicationDay = publicationDate?.day,
    type = type.name,
    language = language,
    isbn = isbn,
    issn = issn,
    pageCount = pageCount,
    description = description,
    notes = notes,
    coverJson = cover?.toPayload()?.let { json.encodeToString(it) },
    status = status.name,
    rating = rating,
    tagsJson = json.encodeToString(tags),
    customFieldsJson = json.encodeToString(customFields),
    searchText = PublicationSearchText.from(this),
    createdAt = createdAt.toString(),
    createdAtMillis = createdAt.toEpochMilli(),
    updatedAt = updatedAt.toString(),
    updatedAtMillis = updatedAt.toEpochMilli(),
    revision = revision,
    lastModifiedBy = lastModifiedBy,
    deletedAt = deletedAt?.toString(),
    deletedAtMillis = deletedAt?.toEpochMilli(),
    conflictOf = conflictOf,
    kind = kind.name,
    totalPublished = totalPublished,
    unitsJson = json.encodeToString(units.map(PublicationUnit::toPayload)),
    collectionId = collectionId,
)

internal fun PublicationEntity.toDomain(): Publication = Publication(
    id = id,
    title = title,
    originalTitle = originalTitle,
    authors = json.decodeFromString(authorsJson),
    publisher = publisher,
    volume = volume,
    publicationDate = partialDateOf(publicationYear, publicationMonth, publicationDay),
    type = PublicationType.valueOf(type),
    language = language,
    isbn = isbn,
    issn = issn,
    pageCount = pageCount,
    description = description,
    notes = notes,
    cover = coverJson?.let { payload ->
        json.decodeFromString<CoverPayload>(payload).toDomain()
    },
    status = ReadingStatus.valueOf(status),
    rating = rating,
    tags = json.decodeFromString(tagsJson),
    customFields = json.decodeFromString(customFieldsJson),
    createdAt = Instant.parse(createdAt),
    updatedAt = Instant.parse(updatedAt),
    revision = revision,
    lastModifiedBy = lastModifiedBy,
    deletedAt = deletedAt?.let(Instant::parse),
    conflictOf = conflictOf,
    kind = PublicationKind.valueOf(kind),
    totalPublished = totalPublished,
    units = json.decodeFromString<List<UnitPayload>>(unitsJson).map(UnitPayload::toDomain),
    collectionId = collectionId,
)

private fun partialDateOf(year: Int?, month: Int?, day: Int?): PartialDate? =
    year?.let { PartialDate(year = it, month = month, day = day) }

private fun Cover.toPayload(): CoverPayload = CoverPayload(
    kind = kind.name,
    url = url,
    fileName = fileName,
)

private fun CoverPayload.toDomain(): Cover = Cover(
    kind = CoverKind.valueOf(kind),
    url = url,
    fileName = fileName,
)

private fun PublicationUnit.toPayload(): UnitPayload = UnitPayload(
    label = label,
    type = type.name,
    owned = owned,
    formats = formats.sortedBy { it.ordinal }.map { it.name },
    status = status.name,
)

private fun UnitPayload.toDomain(): PublicationUnit = PublicationUnit(
    label = label,
    type = UnitType.valueOf(type),
    owned = owned,
    formats = formats.map(UnitFormat::valueOf).toSet(),
    status = ReadingStatus.valueOf(status),
)
