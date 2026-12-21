package app.evenstar.launcher.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Dark = darkColorScheme(
    onBackground = Color(0xFFF2F2F0),
    onSurfaceVariant = Color(0xFFA0A3AB),
    primary = Color(0xFFF0B94F)
)

private val Light = lightColorScheme(
    onBackground = Color(0xFF16171A),
    onSurfaceVariant = Color(0xFF575A63),
    primary = Color(0xFF8A5A00)
)

@Composable
fun EvenstarTheme(dark: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (dark) Dark else Light, content = content)
}
