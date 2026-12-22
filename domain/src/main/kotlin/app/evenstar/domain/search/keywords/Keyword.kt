package app.evenstar.domain.search.keywords

/** « y lofi » ouvre [template] avec `{q}` remplacé par « lofi » (encodé par l'adaptateur). */
data class Keyword(val keyword: String, val template: String, val label: String) {
    companion object {
        const val QUERY = "{q}"
        private val WEB = Regex("^https?://\\S+$", RegexOption.IGNORE_CASE)

        /** null si invalide : mot-clé sans espace, nom non vide, URL http(s) contenant `{q}`. */
        fun of(keyword: String, template: String, label: String): Keyword? {
            val word = keyword.trim().lowercase()
            val url = template.trim()
            val valid = word.isNotEmpty() &&
                word.none(Char::isWhitespace) &&
                label.isNotBlank() &&
                url.matches(WEB) &&
                QUERY in url
            return if (valid) Keyword(word, url, label.trim()) else null
        }
    }
}
