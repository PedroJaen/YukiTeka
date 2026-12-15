package com.yukiteka.android.data.sync

class PersistedAccessTokenProvider(
    private val tokenStore: DriveTokenStore,
) : AccessTokenProvider {
    fun setAccessToken(token: String?) {
        tokenStore.write(token)
    }

    override suspend fun getAccessToken(): String {
        return tokenStore.read() ?: throw DriveNotConnectedException()
    }

    override fun clearAccessToken() {
        tokenStore.write(null)
    }
}
