package app.evenstar.launcher.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import app.evenstar.launcher.ui.theme.EvenstarDimens
import java.time.LocalTime

@Composable
fun HomeScreen(state: HomeUiState, modifier: Modifier = Modifier) {
    // Couleur opposée au texte : Android ne donne qu'une teinte moyenne du fond d'écran,
    // le voile et l'ombre gardent l'heure lisible sur une zone du fond qui contredit cette moyenne.
    val contrast = if (MaterialTheme.colorScheme.onBackground.luminance() >
        0.5f
    ) {
        Color.Black
    } else {
        Color.White
    }
    BoxWithConstraints(modifier.fillMaxSize()) {
        val compact = maxHeight < EvenstarDimens.CompactHeight
        Box(
            Modifier
                .fillMaxWidth()
                .height(EvenstarDimens.TopScrimHeight)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            contrast.copy(alpha = EvenstarDimens.TOP_SCRIM_ALPHA),
                            Color.Transparent
                        )
                    )
                )
        )
        Clock(
            time = state.time,
            compact = compact,
            shadowColor = contrast,
            modifier = Modifier.safeDrawingPadding().padding(
                start = EvenstarDimens.ScreenHorizontal,
                end = EvenstarDimens.ScreenHorizontal,
                top = if (compact) EvenstarDimens.ScreenTopCompact else EvenstarDimens.ScreenTop
            )
        )
    }
}

@Composable
private fun Clock(
    time: LocalTime,
    compact: Boolean,
    shadowColor: Color,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val shadowBlur = with(LocalDensity.current) { EvenstarDimens.TextShadowBlur.toPx() }
    Text(
        text = buildAnnotatedString {
            append("%02d".format(time.hour))
            withStyle(SpanStyle(color = colors.primary)) { append(":") }
            append("%02d".format(time.minute))
        },
        modifier = modifier,
        style = TextStyle(
            color = colors.onBackground,
            fontSize = if (compact) EvenstarDimens.ClockSizeCompact else EvenstarDimens.ClockSize,
            fontWeight = FontWeight.Light,
            letterSpacing = EvenstarDimens.ClockLetterSpacing,
            shadow = Shadow(
                shadowColor.copy(alpha = EvenstarDimens.TEXT_SHADOW_ALPHA),
                blurRadius = shadowBlur
            )
        )
    )
}
