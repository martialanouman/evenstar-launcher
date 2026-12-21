package app.evenstar.domain.home

import app.evenstar.domain.apps.InstalledApp

data class SizedFavorite(val app: InstalledApp, val score: Int, val textSizeSp: Float)
