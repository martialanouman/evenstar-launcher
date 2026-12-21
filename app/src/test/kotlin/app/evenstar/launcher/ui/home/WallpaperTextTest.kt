package app.evenstar.launcher.ui.home

import android.app.WallpaperColors
import android.graphics.Color
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class WallpaperTextTest {
    private fun colors(hints: Int) = WallpaperColors(Color.valueOf(Color.WHITE), null, null, hints)

    @Test
    fun `light wallpaper supports dark text`() =
        assertTrue(colors(WallpaperColors.HINT_SUPPORTS_DARK_TEXT).supportsDarkText())

    @Test
    fun `dark wallpaper keeps light text`() = assertFalse(colors(0).supportsDarkText())

    @Test
    fun `unknown wallpaper keeps light text`() = assertFalse(null.supportsDarkText())
}
