package app.evenstar.launcher.ui.drawer

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import app.evenstar.domain.apps.InstalledApp
import app.evenstar.domain.common.AppKey
import app.evenstar.domain.drawer.DrawerContent
import app.evenstar.domain.search.HistoryResult
import app.evenstar.domain.search.SearchResult
import app.evenstar.domain.search.SectionResults
import app.evenstar.domain.search.contacts.Contact
import app.evenstar.launcher.R
import app.evenstar.launcher.ui.search.SearchField
import app.evenstar.launcher.ui.search.SearchResults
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
    modifier: Modifier = Modifier,
    favorites: Set<AppKey> = emptySet(),
    // null : pas d'étoile (écran de secours).
    onToggleFavorite: ((AppKey) -> Unit)? = null,
    // null : pas de menu (écran de secours).
    onLongPress: ((InstalledApp) -> Unit)? = null,
    // null : pas de recherche (écran de secours).
    search: DrawerSearch? = null
) {
    // Vide à chaque ouverture : le ViewModel repart d'une saisie vierge.
    var query by rememberSaveable { mutableStateOf("") }
    LaunchedEffect(Unit) { search?.onQueryChange(query) }
    val searching = search?.takeIf { query.isNotBlank() }
    val row: @Composable (InstalledApp) -> Unit = { app ->
        AppRow(app, app.key in favorites, onAppClick, onToggleFavorite, onLongPress)
    }
    if (onClose != null) BackHandler(onBack = onClose)
    val colors = MaterialTheme.colorScheme
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    // Rang de chaque lettre dans la liste : récents d'abord, puis un en-tête et les apps par section.
    // Champ vide : seules les recherches passées peuvent sortir.
    val history = search?.takeIf { query.isBlank() }?.results.orEmpty()
        .flatMap { it.results }
        .filterIsInstance<HistoryResult>()
    val letterIndex = remember(content, history.size) {
        var index = (if (history.isEmpty()) 0 else 1 + history.size) +
            (if (content.recents.isEmpty()) 0 else 1 + content.recents.size)
        content.sections.associate { section ->
            (section.letter to index).also {
                index +=
                    1 + section.apps.size
            }
        }
    }
    // L'historique arrive après la liste : sans ça, elle resterait ancrée sous lui, hors de vue.
    LaunchedEffect(history) { if (history.isNotEmpty()) listState.scrollToItem(0) }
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
            Row(verticalAlignment = Alignment.CenterVertically) {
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
                if (search != null) {
                    SearchField(
                        query,
                        onQueryChange = {
                            query = it
                            search.onQueryChange(it)
                        },
                        onSubmit = search.onSubmit,
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = EvenstarDimens.ResultPadding)
                    )
                }
            }
            if (searching != null) {
                SearchResults(
                    searching.results,
                    searching.onResultClick,
                    onLongPress,
                    searching.onMessage,
                    Modifier.padding(end = EvenstarDimens.DrawerStart)
                )
                return@Column
            }
            LazyColumn(
                state = listState,
                modifier = Modifier.padding(end = EvenstarDimens.RailWidth)
            ) {
                if (history.isNotEmpty()) {
                    item(key = HISTORY_KEY) {
                        SectionHeader(stringResource(R.string.search_section_history))
                    }
                    items(history, key = { HISTORY_KEY + it.text }) { past ->
                        HistoryRow(past.text) {
                            query = past.text
                            search?.onQueryChange(past.text)
                        }
                    }
                }
                if (content.recents.isNotEmpty()) {
                    item(key = RECENTS_KEY) { SectionHeader(stringResource(R.string.recents)) }
                    items(content.recents, key = { RECENTS_KEY + it.key }) { row(it) }
                }
                content.sections.forEach { section ->
                    item(key = section.letter) { SectionHeader(section.letter.toString()) }
                    items(section.apps, key = {
                        it.key.toString()
                    }) { row(it) }
                }
            }
        }
        if (searching != null) return@Box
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

/** Recherche intégrée au tiroir : dès la première lettre, les résultats remplacent la liste A-Z. */
class DrawerSearch(
    val results: List<SectionResults>,
    val onQueryChange: (String) -> Unit,
    val onResultClick: (SearchResult) -> Unit,
    val onSubmit: () -> Unit,
    val onMessage: (Contact) -> Unit = {}
)

private const val RECENTS_KEY = "recent:"
private const val HISTORY_KEY = "history:"

@Composable
private fun HistoryRow(text: String, onClick: () -> Unit) {
    Text(
        text,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        fontSize = EvenstarDimens.AppNameSize,
        letterSpacing = EvenstarDimens.AppNameSpacing,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = EvenstarDimens.TouchTarget)
            .clickable(onClick = onClick)
            .wrapContentHeight(Alignment.CenterVertically)
    )
}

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
private fun AppRow(
    app: InstalledApp,
    favorite: Boolean,
    onAppClick: (AppKey) -> Unit,
    onToggleFavorite: ((AppKey) -> Unit)?,
    onLongPress: ((InstalledApp) -> Unit)?
) {
    val colors = MaterialTheme.colorScheme
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            app.label,
            color = colors.onBackground,
            fontSize = EvenstarDimens.AppNameSize,
            letterSpacing = EvenstarDimens.AppNameSpacing,
            modifier = Modifier
                .weight(1f)
                .heightIn(min = EvenstarDimens.TouchTarget)
                .combinedClickable(
                    onLongClickLabel = onLongPress?.let { stringResource(R.string.more_actions) },
                    onLongClick = onLongPress?.let { { it(app) } }
                ) { onAppClick(app.key) }
                .wrapContentHeight(Alignment.CenterVertically)
        )
        if (onToggleFavorite != null) {
            IconButton(onClick = { onToggleFavorite(app.key) }) {
                Icon(
                    if (favorite) EvenstarIcons.Star else EvenstarIcons.StarOutline,
                    stringResource(
                        if (favorite) R.string.remove_favorite else R.string.add_favorite,
                        app.label
                    ),
                    tint = if (favorite) colors.primary else colors.onSurfaceVariant,
                    modifier = Modifier.size(EvenstarDimens.StarIcon)
                )
            }
        }
    }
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
