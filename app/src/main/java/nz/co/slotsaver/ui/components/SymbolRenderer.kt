package nz.co.slotsaver.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.Text
import nz.co.slotsaver.domain.model.SlotSymbol
import nz.co.slotsaver.ui.theme.AnticipationAmber
import nz.co.slotsaver.ui.theme.AnticipationRed
import nz.co.slotsaver.ui.theme.GoldDeep
import nz.co.slotsaver.ui.theme.GoldHighlight
import nz.co.slotsaver.ui.theme.GoldPrimary
import nz.co.slotsaver.ui.theme.GoldShadow
import nz.co.slotsaver.ui.theme.OnPrimary
import nz.co.slotsaver.ui.theme.OnSurface
import nz.co.slotsaver.ui.theme.RoseGold
import nz.co.slotsaver.ui.theme.RoseGoldDeep
import nz.co.slotsaver.ui.theme.SymbolBar
import nz.co.slotsaver.ui.theme.SymbolBell
import nz.co.slotsaver.ui.theme.SymbolCherry
import nz.co.slotsaver.ui.theme.SymbolDiamond
import nz.co.slotsaver.ui.theme.SymbolLemon
import nz.co.slotsaver.ui.theme.SymbolOrange
import nz.co.slotsaver.ui.theme.SymbolPlum
import nz.co.slotsaver.ui.theme.SymbolScatter
import nz.co.slotsaver.ui.theme.SymbolSeven
import nz.co.slotsaver.ui.theme.SymbolWild
import kotlin.math.cos
import kotlin.math.sin

/**
 * Renders a single [SlotSymbol] as a vector illustration on a Compose Canvas.
 *
 * All symbols share the same drawing conventions so the reel set looks
 * cohesive: gradient fill, drop shadow, highlight gloss, and a gold rim
 * for the standard set. Wilds and scatters break the convention with a
 * "burst" frame so they read as specials at a glance.
 *
 * The drawings are designed to be readable at reel-cell sizes from 80dp
 * to 160dp; fine details (highlights, gloss) scale gracefully.
 */
@Composable
fun SymbolRenderer(
    symbol: SlotSymbol,
    modifier: Modifier = Modifier,
    cellSize: Dp = 96.dp,
    highlighted: Boolean = false
) {
    val high = if (highlighted) 1f else 0f
    Box(
        modifier = modifier.size(cellSize),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(cellSize)) {
            drawSymbol(symbol, highlight = high)
        }
    }
}

private fun DrawScope.drawSymbol(symbol: SlotSymbol, highlight: Float) {
    val w = size.width
    val h = size.height
    val center = Offset(w / 2f, h / 2f)
    val radius = minOf(w, h) * 0.40f

    when (symbol) {
        SlotSymbol.CHERRY  -> drawCherry(center, radius)
        SlotSymbol.LEMON   -> drawLemon(center, radius)
        SlotSymbol.ORANGE  -> drawOrange(center, radius)
        SlotSymbol.PLUM    -> drawPlum(center, radius)
        SlotSymbol.BELL    -> drawBell(center, radius)
        SlotSymbol.BAR     -> drawBar(center, radius)
        SlotSymbol.SEVEN   -> drawSeven(center, radius)
        SlotSymbol.DIAMOND -> drawDiamond(center, radius)
        SlotSymbol.WILD    -> drawWild(center, radius, highlight)
        SlotSymbol.SCATTER -> drawScatter(center, radius, highlight)
    }
}

// ─────────────────────────────────────────────────────────────────────────────
//  Drawing primitives
// ─────────────────────────────────────────────────────────────────────────────

private fun DrawScope.drawDropShadow(center: Offset, radius: Float, offsetY: Float = radius * 0.12f) {
    drawCircle(
        color = Color.Black.copy(alpha = 0.55f),
        radius = radius * 1.05f,
        center = Offset(center.x, center.y + offsetY)
    )
}

