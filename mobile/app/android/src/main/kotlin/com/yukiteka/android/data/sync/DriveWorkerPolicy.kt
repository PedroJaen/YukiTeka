package com.yukiteka.android.data.sync

internal enum class DriveWorkerOutcome {
    SUCCESS,
    FAILURE,
    RETRY,
}

internal const val MAX_CONFLICT_ATTEMPTS = 3

internal fun driveWorkerOutcome(error: Throwable?, runAttemptCount: Int): DriveWorkerOutcome {
    if (error == null) return DriveWorkerOutcome.SUCCESS
    return when (error) {
        is DriveNotConnectedException -> DriveWorkerOutcome.FAILURE
        is DriveConflictException -> {
            if (runAttemptCount < MAX_CONFLICT_ATTEMPTS) DriveWorkerOutcome.RETRY else DriveWorkerOutcome.FAILURE
        }
        is DriveHttpException -> {
            if (error.statusCode == 401 || error.statusCode == 403) {
                DriveWorkerOutcome.FAILURE
            } else {
                DriveWorkerOutcome.RETRY
            }
        }
        else -> DriveWorkerOutcome.RETRY
    }
}
