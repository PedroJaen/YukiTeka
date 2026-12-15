package com.yukiteka.android.data.sync

import android.content.Context
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.yukiteka.android.YukiTekaApplication
import java.util.concurrent.TimeUnit

class DriveSyncWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val container = (applicationContext as? YukiTekaApplication)?.container ?: return Result.failure()
        val error = runCatching { container.driveSyncCoordinator.sync() }.exceptionOrNull()
        if (error is DriveHttpException && (error.statusCode == 401 || error.statusCode == 403)) {
            container.accessTokenProvider.clearAccessToken()
        }
        return when (driveWorkerOutcome(error, runAttemptCount)) {
            DriveWorkerOutcome.SUCCESS -> Result.success()
            DriveWorkerOutcome.FAILURE -> Result.failure()
            DriveWorkerOutcome.RETRY -> Result.retry()
        }
    }

    companion object {
        const val PERIODIC_WORK_NAME = "yukiteka_drive_sync_periodic"
        private const val ONE_TIME_WORK_NAME = "yukiteka_drive_sync_now"

        fun enqueuePeriodic(context: Context) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .setRequiresBatteryNotLow(true)
                .build()
            val request = PeriodicWorkRequestBuilder<DriveSyncWorker>(
                12,
                TimeUnit.HOURS,
                15,
                TimeUnit.MINUTES,
            ).setConstraints(constraints).build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                PERIODIC_WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request,
            )
        }

        fun enqueueNow(context: Context) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .setRequiresBatteryNotLow(true)
                .build()
            val request = OneTimeWorkRequestBuilder<DriveSyncWorker>()
                .setConstraints(constraints)
                .build()
            WorkManager.getInstance(context).enqueueUniqueWork(
                ONE_TIME_WORK_NAME,
                ExistingWorkPolicy.REPLACE,
                request,
            )
        }
    }
}
