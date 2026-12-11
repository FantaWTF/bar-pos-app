package com.barpos.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// FKNF brand colours (sampled from the club logo on fknf.dk)
val FknfCrimson = Color(0xFFC60751)
val FknfCrimsonBright = Color(0xFFF0407A)
val FknfCrimsonDeep = Color(0xFF8E0539)
val FknfGray = Color(0xFF5F6062)

// "Night jump" surfaces: a dark sky, easy on the eyes in a dim clubhouse
val Night0 = Color(0xFF0A0E19)
val Night1 = Color(0xFF111727)
val Night2 = Color(0xFF172036)
val Night3 = Color(0xFF1E2944)
val Night4 = Color(0xFF283453)
val NightOutline = Color(0xFF3A4668)
val NightOutlineVariant = Color(0xFF29324D)

val TextHigh = Color(0xFFF3F5FB)
val TextMuted = Color(0xFFA3ACC6)

val Sky = Color(0xFF6CC7FF)
val Gold = Color(0xFFFFC857)
val Mint = Color(0xFF3EE0A1)
val Rose = Color(0xFFFF6B81)

// Kept for the existing screens: balance colours
val NegativeRed = Rose
val NegativeRedContainer = Color(0xFF4A1824)
val PositiveGreen = Mint

val CrimsonGradient = Brush.linearGradient(listOf(Color(0xFFFF2A72), FknfCrimson, FknfCrimsonDeep))
val SkyGlow = Brush.verticalGradient(listOf(Color(0xFF161E35), Night0))

// Accent colours for categories, avatars and tiles
val AccentPalette = listOf(
    Color(0xFFFFB547), // amber
    Color(0xFF4FD1E8), // cyan
    Color(0xFFB48CFF), // violet
    Color(0xFF6EE7A8), // green
    Color(0xFFFF6FA8), // pink
    Color(0xFFFFD75E), // yellow
    Color(0xFF7AA7FF), // blue
    Color(0xFFFF9F5A), // orange
)

fun accentFor(key: String): Color {
    if (key.isEmpty()) return AccentPalette[0]
    val h = key.lowercase().fold(7) { acc, c -> acc * 31 + c.code }
    return AccentPalette[Math.floorMod(h, AccentPalette.size)]
}
