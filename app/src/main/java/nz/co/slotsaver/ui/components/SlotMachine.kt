package nz.co.slotsaver.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import nz.co.slotsaver.domain.model.SpinResult
import nz.co.slotsaver.domain.model.WinningPayline
import nz.co.slotsaver.domain.model.PaylineSet
import nz.co.slotsaver.ui.theme.AnticipationAmber
import nz.co.slotsaver.ui.theme.AnticipationRed
import nz.co.slotsaver.ui.theme.GoldDeep
import nz.co.slotsaver.ui.theme.GoldHighlight
import nz.co.slotsaver.ui.theme.GoldPrimary
import nz.co.slotsaver.ui.theme.GoldShadow
import nz.co.slotsaver.ui.theme.OnSurface
import nz.co.slotsaver.ui.theme.OnSurfaceDim
import nz.co.slotsaver.ui.theme.OnSurfaceMuted
import nz.co.slotsaver.ui.theme.ReelBackground
import nz.co.slotsaver.ui.theme.ReelHighlight
import nz.co.slotsaver.ui.theme.Surface
import nz.co.slotsaver.ui.theme.SurfaceVariant
import nz.co.slotsaver.ui.theme.WinGreen
import nz.co.slotsaver.ui.theme.WinGreenBright

/**
 * The 5×3 slot grid. Renders the [SlotReel]s, a gold frame around the
 * whole grid, and the payline overlays for any [winningPaylines].
 *
 * The grid lives inside an outer cabinet frame with a gold rim, a dark
 * felt interior, and corner screws — a small touch but it sells the
 * "real pokie machine" feel.
 */
@Composable
fun SlotMachine(
    result: SpinResult?,
    spinning: Boolean,
    cellSize: Dp = 88.dp,
    cellSpacing: Dp = 8.dp,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .wrapContentSize()
            .background(Color.Transparent),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Cabinet frame around the reels
        Box(
            modifier = Modifier
                .background(
                    Brush.linearGradient(
                        colors = listOf(GoldHighlight, GoldPrimary, GoldDeep, GoldShadow)
                    ),
                    shape = RoundedCornerShape(20.dp)
                )
                .padding(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(SurfaceVariant, Surface, Color(0xFF120802))
                        ),
                        shape = RoundedCornerShape(16.dp)
                    )
                    .padding(12.dp)
            ) {
                // Reels row + payline overlay
                Box {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(cellSpacing),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Show either the result symbols or a default "?" reel
                        val grid = result?.visibleGrid
                        repeat(5) { reelIdx ->
                            val symbols = grid?.getOrNull(reelIdx)
                                ?: listOf(nz.co.slotsaver.domain.model.SlotSymbol.CHERRY,
                                          nz.co.slotsaver.domain.model.SlotSymbol.LEMON,
                                          nz.co.slotsaver.domain.model.SlotSymbol.ORANGE)
                            SlotReel(
                                resultSymbols = symbols,
                                spinning = spinning,
                                cellSize = cellSize,
                                cellSpacing = cellSpacing
                            )
                        }
                    }
                    // Payline overlay — drawn on top of the reels
                    if (result != null && !spinning) {
                        PaylineOverlay(
                            result = result,
                            cellSize = cellSize,
                            cellSpacing = cellSpacing,
                            modifier = Modifier
                                .width(cellSize * 5 + cellSpacing * 4)
                                .height((cellSize + cellSpacing) * 3 - cellSpacing)
                        )
                    }
                }
            }
        }

        // Bottom cabinet: "INSERT COIN" style marquee / payline indicator
        Spacer(Modifier.height(8.dp))
        PaylineIndicator(
            activePaylineCount = result?.winningPaylines?.size ?: 0,
            modifier = Modifier.width(cellSize * 5 + cellSpacing * 4)
        )
    }
}

/**
 * Dashed lines drawn over the reels showing which paylines hit.
 * Fades in for 1.5s after a win, then fades out.
 */
@Composable
fun PaylineOverlay(
    result: SpinResult,
    cellSize: Dp,
    cellSpacing: Dp,
    modifier: Modifier = Modifier
) {
    val alpha by animateFloatAsState(
        targetValue = if (result.isWin) 1f else 0f,
        animationSpec = tween(durationMillis = 400),
        label = "payline-alpha"
    )

    Canvas(modifier = modifier.alpha(alpha)) {
        val cellPx = cellSize.toPx()
        val gapPx = cellSpacing.toPx()
        val cellWithGap = cellPx + gapPx
        val cellHeight = cellPx  // the visible part (ignoring spacing) — symbols centered in their cells

        result.winningPaylines.forEach { win ->
            val payline = PaylineSet.all[win.paylineIndex]
            val points = payline.rows.mapIndexed { reelIdx, row ->
                val cx = (reelIdx + 0.5f) * cellWithGap - gapPx / 2f
                val cy = (row + 0.5f) * cellHeight
                Offset(cx, cy)
            }
            val pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
            // Glow underlay
            drawPath(
                androidx.compose.ui.graphics.Path().apply {
                    moveTo(points[0].x, points[0].y)
                    for (i in 1 until points.size) {
                        lineTo(points[i].x, points[i].y)
                    }
                },
                color = WinGreenBright.copy(alpha = 0.35f),
                style = Stroke(width = 18f)
            )
            // Dashed line on top
            drawPath(
                androidx.compose.ui.graphics.Path().apply {
                    moveTo(points[0].x, points[0].y)
                    for (i in 1 until points.size) {
                        lineTo(points[i].x, points[i].y)
                    }
                },
                color = WinGreenBright,
                style = Stroke(width = 4f, pathEffect = pathEffect)
            )
        }
    }
}

/**
 * Indicator strip below the reels showing how many paylines hit.
 * Lights up green when there's a win, dim gold otherwise.
 */
@Composable
fun PaylineIndicator(
    activePaylineCount: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .height(28.dp)
            .background(
                Brush.horizontalGradient(
                    colors = listOf(SurfaceVariant, Color(0xFF1A0A02), SurfaceVariant)
                ),
                shape = RoundedCornerShape(8.dp)
            )
            .border(1.dp, GoldDeep, RoundedCornerShape(8.dp))
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        androidx.compose.material3.Text(
            text = "PAYLINES",
            color = OnSurfaceMuted,
            style = androidx.compose.material3.MaterialTheme.typography.labelSmall
        )
        androidx.compose.material3.Text(
            text = if (activePaylineCount > 0) "$activePaylineCount HIT" else "—",
            color = if (activePaylineCount > 0) WinGreenBright else OnSurfaceDim,
            style = androidx.compose.material3.MaterialTheme.typography.labelMedium
        )
    }
}
