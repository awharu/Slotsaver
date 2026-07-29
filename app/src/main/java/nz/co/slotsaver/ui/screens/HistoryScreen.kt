package nz.co.slotsaver.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import nz.co.slotsaver.data.db.entities.SpinRecord
import nz.co.slotsaver.ui.theme.GoldDeep
import nz.co.slotsaver.ui.theme.GoldHighlight
import nz.co.slotsaver.ui.theme.GoldPrimary
import nz.co.slotsaver.ui.theme.OnPrimary
import nz.co.slotsaver.ui.theme.OnSurface
import nz.co.slotsaver.ui.theme.OnSurfaceDim
import nz.co.slotsaver.ui.theme.OnSurfaceMuted
import nz.co.slotsaver.ui.theme.SavedGreenBright
import nz.co.slotsaver.ui.theme.SpendRed
import nz.co.slotsaver.ui.theme.Surface
import nz.co.slotsaver.ui.theme.SurfaceVariant
import nz.co.slotsaver.ui.theme.casinoBackground
import nz.co.slotsaver.util.Currency
import nz.co.slotsaver.util.DateUtils
import nz.co.slotsaver.viewmodel.HistoryViewModel
import nz.co.slotsaver.viewmodel.SlotSaverViewModelFactory

@Composable
fun HistoryScreen() {
    val viewModel: HistoryViewModel = viewModel(factory = SlotSaverViewModelFactory.Factory)
    val state by viewModel.state.collectAsState()

    // "Available to bank" = lifetime saved - total banked (so the user can see
    // how much of their savings pot is still un-transferred).
    val availableToBankCents = (state.lifetimeSavedCents).coerceAtLeast(0)

    var showBankDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .casinoBackground()
            .padding(16.dp)
    ) {
        Text(
            text = "HISTORY",
            color = GoldHighlight,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.ExtraBold
        )
        Spacer(Modifier.height(12.dp))

        // Summary cards
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SummaryCard(
                label = "LIFETIME SAVED",
                value = Currency.formatNzd(state.lifetimeSavedCents),
                color = SavedGreenBright,
                modifier = Modifier.weight(1f)
            )
            SummaryCard(
                label = "THIS WEEK",
                value = Currency.formatNzd(state.savedThisWeekCents),
                color = GoldPrimary,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SummaryCard(
                label = "SPINS",
                value = state.spins.size.toString(),
                color = OnSurface,
                modifier = Modifier.weight(1f)
            )
            SummaryCard(
                label = "WEEK SPINS",
                value = state.spinCountThisWeek.toString(),
                color = OnSurface,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(16.dp))

        // Bank button
        Button(
            onClick = { showBankDialog = true },
            colors = ButtonDefaults.buttonColors(
                containerColor = SavedGreenBright,
                contentColor = OnPrimary
            ),
            enabled = availableToBankCents > 0,
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
        ) {
            Text(
                text = "MARK AS BANKED: ${Currency.formatNzd(availableToBankCents)}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
        Text(
            text = "After you transfer your savings pot to your real bank account, " +
                  "tap above to record the transfer. The app does not move money itself.",
            color = OnSurfaceDim,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(top = 4.dp, start = 4.dp, end = 4.dp)
        )

        Spacer(Modifier.height(16.dp))

        // Spin list
        Text(
            text = "RECENT SPINS",
            color = OnSurfaceMuted,
            style = MaterialTheme.typography.labelLarge
        )
        Spacer(Modifier.height(8.dp))

        if (state.spins.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .background(Surface, RoundedCornerShape(12.dp))
                    .border(1.dp, OnSurfaceDim, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No spins yet. Go play!",
                    color = OnSurfaceMuted,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(state.spins, key = { it.id }) { spin ->
                    SpinRow(spin)
                }
            }
        }
    }

    if (showBankDialog) {
        AlertDialog(
            onDismissRequest = { showBankDialog = false },
            containerColor = Surface,
            titleContentColor = GoldPrimary,
            textContentColor = OnSurface,
            title = { Text("MARK AS BANKED") },
            text = {
                Column {
                    Text("Have you already transferred ${Currency.formatNzd(availableToBankCents)} to your bank?")
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "This is just a record-keeping action. " +
                              "Make sure the transfer has actually gone through first.",
                        color = OnSurfaceMuted,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.bankCurrentPot(availableToBankCents)
                    showBankDialog = false
                }) {
                    Text("YES, BANKED", color = SavedGreenBright, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showBankDialog = false }) {
                    Text("Not yet", color = OnSurfaceMuted)
                }
            }
        )
    }
}

@Composable
private fun SummaryCard(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(
                Brush.verticalGradient(
                    colors = listOf(SurfaceHigh, Surface, SurfaceVariant)
                ),
                RoundedCornerShape(12.dp)
            )
            .border(1.dp, GoldDeep, RoundedCornerShape(12.dp))
            .padding(12.dp)
    ) {
        Column {
            Text(
                text = label,
                color = OnSurfaceMuted,
                style = MaterialTheme.typography.labelSmall
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = value,
                color = color,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun SpinRow(spin: SpinRecord) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Surface, RoundedCornerShape(8.dp))
            .border(1.dp, OnSurfaceDim, RoundedCornerShape(8.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = DateUtils.formatTime(spin.timestampMs) + " · " + DateUtils.formatDay(spin.timestampMs),
                color = OnSurface,
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = if (spin.winningPaylineIndices.isEmpty()) "no win"
                        else "${spin.winningPaylineIndices.split(",").size} payline(s) · ${spin.celebrationMultiplier}×",
                color = if (spin.celebrationMultiplier > 0) GoldPrimary else OnSurfaceMuted,
                style = MaterialTheme.typography.bodySmall
            )
        }
        Text(
            text = "+${Currency.formatNzd(spin.commitAmountCents)}",
            color = SavedGreenBright,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold
        )
    }
}
