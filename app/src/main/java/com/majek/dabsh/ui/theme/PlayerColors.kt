package com.majek.dabsh.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp

/**
 * The four player colours, all taken from the five-colour palette.
 *
 * Order is fixed by the design: the first player is navy, the second amber, the third black,
 * the fourth white. A team is the same idea with only the first two slots.
 */
enum class PlayerSlot(val surface: Color, val onSurface: Color) {
    NavySlot(Navy, White),
    AmberSlot(Amber, Navy),
    BlackSlot(Black, White),
    WhiteSlot(White, Navy);

    /** The panel inside the stripe: the same colour, shifted 9% toward its text colour. */
    val panel: Color get() = lerp(surface, onSurface, 0.09f)

    /** Keys and chips inside a panel sit one step further in. */
    val raised: Color get() = lerp(surface, onSurface, 0.18f)

    /** Black on a black background needs an edge to read as a surface; the others have one. */
    fun panelBorder(dark: Boolean): Color =
        if (dark && this == BlackSlot) Color(0xFF2A3A55) else onSurface.copy(alpha = 0.12f)

    companion object {
        fun of(index: Int): PlayerSlot = entries[index.coerceIn(0, entries.lastIndex)]
    }
}
