package app.evenstar.domain.apps

import kotlinx.coroutines.flow.StateFlow

/** Apps lançables de tous les profils, tenues à jour quand on installe ou désinstalle. */
interface AppCatalog {
    val apps: StateFlow<List<InstalledApp>>
}
