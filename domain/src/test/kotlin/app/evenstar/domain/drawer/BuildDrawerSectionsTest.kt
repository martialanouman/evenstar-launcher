package app.evenstar.domain.drawer

import app.evenstar.domain.apps.InstalledApp
import app.evenstar.domain.common.AppKey
import app.evenstar.domain.common.UserProfileKind
import org.junit.Assert.assertEquals
import org.junit.Test

class BuildDrawerSectionsTest {
    private val build = BuildDrawerSections()

    private fun app(label: String) =
        InstalledApp(AppKey("pkg.$label", "Main", UserProfileKind.PERSONAL), label)

    @Test
    fun `accented labels sort with their base letter`() {
        val content =
            build(listOf(app("Zoom"), app("Éditeur"), app("Agenda"), app("ecran")), emptyList())

        assertEquals(listOf('A', 'E', 'Z'), content.sections.map { it.letter })
        assertEquals(listOf("ecran", "Éditeur"), content.sections[1].apps.map { it.label })
    }

    @Test
    fun `non letter labels go to hash section placed last`() {
        val content = build(listOf(app("1Password"), app("Agenda")), emptyList())

        assertEquals(listOf('A', '#'), content.sections.map { it.letter })
        assertEquals("1Password", content.sections.last().apps.single().label)
    }

    @Test
    fun `recents keep order and skip unknown keys`() {
        val (a1, a3) = app("Un") to app("Trois")
        val unknown = AppKey("absent", "Main", UserProfileKind.PERSONAL)

        val content = build(listOf(a1, a3), listOf(a3.key, unknown, a1.key))

        assertEquals(listOf(a3, a1), content.recents)
    }

    @Test
    fun `no recents gives empty list`() =
        assertEquals(emptyList<InstalledApp>(), build(listOf(app("Un")), emptyList()).recents)
}
