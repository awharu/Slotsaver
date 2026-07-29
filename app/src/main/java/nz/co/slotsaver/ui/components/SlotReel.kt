package nz.co.slotsaver.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseOutBack
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import nz.co.slotsaver.domain.model.SlotSymbol
import nz.co.slotsaver.ui.theme.ReelBackground
import nz.co.slotsaver.ui.theme.ReelShadow
import kotlin.random.Random

/**
 * One column of the slot machine. Renders a vertical strip of [SlotSymbol]s,
 * translating the strip to animate the reel.
 *
 * Layout:
 *  - Visible window is 3 cells tall, with a small gap between cells.
 *  - Each "row" in the column is [cellSize] tall; a [cellSpacing]-tall
 *    [Spacer] sits between rows. The Column's total height is
 *    `(cellSize + cellSpacing) * 3 - cellSpacing` (i.e. the visible window).
 *  - For each spin we pre-build a sequence of [SPIN_SEQUENCE_LENGTH]
 *    symbols. The last 6 entries are the result symbols + 3 buffer
 *    symbols (so the bounce-back has somewhere to land).
 *  - The translation is animated from 0 → (N * cellHeight) then bounces
 *    back to land on the result.
 *
 * During the animation, the translation is purely a function of the
 * elapsed time. The rest state (translation = 0) shows the result
 * symbols at the top of the column.
 */
@Composable
fun SlotReel(
    resultSymbols: List<SlotSymbol>,    // size 3: [top, middle, bottom]
    spinning: Boolean,
    cellSize: Dp = 96.dp,
    cellSpacing: Dp = 6.dp,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val rowHeightDp = cellSize + cellSpacing
    val rowHeightPx = with(density) { rowHeightDp.toPx() }
    val cellSizePx = with(density) { cellSize.toPx() }

    val sequence: List<SlotSymbol> = remember(resultSymbols) {
        buildSpinSequence(resultSymbols)
    }

    val offsetPx = remember { Animatable(0f) }

    LaunchedEffect(spinning, sequence) {
        if (spinning) {
            val targetPx = (sequence.size - 3) * rowHeightPx
            offsetPx.snapTo(0f)
            // Fast linear scroll through the sequence
            offsetPx.animateTo(
                targetValue = targetPx + rowHeightPx * 0.4f,  // overshoot slightly
                animationSpec = tween(
                    durationMillis = 900,
                    easing = LinearOutSlowInEasing
                )
            )
            // Bounce back to the resting position
            offsetPx.animateTo(
                targetValue = targetPx,
                animationSpec = tween(
                    durationMillis = 380,
                    easing = EaseOutBack
                )
            )
        } else {
            offsetPx.snapTo(0f)
        }
    }

    val visibleHeight = rowHeightDp * 3 - cellSpacing

    Box(
        modifier = modifier
            .width(cellSize)
            .height(visibleHeight)
            .clip(RoundedCornerShape(8.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(ReelBackground, Color(0xFF050302), ReelBackground)
                )
            )
    ) {
        // The reel strip. Translated vertically to animate.
        Column(
            modifier = Modifier
                .offset(y = with(density) { offsetPx.value.toDp() })
                .fillMaxSize()
        ) {
            sequence.forEachIndexed { idx, symbol ->
                SymbolRenderer(
                    symbol = symbol,
                    cellSize = cellSize,
                    modifier = Modifier
                        .width(cellSize)
                        .height(cellSize)
                )
                if (idx < sequence.size - 1) {
                    Spacer(Modifier.height(cellSpacing))
                }
            }
        }

        // Top/bottom fade overlays for the "viewing window" feel
        Box(
            modifier = Modifier
                .height(12.dp)
                .fillMaxSize()
                .align(Alignment.TopCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(ReelBackground.copy(alpha = 0.95f), Color.Transparent)
                    )
                )
        )
        Box(
            modifier = Modifier
                .height(12.dp)
                .fillMaxSize()
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, ReelBackground.copy(alpha = 0.95f))
                    )
                )
        )
    }
}

/**
 * Build the spin sequence: a long strip of random symbols ending in the
 * 3 result symbols + 3 buffer symbols (so the bounce-back has somewhere
 * to land without showing empty space).
 */
private const val SPIN_SEQUENCE_LENGTH = 36

private fun buildSpinSequence(resultSymbols: List<SlotSymbol>): List<SlotSymbol> {
    require(resultSymbols.size == 3) { "Result symbols must be 3 (top, mid, bottom)" }
    val random = Random.Default
    val all = SlotSymbol.entries.filter { it != SlotSymbol.SCATTER }
    val padding = List(SPIN_SEQUENCE_LENGTH - 6) {
        all[random.nextInt(all.size)]
    }
    return padding + resultSymbols + resultSymbols
}
