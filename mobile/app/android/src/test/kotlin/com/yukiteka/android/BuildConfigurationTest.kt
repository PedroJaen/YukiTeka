package com.yukiteka.android

import com.yukiteka.BuildConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BuildConfigurationTest {
    @Test
    fun applicationIdMatchesTheApprovedBaseline() {
        assertEquals("com.yukiteka.app", BuildConfig.APPLICATION_ID)
    }

    @Test
    fun versionNameIsNotEmpty() {
        assertTrue(BuildConfig.VERSION_NAME.isNotBlank())
    }
}
