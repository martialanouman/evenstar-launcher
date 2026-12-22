package app.evenstar.domain.search

import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FuzzyMatcherTest {
    private fun score(query: String, label: String) = checkNotNull(FuzzyMatcher.score(query, label))

    @Test
    fun `prefix beats initials beats substring beats subsequence`() {
        val prefix = score("wh", "WhatsApp")
        val initials = score("gm", "Google Maps")
        val substring = score("map", "Google Maps")
        val subsequence = score("gogl", "Google Maps")

        assertTrue(prefix > initials)
        assertTrue(initials > substring)
        assertTrue(substring > subsequence)
    }

    @Test
    fun `capitals inside a word count as initials`() {
        assertTrue(score("wa", "WhatsApp") > score("sap", "WhatsApp"))
        assertNotNull(FuzzyMatcher.score("yt", "YouTube"))
    }

    @Test
    fun `ignores accents and case`() {
        assertNotNull(FuzzyMatcher.score("ecr", "Écran"))
        assertNotNull(FuzzyMatcher.score("ÉCR", "ecran"))
    }

    @Test
    fun `ligatures match their two letters`() {
        assertNotNull(FuzzyMatcher.score("mon coeur", "Mon cœur"))
        assertNotNull(FuzzyMatcher.score("cœur", "Mon coeur"))
        assertNotNull(FuzzyMatcher.score("oeuvre", "Œuvre"))
    }

    @Test
    fun `no match returns null`() {
        assertNull(FuzzyMatcher.score("xyz", "WhatsApp"))
    }
}
