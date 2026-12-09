package com.asmax.world.redesign.ui.state

import android.app.Application
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.asmax.world.redesign.bluetooth.BluetoothHeadsetManager
import com.asmax.world.redesign.bluetooth.DiscoveredDevice
import com.asmax.world.redesign.ui.theme.LedCyan
import com.asmax.world.redesign.ui.theme.LedEmerald
import com.asmax.world.redesign.ui.theme.LedIceWhite
import com.asmax.world.redesign.ui.theme.LedOrange
import com.asmax.world.redesign.ui.theme.LedViolet
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AppTab(val label: String) {
    HOME("Home"),
    SOUND("Sound"),
    SETTINGS("Settings"),
}

enum class MeshMode(val label: String) {
    FREE("Free Mesh"),
    GROUP("Group Mesh"),
    CLOUDTALK("CloudTalk 5G"),
}

enum class EqPreset(val label: String) {
    BALANCED("Balanced"),
    HIGHWAY("Highway"),
    BASS("Bass"),
    VOCAL("Vocal"),
}

enum class EncLevel(val label: String) {
    LOW("Low"),
    MEDIUM("Medium"),
    MAX("Max"),
}

enum class LedMode(val label: String) {
    BREATHING("Breathing"),
    STEADY("Steady"),
    OFF("Off"),
}

enum class OtaStatus {
    UPDATE_AVAILABLE,
    UPDATING,
    UP_TO_DATE,
}

data class AsmaxUiState(
    val selectedTab: AppTab = AppTab.HOME,
    // Real Bluetooth connection state
    val isConnected: Boolean = false,
    val connectedDeviceName: String? = null,
    val connectedDeviceAddress: String? = null,
    val batteryPercent: Int? = null,
    val discoveredDevices: List<DiscoveredDevice> = emptyList(),
    val isScanning: Boolean = false,
    val showDevicePicker: Boolean = false,
    val statusMessage: String? = null,
    // Core Home controls
    val intercomActive: Boolean = false,
    val meshMode: MeshMode = MeshMode.GROUP,
    val micMuted: Boolean = false,
    val hiMaxVoiceEnabled: Boolean = true,
    val musicShareEnabled: Boolean = false,
    val masterVolume: Int = 70,
    // Sound & LED
    val eqPreset: EqPreset = EqPreset.HIGHWAY,
    val intercomMix: Float = 0.85f,
    val musicMix: Float = 0.65f,
    val gpsMix: Float = 0.75f,
    val audioDuckingPercent: Int = 60,
    val encLevel: EncLevel = EncLevel.MAX,
    val speedVolumeEnabled: Boolean = true,
    val ledMode: LedMode = LedMode.BREATHING,
    val ledColor: Color = LedCyan,
    val ledColors: List<Color> = listOf(LedCyan, LedOrange, LedEmerald, LedViolet, LedIceWhite),
    // Settings
    val helmetProfile: String = "Full-Face Helmet",
    val voiceLanguage: String = "English",
    val autoAnswerCalls: Boolean = true,
    val crashSosEnabled: Boolean = true,
    val firmwareVersion: String = "v2.4.1",
    val availableFirmware: String = "v2.5.0",
    val otaStatus: OtaStatus = OtaStatus.UPDATE_AVAILABLE,
    val otaProgress: Float = 0f,
)

class AsmaxViewModel(application: Application) : AndroidViewModel(application) {
    private val _uiState = MutableStateFlow(AsmaxUiState())
    val uiState: StateFlow<AsmaxUiState> = _uiState.asStateFlow()

    val btManager = BluetoothHeadsetManager(
        context = application.applicationContext,
        onDevicesChanged = { devices ->
            _uiState.update { it.copy(discoveredDevices = devices) }
        },
        onConnectionChanged = { connected, name, address, battery ->
            _uiState.update {
                it.copy(
                    isConnected = connected,
                    connectedDeviceName = name,
                    connectedDeviceAddress = address,
                    batteryPercent = battery ?: it.batteryPercent,
                    showDevicePicker = if (connected) false else it.showDevicePicker,
                )
            }
        },
        onScanStateChanged = { scanning ->
            _uiState.update { it.copy(isScanning = scanning) }
        },
        onStatusMessage = { msg ->
            _uiState.update { it.copy(statusMessage = msg) }
        },
    )

