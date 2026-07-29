package nz.co.slotsaver.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import nz.co.slotsaver.domain.model.SpinResult
import nz.co.slotsaver.ui.theme.AnticipationAmber
import nz.co.slotsaver.ui.theme.AnticipationRed
import nz.co.slotsaver.ui.theme.GoldDeep
import nz.co.slotsaver.ui.theme.GoldHighlight
import nz.co.slotsaver.ui.theme.GoldPrimary
import nz.co.slotsaver.ui.theme.GoldShadow
import nz.co.slotsaver.ui.theme.OnPrimary
import nz.co.slotsaver.ui.theme.WinGreen
import nz.co.slotsaver.ui.theme.WinGreenBright
import nz.co.slotsaver.util.Currency

/**
 * The "BIG WIN" overlay that appears when a spin produces a high
 * celebration multiplier. Shows the multiplier prominently and the
 * "amount won" (which is purely visual — no money actually returns).
 *
 * Tiered:
 *  - multiplier >= 100 → "MEGA WIN" (loudest, longest)
 *  - multiplier >= 50  → "BIG WIN"
 *  - multiplier >= 10  → "WIN"
 *  - any win           → "NICE"
 *  - no win            → nothing
 */
@Composable
fun WinCelebration(
    result: SpinResult?,
    commitCents: Int,
    visible: Boolean,
    onTimeout: () -> Unit,
    modifier: Modifier = Modifier
) {
    var tier: WinTier? by remember { mutableStateOf(null) }
    var displayAmountCents by remember { mutableStateOf(0) }
    var displayMultiplier by remember { mutableStateOf(0) }

    LaunchedEffect(result, visible) {
        if (visible && result != null && result.isWin) {
            tier = WinTier.fromMultiplier(result.celebrationMultiplier)
            // Visual amount is commitCents * multiplier — purely celebratory.
            displayMultiplier = result.celebrationMultiplier
            displayAmountCents = commitCents * result.celebrationMultiplier
            val hold = when (tier) {
                WinTier.MEGA -> 3200L
                WinTier.BIG  -> 2400L
                WinTier.WIN  -> 1800L
                WinTier.NICE -> 1200L
                null -> 0L
            }
            delay(hold)
            onTimeout()
            tier = null
        } else if (!visible) {
            tier = null
        }
    }

    AnimatedVisibility(
        visible = visible && tier != null,
        enter = fadeIn() + scaleIn(initialScale = 0.4f),
        exit = fadeOut() + scaleOut(targetScale = 0.6f),
        modifier = modifier
    ) {
        val currentTier = tier ?: return@AnimatedVisibility
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            // Background flash
            val flashColor = when (currentTier) {
                WinTier.MEGA -> AnticipationRed
                WinTier.BIG  -> AnticipationAmber
                WinTier.WIN  -> WinGreen
                WinTier.NICE -> WinGreenBright
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .alpha(0.25f)
                    .background(flashColor)
            )

            // Central label
            Column(
                modifier = Modifier
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                GoldHighlight,
                                GoldPrimary,
                                GoldDeep,
                                Color(0xFF1A0A02)
                            )
                        ),
                        shape = RoundedCornerShape(24.dp)
                    )
                    .border(4.dp, GoldHighlight, RoundedCornerShape(24.dp))
                    .padding(horizontal = 32.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = currentTier.label,
                    color = OnPrimary,
                    style = MaterialTheme.typography.displayLarge,
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Black
                )
                if (displayMultiplier > 0) {
                    Text(
                        text = "${displayMultiplier}×",
                        color = OnPrimary.copy(alpha = 0.9f),
                        style = MaterialTheme.typography.displaySmall,
                        textAlign = TextAlign.Center
                    )
                }
                Text(
                    text = Currency.formatNzd(displayAmountCents),
                    color = OnPrimary,
                    style = MaterialTheme.typography.displayMedium,
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = "streak credit",
                    color = OnPrimary.copy(alpha = 0.7f),
                    style = MaterialTheme.typography.labelMedium,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

enum class WinTier(val label: String) {
    NICE("NICE"),
    WIN("WIN"),
    BIG("BIG WIN"),
    MEGA("MEGA WIN");

    companion object {
        fun fromMultiplier(mult: Int): WinTier? = when {
            mult >= 100 -> MEGA
            mult >= 50  -> BIG
            mult >= 10  -> WIN
            mult > 0    -> NICE
            else -> null
        }
    }
}