private fun DrawScope.drawGlossyCircle(
    center: Offset,
    radius: Float,
    body: Brush,
    rim: Color,
    glossOffset: Float = -radius * 0.4f
) {
    // Body
    drawCircle(brush = body, radius = radius, center = center)
    // Rim
    drawCircle(
        color = rim,
        radius = radius,
        center = center,
        style = Stroke(width = radius * 0.06f)
    )
    // Top-left gloss
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color.White.copy(alpha = 0.55f), Color.Transparent),
            center = Offset(center.x + glossOffset, center.y + glossOffset),
            radius = radius * 0.7f
        ),
        radius = radius * 0.7f,
        center = Offset(center.x + glossOffset, center.y + glossOffset)
    )
}

private fun DrawScope.drawCherry(center: Offset, radius: Float) {
    val left  = Offset(center.x - radius * 0.55f, center.y + radius * 0.25f)
    val right = Offset(center.x + radius * 0.55f, center.y + radius * 0.25f)
    val cherryR = radius * 0.65f

    drawDropShadow(left, cherryR)
    drawDropShadow(right, cherryR)

    drawGlossyCircle(
        center = left,
        radius = cherryR,
        body = Brush.radialGradient(
            colors = listOf(Color(0xFFFF6B7A), SymbolCherry, Color(0xFF8B0000)),
            center = left
        ),
        rim = Color(0xFF6B0000)
    )
    drawGlossyCircle(
        center = right,
        radius = cherryR,
        body = Brush.radialGradient(
            colors = listOf(Color(0xFFFF6B7A), SymbolCherry, Color(0xFF8B0000)),
            center = right
        ),
        rim = Color(0xFF6B0000)
    )

    // Stems — two thin curves meeting at a leaf
    val stemPath = Path().apply {
        moveTo(left.x, left.y - cherryR)
        quadraticBezierTo(
            left.x - radius * 0.2f, left.y - radius * 1.2f,
            center.x, center.y - radius * 1.3f
        )
        quadraticBezierTo(
            right.x + radius * 0.2f, right.y - radius * 1.2f,
            right.x, right.y - cherryR
        )
    }
    drawPath(stemPath, color = Color(0xFF2E5D2E), style = Stroke(width = radius * 0.08f))

    // Leaf
    val leafPath = Path().apply {
        moveTo(center.x, center.y - radius * 1.3f)
        quadraticBezierTo(
            center.x + radius * 0.4f, center.y - radius * 1.6f,
            center.x + radius * 0.55f, center.y - radius * 1.0f
        )
        quadraticBezierTo(
            center.x + radius * 0.2f, center.y - radius * 1.0f,
            center.x, center.y - radius * 1.3f
        )
        close()
    }
    drawPath(
        leafPath,
        brush = Brush.linearGradient(
            colors = listOf(Color(0xFF66BB6A), Color(0xFF2E7D32)),
            start = Offset(center.x, center.y - radius * 1.6f),
            end = Offset(center.x + radius * 0.55f, center.y - radius * 1.0f)
        )
    )
    // Leaf vein
    drawPath(
        Path().apply {
            moveTo(center.x, center.y - radius * 1.3f)
            lineTo(center.x + radius * 0.45f, center.y - radius * 1.15f)
        },
        color = Color(0xFF1B5E20).copy(alpha = 0.5f),
        style = Stroke(width = radius * 0.04f)
    )
}

private fun DrawScope.drawLemon(center: Offset, radius: Float) {
    drawDropShadow(center, radius)
    val body = Path().apply {
        // Lemon ellipse, tilted
        val tilt = 0.35f
        val rx = radius * 1.05f
        val ry = radius * 0.75f
        addOval(
            androidx.compose.ui.geometry.Rect(
                left = center.x - rx,
                top = center.y - ry,
                right = center.x + rx,
                bottom = center.y + ry
            )
        )
    }
    rotate(degrees = -20f, pivot = center) {
        drawPath(
            body,
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFFFDE7), SymbolLemon, Color(0xFFF9A825)),
                center = Offset(center.x - radius * 0.3f, center.y - radius * 0.2f),
                radius = radius * 1.2f
            )
        )
        drawPath(body, color = Color(0xFFB8860B), style = Stroke(width = radius * 0.05f))
    }
    // Tip nubs
    drawCircle(Color(0xFFE6A800), radius = radius * 0.08f, center = Offset(center.x - radius * 1.0f, center.y))
    drawCircle(Color(0xFFE6A800), radius = radius * 0.08f, center = Offset(center.x + radius * 1.0f, center.y))
    // Leaf
    val leafPath = Path().apply {
        moveTo(center.x - radius * 0.9f, center.y - radius * 0.15f)
        quadraticBezierTo(
            center.x - radius * 0.6f, center.y - radius * 0.9f,
            center.x, center.y - radius * 0.4f
        )
        quadraticBezierTo(
            center.x - radius * 0.4f, center.y - radius * 0.2f,
            center.x - radius * 0.9f, center.y - radius * 0.15f
        )
        close()
    }
    drawPath(
        leafPath,
        brush = Brush.linearGradient(
            colors = listOf(Color(0xFF66BB6A), Color(0xFF2E7D32))
        )
    )
}

