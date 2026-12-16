package com.yukiteka.android.ui.library

import com.yukiteka.android.data.sync.DriveConflictException
import com.yukiteka.android.data.sync.DriveHttpException
import com.yukiteka.android.data.sync.DriveNotConnectedException
import com.yukiteka.shared.json.LibraryJsonException
import com.yukiteka.shared.model.LibraryDocument
import com.yukiteka.shared.sync.ConflictReason
import com.yukiteka.shared.sync.PublicationConflict
import com.yukiteka.shared.sync.SyncException
import com.yukiteka.shared.sync.SyncMetadata
import com.yukiteka.shared.sync.SyncRunResult
import kotlinx.serialization.SerializationException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException
import java.time.Instant

class LibraryViewModelSyncStatusTest {
    private val now = Instant.parse("2026-12-14T12:00:00Z")

    @Test
    fun successKeepsConflictDetails() {
        val result = SyncRunResult(
            merged = LibraryDocument(
                libraryId = "library-1",
                createdAt = now,
                updatedAt = now,
                publications = emptyList(),
            ),
            metadata = SyncMetadata(deviceId = "android-a"),
            uploaded = true,
            downloaded = false,
            conflicts = 1,
            remote = null,
            conflictDetails = listOf(
                PublicationConflict("1", "copy-1", ConflictReason.BOTH_MODIFIED, "Local", "Remote"),
            ),
        )

        val status = syncStatusFrom(Result.success(result))

        assertTrue(status.success)
        assertEquals(1, status.conflicts)
        assertEquals("Local", status.conflictDetails.single().keptTitle)
        assertEquals("Remote", status.conflictDetails.single().conflictCopyTitle)
        assertEquals(SyncFailure.NONE, status.failure)
    }

    @Test
    fun failuresAreClassifiedForUserMessages() {
        assertEquals(SyncFailure.AUTHORIZATION, syncStatusFrom(Result.failure(DriveNotConnectedException())).failure)
        assertEquals(SyncFailure.AUTHORIZATION, syncStatusFrom(Result.failure(DriveHttpException(401, "no auth"))).failure)
        assertEquals(SyncFailure.REMOTE_CONFLICT, syncStatusFrom(Result.failure(DriveConflictException())).failure)
        assertEquals(SyncFailure.NETWORK, syncStatusFrom(Result.failure(IOException("offline"))).failure)
        assertEquals(SyncFailure.INVALID_DATA, syncStatusFrom(Result.failure(SyncException("bad data"))).failure)
        assertEquals(SyncFailure.INVALID_DATA, syncStatusFrom(Result.failure(LibraryJsonException("bad json"))).failure)
        assertEquals(SyncFailure.INVALID_DATA, syncStatusFrom(Result.failure(SerializationException("bad json"))).failure)

        val http = syncStatusFrom(Result.failure(DriveHttpException(400, "bad request")))
        assertEquals(SyncFailure.UNKNOWN, http.failure)
        assertEquals("DriveHttpException HTTP 400: bad request", http.detail)

        val longBody = "{\"error\":\"${"A".repeat(250)}END_OF_DRIVE_ERROR\"}"
        val copyable = syncStatusFrom(Result.failure(DriveHttpException(400, longBody)))
        assertTrue(copyable.detail!!.contains("END_OF_DRIVE_ERROR"))
    }
}
