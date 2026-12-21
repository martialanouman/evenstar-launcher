package app.evenstar.launcher.ui.home

import android.app.WallpaperColors
import android.app.WallpaperManager
import android.os.Handler
import android.os.Looper
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext

/** Vrai si le fond d'écran est assez clair pour du texte foncé ; suit les changements de fond. */
@Composable
fun wallpaperSupportsDarkText(): Boolean {
    val context = LocalContext.current
    val manager = remember(context) { context.getSystemService(WallpaperManager::class.java) }
    var supportsDarkText by remember(manager) {
        mutableStateOf(manager.getWallpaperColors(WallpaperManager.FLAG_SYSTEM).supportsDarkText())
    }
    DisposableEffect(manager) {
        val listener = WallpaperManager.OnColorsChangedListener { colors, which ->
            if (which and WallpaperManager.FLAG_SYSTEM !=
                0
            ) {
                supportsDarkText = colors.supportsDarkText()
            }
        }
        manager.addOnColorsChangedListener(listener, Handler(Looper.getMainLooper()))
        onDispose { manager.removeOnColorsChangedListener(listener) }
    }
    return supportsDarkText
}

fun WallpaperColors?.supportsDarkText(): Boolean =
    this != null && colorHints and WallpaperColors.HINT_SUPPORTS_DARK_TEXT != 0
