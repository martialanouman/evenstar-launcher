package app.evenstar.domain.home

import app.evenstar.domain.apps.InstalledApp

/** Les 4 places du dock, dans l'ordre d'affichage. */
enum class DockRole { PHONE, MESSAGES, CAMERA, BROWSER }

data class DockApp(val role: DockRole, val app: InstalledApp)

/** App par défaut du système pour chaque rôle (paquet), absente si aucune ne le gère. */
fun interface DefaultDockApps {
    fun packages(): Map<DockRole, String>
}
