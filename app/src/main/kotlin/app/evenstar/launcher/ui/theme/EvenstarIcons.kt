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
    val ChevronUp = chevron("m18 15-6-6-6 6")
    val ChevronLeft = chevron("m15 18-6-6 6-6")

    private const val VIEWPORT = 24f
    private const val STROKE = 2f

    private fun chevron(path: String) = ImageVector.Builder(
        defaultWidth = VIEWPORT.dp,
        defaultHeight = VIEWPORT.dp,
        viewportWidth = VIEWPORT,
        viewportHeight = VIEWPORT
    ).addPath(
        addPathNodes(path),
        stroke = SolidColor(Color.Black),
        strokeLineWidth = STROKE,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round
    ).build()
}
