package com.yukiteka.android.data.sync

import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.IOException

class DriveWorkerPolicyTest {
    @Test
    fun successMapsToSuccess() {
        assertEquals(DriveWorkerOutcome.SUCCESS, driveWorkerOutcome(null, 1))
    }

    @Test
    fun authorizationAndMissingTokenFailPermanently() {
        assertEquals(DriveWorkerOutcome.FAILURE, driveWorkerOutcome(DriveNotConnectedException(), 1))
        assertEquals(DriveWorkerOutcome.FAILURE, driveWorkerOutcome(DriveHttpException(401, "unauthorized"), 1))
        assertEquals(DriveWorkerOutcome.FAILURE, driveWorkerOutcome(DriveHttpException(403, "forbidden"), 1))
    }

    @Test
    fun conflictRetriesBeforeFailing() {
        assertEquals(DriveWorkerOutcome.RETRY, driveWorkerOutcome(DriveConflictException(), 1))
        assertEquals(DriveWorkerOutcome.RETRY, driveWorkerOutcome(DriveConflictException(), 2))
        assertEquals(DriveWorkerOutcome.FAILURE, driveWorkerOutcome(DriveConflictException(), 3))
    }

    @Test
    fun transientErrorsRetry() {
        assertEquals(DriveWorkerOutcome.RETRY, driveWorkerOutcome(DriveHttpException(429, "rate limit"), 1))
        assertEquals(DriveWorkerOutcome.RETRY, driveWorkerOutcome(DriveHttpException(503, "unavailable"), 1))
        assertEquals(DriveWorkerOutcome.RETRY, driveWorkerOutcome(IOException("offline"), 1))
    }
}
