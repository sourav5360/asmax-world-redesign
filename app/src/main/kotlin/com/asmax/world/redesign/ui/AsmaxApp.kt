package com.asmax.world.redesign.ui

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.BluetoothConnected
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.HeadsetMic
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.asmax.world.redesign.bluetooth.DiscoveredDevice
import com.asmax.world.redesign.ui.screens.HomeScreen
import com.asmax.world.redesign.ui.screens.SettingsScreen
import com.asmax.world.redesign.ui.screens.SoundScreen
import com.asmax.world.redesign.ui.state.AppTab
import com.asmax.world.redesign.ui.state.AsmaxUiState
import com.asmax.world.redesign.ui.state.AsmaxViewModel
import com.asmax.world.redesign.ui.theme.AsmaxOrange
import com.asmax.world.redesign.ui.theme.AsmaxOrangeSoft
import com.asmax.world.redesign.ui.theme.CarbonBlack
import com.asmax.world.redesign.ui.theme.CarbonSurface
import com.asmax.world.redesign.ui.theme.CarbonSurfaceElevated
import com.asmax.world.redesign.ui.theme.SignalEmerald
import com.asmax.world.redesign.ui.theme.TextPrimary
import com.asmax.world.redesign.ui.theme.TextSecondary
import com.asmax.world.redesign.ui.theme.TitaniumBorder

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AsmaxApp(
    viewModel: AsmaxViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) { results ->
        if (results.values.any { it }) {
            viewModel.onPermissionsGranted()
        }
    }

    fun requestBluetoothAndOpenPicker() {
        viewModel.openDevicePicker()
        if (!viewModel.btManager.hasBluetoothPermissions()) {
            permissionLauncher.launch(viewModel.btManager.requiredPermissions())
        }
    }

    Scaffold(
        containerColor = CarbonBlack,
        topBar = {
            SimpleTopBar(selectedTab = state.selectedTab)
        },
        bottomBar = {
            SimpleBottomBar(
                selectedTab = state.selectedTab,
                onSelectTab = viewModel::selectTab,
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            Crossfade(targetState = state.selectedTab, label = "clean_tabs") { tab ->
                when (tab) {
                    AppTab.HOME -> HomeScreen(
                        state = state,
                        onConnectClick = ::requestBluetoothAndOpenPicker,
                        onDisconnectClick = viewModel::disconnectDevice,
                        onToggleIntercom = viewModel::toggleIntercom,
                        onSelectMeshMode = viewModel::setMeshMode,
                        onToggleMicMute = viewModel::toggleMicMute,
                        onToggleHiMax = viewModel::toggleHiMax,
                        onToggleMusicShare = viewModel::toggleMusicShare,
                        onSetVolume = viewModel::setVolume,
                        onAdjustVolume = viewModel::adjustVolume,
                    )

                    AppTab.SOUND -> SoundScreen(
                        state = state,
                        onSelectEqPreset = viewModel::setEqPreset,
                        onSetIntercomMix = viewModel::setIntercomMix,
                        onSetMusicMix = viewModel::setMusicMix,
                        onSetGpsMix = viewModel::setGpsMix,
                        onSetAudioDucking = viewModel::setAudioDucking,
                        onSelectEncLevel = viewModel::setEncLevel,
                        onToggleSpeedVolume = viewModel::toggleSpeedVolume,
                        onSelectLedMode = viewModel::setLedMode,
                        onSelectLedColor = viewModel::setLedColor,
                    )

                    AppTab.SETTINGS -> SettingsScreen(
                        state = state,
                        onOpenDevicePicker = ::requestBluetoothAndOpenPicker,
                        onStartOtaUpdate = viewModel::startOtaUpdate,
                        onCycleHelmetProfile = viewModel::cycleHelmetProfile,
                        onCycleVoiceLanguage = viewModel::cycleVoiceLanguage,
                        onToggleAutoAnswer = viewModel::toggleAutoAnswer,
                        onToggleCrashSos = viewModel::toggleCrashSos,
                        onOpenBatterySettings = {
                            try {
                                val intent = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
                                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                context.startActivity(intent)
                            } catch (_: Exception) {
                                try {
                                    val fallback = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                        data = Uri.fromParts("package", context.packageName, null)
                                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    }
                                    context.startActivity(fallback)
                                } catch (_: Exception) {
                                    // Ignore
                                }
                            }
                        },
                    )
                }
            }
        }
    }

    if (state.showDevicePicker) {
        BluetoothDevicePickerSheet(
            state = state,
            onDismiss = viewModel::dismissDevicePicker,
            onRescan = ::requestBluetoothAndOpenPicker,
            onSelectDevice = viewModel::connectToDevice,
            onOpenSystemBluetooth = {
                try {
                    val intent = Intent(Settings.ACTION_BLUETOOTH_SETTINGS).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    context.startActivity(intent)
                } catch (_: Exception) {
                    // Ignore
                }
            },
        )
    }
}

