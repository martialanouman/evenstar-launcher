package app.evenstar.domain.favorites

import app.evenstar.domain.common.AppKey
import app.evenstar.domain.common.EvenstarRules
import app.evenstar.domain.profiles.ActiveProfile
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Retire un favori après [EvenstarRules.UNDO_WINDOW], sauf si [undo] est appelé avant. */
class RemoveFavorite(
    private val store: FavoriteStore,
    private val active: ActiveProfile,
    private val scope: CoroutineScope
) {
    private val _pending = MutableStateFlow<AppKey?>(null)

    /** Favori en attente de retrait : l'interface le masque déjà et propose « Annuler ». */
    val pending: StateFlow<AppKey?> = _pending.asStateFlow()
    private var job: Job? = null

    operator fun invoke(key: AppKey) {
        // Un retrait précédent encore en attente suit son cours : seul le dernier est annulable.
        _pending.value = key
        job = scope.launch {
            val profileId = active.id()
            delay(EvenstarRules.UNDO_WINDOW.toMillis())
            store.remove(key, profileId)
            _pending.compareAndSet(key, null)
        }
    }

    fun undo() {
        job?.cancel()
        _pending.value = null
    }
}
