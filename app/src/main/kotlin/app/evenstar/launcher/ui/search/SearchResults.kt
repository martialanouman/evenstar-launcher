package app.evenstar.launcher.ui.search

import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import app.evenstar.domain.apps.InstalledApp
import app.evenstar.domain.search.AppResult
import app.evenstar.domain.search.CalcResult
import app.evenstar.domain.search.ContactResult
import app.evenstar.domain.search.ConversionResult
import app.evenstar.domain.search.HistoryResult
import app.evenstar.domain.search.KeywordResult
import app.evenstar.domain.search.SearchResult
import app.evenstar.domain.search.SearchSection
import app.evenstar.domain.search.SectionResults
import app.evenstar.domain.search.SystemSettingResult
import app.evenstar.domain.search.WebResult
import app.evenstar.domain.search.contacts.Contact
import app.evenstar.launcher.R
import app.evenstar.launcher.ui.theme.EvenstarDimens
import app.evenstar.launcher.ui.theme.EvenstarIcons

/** Champ de recherche du tiroir : prend le focus et ouvre le clavier dès l'affichage. */
@Composable
fun SearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { focus.requestFocus() }
    val style = TextStyle(
        color = colors.onBackground,
        fontSize = EvenstarDimens.SearchTextSize,
        fontWeight = FontWeight.Light,
        letterSpacing = EvenstarDimens.SearchTextSpacing
    )
    val label = stringResource(R.string.search_label)
    // Texte remplacé de l'extérieur (recherche passée) : curseur à la fin, pas au début.
    var value by remember { mutableStateOf(TextFieldValue(query, TextRange(query.length))) }
    if (value.text != query) value = TextFieldValue(query, TextRange(query.length))
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        BasicTextField(
            value = value,
            onValueChange = {
                value = it
                if (it.text != query) onQueryChange(it.text)
            },
            singleLine = true,
            textStyle = style,
            cursorBrush = SolidColor(colors.primary),
            keyboardOptions = KeyboardOptions(autoCorrectEnabled = false, imeAction = ImeAction.Go),
            keyboardActions = KeyboardActions(onGo = { onSubmit() }),
            modifier = Modifier
                .weight(1f)
                .focusRequester(focus)
                .semantics { contentDescription = label },
            decorationBox = { field ->
                Box(contentAlignment = Alignment.CenterStart) {
                    if (query.isEmpty()) {
                        Text(
                            stringResource(R.string.search_hint),
                            style = style.copy(color = colors.onSurfaceVariant)
                        )
                    }
                    field()
                }
            }
        )
        if (query.isNotEmpty()) {
            IconButton(onClick = { onQueryChange("") }) {
                Icon(
                    EvenstarIcons.Close,
                    stringResource(R.string.clear_search),
                    tint = colors.onSurfaceVariant
                )
            }
        }
    }
}

/** Résultats groupés par section ; le premier, mis en avant, part avec Entrée. */
@Composable
fun SearchResults(
    sections: List<SectionResults>,
    onResultClick: (SearchResult) -> Unit,
    onLongPress: ((InstalledApp) -> Unit)?,
    onMessage: (Contact) -> Unit,
    modifier: Modifier = Modifier
) {
    val first = sections.firstOrNull()?.results?.firstOrNull()
    LazyColumn(modifier) {
        sections.forEach { section ->
            item(key = section.section) { SectionTitle(section.section) }
            items(section.results, key = ::resultKey) { result ->
                ResultRow(result, result == first, onResultClick, onLongPress, onMessage)
            }
        }
    }
}

private fun resultKey(result: SearchResult): String = when (result) {
    is AppResult -> result.app.key.toString()
    is WebResult -> "web"
    is CalcResult -> "calc"
    is ConversionResult -> "conversion"
    is KeywordResult -> "keyword"
    is HistoryResult -> "history:" + result.text
    is ContactResult -> "contact:" + result.contact.name + result.contact.phone
    is SystemSettingResult -> "setting:" + result.entry.id
}

