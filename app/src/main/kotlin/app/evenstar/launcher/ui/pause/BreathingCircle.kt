package app.evenstar.launcher.ui.pause

import android.provider.Settings
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import app.evenstar.domain.common.EvenstarRules
import app.evenstar.launcher.ui.theme.EvenstarDimens

/** Cercle qui grandit 4 s puis rétrécit 4 s ; fixe si les animations sont coupées dans Android. */
@Composable
fun BreathingCircle(modifier: Modifier = Modifier) {
    val resolver = LocalContext.current.contentResolver
    val animated = remember {
        Settings.Global.getFloat(resolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) != 0f
    }
    val scale = if (animated) {
        val breath by rememberInfiniteTransition(label = "breath").animateFloat(
            initialValue = EvenstarDimens.BREATH_MIN_SCALE,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                tween(EvenstarRules.BREATH_IN.toMillis().toInt()),
                RepeatMode.Reverse
            ),
            label = "scale"
        )
        breath
    } else {
        1f
    }
    val colors = MaterialTheme.colorScheme
    Box(
        modifier
            .size(EvenstarDimens.BreathCircle)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .border(EvenstarDimens.BreathBorder, colors.primary, CircleShape)
            .background(colors.surfaceVariant, CircleShape)
    )
}
