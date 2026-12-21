package app.evenstar.domain.usage

import app.evenstar.domain.common.AppKey
import java.time.Instant

data class LaunchEvent(val key: AppKey, val at: Instant)
