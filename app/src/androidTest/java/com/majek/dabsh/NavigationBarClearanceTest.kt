package com.majek.dabsh

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * The bottom of a screen belongs to the system, not to the app.
 *
 * The ad-free build used to draw its content under the navigation bar: the benchmark walk found
 * التالي at y 2221-2358 with the navigation bar starting at 2274, so the lower third of the button
 * was under the bar and a tap there went to the system. The ads build was fine because the spacer
 * under its banner reserved the inset; the ad-free build reserved nothing.
 */
@RunWith(AndroidJUnit4::class)
class NavigationBarClearanceTest {

    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    @Test
    fun theNextButtonStaysAboveTheNavigationBar() {
        rule.waitUntil(40_000) {
            rule.onAllNodesWithTag("mode-solo").fetchSemanticsNodes().isNotEmpty()
        }
        rule.onNodeWithTag("mode-solo").performClick()
        rule.onNodeWithTag("mode-next").performClick()
        rule.waitUntil(20_000) {
            rule.onAllNodesWithTag("names-next").fetchSemanticsNodes().isNotEmpty()
        }
        rule.waitForIdle()

        val activity = rule.activity
        val insets = requireNotNull(ViewCompat.getRootWindowInsets(activity.window.decorView)) {
            "the window reported no insets"
        }
        val barHeight = insets.getInsets(WindowInsetsCompat.Type.navigationBars()).bottom
        val barTop = activity.window.decorView.height - barHeight

        val button = rule.onNodeWithTag("names-next").fetchSemanticsNode().boundsInRoot
        assertTrue(
            "زر التالي بينزل تحت شريط التنقل: أسفله ${button.bottom} والشريط بيبدأ من $barTop " +
                "(ارتفاع الشريط $barHeight)",
            button.bottom <= barTop
        )
    }
}
