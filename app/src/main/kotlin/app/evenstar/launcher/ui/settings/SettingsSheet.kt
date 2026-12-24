package app.evenstar.launcher.ui.settings

import android.Manifest
import android.app.NotificationManager
import android.content.ComponentName
import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.compose.animation.animateContentSize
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import app.evenstar.domain.common.AppKey
import app.evenstar.domain.common.EvenstarRules
import app.evenstar.domain.pause.PauseSchedule
import app.evenstar.domain.search.keywords.Keyword
import app.evenstar.domain.settings.Accent
import app.evenstar.domain.settings.Hue
import app.evenstar.domain.settings.Settings
import app.evenstar.domain.settings.ThemeMode
import app.evenstar.domain.settings.WallpaperMode
import app.evenstar.domain.settings.tintAt
import app.evenstar.launcher.R
import app.evenstar.launcher.adapter.notifications.EvenstarNotificationListener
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
    val onDeleteKeyword: (String) -> Unit = {},
    /** null : retour à la liste. */
    val onPage: (SettingsPage?) -> Unit = {},
    val onContactsOptIn: (Boolean) -> Unit = {},
    val onContactsExplained: () -> Unit = {},
    val onContactsPermission: (Boolean) -> Unit = {},
    val onOpenAppDetails: () -> Unit = {},
    val onSystemSettingsOptIn: (Boolean) -> Unit = {},
    val onPauseApp: (AppKey, Boolean) -> Unit = { _, _ -> },
    val onPauseDelay: (Int) -> Unit = {},
    val onPauseSchedule: (PauseSchedule) -> Unit = {},
    val onOpenAccessibility: () -> Unit = {},
    val onNotificationPreviews: (Boolean) -> Unit = {},
    val onOpenNotificationAccess: () -> Unit = {},
    val onOpenProfiles: () -> Unit = {},
    val onOpenBackup: () -> Unit = {},
    /** false : l'autorisation Android manque, la feuille la demande. */
    val onCalendarOptIn: (Boolean) -> Boolean = { true },
    val onCalendarPermission: (Boolean) -> Unit = {}
)

/**
 * Réglages en feuille sur l'accueil : la liste des pages, ou la page [page] ouverte dans la même
 * feuille. Le retour arrière revient d'une page à la liste. [dark] : thème affiché, pour les aperçus.
 */
@Composable
fun BoxScope.SettingsSheet(
    settings: Settings,
    dark: Boolean,
    time: LocalTime,
    actions: SettingsActions,
    keywords: List<Keyword> = emptyList(),
    page: SettingsPage? = null,
    contactsAccess: ContactsAccess = ContactsAccess.NONE,
    pause: PauseSettingsState = PauseSettingsState(),
    profileName: String? = null,
    calendarDenied: Boolean = false
) {
    val window = LocalWindowInfo.current.containerSize.height
    val maxHeight =
        with(LocalDensity.current) { window.toDp() } * EvenstarDimens.SETTINGS_MAX_HEIGHT
    // Chaque page repart en haut.
    val scroll = key(page) { rememberScrollState() }
    BottomSheet(
        label = stringResource(R.string.settings),
        closeLabel = stringResource(R.string.close_settings),
        onDismiss = actions.onDismiss,
        top = EvenstarDimens.SettingsTop,
        bottom = EvenstarDimens.SettingsBottom,
        modifier = Modifier.animateContentSize().heightIn(max = maxHeight).verticalScroll(scroll)
    ) {
        if (page == null) {
            Header(stringResource(R.string.settings), actions.onDismiss)
            PageList(pauseSummary(settings, pause), profilesSummary(settings, profileName), actions)
        } else {
            BackHandler { actions.onPage(null) }
            Header(
                stringResource(PAGE_TITLES.getValue(page)),
                actions.onDismiss,
                onBack = { actions.onPage(null) }
            )
            when (page) {
                SettingsPage.APPEARANCE -> AppearancePage(settings, dark, time, actions)
                SettingsPage.HOME -> HomePage(settings, calendarDenied, actions)
                SettingsPage.SEARCH -> SearchPage(settings, keywords, contactsAccess, actions)
                SettingsPage.PAUSE -> PauseSettingsPage(settings, pause, actions)
            }
        }
    }
}