private fun DrawScope.drawOrange(center: Offset, radius: Float) {
    drawDropShadow(center, radius)
    drawGlossyCircle(
        center = center,
        radius = radius,
        body = Brush.radialGradient(
            colors = listOf(Color(0xFFFFB74D), SymbolOrange, Color(0xFFBF360C)),
            center = Offset(center.x - radius * 0.25f, center.y - radius * 0.3f),
            radius = radius * 1.2f
        ),
        rim = Color(0xFF6B1F00)
    )
    // Segment hint
    for (i in 0 until 4) {
        val angle = i * 90f
        val end = Offset(
            center.x + (radius * 0.7f) * cos(Math.toRadians(angle.toDouble())).toFloat(),
            center.y + (radius * 0.7f) * sin(Math.toRadians(angle.toDouble())).toFloat()
        )
        drawLine(
            color = Color(0xFF6B1F00).copy(alpha = 0.4f),
            start = center,
            end = end,
            strokeWidth = radius * 0.04f
        )
    }
    // Leaf
    val leafPath = Path().apply {
        moveTo(center.x + radius * 0.6f, center.y - radius * 0.8f)
        quadraticBezierTo(
            center.x + radius * 1.0f, center.y - radius * 0.5f,
            center.x + radius * 0.4f, center.y - radius * 0.3f
        )
        close()
    }
    drawPath(
        leafPath,
        brush = Brush.linearGradient(
            colors = listOf(Color(0xFF66BB6A), Color(0xFF2E7D32))
        )
    )
}

private fun DrawScope.drawPlum(center: Offset, radius: Float) {
    drawDropShadow(center, radius)
    drawGlossyCircle(
        center = center,
        radius = radius,
        body = Brush.radialGradient(
            colors = listOf(Color(0xFFCE93D8), SymbolPlum, Color(0xFF4A148C)),
            center = Offset(center.x - radius * 0.3f, center.y - radius * 0.3f),
            radius = radius * 1.2f
        ),
        rim = Color(0xFF2E0852)
    )
    // Cleft
    drawLine(
        color = Color(0xFF2E0852).copy(alpha = 0.6f),
        start = Offset(center.x, center.y - radius),
        end = Offset(center.x, center.y + radius),
        strokeWidth = radius * 0.04f
    )
    // Stem
    drawLine(
        color = Color(0xFF2E0852),
        start = Offset(center.x, center.y - radius),
        end = Offset(center.x + radius * 0.1f, center.y - radius * 1.4f),
        strokeWidth = radius * 0.08f
    )
    // Leaf
    val leafPath = Path().apply {
        moveTo(center.x + radius * 0.1f, center.y - radius * 1.4f)
        quadraticBezierTo(
            center.x + radius * 0.6f, center.y - radius * 1.6f,
            center.x + radius * 0.5f, center.y - radius * 1.0f
        )
        close()
    }
    drawPath(
        leafPath,
        brush = Brush.linearGradient(
            colors = listOf(Color(0xFF66BB6A), Color(0xFF2E7D32))
        )
    )
}

