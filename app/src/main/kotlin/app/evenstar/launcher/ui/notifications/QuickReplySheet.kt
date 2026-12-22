package app.evenstar.launcher.ui.notifications

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import app.evenstar.domain.notifications.NotificationItem
import app.evenstar.launcher.R
import app.evenstar.launcher.ui.BottomSheet
import app.evenstar.launcher.ui.theme.EvenstarDimens

/** Le message entier, la réponse rapide si l'app la propose, et toujours « Ouvrir ». */
@Composable
fun BoxScope.QuickReplySheet(
    appLabel: String,
    message: NotificationItem,
    failed: Boolean,
    onReply: (String) -> Unit,
    onOpen: () -> Unit,
    onDismiss: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    BottomSheet(
        label = stringResource(R.string.notification_sheet, message.title),
        closeLabel = stringResource(R.string.close),
        onDismiss = onDismiss,
        top = EvenstarDimens.SheetTop,
        bottom = EvenstarDimens.SheetBottom,
        // Le clavier remonte la feuille au lieu de la cacher.
        modifier = Modifier.imePadding()
    ) {
        Text(message.title, color = colors.onSurfaceVariant, fontSize = EvenstarDimens.CaptionSize)
        Text(
            message.text,
            color = colors.onBackground,
            fontSize = EvenstarDimens.SheetRowSize,
            modifier = Modifier.padding(top = EvenstarDimens.ReplyTextTop)
        )
        if (message.canReply) QuickReplyField(message.title, onReply)
        if (failed) {
            Text(
                stringResource(R.string.reply_failed),
                color = colors.error,
                fontSize = EvenstarDimens.CaptionSize,
                modifier = Modifier
                    .padding(top = EvenstarDimens.ReplyTextTop)
                    .semantics { liveRegion = LiveRegionMode.Polite }
            )
        }
        TextButton(
            onClick = onOpen,
            modifier = Modifier.heightIn(min = EvenstarDimens.TouchTarget)
        ) {
            Text(
                stringResource(R.string.open_app, appLabel),
                color = colors.primary,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun QuickReplyField(to: String, onReply: (String) -> Unit) {
    var text by rememberSaveable { mutableStateOf("") }
    val send = { if (text.isNotBlank()) onReply(text.trim()) }
    val description = stringResource(R.string.reply_to, to)
    Row(
        Modifier.fillMaxWidth().padding(top = EvenstarDimens.ReplyFieldTop),
        horizontalArrangement = Arrangement.spacedBy(EvenstarDimens.PreviewGap),
        verticalAlignment = Alignment.CenterVertically
    ) {
        OutlinedTextField(
            text,
            { text = it },
            placeholder = { Text(stringResource(R.string.reply_hint)) },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
            keyboardActions = KeyboardActions(onSend = { send() }),
            singleLine = true,
            shape = CircleShape,
            modifier = Modifier.weight(1f).semantics { contentDescription = description }
        )
        Button(onClick = send, enabled = text.isNotBlank()) { Text(stringResource(R.string.send)) }
    }
}
