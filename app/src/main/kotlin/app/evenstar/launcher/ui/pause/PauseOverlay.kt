package app.evenstar.launcher.ui.pause

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import app.evenstar.domain.common.EvenstarRules
import app.evenstar.launcher.R
import app.evenstar.launcher.ui.theme.EvenstarDimens

data class PauseActions(
    val onContinue: () -> Unit,
    val onIntention: (String) -> Unit,
    val onDuration: (Int) -> Unit,
    val onOpen: () -> Unit,
    val onGiveUp: () -> Unit
)

/** Pause consciente en plein écran : respiration, puis intention et durée. Retour = renoncer. */
@Composable
fun PauseOverlay(state: PauseUiState, actions: PauseActions) {
    BackHandler(onBack = actions.onGiveUp)
    Box(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding()
    ) {
        when (state.step) {
            PauseStep.BREATHE -> BreatheStep(state, actions)
            PauseStep.INTENTION -> IntentionStep(state, actions)
        }
    }
}

@Composable
private fun BreatheStep(state: PauseUiState, actions: PauseActions) {
    val colors = MaterialTheme.colorScheme
    val waiting = state.remainingSeconds > 0
    val elapsed = state.totalSeconds - state.remainingSeconds
    val breathingIn = elapsed / EvenstarRules.BREATH_IN.seconds.toInt() % 2 == 0
    Column(
        Modifier.fillMaxSize().padding(horizontal = EvenstarDimens.PauseHorizontal),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(Modifier.size(EvenstarDimens.BreathBox), contentAlignment = Alignment.Center) {
            BreathingCircle()
            Text(
                if (waiting) state.remainingSeconds.toString() else CHECK,
                color = colors.onBackground,
                fontSize = EvenstarDimens.BreathNumberSize,
                fontWeight = FontWeight.Light
            )
        }
        Text(
            stringResource(
                when {
                    !waiting -> R.string.pause_ready
                    breathingIn -> R.string.pause_breathe_in
                    else -> R.string.pause_breathe_out
                }
            ),
            color = colors.primary,
            fontSize = EvenstarDimens.BreathWordSize,
            letterSpacing = EvenstarDimens.BreathWordSpacing,
            fontWeight = FontWeight.SemiBold
        )
        PauseTitle(stringResource(R.string.pause_opening, state.label), TextAlign.Center)
        Text(
            "${openingText(state.openingNumber)} · ${gaveUpText(state.gaveUpThisWeek)}",
            color = colors.onSurfaceVariant,
            fontSize = EvenstarDimens.PauseTextSize,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(max = EvenstarDimens.PauseTextWidth)
                .padding(top = EvenstarDimens.PauseGap)
        )
        PrimaryButton(
            if (waiting) {
                stringResource(R.string.pause_continue_in, state.remainingSeconds)
            } else {
                stringResource(R.string.pause_continue)
            },
            enabled = !waiting,
            onClick = actions.onContinue,
            modifier = Modifier.padding(top = EvenstarDimens.PauseSectionGap)
        )
        GiveUpButton(actions.onGiveUp)
    }
}

@Composable
internal fun PauseTitle(text: String, align: TextAlign = TextAlign.Start) = Text(
    text,
    color = MaterialTheme.colorScheme.onBackground,
    fontSize = EvenstarDimens.PauseTitleSize,
    letterSpacing = EvenstarDimens.PauseTitleSpacing,
    lineHeight = EvenstarDimens.PauseTitleLineHeight,
    fontWeight = FontWeight.Light,
    textAlign = align,
    modifier = Modifier.padding(top = EvenstarDimens.PauseGap)
)

/** Bouton plein une fois actif, simple contour tant qu'il attend. */
@Composable
internal fun PrimaryButton(
    text: String,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val sized = modifier.fillMaxWidth().widthIn(max = EvenstarDimens.PauseButtonWidth)
        .height(EvenstarDimens.PauseButton)
    val shape = RoundedCornerShape(EvenstarDimens.PauseButton / 2)
    if (enabled) {
        Button(
            onClick,
            sized,
            shape = shape,
            colors = ButtonDefaults.buttonColors(colors.onBackground, colors.background)
        ) { Text(text, fontWeight = FontWeight.SemiBold) }
    } else {
        OutlinedButton(
            onClick,
            sized,
            enabled = false,
            shape = shape,
            border = BorderStroke(
                EvenstarDimens.DashedBorder,
                colors.onBackground.copy(alpha = EvenstarDimens.LINE_ALPHA)
            )
        ) {
            Text(text, color = colors.onSurfaceVariant, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
internal fun GiveUpButton(onClick: () -> Unit) = TextButton(onClick) {
    Text(
        stringResource(R.string.pause_give_up),
        color = MaterialTheme.colorScheme.onBackground,
        fontSize = EvenstarDimens.SheetRowSize
    )
}

@Composable
internal fun openingText(number: Int) = if (number == 1) {
    stringResource(R.string.pause_opening_first)
} else {
    stringResource(R.string.pause_opening_nth, number)
}

@Composable
private fun gaveUpText(count: Int) = if (count == 0) {
    stringResource(R.string.pause_gave_up_none)
} else {
    stringResource(R.string.pause_gave_up, count)
}

private const val CHECK = "✓"
