package app.evenstar.domain.home

import app.evenstar.domain.apps.InstalledApp
import app.evenstar.domain.common.AppKey
import app.evenstar.domain.common.EvenstarRules
import app.evenstar.domain.common.UserProfileKind
import app.evenstar.domain.favorites.Favorite
import app.evenstar.domain.usage.UsageScores
import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class ComputeHomeLayoutTest {
    private val compute = ComputeHomeLayout(ComputeFavoriteCapacity(), SortAndSizeFavorites())

    private fun app(i: Int) =
        InstalledApp(AppKey("pkg.$i", "Main", UserProfileKind.PERSONAL), "App $i")

    private fun favorite(app: InstalledApp) = Favorite(app.key, 1, Instant.EPOCH)

    // 360 dp à l'échelle 1 : 240 dp pour les favoris, capacité 5, pas de place pour le dock.
    private fun input(
        installed: List<InstalledApp>,
        favorites: List<InstalledApp>,
        scores: UsageScores,
        height: Float = 360f
    ) = HomeInput(
        installed,
        favorites.map(::favorite),
        scores,
        height,
        1f,
        dockPackages = mapOf(DockRole.PHONE to "pkg.1")
    )

    @Test
    fun `hides least used favorites beyond capacity`() {
        val apps = (1..7).map(::app)
        val scores =
            UsageScores(apps.associate { it.key to it.key.packageName.last().digitToInt() })

        val layout = compute(input(apps, apps, scores))

        assertEquals((3..7).map(::app), layout.favorites.map { it.app })
        assertEquals(2, layout.hiddenFavoriteCount)
    }

    @Test
    fun `preview lines take their height before the dock is placed`() {
        val apps = (1..7).map(::app)
        val height = EvenstarRules.FREQUENT_ROW_HEIGHT_DP + EvenstarRules.ALL_APPS_ROW_HEIGHT_DP +
            EvenstarRules.DOCK_ROW_HEIGHT_DP + 6 * EvenstarRules.FAVORITE_ROW_HEIGHT_DP
        val scores = UsageScores(emptyMap())

        val without = compute(input(apps, apps, scores, height))
        val with = compute(input(apps, apps, scores, height).copy(previewRows = 1))

        assertEquals(6, without.favorites.size)
        assertNotNull(without.dock)
        assertNull(with.dock)
    }

    @Test
    fun `favorite of uninstalled app is skipped`() {
        val installed = listOf(app(1), app(2))

        val layout = compute(input(installed, installed + app(3), UsageScores(emptyMap())))

        assertEquals(installed, layout.favorites.map { it.app })
        assertEquals(0, layout.hiddenFavoriteCount)
    }

    @Test
    fun `dock takes its row only when 6 favorites still fit`() {
        val apps = (1..9).map(::app)
        // 674 - 120 = 554 dp pour les favoris ; avec le dock 488 dp → 10 rangs : dock affiché.
        val tall = compute(input(apps, apps.drop(1), UsageScores(emptyMap()), height = 674f))
        // 400 - 120 = 280 dp → 5 rangs ; avec le dock 214 dp → 4 : dock masqué.
        val short = compute(input(apps, apps.drop(1), UsageScores(emptyMap()), height = 400f))

        assertEquals(listOf(DockApp(DockRole.PHONE, app(1))), tall.dock)
        assertEquals(null, short.dock)
    }

    @Test
    fun `hidden dock apps become eligible for frequent`() {
        val apps = (1..3).map(::app)
        val scores = UsageScores(mapOf(app(1).key to 4))

        val layout = compute(input(apps, emptyList(), scores))

        assertEquals(null, layout.dock)
        assertEquals(listOf(app(1)), layout.frequent)
    }
}
