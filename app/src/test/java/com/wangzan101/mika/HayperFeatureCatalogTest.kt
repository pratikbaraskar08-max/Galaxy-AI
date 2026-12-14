package com.wangzan101.mika

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HayperFeatureCatalogTest {
    @Test
    fun productNameIsHAYPERAI() {
        assertEquals("HAYPER AI", HayperFeatureCatalog.PRODUCT_NAME)
    }

    @Test
    fun capabilityIdsAreUnique() {
        val ids = HayperFeatureCatalog.capabilities.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
    }

    @Test
    fun everyCapabilityHasAUsefulRequirement() {
        assertTrue(HayperFeatureCatalog.capabilities.isNotEmpty())
        assertTrue(HayperFeatureCatalog.capabilities.all { it.requirement?.isNotBlank() == true })
    }

    @Test
    fun requestedProductAreasAreTrackedInCatalog() {
        val ids = HayperFeatureCatalog.capabilities.map { it.id }.toSet()
        assertTrue(ids.containsAll(setOf(
            "universal_search",
            "news_search",
            "image_search",
            "video_search",
            "maps_places",
            "voice_studio",
            "social_media_manager",
            "admin_dashboard",
            "cloud_workspace",
            "agent_automation",
            "multilingual",
            "text_to_video",
            "image_to_video",
        )))
    }

    @Test
    fun capabilityLookupReturnsMatchingEntry() {
        assertNotNull(HayperFeatureCatalog.find("ai_chat"))
    }
}
