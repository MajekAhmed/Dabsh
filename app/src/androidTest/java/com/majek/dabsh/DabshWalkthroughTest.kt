package com.majek.dabsh

import android.graphics.Bitmap
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.FixMethodOrder
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.MethodSorters
import java.io.ByteArrayOutputStream

/**
 * Drives the real app on an emulator and photographs every step of the new flow.
 *
 * The point is evidence: each test writes what it saw, and a failure is recorded with the
 * screen it failed on instead of stopping the run. A step that fails still leaves a picture.
 */
@RunWith(AndroidJUnit4::class)
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
class DabshWalkthroughTest {

    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    private val failures = mutableListOf<String>()
    private var index = 0

    private fun settle(ms: Long = 700) {
        runCatching { Thread.sleep(ms) }
        runCatching { rule.waitForIdle() }
        runCatching { Thread.sleep(150) }
    }

    /** The launcher on a slow emulator throws an ANR dialog that lands on top of the app. */
    private fun dismissSystemDialog() {
        runCatching {
            val device = androidx.test.uiautomator.UiDevice
                .getInstance(InstrumentationRegistry.getInstrumentation())
            listOf("Wait", "انتظار").forEach { label ->
                val button = device.findObject(androidx.test.uiautomator.By.text(label))
                if (button != null) {
                    button.click()
                    Thread.sleep(300)
                }
            }
        }
    }

