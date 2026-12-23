package app.evenstar.launcher.adapter.persistence.room

import app.evenstar.domain.profiles.FavoriteProfile
import app.evenstar.domain.profiles.ProfileStore
import java.time.DayOfWeek
import java.time.LocalTime
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomProfileStore(private val dao: ProfileDao) : ProfileStore {
    override fun profiles(): Flow<List<FavoriteProfile>> = dao.profiles().map { rows ->
        rows.map {
            FavoriteProfile(
                it.id,
                it.name,
                DayOfWeek.entries.filter { day -> it.days and day.bit() != 0 }.toSet(),
                LocalTime.MIDNIGHT.plusMinutes(it.startMinute.toLong()),
                LocalTime.MIDNIGHT.plusMinutes(it.endMinute.toLong()),
                it.enabled
            )
        }
    }

    override suspend fun save(profile: FavoriteProfile): Long {
        val row = FavoriteProfileEntity(
            profile.id,
            profile.name,
            profile.days.fold(0) { mask, day -> mask or day.bit() },
            profile.start.toMinuteOfDay(),
            profile.end.toMinuteOfDay(),
            profile.enabled
        )
        val inserted = dao.upsert(row)
        return if (profile.id == 0L) inserted else profile.id
    }

    override suspend fun delete(id: Long) = dao.delete(id)

    /** Lundi = bit 0, comme la colonne `days`. */
    private fun DayOfWeek.bit() = 1 shl (value - 1)

    private fun LocalTime.toMinuteOfDay() = toSecondOfDay() / SECONDS_PER_MINUTE

    private companion object {
        const val SECONDS_PER_MINUTE = 60
    }
}
