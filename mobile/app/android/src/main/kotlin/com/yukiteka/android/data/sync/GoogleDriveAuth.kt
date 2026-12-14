package com.yukiteka.android.data.sync

import android.app.Activity
import android.content.Context
import android.content.Intent
import com.google.android.gms.auth.api.identity.AuthorizationRequest
import com.google.android.gms.auth.api.identity.AuthorizationResult
import com.google.android.gms.auth.api.identity.Identity
import com.google.android.gms.common.api.Scope
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

object GoogleDriveAuth {
    const val DRIVE_APPDATA_SCOPE = "https://www.googleapis.com/auth/drive.appdata"

    fun buildRequest(): AuthorizationRequest {
        return AuthorizationRequest.builder()
            .setRequestedScopes(listOf(Scope(DRIVE_APPDATA_SCOPE)))
            .build()
    }

    suspend fun authorize(activity: Activity): AuthorizationResult {
        return suspendCancellableCoroutine { cont ->
            Identity.getAuthorizationClient(activity)
                .authorize(buildRequest())
                .addOnSuccessListener { cont.resume(it) }
                .addOnFailureListener { cont.resumeWithException(it) }
        }
    }

    fun getResultFromIntent(context: Context, data: Intent?): AuthorizationResult {
        return Identity.getAuthorizationClient(context).getAuthorizationResultFromIntent(data)
    }
}
