// Dabsh Design System 1.0 - Compose theme
// fonts in res/font/: cairo_regular.ttf, cairo_bold.ttf, cairo_black.ttf
package com.majek.dabsh.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.majek.dabsh.R

// core palette (owner-approved)
val White = Color(0xFFFFFFFF)
val Grey = Color(0xFFE5E5E5)
val Amber = Color(0xFFFCA311)
val Navy = Color(0xFF13213C)
val Black = Color(0xFF000000)

// derived
val AmberPressed = Color(0xFFE08E00)
val AmberSoft = Color(0xFFFFF1D6)
val NavySurfaceAlt = Color(0xFF1B2C4E)
val TextSecondaryLight = Color(0xFF5B6273)
// Approved 2026-12-11: body text is navy, black is only for headings and the big numbers.
val HeadingLight = Black
val HeadingDark = White
val SuccessLight = Color(0xFF0B7A3E)
val ErrorLight = Color(0xFFB42318)
val TextMutedLight = Color(0xFF8A8F99)
val BorderLight = Color(0xFFE5E5E5)
val SuccessDark = Color(0xFF34D399)
val ErrorDark = Color(0xFFF87171)

private val LightColors = lightColorScheme(
    primary = Navy, onPrimary = White,
    secondary = Amber, onSecondary = Navy,
    background = White, onBackground = Navy,
    surface = White, onSurface = Navy,
    surfaceVariant = Grey, onSurfaceVariant = TextSecondaryLight,
    outline = Grey, error = ErrorLight, onError = White
)

private val DarkColors = darkColorScheme(
    primary = Amber, onPrimary = Navy,
    secondary = NavySurfaceAlt, onSecondary = White,
    background = Black, onBackground = White,
    surface = Navy, onSurface = White,
    surfaceVariant = NavySurfaceAlt, onSurfaceVariant = Color(0xFFB3BCCC),
    outline = Color(0xFF2A3A55), error = ErrorDark, onError = Black
)

val Cairo = FontFamily(
    Font(R.font.cairo_regular, FontWeight.Normal),
    Font(R.font.cairo_bold, FontWeight.Bold),
    Font(R.font.cairo_black, FontWeight.Black)
)

val DabshType = Typography(
    displayLarge = TextStyle(fontFamily = Cairo, fontWeight = FontWeight.Black, fontSize = 40.sp, lineHeight = 44.sp, letterSpacing = (-0.5).sp),
    headlineLarge = TextStyle(fontFamily = Cairo, fontWeight = FontWeight.Black, fontSize = 32.sp, lineHeight = 40.sp),
    headlineMedium = TextStyle(fontFamily = Cairo, fontWeight = FontWeight.Bold, fontSize = 24.sp, lineHeight = 32.sp),
    titleLarge = TextStyle(fontFamily = Cairo, fontWeight = FontWeight.Bold, fontSize = 20.sp, lineHeight = 28.sp),
    bodyLarge = TextStyle(fontFamily = Cairo, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 26.sp),
    bodyMedium = TextStyle(fontFamily = Cairo, fontWeight = FontWeight.Normal, fontSize = 13.sp, lineHeight = 18.sp),
    labelLarge = TextStyle(fontFamily = Cairo, fontWeight = FontWeight.Bold, fontSize = 16.sp, lineHeight = 20.sp, letterSpacing = 0.2.sp),
    labelSmall = TextStyle(fontFamily = Cairo, fontWeight = FontWeight.Bold, fontSize = 11.sp, lineHeight = 16.sp, letterSpacing = 1.2.sp)
)

val DabshShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

data class Spacing(val xs: Int = 4, val sm: Int = 8, val md: Int = 12, val lg: Int = 16,
                   val xl: Int = 24, val xxl: Int = 32, val xxxl: Int = 48)
val LocalSpacing = staticCompositionLocalOf { Spacing() }

/** Headings and the big score use this; body text uses onSurface. */
val LocalHeadingColor = staticCompositionLocalOf { HeadingLight }

@Composable
fun DabshTheme(dark: Boolean = false, content: @Composable () -> Unit) {
    CompositionLocalProvider(
        LocalHeadingColor provides if (dark) HeadingDark else HeadingLight
    ) {
        MaterialTheme(
            colorScheme = if (dark) DarkColors else LightColors,
            typography = DabshType,
            shapes = DabshShapes,
            content = content
        )
    }
}
