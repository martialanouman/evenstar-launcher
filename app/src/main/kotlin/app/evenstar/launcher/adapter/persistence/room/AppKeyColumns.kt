package app.evenstar.launcher.adapter.persistence.room

import androidx.room3.ColumnInfo
import app.evenstar.domain.common.AppKey
import app.evenstar.domain.common.UserProfileKind

/** Clé d'app telle que stockée dans chaque table : `package`, `activity`, `profile`. */
data class AppKeyColumns(
    @ColumnInfo(name = "package") val packageName: String,
    val activity: String,
    val profile: UserProfileKind
) {
    fun toKey() = AppKey(packageName, activity, profile)
}

fun AppKey.toColumns() = AppKeyColumns(packageName, activityName, profile)
