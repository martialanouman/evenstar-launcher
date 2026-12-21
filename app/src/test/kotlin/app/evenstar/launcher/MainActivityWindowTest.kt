package app.evenstar.launcher

import android.view.WindowManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class MainActivityWindowTest {
    private val window = Robolectric.buildActivity(MainActivity::class.java).setup().get().window

    @Test
    fun `app draws behind system bars`() = assertTrue(
        window.attributes.flags and WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS !=
            0
    )

    @Test
    fun `app draws in the camera cutout`() = assertEquals(
        WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS,
        window.attributes.layoutInDisplayCutoutMode
    )
}
