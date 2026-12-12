package com.majek.dabsh

import android.graphics.Bitmap
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.UiDevice
import org.junit.Assert.assertTrue
import org.junit.FixMethodOrder
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.MethodSorters
import java.io.ByteArrayOutputStream
import kotlin.math.abs

/**
 * The board follows the screen, not the number of players.
 *
 * A 2-player game was split into two columns on a portrait phone because the split asked
 * "is this landscape?" backwards. These assertions read the real bounds of the stripes on the
 * emulator, so the same mistake cannot come back without a red test: in portrait the stripes
 * share a column and sit one above the other; in landscape they share a row and sit side by side.
 */
@RunWith(AndroidJUnit4::class)
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
class BoardOrientationTest {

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

    private fun publish(name: String, bytes: ByteArray) {
        runCatching {
            val ctx = InstrumentationRegistry.getInstrumentation().targetContext
            val values = android.content.ContentValues().apply {
                put(android.provider.MediaStore.MediaColumns.DISPLAY_NAME, name)
                put(android.provider.MediaStore.MediaColumns.MIME_TYPE, "image/png")
                put(
                    android.provider.MediaStore.MediaColumns.RELATIVE_PATH,
                    android.os.Environment.DIRECTORY_DOWNLOADS + "/dabsh-shots-orientation"
                )
            }
            val uri = ctx.contentResolver
                .insert(android.provider.MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
            uri?.let { u -> ctx.contentResolver.openOutputStream(u)?.use { it.write(bytes) } }
        }
    }

    private fun shot(name: String) {
        index += 1
        runCatching {
            val bitmap: Bitmap =
                InstrumentationRegistry.getInstrumentation().uiAutomation.takeScreenshot()
            val out = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            publish("o%02d-%s.png".format(index, name), out.toByteArray())
        }
    }

    private fun bounds(index: Int): Rect =
        rule.onNodeWithTag("player-$index").fetchSemanticsNode().boundsInRoot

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

    private fun startSolo(names: List<String>) {
        awaitTag("mode-solo", 40_000)
        rule.onNodeWithTag("mode-solo").performClick()
        rule.onNodeWithTag("mode-next").performClick()
        awaitTag("players-${names.size}")
        rule.onNodeWithTag("players-${names.size}").performClick()
        names.forEachIndexed { i, name ->
            rule.onNodeWithTag("name-$i").performTextInput(name)
        }
        closeKeyboard()
        rule.onNodeWithTag("names-next").performClick()
        awaitTag("target-field")
        rule.onNodeWithTag("target-field").performTextReplacement("100")
        closeKeyboard()
        rule.onNodeWithTag("start").performClick()
        awaitTag("player-${names.size - 1}")
        settle()
    }

    /** Same column, one above the other. */
    private fun assertStacked(what: String) {
        val first = bounds(0)
        val second = bounds(1)
        assertTrue(
            "$what: الشريطين لازم يبقوا في نفس العمود، لكن x الأول ${first.left} والتاني ${second.left}",
            abs(first.left - second.left) < 4f
        )
        assertTrue(
            "$what: الشريطين لازم يبقوا فوق بعض، لكن الأول ${first.top}..${first.bottom} والتاني ${second.top}..${second.bottom}",
            first.bottom <= second.top + 4f || second.bottom <= first.top + 4f
        )
    }

    /** Same row, side by side. */
    private fun assertSideBySide(what: String) {
        val first = bounds(0)
        val second = bounds(1)
        assertTrue(
            "$what: الشريطين لازم يبقوا في نفس الصف، لكن y الأول ${first.top} والتاني ${second.top}",
            abs(first.top - second.top) < 4f
        )
        assertTrue(
            "$what: الشريطين لازم يبقوا جنب بعض، لكن x الأول ${first.left} والتاني ${second.left}",
            abs(first.left - second.left) > 20f
        )
    }

    @Test
    fun a_twoPlayersStackInPortraitAndSplitInLandscape() {
        startSolo(listOf("ماشي", "للل"))
        assertStacked("طولي، لاعبين")
        shot("portrait-two-players")

        device.setOrientationLeft()
        settle(1800)
        awaitTag("player-1")
        assertSideBySide("أفقي، لاعبين")
        shot("landscape-two-players")

        device.setOrientationNatural()
        settle(1800)
        awaitTag("player-1")
        assertStacked("رجوع للطولي")
        shot("portrait-two-players-again")
    }

    @Test
    fun b_teamsStackInPortrait() {
        awaitTag("mode-teams", 40_000)
        rule.onNodeWithTag("mode-teams").performClick()
        rule.onNodeWithTag("mode-next").performClick()
        awaitTag("team-0")
        rule.onNodeWithTag("team-0").performTextInput("الفهود")
        rule.onNodeWithTag("team-1").performTextInput("النسور")
        closeKeyboard()
        rule.onNodeWithTag("teams-next").performClick()
        awaitTag("target-field")
        rule.onNodeWithTag("target-field").performTextReplacement("100")
        closeKeyboard()
        rule.onNodeWithTag("start").performClick()
        awaitTag("player-1")
        settle()

        assertStacked("طولي، فرق")
        shot("portrait-teams")

        device.setOrientationLeft()
        settle(1800)
        awaitTag("player-1")
        assertSideBySide("أفقي، فرق")
        shot("landscape-teams")

        device.setOrientationNatural()
        settle(1500)
    }

    @Test
    fun c_fourPlayersStackInPortraitAndMakeTwoRowsInLandscape() {
        startSolo(listOf("أحمد", "محمود", "سامح", "مصطفى"))
        val all = (0 until 4).map { bounds(it) }
        assertTrue(
            "طولي، أربعة: لازم كل شريط في صف لوحده",
            all.map { it.left }.toSet().size == 1
        )
        assertTrue(
            "طولي، أربعة: لازم الترتيب من فوق لتحت",
            all[0].bottom <= all[1].top + 4f && all[1].bottom <= all[2].top + 4f && all[2].bottom <= all[3].top + 4f
        )
        shot("portrait-four-players")

        device.setOrientationLeft()
        settle(1800)
        awaitTag("player-3")
        val wide = (0 until 4).map { bounds(it) }
        assertTrue("أفقي، أربعة: صفّين", abs(wide[0].top - wide[1].top) < 4f && abs(wide[2].top - wide[3].top) < 4f)
        assertTrue("أفقي، أربعة: عمودين", abs(wide[0].left - wide[1].left) > 20f)
        assertTrue("أفقي، أربعة: الصف التاني تحت الأول", wide[0].bottom <= wide[2].top + 4f)
        shot("landscape-four-players")

        device.setOrientationNatural()
        settle(1500)
    }
}
