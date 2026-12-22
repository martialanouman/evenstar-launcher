package app.evenstar.launcher.ui.settings

import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import app.evenstar.domain.common.EvenstarRules
import app.evenstar.domain.search.keywords.Keyword
import app.evenstar.domain.settings.Accent
import app.evenstar.domain.settings.Hue
import app.evenstar.domain.settings.Settings
import app.evenstar.domain.settings.ThemeMode
import app.evenstar.domain.settings.WallpaperMode
import app.evenstar.domain.settings.tintAt
import app.evenstar.launcher.R
import app.evenstar.launcher.ui.BottomSheet
import app.evenstar.launcher.ui.theme.EvenstarDimens
import app.evenstar.launcher.ui.theme.EvenstarIcons
import app.evenstar.launcher.ui.theme.accentColor
import app.evenstar.launcher.ui.wallpaper.wallpaperColors
import java.time.LocalTime

data class SettingsActions(
    val onDismiss: () -> Unit,
    val onTheme: (ThemeMode) -> Unit,
    val onAccent: (Accent) -> Unit,
    val onWallpaper: (WallpaperMode) -> Unit,
    val onTextScale: (Float) -> Unit,
    val onDockEnabled: (Boolean) -> Unit,
    val onOpenWellbeing: () -> Unit,
    val onManageFavorites: () -> Unit,
    val onHistoryEnabled: (Boolean) -> Unit = {},
    /** false si la saisie est invalide. */
    val onAddKeyword: (
        keyword: String,
        template: String,
        label: String
    ) -> Boolean = { _, _, _ -> false },
    val onDeleteKeyword: (String) -> Unit = {}
)

