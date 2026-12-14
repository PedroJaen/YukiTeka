package com.yukiteka.android.data.sync

interface AccessTokenProvider {
    suspend fun getAccessToken(): String
}
