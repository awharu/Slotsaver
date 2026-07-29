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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import nz.co.slotsaver.ui.theme.GoldDeep
import nz.co.slotsaver.ui.theme.GoldHighlight
import nz.co.slotsaver.ui.theme.GoldPrimary
import nz.co.slotsaver.ui.theme.GoldShadow
import nz.co.slotsaver.ui.theme.OnSurface
import nz.co.slotsaver.ui.theme.OnSurfaceDim
import nz.co.slotsaver.ui.theme.OnSurfaceMuted
import nz.co.slotsaver.ui.theme.SavedGreen
import nz.co.slotsaver.ui.theme.SavedGreenBright
import nz.co.slotsaver.ui.theme.SpendRed
import nz.co.slotsaver.ui.theme.SpendRedDeep
import nz.co.slotsaver.ui.theme.Surface
import nz.co.slotsaver.ui.theme.SurfaceVariant
import nz.co.slotsaver.ui.theme.WinGreenBright
import nz.co.slotsaver.util.Currency

/**
 * The savings meter at the top of the game screen.
 *
 * Shows:
 *  - The user's lifetime saved amount (big)
 *  - A progress bar toward their active goal
 *  - The current week's budget (committed / limit) and remaining
 *
 * Designed to be glanceable: at a glance the user can see "I have
 * saved $X, I have $Y left this week, I'm Z% toward my goal."
 */
@Composable
fun SavingsMeter(
    lifetimeSavedCents: Int,
    weeklyLimitCents: Int,
    committedThisWeekCents: Int,
    remainingThisWeekCents: Int,
    goalName: String?,
    goalTargetCents: Int?,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF1A0A02),
                        Color(0xFF0D0805),
                        Color(0xFF0A0508)
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(GoldHighlight, GoldDeep, GoldShadow)
                ),
                shape = RoundedCornerShape(bottomStart = 12.dp, bottomEnd = 12.dp)
            )
            .padding(16.dp)
    ) {
        // Lifetime saved — big display
        Text(
            text = "LIFETIME SAVED",
            color = OnSurfaceMuted,
            style = MaterialTheme.typography.labelMedium
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = Currency.formatNzd(lifetimeSavedCents),
            color = SavedGreenBright,
            style = MaterialTheme.typography.displayMedium,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Start
        )

        Spacer(Modifier.height(12.dp))

        // Goal progress bar
        if (goalName != null && goalTargetCents != null && goalTargetCents > 0) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = goalName,
                    color = OnSurface,
                    style = MaterialTheme.typography.titleSmall
                )
                Text(
                    text = "${Currency.formatNzd(lifetimeSavedCents)} / ${Currency.formatNzd(goalTargetCents)}",
                    color = OnSurfaceMuted,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Spacer(Modifier.height(4.dp))
            ProgressBar(
                fraction = (lifetimeSavedCents.toFloat() / goalTargetCents).coerceIn(0f, 1f),
                height = 12.dp,
                trackColor = Color(0xFF1A0A02),
                fillBrush = Brush.horizontalGradient(
                    colors = listOf(SavedGreen, SavedGreenBright, Color(0xFF7CFFCB))
                ),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))
        }

        // Weekly budget strip
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "WEEKLY BUDGET",
                    color = OnSurfaceMuted,
                    style = MaterialTheme.typography.labelSmall
                )
                Text(
                    text = Currency.formatNzd(weeklyLimitCents),
                    color = OnSurface,
                    style = MaterialTheme.typography.titleSmall
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "COMMITTED",
                    color = OnSurfaceMuted,
                    style = MaterialTheme.typography.labelSmall
                )
                Text(
                    text = Currency.formatNzd(committedThisWeekCents),
                    color = SpendRed,
                    style = MaterialTheme.typography.titleSmall
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "REMAINING",
                    color = OnSurfaceMuted,
                    style = MaterialTheme.typography.labelSmall
                )
                Text(
                    text = Currency.formatNzd(remainingThisWeekCents),
                    color = if (remainingThisWeekCents > 0) SavedGreenBright else SpendRed,
                    style = MaterialTheme.typography.titleSmall
                )
            }
        }
    }
}

@Composable
fun ProgressBar(
    fraction: Float,
    height: Dp = 8.dp,
    trackColor: Color,
    fillBrush: Brush,
    modifier: Modifier = Modifier
) {
    val animatedFraction by animateFloatAsState(
        targetValue = fraction,
        animationSpec = tween(durationMillis = 600),
        label = "progress-bar"
    )
    Box(
        modifier = modifier
            .height(height)
            .clip(RoundedCornerShape(height / 2))
            .background(trackColor)
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(animatedFraction)
                .background(fillBrush)
        )
        // Gloss on top
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.18f),
                            Color.Transparent
                        )
                    )
                )
        )
    }
}
