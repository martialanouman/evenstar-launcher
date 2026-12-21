package app.evenstar.launcher.ui.drawer

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import app.evenstar.domain.apps.InstalledApp
import app.evenstar.domain.common.AppKey
import app.evenstar.domain.drawer.DrawerContent
import app.evenstar.launcher.R
import app.evenstar.launcher.ui.theme.EvenstarDimens
import app.evenstar.launcher.ui.theme.EvenstarIcons
import app.evenstar.launcher.ui.theme.contrastColor
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun DrawerScreen(
    content: DrawerContent,
    onAppClick: (AppKey) -> Unit,
    // null : pas de retour possible (écran de secours).
    onClose: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    if (onClose != null) BackHandler(onBack = onClose)
    val colors = MaterialTheme.colorScheme
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    // Rang de chaque lettre dans la liste : récents d'abord, puis un en-tête et les apps par section.
    val letterIndex = remember(content) {
        var index = if (content.recents.isEmpty()) 0 else 1 + content.recents.size
        content.sections.associate { section ->
            (section.letter to index).also {
                index +=
                    1 + section.apps.size
            }
        }
    }
    var bubble by remember { mutableStateOf<Char?>(null) }
    var railPressed by remember { mutableStateOf(false) }
    LaunchedEffect(railPressed) {
        if (!railPressed) {
            delay(EvenstarDimens.BUBBLE_LINGER_MILLIS)
            bubble = null
        }
    }

    Box(
        modifier
            .fillMaxSize()
            .background(contrastColor().copy(alpha = EvenstarDimens.DRAWER_SCRIM_ALPHA))
            .safeDrawingPadding()
    ) {
        Column(Modifier.padding(start = EvenstarDimens.DrawerStart)) {
            if (onClose != null) {
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.size(
                        EvenstarDimens.BackButtonWidth,
                        EvenstarDimens.BackButtonHeight
                    )
                ) {
                    Icon(
                        EvenstarIcons.ChevronLeft,
                        stringResource(R.string.back_to_home),
                        tint = colors.onBackground
                    )
                }
            }
            LazyColumn(
                state = listState,
                modifier = Modifier.padding(end = EvenstarDimens.RailWidth)
            ) {
                if (content.recents.isNotEmpty()) {
                    item(key = RECENTS_KEY) { SectionHeader(stringResource(R.string.recents)) }
                    items(content.recents, key = { RECENTS_KEY + it.key }) { app ->
                        AppRow(app, onAppClick)
                    }
                }
                content.sections.forEach { section ->
                    item(key = section.letter) { SectionHeader(section.letter.toString()) }
                    items(section.apps, key = {
                        it.key.toString()
                    }) { app -> AppRow(app, onAppClick) }
                }
            }
        }
        LetterRail(
            present = letterIndex.keys,
            onLetter = { letter ->
                bubble = letter
                railPressed = true
                letterIndex[letter]?.let { scope.launch { listState.scrollToItem(it) } }
            },
            onRelease = { railPressed = false },
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = EvenstarDimens.BackButtonHeight, bottom = EvenstarDimens.RailBottom)
        )
        bubble?.let {
            LetterBubble(
                it,
                Modifier.align(Alignment.CenterEnd).padding(end = EvenstarDimens.BubbleEnd)
            )
        }
    }
}

private const val RECENTS_KEY = "recent:"

@Composable
private fun SectionHeader(title: String) {
    Text(
        title,
        color = MaterialTheme.colorScheme.primary,
        fontSize = EvenstarDimens.SectionLetterSize,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = EvenstarDimens.SectionLetterSpacing,
        modifier = Modifier.padding(
            top = EvenstarDimens.SectionLetterTop,
            bottom = EvenstarDimens.SectionLetterBottom
        )
    )
}

@Composable
private fun AppRow(app: InstalledApp, onAppClick: (AppKey) -> Unit) {
    Text(
        app.label,
        color = MaterialTheme.colorScheme.onBackground,
        fontSize = EvenstarDimens.AppNameSize,
        letterSpacing = EvenstarDimens.AppNameSpacing,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = EvenstarDimens.TouchTarget)
            .clickable { onAppClick(app.key) }
            .wrapContentHeight(Alignment.CenterVertically)
    )
}

@Composable
private fun LetterBubble(letter: Char, modifier: Modifier = Modifier) {
    Box(
        modifier
            .size(EvenstarDimens.BubbleSize)
            .background(MaterialTheme.colorScheme.primary, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            letter.toString(),
            color = contrastColor(),
            fontSize = EvenstarDimens.BubbleLetterSize,
            fontWeight = FontWeight.SemiBold
        )
    }
}
