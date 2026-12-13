package com.yukiteka.shared.validation

import com.yukiteka.shared.model.LibraryDocument
import com.yukiteka.shared.model.PublicationKind

object LibraryValidator {
    fun validate(document: LibraryDocument): List<ValidationIssue> {
        val collector = IssueCollector("")

        if (!Identifiers.isValidUuid(document.libraryId)) {
            collector.invalidFormat("libraryId", "Library id must be a lowercase UUID.")
        }

        if (document.schemaVersion != LibraryDocument.CURRENT_SCHEMA_VERSION) {
            collector.addUnsupportedVersion(
                "schemaVersion",
                "Schema version ${document.schemaVersion} is not supported.",
            )
        }

        if (document.minReaderVersion != LibraryDocument.CURRENT_MIN_READER_VERSION) {
            collector.addUnsupportedVersion(
                "minReaderVersion",
                "Minimum reader version ${document.minReaderVersion} is not supported.",
            )
        }

        if (!Identifiers.isValidUtcDateTime(document.createdAt.toString())) {
            collector.invalidFormat("createdAt", "Timestamp must be an RFC 3339 UTC date-time with a Z suffix.")
        }
        if (!Identifiers.isValidUtcDateTime(document.updatedAt.toString())) {
            collector.invalidFormat("updatedAt", "Timestamp must be an RFC 3339 UTC date-time with a Z suffix.")
        }
        if (document.updatedAt.isBefore(document.createdAt)) {
            collector.invalidRelation("updatedAt", "Updated time must not be earlier than created time.")
        }

        document.generator?.let { generator ->
            if (!Identifiers.isValidGeneratorVersion(generator.version)) {
                collector.invalidFormat(
                    "generator.version",
                    "Generator version must use semantic versioning.",
                )
            }
        }

        document.checksum?.let { checksum ->
            if (checksum.algorithm != "sha256") {
                collector.invalidFormat("checksum.algorithm", "Checksum algorithm must be sha256.")
            }
            if (!Identifiers.isValidChecksum(checksum.value)) {
                collector.invalidFormat(
                    "checksum.value",
                    "Checksum must contain 64 lowercase hexadecimal characters.",
                )
            }
        }

        document.publications
            .groupBy { it.id }
            .filterValues { it.size > 1 }
            .keys
            .forEach { id ->
                collector.duplicateId("publications", "Publication id '$id' is duplicated.")
            }

        document.publications.forEachIndexed { index, publication ->
            collector.issues += PublicationValidator.validate(
                publication,
                fieldPrefix = "publications[$index].",
            )
        }

        val byId = document.publications.associateBy { it.id }
        document.publications.forEachIndexed { index, publication ->
            val collectionId = publication.collectionId ?: return@forEachIndexed
            val target = byId[collectionId]
            when {
                target == null -> collector.invalidRelation(
                    "publications[$index].collectionId",
                    "Collection reference '$collectionId' does not exist.",
                )
                target.kind != PublicationKind.COLLECTION -> collector.invalidRelation(
                    "publications[$index].collectionId",
                    "Collection reference '$collectionId' is not a collection.",
                )
            }
        }

        return collector.issues
    }
}

private fun IssueCollector.addUnsupportedVersion(field: String, message: String) {
    issues += ValidationIssue(field, ValidationCode.UNSUPPORTED_VERSION, message)
}

private fun IssueCollector.duplicateId(field: String, message: String) {
    issues += ValidationIssue(field, ValidationCode.DUPLICATE_ID, message)
}
