package app.evenstar.domain.home

import app.evenstar.domain.common.EvenstarRules

/** Dock affiché seulement s'il reste la place d'au moins 6 favoris une fois le dock posé. */
class DockSelection {
    operator fun invoke(
        dock: List<DockApp>,
        capacityWithDock: Int,
        enabled: Boolean
    ): List<DockApp>? = dock.takeIf {
        enabled &&
            it.isNotEmpty() &&
            capacityWithDock >= EvenstarRules.DOCK_MIN_FAVORITES
    }
}
