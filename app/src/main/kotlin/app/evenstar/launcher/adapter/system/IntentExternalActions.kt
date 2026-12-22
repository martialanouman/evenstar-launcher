package app.evenstar.launcher.adapter.system

import android.app.SearchManager
import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.ContentUris
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.ContactsContract
import android.provider.Settings
import app.evenstar.domain.common.ExternalActions
import app.evenstar.domain.search.keywords.Keyword
import app.evenstar.launcher.R
import java.net.URLEncoder

class IntentExternalActions(private val context: Context) : ExternalActions {
    override fun webSearch(query: String) {
        try {
            start(Intent(Intent.ACTION_WEB_SEARCH).putExtra(SearchManager.QUERY, query))
        } catch (_: ActivityNotFoundException) {
            // Sans app de recherche (pas d'app Google), le navigateur par défaut fait l'affaire.
            start(Intent(Intent.ACTION_VIEW, Uri.parse(WEB_SEARCH_URL + Uri.encode(query))))
        }
    }

    override fun openDigitalWellbeing() {
        val wellbeing = WELLBEING_SCREENS
            .map { (pkg, activity) -> Intent().setClassName(pkg, activity) }
            // Intent.resolveActivity renverrait le composant explicite sans vérifier qu'il existe.
            .firstOrNull { context.packageManager.resolveActivity(it, 0) != null }
        start(wellbeing ?: Intent(Settings.ACTION_SETTINGS))
    }

    override fun openKeyword(template: String, query: String) {
        val url = template.replace(Keyword.QUERY, URLEncoder.encode(query, Charsets.UTF_8))
        start(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    }

    override fun copyToClipboard(text: String) {
        val label = context.getString(R.string.app_name)
        context.getSystemService(ClipboardManager::class.java)
            .setPrimaryClip(ClipData.newPlainText(label, text))
    }

    override fun openContact(id: Long) = start(
        Intent(
            Intent.ACTION_VIEW,
            ContentUris.withAppendedId(ContactsContract.Contacts.CONTENT_URI, id)
        )
    )

    override fun sms(number: String) =
        start(Intent(Intent.ACTION_SENDTO, Uri.fromParts("smsto", number, null)))

    override fun openSystemSetting(id: String) {
        try {
            start(Intent(id))
        } catch (_: ActivityNotFoundException) {
            // Écran absent de cette version d'Android ou du constructeur.
            start(Intent(Settings.ACTION_SETTINGS))
        }
    }

    override fun openAppDetails() = start(
        Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.fromParts("package", context.packageName, null)
        )
    )

    private fun start(intent: Intent) =
        context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))

    private companion object {
        const val WEB_SEARCH_URL = "https://www.google.com/search?q="

        // ponytail: écrans connus de Samsung et Google ; ajouter ici un autre constructeur au besoin.
        // Samsung : seule entrée exportée (LauncherActivity est un alias désactivé, vérifié sur S24).
        val WELLBEING_SCREENS = listOf(
            "com.samsung.android.forest" to "com.samsung.android.forest.home.DefaultActivity",
            "com.google.android.apps.wellbeing" to
                "com.google.android.apps.wellbeing.settings.TopLevelSettingsActivity"
        )
    }
}
