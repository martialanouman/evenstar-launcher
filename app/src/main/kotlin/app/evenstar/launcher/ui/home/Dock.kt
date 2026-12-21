package app.evenstar.launcher.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import app.evenstar.domain.apps.InstalledApp
import app.evenstar.domain.common.AppKey
import app.evenstar.domain.common.EvenstarRules
import app.evenstar.domain.home.DockApp
import app.evenstar.domain.home.DockRole
import app.evenstar.launcher.R
import app.evenstar.launcher.ui.theme.EvenstarDimens
import app.evenstar.launcher.ui.theme.EvenstarIcons

/** Téléphone, messages, appareil photo, navigateur ; centrés à écart fixe sur grand écran. */
@Composable
fun Dock(
    apps: List<DockApp>,
    onClick: (AppKey) -> Unit,
    onLongPress: (InstalledApp) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val wide = maxWidth >= EvenstarDimens.WideWidth
        Row(
            Modifier
                .fillMaxWidth()
                .height(EvenstarRules.DOCK_ROW_HEIGHT_DP.dp)
                .padding(
                    start = EvenstarDimens.DockPadding,
                    end = EvenstarDimens.DockPadding,
                    top = EvenstarDimens.DockPadding
                ),
            horizontalArrangement = if (wide) {
                Arrangement.spacedBy(EvenstarDimens.DockWideGap, Alignment.CenterHorizontally)
            } else {
                Arrangement.SpaceBetween
            }
        ) {
            apps.forEach { dock ->
                Box(
                    Modifier
                        .size(EvenstarDimens.DockButton)
                        .clip(CircleShape)
                        .border(
                            BorderStroke(
                                EvenstarDimens.DockBorder,
                                colors.onBackground.copy(alpha = EvenstarDimens.LINE_ALPHA)
                            ),
                            CircleShape
                        )
                        .combinedClickable(
                            role = Role.Button,
                            onLongClickLabel = stringResource(R.string.more_actions),
                            onLongClick = { onLongPress(dock.app) }
                        ) { onClick(dock.app.key) },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(dock.role.icon, dock.app.label, tint = colors.onBackground)
                }
            }
        }
    }
}

private val DockRole.icon
    get() = when (this) {
        DockRole.PHONE -> EvenstarIcons.Phone
        DockRole.MESSAGES -> EvenstarIcons.Message
        DockRole.CAMERA -> EvenstarIcons.Camera
        DockRole.BROWSER -> EvenstarIcons.Globe
    }
