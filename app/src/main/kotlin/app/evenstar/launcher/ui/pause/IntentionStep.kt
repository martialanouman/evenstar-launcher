package app.evenstar.launcher.ui.pause

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import app.evenstar.domain.common.EvenstarRules
import app.evenstar.launcher.R
import app.evenstar.launcher.ui.theme.EvenstarDimens

/** Pourquoi ouvrir l'app, et pour combien de temps : les deux sont demandés sur le même écran. */
@Composable
fun IntentionStep(state: PauseUiState, actions: PauseActions) {
    val colors = MaterialTheme.colorScheme
    val intentions = INTENTIONS.map { (label, hint) -> stringResource(label) to hint }
    Column(
        Modifier
            .fillMaxSize()
            .padding(
                start = EvenstarDimens.PauseHorizontal,
                end = EvenstarDimens.PauseHorizontal,
                top = EvenstarDimens.PauseIntentionTop,
                bottom = EvenstarDimens.ScreenBottom
            )
    ) {
        // Les boutons restent en bas ; le reste défile si le texte est très grand.
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            Text(
                "${state.label} · ${openingText(state.openingNumber)}",
                color = colors.onSurfaceVariant,
                fontSize = EvenstarDimens.CaptionSize
            )
            PauseTitle(stringResource(R.string.pause_why, state.label))
            FlowRow(
                Modifier.padding(top = EvenstarDimens.PauseSectionGap),
                horizontalArrangement = Arrangement.spacedBy(EvenstarDimens.SegmentGap),
                verticalArrangement = Arrangement.spacedBy(EvenstarDimens.SegmentGap)
            ) {
                intentions.forEach { (label, _) ->
                    Choice(label, state.intention == label) { actions.onIntention(label) }
                }
            }
            Text(
                stringResource(
                    intentions.find { it.first == state.intention }?.second
                        ?: R.string.pause_hint_none
                ),
                color = colors.onSurfaceVariant,
                fontSize = EvenstarDimens.PauseTextSize,
                modifier = Modifier.padding(top = EvenstarDimens.CaptionTop)
            )
            Text(
                stringResource(R.string.pause_how_long),
                color = colors.onSurfaceVariant,
                fontSize = EvenstarDimens.CaptionSize,
                modifier = Modifier.padding(
                    top = EvenstarDimens.CaptionTop,
                    bottom = EvenstarDimens.SettingsCaptionBottom
                )
            )
            Row(horizontalArrangement = Arrangement.spacedBy(EvenstarDimens.SegmentGap)) {
                EvenstarRules.PAUSE_DURATIONS_MIN.forEach { minutes ->
                    Choice(
                        stringResource(R.string.pause_minutes, minutes),
                        state.durationMinutes == minutes,
                        Modifier.weight(1f)
                    ) { actions.onDuration(minutes) }
                }
            }
        }
        Column(
            Modifier.fillMaxWidth().padding(top = EvenstarDimens.PauseGap),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            PrimaryButton(
                if (state.intention == null) {
                    stringResource(R.string.pause_choose_intention)
                } else {
                    stringResource(R.string.pause_open_for, state.durationMinutes)
                },
                enabled = state.intention != null,
                onClick = actions.onOpen
            )
            GiveUpButton(actions.onGiveUp)
        }
    }
}

@Composable
private fun Choice(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    OutlinedButton(
        onClick,
        modifier
            .heightIn(min = EvenstarDimens.PauseButton)
            .semantics {
                role = Role.RadioButton
                this.selected = selected
            },
        shape = RoundedCornerShape(EvenstarDimens.PauseButton / 2),
        border = if (selected) {
            BorderStroke(EvenstarDimens.SelectedBorder, colors.primary)
        } else {
            BorderStroke(
                EvenstarDimens.DashedBorder,
                colors.onBackground.copy(alpha = EvenstarDimens.LINE_ALPHA)
            )
        },
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = if (selected) colors.surfaceVariant else Color.Transparent,
            contentColor = colors.onBackground
        )
    ) { Text(label, fontSize = EvenstarDimens.SheetRowSize) }
}

private val INTENTIONS = listOf(
    R.string.pause_intention_need to R.string.pause_hint_need,
    R.string.pause_intention_relax to R.string.pause_hint_relax,
    R.string.pause_intention_bored to R.string.pause_hint_bored,
    R.string.pause_intention_other to R.string.pause_hint_other
)
