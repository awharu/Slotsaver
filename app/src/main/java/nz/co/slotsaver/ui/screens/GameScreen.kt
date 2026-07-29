package nz.co.slotsaver.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.delay
import nz.co.slotsaver.ui.components.CommitAmountPicker
import nz.co.slotsaver.ui.components.ParticleSystem
import nz.co.slotsaver.ui.components.SavingsMeter
import nz.co.slotsaver.ui.components.SlotMachine
import nz.co.slotsaver.ui.components.SpinButton
import nz.co.slotsaver.ui.components.WinCelebration
import nz.co.slotsaver.ui.theme.GoldDeep
import nz.co.slotsaver.ui.theme.GoldHighlight
import nz.co.slotsaver.ui.theme.GoldPrimary
import nz.co.slotsaver.ui.theme.GoldShadow
import nz.co.slotsaver.ui.theme.OnPrimary
import nz.co.slotsaver.ui.theme.OnSurface
import nz.co.slotsaver.ui.theme.OnSurfaceDim
import nz.co.slotsaver.ui.theme.OnSurfaceMuted
import nz.co.slotsaver.ui.theme.SavedGreenBright
import nz.co.slotsaver.ui.theme.casinoBackground
import nz.co.slotsaver.util.Currency
import nz.co.slotsaver.util.DateUtils
import nz.co.slotsaver.viewmodel.GameViewModel
import nz.co.slotsaver.viewmodel.GoalsViewModel
import nz.co.slotsaver.viewmodel.SlotSaverViewModelFactory
import nz.co.slotsaver.viewmodel.SpinPreparation

@Composable
fun GameScreen() {
    val viewModel: GameViewModel = viewModel(factory = SlotSaverViewModelFactory.Factory)
    val goalsViewModel: GoalsViewModel = viewModel(factory = SlotSaverViewModelFactory.Factory)
    val view = LocalView.current

    val aggregate by viewModel.aggregate.collectAsState()
    val ui by viewModel.ui.collectAsState()
    val goalsState by goalsViewModel.state.collectAsState()

    // After a spin lands, hold the celebration visible for the tier
    // duration, then call onTimeout() to clear it.
    var showCelebration by remember { mutableStateOf(false) }
    var celebrationTrigger: Any? by remember { mutableStateOf(null) }

    val onSpinClick: () -> Unit = {
        if (!ui.isSpinning && aggregate.remainingThisWeekCents >= aggregate.commitAmountCents) {
            // Haptic: spin start
            if (view.isHapticFeedbackEnabled) {
                view.performHapticFeedback(android.view.HapticFeedbackConstants.CONTEXT_CLICK)
            }
            val prep = viewModel.prepareSpin()
            showCelebration = false
            celebrationTrigger = System.nanoTime()
            pendingCommit = prep
        }
    }

    // After the spin button is tapped, schedule the commit at the reel-stop
    // time so that the celebration fires only after the reels have settled.
    var pendingCommit by remember { mutableStateOf<SpinPreparation?>(null) }
    LaunchedEffect(pendingCommit) {
        val prep = pendingCommit ?: return@LaunchedEffect
        delay(1_400)  // matches SlotReel animation duration
        viewModel.commitSpin(prep)
        if ((viewModel.ui.value.lastResult?.isWin) == true) {
            showCelebration = true
        }
        // Haptic: spin end / reel stop
        if (view.isHapticFeedbackEnabled) {
            view.performHapticFeedback(android.view.HapticFeedbackConstants.VIRTUAL_KEY)
        }
        pendingCommit = null
    }

    Box(modifier = Modifier.fillMaxSize().casinoBackground()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            // Top meter
            SavingsMeter(
                lifetimeSavedCents = aggregate.lifetimeSavedCents,
                weeklyLimitCents = aggregate.weeklyLimitCents,
                committedThisWeekCents = aggregate.committedThisWeekCents,
                remainingThisWeekCents = aggregate.remainingThisWeekCents,
                goalName = goalsState.activeGoal?.name,
                goalTargetCents = goalsState.activeGoal?.targetCents
            )

            // Marquee
            Marquee(
                text = "JACKPOT SAVER · ${DateUtils.formatDay(System.currentTimeMillis()).uppercase()}",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )

            Spacer(Modifier.height(8.dp))

            // Slot machine — the star of the show
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                SlotMachine(
                    result = ui.lastResult,
                    spinning = ui.isSpinning
                )
            }

            Spacer(Modifier.height(20.dp))

            // Spin button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                SpinButton(
                    enabled = !ui.isSpinning && aggregate.remainingThisWeekCents >= aggregate.commitAmountCents,
                    onClick = {
                        if (pendingCommit == null) {
                            onSpinClick()
                        }
                    },
                    commitAmountLabel = Currency.formatNzd(aggregate.commitAmountCents)
                )
            }

            Spacer(Modifier.height(12.dp))

            // Commit amount picker
            CommitAmountPicker(
                currentCents = aggregate.commitAmountCents,
                onSetCents = { viewModel.setCommitAmount(it) },
                enabled = !ui.isSpinning,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(Modifier.height(16.dp))

            // Footer stats
            FooterStats(
                spinCount = aggregate.spinCount,
                lifetimeSavedCents = aggregate.lifetimeSavedCents,
                themeName = aggregate.themeId,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 16.dp)
            )

            Spacer(Modifier.height(24.dp))
        }

        // Particle system overlay
        ParticleSystem(
            trigger = celebrationTrigger.takeIf { showCelebration && ui.lastResult?.isWin == true },
            modifier = Modifier.fillMaxSize()
        )

        // Win celebration overlay
        WinCelebration(
            result = ui.lastResult,
            commitCents = aggregate.commitAmountCents,
            visible = showCelebration,
            onTimeout = { showCelebration = false; viewModel.clearStreakBonus() },
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
private fun Marquee(text: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .height(36.dp)
            .background(
                Brush.horizontalGradient(
                    colors = listOf(
                        GoldShadow,
                        GoldPrimary,
                        GoldHighlight,
                        GoldPrimary,
                        GoldShadow
                    )
                ),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = OnPrimary,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun FooterStats(
    spinCount: Int,
    lifetimeSavedCents: Int,
    themeName: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        StatCell(label = "SPINS", value = spinCount.toString())
        StatCell(label = "LIFETIME", value = Currency.formatNzd(lifetimeSavedCents))
        StatCell(label = "THEME", value = themeName.replace("_", " "))
    }
}

@Composable
private fun StatCell(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            color = OnSurfaceDim,
            style = MaterialTheme.typography.labelSmall
        )
        Text(
            text = value,
            color = OnSurface,
            style = MaterialTheme.typography.titleSmall
        )
    }
}
