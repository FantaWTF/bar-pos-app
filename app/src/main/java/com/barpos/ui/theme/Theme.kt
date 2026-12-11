package com.barpos.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.TopAppBarColors
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val FknfColorScheme = darkColorScheme(
    primary = FknfCrimsonBright,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF4A0D26),
    onPrimaryContainer = Color(0xFFFFD9E4),
    inversePrimary = FknfCrimson,
    secondary = Sky,
    onSecondary = Color(0xFF00243A),
    secondaryContainer = Color(0xFF173A55),
    onSecondaryContainer = Color(0xFFCDE9FF),
    tertiary = Gold,
    onTertiary = Color(0xFF3A2A00),
    tertiaryContainer = Color(0xFF4A3A10),
    onTertiaryContainer = Color(0xFFFFE6A8),
    background = Night0,
    onBackground = TextHigh,
    surface = Night1,
    onSurface = TextHigh,
    surfaceVariant = Night3,
    onSurfaceVariant = TextMuted,
    surfaceTint = Color.Transparent,
    surfaceDim = Night0,
    surfaceBright = Night4,
    surfaceContainerLowest = Night0,
    surfaceContainerLow = Night1,
    surfaceContainer = Night2,
    surfaceContainerHigh = Night3,
    surfaceContainerHighest = Night4,
    inverseSurface = TextHigh,
    inverseOnSurface = Night1,
    outline = NightOutline,
    outlineVariant = NightOutlineVariant,
    error = Rose,
    onError = Color(0xFF3A0010),
    errorContainer = NegativeRedContainer,
    onErrorContainer = Color(0xFFFFD9DE),
    scrim = Color.Black,
)

private val FknfShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

@Composable
fun BarPosTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = FknfColorScheme,
        typography = Typography,
        shapes = FknfShapes,
        content = content
    )
}

/** Top bar colours shared by the admin and history screens. */
@Composable
fun fknfTopBarColors(): TopAppBarColors = TopAppBarDefaults.topAppBarColors(
    containerColor = Night1,
    titleContentColor = TextHigh,
    navigationIconContentColor = TextHigh,
    actionIconContentColor = TextHigh
)
