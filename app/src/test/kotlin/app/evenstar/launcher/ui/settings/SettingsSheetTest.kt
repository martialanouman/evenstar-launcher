package app.evenstar.launcher.ui.settings

import android.Manifest
import android.app.NotificationManager
import android.content.ComponentName
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import app.evenstar.domain.apps.InstalledApp
import app.evenstar.domain.common.AppKey
import app.evenstar.domain.common.UserProfileKind
import app.evenstar.domain.pause.PauseSchedule
import app.evenstar.domain.settings.Accent
import app.evenstar.domain.settings.Settings
import app.evenstar.domain.settings.ThemeMode
import app.evenstar.domain.settings.WallpaperMode
import app.evenstar.launcher.adapter.notifications.EvenstarNotificationListener
import app.evenstar.launcher.adapter.pause.PauseAccessibilityService
import app.evenstar.launcher.ui.theme.EvenstarTheme
import java.time.LocalTime
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

@RunWith(RobolectricTestRunner::class)
class SettingsSheetTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val events = mutableListOf<Any?>()

    private fun show(
        settings: Settings = Settings(),
        page: SettingsPage? = null,
        contactsAccess: ContactsAccess = ContactsAccess.NONE,
        pause: PauseSettingsState = PauseSettingsState(),
        calendarGranted: Boolean = true,
        calendarDenied: Boolean = false
    ) = compose.setContent {
        EvenstarTheme(dark = true) {
            Box(Modifier.fillMaxSize()) {
                SettingsSheet(
                    settings,
                    dark = true,
                    time = LocalTime.NOON,
                    SettingsActions(
                        onDismiss = { events += "dismiss" },
                        onTheme = { events += it },
                        onAccent = { events += it },
                        onWallpaper = { events += it },
                        onTextScale = { events += it },
                        onDockEnabled = { events += "dock $it" },
                        onOpenWellbeing = { events += "wellbeing" },
                        onManageFavorites = { events += "manage" },
                        onHistoryEnabled = { events += "history $it" },
                        onPage = { events += it },
                        onContactsOptIn = { events += "contacts $it" },
                        onContactsExplained = { events += "explained" },
                        onOpenAppDetails = { events += "app details" },
                        onSystemSettingsOptIn = { events += "settings $it" },
                        onPauseApp = { key, on -> events += "pause ${key.packageName} $on" },
                        onPauseDelay = { events += "delay $it" },
                        onPauseSchedule = { events += it },
                        onOpenAccessibility = { events += "accessibility" },
                        onNotificationPreviews = { events += "previews $it" },
                        onOpenNotificationAccess = { events += "notification access" },
                        onOpenProfiles = { events += "profiles" },
                        onOpenBackup = { events += "backup" },
                        onCalendarOptIn = {
                            events += "calendar $it"
                            calendarGranted
                        }
                    ),
                    page = page,
                    contactsAccess = contactsAccess,
                    pause = pause,
                    calendarDenied = calendarDenied
                )
            }
        }
    }

    @Test
    fun `the list opens each page, profiles and digital wellbeing`() {
        show()

        compose.onNodeWithText("Apparence").performClick()
        compose.onNodeWithText("Écran d'accueil").performClick()
        compose.onNodeWithText("Recherche").performClick()
        compose.onNodeWithText("Profils").performScrollTo().performClick()
        compose.onNodeWithText("Sauvegarde").performScrollTo().performClick()
        compose.onNodeWithText("Bien-être numérique").performScrollTo().performClick()

        assertEquals(
            listOf(
                SettingsPage.APPEARANCE,
                SettingsPage.HOME,
                SettingsPage.SEARCH,
                "profiles",
                "backup",
                "wellbeing"
            ),
            events
        )
    }

    @Test
    fun `appearance reports each choice`() {
        show(page = SettingsPage.APPEARANCE)

        compose.onNodeWithContentDescription("Clair").performClick()
        compose.onNodeWithContentDescription("Corail").performClick()
        compose.onNodeWithContentDescription("Fond Vivant").performScrollTo().performClick()
        compose.onNodeWithContentDescription("Texte grand").performScrollTo().performClick()

        assertEquals(listOf(ThemeMode.LIGHT, Accent.CORAL, WallpaperMode.LIVING, 1.1f), events)
    }

    @Test
    fun `home and search pages report their switches`() {
        show(page = SettingsPage.HOME)
        compose.onNodeWithText("Dock").performClick()
        compose.onNodeWithText("Gérer les favoris").performClick()

        assertEquals(listOf("dock false", "manage"), events)
    }

    @Test
    fun `search page holds the history and the keywords`() {
        show(page = SettingsPage.SEARCH)

        compose.onNodeWithText("Historique de recherche").performClick()
        compose.onNodeWithText("Ajouter le mot-clé").performScrollTo()

        assertEquals(listOf("history false"), events)
    }

    @Test
    fun `back arrow and back gesture return to the list`() {
        show(page = SettingsPage.HOME)

        compose.onNodeWithContentDescription("Retour aux réglages").performClick()
        compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }

        assertEquals(listOf(null, null), events)
    }

    @Test
    fun `current choices are selected`() {
        show(Settings(accent = Accent.SKY, dockEnabled = false), SettingsPage.APPEARANCE)

        compose.onNodeWithContentDescription("Ciel").assertIsSelected()
        compose.onNodeWithContentDescription("Système").assertIsSelected()
    }

    @Test
    fun `dock switch shows its state`() {
        show(Settings(dockEnabled = false), SettingsPage.HOME)

        compose.onNodeWithText("Dock").assertIsOff()
    }

    @Test
    fun `search sources are opt-in switches`() {
        show(page = SettingsPage.SEARCH)

        compose.onNodeWithText("Contacts").performClick()
        compose.onNodeWithText("Réglages système").performClick()

        assertEquals(listOf("contacts true", "settings true"), events)
    }

    @Test
    fun `contacts are explained before Android asks`() {
        show(page = SettingsPage.SEARCH, contactsAccess = ContactsAccess.EXPLAIN)

        compose.onNodeWithText("Chercher dans tes contacts ?").assertExists()
        compose.onNodeWithText("Annuler").performClick()

        assertEquals(listOf("explained"), events)
    }

    @Test
    fun `agenda switch without permission asks Android`() {
        show(page = SettingsPage.HOME, calendarGranted = false)

        compose.onNodeWithText("Agenda").performClick()

        assertEquals(listOf("calendar true"), events)
        assertEquals(
            listOf(Manifest.permission.READ_CALENDAR),
            shadowOf(compose.activity).lastRequestedPermission?.requestedPermissions?.toList()
        )
    }

    @Test
    fun `refused agenda leads to Android settings`() {
        show(page = SettingsPage.HOME, calendarDenied = true)

        compose.onNodeWithText("Agenda non autorisé").performScrollTo().performClick()

        assertEquals(listOf("app details"), events)
    }

    @Test
    fun `refused contacts lead to Android settings`() {
        show(page = SettingsPage.SEARCH, contactsAccess = ContactsAccess.DENIED)

        compose.onNodeWithText("Contacts non autorisés").performClick()

        assertEquals(listOf("app details"), events)
    }

    @Test
    fun `pause row sums up paused apps and delay`() {
        show(
            pause = PauseSettingsState(
                listOf(PauseAppChoice(youtube, true), PauseAppChoice(agenda, false))
            )
        )

        compose.onNodeWithText("YouTube · 5 s").performScrollTo().performClick()

        assertEquals(listOf(SettingsPage.PAUSE), events)
    }

    @Test
    fun `pause page switches apps, delay and schedule`() {
        show(
            page = SettingsPage.PAUSE,
            pause = PauseSettingsState(listOf(PauseAppChoice(agenda, false)), gaveUpThisWeek = 4)
        )

        compose.onNodeWithText("4").assertExists()
        compose.onNodeWithContentDescription("10 s").performScrollTo().performClick()
        compose.onNodeWithContentDescription("Soirée 20:00–07:00").performScrollTo().performClick()
        compose.onNodeWithText("Agenda").performScrollTo().performClick()

        assertEquals(listOf("delay 10", PauseSchedule.EVENING, "pause pkg.agenda true"), events)
    }

    @Test
    fun `paused apps without notifications point to Android settings`() {
        show(
            page = SettingsPage.PAUSE,
            pause = PauseSettingsState(listOf(PauseAppChoice(youtube, true)))
        )

        compose.onNodeWithText("Notifications non autorisées").performScrollTo().performClick()

        assertEquals(listOf("app details"), events)
    }

    @Test
    fun `no notifications warning while no app is paused`() {
        show(
            page = SettingsPage.PAUSE,
            pause = PauseSettingsState(listOf(PauseAppChoice(agenda, false)))
        )

        compose.onNodeWithText("Notifications non autorisées").assertDoesNotExist()
    }

    @Test
    fun `pause everywhere off points to accessibility settings`() {
        show(page = SettingsPage.PAUSE)

        compose.onNodeWithText("Coupé", substring = true).performScrollTo().performClick()

        assertEquals(listOf("accessibility"), events)
    }

    @Test
    fun `pause everywhere shows the service is on`() {
        val service = ComponentName(compose.activity, PauseAccessibilityService::class.java)
        android.provider.Settings.Secure.putString(
            compose.activity.contentResolver,
            android.provider.Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES,
            "other.app/.Service:" + service.flattenToString()
        )

        show(page = SettingsPage.PAUSE)

        compose.onNodeWithText("Activé", substring = true).performScrollTo().assertExists()
    }

    @Test
    fun `turning previews on asks Android for notification access`() {
        show(page = SettingsPage.HOME)

        compose.onNodeWithText("Aperçus de notifications").performClick()

        assertEquals(listOf("previews true", "notification access"), events)
    }

    @Test
    fun `previews on without access point to Android settings`() {
        show(Settings(notificationPreviews = true), page = SettingsPage.HOME)

        compose.onNodeWithText("Accès aux notifications coupé").performScrollTo().performClick()

        assertEquals(listOf("notification access"), events)
    }

    @Test
    fun `no warning once Android grants the access`() {
        shadowOf(compose.activity.getSystemService(NotificationManager::class.java))
            .setNotificationListenerAccessGranted(
                ComponentName(compose.activity, EvenstarNotificationListener::class.java),
                true
            )

        show(Settings(notificationPreviews = true), page = SettingsPage.HOME)

        compose.onNodeWithText("Accès aux notifications coupé").assertDoesNotExist()
    }

    private val youtube =
        InstalledApp(AppKey("pkg.youtube", "Main", UserProfileKind.PERSONAL), "YouTube")
    private val agenda =
        InstalledApp(AppKey("pkg.agenda", "Main", UserProfileKind.PERSONAL), "Agenda")
}
