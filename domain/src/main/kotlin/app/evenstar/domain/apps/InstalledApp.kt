package app.evenstar.domain.apps

import app.evenstar.domain.common.AppKey

/** [isSystem] : préinstallée, Android refuse de la désinstaller. */
data class InstalledApp(val key: AppKey, val label: String, val isSystem: Boolean = false)