    init {
        _uiState.update { it.copy(masterVolume = btManager.getSystemVolumePercent()) }
        if (btManager.hasBluetoothPermissions()) {
            btManager.refreshPairedDevices()
        }
    }

    override fun onCleared() {
        btManager.release()
        super.onCleared()
    }

    fun selectTab(tab: AppTab) = _uiState.update { it.copy(selectedTab = tab) }

    fun openDevicePicker() {
        _uiState.update { it.copy(showDevicePicker = true) }
        if (btManager.hasBluetoothPermissions()) {
            btManager.startScan()
        }
    }

    fun dismissDevicePicker() {
        btManager.stopScan()
        _uiState.update { it.copy(showDevicePicker = false) }
    }

    fun onPermissionsGranted() {
        btManager.startScan()
    }

    fun connectToDevice(address: String) {
        btManager.connectToDevice(address)
    }

    fun disconnectDevice() {
        btManager.disconnect()
    }

    fun toggleIntercom() = _uiState.update { it.copy(intercomActive = !it.intercomActive) }
    fun setMeshMode(mode: MeshMode) = _uiState.update { it.copy(meshMode = mode, intercomActive = true) }

    fun toggleMicMute() {
        val next = !_uiState.value.micMuted
        btManager.setMicMuted(next)
        _uiState.update { it.copy(micMuted = next) }
    }

    fun toggleHiMax() = _uiState.update { it.copy(hiMaxVoiceEnabled = !it.hiMaxVoiceEnabled) }
    fun toggleMusicShare() = _uiState.update { it.copy(musicShareEnabled = !it.musicShareEnabled) }

    fun setVolume(percent: Int) {
        val clamped = percent.coerceIn(0, 100)
        btManager.setSystemVolumePercent(clamped)
        _uiState.update { it.copy(masterVolume = clamped) }
    }

    fun adjustVolume(delta: Int) = setVolume(_uiState.value.masterVolume + delta)

    // Sound & LED
    fun setEqPreset(preset: EqPreset) = _uiState.update { it.copy(eqPreset = preset) }
    fun setIntercomMix(v: Float) = _uiState.update { it.copy(intercomMix = v) }
    fun setMusicMix(v: Float) = _uiState.update { it.copy(musicMix = v) }
    fun setGpsMix(v: Float) = _uiState.update { it.copy(gpsMix = v) }
    fun setAudioDucking(percent: Int) = _uiState.update { it.copy(audioDuckingPercent = percent.coerceIn(0, 100)) }
    fun setEncLevel(level: EncLevel) = _uiState.update { it.copy(encLevel = level) }
    fun toggleSpeedVolume() = _uiState.update { it.copy(speedVolumeEnabled = !it.speedVolumeEnabled) }
    fun setLedMode(mode: LedMode) = _uiState.update { it.copy(ledMode = mode) }
    fun setLedColor(color: Color) = _uiState.update { it.copy(ledColor = color) }

    // Settings
    fun cycleHelmetProfile() {
        val list = listOf("Full-Face Helmet", "Modular Helmet", "Open-Face Helmet")
        _uiState.update { s -> s.copy(helmetProfile = list[(list.indexOf(s.helmetProfile) + 1) % list.size]) }
    }

    fun cycleVoiceLanguage() {
        val list = listOf("English", "Español", "Deutsch", "Français", "日本語", "中文")
        _uiState.update { s -> s.copy(voiceLanguage = list[(list.indexOf(s.voiceLanguage) + 1) % list.size]) }
    }

    fun toggleAutoAnswer() = _uiState.update { it.copy(autoAnswerCalls = !it.autoAnswerCalls) }
    fun toggleCrashSos() = _uiState.update { it.copy(crashSosEnabled = !it.crashSosEnabled) }

    fun startOtaUpdate() {
        if (_uiState.value.otaStatus != OtaStatus.UPDATE_AVAILABLE) return
        viewModelScope.launch {
            _uiState.update { it.copy(otaStatus = OtaStatus.UPDATING, otaProgress = 0.1f) }
            for (i in 1..10) {
                delay(180)
                _uiState.update { it.copy(otaProgress = i / 10f) }
            }
            _uiState.update {
                it.copy(
                    otaStatus = OtaStatus.UP_TO_DATE,
                    otaProgress = 1f,
                    firmwareVersion = it.availableFirmware,
                )
            }
        }
    }
}
