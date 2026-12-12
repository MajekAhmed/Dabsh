package com.majek.dabsh.utils

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.majek.dabsh.R
import java.io.File
import java.io.FileOutputStream
import kotlin.random.Random

/** What the share card needs to say. Everything on it comes from the finished game. */
data class ShareCardData(
    val winnerName: String,
    val winnerScore: Int,
    val opponentName: String,
    val opponentScore: Int
)

/**
 * The share card is drawn, not composed.
 *
 * The design asks for an image the size of an Instagram post, and drawing it on a canvas gives
 * the exact 1080x1350 (or 1080x1080) pixels every time, on any device, with no view lifecycle
 * to wait for and nothing that depends on the screen it was generated on.
 */
object ShareCard {
    const val WIDTH = 1080
    const val HEIGHT_4X5 = 1350
    const val HEIGHT_1X1 = 1080

    private val NAVY = 0xFF13213C.toInt()
    private val AMBER = 0xFFFCA311.toInt()
    private val WHITE = Color.WHITE
    private val MUTED = 0xFF8A93A5.toInt()

    fun render(context: Context, data: ShareCardData, height: Int = HEIGHT_4X5): Bitmap {
        val width = WIDTH
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(NAVY)

        val black = ResourcesCompat.getFont(context, R.font.cairo_black) ?: Typeface.DEFAULT_BOLD
        val bold = ResourcesCompat.getFont(context, R.font.cairo_bold) ?: Typeface.DEFAULT_BOLD
        val regular = ResourcesCompat.getFont(context, R.font.cairo_regular) ?: Typeface.DEFAULT

        val sx = width / 1080f
        val sy = height / 1350f
        fun px(v: Float) = v * sx
        fun py(v: Float) = v * sy

        drawConfetti(canvas, width, height)

        // Logo lockup.
        val logo = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = black
            textSize = px(74f)
            color = WHITE
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(context.getString(R.string.brand_name), width / 2f, py(160f), logo)
        drawTile(canvas, width / 2f - px(72f), py(180f), px(144f), px(84f))

        val kicker = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = bold
            textSize = px(38f)
            color = AMBER
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(context.getString(R.string.winner_kicker), width / 2f, py(360f), kicker)

        val namePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = black
            textSize = px(104f)
            color = WHITE
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(data.winnerName.ifBlank { "لاعب" }, width / 2f, py(480f), namePaint)

        val divider = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = WHITE
            alpha = 60
            strokeWidth = px(2f)
        }
        canvas.drawLine(px(96f), py(540f), width - px(96f), py(540f), divider)

        // The winner's number on the right, the other side's on the left.
        val winnerScore = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = black
            textSize = px(150f)
            color = AMBER
            textAlign = Paint.Align.RIGHT
        }
        canvas.drawText("${data.winnerScore}", width - px(96f), py(700f), winnerScore)

        val otherScore = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = black
            textSize = px(110f)
            color = MUTED
            textAlign = Paint.Align.LEFT
        }
        canvas.drawText("${data.opponentScore}", px(96f), py(700f), otherScore)

        val label = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = bold
            textSize = px(34f)
            color = WHITE
            textAlign = Paint.Align.RIGHT
        }
        canvas.drawText(data.winnerName.ifBlank { "لاعب" }, width - px(96f), py(760f), label)

        val otherLabel = Paint(label).apply {
            color = MUTED
            textAlign = Paint.Align.LEFT
        }
        canvas.drawText(data.opponentName, px(96f), py(760f), otherLabel)

        // Foot: the tile and the app line.
        drawTile(canvas, width / 2f - px(56f), py(1010f), px(112f), px(66f))
        val foot = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = regular
            textSize = px(30f)
            color = MUTED
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(context.getString(R.string.share_card_footer), width / 2f, py(1130f), foot)

        return bitmap
    }

    private fun drawTile(canvas: Canvas, x: Float, y: Float, w: Float, h: Float) {
        val tile = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = AMBER }
        canvas.drawRoundRect(RectF(x, y, x + w, y + h), h * 0.2f, h * 0.2f, tile)
        val pip = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = NAVY }
        canvas.drawRect(x + w / 2f - h * 0.025f, y + h * 0.2f, x + w / 2f + h * 0.025f, y + h * 0.8f, pip)
        val r = h * 0.075f
        listOf(0.3f, 0.5f, 0.7f).forEach { fy ->
            canvas.drawCircle(x + w * 0.22f, y + h * fy, r, pip)
            canvas.drawCircle(x + w * 0.78f, y + h * fy, r, pip)
        }
    }

    private fun drawConfetti(canvas: Canvas, width: Int, height: Int) {
        val random = Random(11)
        val colours = intArrayOf(AMBER, WHITE, 0xFFB3BCCC.toInt(), 0xFFFFD98A.toInt())
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        repeat(70) {
            paint.color = colours[random.nextInt(colours.size)]
            val x = random.nextFloat() * width
            val y = random.nextFloat() * height
            val size = 8f + random.nextFloat() * 18f
            val save = canvas.save()
            canvas.rotate(-40f + random.nextFloat() * 80f, x, y)
            if (random.nextBoolean()) {
                canvas.drawCircle(x, y, size / 2f, paint)
            } else {
                canvas.drawRect(x, y, x + size, y + size * 0.55f, paint)
            }
            canvas.restoreToCount(save)
        }
    }
}

/** Saves the card and hands it to the share sheet as a picture. */
fun shareCard(context: Context, data: ShareCardData, height: Int = ShareCard.HEIGHT_4X5) {
    val bitmap = ShareCard.render(context, data, height)
    val dir = File(context.cacheDir, "share").apply { mkdirs() }
    val ratio = if (height == ShareCard.HEIGHT_1X1) "1x1" else "4x5"
    val file = File(dir, "dabsh-victory-$ratio-${System.currentTimeMillis()}.png")
    FileOutputStream(file).use { out -> bitmap.compress(Bitmap.CompressFormat.PNG, 100, out) }

    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "image/png"
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(intent, context.getString(R.string.action_share_card)))
}

/**
 * The result as one line of text, for the places a picture is the wrong shape: a group chat that
 * is already a wall of photos, or someone on a slow connection.
 */
fun shareResultText(context: Context, data: ShareCardData) {
    val line = buildString {
        append("${data.winnerName} كسب ${data.winnerScore}")
        if (data.opponentName.isNotBlank()) {
            append(" مقابل ${data.opponentName} ${data.opponentScore}")
        }
        append(" — دبش")
    }
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, line)
    }
    context.startActivity(Intent.createChooser(intent, context.getString(R.string.share_chooser_text)))
}