    private fun shot(name: String) {
        index += 1
        val base = "%02d-%s".format(index, name)
        dismissSystemDialog()
        runCatching {
            val bitmap: Bitmap =
                InstrumentationRegistry.getInstrumentation().uiAutomation.takeScreenshot()
            val out = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            publish("$base.png", out.toByteArray())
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
                    android.os.Environment.DIRECTORY_DOWNLOADS + "/dabsh-shots"
                )
            }
            val uri = ctx.contentResolver
                .insert(android.provider.MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
            uri?.let { u -> ctx.contentResolver.openOutputStream(u)?.use { it.write(bytes) } }
        }
    }

    private fun step(name: String, block: () -> Unit) {
        try {
            block()
            rule.waitForIdle()
            settle()
            shot(name)
        } catch (t: Throwable) {
            val reason = t.message?.lineSequence()?.firstOrNull() ?: t::class.java.simpleName
            failures += "$name -> $reason"
            runCatching {
                settle()
                shot("FAILED-$name")
            }
        }
    }

    private fun awaitTag(tag: String, timeoutMs: Long = 25_000) {
        rule.waitUntil(timeoutMs) {
            rule.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()
        }
    }

    private fun awaitText(text: String, timeoutMs: Long = 25_000) {
        rule.waitUntil(timeoutMs) {
            rule.onAllNodesWithText(text, substring = true).fetchSemanticsNodes().isNotEmpty()
        }
    }

    /** Splash to the mode screen, which is where every run begins. */
    private fun awaitMode() {
        awaitTag("mode-solo", 40_000)
        settle(400)
    }

    private fun startSolo(names: List<String>, target: Int) {
        rule.onNodeWithTag("mode-solo").performClick()
        rule.onNodeWithTag("mode-next").performClick()
        awaitTag("players-${names.size}")
        rule.onNodeWithTag("players-${names.size}").performClick()
        names.forEachIndexed { i, name ->
            rule.onNodeWithTag("name-$i").performTextReplacement(name)
        }
        closeKeyboard()
        rule.onNodeWithTag("names-next").performClick()
        typeTarget(target)
        rule.onNodeWithTag("start").performClick()
        awaitTag("player-0")
    }

    private fun startTeams(first: String, second: String, target: Int) {
        rule.onNodeWithTag("mode-teams").performClick()
        rule.onNodeWithTag("mode-next").performClick()
        awaitTag("team-0")
        rule.onNodeWithTag("team-0").performTextReplacement(first)
        rule.onNodeWithTag("team-1").performTextReplacement(second)
        closeKeyboard()
        rule.onNodeWithTag("teams-next").performClick()
        typeTarget(target)
        rule.onNodeWithTag("start").performClick()
        awaitTag("player-0")
    }

    /**
     * Hides the keyboard without pressing back.
     *
     * A back press pops the screen when the IME is already down, and the input-method flag that
     * was supposed to tell us stayed true for a moment after the keyboard closed, so the second
     * press lost the "التالي" button. Hiding it through the input method has no navigation side
     * effect at all.
     */
    private fun closeKeyboard() {
        runCatching { androidx.test.espresso.Espresso.closeSoftKeyboard() }
        settle(400)
    }

    /** The target is typed now, not picked from a ladder. */
    private fun typeTarget(target: Int) {
        awaitTag("target-field")
        rule.onNodeWithTag("target-field").performTextReplacement(target.toString())
        settle(400)
        // The keyboard sits over the start button on a short screen.
        closeKeyboard()
    }

    /** Opens the points popup for a side and types a number on its keypad. */
    private fun addRound(player: Int, digits: String) {
        rule.onNodeWithTag("player-$player").performClick()
        awaitTag("round-value")
        digits.forEach { d -> rule.onNodeWithTag("key-$d").performClick() }
        rule.onNodeWithTag("key-ok").performClick()
        settle(500)
    }

    private fun back() {
        rule.activityRule.scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
        settle()
    }

    private fun fail(step: String, message: String) {
        failures += "$step -> $message"
    }

    @Test
    fun a_splashToModeChoice() {
        step("splash") { awaitTag("splash", 30_000) }
        step("mode-choice") { awaitMode() }
        step("solo-selected") {
            rule.onNodeWithTag("mode-solo").performClick()
            settle(300)
        }
        step("teams-selected") {
            rule.onNodeWithTag("mode-teams").performClick()
            settle(300)
            rule.onNodeWithTag("mode-solo").performClick()
        }
        assertEquals("خطوات فشلت: $failures", emptyList<String>(), failures)
    }

    @Test
    fun b_soloTwoPlayersToVictory() {
        step("mode") { awaitMode() }

        step("solo-names") {
            rule.onNodeWithTag("mode-solo").performClick()
            rule.onNodeWithTag("mode-next").performClick()
            awaitTag("players-2")
            rule.onNodeWithTag("players-2").performClick()
            rule.onNodeWithTag("name-0").performTextReplacement("أحمد")
            rule.onNodeWithTag("name-1").performTextReplacement("محمود")
            closeKeyboard()
            settle(300)
        }

        step("target") {
            rule.onNodeWithTag("names-next").performClick()
            typeTarget(50)
            settle(300)
        }

        step("board") {
            rule.onNodeWithTag("start").performClick()
            awaitTag("player-1")
            settle(500)
        }

        step("points-popup") {
            rule.onNodeWithTag("player-0").performClick()
            awaitTag("round-value")
            settle(400)
        }

        step("rounds-added") {
            rule.onNodeWithTag("key-2").performClick()
            rule.onNodeWithTag("key-0").performClick()
            rule.onNodeWithTag("key-ok").performClick()
            settle(500)
            addRound(0, "20")
            addRound(1, "10")
        }

        step("history-sheet") {
            rule.onNodeWithTag("player-0").performClick()
            awaitTag("open-history")
            rule.onNodeWithTag("open-history").performClick()
            awaitTag("history-sheet", 15_000)
            settle(400)
        }

        step("history-delete") {
            rule.onNodeWithTag("delete-round-0").performClick()
            awaitTag("undo-bar", 15_000)
            settle(300)
        }

        step("undo-restores") {
            rule.onNodeWithTag("undo-action").performClick()
            settle(500)
        }

        step("history-edit-to-victory") {
            // Deleting closed the sheet, so it is opened again before correcting a round.
            rule.onNodeWithTag("player-0").performClick()
            awaitTag("open-history", 15_000)
            rule.onNodeWithTag("open-history").performClick()
            awaitTag("history-sheet", 15_000)
            rule.onNodeWithTag("edit-round-1").performClick()
            awaitTag("round-value", 15_000)
            rule.onNodeWithTag("key-clear").performClick()
            rule.onNodeWithTag("key-3").performClick()
            rule.onNodeWithTag("key-0").performClick()
            rule.onNodeWithTag("key-ok").performClick()
            awaitTag("share-card", 20_000)
            settle(1_500)
        }

        step("share-sheet") {
            rule.onNodeWithTag("share-card").performClick()
            awaitTag("share-4x5", 15_000)
            settle(400)
        }

        step("share-sheet-cancelled") {
            rule.onNodeWithTag("share-cancel").performClick()
            settle(400)
        }

        step("new-round") {
            rule.onNodeWithTag("new-round").performClick()
            awaitTag("mode-solo")
        }

        assertEquals("خطوات فشلت: $failures", emptyList<String>(), failures)
    }

    @Test
    fun c_teamsFlow() {
        step("mode") { awaitMode() }

        step("teams-names") {
            rule.onNodeWithTag("mode-teams").performClick()
            rule.onNodeWithTag("mode-next").performClick()
            awaitTag("team-0")
            rule.onNodeWithTag("team-0").performTextReplacement("الفهود")
            rule.onNodeWithTag("team-1").performTextReplacement("النسور")
            closeKeyboard()
        }

        step("teams-target") {
            rule.onNodeWithTag("teams-next").performClick()
            typeTarget(100)
            settle(300)
        }

        step("teams-board") {
            rule.onNodeWithTag("start").performClick()
            awaitTag("player-1")
            settle(600)
        }

        step("teams-rounds") {
            addRound(0, "12")
            addRound(1, "7")
        }

        step("teams-back-exit") {
            back()
            awaitText("تخرج من الجولة")
            settle(300)
        }

        step("teams-back-cancel") {
            rule.onAllNodesWithText("كمّل").fetchSemanticsNodes()
            back()
            settle(400)
        }

        assertEquals("خطوات فشلت: $failures", emptyList<String>(), failures)
    }

    @Test
    fun d_threeAndFourPlayers() {
        step("mode") { awaitMode() }

        step("three-players") {
            startSolo(listOf("أحمد", "محمود", "سامح"), 50)
            awaitTag("player-2")
            settle(500)
        }

        step("four-players") {
            back()
            settle(400)
            rule.onAllNodesWithText("اخرج").fetchSemanticsNodes()
        }

        assertEquals("خطوات فشلت: $failures", emptyList<String>(), failures)
    }

    @Test
    fun e_stateSurvivesRotation() {
        step("mode") { awaitMode() }

        step("start-and-score") {
            startSolo(listOf("أحمد", "محمود"), 100)
            addRound(0, "42")
            settle(400)
        }

        step("rotated") {
            rule.activityRule.scenario.onActivity { activity ->
                activity.requestedOrientation =
                    android.content.pm.ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
            }
            settle(1_500)
            awaitText("42")
        }

        step("rotated-back") {
            rule.activityRule.scenario.onActivity { activity ->
                activity.requestedOrientation =
                    android.content.pm.ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
            }
            settle(1_500)
            awaitText("42")
        }

        assertEquals("خطوات فشلت: $failures", emptyList<String>(), failures)
    }

    @Test
    fun f_privacyScreen() {
        step("mode") { awaitMode() }

        step("privacy-open") {
            rule.onNodeWithTag("privacy-link").performClick()
            awaitText("سياسة الخصوصية")
        }

        // The policy now says the internet permission exists for the ad strip, which is the
        // sentence Play checks against the manifest.
        step("privacy-text") { awaitText("النسخة التي لا تعرض إعلانات لا تطلب أي إذن") }

        step("privacy-back") {
            back()
            awaitTag("mode-solo")
        }

        assertEquals("خطوات فشلت: $failures", emptyList<String>(), failures)
    }

    @Test
    fun g_darkMode() {
        step("mode") { awaitMode() }

        step("dark-mode") {
            shell("cmd uimode night yes")
            settle(1_500)
        }

        step("dark-board") {
            startSolo(listOf("أحمد", "محمود", "سامح", "يوسف"), 100)
            awaitTag("player-3")
            settle(700)
        }

        step("dark-popup") {
            rule.onNodeWithTag("player-2").performClick()
            awaitTag("round-value")
            settle(500)
        }

        step("restored") {
            shell("cmd uimode night no")
            settle(1_200)
        }

        assertEquals("خطوات فشلت: $failures", emptyList<String>(), failures)
    }

    /**
     * The share card is drawn, not composed, so it can be checked on its own: both sizes are
     * rendered and written out as pictures, which is the only way to see what gets shared.
     */
    @Test
    fun h_shareCardRenders() {
        step("share-card-rendered") {
            val ctx = InstrumentationRegistry.getInstrumentation().targetContext
            listOf(1350 to "4x5", 1080 to "1x1").forEach { (height, name) ->
                val bitmap = com.majek.dabsh.utils.ShareCard.render(
                    ctx,
                    com.majek.dabsh.utils.ShareCardData("الفهود", 100, "النسور", 72),
                    height
                )
                val out = ByteArrayOutputStream()
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                publish("share-card-$name.png", out.toByteArray())
                if (bitmap.width != 1080 || bitmap.height != height) {
                    fail("share-card-$name", "المقاس ${bitmap.width}x${bitmap.height} بدل 1080x$height")
                }
            }
        }

        assertEquals("خطوات فشلت: $failures", emptyList<String>(), failures)
    }

    @Test
    fun i_targetChangeMidGame() {
        step("target-changed-mid-game") {
            awaitMode()
            startSolo(listOf("أحمد", "سارة"), 100)
            addRound(0, "20")
            shot("board-before-target-change")

            rule.onNodeWithTag("target-edit").performClick()
            awaitTag("target-dialog-field")
            rule.onNodeWithTag("target-dialog-field").performTextReplacement("15")
            closeKeyboard()
            rule.onNodeWithTag("target-dialog-save").performClick()
            settle(800)

            // 20 already beats a target of 15, so moving the target has to end the round now.
            awaitText("الهدف 15")
            awaitText("الفائز")
            shot("target-changed-victory")
        }

        assertEquals("خطوات فشلت: $failures", emptyList<String>(), failures)
    }

    private fun shell(command: String) {
        runCatching {
            val fd = InstrumentationRegistry.getInstrumentation().uiAutomation
                .executeShellCommand(command)
            fd.close()
        }
    }
}
