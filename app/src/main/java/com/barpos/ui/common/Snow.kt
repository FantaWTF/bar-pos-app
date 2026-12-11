package com.barpos.ui.common

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import java.time.LocalDate
import java.time.Month
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

/** The December easter egg is only active in December. */
fun isDecember(today: LocalDate = LocalDate.now()): Boolean = today.month == Month.DECEMBER

/**
 * Screenshot tests pin the snow to a chosen moment, because a test frame clock does not
 * advance like a real screen. The app itself never touches this.
 */
object SnowClock {
    internal val pinnedSeconds = mutableFloatStateOf(-1f)
    fun pin(seconds: Float) { pinnedSeconds.floatValue = seconds }
    fun release() { pinnedSeconds.floatValue = -1f }
}

private class Flake(
    val x0: Float,
    val y0: Float,
    val radiusDp: Float,
    val speed: Float,      // screen heights per second
    val swayAmp: Float,    // fraction of screen width
    val swayHz: Float,
    val phase: Float,
    val alpha: Float,
)

/**
 * Light falling snow drawn on top of the app. It has no pointer input, so every
 * tap goes straight through to the buttons underneath. Positions are a pure function
 * of time, so nothing accumulates and the draw pass is cheap even at 90 Hz.
 */
@Composable
fun SnowOverlay(modifier: Modifier = Modifier, flakeCount: Int = 80, seed: Int = 2026) {
    val flakes = remember(flakeCount, seed) {
        val rnd = Random(seed)
        List(flakeCount) {
            // Bigger flakes fall a little faster and are brighter: a soft parallax.
            val depth = rnd.nextFloat()
            Flake(
                x0 = rnd.nextFloat(),
                y0 = rnd.nextFloat(),
                radiusDp = 1.2f + depth * 2.6f,
                speed = 0.025f + depth * 0.05f + rnd.nextFloat() * 0.01f,
                swayAmp = 0.004f + rnd.nextFloat() * 0.01f,
                swayHz = 0.12f + rnd.nextFloat() * 0.25f,
                phase = rnd.nextFloat() * 2f * PI.toFloat(),
                alpha = 0.30f + depth * 0.55f,
            )
        }
    }
    var seconds by remember { mutableFloatStateOf(0f) }
    val pinned = SnowClock.pinnedSeconds.floatValue
    if (pinned < 0f) {
        LaunchedEffect(Unit) {
            val start = withFrameNanos { it }
            while (true) {
                withFrameNanos { now -> seconds = (now - start) / 1_000_000_000f }
            }
        }
    }
    Canvas(modifier.fillMaxSize()) {
        val t = if (pinned >= 0f) pinned else seconds
        val w = size.width
        val h = size.height
        for (f in flakes) {
            // Fall from just above the top edge to just below the bottom edge, then wrap.
            val travel = (f.y0 + f.speed * t) % 1.1f
            val y = (travel - 0.05f) * h
            val drift = 0.01f * t // a faint breeze
            val x = (((f.x0 + drift + f.swayAmp * sin(2f * PI.toFloat() * f.swayHz * t + f.phase)) % 1f) + 1f) % 1f * w
            val r = f.radiusDp * density
            val c = Offset(x, y)
            // Three soft layers instead of a gradient shader: cheap and looks like a fluffy flake.
            drawCircle(Color.White.copy(alpha = f.alpha * 0.07f), radius = r * 2.6f, center = c)
            drawCircle(Color.White.copy(alpha = f.alpha * 0.16f), radius = r * 1.7f, center = c)
            drawCircle(Color.White.copy(alpha = f.alpha), radius = r, center = c)
        }
    }
}
