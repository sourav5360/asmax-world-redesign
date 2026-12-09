package com.asmax.world.redesign.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.asmax.world.redesign.ui.components.CarbonCard
import com.asmax.world.redesign.ui.state.AsmaxUiState
import com.asmax.world.redesign.ui.state.EncLevel
import com.asmax.world.redesign.ui.state.EqPreset
import com.asmax.world.redesign.ui.state.LedMode
import com.asmax.world.redesign.ui.theme.ASMAXWorldTheme
import com.asmax.world.redesign.ui.theme.AsmaxOrange
import com.asmax.world.redesign.ui.theme.AsmaxOrangeSoft
import com.asmax.world.redesign.ui.theme.CarbonBlack
import com.asmax.world.redesign.ui.theme.CarbonSurfaceElevated
import com.asmax.world.redesign.ui.theme.CarbonSurfaceHighest
import com.asmax.world.redesign.ui.theme.TextPrimary
import com.asmax.world.redesign.ui.theme.TextSecondary
import com.asmax.world.redesign.ui.theme.TitaniumBorder

@Composable
fun SoundScreen(
    state: AsmaxUiState,
    onSelectEqPreset: (EqPreset) -> Unit,
    onSetIntercomMix: (Float) -> Unit,
    onSetMusicMix: (Float) -> Unit,
    onSetGpsMix: (Float) -> Unit,
    onSetAudioDucking: (Int) -> Unit,
    onSelectEncLevel: (EncLevel) -> Unit,
    onToggleSpeedVolume: () -> Unit,
    onSelectLedMode: (LedMode) -> Unit,
    onSelectLedColor: (Color) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // 1. EQUALIZER PRESETS
        item {
            CarbonCard(contentPadding = 18.dp) {
                Text(text = "Equalizer", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    EqPreset.entries.forEach { preset ->
                        val selected = state.eqPreset == preset
                        Surface(
                            onClick = { onSelectEqPreset(preset) },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) AsmaxOrangeSoft else CarbonSurfaceElevated,
                            border = BorderStroke(1.dp, if (selected) AsmaxOrange else TitaniumBorder),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = preset.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) AsmaxOrange else TextSecondary,
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2. AUDIO MIXING & DUCKING
        item {
            CarbonCard(contentPadding = 18.dp) {
                Text(text = "Audio Balance", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Spacer(modifier = Modifier.height(12.dp))

                SimpleSliderRow("Intercom", "${(state.intercomMix * 100).toInt()}%", state.intercomMix, onSetIntercomMix)
                SimpleSliderRow("Music", "${(state.musicMix * 100).toInt()}%", state.musicMix, onSetMusicMix)
                SimpleSliderRow("Navigation", "${(state.gpsMix * 100).toInt()}%", state.gpsMix, onSetGpsMix)

                HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = TitaniumBorder)

                SimpleSliderRow(
                    label = "Music Ducking on Speech",
                    valueText = "-${state.audioDuckingPercent}%",
                    value = state.audioDuckingPercent / 100f,
                    onChange = { onSetAudioDucking((it * 100).toInt()) },
                )
            }
        }

        // 3. WIND NOISE CANCELLATION & SPEED VOLUME
        item {
            CarbonCard(contentPadding = 18.dp) {
                Text(text = "Wind Noise Cancellation", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    EncLevel.entries.forEach { level ->
                        val selected = state.encLevel == level
                        Surface(
                            onClick = { onSelectEncLevel(level) },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) CarbonSurfaceHighest else CarbonSurfaceElevated,
                            border = BorderStroke(1.dp, if (selected) TextPrimary else TitaniumBorder),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = level.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) TextPrimary else TextSecondary,
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 14.dp), color = TitaniumBorder)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = "Speed-Sensitive Volume", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                        Text(text = "Auto-boost above 100 km/h", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    }
                    Switch(
                        checked = state.speedVolumeEnabled,
                        onCheckedChange = { onToggleSpeedVolume() },
                        colors = SwitchDefaults.colors(checkedThumbColor = CarbonBlack, checkedTrackColor = AsmaxOrange),
                    )
                }
            }
        }

        // 4. HELMET LED
        item {
            CarbonCard(contentPadding = 18.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(text = "Helmet LED", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        state.ledColors.forEach { color ->
                            val selected = state.ledColor == color
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(color)
                                    .border(if (selected) 2.5.dp else 0.dp, TextPrimary, CircleShape)
                                    .clickable { onSelectLedColor(color) },
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    LedMode.entries.forEach { mode ->
                        val selected = state.ledMode == mode
                        Surface(
                            onClick = { onSelectLedMode(mode) },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) CarbonSurfaceHighest else CarbonSurfaceElevated,
                            border = BorderStroke(1.dp, if (selected) state.ledColor else TitaniumBorder),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = mode.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) TextPrimary else TextSecondary,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SimpleSliderRow(
    label: String,
    valueText: String,
    value: Float,
    onChange: (Float) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(text = label, style = MaterialTheme.typography.bodyLarge, color = TextPrimary)
            Text(text = valueText, style = MaterialTheme.typography.labelLarge, color = TextSecondary)
        }
        Slider(
            value = value,
            onValueChange = onChange,
            colors = SliderDefaults.colors(
                thumbColor = TextPrimary,
                activeTrackColor = AsmaxOrange,
                inactiveTrackColor = CarbonSurfaceHighest,
            ),
        )
    }
}

@Preview(showBackground = true, widthDp = 412, heightDp = 915, backgroundColor = 0xFF0E1116)
@Composable
fun SoundScreenPreview() {
    ASMAXWorldTheme {
        SoundScreen(
            state = AsmaxUiState(),
            onSelectEqPreset = {},
            onSetIntercomMix = {},
            onSetMusicMix = {},
            onSetGpsMix = {},
            onSetAudioDucking = {},
            onSelectEncLevel = {},
            onToggleSpeedVolume = {},
            onSelectLedMode = {},
            onSelectLedColor = {},
        )
    }
}
