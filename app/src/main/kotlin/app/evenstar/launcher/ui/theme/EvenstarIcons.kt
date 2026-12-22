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
    val Bell = icon("M6 8a6 6 0 0 1 12 0c0 7 3 9 3 9H3s3-2 3-9M10 21h4")

    /** Lien qui sort de l'app. */
    val ExternalLink = icon("M7 17 17 7M8 7h9v9")
    val More = icon(
        "M3.2 12a1.8 1.8 0 1 0 3.6 0a1.8 1.8 0 1 0-3.6 0" +
            "M10.2 12a1.8 1.8 0 1 0 3.6 0a1.8 1.8 0 1 0-3.6 0" +
            "M17.2 12a1.8 1.8 0 1 0 3.6 0a1.8 1.8 0 1 0-3.6 0",
        filled = true,
        stroke = 0f
    )
    val Phone = icon(
        "M22 16.92v3a2 2 0 0 1-2.18 2 19.79 19.79 0 0 1-8.63-3.07 19.5 19.5 0 0 1-6-6 " +
            "19.79 19.79 0 0 1-3.07-8.67A2 2 0 0 1 4.11 2h3a2 2 0 0 1 2 1.72c.127.96.361 1.903.7 " +
            "2.81a2 2 0 0 1-.45 2.11L8.09 9.91a16 16 0 0 0 6 6l1.27-1.27a2 2 0 0 1 2.11-.45" +
            "c.907.339 1.85.573 2.81.7A2 2 0 0 1 22 16.92z",
        stroke = LIGHT_STROKE
    )
    val Message = icon(
        "M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z",
        stroke = LIGHT_STROKE
    )
    val Camera = icon(
        "M23 19a2 2 0 0 1-2 2H3a2 2 0 0 1-2-2V8a2 2 0 0 1 2-2h4l2-3h6l2 3h4a2 2 0 0 1 2 2z" +
            "M8 13a4 4 0 1 0 8 0a4 4 0 1 0-8 0",
        stroke = LIGHT_STROKE
    )
    val Globe = icon(
        "M2 12a10 10 0 1 0 20 0a10 10 0 1 0-20 0M2 12h20M12 2a15.3 15.3 0 0 1 4 10 " +
            "15.3 15.3 0 0 1-4 10 15.3 15.3 0 0 1-4-10 15.3 15.3 0 0 1 4-10z",
        stroke = LIGHT_STROKE
    )
    val Trending = icon("m22 7-8.5 8.5-5-5L2 17M16 7h6v6")
    val Plus = icon("M12 5v14M5 12h14", stroke = 2.2f)
    private const val STAR =
        "M12 2 15.09 8.26 22 9.27 17 14.14 18.18 21.02 12 17.77 5.82 21.02 7 14.14 2 9.27 8.91 8.26Z"
    val Star = icon(STAR, filled = true)
    val StarOutline = icon(STAR, stroke = 1.8f)

    private const val VIEWPORT = 24f
    private const val STROKE = 2f
    private const val LIGHT_STROKE = 1.6f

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
