package app.evenstar.domain.home

import app.evenstar.domain.apps.InstalledApp
import app.evenstar.domain.common.AppKey
import app.evenstar.domain.common.UserProfileKind
import app.evenstar.domain.usage.UsageScores
import org.junit.Assert.assertEquals
import org.junit.Test

class SortAndSizeFavoritesTest {
    private val sortAndSize = SortAndSizeFavorites()

    private fun app(label: String) =
        InstalledApp(AppKey("pkg.$label", "Main", UserProfileKind.PERSONAL), label)

    private val a = app("A")
    private val b = app("B")
    private val c = app("C")

    private fun scores(vararg pairs: Pair<InstalledApp, Int>) =
        UsageScores(pairs.associate { (app, n) -> app.key to n })

    @Test
    fun `most used is last`() {
        val sorted = sortAndSize(listOf(a, b, c), scores(a to 1, b to 9, c to 4))

        assertEquals(listOf(a, c, b), sorted.map { it.app })
    }

    @Test
    fun `sizes are proportional to max score`() {
        val sized = sortAndSize(listOf(a, b, c), scores(b to 10, c to 5))

        assertEquals(listOf(20f, 30f, 40f), sized.map { it.textSizeSp })
        assertEquals(listOf(0, 5, 10), sized.map { it.score })
    }

    @Test
    fun `all zero scores give min size and label order`() {
        val apps = listOf(app("Notes"), app("Agenda"), app("Écran"))

        val sized = sortAndSize(apps, UsageScores(emptyMap()))

        assertEquals(listOf("Agenda", "Écran", "Notes"), sized.map { it.app.label })
        assertEquals(listOf(20f, 20f, 20f), sized.map { it.textSizeSp })
    }

    @Test
    fun `ties are broken by label`() {
        val sized = sortAndSize(listOf(c, a, b), scores(a to 3, b to 3, c to 3))

        assertEquals(listOf(a, b, c), sized.map { it.app })
    }
}
