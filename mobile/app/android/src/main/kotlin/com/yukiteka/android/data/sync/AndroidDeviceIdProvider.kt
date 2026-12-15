package com.yukiteka.android.data.sync

import android.content.Context
import androidx.core.content.edit
import java.util.UUID

class AndroidDeviceIdProvider(context: Context) {
    private val preferences = context.applicationContext.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)

    operator fun invoke(): String {
        val stored = preferences.getString(KEY_DEVICE_ID, null)
        if (!stored.isNullOrBlank()) return stored
        val deviceId = UUID.randomUUID().toString()
        preferences.edit { putString(KEY_DEVICE_ID, deviceId) }
        return deviceId
    }

    private companion object {
        const val PREFERENCES_NAME = "yukiteka_sync"
        const val KEY_DEVICE_ID = "device_id"
    }
}
