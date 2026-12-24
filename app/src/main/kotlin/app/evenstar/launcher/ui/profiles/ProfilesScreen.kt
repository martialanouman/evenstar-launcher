package app.evenstar.launcher.ui.profiles

import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import app.evenstar.domain.apps.InstalledApp
import app.evenstar.domain.common.AppKey
import app.evenstar.domain.common.EvenstarRules
import app.evenstar.domain.profiles.DEFAULT_PROFILE_ID
import app.evenstar.domain.profiles.FavoriteProfile
import app.evenstar.launcher.R
import app.evenstar.launcher.ui.BottomSheet
import app.evenstar.launcher.ui.settings.Caption
import app.evenstar.launcher.ui.settings.Header
import app.evenstar.launcher.ui.settings.LinkRow
import app.evenstar.launcher.ui.settings.lineColor
import app.evenstar.launcher.ui.theme.EvenstarDimens
import java.time.DayOfWeek
import java.time.LocalTime

data class ProfilesActions(
    val onSave: (FavoriteProfile, Set<AppKey>) -> Unit,
    val onDelete: (Long) -> Unit,
    val onDismiss: () -> Unit
)

/** Liste des profils, puis la page d'un profil ; le retour arrière revient à la liste. */
@Composable
fun BoxScope.ProfilesScreen(
    state: ProfilesUiState,
    actions: ProfilesActions,
    initiallyEditing: Long? = null
) {
    // null : la liste ; 0 : un nouveau profil.
    var editing by rememberSaveable { mutableStateOf(initiallyEditing) }
    val window = LocalWindowInfo.current.containerSize.height
    val maxHeight =
        with(LocalDensity.current) { window.toDp() } * EvenstarDimens.SETTINGS_MAX_HEIGHT
    val scroll = key(editing) { rememberScrollState() }
    BottomSheet(
        label = stringResource(R.string.profiles),
        closeLabel = stringResource(R.string.close),
        onDismiss = actions.onDismiss,
        top = EvenstarDimens.SettingsTop,
        bottom = EvenstarDimens.SettingsBottom,
        // Le clavier réduit la zone qui défile : « Enregistrer » reste atteignable.
        modifier = Modifier.heightIn(max = maxHeight).imePadding().verticalScroll(scroll)
    ) {
        val id = editing
        val row = state.rows.find { it.profile.id == id }
        if (id == null || (id != 0L && row == null)) {
            ProfileList(state, onEdit = { editing = it }, onClose = actions.onDismiss)
        } else {
            BackHandler { editing = null }
            key(id) {
                ProfileEditor(
                    row?.profile ?: newProfile(),
                    row?.favorites.orEmpty().map { it.key }.toSet(),
                    state.candidates,
                    onSave = { profile, keys ->
                        actions.onSave(profile, keys)
                        editing = null
                    },
                    onDelete = {
                        actions.onDelete(id)
                        editing = null
                    },
                    onBack = { editing = null },
                    onClose = actions.onDismiss
                )
            }
        }
    }
}

private fun newProfile() = FavoriteProfile(
    0,
    "",
    DayOfWeek.entries.toSet(),
    EvenstarRules.NEW_PROFILE_START,
    EvenstarRules.NEW_PROFILE_END,
    enabled = true
)

@Composable
private fun ProfileList(state: ProfilesUiState, onEdit: (Long) -> Unit, onClose: () -> Unit) {
    Header(stringResource(R.string.profiles), onClose)
    state.rows.forEachIndexed { index, row ->
        LinkRow(
            row.profile.name,
            scheduleLabel(row.profile),
            { onEdit(row.profile.id) },
            divider = index > 0
        )
    }
    OutlinedButton(
        onClick = { onEdit(0) },
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = EvenstarDimens.CaptionTop)
            .heightIn(min = EvenstarDimens.PauseButton),
        border = BorderStroke(EvenstarDimens.DashedBorder, lineColor())
    ) {
        Text(
            stringResource(R.string.add_profile),
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = EvenstarDimens.SheetRowSize
        )
    }
}