private fun DrawScope.drawBell(center: Offset, radius: Float) {
    drawDropShadow(center, radius)
    val bellPath = Path().apply {
        // Bell body
        moveTo(center.x - radius * 0.85f, center.y + radius * 0.4f)
        quadraticBezierTo(
            center.x - radius * 0.9f, center.y - radius * 0.7f,
            center.x, center.y - radius * 0.95f
        )
        quadraticBezierTo(
            center.x + radius * 0.9f, center.y - radius * 0.7f,
            center.x + radius * 0.85f, center.y + radius * 0.4f
        )
        close()
    }
    drawPath(
        bellPath,
        brush = Brush.linearGradient(
            colors = listOf(GoldHighlight, SymbolBell, GoldDeep, GoldShadow),
            start = Offset(center.x, center.y - radius),
            end = Offset(center.x, center.y + radius)
        )
    )
    drawPath(bellPath, color = GoldShadow, style = Stroke(width = radius * 0.06f))

    // Bell rim
    drawRoundRect(
        brush = Brush.horizontalGradient(
            colors = listOf(GoldDeep, GoldHighlight, GoldDeep)
        ),
        topLeft = Offset(center.x - radius * 0.95f, center.y + radius * 0.3f),
        size = Size(radius * 1.9f, radius * 0.35f),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(radius * 0.1f)
    )

    // Clapper
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(GoldHighlight, GoldDeep),
            center = center
        ),
        radius = radius * 0.22f,
        center = Offset(center.x, center.y + radius * 0.7f)
    )
    drawCircle(
        color = GoldShadow,
        radius = radius * 0.22f,
        center = Offset(center.x, center.y + radius * 0.7f),
        style = Stroke(width = radius * 0.04f)
    )

    // Top loop
    drawCircle(
        color = GoldDeep,
        radius = radius * 0.12f,
        center = Offset(center.x, center.y - radius * 1.0f)
    )

    // Sparkle
    drawCircle(
        color = Color.White.copy(alpha = 0.8f),
        radius = radius * 0.08f,
        center = Offset(center.x - radius * 0.4f, center.y - radius * 0.3f)
    )
}

private fun DrawScope.drawBar(center: Offset, radius: Float) {
    drawDropShadow(center, radius)
    val barWidth = radius * 1.7f
    val barHeight = radius * 1.2f
    val left = center.x - barWidth / 2
    val top = center.y - barHeight / 2

    // Outer gold frame
    drawRoundRect(
        brush = Brush.linearGradient(
            colors = listOf(GoldHighlight, GoldPrimary, GoldDeep, GoldShadow),
            start = Offset(left, top),
            end = Offset(left + barWidth, top + barHeight)
        ),
        topLeft = Offset(left, top),
        size = Size(barWidth, barHeight),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(radius * 0.12f)
    )
    drawRoundRect(
        color = GoldShadow,
        topLeft = Offset(left, top),
        size = Size(barWidth, barHeight),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(radius * 0.12f),
        style = Stroke(width = radius * 0.06f)
    )

    // Inner red panel
    val innerInset = radius * 0.15f
    drawRoundRect(
        brush = Brush.linearGradient(
            colors = listOf(Color(0xFFFF6B6B), SymbolBar, Color(0xFF8B1F1F)),
            start = Offset(left + innerInset, top + innerInset),
            end = Offset(left + barWidth - innerInset, top + barHeight - innerInset)
        ),
        topLeft = Offset(left + innerInset, top + innerInset),
        size = Size(barWidth - 2 * innerInset, barHeight - 2 * innerInset),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(radius * 0.08f)
    )

    // "BAR" text
    // Drawn via native canvas. Using a simple painted text via drawIntoCanvas
    drawIntoCanvas { canvas ->
        val paint = android.graphics.Paint().apply {
            color = GoldHighlight.value.toInt() and 0xFFFFFF or 0xFF000000.toInt()
            textSize = barHeight * 0.55f
            typeface = android.graphics.Typeface.create(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD)
            isAntiAlias = true
            textAlign = android.graphics.Paint.Align.CENTER
            setShadowLayer(radius * 0.08f, 0f, radius * 0.04f, android.graphics.Color.BLACK)
        }
        val fm = paint.fontMetrics
        val baseline = center.y - (fm.ascent + fm.descent) / 2
        canvas.nativeCanvas.drawText("BAR", center.x, baseline, paint)
    }

    // Top gloss
    drawPath(
        Path().apply {
            moveTo(left + radius * 0.1f, top + radius * 0.1f)
            lineTo(left + barWidth - radius * 0.1f, top + radius * 0.1f)
            lineTo(left + barWidth - radius * 0.2f, top + barHeight * 0.4f)
            lineTo(left + radius * 0.2f, top + barHeight * 0.4f)
            close()
        },
        brush = Brush.verticalGradient(
            colors = listOf(Color.White.copy(alpha = 0.4f), Color.Transparent)
        )
    )
}

