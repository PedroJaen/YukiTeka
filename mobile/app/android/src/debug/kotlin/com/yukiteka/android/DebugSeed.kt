package com.yukiteka.android

import com.yukiteka.shared.model.PartialDate
import com.yukiteka.shared.model.PublicationDraft
import com.yukiteka.shared.model.PublicationType
import com.yukiteka.shared.model.ReadingStatus
import com.yukiteka.shared.query.PublicationQuery
import kotlinx.coroutines.flow.first

/**
 * Demonstration data for debug builds only.
 *
 * The seed is idempotent: it is skipped as soon as the database contains any
 * record, including tombstones.
 */
internal object DebugSeed {
    suspend fun seed(container: AppContainer) {
        val existing = container.publicationRepository
            .observe(PublicationQuery(includeDeleted = true))
            .first()
        if (existing.isNotEmpty()) return

        val service = container.publicationService
        drafts().forEach { service.create(it) }
    }

    private fun drafts(): List<PublicationDraft> = listOf(
        PublicationDraft(
            title = "Cien años de soledad",
            originalTitle = null,
            authors = listOf("Gabriel García Márquez"),
            publisher = "Sudamericana",
            publicationDate = PartialDate(year = 1967, month = 5, day = 30),
            type = PublicationType.BOOK,
            language = "es",
            isbn = "9780306406157",
            pageCount = 471,
            description = "La historia de la familia Buendía en Macondo.",
            status = ReadingStatus.READ,
            rating = 5,
            tags = listOf("realismo mágico", "clásico"),
            customFields = mapOf("Edición" to "Conmemorativa"),
        ),
        PublicationDraft(
            title = "The Left Hand of Darkness",
            authors = listOf("Ursula K. Le Guin"),
            publisher = "Ace Books",
            publicationDate = PartialDate(year = 1969),
            type = PublicationType.BOOK,
            language = "en",
            pageCount = 304,
            status = ReadingStatus.READ,
            rating = 5,
            tags = listOf("science fiction"),
        ),
        PublicationDraft(
            title = "One Piece, Vol. 1",
            originalTitle = "ワンピース 1",
            authors = listOf("Eiichiro Oda"),
            publisher = "Shueisha",
            volume = "1",
            publicationDate = PartialDate(year = 1997, month = 12, day = 24),
            type = PublicationType.MANGA,
            language = "ja",
            pageCount = 208,
            status = ReadingStatus.READING,
            rating = 4,
            tags = listOf("manga", "aventura"),
        ),
        PublicationDraft(
            title = "Мастер и Маргарита",
            authors = listOf("Михаил Булгаков"),
            publicationDate = PartialDate(year = 1967),
            type = PublicationType.BOOK,
            language = "ru",
            status = ReadingStatus.UNREAD,
            tags = listOf("novela"),
        ),
        PublicationDraft(
            title = "鋼の錬金術師 1",
            authors = listOf("荒川弘"),
            publisher = "Square Enix",
            volume = "1",
            publicationDate = PartialDate(year = 2002, month = 1),
            type = PublicationType.MANGA,
            language = "ja",
            status = ReadingStatus.UNREAD,
        ),
        PublicationDraft(
            title = "Astérix le Gaulois",
            authors = listOf("René Goscinny", "Albert Uderzo"),
            publisher = "Dargaud",
            publicationDate = PartialDate(year = 1961),
            type = PublicationType.COMIC,
            language = "fr",
            status = ReadingStatus.READ,
            rating = 4,
            tags = listOf("bande dessinée"),
        ),
    )
}