@Composable
private fun PageList(pauseSummary: String, profilesSummary: String, actions: SettingsActions) {
    PAGES.forEachIndexed { index, (page, label, summary) ->
        LinkRow(
            stringResource(label),
            if (page == SettingsPage.PAUSE) pauseSummary else stringResource(summary),
            { actions.onPage(page) },
            divider = index > 0
        )
    }
    LinkRow(stringResource(R.string.profiles), profilesSummary, actions.onOpenProfiles)
    LinkRow(
        stringResource(R.string.backup),
        stringResource(R.string.backup_summary),
        actions.onOpenBackup
    )
    LinkRow(
        stringResource(R.string.digital_wellbeing),
        stringResource(R.string.digital_wellbeing_summary),
        actions.onOpenWellbeing,
        icon = EvenstarIcons.ExternalLink
    )
}

/** « Soir · automatique » ou « Soir · choisi à la main ». */
@Composable
private fun profilesSummary(settings: Settings, profileName: String?): String {
    val name = profileName ?: return stringResource(R.string.profiles_summary)
    val mode = if (settings.profilesAutomatic) {
        R.string.profiles_summary_automatic
    } else {
        R.string.profiles_summary_manual
    }
    return stringResource(mode, name)
}

@Composable
private fun AppearancePage(
    settings: Settings,
    dark: Boolean,
    time: LocalTime,
    actions: SettingsActions
) {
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
}

@Composable
private fun HomePage(settings: Settings, calendarDenied: Boolean, actions: SettingsActions) {
    SwitchRow(
        stringResource(R.string.dock),
        stringResource(R.string.dock_summary),
        settings.dockEnabled,
        actions.onDockEnabled
    )
    val request = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
        actions.onCalendarPermission
    )
    SwitchRow(
        stringResource(R.string.agenda),
        stringResource(R.string.agenda_summary),
        settings.calendarOptIn
    ) {
        if (!actions.onCalendarOptIn(it)) request.launch(Manifest.permission.READ_CALENDAR)
    }
    if (calendarDenied) {
        LinkRow(
            stringResource(R.string.calendar_denied),
            stringResource(R.string.calendar_denied_summary),
            actions.onOpenAppDetails,
            divider = false,
            icon = EvenstarIcons.ExternalLink
        )
    }
    NotificationPreviews(settings.notificationPreviews, actions)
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

@Composable
private fun SearchPage(
    settings: Settings,
    keywords: List<Keyword>,
    contactsAccess: ContactsAccess,
    actions: SettingsActions
) {
    SwitchRow(
        stringResource(R.string.search_history),
        stringResource(R.string.search_history_summary),
        settings.historyEnabled,
        actions.onHistoryEnabled
    )
    Caption(R.string.search_sources)
    SwitchRow(
        stringResource(R.string.search_contacts),
        stringResource(R.string.search_contacts_summary),
        settings.contactsOptIn,
        actions.onContactsOptIn
    )
    if (contactsAccess == ContactsAccess.DENIED) {
        LinkRow(
            stringResource(R.string.contacts_denied),
            stringResource(R.string.contacts_denied_summary),
            actions.onOpenAppDetails,
            divider = false,
            icon = EvenstarIcons.ExternalLink
        )
    }
    // Hors de l'explication : la réponse d'Android arrive après sa fermeture.
    val request = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
        actions.onContactsPermission
    )
    if (contactsAccess == ContactsAccess.EXPLAIN) {
        ContactsExplanation(actions.onContactsExplained) {
            actions.onContactsExplained()
            request.launch(Manifest.permission.READ_CONTACTS)
        }
    }
    SwitchRow(
        stringResource(R.string.search_system_settings),
        stringResource(R.string.search_system_settings_summary),
        settings.systemSettingsOptIn,
        actions.onSystemSettingsOptIn
    )
    Caption(R.string.keywords_section)
    Text(
        stringResource(R.string.keywords_summary),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        fontSize = EvenstarDimens.CaptionSize,
        modifier = Modifier.padding(bottom = EvenstarDimens.SettingsCaptionBottom)
    )
    KeywordsEditor(keywords, actions.onAddKeyword, actions.onDeleteKeyword)
}

/** Explication avant la demande Android : « Continuer » ouvre la demande. */
@Composable
private fun ContactsExplanation(onCancel: () -> Unit, onContinue: () -> Unit) {
    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text(stringResource(R.string.contacts_explanation_title)) },
        text = { Text(stringResource(R.string.contacts_explanation)) },
        confirmButton = {
            TextButton(onClick = onContinue) {
                Text(stringResource(R.string.contacts_explanation_continue))
            }
        },
        dismissButton = {
            TextButton(onClick = onCancel) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}

