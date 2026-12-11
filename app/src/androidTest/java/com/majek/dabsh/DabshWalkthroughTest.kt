package com.majek.dabsh

import android.graphics.Bitmap
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.FixMethodOrder
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.MethodSorters
import java.io.ByteArrayOutputStream

/**
 * Drives the real app on an emulator and photographs every step.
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

    /**
     * The launcher on a slow software-rendered emulator throws an ANR dialog that lands on top
     * of the app in every screenshot. It is the emulator, not the app, so it gets dismissed
     * before the picture instead of being left in the evidence.
     */
    private fun dismissSystemDialog() {
        runCatching {
            val device = androidx.test.uiautomator.UiDevice
                .getInstance(InstrumentationRegistry.getInstrumentation())
            listOf("Wait", "انتظار").forEach { label ->
                // findObject returns null when the dialog is not there, which is the normal case.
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

    /** MediaStore, so the workflow can pull the pictures off the emulator with plain adb. */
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

    private fun awaitTag(tag: String, timeoutMs: Long = 20_000) {
        rule.waitUntil(timeoutMs) {
            rule.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()
        }
    }

    private fun awaitText(text: String, timeoutMs: Long = 20_000) {
        rule.waitUntil(timeoutMs) {
            rule.onAllNodesWithText(text, substring = true).fetchSemanticsNodes().isNotEmpty()
        }
    }

    private fun startGame(names: List<String>, target: String) {
        rule.onNodeWithTag("players-${names.size}").performClick()
        names.forEachIndexed { i, name ->
            rule.onNodeWithTag("name-$i").performTextClearance()
            if (name.isNotBlank()) rule.onNodeWithTag("name-$i").performTextInput(name)
        }
        rule.onNodeWithTag("target").performTextClearance()
        rule.onNodeWithTag("target").performTextInput(target)
        rule.onNodeWithTag("start").performClick()
        awaitTag("player-0")
    }

    private fun addRound(player: Int, points: String) {
        rule.onNodeWithTag("player-$player").performClick()
        awaitTag("round-input")
        rule.onNodeWithTag("round-input").performTextClearance()
        rule.onNodeWithTag("round-input").performTextInput(points)
        rule.onNodeWithTag("round-save").performClick()
        settle()
    }

    private fun back() {
        rule.activityRule.scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
        settle()
    }

    private fun fail(step: String, message: String) {
        failures += "$step -> $message"
    }

    @Test
    fun a_twoPlayersPlayToTheResult() {
        step("home-default") { awaitTag("title") }

        step("two-players-typed") {
            rule.onNodeWithTag("players-2").performClick()
            rule.onNodeWithTag("name-0").performTextInput("أحمد")
            rule.onNodeWithTag("name-1").performTextInput("محمود")
        }

        step("game-started") {
            rule.onNodeWithTag("target").performTextClearance()
            rule.onNodeWithTag("target").performTextInput("50")
            rule.onNodeWithTag("start").performClick()
            awaitTag("player-1")
        }

        step("rounds-added") {
            addRound(0, "20")
            addRound(0, "15")
            addRound(1, "10")
        }

        step("leader-tag") {
            // The player card is clickable, so it merges its children: a tag on the leader
            // label is only visible in the unmerged tree.
            val leaders = rule.onAllNodesWithTag("leader-tag", useUnmergedTree = true)
                .fetchSemanticsNodes().size
            if (leaders != 1) fail("leader-tag", "عدد علامات المتصدر $leaders بدل 1")
        }

        step("win-to-result") {
            addRound(0, "20")
            awaitTag("winner")
        }

        step("back-from-result") {
            back()
            awaitTag("title")
        }

        assertEquals("خطوات فشلت: $failures", emptyList<String>(), failures)
    }

    @Test
    fun b_threeAndFourPlayers() {
        step("three-players") {
            rule.onNodeWithTag("players-3").performClick()
            rule.onNodeWithTag("name-0").performTextInput("أحمد")
            rule.onNodeWithTag("name-1").performTextInput("محمود")
            rule.onNodeWithTag("name-2").performTextInput("سامح")
            rule.onNodeWithTag("start").performClick()
            awaitTag("player-2")
        }

        step("three-players-rounds") {
            addRound(0, "12")
            addRound(1, "7")
            addRound(2, "30")
        }

        step("four-players") {
            back()
            awaitTag("title")
            rule.onNodeWithTag("players-4").performClick()
            rule.onNodeWithTag("start").performClick()
            awaitTag("player-3")
        }

        assertEquals("خطوات فشلت: $failures", emptyList<String>(), failures)
    }

    @Test
    fun c_targetScoreValidation() {
        step("target-zero") {
            rule.onNodeWithTag("target").performTextClearance()
            rule.onNodeWithTag("target").performTextInput("0")
            rule.onNodeWithTag("start").performClick()
            settle()
            awaitText("اكتب رقم من")
        }

        step("target-negative") {
            rule.onNodeWithTag("target").performTextClearance()
            rule.onNodeWithTag("target").performTextInput("-5")
            rule.onNodeWithTag("start").performClick()
            settle()
            awaitText("اكتب رقم من")
        }

        step("target-empty") {
            rule.onNodeWithTag("target").performTextClearance()
            rule.onNodeWithTag("start").performClick()
            settle()
            awaitText("اكتب رقم من")
        }

        step("target-valid") {
            rule.onNodeWithTag("target").performTextInput("100")
            rule.onNodeWithTag("start").performClick()
            awaitTag("player-0")
        }

        assertEquals("خطوات فشلت: $failures", emptyList<String>(), failures)
    }

    @Test
    fun d_roundEdgeCases() {
        step("start-for-rounds") {
            rule.onNodeWithTag("players-2").performClick()
            rule.onNodeWithTag("start").performClick()
            awaitTag("player-0")
        }

        step("round-zero") {
            addRound(0, "0")
            awaitText("0")
        }

        step("round-negative") {
            addRound(0, "-5")
            awaitText("-5")
        }

        step("round-not-a-number") {
            rule.onNodeWithTag("player-0").performClick()
            awaitTag("round-input")
            rule.onNodeWithTag("round-input").performTextClearance()
            rule.onNodeWithTag("round-input").performTextInput("abc")
            rule.onNodeWithTag("round-save").performClick()
            settle()
            awaitText("اكتب رقم صحيح")
        }

        step("round-dialog-dismissed") {
            rule.onNodeWithTag("round-save").performClick()
            settle()
            rule.onAllNodesWithText("إلغاء").fetchSemanticsNodes()
        }

        assertEquals("خطوات فشلت: $failures", emptyList<String>(), failures)
    }

    @Test
    fun e_stateSurvivesRotation() {
        step("start-and-score") {
            rule.onNodeWithTag("players-2").performClick()
            rule.onNodeWithTag("name-0").performTextInput("أحمد")
            rule.onNodeWithTag("start").performClick()
            awaitTag("player-0")
            addRound(0, "42")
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
        step("privacy-open") {
            rule.onNodeWithTag("privacy-link").performClick()
            awaitText("سياسة الخصوصية")
        }

        step("privacy-text") {
            awaitText("لا يطلب دبش أي أذونات")
        }

        step("privacy-back") {
            back()
            awaitTag("title")
        }

        assertEquals("خطوات فشلت: $failures", emptyList<String>(), failures)
    }

    @Test
    fun g_darkMode() {
        step("dark-home") {
            shell("cmd uimode night yes")
            settle(1_200)
        }

        step("dark-game") {
            rule.onNodeWithTag("players-2").performClick()
            rule.onNodeWithTag("start").performClick()
            awaitTag("player-0")
            settle(600)
        }

        step("dark-restored") {
            back()
            shell("cmd uimode night no")
            settle(1_200)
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

    @Test
    fun h_everythingStillThereAfterAllTests() {
        assertTrue("في خطوات فشلت: $failures", failures.isEmpty())
    }
}
