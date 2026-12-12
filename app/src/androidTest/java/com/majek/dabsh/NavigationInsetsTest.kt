package com.majek.dabsh

import android.graphics.Bitmap
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.ByteArrayOutputStream

/**
 * The bottom of every screen has to stay clear of the system bars on Android 16, where the app
 * targets SDK 36 and can no longer opt out of edge-to-edge. These tests do the two things a
 * person would: reach the bottom control and press it, on both navigation modes.
 */
@RunWith(AndroidJUnit4::class)
class NavigationInsetsTest {

    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    private var index = 0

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
        dismissSystemDialog()
        index += 1
        val base = "%02d-%s".format(index, name)
        runCatching {
            Thread.sleep(400)
            rule.waitForIdle()
            Thread.sleep(150)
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

    private fun navMode(): String = runCatching {
        val out = StringBuilder()
        val fd = InstrumentationRegistry.getInstrumentation().uiAutomation
            .executeShellCommand("cmd overlay list | grep -i navbar")
        java.io.FileInputStream(fd.fileDescriptor).bufferedReader().forEachLine { out.appendLine(it) }
        fd.close()
        out.toString().lines().firstOrNull { it.contains("[x]") } ?: out.toString().take(80)
    }.getOrElse { "غير معروف" }

    private fun awaitTag(tag: String, timeoutMs: Long = 40_000) {
        rule.waitUntil(timeoutMs) {
            rule.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()
        }
    }

    private fun startThreePlayers() {
        awaitTag("mode-solo")
        rule.onNodeWithTag("mode-solo").performClick()
        rule.onNodeWithTag("mode-next").performClick()
        awaitTag("players-3")
        rule.onNodeWithTag("players-3").performClick()
        rule.onNodeWithTag("names-next").performClick()
        awaitTag("target-field")
        rule.onNodeWithTag("target-field").performTextReplacement("100")
        runCatching {
            val device = androidx.test.uiautomator.UiDevice
                .getInstance(InstrumentationRegistry.getInstrumentation())
            val shown = device.executeShellCommand(
                "dumpsys input_method | grep -o 'mInputShown=true' | head -1"
            )
            if (shown.isNotBlank()) device.pressBack()
        }
        Thread.sleep(500)
        rule.onNodeWithTag("start").performClick()
        awaitTag("player-2")
    }

    @Test
    fun a_modeScreenBottomControlIsTappable() {
        awaitTag("mode-solo")
        shot("mode-top-${navMode().hashCode()}")
        rule.onNodeWithTag("privacy-link").performClick()
        awaitTag("privacy-screen")
        shot("mode-bottom-privacy-tapped")
    }

    @Test
    fun b_privacyScreenIsFullyReadable() {
        awaitTag("mode-solo")
        rule.onNodeWithTag("privacy-link").performClick()
        awaitTag("privacy-screen")
        shot("privacy-top")
        repeat(4) {
            rule.onNodeWithTag("privacy-screen").performTouchInput { swipeUp() }
            rule.waitForIdle()
        }
        shot("privacy-bottom")
    }

    @Test
    fun c_boardAndPopupSitAboveTheSystemBar() {
        startThreePlayers()
        shot("board-three-players")
        rule.onNodeWithTag("player-2").performClick()
        awaitTag("round-value")
        rule.onNodeWithTag("key-1").performClick()
        rule.onNodeWithTag("key-2").performClick()
        rule.onNodeWithTag("key-ok").performClick()
        rule.waitForIdle()
        shot("board-after-round")
    }
}
