package com.wangzan101.mika.account

import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class HayperEmailOtpClientTest {
    private lateinit var server: MockWebServer

    @Before fun setUp() {
        server = MockWebServer()
        server.start()
    }

    @After fun tearDown() {
        server.shutdown()
    }

    @Test fun sendCodeUsesPublicAuthOtpEndpoint() = runBlocking {
        server.enqueue(MockResponse().setResponseCode(200).setBody("""{"message":"ok"}"""))
        val client = HayperEmailOtpClient(server.url("/").toString().removeSuffix("/"), "sb_publishable_test")
        client.sendCode(" Test@Example.com ")

        val request = server.takeRequest()
        assertEquals("/auth/v1/otp", request.path)
        assertEquals("sb_publishable_test", request.getHeader("apikey"))
        assertEquals("test@example.com", org.json.JSONObject(request.body.readUtf8()).getString("email"))
    }

    @Test fun verifyCodeReturnsSessionIdentity() = runBlocking {
        server.enqueue(
            MockResponse().setResponseCode(200).setBody(
                """{"access_token":"access","refresh_token":"refresh","user":{"id":"user-1","email":"test@example.com"}}""",
            ),
        )
        val client = HayperEmailOtpClient(server.url("/").toString().removeSuffix("/"), "sb_publishable_test")
        val session = client.verifyCode("test@example.com", "123456")

        assertEquals("access", session.accessToken)
        assertEquals("refresh", session.refreshToken)
        assertEquals("user-1", session.userId)
        assertEquals("test@example.com", session.email)
        val request = server.takeRequest()
        assertEquals("/auth/v1/verify", request.path)
        assertEquals("email", org.json.JSONObject(request.body.readUtf8()).getString("type"))
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsInvalidEmailBeforeNetworkCall() = runBlocking {
        val client = HayperEmailOtpClient(server.url("/").toString().removeSuffix("/"), "sb_publishable_test")
        client.sendCode("not-an-email")
    }

    @Test fun invalidCodeIsRejected() = runBlocking {
        val client = HayperEmailOtpClient(server.url("/").toString().removeSuffix("/"), "sb_publishable_test")
        try {
            client.verifyCode("test@example.com", "12")
            throw AssertionError("Expected invalid code to be rejected")
        } catch (expected: IllegalArgumentException) {
            assertTrue(expected.message.orEmpty().contains("6-digit"))
        }
    }
}