@Composable
private fun SectionTitle(section: SearchSection) {
    Text(
        stringResource(
            when (section) {
                SearchSection.HISTORY -> R.string.search_section_history
                SearchSection.CALC -> R.string.search_section_calc
                SearchSection.KEYWORDS -> R.string.search_section_keywords
                SearchSection.APPS -> R.string.search_section_apps
                SearchSection.CONTACTS -> R.string.search_section_contacts
                SearchSection.SETTINGS -> R.string.search_section_settings
                SearchSection.WEB -> R.string.search_section_web
            }
        ),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        fontSize = EvenstarDimens.CaptionSize,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = EvenstarDimens.SectionLetterSpacing,
        modifier = Modifier.padding(
            start = EvenstarDimens.ResultPadding,
            top = EvenstarDimens.SectionLetterTop,
            bottom = EvenstarDimens.SectionLetterBottom
        )
    )
}

@Composable
private fun ResultRow(
    result: SearchResult,
    highlighted: Boolean,
    onResultClick: (SearchResult) -> Unit,
    onLongPress: ((InstalledApp) -> Unit)?,
    onMessage: (Contact) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val app = (result as? AppResult)?.app
    val name = when (result) {
        is AppResult -> result.app.label
        is WebResult -> stringResource(R.string.search_web, result.query)
        is KeywordResult ->
            stringResource(R.string.search_keyword, result.keyword.label, result.query)
        is HistoryResult -> result.text
        is CalcResult -> stringResource(R.string.search_calc, formatNumber(result.value))
        is ConversionResult -> with(result.conversion) {
            stringResource(R.string.search_conversion, formatNumber(this.result), to.symbol)
        }
        is ContactResult -> result.contact.name
        is SystemSettingResult -> result.entry.label
    }
    val glyph = when (result) {
        is AppResult -> result.app.label.take(1).uppercase()
        is WebResult, is HistoryResult -> null
        is KeywordResult -> result.keyword.keyword
        is CalcResult, is ConversionResult -> stringResource(R.string.search_calc_glyph)
        is ContactResult -> initials(result.contact.name)
        is SystemSettingResult -> result.entry.label.take(1).uppercase()
    }
    val contact = (result as? ContactResult)?.contact
    val longPress = app?.let { onLongPress }
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = EvenstarDimens.ResultRow)
            .clip(RoundedCornerShape(EvenstarDimens.ResultCorner))
            .background(
                if (highlighted) {
                    colors.onBackground.copy(alpha = EvenstarDimens.HIGHLIGHT_ALPHA)
                } else {
                    Color.Transparent
                }
            )
            .combinedClickable(
                onLongClickLabel = longPress?.let { stringResource(R.string.more_actions) },
                onLongClick = longPress?.let { { it(app) } }
            ) { onResultClick(result) }
            .padding(start = EvenstarDimens.ResultPadding),
        horizontalArrangement = Arrangement.spacedBy(EvenstarDimens.ResultGap),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(EvenstarDimens.ResultGlyph)
                .background(
                    colors.surfaceVariant,
                    RoundedCornerShape(EvenstarDimens.ResultGlyphCorner)
                ),
            contentAlignment = Alignment.Center
        ) {
            if (glyph != null) {
                Text(
                    glyph,
                    color = colors.onBackground,
                    fontWeight = FontWeight.SemiBold
                )
            } else {
                Icon(
                    EvenstarIcons.Globe,
                    null,
                    tint = colors.onBackground,
                    modifier = Modifier.size(EvenstarDimens.StarIcon)
                )
            }
        }
        Text(
            name,
            color = colors.onBackground,
            fontSize = EvenstarDimens.ResultNameSize,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (contact != null) {
            IconButton(onClick = { onMessage(contact) }) {
                Icon(
                    EvenstarIcons.Message,
                    stringResource(R.string.search_sms, contact.name),
                    tint = colors.onSurfaceVariant
                )
            }
        }
        if (app != null && longPress != null) {
            IconButton(onClick = { longPress(app) }) {
                Icon(
                    EvenstarIcons.More,
                    stringResource(R.string.search_actions, app.label),
                    tint = colors.onSurfaceVariant
                )
            }
        }
    }
}

/** « Awa Koné » → AK : deux premières initiales au plus. */
private fun initials(name: String) = name.split(' ')
    .filter { it.isNotBlank() }
    .take(MAX_INITIALS)
    .joinToString("") { it.take(1).uppercase() }

private const val MAX_INITIALS = 2