private fun DrawScope.drawSeven(center: Offset, radius: Float) {
    drawDropShadow(center, radius)
    // Blue diamond-shaped background
    val sevenPath = Path().apply {
        moveTo(center.x, center.y - radius)
        lineTo(center.x + radius * 0.95f, center.y + radius * 0.6f)
        lineTo(center.x, center.y + radius)
        lineTo(center.x - radius * 0.95f, center.y + radius * 0.6f)
        close()
    }
    drawPath(
        sevenPath,
        brush = Brush.linearGradient(
            colors = listOf(Color(0xFFEF5350), SymbolSeven, Color(0xFF6B0000)),
            start = Offset(center.x, center.y - radius),
            end = Offset(center.x, center.y + radius)
        )
    )
    drawPath(sevenPath, color = Color(0xFF3B0000), style = Stroke(width = radius * 0.06f))

    // Inner gold border
    val innerPath = Path().apply {
        val inset = radius * 0.12f
        moveTo(center.x, center.y - radius + inset)
        lineTo(center.x + radius * 0.83f, center.y + radius * 0.6f)
        lineTo(center.x, center.y + radius - inset)
        lineTo(center.x - radius * 0.83f, center.y + radius * 0.6f)
        close()
    }
    drawPath(innerPath, color = GoldPrimary, style = Stroke(width = radius * 0.04f))

    // "7" text
    drawIntoCanvas { canvas ->
        val paint = android.graphics.Paint().apply {
            color = GoldHighlight.value.toInt() and 0xFFFFFF or 0xFF000000.toInt()
            textSize = radius * 1.7f
            typeface = android.graphics.Typeface.create(android.graphics.Typeface.SERIF, android.graphics.Typeface.BOLD)
            isAntiAlias = true
            textAlign = android.graphics.Paint.Align.CENTER
            setShadowLayer(radius * 0.08f, 0f, radius * 0.05f, android.graphics.Color.BLACK)
        }
        val fm = paint.fontMetrics
        val baseline = center.y - (fm.ascent + fm.descent) / 2
        canvas.nativeCanvas.drawText("7", center.x, baseline, paint)
    }
}

private fun DrawScope.drawDiamond(center: Offset, radius: Float) {
    drawDropShadow(center, radius)
    val diamondPath = Path().apply {
        moveTo(center.x, center.y - radius)
        lineTo(center.x + radius * 0.85f, center.y)
        lineTo(center.x, center.y + radius)
        lineTo(center.x - radius * 0.85f, center.y)
        close()
    }
    // Top facet — lighter
    val topPath = Path().apply {
        moveTo(center.x, center.y - radius)
        lineTo(center.x + radius * 0.85f, center.y)
        lineTo(center.x, center.y)
        lineTo(center.x - radius * 0.85f, center.y)
        close()
    }
    drawPath(
        topPath,
        brush = Brush.linearGradient(
            colors = listOf(Color(0xFFB3E5FC), Color(0xFF4FC3F7), Color(0xFF0277BD)),
            start = Offset(center.x, center.y - radius),
            end = Offset(center.x, center.y)
        )
    )
    // Bottom facet — darker
    val bottomPath = Path().apply {
        moveTo(center.x - radius * 0.85f, center.y)
        lineTo(center.x + radius * 0.85f, center.y)
        lineTo(center.x, center.y + radius)
        close()
    }
    drawPath(
        bottomPath,
        brush = Brush.linearGradient(
            colors = listOf(Color(0xFF0277BD), Color(0xFF01579B)),
            start = Offset(center.x, center.y),
            end = Offset(center.x, center.y + radius)
        )
    )
    drawPath(diamondPath, color = Color(0xFF002F4B), style = Stroke(width = radius * 0.05f))

    // Highlights
    drawPath(
        Path().apply {
            moveTo(center.x - radius * 0.3f, center.y - radius * 0.5f)
            lineTo(center.x + radius * 0.4f, center.y - radius * 0.5f)
            lineTo(center.x + radius * 0.1f, center.y - radius * 0.1f)
            lineTo(center.x - radius * 0.2f, center.y - radius * 0.1f)
            close()
        },
        color = Color.White.copy(alpha = 0.7f)
    )

    // Sparkle cross
    drawCircle(color = Color.White, radius = radius * 0.12f, center = Offset(center.x - radius * 0.3f, center.y - radius * 0.5f))
}

