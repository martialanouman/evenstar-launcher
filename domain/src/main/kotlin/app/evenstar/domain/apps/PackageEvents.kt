package app.evenstar.domain.apps

import kotlinx.coroutines.flow.Flow

interface PackageEvents {
    val removedPackages: Flow<String>
}
