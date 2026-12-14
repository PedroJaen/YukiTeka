package com.yukiteka.android.data.sync

import java.util.concurrent.atomic.AtomicReference

class MemoryAccessTokenProvider : AccessTokenProvider {
    private val tokenRef = AtomicReference<String?>()

    fun setAccessToken(token: String?) {
        tokenRef.set(token)
    }

    override suspend fun getAccessToken(): String {
        return tokenRef.get() ?: error("Google Drive is not connected.")
    }
}
