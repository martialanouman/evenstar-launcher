package app.evenstar.domain.search

import java.text.Normalizer

/** Correspondance façon Raycast, insensible aux accents et à la casse. */
object FuzzyMatcher {
    // Du plus faible au plus fort : le rang sert de score.
    private enum class Match { SUBSEQUENCE, SUBSTRING, INITIALS, PREFIX }

    private val accents = Regex("\\p{Mn}+")
    private val separators = Regex("[^\\p{L}\\p{N}]+")

    /** Plus haut = meilleur ; null si [query] ne correspond pas à [label]. */
    fun score(query: String, label: String): Int? {
        val q = normalize(query.trim()).lowercase()
        val unaccented = normalize(label)
        val l = unaccented.lowercase()
        if (q.isEmpty()) return null
        val match = when {
            l.startsWith(q) -> Match.PREFIX
            initials(unaccented).startsWith(q) -> Match.INITIALS
            q in l -> Match.SUBSTRING
            isSubsequence(q, l) -> Match.SUBSEQUENCE
            else -> return null
        }
        return match.ordinal
    }

    // NFD ne décompose pas les ligatures : « cœur » doit répondre à « coeur ».
    private val ligatures = mapOf("œ" to "oe", "Œ" to "Oe", "æ" to "ae", "Æ" to "Ae")

    private fun normalize(s: String) = ligatures.entries
        .fold(Normalizer.normalize(s, Normalizer.Form.NFD)) { text, (from, to) ->
            text.replace(from, to)
        }
        .replace(accents, "")

    /** Première lettre de chaque mot et majuscules internes : « Google Maps » → gm, « WhatsApp » → wa. */
    private fun initials(label: String) = label.split(separators)
        .flatMap { word ->
            word.filterIndexed { i, c ->
                i == 0 ||
                    c.isUpperCase() &&
                    word[i - 1].isLowerCase()
            }.toList()
        }
        .joinToString("")
        .lowercase()

    private fun isSubsequence(query: String, label: String): Boolean {
        var i = 0
        for (c in label) if (i < query.length && c == query[i]) i++
        return i == query.length
    }
}
