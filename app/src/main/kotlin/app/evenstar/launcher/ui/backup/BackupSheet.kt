package app.evenstar.launcher.ui.backup

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import app.evenstar.domain.backup.ImportPlan
import app.evenstar.launcher.R
import app.evenstar.launcher.ui.BottomSheet
import app.evenstar.launcher.ui.settings.Header
import app.evenstar.launcher.ui.settings.lineColor
import app.evenstar.launcher.ui.theme.EvenstarDimens

data class BackupActions(
    val suggestedName: () -> String,
    val onExport: (uri: String) -> Unit,
    val onImportFile: (uri: String) -> Unit,
    val onConfirmImport: () -> Unit,
    val onCancelImport: () -> Unit,
    val onDismiss: () -> Unit
)

/** Export et import dans un fichier choisi avec le sélecteur d'Android. */
@Composable
fun BoxScope.BackupSheet(status: BackupStatus, actions: BackupActions) {
    val create = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument(JSON)
    ) { uri -> uri?.let { actions.onExport(it.toString()) } }
    val open = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let { actions.onImportFile(it.toString()) }
    }
    BottomSheet(
        label = stringResource(R.string.backup),
        closeLabel = stringResource(R.string.close),
        onDismiss = actions.onDismiss,
        top = EvenstarDimens.SettingsTop,
        bottom = EvenstarDimens.SettingsBottom
    ) {
        Header(stringResource(R.string.backup), actions.onDismiss)
        Text(
            stringResource(R.string.backup_explanation),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = EvenstarDimens.CaptionSize,
            modifier = Modifier.padding(top = EvenstarDimens.CaptionTopFirst)
        )
        WideButton(R.string.backup_export) { create.launch(actions.suggestedName()) }
        // Certains gestionnaires de fichiers ne reconnaissent pas le type JSON.
        WideButton(R.string.backup_import) { open.launch(arrayOf(JSON, OCTET_STREAM)) }
        message(status)?.let {
            Text(
                it,
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = EvenstarDimens.SheetRowSize,
                modifier = Modifier
                    .padding(top = EvenstarDimens.CaptionTop)
                    .semantics { liveRegion = LiveRegionMode.Polite }
            )
        }
    }
    (status as? BackupStatus.Preview)?.let {
        ImportPreview(it.plan, actions.onConfirmImport, actions.onCancelImport)
    }
}

@Composable
private fun WideButton(label: Int, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = EvenstarDimens.CaptionTop)
            .height(EvenstarDimens.WideButton),
        border = BorderStroke(EvenstarDimens.DashedBorder, lineColor())
    ) {
        Text(
            stringResource(label),
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = EvenstarDimens.SettingsButtonSize,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun message(status: BackupStatus): String? = when (status) {
    BackupStatus.Idle, is BackupStatus.Preview -> null
    BackupStatus.Exported -> stringResource(R.string.backup_exported)
    BackupStatus.ExportFailed -> stringResource(R.string.backup_export_failed)
    is BackupStatus.Imported -> if (status.missingApps == 0) {
        stringResource(R.string.backup_imported)
    } else {
        stringResource(R.string.backup_imported) + " " +
            pluralStringResource(
                R.plurals.backup_missing_done,
                status.missingApps,
                status.missingApps
            )
    }
    BackupStatus.Corrupt -> stringResource(R.string.backup_corrupt)
    is BackupStatus.UnsupportedVersion -> stringResource(
        R.string.backup_unsupported,
        status.version
    )
    BackupStatus.ImportFailed -> stringResource(R.string.backup_import_failed)
}

/** « Ceci remplacera… : 7 favoris, 3 profils… » avant d'écrire quoi que ce soit. */
@Composable
private fun ImportPreview(plan: ImportPlan, onConfirm: () -> Unit, onCancel: () -> Unit) {
    val counts = with(plan.replaces) {
        listOf(
            pluralStringResource(R.plurals.backup_favorites, favorites, favorites),
            pluralStringResource(R.plurals.backup_profiles, profiles, profiles),
            pluralStringResource(R.plurals.backup_pause_rules, pauseRules, pauseRules),
            pluralStringResource(R.plurals.backup_keywords, keywords, keywords)
        ).joinToString(", ")
    }
    val missing = plan.missingApps.takeIf { it > 0 }?.let {
        "\n\n" + pluralStringResource(R.plurals.backup_missing_preview, it, it)
    }.orEmpty()
    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text(stringResource(R.string.backup_preview_title)) },
        text = { Text(stringResource(R.string.backup_preview, counts) + missing) },
        confirmButton = {
            TextButton(onClick = onConfirm) { Text(stringResource(R.string.backup_replace)) }
        },
        dismissButton = { TextButton(onClick = onCancel) { Text(stringResource(R.string.cancel)) } }
    )
}

private const val JSON = "application/json"
private const val OCTET_STREAM = "application/octet-stream"
