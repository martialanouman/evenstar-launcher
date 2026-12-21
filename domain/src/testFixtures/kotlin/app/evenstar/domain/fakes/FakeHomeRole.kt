package app.evenstar.domain.fakes

import app.evenstar.domain.apps.HomeRole

class FakeHomeRole(var defaultHome: Boolean = true) : HomeRole {
    override fun isDefaultHome() = defaultHome

    // Android l'accorde avec le rôle.
    override fun hasShortcutHostPermission() = defaultHome
}
