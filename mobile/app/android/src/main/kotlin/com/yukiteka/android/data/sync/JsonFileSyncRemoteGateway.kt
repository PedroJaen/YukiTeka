package com.yukiteka.android.data.sync

import com.yukiteka.shared.json.LibraryJson
import com.yukiteka.shared.model.LibraryDocument
import com.yukiteka.shared.sync.RemoteDocumentRef
import com.yukiteka.shared.sync.RemoteLibrarySnapshot
import com.yukiteka.shared.sync.SyncRemoteGateway
import java.io.File

/**
 * Local file-backed "remote" gateway used for manual/debug sync without Google Drive.
 * It is not a Drive implementation and must not be presented as cloud sync.
 */
class JsonFileSyncRemoteGateway(
    private val file: File,
) : SyncRemoteGateway {
    override suspend fun read(): RemoteLibrarySnapshot? {
        if (!file.exists()) return null
        val text = file.readText()
        if (text.isBlank()) return null
        val document = LibraryJson.decode(text)
        return RemoteLibrarySnapshot(
            ref = RemoteDocumentRef(fileId = file.name, checksum = document.checksum?.value),
            document = document,
        )
    }

    override suspend fun write(document: LibraryDocument, expected: RemoteDocumentRef?): RemoteDocumentRef {
        file.parentFile?.mkdirs()
        file.writeText(LibraryJson.encode(document))
        return RemoteDocumentRef(fileId = file.name, checksum = document.checksum?.value)
    }
}
