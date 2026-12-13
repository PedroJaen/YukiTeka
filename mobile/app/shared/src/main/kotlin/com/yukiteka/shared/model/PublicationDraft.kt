package com.yukiteka.shared.model

/**
 * Editable business fields of a publication.
 *
 * A draft deliberately excludes identifiers, timestamps, revision and
 * synchronization metadata. Those values are owned by the domain service so
 * that the presentation layer cannot forge them.
 */
data class PublicationDraft(
    val title: String = "",
    val originalTitle: String? = null,
    val authors: List<String> = emptyList(),
    val publisher: String? = null,
    val volume: String? = null,
    val publicationDate: PartialDate? = null,
    val type: PublicationType = PublicationType.BOOK,
    val language: String? = null,
    val isbn: String? = null,
    val issn: String? = null,
    val pageCount: Int? = null,
    val description: String? = null,
    val notes: String? = null,
    val cover: Cover? = null,
    val status: ReadingStatus = ReadingStatus.UNREAD,
    val rating: Int? = null,
    val tags: List<String> = emptyList(),
    val customFields: Map<String, String> = emptyMap(),
    val kind: PublicationKind = PublicationKind.SINGLE,
    val totalPublished: Int? = null,
    val units: List<PublicationUnit> = emptyList(),
    val collectionId: String? = null,
)
