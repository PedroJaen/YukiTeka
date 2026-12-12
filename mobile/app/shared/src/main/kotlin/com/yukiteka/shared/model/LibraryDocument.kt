package com.yukiteka.shared.model

import java.time.Instant

data class LibraryDocument(
    val libraryId: String,
    val generator: Generator? = null,
    val createdAt: Instant,
    val updatedAt: Instant,
    val checksum: Checksum? = null,
    val publications: List<Publication>,
    val schemaVersion: Int = CURRENT_SCHEMA_VERSION,
    val minReaderVersion: Int = CURRENT_MIN_READER_VERSION,
) {
    companion object {
        const val FORMAT = "yukiteka-library"
        const val CURRENT_SCHEMA_VERSION = 1
        const val CURRENT_MIN_READER_VERSION = 1
    }
}
