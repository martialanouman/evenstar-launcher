package app.evenstar.launcher.ui.profiles

import androidx.compose.foundation.layout.Box
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import app.evenstar.domain.apps.InstalledApp
import app.evenstar.domain.common.AppKey
import app.evenstar.domain.common.UserProfileKind
import app.evenstar.domain.profiles.DEFAULT_PROFILE_ID
import app.evenstar.domain.profiles.FavoriteProfile
import app.evenstar.launcher.ui.theme.EvenstarTheme
import java.time.DayOfWeek
import java.time.LocalTime
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class ProfileSheetsTest {
    @get:Rule
    val compose = createComposeRule()

    private val events = mutableListOf<String>()
    private val saved = mutableListOf<Pair<FavoriteProfile, Set<AppKey>>>()
    private val notes = app("Notes")
    private val maps = app("Cartes")
    private val default = FavoriteProfile(
        DEFAULT_PROFILE_ID,
        "Tous les jours",
        DayOfWeek.entries.toSet(),
        LocalTime.MIDNIGHT,
        LocalTime.MIDNIGHT,
        enabled = true
    )
    private val work = FavoriteProfile(
        2,
        "Travail",
        DayOfWeek.entries.take(5).toSet(),
        LocalTime.of(8, 0),
        LocalTime.of(18, 0),
        enabled = true
    )
    private val state = ProfilesUiState(
        listOf(ProfileRow(default, listOf(notes)), ProfileRow(work, listOf(maps))),
        activeId = work.id,
        automatic = true
    )

    private fun app(label: String) =
        InstalledApp(AppKey("pkg.$label", "Main", UserProfileKind.PERSONAL), label)

    private fun showSheet() = compose.setContent {
        EvenstarTheme(dark = true) {
            Box {
                ProfilesSheet(
                    state,
                    onChoose = { events += "choose $it" },
                    onAutomatic = { events += "automatic $it" },
                    onManage = { events += "manage" },
                    onDismiss = { events += "close" }
                )
            }
        }
    }

    private fun showScreen(editing: Long? = null) = compose.setContent {
        EvenstarTheme(dark = true) {
            Box {
                ProfilesScreen(
                    state,
                    ProfilesActions(
                        onSave = { profile, keys -> saved += profile to keys },
                        onDelete = { events += "delete $it" },
                        onDismiss = { events += "close" }
                    ),
                    initiallyEditing = editing
                )
            }
        }
    }

    @Test
    fun `sheet lists profiles with schedule and favorites`() {
        showSheet()

        compose.onNodeWithText("Lun – ven · 08:00 – 18:00").assertExists()
        compose.onNodeWithText("Quand aucun autre profil ne s'applique").assertExists()
        compose.onNodeWithText("Cartes").assertExists()
    }

    @Test
    fun `sheet chooses a profile, switches automatic off and opens management`() {
        showSheet()

        compose.onNodeWithText("Tous les jours").performClick()
        compose.onNodeWithText("Changer selon l'horaire").performClick()
        compose.onNodeWithText("Modifier les profils").performClick()

        assertEquals(listOf("choose 1", "automatic false", "manage"), events)
    }

    @Test
    fun `editing a profile saves name, favorites and days`() {
        showScreen()
        compose.onNodeWithText("Travail").performClick()

        compose.onNodeWithContentDescription("Nom").performTextReplacement("Bureau")
        compose.onNodeWithText("Notes").performClick()
        compose.onNodeWithContentDescription("Ven").performClick()
        compose.onNodeWithText("Enregistrer").performScrollTo().performClick()

        val (profile, keys) = saved.single()
        assertEquals("Bureau", profile.name)
        assertEquals(DayOfWeek.entries.take(4).toSet(), profile.days)
        assertEquals(setOf(maps.key, notes.key), keys)
    }

    @Test
    fun `default profile has no schedule and cannot be deleted`() {
        showScreen(editing = DEFAULT_PROFILE_ID)

        compose.onNodeWithText("Horaire").assertDoesNotExist()
        compose.onNodeWithText("Supprimer ce profil").assertDoesNotExist()
    }

    @Test
    fun `new profile needs a name`() {
        showScreen()
        compose.onNodeWithText("Ajouter un profil").performClick()

        compose.onNodeWithText("Enregistrer").performScrollTo().assertIsNotEnabled()
        compose.onNodeWithContentDescription("Nom").performTextInput("Soir")
        compose.onNodeWithText("Enregistrer").performScrollTo().performClick()

        assertEquals(
            "Soir" to emptySet<AppKey>(),
            saved.single().let {
                it.first.name to it.second
            }
        )
    }

    @Test
    fun `deleting returns to the list`() {
        showScreen(editing = work.id)

        compose.onNodeWithText("Supprimer ce profil").performScrollTo().performClick()

        assertEquals(listOf("delete 2"), events)
        compose.onNodeWithText("Ajouter un profil").assertExists()
    }
}
