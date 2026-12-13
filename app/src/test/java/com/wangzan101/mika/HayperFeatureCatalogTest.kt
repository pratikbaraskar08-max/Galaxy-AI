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
    fun capabilityLookupReturnsMatchingEntry() {
        assertNotNull(HayperFeatureCatalog.find("ai_chat"))
    }
}
