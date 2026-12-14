package com.yukiteka.android

import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Debug-only application variant.
 *
 * It seeds demonstration publications so the library can be exercised during
 * development. Release builds use [YukiTekaApplication] and never insert
 * sample data.
 */
class DebugYukiTekaApplication : YukiTekaApplication() {
    override fun onCreateWithContainer() {
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        scope.launch {
            try {
                DebugSeed.seed(container)
            } catch (error: Exception) {
                Log.w(TAG, "Demo seed skipped: ${error::class.java.simpleName}")
            }
        }
    }

    private companion object {
        const val TAG = "DebugSeed"
    }
}
