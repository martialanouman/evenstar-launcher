package app.evenstar.launcher.ui.home

import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.evenstar.domain.apps.InstalledApp
import app.evenstar.domain.common.AppKey
import app.evenstar.domain.common.EvenstarRules
import app.evenstar.launcher.R
import app.evenstar.launcher.ui.theme.EvenstarDimens
import app.evenstar.launcher.ui.theme.EvenstarIcons

/** Apps souvent ouvertes mais pas favorites, en pastilles pointillées avec « + ». */
@Composable
fun FrequentRow(
    apps: List<InstalledApp>,
    onClick: (AppKey) -> Unit,
    onLongPress: (InstalledApp) -> Unit,
    onAddFavorite: (AppKey) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    // La hauteur reste réservée même vide : le domaine la compte toujours.
    Row(
        modifier
            .height(EvenstarRules.FREQUENT_ROW_HEIGHT_DP.dp)
            .padding(top = EvenstarDimens.FrequentTop),
        horizontalArrangement = Arrangement.spacedBy(EvenstarDimens.FrequentGap),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (apps.isEmpty()) return@Row
        Icon(
            EvenstarIcons.Trending,
            stringResource(R.string.frequent_apps),
            tint = colors.onSurfaceVariant,
            modifier = Modifier.size(EvenstarDimens.TrendingIcon)
        )
        apps.forEach { app ->
            val line = colors.onBackground.copy(alpha = EvenstarDimens.LINE_ALPHA)
            Row(
                Modifier
                    .height(EvenstarDimens.ChipHeight)
                    .drawBehind {
                        val dash = EvenstarDimens.DashLength.toPx()
                        drawRoundRect(
                            line,
                            cornerRadius = CornerRadius(size.height / 2),
                            style = Stroke(
                                EvenstarDimens.DashedBorder.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(dash, dash))
                            )
                        )
                    },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    app.label,
                    color = colors.onBackground,
                    fontSize = EvenstarDimens.ChipTextSize,
                    modifier = Modifier
                        .fillMaxHeight()
                        .combinedClickable(
                            onLongClickLabel = stringResource(R.string.more_actions),
                            onLongClick = { onLongPress(app) }
                        ) { onClick(app.key) }
                        .padding(start = EvenstarDimens.ChipStart)
                        .wrapContentHeight(Alignment.CenterVertically)
                )
                IconButton(onClick = { onAddFavorite(app.key) }) {
                    Icon(
                        EvenstarIcons.Plus,
                        stringResource(R.string.add_favorite, app.label),
                        tint = colors.primary,
                        modifier = Modifier.size(EvenstarDimens.PlusIcon)
                    )
                }
            }
        }
    }
}
