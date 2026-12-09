package com.asmax.world.redesign.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.PhoneInTalk
import androidx.compose.material.icons.rounded.SportsMotorsports
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.asmax.world.redesign.ui.components.CarbonCard
import com.asmax.world.redesign.ui.state.AsmaxUiState
import com.asmax.world.redesign.ui.state.OtaStatus
import com.asmax.world.redesign.ui.theme.ASMAXWorldTheme
import com.asmax.world.redesign.ui.theme.AsmaxOrange
import com.asmax.world.redesign.ui.theme.AsmaxOrangeSoft
import com.asmax.world.redesign.ui.theme.CarbonBlack
import com.asmax.world.redesign.ui.theme.CarbonSurfaceHighest
import com.asmax.world.redesign.ui.theme.SignalEmerald
import com.asmax.world.redesign.ui.theme.TextPrimary
import com.asmax.world.redesign.ui.theme.TextSecondary
import com.asmax.world.redesign.ui.theme.TitaniumBorder

@Composable
fun SettingsScreen(
    state: AsmaxUiState,
    onOpenDevicePicker: () -> Unit,
    onStartOtaUpdate: () -> Unit,
    onCycleHelmetProfile: () -> Unit,
    onCycleVoiceLanguage: () -> Unit,
    onToggleAutoAnswer: () -> Unit,
    onToggleCrashSos: () -> Unit,
    onOpenBatterySettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // 1. DEVICE & FIRMWARE
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(text = "Device", style = MaterialTheme.typography.titleSmall, color = TextSecondary)
                CarbonCard(contentPadding = 4.dp) {
                    SettingsActionRow(
                        icon = Icons.Rounded.Bluetooth,
                        title = "Bluetooth Headset",
                        subtitle = state.connectedDeviceName ?: "Not connected — Tap to scan",
                        onClick = onOpenDevicePicker,
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 14.dp), color = TitaniumBorder)
                    SettingsActionRow(
                        icon = Icons.Rounded.SportsMotorsports,
                        title = "Helmet Profile",
                        subtitle = state.helmetProfile,
                        onClick = onCycleHelmetProfile,
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 14.dp), color = TitaniumBorder)

                    // Firmware OTA row
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = state.otaStatus == OtaStatus.UPDATE_AVAILABLE) { onStartOtaUpdate() }
                            .padding(horizontal = 14.dp, vertical = 14.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            Icon(imageVector = Icons.Rounded.CloudDownload, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(22.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = "Firmware Update", style = MaterialTheme.typography.bodyLarge, color = TextPrimary)
                                Text(
                                    text = when (state.otaStatus) {
                                        OtaStatus.UPDATE_AVAILABLE -> "${state.firmwareVersion} → ${state.availableFirmware} available"
                                        OtaStatus.UPDATING -> "Updating to ${state.availableFirmware}..."
                                        OtaStatus.UP_TO_DATE -> "Up to date (${state.firmwareVersion})"
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (state.otaStatus == OtaStatus.UP_TO_DATE) SignalEmerald else TextSecondary,
                                )
                            }
                            if (state.otaStatus == OtaStatus.UPDATE_AVAILABLE) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = AsmaxOrangeSoft,
                                    border = BorderStroke(1.dp, AsmaxOrange),
                                ) {
                                    Text(
                                        text = "Update",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = AsmaxOrange,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    )
                                }
                            }
                        }
                        if (state.otaStatus == OtaStatus.UPDATING) {
                            Spacer(modifier = Modifier.height(10.dp))
                            LinearProgressIndicator(
                                progress = { state.otaProgress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(5.dp)
                                    .clip(CircleShape),
                                color = AsmaxOrange,
                                trackColor = CarbonSurfaceHighest,
                            )
                        }
                    }
                }
            }
        }

        // 2. PREFERENCES & SAFETY
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(text = "Preferences & Safety", style = MaterialTheme.typography.titleSmall, color = TextSecondary)
                CarbonCard(contentPadding = 4.dp) {
                    SettingsActionRow(
                        icon = Icons.Rounded.Translate,
                        title = "Voice Prompt Language",
                        subtitle = state.voiceLanguage,
                        onClick = onCycleVoiceLanguage,
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 14.dp), color = TitaniumBorder)
                    SettingsToggleRow(
                        icon = Icons.Rounded.PhoneInTalk,
                        title = "Auto-Answer Calls",
                        subtitle = "Answer incoming calls after 5 seconds",
                        checked = state.autoAnswerCalls,
                        onToggle = onToggleAutoAnswer,
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 14.dp), color = TitaniumBorder)
                    SettingsToggleRow(
                        icon = Icons.Rounded.HealthAndSafety,
                        title = "Crash Detection & Auto-SOS",
                        subtitle = "30s countdown & GPS SMS on impact",
                        checked = state.crashSosEnabled,
                        onToggle = onToggleCrashSos,
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 14.dp), color = TitaniumBorder)
                    SettingsActionRow(
                        icon = Icons.Rounded.BatteryChargingFull,
                        title = "Background Battery Optimization",
                        subtitle = "Keep intercom running with screen off",
                        onClick = onOpenBatterySettings,
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(22.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.bodyLarge, color = TextPrimary)
            Text(text = subtitle, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        }
        Icon(imageVector = Icons.Rounded.ChevronRight, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(20.dp))
    }
}

@Composable
private fun SettingsToggleRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onToggle: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(22.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.bodyLarge, color = TextPrimary)
            Text(text = subtitle, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        }
        Switch(
            checked = checked,
            onCheckedChange = { onToggle() },
            colors = SwitchDefaults.colors(checkedThumbColor = CarbonBlack, checkedTrackColor = AsmaxOrange),
        )
    }
}

@Preview(showBackground = true, widthDp = 412, heightDp = 915, backgroundColor = 0xFF0E1116)
@Composable
fun SettingsScreenPreview() {
    ASMAXWorldTheme {
        SettingsScreen(
            state = AsmaxUiState(),
            onOpenDevicePicker = {},
            onStartOtaUpdate = {},
            onCycleHelmetProfile = {},
            onCycleVoiceLanguage = {},
            onToggleAutoAnswer = {},
            onToggleCrashSos = {},
            onOpenBatterySettings = {},
        )
    }
}
