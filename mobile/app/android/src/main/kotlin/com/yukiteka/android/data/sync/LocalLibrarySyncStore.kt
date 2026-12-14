package com.yukiteka.android.data.sync

import com.yukiteka.shared.model.LibraryDocument
import com.yukiteka.shared.model.Publication
import java.time.Instant

interface LocalLibrarySyncStore {
    suspend fun snapshotLibrary(libraryId: String, createdAt: Instant, now: Instant): LibraryDocument
    suspend fun replaceAll(publications: List<Publication>)
}
