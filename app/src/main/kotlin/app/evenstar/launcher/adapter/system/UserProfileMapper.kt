package app.evenstar.launcher.adapter.system

import android.content.pm.LauncherApps
import android.os.Process
import android.os.UserHandle
import app.evenstar.domain.common.UserProfileKind

// ponytail: tout profil autre que le principal devient WORK (profil travail et Dossier sécurisé confondus).
// Distinguer les deux si une même app y est installée deux fois.
class UserProfileMapper(private val launcherApps: LauncherApps) {
    fun kindOf(user: UserHandle): UserProfileKind = user.profileKind()

    fun handleOf(kind: UserProfileKind): UserHandle? = launcherApps.profiles.firstOrNull {
        kindOf(it) ==
            kind
    }
}

fun UserHandle.profileKind(): UserProfileKind =
    if (this == Process.myUserHandle()) UserProfileKind.PERSONAL else UserProfileKind.WORK
