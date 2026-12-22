package app.evenstar.domain.contracts

import app.evenstar.domain.search.keywords.Keyword
import app.evenstar.domain.search.keywords.KeywordStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Contrat de [KeywordStore]. La base réelle contient déjà y, m et w : on teste avec « t ». */
abstract class KeywordStoreContract {
    protected abstract fun newStore(): KeywordStore

    private val twitch = Keyword("t", "https://www.twitch.tv/search?term={q}", "Twitch")

    private suspend fun KeywordStore.find(keyword: String) =
        keywords.first().find { it.keyword == keyword }

    @Test
    fun `saved keyword is listed`() = runTest {
        val store = newStore()
        store.save(twitch)

        assertEquals(twitch, store.find("t"))
    }

    @Test
    fun `saving the same keyword replaces it`() = runTest {
        val store = newStore()
        store.save(twitch)
        store.save(twitch.copy(label = "Twitch TV"))

        assertEquals(1, store.keywords.first().count { it.keyword == "t" })
        assertEquals("Twitch TV", store.find("t")?.label)
    }

    @Test
    fun `deleted keyword is gone`() = runTest {
        val store = newStore()
        store.save(twitch)

        store.delete("t")

        assertNull(store.find("t"))
    }
}
