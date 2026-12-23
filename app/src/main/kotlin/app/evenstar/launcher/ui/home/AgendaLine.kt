package app.evenstar.launcher.ui.home

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import app.evenstar.domain.calendar.EventDay
import app.evenstar.domain.calendar.NextEventLine
import app.evenstar.launcher.R
import app.evenstar.launcher.ui.theme.EvenstarDimens
import java.time.format.DateTimeFormatter

/** « 14:30 · Dentiste » sous l'heure ; « Aujourd'hui · Congé » pour une journée entière. */
@Composable
fun AgendaLine(line: NextEventLine, shadowColor: Color) {
    val title = line.title.ifBlank { stringResource(R.string.agenda_untitled) }
    val time = line.time?.format(HOURS)
    val text = when {
        time == null && line.day == EventDay.TODAY -> stringResource(R.string.agenda_today, title)
        time == null -> stringResource(R.string.agenda_tomorrow, title)
        line.day == EventDay.TODAY -> stringResource(R.string.agenda_at, time, title)
        else -> stringResource(R.string.agenda_tomorrow_at, time, title)
    }
    val shadowBlur = with(LocalDensity.current) { EvenstarDimens.TextShadowBlur.toPx() }
    Text(
        text,
        modifier = Modifier.padding(top = EvenstarDimens.AgendaTop),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        style = TextStyle(
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = EvenstarDimens.AgendaSize,
            shadow = Shadow(
                shadowColor.copy(alpha = EvenstarDimens.TEXT_SHADOW_ALPHA),
                blurRadius = shadowBlur
            )
        )
    )
}

private val HOURS = DateTimeFormatter.ofPattern("HH:mm")
