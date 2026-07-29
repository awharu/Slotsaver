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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import nz.co.slotsaver.data.db.entities.SavingsGoal
import nz.co.slotsaver.ui.components.ProgressBar
import nz.co.slotsaver.ui.theme.GoldDeep
import nz.co.slotsaver.ui.theme.GoldHighlight
import nz.co.slotsaver.ui.theme.GoldPrimary
import nz.co.slotsaver.ui.theme.GoldShadow
import nz.co.slotsaver.ui.theme.OnPrimary
import nz.co.slotsaver.ui.theme.OnSurface
import nz.co.slotsaver.ui.theme.OnSurfaceDim
import nz.co.slotsaver.ui.theme.OnSurfaceMuted
import nz.co.slotsaver.ui.theme.SavedGreen
import nz.co.slotsaver.ui.theme.SavedGreenBright
import nz.co.slotsaver.ui.theme.SpendRed
import nz.co.slotsaver.ui.theme.Surface
import nz.co.slotsaver.ui.theme.SurfaceVariant
import nz.co.slotsaver.ui.theme.casinoBackground
import nz.co.slotsaver.util.Currency
import nz.co.slotsaver.viewmodel.GoalsViewModel
import nz.co.slotsaver.viewmodel.SlotSaverViewModelFactory

@Composable
fun GoalsScreen() {
    val viewModel: GoalsViewModel = viewModel(factory = SlotSaverViewModelFactory.Factory)
    val state by viewModel.state.collectAsState()

    var showCreate by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .casinoBackground()
            .padding(16.dp)
    ) {
        Text(
            text = "SAVINGS GOALS",
            color = GoldHighlight,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.ExtraBold
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "Lifetime saved: ${Currency.formatNzd(state.lifetimeSavedCents)}",
            color = SavedGreenBright,
            style = MaterialTheme.typography.titleLarge
        )

        Spacer(Modifier.height(20.dp))

        // Active goal card
        state.activeGoal?.let { goal ->
            ActiveGoalCard(
                goal = goal,
                lifetimeSavedCents = state.lifetimeSavedCents,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(16.dp))
        }

        // All goals
        Text(
            text = "ALL GOALS",
            color = OnSurfaceMuted,
            style = MaterialTheme.typography.labelLarge
        )
        Spacer(Modifier.height(8.dp))
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(state.allGoals, key = { it.id }) { goal ->
                GoalRow(
                    goal = goal,
                    isActive = goal.id == state.activeGoal?.id,
                    lifetimeSavedCents = state.lifetimeSavedCents,
                    onSetActive = { viewModel.setActive(goal.id) },
                    onDelete = { viewModel.delete(goal.id) }
                )
            }
        }

        // Create button
        Button(
            onClick = { showCreate = true },
            colors = ButtonDefaults.buttonColors(
                containerColor = GoldPrimary,
                contentColor = OnPrimary
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            Text(
                text = "+ NEW GOAL",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }

    if (showCreate) {
        CreateGoalDialog(
            onDismiss = { showCreate = false },
            onCreate = { name, cents, makeActive ->
                viewModel.create(name, cents, makeActive)
                showCreate = false
            }
        )
    }
}

@Composable
private fun ActiveGoalCard(
    goal: SavingsGoal,
    lifetimeSavedCents: Int,
    modifier: Modifier = Modifier
) {
    val fraction = if (goal.targetCents > 0)
        (lifetimeSavedCents.toFloat() / goal.targetCents).coerceIn(0f, 1f)
    else 0f

    Box(
        modifier = modifier
            .background(
                Brush.verticalGradient(
                    colors = listOf(GoldHighlight, GoldPrimary, GoldDeep, GoldShadow)
                ),
                shape = RoundedCornerShape(16.dp)
            )
            .padding(20.dp)
    ) {
        Column {
            Text(
                text = "ACTIVE GOAL",
                color = OnPrimary.copy(alpha = 0.7f),
                style = MaterialTheme.typography.labelSmall
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = goal.name,
                color = OnPrimary,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "${Currency.formatNzd(lifetimeSavedCents)} of ${Currency.formatNzd(goal.targetCents)}",
                color = OnPrimary,
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(Modifier.height(8.dp))
            ProgressBar(
                fraction = fraction,
                height = 14.dp,
                trackColor = OnPrimary.copy(alpha = 0.25f),
                fillBrush = Brush.horizontalGradient(
                    colors = listOf(Color(0xFFB9F6CA), SavedGreenBright, SavedGreen)
                )
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "${(fraction * 100).toInt()}% — ${Currency.formatNzd((goal.targetCents - lifetimeSavedCents).coerceAtLeast(0))} to go",
                color = OnPrimary.copy(alpha = 0.9f),
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
private fun GoalRow(
    goal: SavingsGoal,
    isActive: Boolean,
    lifetimeSavedCents: Int,
    onSetActive: () -> Unit,
    onDelete: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                if (isActive) SurfaceVariant else Surface,
                RoundedCornerShape(12.dp)
            )
            .border(
                width = if (isActive) 2.dp else 1.dp,
                color = if (isActive) GoldPrimary else OnSurfaceDim,
                shape = RoundedCornerShape(12.dp)
            )
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = goal.name,
                color = OnSurface,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal
            )
            Text(
                text = Currency.formatNzd(goal.targetCents),
                color = OnSurfaceMuted,
                style = MaterialTheme.typography.bodySmall
            )
        }
        TextButton(onClick = onSetActive) {
            Text(
                text = if (isActive) "ACTIVE" else "Set",
                color = if (isActive) SavedGreenBright else GoldPrimary
            )
        }
        TextButton(onClick = onDelete) {
            Text(text = "Delete", color = SpendRed)
        }
    }
}

@Composable
private fun CreateGoalDialog(
    onDismiss: () -> Unit,
    onCreate: (name: String, targetCents: Int, makeActive: Boolean) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var makeActive by remember { mutableStateOf(true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Surface,
        titleContentColor = GoldPrimary,
        textContentColor = OnSurface,
        title = { Text("NEW SAVINGS GOAL") },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Goal name (e.g. Tama school shoes)") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = OnSurface,
                        unfocusedTextColor = OnSurface,
                        cursorColor = GoldPrimary,
                        focusedBorderColor = GoldPrimary,
                        unfocusedBorderColor = OnSurfaceDim,
                        focusedLabelColor = GoldPrimary,
                        unfocusedLabelColor = OnSurfaceMuted
                    )
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text("Target amount (NZD)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = OnSurface,
                        unfocusedTextColor = OnSurface,
                        cursorColor = GoldPrimary,
                        focusedBorderColor = GoldPrimary,
                        unfocusedBorderColor = OnSurfaceDim,
                        focusedLabelColor = GoldPrimary,
                        unfocusedLabelColor = OnSurfaceMuted
                    )
                )
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Make active",
                        color = OnSurface,
                        modifier = Modifier.weight(1f)
                    )
                    androidx.compose.material3.Switch(
                        checked = makeActive,
                        onCheckedChange = { makeActive = it },
                        colors = androidx.compose.material3.SwitchDefaults.colors(
                            checkedThumbColor = GoldPrimary,
                            checkedTrackColor = GoldDeep,
                            uncheckedThumbColor = OnSurfaceMuted,
                            uncheckedTrackColor = OnSurfaceDim
                        )
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val cents = Currency.parseNzdToCents(amountText) ?: return@TextButton
                if (name.isBlank()) return@TextButton
                onCreate(name.trim(), cents, makeActive)
            }) {
                Text("CREATE", color = GoldPrimary, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = OnSurfaceMuted)
            }
        }
    )
}
