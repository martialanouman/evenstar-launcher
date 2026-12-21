package app.evenstar.launcher.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

/** Tracés SVG du prototype (boîte 24 × 24, trait 2), teintés par `Icon`. */
object EvenstarIcons {
    val ChevronUp = icon("m18 15-6-6-6 6")
    val ChevronLeft = icon("m15 18-6-6 6-6")
    val Close = icon("M18 6 6 18M6 6l12 12")
    val More = icon(
        "M3.2 12a1.8 1.8 0 1 0 3.6 0a1.8 1.8 0 1 0-3.6 0" +
            "M10.2 12a1.8 1.8 0 1 0 3.6 0a1.8 1.8 0 1 0-3.6 0" +
            "M17.2 12a1.8 1.8 0 1 0 3.6 0a1.8 1.8 0 1 0-3.6 0",
        filled = true,
        stroke = 0f
    )
    private const val STAR =
        "M12 2 15.09 8.26 22 9.27 17 14.14 18.18 21.02 12 17.77 5.82 21.02 7 14.14 2 9.27 8.91 8.26Z"
    val Star = icon(STAR, filled = true)
    val StarOutline = icon(STAR, stroke = 1.8f)

    private const val VIEWPORT = 24f
    private const val STROKE = 2f

    private fun icon(path: String, filled: Boolean = false, stroke: Float = STROKE) =
        ImageVector.Builder(
            defaultWidth = VIEWPORT.dp,
            defaultHeight = VIEWPORT.dp,
            viewportWidth = VIEWPORT,
            viewportHeight = VIEWPORT
        ).addPath(
            addPathNodes(path),
            fill = if (filled) SolidColor(Color.Black) else null,
            stroke = SolidColor(Color.Black),
            strokeLineWidth = stroke,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        ).build()
}
