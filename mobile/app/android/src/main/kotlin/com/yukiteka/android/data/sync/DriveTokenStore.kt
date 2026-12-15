package com.yukiteka.android.data.sync

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

interface DriveTokenStore {
    fun read(): String?

    fun write(token: String?)
}

class InMemoryDriveTokenStore : DriveTokenStore {
    private var token: String? = null

    override fun read(): String? = token

    override fun write(token: String?) {
        this.token = token?.takeIf { it.isNotBlank() }
    }
}

class EncryptedDriveTokenStore(context: Context) : DriveTokenStore {
    private val preferences: SharedPreferences by lazy {
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
        EncryptedSharedPreferences.create(
            context,
            FILE_NAME,
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM,
        )
    }

    override fun read(): String? = preferences.getString(KEY_ACCESS_TOKEN, null)

    override fun write(token: String?) {
        preferences.edit().apply {
            if (token.isNullOrBlank()) remove(KEY_ACCESS_TOKEN) else putString(KEY_ACCESS_TOKEN, token)
            apply()
        }
    }

    private companion object {
        const val FILE_NAME = "yukiteka_drive_auth"
        const val KEY_ACCESS_TOKEN = "access_token"
    }
}
