package com.asmax.world.redesign.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.BluetoothConnected
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.HeadsetMic
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.asmax.world.redesign.ui.components.CarbonCard
import com.asmax.world.redesign.ui.components.StatusPill
import com.asmax.world.redesign.ui.state.AsmaxUiState
import com.asmax.world.redesign.ui.state.MeshMode
import com.asmax.world.redesign.ui.theme.ASMAXWorldTheme
import com.asmax.world.redesign.ui.theme.AlertRed
import com.asmax.world.redesign.ui.theme.AlertRedSoft
import com.asmax.world.redesign.ui.theme.AsmaxOrange
import com.asmax.world.redesign.ui.theme.AsmaxOrangeSoft
import com.asmax.world.redesign.ui.theme.CarbonBlack
import com.asmax.world.redesign.ui.theme.CarbonSurface
import com.asmax.world.redesign.ui.theme.CarbonSurfaceElevated
import com.asmax.world.redesign.ui.theme.CarbonSurfaceHighest
import com.asmax.world.redesign.ui.theme.SignalEmerald
import com.asmax.world.redesign.ui.theme.SignalEmeraldSoft
import com.asmax.world.redesign.ui.theme.TextPrimary
import com.asmax.world.redesign.ui.theme.TextSecondary
import com.asmax.world.redesign.ui.theme.TitaniumBorder

