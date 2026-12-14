package com.yukiteka.android

import android.content.Context
import com.yukiteka.android.data.RoomPublicationRepository
import com.yukiteka.android.data.local.YukiTekaDatabase
import com.yukiteka.android.data.sync.AndroidSyncCoordinator
import com.yukiteka.android.data.sync.FileSyncStateStore
import com.yukiteka.android.data.sync.JsonFileSyncRemoteGateway
import com.yukiteka.shared.repository.PublicationRepository
import com.yukiteka.shared.service.PublicationService
import java.io.File

/**
 * Manual dependency container for the Android client.
 *
 * Keeping construction in one place makes it easy to replace the database or
 * the clock in tests without adding a dependency injection framework in this
 * phase.
 */
class AppContainer(context: Context) {
    private val database: YukiTekaDatabase = YukiTekaDatabase.build(context)
    private val roomPublicationRepository = RoomPublicationRepository(database.publicationDao())

    val publicationRepository: PublicationRepository = roomPublicationRepository

    val publicationService: PublicationService = PublicationService(
        repository = publicationRepository,
        lastModifiedBy = CLIENT_ID,
    )

    /**
     * Local file-backed sync coordinator for manual/debug use (no Google Drive/auth).
     * Remote is a local JSON file to validate sync flow end-to-end on device.
     */
    val syncCoordinator: AndroidSyncCoordinator = AndroidSyncCoordinator(
        localStore = roomPublicationRepository,
        remote = JsonFileSyncRemoteGateway(File(context.filesDir, "sync/local-remote-library.json")),
        stateStore = FileSyncStateStore(File(context.filesDir, "sync")),
        deviceIdProvider = { CLIENT_ID },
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
