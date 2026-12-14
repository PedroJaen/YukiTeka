package com.yukiteka.android

import android.content.Context
import com.yukiteka.android.data.RoomPublicationRepository
import com.yukiteka.android.data.local.YukiTekaDatabase
import com.yukiteka.shared.repository.PublicationRepository
import com.yukiteka.shared.service.PublicationService

/**
 * Manual dependency container for the Android client.
 *
 * Keeping construction in one place makes it easy to replace the database or
 * the clock in tests without adding a dependency injection framework in this
 * phase.
 */
class AppContainer(context: Context) {
    private val database: YukiTekaDatabase = YukiTekaDatabase.build(context)

    val publicationRepository: PublicationRepository =
        RoomPublicationRepository(database.publicationDao())

    val publicationService: PublicationService = PublicationService(
        repository = publicationRepository,
        lastModifiedBy = CLIENT_ID,
    )

    companion object {
        /**
         * Opaque client identifier stored in synchronization metadata. It is
         * not a user identifier; the Drive phase will replace it with a device
         * scoped value if needed.
         */
        const val CLIENT_ID = "android"
    }
}
