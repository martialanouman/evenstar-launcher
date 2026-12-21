package app.evenstar.launcher.ui.longpress

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import app.evenstar.domain.apps.AppShortcut
import app.evenstar.launcher.R
import app.evenstar.launcher.ui.theme.EvenstarDimens

/** Actions de la feuille, dans l'ordre du prototype. */
data class LongPressActions(
    val onDismiss: () -> Unit,
    val onShortcut: (AppShortcut) -> Unit,
    val onToggleFavorite: () -> Unit,
    val onAppInfo: () -> Unit,
    val onUninstall: () -> Unit
)

@Composable
fun BoxScope.LongPressSheet(state: LongPressUiState, actions: LongPressActions) {
    BackHandler(onBack = actions.onDismiss)
    val colors = MaterialTheme.colorScheme
    val closeLabel = stringResource(R.string.close_menu)
    Box(
        Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = EvenstarDimens.SCRIM_ALPHA))
            .semantics { contentDescription = closeLabel }
            .clickable(role = Role.Button, onClick = actions.onDismiss)
    )
    val shown = remember { MutableTransitionState(false).apply { targetState = true } }
    AnimatedVisibility(
        shown,
        Modifier.align(Alignment.BottomCenter),
        enter = slideInVertically(tween(EvenstarDimens.SHEET_ANIMATION_MILLIS)) { it } +
            fadeIn(tween(EvenstarDimens.SHEET_ANIMATION_MILLIS))
    ) {
        val label = stringResource(R.string.long_press_menu, state.app.label)
        Column(
            Modifier
                .fillMaxWidth()
                .background(
                    colors.surfaceContainerHigh,
                    RoundedCornerShape(
                        topStart = EvenstarDimens.SheetCorner,
                        topEnd = EvenstarDimens.SheetCorner
                    )
                )
                .semantics { contentDescription = label }
                // Un toucher entre deux lignes ne traverse pas jusqu'au voile.
                .pointerInput(Unit) { detectTapGestures {} }
                .navigationBarsPadding()
                .padding(
                    start = EvenstarDimens.SheetHorizontal,
                    end = EvenstarDimens.SheetHorizontal,
                    top = EvenstarDimens.SheetTop,
                    bottom = EvenstarDimens.SheetBottom
                )
        ) {
            Header(state.app.label)
            state.menu.shortcuts.forEach { MenuRow(it.label) { actions.onShortcut(it) } }
            val favoriteLabel = if (state.menu.isFavorite) {
                R.string.remove_from_favorites
            } else {
                R.string.add_to_favorites
            }
            MenuRow(stringResource(favoriteLabel), actions.onToggleFavorite)
            MenuRow(stringResource(R.string.app_info), actions.onAppInfo)
            if (state.menu.canUninstall) {
                MenuRow(
                    stringResource(R.string.uninstall),
                    actions.onUninstall
                )
            }
        }
    }
}

@Composable
private fun Header(label: String) {
    val colors = MaterialTheme.colorScheme
    Row(
        Modifier.padding(bottom = EvenstarDimens.SheetHeaderBottom),
        horizontalArrangement = Arrangement.spacedBy(EvenstarDimens.SheetHeaderGap),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(EvenstarDimens.SheetInitialBox)
                .background(
                    colors.surfaceVariant,
                    RoundedCornerShape(EvenstarDimens.SheetInitialCorner)
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                label.take(1).uppercase(),
                color = colors.onBackground,
                fontSize = EvenstarDimens.SheetInitialSize,
                fontWeight = FontWeight.SemiBold
            )
        }
        Text(
            label,
            color = colors.onBackground,
            fontSize = EvenstarDimens.SheetTitleSize,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun MenuRow(label: String, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    HorizontalDivider(thickness = EvenstarDimens.SheetDivider, color = colors.surfaceVariant)
    Text(
        label,
        color = colors.onBackground,
        fontSize = EvenstarDimens.SheetRowSize,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = EvenstarDimens.SheetRow)
            .clickable(role = Role.Button, onClick = onClick)
            .wrapContentHeight(Alignment.CenterVertically)
    )
}
