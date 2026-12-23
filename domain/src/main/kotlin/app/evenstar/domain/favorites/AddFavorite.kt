package app.evenstar.domain.favorites

import app.evenstar.domain.common.AppKey
import app.evenstar.domain.common.Clock
import app.evenstar.domain.profiles.ActiveProfile

class AddFavorite(
    private val store: FavoriteStore,
    private val clock: Clock,
    private val active: ActiveProfile
) {
    suspend operator fun invoke(key: AppKey) = store.add(key, active.id(), clock.now())
}
