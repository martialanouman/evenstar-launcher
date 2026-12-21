package app.evenstar.launcher.di

import app.evenstar.domain.common.Clock
import app.evenstar.launcher.adapter.system.SystemClock

/** Racine de composition : seul endroit qui connaît les classes concrètes. */
class AppContainer {
    val clock: Clock = SystemClock()
}
