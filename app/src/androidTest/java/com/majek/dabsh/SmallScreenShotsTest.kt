package com.majek.dabsh

import android.graphics.Bitmap
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.UiDevice
import org.junit.FixMethodOrder
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.MethodSorters
import java.io.ByteArrayOutputStream

/**
 * The screens on a small screen, a large system font, and in landscape.
 *
 * The owner's phone showed a name cut off at the bottom of its field and the "شكل شاشة اللعب"
 * line under a card. Both came from fixed heights and text boxes smaller than Cairo's glyphs,
 * which only shows up when the screen is short and the font is big. This runs the same app at
 * 540x960 with font scale 1.5 (the workflow sets that before the test) and photographs the
 * screens that broke, plus the board in landscape where four stripes share the height.
 */
@RunWith(AndroidJUnit4::class)
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
class SmallScreenShotsTest {

    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    private var index = 0

    private val device: UiDevice
        get() = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())

    private fun settle(ms: Long = 900) {
        runCatching { Thread.sleep(ms) }
        runCatching { rule.waitForIdle() }
        runCatching { Thread.sleep(200) }
    }

    private fun awaitTag(tag: String, timeoutMs: Long = 30_000) {
        rule.waitUntil(timeoutMs) {
            rule.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()
        }
    }

    /**
     * Closes the keyboard only when it is actually up.
     *
     * A blind `pressBack()` pops the screen when the IME is already down, which is how the first
     * version of these helpers lost the "التالي" button and failed a run.
     */
    private fun closeKeyboard() {
        repeat(2) {
            val shown = runCatching {
                device.executeShellCommand("dumpsys input_method | grep -o 'mInputShown=true' | head -1")
            }.getOrDefault("")
            if (shown.isBlank()) return
            runCatching { device.pressBack() }
            settle(400)
        }
    }

    private fun publish(name: String, bytes: ByteArray) {
        runCatching {
            val ctx = InstrumentationRegistry.getInstrumentation().targetContext
            val values = android.content.ContentValues().apply {
                put(android.provider.MediaStore.MediaColumns.DISPLAY_NAME, name)
                put(android.provider.MediaStore.MediaColumns.MIME_TYPE, "image/png")
                put(
                    android.provider.MediaStore.MediaColumns.RELATIVE_PATH,
                    android.os.Environment.DIRECTORY_DOWNLOADS + "/dabsh-shots-small"
                )
            }
            val uri = ctx.contentResolver
                .insert(android.provider.MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
            uri?.let { u -> ctx.contentResolver.openOutputStream(u)?.use { it.write(bytes) } }
        }
    }

    private fun shot(name: String) {
        index += 1
        val base = "s%02d-%s".format(index, name)
        runCatching {
            val bitmap: Bitmap =
                InstrumentationRegistry.getInstrumentation().uiAutomation.takeScreenshot()
            val out = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            publish("$base.png", out.toByteArray())
        }
    }

    @Test
    fun a_smallScreenSetupAndBoard() {
        awaitTag("mode-solo", 40_000)
        settle(600)

        // Four players with long names: the worst case for a field and for the board.
        rule.onNodeWithTag("mode-solo").performClick()
        rule.onNodeWithTag("mode-next").performClick()
        awaitTag("players-4")
        rule.onNodeWithTag("players-4").performClick()
        listOf("أحمد عبد الرحمن", "محمود", "سامح", "مصطفى").forEachIndexed { i, name ->
            rule.onNodeWithTag("name-$i").performTextInput(name)
        }
        closeKeyboard()
        shot("names-four-players")

        rule.onNodeWithTag("names-next").performClick()
        awaitTag("target-field")
        settle()
        shot("target-empty-ladder-gone")

        rule.onNodeWithTag("target-field").performTextReplacement("102")
        settle(600)
        closeKeyboard()
        shot("target-102-typed")

        rule.onNodeWithTag("start").performClick()
        awaitTag("player-3")
        settle()
        shot("board-four-portrait")

        device.setOrientationLeft()
        settle(1500)
        shot("board-four-landscape")

        device.setOrientationNatural()
        settle(1500)
        shot("board-four-portrait-again")
    }

    @Test
    fun b_smallScreenTeamsNames() {
        awaitTag("mode-teams", 40_000)
        rule.onNodeWithTag("mode-teams").performClick()
        rule.onNodeWithTag("mode-next").performClick()
        awaitTag("team-0")
        rule.onNodeWithTag("team-0").performTextInput("الفهود السريعة")
        rule.onNodeWithTag("team-1").performTextInput("النسور")
        closeKeyboard()
        shot("teams-names-small")

        rule.onNodeWithTag("teams-next").performClick()
        awaitTag("target-field")
        rule.onNodeWithTag("target-field").performTextReplacement("205")
        settle(600)
        closeKeyboard()
        shot("target-205-typed")

        rule.onNodeWithTag("start").performClick()
        awaitTag("player-1")
        settle()
        shot("teams-board-small")

        device.setOrientationLeft()
        settle(1500)
        shot("teams-board-landscape")

        device.setOrientationNatural()
        settle(1200)
    }
}
