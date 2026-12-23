package app.evenstar.domain.profiles

import kotlinx.coroutines.flow.Flow

/** Profils de favoris, par id croissant ; le profil par défaut existe toujours. */
interface ProfileStore {
    fun profiles(): Flow<List<FavoriteProfile>>

    /** Id 0 : nouveau profil. Rend l'id du profil enregistré. */
    suspend fun save(profile: FavoriteProfile): Long

    /** Retire aussi les favoris du profil. */
    suspend fun delete(id: Long)
}
