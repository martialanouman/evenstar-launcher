package app.evenstar.launcher.ui.profiles

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.evenstar.domain.apps.AppCatalog
import app.evenstar.domain.apps.InstalledApp
import app.evenstar.domain.common.AppKey
import app.evenstar.domain.common.FrenchCollation
import app.evenstar.domain.favorites.FavoriteStore
import app.evenstar.domain.profiles.ActiveProfile
import app.evenstar.domain.profiles.DEFAULT_PROFILE_ID
import app.evenstar.domain.profiles.FavoriteProfile
import app.evenstar.domain.profiles.ProfileStore
import app.evenstar.domain.profiles.SaveProfile
import app.evenstar.launcher.ui.WhileUiSubscribed
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Un profil et ses favoris installés, dans l'ordre où ils ont été ajoutés. */
data class ProfileRow(val profile: FavoriteProfile, val favorites: List<InstalledApp>)

data class ProfilesUiState(
    val rows: List<ProfileRow> = emptyList(),
    val activeId: Long? = null,
    val automatic: Boolean = true
) {
    /** Puces proposées dans un profil : les favoris de tous les profils. */
    val candidates: List<InstalledApp>
        get() = rows.flatMap { it.favorites }.distinctBy { it.key }
            .sortedWith(compareBy(FrenchCollation.comparator) { it.label })
}

@OptIn(ExperimentalCoroutinesApi::class)
class ProfilesViewModel(
    private val store: ProfileStore,
    favorites: FavoriteStore,
    catalog: AppCatalog,
    private val active: ActiveProfile,
    private val save: SaveProfile
) : ViewModel() {
    private val rows = store.profiles().flatMapLatest { profiles ->
        combine(profiles.map { p -> favorites.favorites(p.id).map { p to it } }) { it.toList() }
    }.combine(catalog.apps) { profiles, apps ->
        val byKey = apps.associateBy { it.key }
        profiles.map { (profile, favs) -> ProfileRow(profile, favs.mapNotNull { byKey[it.key] }) }
    }

    val state: StateFlow<ProfilesUiState> =
        combine(rows, active.profile, active.automatic) { rows, profile, automatic ->
            ProfilesUiState(rows, profile.id, automatic)
        }.stateIn(viewModelScope, WhileUiSubscribed, ProfilesUiState())

    fun onChoose(id: Long) {
        viewModelScope.launch { active.choose(id) }
    }

    fun onAutomatic(on: Boolean) {
        viewModelScope.launch { active.setAutomatic(on) }
    }

    fun onSave(profile: FavoriteProfile, favoriteKeys: Set<AppKey>) {
        viewModelScope.launch { save(profile, favoriteKeys) }
    }

    /** Le profil par défaut sert de repli : il ne se supprime pas. */
    fun onDelete(id: Long) {
        if (id == DEFAULT_PROFILE_ID) return
        viewModelScope.launch { store.delete(id) }
    }
}
