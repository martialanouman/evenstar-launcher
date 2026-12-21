package app.evenstar.domain.fakes

import app.evenstar.domain.apps.AppLauncher
import app.evenstar.domain.apps.LaunchOrigin
import app.evenstar.domain.common.AppKey

class RecordingAppLauncher : AppLauncher {
    val launched = mutableListOf<Pair<AppKey, LaunchOrigin>>()

    override fun launch(key: AppKey, origin: LaunchOrigin) {
        launched += key to origin
    }
}
