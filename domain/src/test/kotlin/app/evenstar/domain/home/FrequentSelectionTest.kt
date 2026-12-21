package app.evenstar.domain.home

import app.evenstar.domain.apps.InstalledApp
import app.evenstar.domain.common.AppKey
import app.evenstar.domain.common.UserProfileKind
import app.evenstar.domain.usage.UsageScores
import org.junit.Assert.assertEquals
import org.junit.Test

class FrequentSelectionTest {
    private val select = FrequentSelection()

    private fun app(label: String) =
        InstalledApp(AppKey("pkg.$label", "Main", UserProfileKind.PERSONAL), label)

    private val a = app("A")
    private val b = app("B")
    private val c = app("C")
    private val d = app("D")
    private val all = listOf(a, b, c, d)
    private val scores = UsageScores(mapOf(a.key to 9, b.key to 7, c.key to 5, d.key to 3))

    @Test
    fun `frequent excludes favorites and shown dock`() =
        assertEquals(listOf(c, d), select(all, setOf(a.key), setOf(b.key), scores))

    @Test
    fun `frequent ignores zero score apps`() =
        assertEquals(listOf(a), select(all, emptySet(), emptySet(), UsageScores(mapOf(a.key to 1))))

    @Test
    fun `at most 2 frequent`() =
        assertEquals(listOf(a, b), select(all, emptySet(), emptySet(), scores))
}
