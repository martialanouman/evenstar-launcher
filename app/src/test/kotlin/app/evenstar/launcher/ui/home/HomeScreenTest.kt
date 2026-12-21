package app.evenstar.launcher.ui.home

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import app.evenstar.launcher.ui.theme.EvenstarTheme
import java.time.LocalTime
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class HomeScreenTest {
    @get:Rule
    val compose = createComposeRule()

    private var opened = 0

    private fun show() = compose.setContent {
        EvenstarTheme(dark = true) {
            HomeScreen(HomeUiState(LocalTime.NOON), onOpenDrawer = { opened++ })
        }
    }

    @Test
    fun `swipe up opens drawer`() {
        show()

        compose.onRoot().performTouchInput { swipeUp() }

        assertEquals(1, opened)
    }

    @Test
    fun `all apps button opens drawer`() {
        show()

        compose.onNodeWithText("Toutes les apps").performClick()

        assertEquals(1, opened)
    }
}
