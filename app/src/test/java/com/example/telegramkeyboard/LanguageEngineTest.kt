package com.example.telegramkeyboard

import com.example.telegramkeyboard.language.LanguageEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class LanguageEngineTest {

    private lateinit var languageEngine: LanguageEngine

    @Before
    fun setUp() {
        languageEngine = LanguageEngine()
    }

    @Test
    fun testEnglishLayoutLoading() {
        val layout = languageEngine.getLayoutForLanguage("en")
        assertEquals("English", layout.languageName)
        assertTrue(layout.rows.isNotEmpty())
        assertEquals("q", layout.rows[0][0].primaryLabel)
    }

    @Test
    fun testPersianLayoutLoading() {
        val layout = languageEngine.getLayoutForLanguage("fa")
        assertEquals("فارسی", layout.languageName)
        assertTrue(layout.rows.isNotEmpty())
    }

    @Test
    fun testWordSuggestions() {
        val suggestions = languageEngine.getSuggestions("te", "en")
        assertTrue(suggestions.contains("telegram"))
    }
}
