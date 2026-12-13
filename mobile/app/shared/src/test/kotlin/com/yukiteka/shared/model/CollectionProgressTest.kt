package com.yukiteka.shared.model

import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CollectionProgressTest {
    @Test
    fun standalonePublicationHasNoProgress() {
        assertNull(CollectionProgress.from(publication(kind = PublicationKind.SINGLE)))
    }

    @Test
    fun missingNumericVolumesAreCalculatedFromTheTotal() {
        val progress = CollectionProgress.from(
            publication(
                totalPublished = 5,
                units = listOf(
                    unit("1", owned = true),
                    unit("2", owned = false),
                    unit("Guía", type = UnitType.EXTRA),
                ),
            ),
        )

        assertEquals(listOf("3", "4", "5"), progress!!.missingLabels)
        assertEquals(1, progress.ownedMainUnitCount)
        assertEquals(2, progress.mainUnitCount)
    }

    @Test
    fun extrasNeverCountTowardsThePublishedTotal() {
        val progress = CollectionProgress.from(
            publication(
                totalPublished = 2,
                units = listOf(
                    unit("1"),
                    unit("Especial", type = UnitType.EXTRA, owned = false),
                ),
            ),
        )

        assertEquals(listOf("2"), progress!!.missingLabels)
        assertEquals(2, progress.unitCount)
        assertEquals(1, progress.mainUnitCount)
    }

    @Test
    fun summaryUsesTheClosedPriority() {
        assertEquals(ReadingStatus.UNREAD, CollectionProgress.summaryStatus(emptyList()))
        assertEquals(
            ReadingStatus.UNREAD,
            CollectionProgress.summaryStatus(
                listOf(unit("1", status = ReadingStatus.UNREAD)),
            ),
        )
        assertEquals(
            ReadingStatus.READ,
            CollectionProgress.summaryStatus(
                listOf(
                    unit("1", status = ReadingStatus.READ),
                    unit("2", status = ReadingStatus.READ),
                ),
            ),
        )
        assertEquals(
            ReadingStatus.ABANDONED,
            CollectionProgress.summaryStatus(
                listOf(unit("1", status = ReadingStatus.ABANDONED)),
            ),
        )
        assertEquals(
            ReadingStatus.READING,
            CollectionProgress.summaryStatus(
                listOf(
                    unit("1", status = ReadingStatus.READ),
                    unit("2", status = ReadingStatus.READING),
                ),
            ),
        )
        assertEquals(
            ReadingStatus.READING,
            CollectionProgress.summaryStatus(
                listOf(
                    unit("1", status = ReadingStatus.READ),
                    unit("2", status = ReadingStatus.UNREAD),
                ),
            ),
        )
        assertEquals(
            ReadingStatus.UNREAD,
            CollectionProgress.summaryStatus(
                listOf(
                    unit("1", status = ReadingStatus.ABANDONED),
                    unit("2", status = ReadingStatus.UNREAD),
                ),
            ),
        )
    }

    private fun publication(
        kind: PublicationKind = PublicationKind.COLLECTION,
        totalPublished: Int? = null,
        units: List<PublicationUnit> = emptyList(),
    ) = Publication(
        id = "a1b2c3d4-e5f6-4a7b-8c9d-0e1f2a3b4c5d",
        title = "Colección",
        type = PublicationType.MAGAZINE,
        status = CollectionProgress.summaryStatus(units),
        createdAt = Instant.parse("2026-12-01T09:00:00Z"),
        updatedAt = Instant.parse("2026-12-11T09:00:00Z"),
        revision = 1,
        kind = kind,
        totalPublished = totalPublished,
        units = units,
    )

    private fun unit(
        label: String,
        type: UnitType = UnitType.MAIN,
        owned: Boolean = true,
        status: ReadingStatus = ReadingStatus.UNREAD,
    ) = PublicationUnit(
        label = label,
        type = type,
        owned = owned,
        formats = if (owned) setOf(UnitFormat.PHYSICAL) else emptySet(),
        status = status,
    )
}
