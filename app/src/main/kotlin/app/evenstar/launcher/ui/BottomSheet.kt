package app.evenstar.launcher.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import app.evenstar.launcher.ui.theme.EvenstarDimens

/**
 * Feuille du bas sur un voile (prototype) : le voile, le retour arrière et « Fermer » la ferment.
 * [modifier] s'applique au contenu, sous les marges (hauteur maximale, défilement…).
 */
@Composable
fun BoxScope.BottomSheet(
    label: String,
    closeLabel: String,
    onDismiss: () -> Unit,
    top: Dp,
    bottom: Dp,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    BackHandler(onBack = onDismiss)
    Box(
        Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = EvenstarDimens.SCRIM_ALPHA))
            .semantics { contentDescription = closeLabel }
            .clickable(role = Role.Button, onClick = onDismiss)
    )
    val shown = remember { MutableTransitionState(false).apply { targetState = true } }
    AnimatedVisibility(
        shown,
        Modifier.align(Alignment.BottomCenter),
        enter = slideInVertically(tween(EvenstarDimens.SHEET_ANIMATION_MILLIS)) { it } +
            fadeIn(tween(EvenstarDimens.SHEET_ANIMATION_MILLIS))
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .background(
                    MaterialTheme.colorScheme.surfaceContainerHigh,
                    RoundedCornerShape(
                        topStart = EvenstarDimens.SheetCorner,
                        topEnd = EvenstarDimens.SheetCorner
                    )
                )
                .semantics { contentDescription = label }
                // Un toucher entre deux lignes ne traverse pas jusqu'au voile.
                .pointerInput(Unit) { detectTapGestures {} }
                .navigationBarsPadding()
                .then(modifier)
                .padding(
                    start = EvenstarDimens.SheetHorizontal,
                    end = EvenstarDimens.SheetHorizontal,
                    top = top,
                    bottom = bottom
                ),
            content = content
        )
    }
}