/** Réglages en feuille sur l'accueil (prototype). [dark] : thème affiché, pour les aperçus. */
@Composable
fun BoxScope.SettingsSheet(
    settings: Settings,
    dark: Boolean,
    time: LocalTime,
    actions: SettingsActions,
    keywords: List<Keyword> = emptyList()
) {
    val window = LocalWindowInfo.current.containerSize.height
    val maxHeight =
        with(LocalDensity.current) { window.toDp() } * EvenstarDimens.SETTINGS_MAX_HEIGHT
    BottomSheet(
        label = stringResource(R.string.settings),
        closeLabel = stringResource(R.string.close_settings),
        onDismiss = actions.onDismiss,
        top = EvenstarDimens.SettingsTop,
        bottom = EvenstarDimens.SettingsBottom,
        modifier = Modifier.heightIn(max = maxHeight).verticalScroll(rememberScrollState())
    ) {
        Header(actions.onDismiss)
        Caption(R.string.theme, top = EvenstarDimens.CaptionTopFirst)
        Row(horizontalArrangement = Arrangement.spacedBy(EvenstarDimens.SegmentGap)) {
            THEMES.forEach { (mode, label) ->
                Segment(settings.theme == mode, stringResource(label), { actions.onTheme(mode) }) {
                    Text(
                        stringResource(label),
                        color = MaterialTheme.colorScheme.onBackground,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
        Caption(R.string.home_section)
        SwitchRow(
            stringResource(R.string.dock),
            stringResource(R.string.dock_summary),
            settings.dockEnabled,
            actions.onDockEnabled
        )
        Caption(R.string.accent_color)
        Row(horizontalArrangement = Arrangement.spacedBy(EvenstarDimens.AccentGap)) {
            ACCENTS.forEach { (accent, label) ->
                AccentSwatch(
                    accentColor(accent, dark),
                    settings.accent == accent,
                    stringResource(label)
                ) {
                    actions.onAccent(accent)
                }
            }
        }
        Caption(R.string.wallpaper)
        Row(
            Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(EvenstarDimens.WallpaperGap)
        ) {
            WALLPAPERS.forEach { (mode, label) ->
                WallpaperTile(
                    mode,
                    dark,
                    tintAt(time),
                    settings.wallpaper == mode,
                    stringResource(label)
                ) {
                    actions.onWallpaper(mode)
                }
            }
        }
        Caption(R.string.text_size)
        Row(horizontalArrangement = Arrangement.spacedBy(EvenstarDimens.SegmentGap)) {
            EvenstarRules.TEXT_SCALES.zip(TEXT_SIZES).forEach { (scale, size) ->
                Segment(
                    settings.textScale == scale,
                    stringResource(size.first),
                    { actions.onTextScale(scale) }
                ) {
                    Text(
                        TEXT_SAMPLE,
                        color = MaterialTheme.colorScheme.onBackground,
                        fontSize = size.second,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
        Caption(R.string.search_section)
        SwitchRow(
            stringResource(R.string.search_history),
            stringResource(R.string.search_history_summary),
            settings.historyEnabled,
            actions.onHistoryEnabled
        )
        KeywordsEditor(keywords, actions.onAddKeyword, actions.onDeleteKeyword)
        LinkRow(
            stringResource(R.string.digital_wellbeing),
            stringResource(R.string.digital_wellbeing_summary),
            actions.onOpenWellbeing
        )
        OutlinedButton(
            onClick = actions.onManageFavorites,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = EvenstarDimens.CaptionTop)
                .height(EvenstarDimens.WideButton),
            border = BorderStroke(EvenstarDimens.DashedBorder, lineColor())
        ) {
            Text(
                stringResource(R.string.manage_favorites),
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = EvenstarDimens.SettingsButtonSize,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun Header(onClose: () -> Unit) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            stringResource(R.string.settings),
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = EvenstarDimens.SheetTitleSize,
            fontWeight = FontWeight.SemiBold
        )
        TextButton(onClick = onClose) {
            Text(
                stringResource(R.string.close),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = EvenstarDimens.SettingsButtonSize
            )
        }
    }
}

@Composable
private fun Caption(@StringRes text: Int, top: Dp = EvenstarDimens.CaptionTop) {
    Text(
        stringResource(text),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        fontSize = EvenstarDimens.CaptionSize,
        modifier = Modifier.padding(top = top, bottom = EvenstarDimens.SettingsCaptionBottom)
    )
}

@Composable
private fun lineColor() =
    MaterialTheme.colorScheme.onBackground.copy(alpha = EvenstarDimens.LINE_ALPHA)

@Composable
private fun selectionBorder(selected: Boolean) = if (selected) {
    BorderStroke(EvenstarDimens.SelectedBorder, MaterialTheme.colorScheme.primary)
} else {
    BorderStroke(EvenstarDimens.DashedBorder, lineColor())
}

@Composable
private fun RowScope.Segment(
    selected: Boolean,
    label: String,
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(EvenstarDimens.SegmentHeight / 2)
    Box(
        Modifier
            .weight(1f)
            .height(EvenstarDimens.SegmentHeight)
            .border(selectionBorder(selected), shape)
            .background(if (selected) colors.surfaceVariant else Color.Transparent, shape)
            .selectable(selected, role = Role.RadioButton, onClick = onClick)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

@Composable
private fun SwitchRow(
    label: String,
    summary: String,
    checked: Boolean,
    onChange: (Boolean) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = EvenstarDimens.SettingsRow)
            .toggleable(checked, role = Role.Switch, onValueChange = onChange),
        horizontalArrangement = Arrangement.spacedBy(EvenstarDimens.SettingsRowGap),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                label,
                color = colors.onBackground,
                fontSize = EvenstarDimens.SheetRowSize,
                fontWeight = FontWeight.Medium
            )
            Text(summary, color = colors.onSurfaceVariant, fontSize = EvenstarDimens.CaptionSize)
        }
        Switch(
            checked = checked,
            onCheckedChange = null,
            colors = SwitchDefaults.colors(
                checkedTrackColor = colors.primary,
                checkedThumbColor = colors.surfaceContainerHigh,
                uncheckedTrackColor = colors.surfaceVariant,
                uncheckedThumbColor = colors.onSurfaceVariant,
                uncheckedBorderColor = lineColor()
            )
        )
    }
}

@Composable
private fun AccentSwatch(color: Color, selected: Boolean, label: String, onClick: () -> Unit) {
    Box(
        Modifier
            .size(EvenstarDimens.TouchTarget)
            .border(
                EvenstarDimens.AccentBorder,
                if (selected) MaterialTheme.colorScheme.onBackground else Color.Transparent,
                CircleShape
            )
            .background(color, CircleShape)
            .selectable(selected, role = Role.RadioButton, onClick = onClick)
            .semantics { contentDescription = label }
    )
}

@Composable
private fun WallpaperTile(
    mode: WallpaperMode,
    dark: Boolean,
    hue: Hue,
    selected: Boolean,
    label: String,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(EvenstarDimens.WallpaperCorner)
    val description = stringResource(R.string.wallpaper_choice, label)
    // Fond Android : la vignette reste vide, le vrai fond transparaît derrière la feuille.
    val fill = wallpaperColors(mode, dark, hue)?.let { Brush.verticalGradient(it) }
        ?: SolidColor(MaterialTheme.colorScheme.surfaceVariant)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(EvenstarDimens.WallpaperLabelGap)
    ) {
        Box(
            Modifier
                .width(EvenstarDimens.WallpaperWidth)
                .height(EvenstarDimens.WallpaperHeight)
                .border(selectionBorder(selected), shape)
                .background(fill, shape)
                .selectable(selected, role = Role.RadioButton, onClick = onClick)
                .semantics { contentDescription = description }
        )
        Text(
            label,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = EvenstarDimens.TileLabelSize
        )
    }
}

@Composable
private fun LinkRow(label: String, summary: String, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Spacer(Modifier.height(EvenstarDimens.CaptionTop))
    Box(Modifier.fillMaxWidth().height(EvenstarDimens.SheetDivider).background(lineColor()))
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = EvenstarDimens.SettingsLinkRow)
            .clickable(role = Role.Button, onClick = onClick),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                label,
                color = colors.onBackground,
                fontSize = EvenstarDimens.SheetRowSize,
                fontWeight = FontWeight.Medium
            )
            Text(summary, color = colors.onSurfaceVariant, fontSize = EvenstarDimens.CaptionSize)
        }
        // Chevron vers la droite : celui du haut, tourné.
        Icon(
            EvenstarIcons.ChevronUp,
            null,
            Modifier.size(EvenstarDimens.ChevronIcon).rotate(RIGHT_ANGLE),
            tint = colors.onBackground
        )
    }
}

private const val RIGHT_ANGLE = 90f
private const val TEXT_SAMPLE = "A"
private val THEMES = listOf(
    ThemeMode.SYSTEM to R.string.theme_system,
    ThemeMode.DARK to R.string.theme_dark,
    ThemeMode.LIGHT to R.string.theme_light
)
private val ACCENTS = listOf(
    Accent.AMBER to R.string.accent_amber,
    Accent.MINT to R.string.accent_mint,
    Accent.CORAL to R.string.accent_coral,
    Accent.SKY to R.string.accent_sky
)
private val WALLPAPERS = listOf(
    WallpaperMode.SYSTEM to R.string.wallpaper_system,
    WallpaperMode.LIVING to R.string.wallpaper_living,
    WallpaperMode.PLAIN to R.string.wallpaper_plain,
    WallpaperMode.GRADIENT to R.string.wallpaper_gradient,
    WallpaperMode.TINTED to R.string.wallpaper_tinted
)
private val TEXT_SIZES: List<Pair<Int, TextUnit>> = listOf(
    R.string.text_small to EvenstarDimens.TextSampleSmall,
    R.string.text_medium to EvenstarDimens.TextSampleMedium,
    R.string.text_large to EvenstarDimens.TextSampleLarge
)