@Composable
private fun ProfileEditor(
    profile: FavoriteProfile,
    favorites: Set<AppKey>,
    candidates: List<InstalledApp>,
    onSave: (FavoriteProfile, Set<AppKey>) -> Unit,
    onDelete: () -> Unit,
    onBack: () -> Unit,
    onClose: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val isDefault = profile.id == DEFAULT_PROFILE_ID
    val nameLabel = stringResource(R.string.profile_name)
    var name by rememberSaveable { mutableStateOf(profile.name) }
    var keys by remember { mutableStateOf(favorites) }
    var days by remember { mutableStateOf(profile.days) }
    var start by remember { mutableStateOf(profile.start) }
    var end by remember { mutableStateOf(profile.end) }
    Header(
        if (profile.id == 0L) {
            stringResource(R.string.new_profile)
        } else {
            stringResource(R.string.profile_title, profile.name)
        },
        onClose,
        onBack = onBack,
        backLabel = stringResource(R.string.back)
    )
    Caption(R.string.profile_name, top = EvenstarDimens.CaptionTopFirst)
    OutlinedTextField(
        name,
        { name = it },
        singleLine = true,
        shape = RoundedCornerShape(EvenstarDimens.FieldCorner),
        modifier = Modifier.fillMaxWidth().semantics { contentDescription = nameLabel }
    )
    Text(
        stringResource(R.string.profile_favorites, keys.size),
        color = colors.onSurfaceVariant,
        fontSize = EvenstarDimens.CaptionSize,
        modifier = Modifier.padding(
            top = EvenstarDimens.CaptionTop,
            bottom = EvenstarDimens.SettingsCaptionBottom
        )
    )
    if (candidates.isEmpty()) {
        Text(
            stringResource(R.string.profile_no_candidates),
            color = colors.onSurfaceVariant,
            fontSize = EvenstarDimens.CaptionSize
        )
    }
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(EvenstarDimens.SegmentGap),
        verticalArrangement = Arrangement.spacedBy(EvenstarDimens.SegmentGap)
    ) {
        candidates.forEach { app ->
            val on = app.key in keys
            Toggle(on, { keys = if (on) keys - app.key else keys + app.key }) {
                Text(
                    app.label,
                    color = colors.onBackground,
                    fontSize = EvenstarDimens.SheetRowSize,
                    modifier = Modifier.padding(horizontal = EvenstarDimens.ChipPadding)
                )
            }
        }
    }
    if (!isDefault) {
        Caption(R.string.profile_days)
        DayPicker(days) { days = it }
        Caption(R.string.profile_hours)
        Row(horizontalArrangement = Arrangement.spacedBy(EvenstarDimens.SegmentGap)) {
            TimeButton(R.string.profile_from, R.string.profile_start, start) { start = it }
            TimeButton(R.string.profile_to, R.string.profile_end, end) { end = it }
        }
    }
    Button(
        onClick = {
            onSave(profile.copy(name = name.trim(), days = days, start = start, end = end), keys)
        },
        enabled = name.isNotBlank() && (isDefault || days.isNotEmpty()),
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = EvenstarDimens.PauseGap)
            .heightIn(min = EvenstarDimens.PauseButton),
        colors = ButtonDefaults.buttonColors(colors.onBackground, colors.background)
    ) { Text(stringResource(R.string.save), fontWeight = FontWeight.SemiBold) }
    if (!isDefault && profile.id != 0L) {
        TextButton(
            onClick = onDelete,
            modifier = Modifier.fillMaxWidth().heightIn(min = EvenstarDimens.PauseButton)
        ) {
            Text(stringResource(R.string.delete_profile), color = colors.onSurfaceVariant)
        }
    }
}

/** Puce à cocher : contour d'accent quand elle est choisie. */
@Composable
internal fun Toggle(
    on: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier
            .heightIn(min = EvenstarDimens.TouchTarget)
            .border(
                if (on) EvenstarDimens.SelectedBorder else EvenstarDimens.DashedBorder,
                if (on) colors.primary else lineColor(),
                CircleShape
            )
            .background(if (on) colors.surfaceVariant else Color.Transparent, CircleShape)
            .toggleable(on, role = Role.Checkbox) { onToggle() },
        contentAlignment = Alignment.Center
    ) { content() }
}

@Composable
private fun DayPicker(days: Set<DayOfWeek>, onChange: (Set<DayOfWeek>) -> Unit) {
    val initials = stringArrayResource(R.array.day_initial)
    val names = stringArrayResource(R.array.day_short)
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        DayOfWeek.entries.forEach { day ->
            val on = day in days
            Toggle(
                on,
                { onChange(if (on) days - day else days + day) },
                Modifier.size(EvenstarDimens.TouchTarget).semantics {
                    contentDescription = names[day.ordinal]
                }
            ) {
                Text(initials[day.ordinal], color = MaterialTheme.colorScheme.onBackground)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RowScope.TimeButton(
    @StringRes label: Int,
    @StringRes title: Int,
    time: LocalTime,
    onChange: (LocalTime) -> Unit
) {
    var picking by rememberSaveable { mutableStateOf(false) }
    OutlinedButton(
        onClick = { picking = true },
        modifier = Modifier.weight(1f).heightIn(min = EvenstarDimens.PauseButton),
        shape = RoundedCornerShape(EvenstarDimens.FieldCorner),
        border = BorderStroke(EvenstarDimens.DashedBorder, lineColor())
    ) {
        Text(
            stringResource(label, time.toString()),
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = EvenstarDimens.SheetRowSize
        )
    }
    if (picking) {
        val picker = rememberTimePickerState(time.hour, time.minute, is24Hour = true)
        AlertDialog(
            onDismissRequest = { picking = false },
            title = { Text(stringResource(title)) },
            text = { TimePicker(picker) },
            confirmButton = {
                TextButton(onClick = {
                    onChange(LocalTime.of(picker.hour, picker.minute))
                    picking = false
                }) { Text(stringResource(R.string.ok)) }
            },
            dismissButton = {
                TextButton(onClick = { picking = false }) { Text(stringResource(R.string.cancel)) }
            }
        )
    }
}
