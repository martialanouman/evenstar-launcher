package app.evenstar.domain.search.keywords

import app.evenstar.domain.fakes.InMemoryKeywordStore
import app.evenstar.domain.search.KeywordResult
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class KeywordSearchProviderTest {
    private val youtube =
        Keyword("y", "https://www.youtube.com/results?search_query={q}", "YouTube")
    private val provider = KeywordSearchProvider(InMemoryKeywordStore(listOf(youtube)))

    @Test
    fun `keyword then text gives a keyword result`() = runTest {
        assertEquals(listOf(KeywordResult(youtube, "lofi")), provider.search("y lofi"))
        assertEquals(
            listOf(KeywordResult(youtube, "lofi hip hop")),
            provider.search(" y  lofi hip hop ")
        )
    }

    @Test
    fun `keyword match is case insensitive`() = runTest {
        assertEquals(listOf(KeywordResult(youtube, "lofi")), provider.search("Y lofi"))
    }

    @Test
    fun `keyword alone or unknown first word gives nothing`() = runTest {
        assertEquals(emptyList<Any>(), provider.search("y"))
        assertEquals(emptyList<Any>(), provider.search("y "))
        assertEquals(emptyList<Any>(), provider.search("yt lofi"))
        assertEquals(emptyList<Any>(), provider.search("lofi"))
    }

    @Test
    fun `only valid keywords can be created`() {
        assertEquals(youtube, Keyword.of(" Y ", youtube.template, " YouTube "))
        assertNull(Keyword.of("y t", youtube.template, "YouTube"))
        assertNull(Keyword.of("", youtube.template, "YouTube"))
        assertNull(Keyword.of("y", youtube.template, " "))
        assertNull(Keyword.of("y", "https://www.youtube.com/", "YouTube"))
        assertNull(Keyword.of("y", "intent://{q}#Intent;end", "YouTube"))
        assertNull(Keyword.of("y", "javascript:{q}", "YouTube"))
    }
}
