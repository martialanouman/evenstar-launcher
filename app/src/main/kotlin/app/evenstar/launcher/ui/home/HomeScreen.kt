package app.evenstar.launcher.ui.home

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import app.evenstar.launcher.ui.theme.EvenstarDimens
import java.time.LocalTime

@Composable
fun HomeScreen(state: HomeUiState, modifier: Modifier = Modifier) {
    BoxWithConstraints(modifier.fillMaxSize().safeDrawingPadding()) {
        val compact = maxHeight < EvenstarDimens.CompactHeight
        Clock(
            time = state.time,
            compact = compact,
            modifier = Modifier.padding(
                start = EvenstarDimens.ScreenHorizontal,
                end = EvenstarDimens.ScreenHorizontal,
                top = if (compact) EvenstarDimens.ScreenTopCompact else EvenstarDimens.ScreenTop
            )
        )
    }
}

@Composable
private fun Clock(time: LocalTime, compact: Boolean, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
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
            letterSpacing = EvenstarDimens.ClockLetterSpacing
        )
    )
}
