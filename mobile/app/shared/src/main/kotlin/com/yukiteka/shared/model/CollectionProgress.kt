package com.yukiteka.shared.model

/**
 * Derived view of a collection.
 *
 * Nothing here is stored in the JSON contract: progress, missing volumes and
 * the summary status are always calculated from the units and the published
 * total so that they cannot become inconsistent.
 */
data class CollectionProgress(
    val totalPublished: Int?,
    val mainUnitCount: Int,
    val ownedMainUnitCount: Int,
    val missingLabels: List<String>,
    val readUnitCount: Int,
    val unitCount: Int,
    val summaryStatus: ReadingStatus,
) {
    val hasKnownTotal: Boolean
        get() = totalPublished != null

    val missingCount: Int
        get() = missingLabels.size

    companion object {
        /**
         * Returns `null` for standalone publications, which have no units.
         */
        fun from(publication: Publication): CollectionProgress? {
            if (publication.kind != PublicationKind.COLLECTION) return null
            val mainUnits = publication.units.filter { it.type == UnitType.MAIN }
            val total = publication.totalPublished
            val presentNumbers = mainUnits.mapNotNull { it.label.trim().toIntOrNull() }.toSet()
            val missing = if (total == null || total < 1) {
                emptyList()
            } else {
                (1..total).filterNot { it in presentNumbers }.map(Int::toString)
            }
            return CollectionProgress(
                totalPublished = total,
                mainUnitCount = mainUnits.size,
                ownedMainUnitCount = mainUnits.count { it.owned },
                missingLabels = missing,
                readUnitCount = publication.units.count { it.status == ReadingStatus.READ },
                unitCount = publication.units.size,
                summaryStatus = summaryStatus(publication.units),
            )
        }

        /**
         * Calculates the status shown for a collection.
         *
         * Priority is deliberate and closed:
         * 1. No units are treated as unread.
         * 2. A uniform set keeps its status.
         * 3. Any unit in progress means the collection is in progress.
         * 4. A partially read collection is also reported as in progress.
         * 5. A mix of unread and abandoned units is reported as unread.
         */
        fun summaryStatus(units: List<PublicationUnit>): ReadingStatus = when {
            units.isEmpty() -> ReadingStatus.UNREAD
            units.all { it.status == ReadingStatus.READ } -> ReadingStatus.READ
            units.all { it.status == ReadingStatus.ABANDONED } -> ReadingStatus.ABANDONED
            units.all { it.status == ReadingStatus.UNREAD } -> ReadingStatus.UNREAD
            units.any { it.status == ReadingStatus.READING } -> ReadingStatus.READING
            units.any { it.status == ReadingStatus.READ } -> ReadingStatus.READING
            else -> ReadingStatus.UNREAD
        }
    }
}
