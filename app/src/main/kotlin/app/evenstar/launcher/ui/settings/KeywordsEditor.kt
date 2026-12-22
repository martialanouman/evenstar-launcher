package app.evenstar.launcher.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import app.evenstar.domain.search.keywords.Keyword
import app.evenstar.launcher.R
import app.evenstar.launcher.ui.theme.EvenstarDimens
import app.evenstar.launcher.ui.theme.EvenstarIcons

/** Mots-clés de recherche : liste avec suppression, puis ajout (même mot-clé = remplacement). */
@Composable
fun KeywordsEditor(
    keywords: List<Keyword>,
    onAdd: (keyword: String, template: String, label: String) -> Boolean,
    onDelete: (String) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    keywords.forEach { keyword ->
        Row(
            Modifier.fillMaxWidth().heightIn(min = EvenstarDimens.TouchTarget),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                keyword.keyword,
                color = colors.primary,
                fontSize = EvenstarDimens.SheetRowSize,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.width(EvenstarDimens.KeywordWidth)
            )
            Text(
                keyword.label,
                color = colors.onBackground,
                fontSize = EvenstarDimens.SheetRowSize,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = { onDelete(keyword.keyword) }) {
                Icon(
                    EvenstarIcons.Close,
                    stringResource(R.string.delete_keyword, keyword.keyword),
                    tint = colors.onSurfaceVariant
                )
            }
        }
    }
    var word by rememberSaveable { mutableStateOf("") }
    var label by rememberSaveable { mutableStateOf("") }
    var template by rememberSaveable { mutableStateOf("") }
    Column(verticalArrangement = Arrangement.spacedBy(EvenstarDimens.SegmentGap)) {
        Row(horizontalArrangement = Arrangement.spacedBy(EvenstarDimens.SegmentGap)) {
            OutlinedTextField(
                word,
                { word = it },
                label = { Text(stringResource(R.string.keyword)) },
                singleLine = true,
                modifier = Modifier.width(EvenstarDimens.KeywordFieldWidth)
            )
            OutlinedTextField(
                label,
                { label = it },
                label = { Text(stringResource(R.string.keyword_label)) },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
        }
        OutlinedTextField(
            template,
            { template = it },
            label = { Text(stringResource(R.string.keyword_template)) },
            placeholder = { Text(KEYWORD_EXAMPLE) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
            modifier = Modifier.fillMaxWidth()
        )
        TextButton(
            onClick = {
                if (onAdd(word, template, label)) {
                    word = ""
                    label = ""
                    template = ""
                }
            },
            enabled = Keyword.of(word, template, label) != null,
            modifier = Modifier.align(Alignment.End)
        ) {
            Text(stringResource(R.string.add_keyword))
        }
    }
}

private const val KEYWORD_EXAMPLE = "https://www.google.com/search?q={q}"
