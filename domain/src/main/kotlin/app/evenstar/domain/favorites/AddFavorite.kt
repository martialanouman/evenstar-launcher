package app.evenstar.domain.favorites

import app.evenstar.domain.common.AppKey
import app.evenstar.domain.common.Clock
import app.evenstar.domain.profiles.DEFAULT_PROFILE_ID

class AddFavorite(private val store: FavoriteStore, private val clock: Clock) {
    suspend operator fun invoke(key: AppKey) = store.add(key, DEFAULT_PROFILE_ID, clock.now())
}
