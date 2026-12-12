package com.yukiteka.shared.model

import java.time.Instant

data class Publication(
    val id: String,
    val title: String,
    val originalTitle: String? = null,
    val authors: List<String> = emptyList(),
    val publisher: String? = null,
    val volume: String? = null,
    val publicationDate: PartialDate? = null,
    val type: PublicationType,
    val language: String? = null,
    val isbn: String? = null,
    val issn: String? = null,
    val pageCount: Int? = null,
    val description: String? = null,
    val notes: String? = null,
    val cover: Cover? = null,
    val status: ReadingStatus,
    val rating: Int? = null,
    val tags: List<String> = emptyList(),
    val customFields: Map<String, String> = emptyMap(),
    val createdAt: Instant,
    val updatedAt: Instant,
    val revision: Int,
    val lastModifiedBy: String? = null,
    val deletedAt: Instant? = null,
    val conflictOf: String? = null,
)
