package com.yukiteka.android

import android.content.Context
import com.yukiteka.android.data.RoomPublicationRepository
import com.yukiteka.android.data.local.YukiTekaDatabase
import com.yukiteka.android.data.sync.AndroidDeviceIdProvider
import com.yukiteka.android.data.sync.AndroidSyncCoordinator
import com.yukiteka.android.data.sync.DriveAppDataRemoteGateway
import com.yukiteka.android.data.sync.EncryptedDriveTokenStore
import com.yukiteka.android.data.sync.FileSyncStateStore
import com.yukiteka.android.data.sync.JsonFileSyncRemoteGateway
import com.yukiteka.android.data.sync.PersistedAccessTokenProvider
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
    private val appContext = context.applicationContext
    private val database: YukiTekaDatabase = YukiTekaDatabase.build(appContext)
    private val roomPublicationRepository = RoomPublicationRepository(database.publicationDao())
    private val deviceIdProvider = AndroidDeviceIdProvider(appContext)

    val publicationRepository: PublicationRepository = roomPublicationRepository

    val publicationService: PublicationService = PublicationService(
        repository = publicationRepository,
        lastModifiedBy = deviceIdProvider(),
    )

    /**
     * The access token is stored encrypted so WorkManager can sync after a
     * process restart. AuthorizationClient does not provide a refresh token,
     * so an expired token still requires a new authorization from the UI.
     */
    val accessTokenProvider: PersistedAccessTokenProvider by lazy {
        PersistedAccessTokenProvider(EncryptedDriveTokenStore(appContext))
    }

    /**
     * Local file-backed sync coordinator for manual/debug use (no Google Drive/auth).
     * Remote is a local JSON file to validate sync flow end-to-end on device.
     */
    val localSyncCoordinator: AndroidSyncCoordinator = AndroidSyncCoordinator(
        localStore = roomPublicationRepository,
        remote = JsonFileSyncRemoteGateway(File(appContext.filesDir, "sync/local-remote-library.json")),
        stateStore = FileSyncStateStore(File(appContext.filesDir, "sync-local")),
        deviceIdProvider = { deviceIdProvider() },
    )

    /** Real Drive appDataFolder coordinator (requires Google authorization/token). */
    val driveSyncCoordinator: AndroidSyncCoordinator = AndroidSyncCoordinator(
        localStore = roomPublicationRepository,
        remote = DriveAppDataRemoteGateway(accessTokenProvider),
        stateStore = FileSyncStateStore(File(appContext.filesDir, "sync-drive")),
        deviceIdProvider = { deviceIdProvider() },
    )

    // Default manual action remains local until Drive is connected in UI.
    val syncCoordinator: AndroidSyncCoordinator = localSyncCoordinator

    companion object {
        /**
         * Opaque client identifier stored in synchronization metadata. It is
         * not a user identifier; the Drive phase will replace it with a device
         * scoped value if needed.
         */
        const val CLIENT_ID = "android"
    }
}
