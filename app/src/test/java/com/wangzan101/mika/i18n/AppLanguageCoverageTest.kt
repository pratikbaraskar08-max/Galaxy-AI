package com.wangzan101.mika.i18n

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AppLanguageCoverageTest {
    @Test
    fun majorIndianLanguagesAreAvailable() {
        val expected = setOf("hi", "bn", "te", "mr", "ta", "ur", "gu", "kn", "ml", "or", "pa", "as")
        val actual = AppLanguage.entries.mapNotNull { it.language }.toSet()
        assertTrue(actual.containsAll(expected))
    }

    @Test
    fun localeTagsResolveToTheirLanguageChoices() {
        assertEquals(AppLanguage.Hindi, AppLanguage.fromTag("hi-IN"))
        assertEquals(AppLanguage.Tamil, AppLanguage.fromTag("ta-IN"))
        assertEquals(AppLanguage.Bengali, AppLanguage.fromTag("bn-BD"))
    }
}
