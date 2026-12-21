package app.evenstar.launcher.ui.drawer

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import app.evenstar.launcher.R
import app.evenstar.launcher.ui.theme.EvenstarDimens

const val LETTER_RAIL_TAG = "rail"
val RAIL_LETTERS = ('A'..'Z').toList() + '#'

/** Rampe A-Z : chaque lettre occupe une part égale de la hauteur, on glisse le doigt pour la parcourir. */
@Composable
fun LetterRail(
    present: Set<Char>,
    onLetter: (Char) -> Unit,
    onRelease: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    val currentOnLetter by rememberUpdatedState(onLetter)
    val currentOnRelease by rememberUpdatedState(onRelease)
    val colors = MaterialTheme.colorScheme
    Column(
        modifier
            .width(EvenstarDimens.RailWidth)
            .fillMaxHeight()
            .testTag(LETTER_RAIL_TAG)
            .pointerInput(Unit) {
                awaitEachGesture {
                    var current: Char? = null
                    fun select(y: Float) {
                        val slot = (y / size.height * RAIL_LETTERS.size).toInt()
                        val letter = RAIL_LETTERS[slot.coerceIn(RAIL_LETTERS.indices)]
                        if (letter != current) {
                            current = letter
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            currentOnLetter(letter)
                        }
                    }
                    select(awaitFirstDown().position.y)
                    do {
                        val event = awaitPointerEvent()
                        event.changes.forEach {
                            select(it.position.y)
                            it.consume()
                        }
                    } while (event.changes.any { it.pressed })
                    currentOnRelease()
                }
            }
    ) {
        RAIL_LETTERS.forEach { letter ->
            val label = stringResource(R.string.go_to_letter, letter.toString())
            Text(
                letter.toString(),
                color = if (letter in present) colors.primary else colors.onSurfaceVariant,
                fontSize = EvenstarDimens.RailLetterSize,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .weight(1f)
                    .wrapContentHeight()
                    .width(EvenstarDimens.RailWidth)
                    .semantics {
                        onClick(label) {
                            currentOnLetter(letter)
                            currentOnRelease()
                            true
                        }
                    }
            )
        }
    }
}
