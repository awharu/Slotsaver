package nz.co.slotsaver.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import nz.co.slotsaver.domain.model.SlotTheme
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
import nz.co.slotsaver.viewmodel.SettingsViewModel
import nz.co.slotsaver.viewmodel.SlotSaverViewModelFactory

@Composable
fun SettingsScreen() {
    val viewModel: SettingsViewModel = viewModel(factory = SlotSaverViewModelFactory.Factory)
    val state by viewModel.state.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .casinoBackground()
            .padding(16.dp)
    ) {
        Text(
            text = "SETTINGS",
            color = GoldHighlight,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.ExtraBold
        )
        Spacer(Modifier.height(16.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            // Per-spin amount
            item {
                SettingCard(label = "PER-SPIN COMMIT") {
                    Slider(
                        value = state.commitAmountCents.toFloat(),
                        onValueChange = { viewModel.setCommitAmount(it.toInt()) },
                        valueRange = 100f..2_000f,
                        steps = 18,
                        colors = SliderDefaults.colors(
                            thumbColor = GoldPrimary,
                            activeTrackColor = GoldPrimary,
                            inactiveTrackColor = OnSurfaceDim
                        )
                    )
                    Text(
                        text = "Each spin moves ${Currency.formatNzd(state.commitAmountCents)} from your weekly budget to your savings pot.",
                        color = OnSurfaceMuted,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            // Weekly limit
            item {
                SettingCard(label = "WEEKLY BUDGET") {
                    Slider(
                        value = state.weeklyLimitCents.toFloat(),
                        onValueChange = { viewModel.setWeeklyLimit(it.toInt()) },
                        valueRange = 2_000f..50_000f,
                        steps = 47,
                        colors = SliderDefaults.colors(
                            thumbColor = SpendRed,
                            activeTrackColor = SpendRed,
                            inactiveTrackColor = OnSurfaceDim
                        )
                    )
                    Text(
                        text = "Max amount to commit per week. Spins above this are blocked. Currently: ${Currency.formatNzd(state.weeklyLimitCents)}.",
                        color = OnSurfaceMuted,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            // Daily limit
            item {
                SettingCard(label = "DAILY LIMIT") {
                    Slider(
                        value = state.dailyLimitCents.toFloat(),
                        onValueChange = { viewModel.setDailyLimit(it.toInt()) },
                        valueRange = 500f..10_000f,
                        steps = 18,
                        colors = SliderDefaults.colors(
                            thumbColor = GoldPrimary,
                            activeTrackColor = GoldPrimary,
                            inactiveTrackColor = OnSurfaceDim
                        )
                    )
                    Text(
                        text = "Soft daily cap. Currently: ${Currency.formatNzd(state.dailyLimitCents)}.",
                        color = OnSurfaceMuted,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            // Theme picker
            item {
                SettingCard(label = "THEME") {
                    Text(
                        text = "Switch visual style. All themes use the same slot math.",
                        color = OnSurfaceMuted,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    state.availableThemes.forEach { theme ->
                        ThemeOption(
                            theme = theme,
                            selected = theme.id == state.themeId,
                            onClick = { viewModel.setTheme(theme.id) }
                        )
                    }
                }
            }

            // Sound
            item {
                SettingCard(label = "SOUND") {
                    ToggleRow(
                        label = "Sound effects",
                        description = "Reel spin, click, win chimes",
                        checked = state.soundEnabled,
                        onChange = viewModel::setSoundEnabled
                    )
                }
            }

            // Haptics
            item {
                SettingCard(label = "HAPTICS") {
                    ToggleRow(
                        label = "Vibration feedback",
                        description = "Spin start, reel stop, win celebration",
                        checked = state.hapticsEnabled,
                        onChange = viewModel::setHapticsEnabled
                    )
                }
            }

            // About
            item {
                SettingCard(label = "ABOUT") {
                    Text(
                        text = "SlotSaver is a personal savings-disguised-as-slot app. " +
                              "Every spin moves money you would have spent at a pokie machine " +
                              "into a real savings pot. There is no payout from any spin outcome. " +
                              "The 'win' shown is a visual celebration only.",
                        color = OnSurfaceMuted,
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "If gambling is causing harm, call or text 1737 (NZ).",
                        color = SavedGreenBright,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingCard(label: String, content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = listOf(SurfaceHigh, Surface, SurfaceVariant)
                ),
                RoundedCornerShape(12.dp)
            )
            .border(1.dp, GoldDeep, RoundedCornerShape(12.dp))
            .padding(16.dp)
    ) {
        Text(
            text = label,
            color = GoldPrimary,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(8.dp))
        content()
    }
}

@Composable
private fun ToggleRow(
    label: String,
    description: String,
    checked: Boolean,
    onChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = label, color = OnSurface, style = MaterialTheme.typography.titleSmall)
            Text(text = description, color = OnSurfaceMuted, style = MaterialTheme.typography.bodySmall)
        }
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = GoldPrimary,
                checkedTrackColor = GoldDeep,
                uncheckedThumbColor = OnSurfaceMuted,
                uncheckedTrackColor = OnSurfaceDim
            )
        )
    }
}

@Composable
private fun ThemeOption(
    theme: SlotTheme,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                if (selected) SurfaceVariant else Surface,
                RoundedCornerShape(8.dp)
            )
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) GoldPrimary else OnSurfaceDim,
                shape = RoundedCornerShape(8.dp)
            )
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = theme.displayName,
                color = if (selected) GoldHighlight else OnSurface,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
            )
            Text(
                text = theme.description,
                color = OnSurfaceMuted,
                style = MaterialTheme.typography.bodySmall
            )
        }
        if (selected) {
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .background(GoldPrimary, RoundedCornerShape(6.dp))
            )
        }
    }
}
