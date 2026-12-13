package com.hayperai.studio

import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test
import kotlinx.coroutines.runBlocking
import java.io.IOException

class StudioBackendClientTest {
    private lateinit var server: MockWebServer
    private lateinit var client: StudioBackendClient

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
        client = StudioBackendClient(
            baseUrl = server.url("/").toString().trimEnd('/'),
            publishableKey = "sb_publishable_test_key"
        )
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    @Test
    fun sendCodeUsesEmailOtpEndpointAndPublicKey() = runBlocking {
        server.enqueue(MockResponse().setResponseCode(200).setBody("""{"message_id":"test"}"""))
        client.sendCode("Owner@Example.com")

        val request = server.takeRequest()
        assertEquals("/auth/v1/otp", request.path)
        assertEquals("sb_publishable_test_key", request.getHeader("apikey"))
        val body = request.body.readUtf8()
        assertTrue(body.contains("owner@example.com"))
        assertTrue(body.contains("\"create_user\":true"))
    }

    @Test
    fun verifyCodeReturnsSessionTokens() = runBlocking {
        server.enqueue(
            MockResponse().setResponseCode(200).setBody(
                """{"access_token":"access","refresh_token":"refresh"}"""
            )
        )
        val session = client.verifyCode("owner@example.com", "123456")
        assertEquals("access", session.accessToken)
        assertEquals("refresh", session.refreshToken)
        assertEquals("/auth/v1/verify", server.takeRequest().path)
    }

    @Test
    fun overviewSendsBearerTokenAndReturnsOnlyForAuthorizedRole() = runBlocking {
        server.enqueue(MockResponse().setResponseCode(200).setBody("""{"users":4}"""))
        val result = client.loadOverview(StudioSession("owner-token", "refresh"))
        assertTrue(result.contains("\"users\": 4"))
        val request = server.takeRequest()
        assertEquals("/functions/v1/studio-overview", request.path)
        assertEquals("Bearer owner-token", request.getHeader("Authorization"))
        assertEquals("sb_publishable_test_key", request.getHeader("apikey"))
    }

    @Test
    fun overviewRejectsNonAdminAccount() = runBlocking {
        server.enqueue(MockResponse().setResponseCode(403).setBody("""{"error":"forbidden"}"""))
        try {
            client.loadOverview(StudioSession("user-token", "refresh"))
            fail("Expected non-admin access to be rejected")
        } catch (expected: SecurityException) {
            assertTrue(expected.message.orEmpty().contains("owner/admin"))
        }
    }

    @Test
    fun overviewReportsServerFailureWithoutExposingResponseBody() = runBlocking {
        server.enqueue(MockResponse().setResponseCode(500).setBody("internal details"))
        try {
            client.loadOverview(StudioSession("owner-token", "refresh"))
            fail("Expected server failure")
        } catch (expected: IOException) {
            assertTrue(expected.message.orEmpty().contains("HTTP 500"))
            assertTrue(!expected.message.orEmpty().contains("internal details"))
        }
    }
}
