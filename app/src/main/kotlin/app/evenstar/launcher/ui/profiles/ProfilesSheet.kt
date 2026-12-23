package app.evenstar.launcher.ui.profiles

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import app.evenstar.launcher.R
import app.evenstar.launcher.ui.BottomSheet
import app.evenstar.launcher.ui.settings.SwitchRow
import app.evenstar.launcher.ui.settings.lineColor
import app.evenstar.launcher.ui.theme.EvenstarDimens

/** Feuille de la pastille : choisir un profil, l'horaire automatique, « Modifier les profils ». */
@Composable
fun BoxScope.ProfilesSheet(
    state: ProfilesUiState,
    onChoose: (Long) -> Unit,
    onAutomatic: (Boolean) -> Unit,
    onManage: () -> Unit,
    onDismiss: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val title = stringResource(R.string.profiles)
    BottomSheet(
        label = title,
        closeLabel = stringResource(R.string.close),
        onDismiss = onDismiss,
        top = EvenstarDimens.SheetTop,
        bottom = EvenstarDimens.SheetBottom
    ) {
        Text(
            title,
            color = colors.onBackground,
            fontSize = EvenstarDimens.SheetTitleSize,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            stringResource(R.string.profiles_intro),
            color = colors.onSurfaceVariant,
            fontSize = EvenstarDimens.CaptionSize,
            modifier = Modifier.padding(bottom = EvenstarDimens.SheetHeaderBottom)
        )
        state.rows.forEach { row ->
            ProfileChoice(row, row.profile.id == state.activeId) { onChoose(row.profile.id) }
        }
        Divider()
        SwitchRow(
            stringResource(R.string.profiles_automatic),
            stringResource(R.string.profiles_automatic_summary),
            state.automatic,
            onAutomatic
        )
        OutlinedButton(
            onClick = onManage,
            modifier = Modifier.fillMaxWidth().heightIn(min = EvenstarDimens.PauseButton),
            border = BorderStroke(EvenstarDimens.DashedBorder, lineColor())
        ) {
            Text(
                stringResource(R.string.manage_profiles),
                color = colors.onBackground,
                fontSize = EvenstarDimens.SheetRowSize
            )
        }
    }
}

@Composable
private fun ProfileChoice(row: ProfileRow, selected: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Divider()
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = EvenstarDimens.ProfileRow)
            .selectable(selected, role = Role.RadioButton, onClick = onClick),
        horizontalArrangement = Arrangement.spacedBy(EvenstarDimens.SettingsRowGap),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(EvenstarDimens.ProfileRadio)
                .border(
                    EvenstarDimens.SelectedBorder,
                    if (selected) colors.primary else lineColor(),
                    CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            if (selected) {
                Box(
                    Modifier.size(
                        EvenstarDimens.ProfileRadioDot
                    ).background(colors.primary, CircleShape)
                )
            }
        }
        Column(Modifier.weight(1f)) {
            Text(
                row.profile.name,
                color = colors.onBackground,
                fontSize = EvenstarDimens.SheetRowSize,
                fontWeight = FontWeight.Medium
            )
            Text(
                scheduleLabel(row.profile),
                color = colors.onSurfaceVariant,
                fontSize = EvenstarDimens.CaptionSize
            )
            Text(
                row.favorites.joinToString(", ") { it.label }
                    .ifEmpty { stringResource(R.string.profile_no_favorites) },
                color = colors.onSurfaceVariant,
                fontSize = EvenstarDimens.CaptionSize,
                maxLines = 1
            )
        }
    }
}

@Composable
internal fun Divider() = Box(
    Modifier.fillMaxWidth().height(EvenstarDimens.SheetDivider).background(lineColor())
)
