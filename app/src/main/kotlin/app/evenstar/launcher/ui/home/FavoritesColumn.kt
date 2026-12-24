package app.evenstar.launcher.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import app.evenstar.domain.apps.InstalledApp
import app.evenstar.domain.common.AppKey
import app.evenstar.domain.common.EvenstarRules
import app.evenstar.domain.home.SizedFavorite
import app.evenstar.domain.notifications.NotificationPreview
import app.evenstar.launcher.R
import app.evenstar.launcher.ui.theme.EvenstarDimens
import app.evenstar.launcher.ui.theme.EvenstarIcons

/** Favoris du moins utilisé (en haut) au plus utilisé (en bas, près du pouce). */
@Composable
fun FavoritesColumn(
    favorites: List<SizedFavorite>,
    hiddenCount: Int,
    editing: Boolean,
    onClick: (AppKey) -> Unit,
    onLongPress: (InstalledApp) -> Unit,
    onRemove: (AppKey) -> Unit,
    modifier: Modifier = Modifier,
    previews: Map<AppKey, NotificationPreview> = emptyMap(),
    onShowNotification: (AppKey) -> Unit = {},
    onDismissNotifications: (AppKey) -> Unit = {}
) {
    val colors = MaterialTheme.colorScheme
    val rowHeight = (EvenstarRules.FAVORITE_ROW_HEIGHT_DP * LocalDensity.current.fontScale).dp
    Column(modifier.fillMaxWidth()) {
        if (editing) {
            Text(
                stringResource(
                    R.string.favorites_caption,
                    favorites.size,
                    favorites.size + hiddenCount
                ),
                color = colors.onSurfaceVariant,
                fontSize = EvenstarDimens.CaptionSize,
                modifier = Modifier.padding(bottom = EvenstarDimens.CaptionBottom)
            )
        }
        if (favorites.isEmpty()) {
            Text(
                stringResource(R.string.no_favorites),
                color = colors.onSurfaceVariant,
                fontSize = EvenstarDimens.EmptyFavoritesSize,
                modifier = Modifier.widthIn(max = EvenstarDimens.EmptyFavoritesWidth)
            )
        }
        favorites.forEach { favorite ->
            val size = if (editing) EvenstarDimens.FavoriteEditSize else favorite.textSizeSp.sp
            val preview = if (editing) null else previews[favorite.app.key]
            val label = favorite.app.label
            val described = preview?.let {
                pluralStringResource(R.plurals.favorite_notifications, it.count, label, it.count)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        favorite.app.label,
                        style = TextStyle(
                            color = colors.onBackground,
                            fontSize = size,
                            letterSpacing = EvenstarDimens.FavoriteSpacing,
                            lineHeight = EvenstarDimens.FAVORITE_LINE_HEIGHT.em
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = rowHeight)
                            .combinedClickable(
                                onLongClickLabel = stringResource(R.string.more_actions),
                                onLongClick = { onLongPress(favorite.app) }
                            ) { onClick(favorite.app.key) }
                            .then(
                                if (described == null) {
                                    Modifier
                                } else {
                                    Modifier.semantics { contentDescription = described }
                                }
                            )
                            .wrapContentHeight(Alignment.CenterVertically)
                    )
                    preview?.let { PreviewLine(it) { onShowNotification(favorite.app.key) } }
                }
                if (preview != null) {
                    IconButton(onClick = { onDismissNotifications(favorite.app.key) }) {
                        Icon(
                            EvenstarIcons.Close,
                            stringResource(R.string.clear_notifications, label),
                            tint = colors.onSurfaceVariant,
                            modifier = Modifier.size(EvenstarDimens.ClearIcon)
                        )
                    }
                }
                if (editing) {
                    IconButton(onClick = { onRemove(favorite.app.key) }) {
                        Icon(
                            EvenstarIcons.Close,
                            stringResource(R.string.remove_favorite, favorite.app.label),
                            tint = colors.primary
                        )
                    }
                }
            }
        }
    }
}

/** Pastille du nombre de notifications, puis « Expéditeur · message ». */
@Composable
private fun PreviewLine(preview: NotificationPreview, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(EvenstarDimens.PreviewGap),
        modifier = Modifier
            .layout { measurable, constraints ->
                val placeable = measurable.measure(constraints)
                val overlap = EvenstarDimens.PreviewOverlap.roundToPx()
                // Accueil écrasé (panneau emoji du clavier) : jamais de hauteur négative.
                val height = (placeable.height - overlap).coerceAtLeast(0)
                layout(placeable.width, height) { placeable.place(0, -overlap) }
            }
            .widthIn(max = EvenstarDimens.PreviewMaxWidth)
            .heightIn(min = EvenstarDimens.ChipHeight)
            .clickable(onClick = onClick)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .heightIn(min = EvenstarDimens.BadgeSize)
                .widthIn(min = EvenstarDimens.BadgeSize)
                .background(colors.primary, CircleShape)
                .padding(horizontal = EvenstarDimens.BadgePadding)
        ) {
            Text(
                preview.count.toString(),
                color = colors.onPrimary,
                fontSize = EvenstarDimens.BadgeTextSize,
                fontWeight = FontWeight.SemiBold
            )
        }
        Text(
            stringResource(
                R.string.notification_preview,
                preview.latest.title,
                preview.latest.text
            ),
            color = colors.onSurfaceVariant,
            fontSize = EvenstarDimens.CaptionSize,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
