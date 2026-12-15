package com.yukiteka.android.data.sync

class DriveNotConnectedException : IllegalStateException("Google Drive is not connected.")

interface AccessTokenProvider {
    suspend fun getAccessToken(): String

    fun clearAccessToken() = Unit
}
