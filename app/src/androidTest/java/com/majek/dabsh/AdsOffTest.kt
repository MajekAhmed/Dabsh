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
import com.majek.dabsh.ui.AdsHost
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.FixMethodOrder
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.MethodSorters
import java.io.ByteArrayOutputStream

/**
 * The ads-off build, photographed and measured on a real emulator.
 *
 * The claim being tested is not "the banner failed to load" but "there is no banner": no node
 * with the banner tag exists on any screen, in either orientation, from a cold start to the
 * victory popup. The test is skipped in the build that does carry ads, because there the strip
 * is supposed to be there.
 */
@RunWith(AndroidJUnit4::class)
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
class AdsOffTest {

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
                    android.os.Environment.DIRECTORY_DOWNLOADS + "/dabsh-shots-noads"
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
            publish("n%02d-%s.png".format(index, name), out.toByteArray())
        }
    }

    /** Nothing may sit in the banner's place: not an ad, not a placeholder, not a spacer. */
    private fun assertNoBanner(where: String) {
        val nodes = rule.onAllNodesWithTag("banner-slot").fetchSemanticsNodes()
        assertTrue("$where: لقيت مساحة بانر محجوزة، والمفروض مفيش ولا بكسل", nodes.isEmpty())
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

    @Test
    fun a_noBannerFromColdStartThroughTheGameToVictory() {
        assumeTrue("الاختبار ده للنسخة اللي مفيهاش إعلانات", !AdsHost.available)

        // Cold start: this activity is the first thing the process builds.
        awaitTag("mode-solo", 45_000)
        settle(700)
        assertNoBanner("الإقلاع البارد")
        shot("cold-start-mode")

        // Into a two-player game.
        rule.onNodeWithTag("mode-solo").performClick()
        rule.onNodeWithTag("mode-next").performClick()
        awaitTag("players-2")
        rule.onNodeWithTag("players-2").performClick()
        rule.onNodeWithTag("name-0").performTextInput("أحمد")
        rule.onNodeWithTag("name-1").performTextInput("محمود")
        closeKeyboard()
        rule.onNodeWithTag("names-next").performClick()
        awaitTag("target-field")
        rule.onNodeWithTag("target-field").performTextReplacement("50")
        closeKeyboard()
        rule.onNodeWithTag("start").performClick()
        awaitTag("player-1")
        settle()
        assertNoBanner("اللعب طولي")
        shot("in-game-portrait")

        device.setOrientationLeft()
        settle(1800)
        awaitTag("player-1")
        assertNoBanner("اللعب أفقي")
        shot("in-game-landscape")

        device.setOrientationNatural()
        settle(1800)
        awaitTag("player-1")

        // 50 points ends the game, so the victory popup is on screen.
        rule.onNodeWithTag("player-0").performClick()
        awaitTag("key-5")
        rule.onNodeWithTag("key-5").performClick()
        rule.onNodeWithTag("key-0").performClick()
        rule.onNodeWithTag("key-ok").performClick()
        awaitTag("share-card")
        settle()
        assertNoBanner("شاشة الفوز طولي")
        shot("victory-portrait")

        device.setOrientationLeft()
        settle(1800)
        awaitTag("share-card")
        assertNoBanner("شاشة الفوز أفقي")
        shot("victory-landscape")

        device.setOrientationNatural()
        settle(1500)
    }

    @Test
    fun b_noPrivacyOptionsButtonAndNoConsentScreen() {
        assumeTrue("الاختبار ده للنسخة اللي مفيهاش إعلانات", !AdsHost.available)
        awaitTag("mode-solo", 45_000)

        // The consent button only exists when the ad SDK does.
        rule.onNodeWithTag("privacy-link").performClick()
        awaitTag("privacy-screen")
        settle(600)
        assertTrue(
            "زر إعدادات الخصوصية موجود، والمفروض مفيش موافقة إعلانات في النسخة دي",
            rule.onAllNodesWithTag("privacy-options").fetchSemanticsNodes().isEmpty()
        )
        shot("privacy-no-ads-settings")
    }
}
