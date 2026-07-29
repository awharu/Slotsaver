package nz.co.slotsaver.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import nz.co.slotsaver.ui.theme.AnticipationRed
import nz.co.slotsaver.ui.theme.GoldDeep
import nz.co.slotsaver.ui.theme.GoldHighlight
import nz.co.slotsaver.ui.theme.GoldPrimary
import nz.co.slotsaver.ui.theme.GoldShadow
import nz.co.slotsaver.ui.theme.OnPrimary
import nz.co.slotsaver.ui.theme.SpendRed
import nz.co.slotsaver.ui.theme.SpendRedDeep
import nz.co.slotsaver.ui.theme.WinGreen
import nz.co.slotsaver.ui.theme.WinGreenBright

/**
 * The big "SPIN" button. Designed to be impossible to miss:
 *  - Large red circular body with gold rim
 *  - "SPIN" text in bold white
 *  - When enabled: subtle pulse glow animation
 *  - When disabled (mid-spin): dimmed, no animation, no clicks
 *  - When pressed: slight scale-down for tactile feel
 *
 * The button is the primary action surface — almost everything else
 * flows from it.
 */
@Composable
fun SpinButton(
    enabled: Boolean,
    onClick: () -> Unit,
    label: String = "SPIN",
    sublabel: String? = null,
    commitAmountLabel: String? = null,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "spin-button")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1100),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Box(
        modifier = modifier
            .size(120.dp)
            .scale(if (enabled) pulse else 1f)
            .alpha(if (enabled) 1f else 0.45f)
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFFF6B6B),
                        SpendRed,
                        SpendRedDeep,
                        Color(0xFF4A0000)
                    ),
                    center = Offset(0.4f, 0.4f)
                )
            )
            .border(
                width = 6.dp,
                brush = Brush.linearGradient(
                    colors = listOf(GoldHighlight, GoldPrimary, GoldDeep, GoldShadow)
                ),
                shape = CircleShape
            )
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        // Inner gold ring
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = GoldDeep,
                radius = size.minDimension / 2 - 6f,
                center = Offset(size.width / 2, size.height / 2),
                style = Stroke(width = 3f)
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = label,
                color = Color.White,
                style = MaterialTheme.typography.displaySmall,
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Black
            )
            if (commitAmountLabel != null) {
                Text(
                    text = commitAmountLabel,
                    color = GoldHighlight,
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center
                )
            }
            if (sublabel != null) {
                Text(
                    text = sublabel,
                    color = Color.White.copy(alpha = 0.8f),
                    style = MaterialTheme.typography.labelSmall,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

/**
 * "Bet amount" picker row — shows the current commit amount with +/- buttons
 * and preset chips for $1 / $2 / $5 / $10.
 */
@Composable
fun CommitAmountPicker(
    currentCents: Int,
    onSetCents: (Int) -> Unit,
    enabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    val presetsCents = listOf(100, 200, 500, 1_000)
    val presetsDollars = listOf("$1", "$2", "$5", "$10")

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.horizontalGradient(
                    colors = listOf(Color(0xFF1A0A02), Color(0xFF0D0805), Color(0xFF1A0A02))
                ),
                shape = RoundedCornerShape(12.dp)
            )
            .border(1.dp, GoldDeep, RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = "PER SPIN",
            color = Color(0xFFC9B79C),
            style = MaterialTheme.typography.labelMedium
        )
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            presetsCents.zip(presetsDollars).forEach { (cents, label) ->
                val selected = cents == currentCents
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            if (selected) Brush.verticalGradient(
                                colors = listOf(GoldHighlight, GoldPrimary, GoldDeep)
                            )
                            else Brush.verticalGradient(
                                colors = listOf(Color(0xFF2A1A0A), Color(0xFF1A0A02))
                            )
                        )
                        .border(
                            width = 1.dp,
                            color = if (selected) GoldHighlight else GoldDeep,
                            shape = RoundedCornerShape(8.dp)
                        )
                        .clickable(enabled = enabled) { onSetCents(cents) }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = label,
                        color = if (selected) OnPrimary else Color(0xFFC9B79C),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}
