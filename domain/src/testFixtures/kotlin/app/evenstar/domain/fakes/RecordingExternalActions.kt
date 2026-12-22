package app.evenstar.domain.fakes

import app.evenstar.domain.common.ExternalActions

class RecordingExternalActions : ExternalActions {
    val webSearches = mutableListOf<String>()
    var wellbeingOpened = 0
    val copied = mutableListOf<String>()
    val keywordsOpened = mutableListOf<Pair<String, String>>()

    override fun webSearch(query: String) {
        webSearches += query
    }

    override fun openDigitalWellbeing() {
        wellbeingOpened++
    }

    override fun openKeyword(template: String, query: String) {
        keywordsOpened += template to query
    }

    override fun copyToClipboard(text: String) {
        copied += text
    }
}
