package app.evenstar.launcher.ui.home

import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import app.evenstar.domain.apps.InstalledApp
import app.evenstar.domain.common.AppKey
import app.evenstar.domain.common.EvenstarRules
import app.evenstar.domain.home.SizedFavorite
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
    modifier: Modifier = Modifier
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
            Row(verticalAlignment = Alignment.CenterVertically) {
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
                        .weight(1f)
                        .heightIn(min = rowHeight)
                        .combinedClickable(
                            onLongClickLabel = stringResource(R.string.more_actions),
                            onLongClick = { onLongPress(favorite.app) }
                        ) { onClick(favorite.app.key) }
                        .wrapContentHeight(Alignment.CenterVertically)
                )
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
