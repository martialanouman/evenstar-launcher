package app.evenstar.launcher.ui.home

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import app.evenstar.domain.apps.InstalledApp
import app.evenstar.domain.common.AppKey
import app.evenstar.domain.common.EvenstarRules
import app.evenstar.domain.notifications.SummaryBadge
import app.evenstar.launcher.R
import app.evenstar.launcher.ui.theme.EvenstarDimens
import app.evenstar.launcher.ui.theme.EvenstarIcons
import app.evenstar.launcher.ui.theme.contrastColor
import java.time.LocalTime

/** Actions de l'accueil, regroupées pour garder `HomeScreen` lisible. */
data class HomeActions(
    val onOpenDrawer: () -> Unit,
    val onFavoriteClick: (AppKey) -> Unit,
    val onOpenSettings: () -> Unit,
    val onDoneEditing: () -> Unit,
    val onRemoveFavorite: (AppKey) -> Unit,
    /** Hauteur (dp) sous l'heure et échelle du texte. */
    val onFavoritesArea: (Float, Float) -> Unit,
    val onDockClick: (AppKey) -> Unit,
    val onLongPress: (InstalledApp) -> Unit,
    val onShowNotification: (AppKey) -> Unit = {},
    val onShowSummary: () -> Unit = {},
    val onShowProfiles: () -> Unit = {},
    val onDismissNotifications: (AppKey) -> Unit = {},
    // Debug seulement : appui long sur l'heure → menu développeur.
    val onSimulateCrash: (() -> Unit)? = null
)

@Composable
fun HomeScreen(
    state: HomeUiState,
    editing: Boolean,
    actions: HomeActions,
    modifier: Modifier = Modifier
) {
    if (editing) BackHandler(onBack = actions.onDoneEditing)
    val contrast = contrastColor()
    BoxWithConstraints(modifier.fillMaxSize().swipeUp(actions.onOpenDrawer)) {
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
        Column(
            Modifier.fillMaxSize().safeDrawingPadding().padding(
                start = EvenstarDimens.ScreenHorizontal,
                end = EvenstarDimens.ScreenHorizontal,
                top = if (compact) EvenstarDimens.ScreenTopCompact else EvenstarDimens.ScreenTop,
                bottom = EvenstarDimens.ScreenBottom
            )
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                ClockWithDevMenu(state.time, compact, contrast, actions.onSimulateCrash)
                if (editing) {
                    TextButton(onClick = actions.onDoneEditing) {
                        Text(
                            stringResource(R.string.done),
                            // Petit texte sur le fond d'écran : l'accent n'y atteint pas 4,5:1.
                            color = MaterialTheme.colorScheme.onBackground,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                } else {
                    IconButton(
                        onClick = actions.onOpenSettings,
                        modifier = Modifier.size(EvenstarDimens.MoreButtonSize)
                    ) {
                        Icon(
                            EvenstarIcons.More,
                            stringResource(R.string.settings),
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }
            }
            // Petit écran : l'heure réduite laisse la place aux favoris.
            if (!compact) state.nextEvent?.let { AgendaLine(it, contrast) }
            if (!editing) {
                state.profileName?.let { ProfileChip(it, actions.onShowProfiles) }
                state.summary?.let { SummaryChip(it, actions.onShowSummary) }
            }
            // Zone mesurée : favoris, « Toutes les apps » et dock. Les rangées fixes ont
            // les hauteurs d'EvenstarRules, que le domaine retire pour compter les favoris.
            BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
                val height = maxHeight.value
                val fontScale = LocalDensity.current.fontScale
                LaunchedEffect(height, fontScale) { actions.onFavoritesArea(height, fontScale) }
                Column(Modifier.align(Alignment.BottomStart)) {
                    FavoritesColumn(
                        state.favorites,
                        state.hiddenFavoriteCount,
                        editing,
                        onClick = actions.onFavoriteClick,
                        onLongPress = actions.onLongPress,
                        onRemove = actions.onRemoveFavorite,
                        previews = state.previews,
                        onShowNotification = actions.onShowNotification,
                        onDismissNotifications = actions.onDismissNotifications
                    )
                    AllAppsButton(
                        actions.onOpenDrawer,
                        Modifier
                            .height(EvenstarRules.ALL_APPS_ROW_HEIGHT_DP.dp)
                            .align(Alignment.CenterHorizontally)
                    )
                    state.dock?.let { Dock(it, actions.onDockClick, actions.onLongPress) }
                }
            }
        }
    }
}

/** « • Soir ▾ » sous l'heure : le profil de favoris en cours ; le toucher ouvre le choix. */
@Composable
private fun ProfileChip(name: String, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val description = stringResource(R.string.profile_chip, name)
    Row(
        Modifier
            .padding(top = EvenstarDimens.ProfileChipTop)
            .heightIn(min = EvenstarDimens.ChipHeight)
            .border(
                EvenstarDimens.DashedBorder,
                colors.onBackground.copy(alpha = EvenstarDimens.LINE_ALPHA),
                CircleShape
            )
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics(mergeDescendants = true) { contentDescription = description }
            .padding(horizontal = EvenstarDimens.ProfileChipStart),
        horizontalArrangement = Arrangement.spacedBy(EvenstarDimens.PreviewGap),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(EvenstarDimens.ProfileDot).background(colors.primary, CircleShape))
        Text(name, color = colors.onBackground, fontSize = EvenstarDimens.ToastTextSize)
        Icon(
            EvenstarIcons.ChevronUp,
            null,
            tint = colors.onSurfaceVariant,
            modifier = Modifier.size(EvenstarDimens.SummaryIcon).rotate(HALF_TURN)
        )
    }
}

private const val HALF_TURN = 180f

/** « Résumé de 18:00 · 3 non urgentes » sous l'heure ; le toucher déplie le résumé. */
@Composable
private fun SummaryChip(summary: SummaryBadge, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Row(
        Modifier
            .padding(top = EvenstarDimens.SummaryTop)
            .heightIn(min = EvenstarDimens.ChipHeight)
            .dashedPill(colors.onBackground.copy(alpha = EvenstarDimens.LINE_ALPHA))
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(start = EvenstarDimens.SummaryStart, end = EvenstarDimens.SummaryEnd),
        horizontalArrangement = Arrangement.spacedBy(EvenstarDimens.PreviewGap),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            EvenstarIcons.Bell,
            null,
            tint = colors.onBackground,
            modifier = Modifier.size(EvenstarDimens.SummaryIcon)
        )
        Text(
            pluralStringResource(
                R.plurals.summary_badge,
                summary.count,
                summary.time.toString(),
                summary.count
            ),
            color = colors.onBackground,
            fontSize = EvenstarDimens.ToastTextSize
        )
    }
}

@Composable
private fun ClockWithDevMenu(
    time: LocalTime,
    compact: Boolean,
    shadowColor: Color,
    onSimulateCrash: (() -> Unit)?
) {
    Box {
        var devMenu by remember { mutableStateOf(false) }
        Clock(
            time = time,
            compact = compact,
            shadowColor = shadowColor,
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

/** Contour en tirets de la pastille du résumé. */
private fun Modifier.dashedPill(line: Color) = drawBehind {
    val dash = EvenstarDimens.DashLength.toPx()
    drawRoundRect(
        line,
        cornerRadius = CornerRadius(size.height / 2),
        style = Stroke(
            EvenstarDimens.DashedBorder.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(dash, dash))
        )
    )
}
