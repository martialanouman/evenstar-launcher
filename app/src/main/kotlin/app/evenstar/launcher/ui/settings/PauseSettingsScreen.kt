package app.evenstar.launcher.ui.settings

import android.Manifest
import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.provider.Settings.Secure
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.RequestPermission
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.compose.LifecycleResumeEffect
import app.evenstar.domain.apps.InstalledApp
import app.evenstar.domain.common.EvenstarRules
import app.evenstar.domain.pause.PauseSchedule
import app.evenstar.domain.settings.Settings
import app.evenstar.launcher.R
import app.evenstar.launcher.adapter.pause.PauseAccessibilityService
import app.evenstar.launcher.ui.theme.EvenstarDimens
import app.evenstar.launcher.ui.theme.EvenstarIcons

data class PauseAppChoice(val app: InstalledApp, val paused: Boolean)

data class PauseSettingsState(
    /** Toutes les apps, par ordre alphabétique. */
    val apps: List<PauseAppChoice> = emptyList(),
    val gaveUpThisWeek: Int = 0,
    val openedToday: Int = 0
)

/** « YouTube, Instagram · 5 s » sous la ligne de la liste des réglages. */
@Composable
internal fun pauseSummary(settings: Settings, pause: PauseSettingsState): String {
    val paused = pause.apps.filter { it.paused }.joinToString(", ") { it.app.label }
    return stringResource(
        R.string.pause_summary,
        paused.ifEmpty { stringResource(R.string.pause_summary_none) },
        settings.pauseBaseDelaySeconds
    )
}

@Composable
internal fun PauseSettingsPage(
    settings: Settings,
    pause: PauseSettingsState,
    actions: SettingsActions
) {
    val colors = MaterialTheme.colorScheme
    Text(
        stringResource(R.string.pause_intro),
        color = colors.onSurfaceVariant,
        fontSize = EvenstarDimens.PauseTextSize
    )
    Row(
        Modifier.padding(top = EvenstarDimens.CaptionTop),
        horizontalArrangement = Arrangement.spacedBy(EvenstarDimens.SegmentGap)
    ) {
        Stat(pause.gaveUpThisWeek, R.string.pause_gave_up_week)
        Stat(pause.openedToday, R.string.pause_opened_today)
    }
    Caption(R.string.pause_base_delay)
    Row(horizontalArrangement = Arrangement.spacedBy(EvenstarDimens.SegmentGap)) {
        EvenstarRules.PAUSE_BASE_DELAYS_S.forEach { seconds ->
            val label = stringResource(R.string.pause_seconds, seconds)
            Segment(settings.pauseBaseDelaySeconds == seconds, label, {
                actions.onPauseDelay(seconds)
            }) { SegmentText(label) }
        }
    }
    Text(
        stringResource(R.string.pause_base_delay_summary),
        color = colors.onSurfaceVariant,
        fontSize = EvenstarDimens.CaptionSize,
        modifier = Modifier.padding(top = EvenstarDimens.SettingsCaptionBottom)
    )
    Caption(R.string.pause_when)
    Row(horizontalArrangement = Arrangement.spacedBy(EvenstarDimens.SegmentGap)) {
        PauseSchedule.entries.forEach { schedule ->
            val label = scheduleLabel(schedule)
            Segment(settings.pauseSchedule == schedule, label, {
                actions.onPauseSchedule(schedule)
            }) { SegmentText(label) }
        }
    }
    PauseEverywhere(actions.onOpenAccessibility)
    Caption(R.string.pause_apps)
    // Sans notifications, pas de rappel de fin : on le demande en activant une app, jamais
    // pendant une pause.
    val context = LocalContext.current
    var notificationsAllowed by remember { mutableStateOf(notificationsAllowed(context)) }
    LifecycleResumeEffect(Unit) {
        notificationsAllowed = notificationsAllowed(context)
        onPauseOrDispose {}
    }
    val request = rememberLauncherForActivityResult(RequestPermission()) {
        notificationsAllowed = it
    }
    if (!notificationsAllowed && pause.apps.any { it.paused }) {
        LinkRow(
            stringResource(R.string.notifications_denied),
            stringResource(R.string.notifications_denied_summary),
            actions.onOpenAppDetails,
            divider = false,
            icon = EvenstarIcons.ExternalLink
        )
    }
    pause.apps.forEach { (app, paused) ->
        SwitchRow(app.label, null, paused) {
            actions.onPauseApp(app.key, it)
            if (it && !notificationsAllowed) request.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
}

/** Opt-in « Pause partout » : expliqué ici, activé dans les réglages Android. */
@Composable
private fun PauseEverywhere(onOpenAccessibility: () -> Unit) {
    val context = LocalContext.current
    var enabled by remember { mutableStateOf(pauseEverywhereEnabled(context)) }
    // One UI peut couper le service : l'état se relit à chaque retour sur la page.
    LifecycleResumeEffect(Unit) {
        enabled = pauseEverywhereEnabled(context)
        onPauseOrDispose {}
    }
    Caption(R.string.pause_everywhere)
    Text(
        stringResource(R.string.pause_everywhere_intro),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        fontSize = EvenstarDimens.CaptionSize
    )
    LinkRow(
        stringResource(R.string.pause_everywhere_service),
        stringResource(
            if (enabled) R.string.pause_everywhere_on else R.string.pause_everywhere_off
        ),
        onOpenAccessibility,
        divider = false,
        icon = EvenstarIcons.ExternalLink
    )
}

private fun pauseEverywhereEnabled(context: Context): Boolean {
    val service = ComponentName(context, PauseAccessibilityService::class.java)
    val enabled = Secure.getString(
        context.contentResolver,
        Secure.ENABLED_ACCESSIBILITY_SERVICES
    ).orEmpty()
    return enabled.split(':').any { ComponentName.unflattenFromString(it) == service }
}

private fun notificationsAllowed(context: Context) =
    context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) ==
        PackageManager.PERMISSION_GRANTED

@Composable
private fun scheduleLabel(schedule: PauseSchedule) = when (schedule) {
    PauseSchedule.ALWAYS -> stringResource(R.string.pause_always)
    PauseSchedule.EVENING -> stringResource(
        R.string.pause_evening,
        EvenstarRules.PAUSE_EVENING_START.toString(),
        EvenstarRules.PAUSE_EVENING_END.toString()
    )
}

@Composable
private fun SegmentText(label: String) =
    Text(label, color = MaterialTheme.colorScheme.onBackground, fontWeight = FontWeight.Medium)

@Composable
private fun RowScope.Stat(value: Int, @StringRes label: Int) {
    val colors = MaterialTheme.colorScheme
    Column(
        Modifier
            .weight(1f)
            .background(colors.surfaceVariant, RoundedCornerShape(EvenstarDimens.StatCorner))
            .padding(EvenstarDimens.StatPadding)
    ) {
        Text(
            value.toString(),
            color = colors.onBackground,
            fontSize = EvenstarDimens.StatNumberSize,
            fontWeight = FontWeight.Light
        )
        Text(
            stringResource(label),
            color = colors.onSurfaceVariant,
            fontSize = EvenstarDimens.CaptionSize
        )
    }
}
