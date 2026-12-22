package app.evenstar.domain.fakes

import app.evenstar.domain.common.ExternalActions

class RecordingExternalActions : ExternalActions {
    val webSearches = mutableListOf<String>()
    var wellbeingOpened = 0

    override fun webSearch(query: String) {
        webSearches += query
    }

    override fun openDigitalWellbeing() {
        wellbeingOpened++
    }
}
