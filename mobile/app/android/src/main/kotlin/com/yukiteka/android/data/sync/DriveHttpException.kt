package com.yukiteka.android.data.sync

open class DriveHttpException(
    val statusCode: Int,
    message: String,
    val retryAfterMs: Long? = null,
) : IllegalStateException(message)

class DriveConflictException(
    message: String = "The Drive document changed before the write completed.",
) : DriveHttpException(HTTP_CONFLICT, message) {
    private companion object {
        const val HTTP_CONFLICT = 409
    }
}
