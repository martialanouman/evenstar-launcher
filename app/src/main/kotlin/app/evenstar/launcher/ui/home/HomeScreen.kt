package app.evenstar.launcher.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import app.evenstar.launcher.R
import app.evenstar.launcher.ui.theme.EvenstarDimens
import app.evenstar.launcher.ui.theme.EvenstarIcons
import app.evenstar.launcher.ui.theme.contrastColor
import java.time.LocalTime

@Composable
fun HomeScreen(
    state: HomeUiState,
    onOpenDrawer: () -> Unit,
    modifier: Modifier = Modifier,
    // Debug seulement : appui long sur l'heure → menu développeur.
    onSimulateCrash: (() -> Unit)? = null
) {
    val contrast = contrastColor()
    BoxWithConstraints(modifier.fillMaxSize().swipeUp(onOpenDrawer)) {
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
        Box(
            Modifier.safeDrawingPadding().padding(
                start = EvenstarDimens.ScreenHorizontal,
                end = EvenstarDimens.ScreenHorizontal,
                top = if (compact) EvenstarDimens.ScreenTopCompact else EvenstarDimens.ScreenTop
            )
        ) {
            var devMenu by remember { mutableStateOf(false) }
            Clock(
                time = state.time,
                compact = compact,
                shadowColor = contrast,
                modifier = if (onSimulateCrash == null) {
                    Modifier
                } else {
                    Modifier.pointerInput(Unit) {
                        detectTapGestures(onLongPress = { devMenu = true })
                    }
                }
            )
            if (onSimulateCrash != null) {
                DropdownMenu(expanded = devMenu, onDismissRequest = { devMenu = false }) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.simulate_crash)) },
                        onClick = onSimulateCrash
                    )
                }
            }
        }
        AllAppsButton(
            onOpenDrawer,
            Modifier.align(Alignment.BottomCenter).safeDrawingPadding()
        )
    }
}

private fun Modifier.swipeUp(onSwipe: () -> Unit) = pointerInput(onSwipe) {
    var drag = 0f
    detectVerticalDragGestures(
        onDragStart = { drag = 0f },
        onDragEnd = { if (drag < -EvenstarDimens.DrawerSwipeThreshold.toPx()) onSwipe() }
    ) { _, delta -> drag += delta }
}

@Composable
private fun AllAppsButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    TextButton(onClick = onClick, modifier = modifier.heightIn(min = EvenstarDimens.TouchTarget)) {
        Icon(EvenstarIcons.ChevronUp, null, Modifier.size(EvenstarDimens.AllAppsIcon), tint = muted)
        Spacer(Modifier.width(EvenstarDimens.AllAppsGap))
        Text(
            stringResource(R.string.all_apps),
            color = muted,
            fontSize = EvenstarDimens.AllAppsSize,
            fontWeight = FontWeight.Normal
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
