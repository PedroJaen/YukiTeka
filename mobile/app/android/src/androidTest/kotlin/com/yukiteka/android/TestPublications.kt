package com.yukiteka.android

import com.yukiteka.shared.model.PartialDate
import com.yukiteka.shared.model.Publication
import com.yukiteka.shared.model.PublicationType
import com.yukiteka.shared.model.ReadingStatus
import java.time.Instant

internal fun testPublication(
    id: String = "f47ac10b-58cc-4372-a567-0e02b2c3d479",
    title: String = "Cien años de soledad",
    authors: List<String> = listOf("Gabriel García Márquez"),
    type: PublicationType = PublicationType.BOOK,
    status: ReadingStatus = ReadingStatus.READ,
    rating: Int? = 5,
    deletedAt: Instant? = null,
): Publication = Publication(
    id = id,
    title = title,
    authors = authors,
    publisher = "Sudamericana",
    publicationDate = PartialDate(year = 1967, month = 5, day = 30),
    type = type,
    language = "es",
    isbn = "9780306406157",
    pageCount = 471,
    description = "La historia de la familia Buendía en Macondo.",
    status = status,
    rating = rating,
    tags = listOf("realismo mágico"),
    customFields = mapOf("Edición" to "Conmemorativa"),
    createdAt = Instant.parse("2026-12-12T10:00:00Z"),
    updatedAt = Instant.parse("2026-12-12T11:00:00Z"),
    revision = 1,
    deletedAt = deletedAt,
)
