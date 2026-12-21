package app.evenstar.domain.apps

/** Retire d'un stockage tout ce qui concerne un paquet désinstallé. */
fun interface PackageCleaner {
    suspend fun removePackage(pkg: String)
}

class CleanUpUninstalledApp(private vararg val cleaners: PackageCleaner) {
    suspend operator fun invoke(pkg: String) = cleaners.forEach { it.removePackage(pkg) }
}
