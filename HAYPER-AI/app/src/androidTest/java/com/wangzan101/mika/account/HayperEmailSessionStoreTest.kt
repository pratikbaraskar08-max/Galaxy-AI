package com.wangzan101.mika.account

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class HayperEmailSessionStoreTest {
    @Test
    fun encryptsRestoresAndClearsSession() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val store = HayperEmailSessionStore(context)
        store.clear()

        val original = HayperEmailSession(
            accessToken = "access-token-test",
            refreshToken = "refresh-token-test",
            userId = "user-123",
            email = "test@example.com",
        )
        store.save(original)
        assertEquals(original, store.load())

        store.clear()
        assertNull(store.load())
    }
}
