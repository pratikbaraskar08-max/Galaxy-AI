package com.wangzan101.mika.account

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthConfigurationTest {
    @Test
    fun defaultsKeepAuthenticationDisabled() {
        assertFalse(HayperAuthDefaults.configuration.isReady)
        assertEquals(
            1,
            HayperAuthDefaults.configuration.missingRequirements().size,
        )
    }

    @Test
    fun defaultBackendEndpointIsConfiguredButGoogleAuthRemainsDisabled() {
        assertTrue(HayperAuthDefaults.configuration.backendBaseUrl.startsWith("https://"))
        assertFalse(HayperAuthDefaults.configuration.isReady)
    }

    @Test
    fun onlyHttpsBackendAndGoogleWebClientIdPassReadinessGate() {
        val config = AuthConfiguration(
            backendBaseUrl = "https://api.example.com",
            googleWebClientId = "public-client.apps.googleusercontent.com",
        )
        assertTrue(config.isReady)
        assertTrue(config.missingRequirements().isEmpty())
    }

    @Test
    fun rejectsHttpBackendAndMalformedClientId() {
        val config = AuthConfiguration(
            backendBaseUrl = "http://api.example.com",
            googleWebClientId = "not-a-client-id",
        )
        assertFalse(config.isReady)
        assertEquals(2, config.missingRequirements().size)
    }

    private fun assertEquals(expected: Int, actual: Int) {
        org.junit.Assert.assertEquals(expected, actual)
    }
}
