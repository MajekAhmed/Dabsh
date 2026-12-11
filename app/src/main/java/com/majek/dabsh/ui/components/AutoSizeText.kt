package com.majek.dabsh.ui.components

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp

/**
 * The size that makes [text] fit [maxWidthPx] without going under [minScale] of the style size.
 *
 * Shared by the auto-shrinking name and the target field, so "it fits" means one thing in the
 * app: the text is measured against the space it is given, and it is measured for the current
 * font scale, which is what a fixed sp size could not do.
 */
@Composable
fun fittedTextSize(
    text: String,
    style: TextStyle,
    maxWidthPx: Int,
    minScale: Float = 0.6f
): TextUnit {
    val measurer = rememberTextMeasurer()
    return remember(text, style, maxWidthPx, minScale) {
        val start = style.fontSize
        if (maxWidthPx <= 0 || text.isEmpty() || !start.isSp) {
            start
        } else {
            var size: TextUnit = start
            val floor = (start.value * minScale).sp
            while (size > floor) {
                val result = measurer.measure(
                    AnnotatedString(text),
                    style.copy(fontSize = size),
                    maxLines = 1
                )
                if (result.size.width <= maxWidthPx) break
                size = (size.value * 0.94f).sp
            }
            size
        }
    }
}

/**
 * A name that shrinks to fit instead of being cut.
 *
 * The design rule: a name is never truncated while it can still be read. It starts at the size
 * the stripe table gives, steps down until it fits the box it is given, stops at 60% of that
 * size, and only then falls back to an ellipsis. The composable measures its own width, so the
 * caller only has to hand it the space with fillMaxWidth.
 */
@Composable
fun AutoSizeText(
    text: String,
    style: TextStyle,
    modifier: Modifier = Modifier,
    minScale: Float = 0.6f,
    align: TextAlign = TextAlign.Center
) {
    val density = LocalDensity.current

    BoxWithConstraints(modifier) {
        val widthPx = with(density) { maxWidth.toPx() }.toInt()
        val fitted = fittedTextSize(text = text, style = style, maxWidthPx = widthPx, minScale = minScale)
        BasicText(
            text = text,
            modifier = Modifier.fillMaxWidth(),
            style = style.copy(fontSize = fitted, textAlign = align),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
