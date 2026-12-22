package app.evenstar.domain.fakes

import app.evenstar.domain.common.ExternalActions

class RecordingExternalActions : ExternalActions {
    val webSearches = mutableListOf<String>()
    var wellbeingOpened = 0
    val copied = mutableListOf<String>()
    val keywordsOpened = mutableListOf<Pair<String, String>>()
    val contactsOpened = mutableListOf<Long>()
    val texted = mutableListOf<String>()
    val systemSettingsOpened = mutableListOf<String>()
    var appDetailsOpened = 0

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

    override fun openContact(id: Long) {
        contactsOpened += id
    }

    override fun sms(number: String) {
        texted += number
    }

    override fun openSystemSetting(id: String) {
        systemSettingsOpened += id
    }

    override fun openAppDetails() {
        appDetailsOpened++
    }
}
