package com.yukiteka.shared.json

import kotlinx.serialization.Serializable

@Serializable
internal data class LibraryDto(
    val format: String,
    val schemaVersion: Int,
    val minReaderVersion: Int,
    val libraryId: String,
    val generator: GeneratorDto? = null,
    val createdAt: String,
    val updatedAt: String,
    val checksum: ChecksumDto? = null,
    val publications: List<PublicationDto>,
)

@Serializable
internal data class GeneratorDto(
    val app: String,
    val version: String,
)

@Serializable
internal data class ChecksumDto(
    val algorithm: String,
    val value: String,
)

@Serializable
internal data class PublicationDto(
    val id: String,
    val title: String,
    val originalTitle: String? = null,
    val authors: List<String>,
    val publisher: String? = null,
    val volume: String? = null,
    val publicationDate: PartialDateDto? = null,
    val type: String,
    val language: String? = null,
    val isbn: String? = null,
    val issn: String? = null,
    val pageCount: Int? = null,
    val description: String? = null,
    val notes: String? = null,
    val cover: CoverDto? = null,
    val status: String,
    val rating: Int? = null,
    val tags: List<String>? = null,
    val customFields: Map<String, String>? = null,
    val createdAt: String,
    val updatedAt: String,
    val revision: Int,
    val lastModifiedBy: String? = null,
    val deletedAt: String? = null,
    val conflictOf: String? = null,
    val kind: String,
    val totalPublished: Int? = null,
    val units: List<PublicationUnitDto>? = null,
    val collectionId: String? = null,
)

@Serializable
internal data class PublicationUnitDto(
    val label: String,
    val type: String = "MAIN",
    val owned: Boolean = true,
    val formats: List<String> = emptyList(),
    val status: String = "UNREAD",
)

@Serializable
internal data class PartialDateDto(
    val year: Int,
    val month: Int? = null,
    val day: Int? = null,
)

@Serializable
internal data class CoverDto(
    val kind: String,
    val url: String? = null,
    val fileName: String? = null,
)
