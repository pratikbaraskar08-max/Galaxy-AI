package com.hayperai.studio

import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.IOException

class StudioOverviewApiClientTest {
    private lateinit var server: MockWebServer

    @Before fun setUp() {
        server = MockWebServer()
        server.start()
    }

    @After fun tearDown() {
        server.shutdown()
    }

    @Test fun parsesOverviewAndSendsBearerToken() = runBlocking {
        server.enqueue(
            MockResponse().setResponseCode(200).setBody(
                """{
                  "overview": {
                    "total_users": 17,
                    "total_subscriptions": 4,
                    "usage_events_last_24h": 120,
                    "unsuccessful_usage_events_last_24h": 3
                  },
                  "recent_audit_events": [
                    {"action":"grant_access","outcome":"success","created_at":"2026-12-14T00:00:00Z"}
                  ]
                }"""
            )
        )
        val client = StudioOverviewApiClient(server.url("/").toString().removeSuffix("/"))
        val (overview, audit) = client.load("test-access-token")

        assertEquals(17, overview.totalUsers)
        assertEquals(4, overview.totalSubscriptions)
        assertEquals(120, overview.usageEventsLast24Hours)
        assertEquals(3, overview.unsuccessfulUsageEventsLast24Hours)
        assertEquals("grant_access", audit.single().action)
        assertEquals("Bearer test-access-token", server.takeRequest().getHeader("Authorization"))
    }

    @Test fun rejectsForbiddenRoleResponse() = runBlocking {
        server.enqueue(MockResponse().setResponseCode(403).setBody("""{"error":"forbidden"}"""))
        val client = StudioOverviewApiClient(server.url("/").toString().removeSuffix("/"))
        val error = runCatching { client.load("valid-user-token") }.exceptionOrNull()
        assertTrue(error is IOException)
        assertTrue(error?.message?.contains("403") == true)
    }

    @Test fun rejectsBlankAccessToken() = runBlocking {
        val client = StudioOverviewApiClient(server.url("/").toString().removeSuffix("/"))
        val error = runCatching { client.load(" ") }.exceptionOrNull()
        assertTrue(error is IllegalArgumentException)
        assertEquals(0, server.requestCount)
    }
}
