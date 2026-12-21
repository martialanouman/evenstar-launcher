package app.evenstar.domain.fakes

import app.evenstar.domain.apps.AppCatalog
import app.evenstar.domain.apps.InstalledApp
import kotlinx.coroutines.flow.MutableStateFlow

class FakeAppCatalog(initial: List<InstalledApp> = emptyList()) : AppCatalog {
    override val apps = MutableStateFlow(initial)
}
