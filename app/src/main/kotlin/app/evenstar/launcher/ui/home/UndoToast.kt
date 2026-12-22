package app.evenstar.launcher.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import app.evenstar.launcher.R
import app.evenstar.launcher.ui.theme.EvenstarDimens
import app.evenstar.launcher.ui.theme.contrastColor

/** « Notes retiré des favoris · Annuler », tant que le retrait n'est pas appliqué. */
@Composable
fun UndoToast(label: String, onUndo: () -> Unit, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier
            .background(colors.onBackground, CircleShape)
            .padding(start = EvenstarDimens.ToastPadding)
            .semantics { liveRegion = LiveRegionMode.Polite },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            stringResource(R.string.favorite_removed, label),
            color = contrastColor(),
            fontSize = EvenstarDimens.ToastTextSize,
            fontWeight = FontWeight.Medium
        )
        TextButton(
            onClick = onUndo,
            modifier = Modifier.heightIn(min = EvenstarDimens.TouchTarget)
        ) {
            Text(
                stringResource(R.string.undo),
                color = colors.inversePrimary,
                fontSize = EvenstarDimens.ToastTextSize,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

/** « Réponse envoyée à Awa Koné » : même pastille, sans action. */
@Composable
fun NoticeToast(text: String, modifier: Modifier = Modifier) {
    Text(
        text,
        color = contrastColor(),
        fontSize = EvenstarDimens.ToastTextSize,
        fontWeight = FontWeight.Medium,
        modifier = modifier
            .background(MaterialTheme.colorScheme.onBackground, CircleShape)
            .heightIn(min = EvenstarDimens.TouchTarget)
            .padding(horizontal = EvenstarDimens.ToastPadding)
            .wrapContentHeight(Alignment.CenterVertically)
            .semantics { liveRegion = LiveRegionMode.Polite }
    )
}
