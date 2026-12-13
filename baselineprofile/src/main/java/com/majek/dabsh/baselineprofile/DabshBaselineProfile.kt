package com.majek.dabsh.baselineprofile

import androidx.benchmark.macro.junit4.BaselineProfileRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.UiObject2
import androidx.test.uiautomator.Until
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * The journey the profile is taken from: what a person does in Dabsh from a cold start.
 *
 * Cold start to the mode screen, solo with two players, the target, a round on the keypad, then
 * out. Those are the screens that have to be fast, so those are the ones the profile covers.
 *
 * Compose exposes a testTag as the node's resource id verbatim, with no package prefix, so By.res
 * takes the tag alone. The target number is typed through the shell instead of the field's tag:
 * the card is what takes focus, and the keyboard that opens then covers the button underneath.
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
            // The splash hands over to the mode screen on its own; a cold start is the slowest
            // thing here, so this one waits the longest.
            tap(device, "mode-solo")
            tap(device, "mode-next")
            tap(device, "players-2")
            tap(device, "names-next")

            // The target screen: tap the card to focus the field, type the number, and the screen
            // scrolls itself to the start button once the number is one the game can use.
            tapAny(device, "target-card", "target-field")
            device.executeShellCommand("input text 100")
            device.waitForIdle()
            tap(device, "start")

            // One round on the board: a player, then the keypad.
            tap(device, "player-0")
            tap(device, "key-1")
            tap(device, "key-0")
            tap(device, "key-ok")
            device.waitForIdle()
        } catch (error: Throwable) {
            // Leave a map of the screen behind: the failure message alone never says which screen
            // the walk actually reached.
            runCatching { device.dumpWindowHierarchy(System.out) }
            throw error
        }
    }

    private fun wait(device: UiDevice, tag: String): UiObject2 =
        requireNotNull(device.wait(Until.findObject(By.res(tag)), TIMEOUT_MS)) {
            "no node with the tag $tag; screen has: " + screenMap(device)
        }

    /** Some screens expose one tag or the other depending on how the node is merged. */
    private fun tapAny(device: UiDevice, vararg tags: String) {
        val deadline = System.currentTimeMillis() + TIMEOUT_MS
        while (System.currentTimeMillis() < deadline) {
            for (tag in tags) {
                val node = device.findObject(By.res(tag))
                if (node != null) {
                    node.click()
                    device.waitForIdle()
                    return
                }
            }
            Thread.sleep(200)
        }
        throw IllegalStateException(
            "none of ${tags.joinToString()} appeared; screen has: " + screenMap(device)
        )
    }

    /**
     * What is actually on the screen, for the failure message. A failed step used to say only
     * which tag was missing, which never told us which screen the walk had reached.
     */
    private fun screenMap(device: UiDevice): String = runCatching {
        device.findObjects(By.pkg(PACKAGE)).take(40).joinToString(" | ") { node ->
            "${node.resourceName ?: "-"}=${node.text ?: "-"}"
        }
    }.getOrDefault("(dump failed)")

    private fun tap(device: UiDevice, tag: String) {
        wait(device, tag).click()
        device.waitForIdle()
    }

    private companion object {
        const val PACKAGE = "com.majek.dabsh"
        const val TIMEOUT_MS = 25_000L
    }
}
