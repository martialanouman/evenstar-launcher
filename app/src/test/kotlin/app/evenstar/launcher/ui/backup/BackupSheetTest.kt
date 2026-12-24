package app.evenstar.launcher.ui.backup

import android.content.Intent
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import app.evenstar.domain.backup.BackupSnapshot
import app.evenstar.domain.backup.ImportPlan
import app.evenstar.domain.backup.ReplaceSummary
import app.evenstar.domain.settings.Settings
import app.evenstar.launcher.ui.theme.EvenstarTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

@RunWith(RobolectricTestRunner::class)
class BackupSheetTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val events = mutableListOf<String>()
    private val plan = ImportPlan(
        BackupSnapshot(Settings(), emptyList(), emptyList(), emptyList(), emptyList()),
        ReplaceSummary(favorites = 7, profiles = 3, pauseRules = 1, keywords = 4),
        missingApps = 2
    )

    private fun show(status: BackupStatus) = compose.setContent {
        EvenstarTheme(dark = true) {
            Box(Modifier.fillMaxSize()) {
                BackupSheet(
                    status,
                    BackupActions(
                        suggestedName = { "evenstar-2026-12-21.json" },
                        onExport = { events += "export $it" },
                        onImportFile = { events += "import $it" },
                        onConfirmImport = { events += "confirm" },
                        onCancelImport = { events += "cancel" },
                        onDismiss = { events += "dismiss" }
                    )
                )
            }
        }
    }

    @Test
    fun `export opens Android's file picker with the dated name`() {
        show(BackupStatus.Idle)

        compose.onNodeWithText("Exporter dans un fichier").performClick()

        val intent = shadowOf(compose.activity).nextStartedActivityForResult.intent
        assertEquals(Intent.ACTION_CREATE_DOCUMENT, intent.action)
        assertEquals("evenstar-2026-12-21.json", intent.getStringExtra(Intent.EXTRA_TITLE))
    }

    @Test
    fun `import opens Android's file picker`() {
        show(BackupStatus.Idle)

        compose.onNodeWithText("Importer un fichier").performClick()

        val intent = shadowOf(compose.activity).nextStartedActivityForResult.intent
        assertEquals(Intent.ACTION_OPEN_DOCUMENT, intent.action)
    }

    @Test
    fun `preview tells what will be replaced and asks before writing`() {
        show(BackupStatus.Preview(plan))

        compose.onNodeWithText(
            "Ceci remplacera tes favoris, profils, règles de pause, mots-clés et réglages par " +
                "ceux du fichier : 7 favoris, 3 profils, 1 règle de pause, 4 mots-clés.",
            substring = true
        ).assertExists()
        compose.onNodeWithText("2 apps absentes de ce téléphone seront ignorées.", substring = true)
            .assertExists()
        compose.onNodeWithText("Annuler").performClick()
        compose.onNodeWithText("Remplacer").performClick()

        assertEquals(listOf("cancel", "confirm"), events)
    }

    @Test
    fun `import result counts the skipped apps`() {
        show(BackupStatus.Imported(missingApps = 1))

        compose.onNodeWithText(
            "Import terminé. 1 app absente de ce téléphone a été ignorée."
        ).assertExists()
    }

    @Test
    fun `refused file says nothing changed`() {
        show(BackupStatus.UnsupportedVersion(2))

        compose.onNodeWithText(
            "Sauvegarde faite par une version plus récente d'Evenstar (format 2) : rien n'a été modifié."
        ).assertExists()
    }
}