@Composable
fun HomeScreen(
    state: AsmaxUiState,
    onConnectClick: () -> Unit,
    onDisconnectClick: () -> Unit,
    onToggleIntercom: () -> Unit,
    onSelectMeshMode: (MeshMode) -> Unit,
    onToggleMicMute: () -> Unit,
    onToggleHiMax: () -> Unit,
    onToggleMusicShare: () -> Unit,
    onSetVolume: (Int) -> Unit,
    onAdjustVolume: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // 1. CLEAN DEVICE HERO CARD
        item {
            CarbonCard(contentPadding = 20.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (state.isConnected) AsmaxOrangeSoft else CarbonSurfaceElevated),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (state.isConnected) Icons.Rounded.HeadsetMic else Icons.Rounded.Bluetooth,
                            contentDescription = null,
                            tint = if (state.isConnected) AsmaxOrange else TextSecondary,
                            modifier = Modifier.size(28.dp),
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = state.connectedDeviceName ?: "No Headset Connected",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (state.isConnected) {
                                state.connectedDeviceAddress ?: "Bluetooth Connected"
                            } else {
                                "Turn on your ASMAX headset to pair"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                        )
                    }

                    StatusPill(
                        text = if (state.isConnected) "Connected" else "Offline",
                        dotColor = if (state.isConnected) SignalEmerald else TextSecondary,
                        containerColor = if (state.isConnected) SignalEmeraldSoft else CarbonSurfaceElevated,
                    )
                }

                if (state.isConnected && state.batteryPercent != null) {
                    Spacer(modifier = Modifier.height(18.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(text = "Battery", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                        Text(
                            text = "${state.batteryPercent}%",
                            style = MaterialTheme.typography.labelLarge,
                            color = SignalEmerald,
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { state.batteryPercent / 100f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(CircleShape),
                        color = SignalEmerald,
                        trackColor = CarbonSurfaceHighest,
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                if (state.isConnected) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Surface(
                            onClick = onConnectClick,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            shape = RoundedCornerShape(14.dp),
                            color = CarbonSurfaceElevated,
                            border = BorderStroke(1.dp, TitaniumBorder),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(text = "Switch Device", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                            }
                        }
                        Surface(
                            onClick = onDisconnectClick,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            shape = RoundedCornerShape(14.dp),
                            color = CarbonSurfaceElevated,
                            border = BorderStroke(1.dp, TitaniumBorder),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(text = "Disconnect", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
                            }
                        }
                    }
                } else {
                    Button(
                        onClick = onConnectClick,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AsmaxOrange,
                            contentColor = CarbonBlack,
                        ),
                    ) {
                        Icon(imageVector = Icons.Rounded.BluetoothConnected, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Scan & Connect Headset",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        )
                    }
                }

                if (state.statusMessage != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = state.statusMessage,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                    )
                }
            }
        }

        // 2. INTERCOM MODE SEGMENTED BAR
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(text = "Intercom Mode", style = MaterialTheme.typography.titleSmall, color = TextSecondary)
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = CarbonSurface,
                    border = BorderStroke(1.dp, TitaniumBorder),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        MeshMode.entries.forEach { mode ->
                            val selected = state.meshMode == mode
                            Surface(
                                onClick = { onSelectMeshMode(mode) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) CarbonSurfaceHighest else Color.Transparent,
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

        // 3. CLEAN 2x2 QUICK CONTROLS
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(text = "Quick Controls", style = MaterialTheme.typography.titleSmall, color = TextSecondary)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    CleanControlTile(
                        title = "Intercom",
                        status = if (state.intercomActive) "Active" else "Standby",
                        icon = Icons.Rounded.Groups,
                        active = state.intercomActive,
                        accent = AsmaxOrange,
                        accentBg = AsmaxOrangeSoft,
                        onClick = onToggleIntercom,
                        modifier = Modifier.weight(1f),
                    )
                    CleanControlTile(
                        title = "Microphone",
                        status = if (state.micMuted) "Muted" else "Live",
                        icon = if (state.micMuted) Icons.Rounded.MicOff else Icons.Rounded.Mic,
                        active = state.micMuted,
                        accent = AlertRed,
                        accentBg = AlertRedSoft,
                        onClick = onToggleMicMute,
                        modifier = Modifier.weight(1f),
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    CleanControlTile(
                        title = "\"Hi Max\"",
                        status = if (state.hiMaxVoiceEnabled) "Listening" else "Off",
                        icon = Icons.Rounded.RecordVoiceOver,
                        active = state.hiMaxVoiceEnabled,
                        accent = SignalEmerald,
                        accentBg = SignalEmeraldSoft,
                        onClick = onToggleHiMax,
                        modifier = Modifier.weight(1f),
                    )
                    CleanControlTile(
                        title = "Music Share",
                        status = if (state.musicShareEnabled) "Sharing" else "Off",
                        icon = Icons.Rounded.Share,
                        active = state.musicShareEnabled,
                        accent = AsmaxOrange,
                        accentBg = AsmaxOrangeSoft,
                        onClick = onToggleMusicShare,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        // 4. REAL SYSTEM AUDIO VOLUME CARD
        item {
            CarbonCard(contentPadding = 18.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(imageVector = Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(20.dp))
                        Text(text = "Volume", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    }
                    Text(text = "${state.masterVolume}%", style = MaterialTheme.typography.titleSmall, color = AsmaxOrange)
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Surface(
                        onClick = { onAdjustVolume(-10) },
                        modifier = Modifier.size(48.dp),
                        shape = CircleShape,
                        color = CarbonSurfaceElevated,
                        border = BorderStroke(1.dp, TitaniumBorder),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(imageVector = Icons.Rounded.Remove, contentDescription = "Volume down", tint = TextPrimary)
                        }
                    }

                    Slider(
                        value = state.masterVolume / 100f,
                        onValueChange = { onSetVolume((it * 100).toInt()) },
                        modifier = Modifier.weight(1f),
                        colors = SliderDefaults.colors(
                            thumbColor = TextPrimary,
                            activeTrackColor = AsmaxOrange,
                            inactiveTrackColor = CarbonSurfaceHighest,
                        ),
                    )

                    Surface(
                        onClick = { onAdjustVolume(10) },
                        modifier = Modifier.size(48.dp),
                        shape = CircleShape,
                        color = CarbonSurfaceElevated,
                        border = BorderStroke(1.dp, TitaniumBorder),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(imageVector = Icons.Rounded.Add, contentDescription = "Volume up", tint = TextPrimary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CleanControlTile(
    title: String,
    status: String,
    icon: ImageVector,
    active: Boolean,
    accent: Color,
    accentBg: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(92.dp),
        shape = RoundedCornerShape(18.dp),
        color = if (active) accentBg else CarbonSurface,
        border = BorderStroke(1.dp, if (active) accent.copy(alpha = 0.6f) else TitaniumBorder),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = if (active) accent else TextSecondary,
                modifier = Modifier.size(22.dp),
            )
            Column {
                Text(text = title, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                Text(text = status, style = MaterialTheme.typography.labelMedium, color = if (active) accent else TextSecondary)
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 412, heightDp = 915, backgroundColor = 0xFF0E1116)
@Composable
fun HomeScreenPreview() {
    ASMAXWorldTheme {
        HomeScreen(
            state = AsmaxUiState(isConnected = true, connectedDeviceName = "ASMAX F1 Pro", batteryPercent = 86, intercomActive = true),
            onConnectClick = {},
            onDisconnectClick = {},
            onToggleIntercom = {},
            onSelectMeshMode = {},
            onToggleMicMute = {},
            onToggleHiMax = {},
            onToggleMusicShare = {},
            onSetVolume = {},
            onAdjustVolume = {},
        )
    }
}