private fun DrawScope.drawWild(center: Offset, radius: Float, highlight: Float) {
    // Bursting starburst background
    val spikes = 12
    val outerR = radius * 1.15f
    val innerR = radius * 0.7f
    val burstPath = Path()
    for (i in 0 until spikes * 2) {
        val angle = (i * 180 / spikes).toDouble()
        val r = if (i % 2 == 0) outerR else innerR
        val x = center.x + (r * cos(Math.toRadians(angle))).toFloat()
        val y = center.y + (r * sin(Math.toRadians(angle))).toFloat()
        if (i == 0) burstPath.moveTo(x, y) else burstPath.lineTo(x, y)
    }
    burstPath.close()

    drawPath(
        burstPath,
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0xFFB9F6CA),
                SymbolWild,
                Color(0xFF1B5E20)
            ),
            center = center,
            radius = outerR
        )
    )
    drawPath(burstPath, color = Color(0xFF003300), style = Stroke(width = radius * 0.04f))

    // "WILD" text
    drawIntoCanvas { canvas ->
        val paint = android.graphics.Paint().apply {
            color = OnPrimary.value.toInt() and 0xFFFFFF or 0xFF000000.toInt()
            textSize = radius * 0.9f
            typeface = android.graphics.Typeface.create(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD)
            isAntiAlias = true
            textAlign = android.graphics.Paint.Align.CENTER
            setShadowLayer(radius * 0.06f, 0f, radius * 0.04f, android.graphics.Color.BLACK)
        }
        val fm = paint.fontMetrics
        val baseline = center.y - (fm.ascent + fm.descent) / 2
        canvas.nativeCanvas.drawText("WILD", center.x, baseline, paint)
    }
}

private fun DrawScope.drawScatter(center: Offset, radius: Float, highlight: Float) {
    // Pink/magenta starburst
    val spikes = 10
    val outerR = radius * 1.1f
    val innerR = radius * 0.65f
    val burstPath = Path()
    for (i in 0 until spikes * 2) {
        val angle = (i * 180 / spikes).toDouble()
        val r = if (i % 2 == 0) outerR else innerR
        val x = center.x + (r * cos(Math.toRadians(angle))).toFloat()
        val y = center.y + (r * sin(Math.toRadians(angle))).toFloat()
        if (i == 0) burstPath.moveTo(x, y) else burstPath.lineTo(x, y)
    }
    burstPath.close()

    drawPath(
        burstPath,
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0xFFFFCDD2),
                SymbolScatter,
                Color(0xFF880E4F)
            ),
            center = center,
            radius = outerR
        )
    )
    drawPath(burstPath, color = Color(0xFF4A0023), style = Stroke(width = radius * 0.04f))

    // Inner ring
    drawCircle(
        color = Color(0xFFFFEBEE).copy(alpha = 0.5f),
        radius = radius * 0.55f,
        center = center,
        style = Stroke(width = radius * 0.06f)
    )

    // "SCATTER" text
    drawIntoCanvas { canvas ->
        val paint = android.graphics.Paint().apply {
            color = Color.White.value.toInt() and 0xFFFFFF or 0xFF000000.toInt()
            textSize = radius * 0.55f
            typeface = android.graphics.Typeface.create(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD)
            isAntiAlias = true
            textAlign = android.graphics.Paint.Align.CENTER
            setShadowLayer(radius * 0.04f, 0f, radius * 0.03f, android.graphics.Color.BLACK)
        }
        val fm = paint.fontMetrics
        val baseline = center.y - (fm.ascent + fm.descent) / 2
        canvas.nativeCanvas.drawText("SCATTER", center.x, baseline, paint)
    }
}

// Helper to access the native Android Canvas inside DrawScope
private inline fun DrawScope.drawIntoCanvas(block: (androidx.compose.ui.graphics.Canvas) -> Unit) {
    androidx.compose.ui.graphics.drawscope.drawIntoCanvas(this) { canvas -> block(canvas) }
}