@Composable
private fun SimpleTopBar(selectedTab: AppTab) {
    Surface(color = CarbonBlack, modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp),
        ) {
            Text(
                text = "ASMAX",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = AsmaxOrange,
            )
            Text(
                text = when (selectedTab) {
                    AppTab.HOME -> "My Headset"
                    AppTab.SOUND -> "Sound & LED"
                    AppTab.SETTINGS -> "Settings"
                },
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary,
            )
        }
    }
}

@Composable
private fun SimpleBottomBar(
    selectedTab: AppTab,
    onSelectTab: (AppTab) -> Unit,
) {
    Surface(
        color = CarbonSurface,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column {
            HorizontalDivider(color = TitaniumBorder)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                AppTab.entries.forEach { tab ->
                    val selected = tab == selectedTab
                    val icon: ImageVector = when (tab) {
                        AppTab.HOME -> Icons.Rounded.HeadsetMic
                        AppTab.SOUND -> Icons.Rounded.Equalizer
                        AppTab.SETTINGS -> Icons.Rounded.Settings
                    }
                    Surface(
                        onClick = { onSelectTab(tab) },
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp),
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) AsmaxOrangeSoft else Color.Transparent,
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = tab.label,
                                tint = if (selected) AsmaxOrange else TextSecondary,
                                modifier = Modifier.size(22.dp),
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) AsmaxOrange else TextSecondary,
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BluetoothDevicePickerSheet(
    state: AsmaxUiState,
    onDismiss: () -> Unit,
    onRescan: () -> Unit,
    onSelectDevice: (String) -> Unit,
    onOpenSystemBluetooth: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = CarbonSurface,
        contentColor = TextPrimary,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(text = "Connect Headset", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                    Text(
                        text = if (state.isScanning) "Scanning nearby Bluetooth devices..." else "Select your paired or nearby ASMAX device",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                    )
                }
                if (state.isScanning) {
                    CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp, color = AsmaxOrange)
                } else {
                    IconButton(onClick = onRescan) {
                        Icon(imageVector = Icons.Rounded.Refresh, contentDescription = "Rescan", tint = TextPrimary)
                    }
                }
            }

            if (state.discoveredDevices.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = CarbonSurfaceElevated,
                    border = BorderStroke(1.dp, TitaniumBorder),
                ) {
                    Text(
                        text = state.statusMessage ?: "No Bluetooth headsets found yet. Make sure Bluetooth is on and your ASMAX headset is powered on.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.height(300.dp),
                ) {
                    items(state.discoveredDevices, key = { it.address }) { device ->
                        DeviceRow(
                            device = device,
                            isActive = device.address == state.connectedDeviceAddress,
                            onClick = { onSelectDevice(device.address) },
                        )
                    }
                }
            }
            Surface(
                onClick = onOpenSystemBluetooth,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(14.dp),
                color = CarbonSurfaceElevated,
                border = BorderStroke(1.dp, TitaniumBorder),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(text = "Open Phone Bluetooth Settings", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun DeviceRow(
    device: DiscoveredDevice,
    isActive: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = CarbonSurfaceElevated,
        border = BorderStroke(
            1.dp,
            when {
                isActive -> SignalEmerald
                device.isAsmax -> AsmaxOrange.copy(alpha = 0.6f)
                else -> TitaniumBorder
            },
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(
                imageVector = if (isActive) Icons.Rounded.BluetoothConnected else Icons.Rounded.Bluetooth,
                contentDescription = null,
                tint = when {
                    isActive -> SignalEmerald
                    device.isAsmax -> AsmaxOrange
                    else -> TextSecondary
                },
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(text = device.name, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                Text(
                    text = buildString {
                        if (device.isAsmax) append("ASMAX • ")
                        append(if (device.isBonded) "Paired" else "Nearby")
                        if (device.rssi != null) append(" • ${device.rssi} dBm")
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                )
            }
            Text(
                text = if (isActive) "Connected" else "Connect",
                style = MaterialTheme.typography.labelLarge,
                color = if (isActive) SignalEmerald else AsmaxOrange,
            )
        }
    }
}
