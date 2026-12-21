package app.evenstar.domain.common

import java.time.Instant
import java.time.ZoneId

interface Clock {
    fun now(): Instant

    fun zone(): ZoneId
}
