package com.majek.dabsh.baselineprofile

import androidx.benchmark.macro.junit4.BaselineProfileRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.BySelector
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.UiObject2
import androidx.test.uiautomator.Until
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * The journey the profile is taken from: what a person does in Dabsh from a cold start.
 *
 * Cold start to the mode screen, solo with two players, the target, a round on the keypad.
 * Those are the screens that have to be fast, so those are the ones the profile covers.
 *
 * The walk finds things by their words, not by their test tags. A tag lands on a wrapper whose
 * bounds are not where the button is, so tapping it did nothing at all; the text node sits on the
 * button, and a tap at its centre is a real tap. The keypad's confirm key is an icon, so that one
 * is the exception and goes by tag.
 */
@RunWith(AndroidJUnit4::class)
class DabshBaselineProfile {

    @get:Rule
    val rule = BaselineProfileRule()

    @Test
    fun generate() = rule.collect(
        packageName = PACKAGE,
        maxIterations = 15,
        stableIterations = 3
    ) {
        pressHome()
        startActivityAndWait()

        val device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())

        try {
            // The splash hands over to the mode screen on its own.
            await(device, By.text("اختار طريقة اللعب"))
            // A keyboard left open by the previous iteration shrinks the screen and swallows taps
            // on anything near the bottom, which is exactly where the next button sits.
            hideKeyboard(device)

            click(device, By.text("فردي"))
            clickUntil(device, By.text("التالي"), By.text("أسماء اللاعبين"))
            clickUntil(device, By.text("التالي"), By.text("عدد النقاط"))

            // The target: tap the card to focus the field, type the number through the shell (the
            // keyboard that opens would cover the button underneath), then start.
            click(device, By.text("الهدف"))
            // Clear whatever the field already holds, then type the target: input text appends.
            device.executeShellCommand("input keyevent 67 67 67 67")
            device.executeShellCommand("input text 100")
            device.waitForIdle()
            hideKeyboard(device)
            clickUntil(device, By.text("ابدأ الجولة"), By.text("لاعب 1"))

            // One round: a player, then the keypad. Its confirm key is a check mark, so by tag.
            click(device, By.text("لاعب 1"))
            // The keypad keys go by tag, not by digit: the board behind the sheet is full of "0"s
            // and "1"s (the scores), and the sheet closed itself when a tap hit one of those.
            await(device, By.res("key-1"))
            click(device, By.res("key-1"))
            click(device, By.res("key-0"))
            click(device, By.res("key-ok"))
            // The round is on the board when the keypad is gone and the score is showing.
            await(device, By.text("10"))
        } catch (error: Throwable) {
            throw IllegalStateException(error.message + "; screen has: " + screenMap(device), error)
        }
    }

    private fun await(device: UiDevice, selector: BySelector): UiObject2 =
        requireNotNull(device.wait(Until.findObject(selector), TIMEOUT_MS)) {
            "nothing matched $selector; screen has: " + screenMap(device)
        }

    private fun click(device: UiDevice, selector: BySelector) {
        var last: Throwable? = null
        repeat(3) {
            val node = device.wait(Until.findObject(selector), RETRY_MS)
            if (node != null) {
                try {
                    tapInside(device, node)
                    device.waitForIdle()
                    return
                } catch (error: Throwable) {
                    last = error
                }
            }
            device.waitForIdle()
        }
        throw IllegalStateException("could not tap $selector; screen has: " + screenMap(device), last)
    }

    /** Taps, then waits for the next screen: a tap that lands mid-transition is simply lost. */
    private fun clickUntil(device: UiDevice, selector: BySelector, next: BySelector) {
        var last: Throwable? = null
        repeat(3) {
            try {
                click(device, selector)
            } catch (error: Throwable) {
                last = error
            }
            if (device.wait(Until.findObject(next), RETRY_MS) != null) return
        }
        throw IllegalStateException(
            "tapping $selector did not reach $next; screen has: " + screenMap(device),
            last
        )
    }

    /**
     * Taps a quarter of the way down the node instead of its centre.
     *
     * The screen map showed التالي at y 2221-2358 while the system navigation bar starts at 2274:
     * the centre of the button is inside the navigation bar, and the tap goes to the system.
     */
    private fun tapInside(device: UiDevice, node: UiObject2) {
        val bounds = node.visibleBounds
        val x = bounds.centerX()
        val y = bounds.top + (bounds.height() / 4).coerceAtLeast(1)
        device.click(x, y)
    }

    /** Escape closes the keyboard without leaving the screen, unlike a back press. */
    private fun hideKeyboard(device: UiDevice) {
        runCatching { device.executeShellCommand("input keyevent 111") }
        device.waitForIdle()
    }

    /** What is actually on the screen, with where it sits, for the failure message. */
    private fun screenMap(device: UiDevice): String = runCatching {
        val screen = "${device.displayWidth}x${device.displayHeight}: "
        screen + device.findObjects(By.pkg(PACKAGE)).take(40).joinToString(" | ") { node ->
            val bounds = node.visibleBounds
            "${node.resourceName ?: "-"}=${node.text ?: "-"}@${bounds.left},${bounds.top},${bounds.right},${bounds.bottom}"
        }
    }.getOrDefault("(dump failed)")

    private companion object {
        const val PACKAGE = "com.majek.dabsh"
        const val TIMEOUT_MS = 25_000L
        const val RETRY_MS = 5_000L
    }
}
