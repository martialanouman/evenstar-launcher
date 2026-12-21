package app.evenstar.domain.home

import app.evenstar.domain.common.EvenstarRules

/** Nombre de favoris qui tiennent dans la hauteur disponible, borné à [5, 10]. */
class ComputeFavoriteCapacity {
    operator fun invoke(availableHeightDp: Float, fontScale: Float): Int =
        (availableHeightDp / (EvenstarRules.FAVORITE_ROW_HEIGHT_DP * fontScale)).toInt()
            .coerceIn(EvenstarRules.FAVORITES_MIN, EvenstarRules.FAVORITES_MAX)
}
