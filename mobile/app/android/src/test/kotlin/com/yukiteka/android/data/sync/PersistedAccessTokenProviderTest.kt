package com.yukiteka.android.data.sync

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PersistedAccessTokenProviderTest {
    @Test
    fun tokenIsReadFromStoreAndCanBeCleared() = runBlocking {
        val store = InMemoryDriveTokenStore()
        val provider = PersistedAccessTokenProvider(store)

        provider.setAccessToken("token-1")
        assertEquals("token-1", provider.getAccessToken())

        provider.clearAccessToken()
        val error = runCatching { provider.getAccessToken() }.exceptionOrNull()
        assertTrue(error is DriveNotConnectedException)
    }
}
