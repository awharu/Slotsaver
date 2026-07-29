package nz.co.slotsaver.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * A simple particle system for the win celebration. Renders a burst of
 * gold coins + sparkles over the underlying content.
 *
 * The particle list is rebuilt each time [trigger] changes (e.g. when a
 * new win is detected). Particles then animate via frame-based physics
 * for [durationMs], then are cleaned up.
 */
@Composable
fun ParticleSystem(
    trigger: Any?,                 // change this to fire a new burst
    durationMs: Int = 1500,
    particleCount: Int = 60,
    modifier: Modifier = Modifier
) {
    var particles by remember { mutableStateOf<List<Particle>>(emptyList()) }
    var startTimeNanos by remember { mutableStateOf(0L) }
    var size by remember { mutableStateOf(IntSize.Zero) }

    LaunchedEffect(trigger) {
        if (trigger == null) {
            particles = emptyList()
            return@LaunchedEffect
        }
        val rng = Random.Default
        particles = List(particleCount) {
            val angle = rng.nextDouble(-Math.PI, 0.0)  // upper half-burst
            val speed = 4.0 + rng.nextDouble() * 8.0
            Particle(
                startXFraction = 0.5 + (rng.nextDouble() - 0.5) * 0.4,
                startYFraction = 0.55,
                vx = (cos(angle) * speed).toFloat(),
                vy = (sin(angle) * speed).toFloat(),
                size = 4f + rng.nextFloat() * 8f,
                color = listOf(
                    Color(0xFFFFE082),
                    Color(0xFFFFC93C),
                    Color(0xFFFFE0B2),
                    Color(0xFFFFD700)
                ).random(rng),
                spin = (rng.nextFloat() - 0.5f) * 12f
            )
        }
        startTimeNanos = System.nanoTime()
        // Animate by stepping elapsed time; the Canvas redraws each frame.
        val end = startTimeNanos + durationMs * 1_000_000L
        while (System.nanoTime() < end) {
            withFrameNanos { /* keep ticking */ }
        }
        particles = emptyList()
    }

    val progress by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(durationMillis = durationMs, easing = LinearEasing),
        label = "particle-progress"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        size = IntSize(size.width, size.height)
        if (particles.isEmpty()) return@Canvas

        val w = size.width.toFloat()
        val h = size.height.toFloat()
        val elapsedSec = (System.nanoTime() - startTimeNanos) / 1e9f
        val gravity = 9.8f * 60f
        val drag = 0.98f

        particles.forEach { p ->
            val t = elapsedSec
            val x = p.startXFraction * w + p.vx * t * 60f
            val y = p.startYFraction * h + p.vy * t * 60f + 0.5f * gravity * t * t
            val opacity = (1f - (t / (durationMs / 1000f))).coerceIn(0f, 1f)
            val radius = p.size * (1f - t * 0.4f).coerceAtLeast(0.3f)
            drawCircle(
                color = p.color.copy(alpha = opacity),
                radius = radius,
                center = Offset(x, y)
            )
            // Sparkle tail
            drawCircle(
                color = Color.White.copy(alpha = opacity * 0.6f),
                radius = radius * 0.4f,
                center = Offset(x - p.vx * 0.05f, y - p.vy * 0.05f)
            )
        }
    }
}

private data class Particle(
    val startXFraction: Double,
    val startYFraction: Double,
    val vx: Float,
    val vy: Float,
    val size: Float,
    val color: Color,
    val spin: Float
)
