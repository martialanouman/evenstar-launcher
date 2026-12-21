package app.evenstar.launcher.ui

import kotlinx.coroutines.flow.SharingStarted

private const val STOP_TIMEOUT_MS = 5_000L

/** Garde le flux actif pendant une rotation d'écran, l'arrête quand l'écran n'est plus visible. */
val WhileUiSubscribed: SharingStarted = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS)
