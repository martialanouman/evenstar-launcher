package app.evenstar.launcher.ui.backup

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.evenstar.domain.backup.ApplyImport
import app.evenstar.domain.backup.ExportBackup
import app.evenstar.domain.backup.ImportPlan
import app.evenstar.domain.backup.PlanImport
import app.evenstar.domain.backup.PlanResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Où en est la feuille : aperçu à confirmer, ou message après coup. */
sealed interface BackupStatus {
    data object Idle : BackupStatus

    data class Preview(val plan: ImportPlan) : BackupStatus

    data object Exported : BackupStatus

    data object ExportFailed : BackupStatus

    data class Imported(val missingApps: Int) : BackupStatus

    data object Corrupt : BackupStatus

    data class UnsupportedVersion(val version: Int) : BackupStatus

    data object ImportFailed : BackupStatus
}

class BackupViewModel(
    private val export: ExportBackup,
    private val planImport: PlanImport,
    private val applyImport: ApplyImport
) : ViewModel() {
    private val _status = MutableStateFlow<BackupStatus>(BackupStatus.Idle)
    val status: StateFlow<BackupStatus> = _status.asStateFlow()

    fun suggestedName() = export.suggestedName()

    fun onExport(uri: String) {
        viewModelScope.launch {
            _status.value = runCatching { export(uri) }
                .fold({ BackupStatus.Exported }, { BackupStatus.ExportFailed })
        }
    }

    fun onImportFile(uri: String) {
        viewModelScope.launch {
            _status.value = when (val result = planImport(uri)) {
                is PlanResult.Ready -> BackupStatus.Preview(result.plan)
                is PlanResult.UnsupportedVersion -> BackupStatus.UnsupportedVersion(result.version)
                PlanResult.Corrupt -> BackupStatus.Corrupt
            }
        }
    }

    fun onConfirmImport() {
        val plan = (_status.value as? BackupStatus.Preview)?.plan ?: return
        viewModelScope.launch {
            _status.value = runCatching { applyImport(plan) }
                .fold({ BackupStatus.Imported(plan.missingApps) }, { BackupStatus.ImportFailed })
        }
    }

    /** Aperçu annulé ou feuille fermée. */
    fun onDismiss() {
        _status.value = BackupStatus.Idle
    }
}
