package app.evenstar.launcher.ui.safety

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import app.evenstar.domain.common.AppKey
import app.evenstar.domain.drawer.DrawerContent
import app.evenstar.launcher.R
import app.evenstar.launcher.ui.drawer.DrawerScreen
import app.evenstar.launcher.ui.theme.EvenstarDimens
import app.evenstar.launcher.ui.theme.contrastColor

/** Après une boucle de plantages : le tiroir seul, de quoi changer d'accueil ou réessayer. */
@Composable
fun SafeModeScreen(
    content: DrawerContent,
    onAppClick: (AppKey) -> Unit,
    onHomeSettings: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    val top = WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)
    Column(modifier.fillMaxSize()) {
        Column(
            Modifier
                .fillMaxWidth()
                .background(contrastColor().copy(alpha = EvenstarDimens.DRAWER_SCRIM_ALPHA))
                .windowInsetsPadding(top)
                .padding(EvenstarDimens.DrawerStart),
            verticalArrangement = Arrangement.spacedBy(EvenstarDimens.SafeModeGap)
        ) {
            Text(
                stringResource(R.string.safe_mode_title),
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = EvenstarDimens.AppNameSize
            )
            Text(
                stringResource(R.string.safe_mode_body),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Button(onRetry, Modifier.fillMaxWidth().heightIn(min = EvenstarDimens.TouchTarget)) {
                Text(stringResource(R.string.retry_evenstar))
            }
            OutlinedButton(
                onHomeSettings,
                Modifier.fillMaxWidth().heightIn(min = EvenstarDimens.TouchTarget)
            ) {
                Text(stringResource(R.string.choose_other_home))
            }
        }
        DrawerScreen(
            content,
            onAppClick,
            onClose = null,
            modifier = Modifier.weight(1f).consumeWindowInsets(top)
        )
    }
}
