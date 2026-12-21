package app.evenstar.domain.favorites

import app.evenstar.domain.common.AppKey
import java.time.Instant

data class Favorite(val key: AppKey, val profileId: Long, val addedAt: Instant)
