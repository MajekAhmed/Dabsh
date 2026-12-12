package com.majek.dabsh.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.majek.dabsh.ui.theme.Amber
import com.majek.dabsh.ui.theme.Navy

/**
 * The handful of marks the new screens use, drawn rather than imported.
 *
 * The design uses a domino for the teams card, a small group for solo, a check, a backspace and
 * a cup. Drawing them keeps the shapes on the brand's own geometry and adds no icon library to
 * the build.
 */
@Composable
fun CheckMark(tint: Color, size: Dp = 24.dp, stroke: Dp = 3.dp, modifier: Modifier = Modifier) {
    Canvas(modifier.size(size).clearAndSetSemantics { }) {
        val w = this.size.width
        val h = this.size.height
        val path = androidx.compose.ui.graphics.Path().apply {
            moveTo(w * 0.18f, h * 0.54f)
            lineTo(w * 0.42f, h * 0.78f)
            lineTo(w * 0.84f, h * 0.24f)
        }
        drawPath(path, tint, style = Stroke(width = stroke.toPx(), cap = StrokeCap.Round))
    }
}

@Composable
fun CrossMark(tint: Color, size: Dp = 24.dp, stroke: Dp = 3.dp, modifier: Modifier = Modifier) {
    Canvas(modifier.size(size).clearAndSetSemantics { }) {
        val w = this.size.width
        val h = this.size.height
        val sw = stroke.toPx()
        drawLine(tint, Offset(w * 0.2f, h * 0.2f), Offset(w * 0.8f, h * 0.8f), sw, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.8f, h * 0.2f), Offset(w * 0.2f, h * 0.8f), sw, StrokeCap.Round)
    }
}

@Composable
fun TrophyMark(tint: Color, size: Dp = 32.dp, modifier: Modifier = Modifier) {
    Canvas(modifier.size(size).clearAndSetSemantics { }) {
        val w = this.size.width
        val h = this.size.height
        val sw = w * 0.09f
        // Cup.
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.28f, h * 0.12f),
            size = Size(w * 0.44f, h * 0.42f),
            cornerRadius = CornerRadius(w * 0.1f)
        )
        // Handles.
        listOf(0.2f, 0.8f).forEach { x ->
            drawArc(
                color = tint,
                startAngle = if (x < 0.5f) 90f else 270f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(w * (x - 0.12f), h * 0.16f),
                size = Size(w * 0.24f, h * 0.26f),
                style = Stroke(width = sw)
            )
        }
        // Stem and base.
        drawLine(tint, Offset(w * 0.5f, h * 0.54f), Offset(w * 0.5f, h * 0.72f), sw, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.3f, h * 0.82f), Offset(w * 0.7f, h * 0.82f), sw * 1.6f, StrokeCap.Round)
    }
}

@Composable
fun PeopleMark(tint: Color, size: Dp = 28.dp, modifier: Modifier = Modifier) {
    Canvas(modifier.size(size).clearAndSetSemantics { }) {
        val w = this.size.width
        val h = this.size.height
        val r = w * 0.13f
        drawCircle(tint, r, Offset(w * 0.5f, h * 0.3f))
        drawCircle(tint, r * 0.85f, Offset(w * 0.2f, h * 0.4f))
        drawCircle(tint, r * 0.85f, Offset(w * 0.8f, h * 0.4f))
        drawArc(
            color = tint, startAngle = 180f, sweepAngle = 180f, useCenter = true,
            topLeft = Offset(w * 0.26f, h * 0.48f), size = Size(w * 0.48f, h * 0.44f)
        )
        listOf(0.04f, 0.96f).forEach { x ->
            drawArc(
                color = tint, startAngle = 180f, sweepAngle = 180f, useCenter = true,
                topLeft = Offset(w * (x - 0.18f), h * 0.56f), size = Size(w * 0.36f, h * 0.34f)
            )
        }
    }
}

/** The amber domino tile from the logo, with three pips a side. */
@Composable
fun DominoTile(
    modifier: Modifier = Modifier,
    tile: Color = Amber,
    pip: Color = Navy,
    rotation: Float = -8f
) {
    Canvas(modifier.rotate(rotation).clearAndSetSemantics { }) {
        val w = size.width
        val h = size.height
        drawRoundRect(tile, cornerRadius = CornerRadius(h * 0.2f))
        drawLine(pip, Offset(w * 0.5f, h * 0.2f), Offset(w * 0.5f, h * 0.8f), h * 0.055f)
        val r = h * 0.075f
        listOf(0.3f, 0.5f, 0.7f).forEach { y ->
            drawCircle(pip, r, Offset(w * 0.22f, h * y))
            drawCircle(pip, r, Offset(w * 0.78f, h * y))
        }
    }
}
