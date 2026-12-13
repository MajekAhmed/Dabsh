package com.majek.dabsh.baselineprofile

import androidx.benchmark.macro.junit4.BaselineProfileRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.Until
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * The journey the profile is taken from: what a person does in Dabsh from a cold start.
 *
 * Cold start to the mode screen, solo with two players, the target, then a round on the keypad.
 * Those are the screens that have to be fast, so those are the ones the profile covers.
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

        // The splash hands over to the mode screen on its own; give a cold start its time.
        wait(device, "mode-solo")
        tap(device, "mode-solo")
        tap(device, "mode-next")
        tap(device, "players-2")
        tap(device, "names-next")

        // The target screen: focus the field and type a number.
        val field = wait(device, "target-field")
        field.click()
        device.waitForIdle()
        field.text = "100"
        device.waitForIdle()
        tap(device, "start")

        // One round on the board: tap a player, then the keypad.
        tap(device, "player-0")
        tap(device, "key-1")
        tap(device, "key-0")
        tap(device, "key-ok")

        // And the way out through the exit question, which is part of the same flow.
        device.pressBack()
        device.waitForIdle()
    }

    // Compose exposes a testTag as the node's resource id verbatim, with no package prefix, so
    // By.res takes the tag alone. (By.res(package, id) would look for "package:id/tag" and never
    // find it, which is how the first run died.)
    private fun wait(device: UiDevice, tag: String) =
        requireNotNull(device.wait(Until.findObject(By.res(tag)), TIMEOUT_MS)) {
            "no node with the tag $tag"
        }

    private fun tap(device: UiDevice, tag: String) {
        wait(device, tag).click()
        device.waitForIdle()
    }

    private companion object {
        const val PACKAGE = "com.majek.dabsh"
        const val TIMEOUT_MS = 25_000L
    }
}