@Composable
internal fun Header(
    title: String,
    onClose: () -> Unit,
    onBack: (() -> Unit)? = null,
    backLabel: String = stringResource(R.string.back_to_settings)
) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        // Avec un retour, la flèche et le titre glissent vers le bord : la flèche s'aligne sur le
        // texte de la feuille.
        val inset = if (onBack != null) EvenstarDimens.HeaderBackInset else 0.dp
        Row(
            Modifier.weight(1f).offset(x = -inset),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (onBack != null) {
                IconButton(onClick = onBack) {
                    Icon(
                        EvenstarIcons.ChevronLeft,
                        backLabel,
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
            }
            Text(
                title,
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = EvenstarDimens.SheetTitleSize,
                fontWeight = FontWeight.SemiBold
            )
        }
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
internal fun Caption(@StringRes text: Int, top: Dp = EvenstarDimens.CaptionTop) {
    Text(
        stringResource(text),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        fontSize = EvenstarDimens.CaptionSize,
        modifier = Modifier.padding(top = top, bottom = EvenstarDimens.SettingsCaptionBottom)
    )
}

@Composable
internal fun lineColor() =
    MaterialTheme.colorScheme.onBackground.copy(alpha = EvenstarDimens.LINE_ALPHA)

@Composable
private fun selectionBorder(selected: Boolean) = if (selected) {
    BorderStroke(EvenstarDimens.SelectedBorder, MaterialTheme.colorScheme.primary)
} else {
    BorderStroke(EvenstarDimens.DashedBorder, lineColor())
}

@Composable
internal fun RowScope.Segment(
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
internal fun SwitchRow(
    label: String,
    summary: String?,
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
            if (summary != null) {
                Text(
                    summary,
                    color = colors.onSurfaceVariant,
                    fontSize = EvenstarDimens.CaptionSize
                )
            }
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
internal fun LinkRow(
    label: String,
    summary: String,
    onClick: () -> Unit,
    divider: Boolean = true,
    icon: ImageVector? = null
) {
    val colors = MaterialTheme.colorScheme
    if (divider) {
        Box(Modifier.fillMaxWidth().height(EvenstarDimens.SheetDivider).background(lineColor()))
    }
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = EvenstarDimens.SettingsLinkRow)
            .clickable(role = Role.Button, onClick = onClick),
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
        if (icon != null) {
            Icon(
                icon,
                null,
                Modifier.size(EvenstarDimens.ChevronIcon),
                tint = colors.onSurfaceVariant
            )
        } else {
            // Chevron vers la droite : celui du haut, tourné.
            Icon(
                EvenstarIcons.ChevronUp,
                null,
                Modifier.size(EvenstarDimens.ChevronIcon).rotate(RIGHT_ANGLE),
                tint = colors.onSurfaceVariant
            )
        }
    }
}

private const val RIGHT_ANGLE = 90f
private const val TEXT_SAMPLE = "A"
private val PAGES = listOf(
    Triple(SettingsPage.APPEARANCE, R.string.appearance, R.string.appearance_summary),
    Triple(SettingsPage.HOME, R.string.home_section, R.string.home_summary),
    Triple(SettingsPage.SEARCH, R.string.search_section, R.string.search_summary),
    // Résumé calculé : apps sous pause et délai.
    Triple(SettingsPage.PAUSE, R.string.pause_section, R.string.pause_summary_none)
)
private val PAGE_TITLES = PAGES.associate { (page, label) -> page to label }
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

/** L'accès se donne dans les réglages d'Android ; il peut y être retiré, ou coupé par One UI. */
@Composable
private fun NotificationPreviews(enabled: Boolean, actions: SettingsActions) {
    val context = LocalContext.current
    var granted by remember { mutableStateOf(notificationAccessGranted(context)) }
    LifecycleResumeEffect(Unit) {
        granted = notificationAccessGranted(context)
        onPauseOrDispose {}
    }
    SwitchRow(
        stringResource(R.string.notification_previews),
        stringResource(R.string.notification_previews_summary),
        enabled
    ) {
        actions.onNotificationPreviews(it)
        if (it && !granted) actions.onOpenNotificationAccess()
    }
    if (enabled && !granted) {
        LinkRow(
            stringResource(R.string.notification_access_off),
            stringResource(R.string.notification_access_off_summary),
            actions.onOpenNotificationAccess,
            divider = false,
            icon = EvenstarIcons.ExternalLink
        )
    }
}

private fun notificationAccessGranted(context: Context) =
    context.getSystemService(NotificationManager::class.java).isNotificationListenerAccessGranted(
        ComponentName(context, EvenstarNotificationListener::class.java)
    )
