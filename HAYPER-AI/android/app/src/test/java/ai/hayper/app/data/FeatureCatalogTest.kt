package ai.hayper.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FeatureCatalogTest {
    @Test
    fun featureIdsAreUniqueAndNonBlank() {
        val ids = FeatureCatalog.all.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
        assertTrue(ids.all { it.isNotBlank() })
    }

    @Test
    fun everyWorkspaceFeatureHasAReadableTitleAndDescription() {
        assertFalse(FeatureCatalog.all.isEmpty())
        assertTrue(FeatureCatalog.all.all {
            it.title.isNotBlank() && it.description.isNotBlank()
        })
    }

    @Test
    fun lookupReturnsMatchingFeatureAndNullForUnknownId() {
        assertNotNull(FeatureCatalog.find("ai-chat"))
        assertEquals("AI Chat", FeatureCatalog.find("ai-chat")?.title)
        assertNull(FeatureCatalog.find("not-a-real-feature"))
    }
}
