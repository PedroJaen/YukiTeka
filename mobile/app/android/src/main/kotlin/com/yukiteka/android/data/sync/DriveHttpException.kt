package com.yukiteka.android.data.sync

class DriveHttpException(
    val statusCode: Int,
    message: String,
) : IllegalStateException(message)
