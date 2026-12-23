package app.evenstar.launcher.ui.notifications

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import app.evenstar.launcher.R
import app.evenstar.launcher.ui.BottomSheet
import app.evenstar.launcher.ui.home.SummaryEntry
import app.evenstar.launcher.ui.theme.EvenstarDimens
import java.time.LocalTime

/** Les notifications non urgentes, par app ; « Tout effacer » les retire de la barre d'état. */
@Composable
fun BoxScope.SummarySheet(
    time: LocalTime,
    apps: List<SummaryEntry>,
    onClearAll: () -> Unit,
    onDismiss: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val title = stringResource(R.string.summary_title, time.toString())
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
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(bottom = EvenstarDimens.SheetHeaderBottom)
        )
        apps.forEach { app ->
            Row(
                Modifier.fillMaxWidth().heightIn(min = EvenstarDimens.SheetRow),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    app.label ?: stringResource(R.string.system_notifications),
                    color = colors.onBackground,
                    fontSize = EvenstarDimens.SheetRowSize,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    pluralStringResource(R.plurals.summary_app_count, app.count, app.count),
                    color = colors.onSurfaceVariant,
                    fontSize = EvenstarDimens.CaptionSize
                )
            }
        }
        TextButton(
            onClick = onClearAll,
            modifier = Modifier.heightIn(min = EvenstarDimens.TouchTarget)
        ) {
            Text(
                stringResource(R.string.clear_all),
                color = colors.primary,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
