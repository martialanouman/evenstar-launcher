package app.evenstar.domain.common

/** Profil Android d'une app, sans l'identifiant numérique qui change d'un téléphone à l'autre. */
enum class UserProfileKind { PERSONAL, WORK }

data class AppKey(val packageName: String, val activityName: String, val profile: UserProfileKind)
