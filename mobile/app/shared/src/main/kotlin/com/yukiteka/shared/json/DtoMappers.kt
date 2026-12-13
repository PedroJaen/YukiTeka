package com.yukiteka.shared.json

import com.yukiteka.shared.model.Checksum
import com.yukiteka.shared.model.Cover
import com.yukiteka.shared.model.CoverKind
import com.yukiteka.shared.model.Generator
import com.yukiteka.shared.model.GeneratorApp
import com.yukiteka.shared.model.LibraryDocument
import com.yukiteka.shared.model.PartialDate
import com.yukiteka.shared.model.Publication
import com.yukiteka.shared.model.PublicationKind
import com.yukiteka.shared.model.PublicationType
import com.yukiteka.shared.model.PublicationUnit
import com.yukiteka.shared.model.ReadingStatus
import com.yukiteka.shared.model.UnitFormat
import com.yukiteka.shared.model.UnitType
import java.time.Instant

internal fun LibraryDto.toDomain(): LibraryDocument {
    require(format == LibraryDocument.FORMAT) {
        "Unsupported library format: $format"
    }
    return LibraryDocument(
        libraryId = libraryId,
        generator = generator?.toDomain(),
        createdAt = Instant.parse(createdAt),
        updatedAt = Instant.parse(updatedAt),
        checksum = checksum?.toDomain(),
        publications = publications.map(PublicationDto::toDomain),
        schemaVersion = schemaVersion,
        minReaderVersion = minReaderVersion,
    )
}

internal fun GeneratorDto.toDomain(): Generator = Generator(
    app = GeneratorApp.valueOf(app),
    version = version,
)

internal fun ChecksumDto.toDomain(): Checksum = Checksum(
    algorithm = algorithm,
    value = value,
)

internal fun PublicationDto.toDomain(): Publication = Publication(
    id = id,
    title = title,
    originalTitle = originalTitle,
    authors = authors,
    publisher = publisher,
    volume = volume,
    publicationDate = publicationDate?.toDomain(),
    type = PublicationType.valueOf(type),
    language = language,
    isbn = isbn,
    issn = issn,
    pageCount = pageCount,
    description = description,
    notes = notes,
    cover = cover?.toDomain(),
    status = ReadingStatus.valueOf(status),
    rating = rating,
    tags = tags.orEmpty(),
    customFields = customFields.orEmpty(),
    createdAt = Instant.parse(createdAt),
    updatedAt = Instant.parse(updatedAt),
    revision = revision,
    lastModifiedBy = lastModifiedBy,
    deletedAt = deletedAt?.let(Instant::parse),
    conflictOf = conflictOf,
    kind = PublicationKind.valueOf(kind),
    totalPublished = totalPublished,
    units = units.orEmpty().map(PublicationUnitDto::toDomain),
    collectionId = collectionId,
)

internal fun PublicationUnitDto.toDomain(): PublicationUnit = PublicationUnit(
    label = label,
    type = UnitType.valueOf(type),
    owned = owned,
    formats = formats.map(UnitFormat::valueOf).toSet(),
    status = ReadingStatus.valueOf(status),
)

internal fun PartialDateDto.toDomain(): PartialDate = PartialDate(
    year = year,
    month = month,
    day = day,
)

internal fun CoverDto.toDomain(): Cover = Cover(
    kind = CoverKind.valueOf(kind),
    url = url,
    fileName = fileName,
)

internal fun LibraryDocument.toDto(): LibraryDto = LibraryDto(
    format = LibraryDocument.FORMAT,
    schemaVersion = schemaVersion,
    minReaderVersion = minReaderVersion,
    libraryId = libraryId,
    generator = generator?.toDto(),
    createdAt = createdAt.toString(),
    updatedAt = updatedAt.toString(),
    checksum = checksum?.toDto(),
    publications = publications.map(Publication::toDto),
)

internal fun Generator.toDto(): GeneratorDto = GeneratorDto(
    app = app.name,
    version = version,
)

internal fun Checksum.toDto(): ChecksumDto = ChecksumDto(
    algorithm = algorithm,
    value = value,
)

internal fun Publication.toDto(): PublicationDto = PublicationDto(
    id = id,
    title = title,
    originalTitle = originalTitle,
    authors = authors,
    publisher = publisher,
    volume = volume,
    publicationDate = publicationDate?.toDto(),
    type = type.name,
    language = language,
    isbn = isbn,
    issn = issn,
    pageCount = pageCount,
    description = description,
    notes = notes,
    cover = cover?.toDto(),
    status = status.name,
    rating = rating,
    tags = tags.ifEmpty { null },
    customFields = customFields.ifEmpty { null },
    createdAt = createdAt.toString(),
    updatedAt = updatedAt.toString(),
    revision = revision,
    lastModifiedBy = lastModifiedBy,
    deletedAt = deletedAt?.toString(),
    conflictOf = conflictOf,
    kind = kind.name,
    totalPublished = totalPublished,
    units = units.ifEmpty { null }?.map(PublicationUnit::toDto),
    collectionId = collectionId,
)

internal fun PublicationUnit.toDto(): PublicationUnitDto = PublicationUnitDto(
    label = label,
    type = type.name,
    owned = owned,
    // Enum order is stable, which keeps the checksum independent of insertion
    // order when a unit is owned in more than one format.
    formats = formats.sortedBy { it.ordinal }.map { it.name },
    status = status.name,
)

internal fun PartialDate.toDto(): PartialDateDto = PartialDateDto(
    year = year,
    month = month,
    day = day,
)

internal fun Cover.toDto(): CoverDto = CoverDto(
    kind = kind.name,
    url = url,
    fileName = fileName,
)
