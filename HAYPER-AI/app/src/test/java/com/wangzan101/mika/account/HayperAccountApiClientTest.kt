package com.wangzan101.mika.account

import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException
import kotlinx.coroutines.runBlocking

class HayperAccountApiClientTest {
    @Test
    fun sendsBearerTokenAndParsesOwnAccountResponse() = runBlocking {
        MockWebServer().use { server ->
            server.enqueue(
                MockResponse().setResponseCode(200).setBody(
                    """{"user":{"id":"user-123","email":"test@example.com","email_verified":true},"profile":{"id":"user-123","display_name":"Test User","plan_label":"Free","created_at":"2026-12-14T00:00:00Z"}}"""
                )
            )

            val result = HayperAccountApiClient(server.url("/").toString())
                .getMyAccount("user-access-token")

            val request = server.takeRequest()
            assertEquals("GET", request.method)
            assertEquals("Bearer user-access-token", request.getHeader("Authorization"))
            assertTrue(request.path!!.endsWith("/functions/v1/account-me"))
            assertEquals("test@example.com", result.user.email)
            assertTrue(result.user.emailVerified)
            assertEquals("Test User", result.profile?.displayName)
            assertEquals("Free", result.profile?.planLabel)
        }
    }

    @Test
    fun rejectsUnauthorizedResponseWithoutExposingToken() = runBlocking {
        MockWebServer().use { server ->
            server.enqueue(MockResponse().setResponseCode(401).setBody("""{"error":"unauthorized"}"""))
            val failure = runCatching {
                HayperAccountApiClient(server.url("/").toString()).getMyAccount("private-token")
            }.exceptionOrNull()

            assertTrue(failure is IOException)
            assertFalse(failure!!.message.orEmpty().contains("private-token"))
        }
    }
}
