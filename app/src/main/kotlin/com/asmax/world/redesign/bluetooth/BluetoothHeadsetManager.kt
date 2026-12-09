package com.asmax.world.redesign.bluetooth

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothGatt
import android.bluetooth.BluetoothGattCallback
import android.bluetooth.BluetoothGattCharacteristic
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothProfile
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanResult
import android.bluetooth.le.ScanSettings
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.media.AudioManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import androidx.core.content.ContextCompat
import java.util.UUID

data class DiscoveredDevice(
    val address: String,
    val name: String,
    val isBonded: Boolean,
    val isAsmax: Boolean,
    val rssi: Int? = null,
)

class BluetoothHeadsetManager(
    private val context: Context,
    private val onDevicesChanged: (List<DiscoveredDevice>) -> Unit,
    private val onConnectionChanged: (connected: Boolean, name: String?, address: String?, battery: Int?) -> Unit,
    private val onScanStateChanged: (Boolean) -> Unit,
    private val onStatusMessage: (String) -> Unit,
) {
    private val bluetoothManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
    private val adapter: BluetoothAdapter? = bluetoothManager?.adapter
    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    private val mainHandler = Handler(Looper.getMainLooper())

    private var activeGatt: BluetoothGatt? = null
    private var isScanning = false
    private var receiverRegistered = false
    private val foundDevices = linkedMapOf<String, DiscoveredDevice>()

    private val btReceiver = object : BroadcastReceiver() {
        @SuppressLint("MissingPermission")
        override fun onReceive(ctx: Context, intent: Intent) {
            when (intent.action) {
                BluetoothDevice.ACTION_ACL_CONNECTED -> {
                    val device = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE, BluetoothDevice::class.java)
                    } else {
                        @Suppress("DEPRECATION")
                        intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)
                    }
                    if (device != null && hasBluetoothPermissions()) {
                        val name = device.name ?: "Bluetooth Headset"
                        onConnectionChanged(true, name, device.address, readReflectiveBattery(device))
                        onStatusMessage("Connected to $name")
                    }
                }
                BluetoothDevice.ACTION_ACL_DISCONNECTED -> {
                    refreshPairedDevices()
                }
                BluetoothAdapter.ACTION_STATE_CHANGED -> {
                    if (isBluetoothEnabled()) {
                        refreshPairedDevices()
                    } else {
                        onConnectionChanged(false, null, null, null)
                        onStatusMessage("Bluetooth is turned off")
                    }
                }
            }
        }
    }

    init {
        try {
            val filter = IntentFilter().apply {
                addAction(BluetoothDevice.ACTION_ACL_CONNECTED)
                addAction(BluetoothDevice.ACTION_ACL_DISCONNECTED)
                addAction(BluetoothAdapter.ACTION_STATE_CHANGED)
            }
            ContextCompat.registerReceiver(context, btReceiver, filter, ContextCompat.RECEIVER_EXPORTED)
            receiverRegistered = true
        } catch (_: Exception) {
            // Ignore on restricted environments
        }
    }

    companion object {
        private val BATTERY_SERVICE_UUID = UUID.fromString("0000180f-0000-1000-8000-00805f9b34fb")
        private val BATTERY_LEVEL_CHAR_UUID = UUID.fromString("00002a19-0000-1000-8000-00805f9b34fb")
    }

    fun hasBluetoothPermissions(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            ContextCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_SCAN) == PackageManager.PERMISSION_GRANTED &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED
        } else {
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        }
    }

    fun requiredPermissions(): Array<String> {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            arrayOf(Manifest.permission.BLUETOOTH_SCAN, Manifest.permission.BLUETOOTH_CONNECT)
        } else {
            arrayOf(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    fun isBluetoothEnabled(): Boolean = adapter?.isEnabled == true

    fun getSystemVolumePercent(): Int {
        val am = audioManager ?: return 70
        val max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        val cur = am.getStreamVolume(AudioManager.STREAM_MUSIC)
        return ((cur.toFloat() / max.toFloat()) * 100f).toInt().coerceIn(0, 100)
    }

    fun setSystemVolumePercent(percent: Int) {
        val am = audioManager ?: return
        val max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        val target = ((percent.coerceIn(0, 100) / 100f) * max).toInt().coerceIn(0, max)
        try {
            am.setStreamVolume(AudioManager.STREAM_MUSIC, target, 0)
        } catch (_: SecurityException) {
            // Ignored if Do Not Disturb restricts volume changes
        }
    }

    fun setMicMuted(muted: Boolean) {
        try {
            audioManager?.isMicrophoneMute = muted
        } catch (_: SecurityException) {
            // Ignored
        }
    }

    @SuppressLint("MissingPermission")
    fun refreshPairedDevices() {
        if (!hasBluetoothPermissions()) {
            onStatusMessage("Grant Bluetooth permission to find your headset")
            return
        }
        val btAdapter = adapter
        if (btAdapter == null || !btAdapter.isEnabled) {
            onStatusMessage("Turn on Bluetooth to connect your ASMAX headset")
            return
        }

        val bonded = btAdapter.bondedDevices.orEmpty()
        for (device in bonded) {
            val name = device.name ?: continue
            foundDevices[device.address] = DiscoveredDevice(
                address = device.address,
                name = name,
                isBonded = true,
                isAsmax = isLikelyAsmax(name),
            )
        }
        emitSortedDevices()

        // Check if an audio headset is already connected via Classic BT (HFP/A2DP)
        try {
            val connectedAudio = btAdapter.getProfileConnectionState(BluetoothProfile.HEADSET) == BluetoothProfile.STATE_CONNECTED ||
                btAdapter.getProfileConnectionState(BluetoothProfile.A2DP) == BluetoothProfile.STATE_CONNECTED
            if (connectedAudio && activeGatt == null) {
                val preferred = bonded.firstOrNull { isLikelyAsmax(it.name.orEmpty()) }
                if (preferred != null) {
                    onConnectionChanged(true, preferred.name, preferred.address, readReflectiveBattery(preferred))
                }
            }
        } catch (_: Exception) {
            // Ignore profile check errors on vendor ROMs
        }
    }

    @SuppressLint("MissingPermission")
    fun startScan() {
        if (!hasBluetoothPermissions()) {
            onStatusMessage("Bluetooth permission required to scan")
            return
        }
        val btAdapter = adapter
        if (btAdapter == null || !btAdapter.isEnabled) {
            onStatusMessage("Please enable Bluetooth on your phone")
            return
        }

        refreshPairedDevices()

        val scanner = btAdapter.bluetoothLeScanner
        if (scanner == null) {
            onStatusMessage("BLE scanner unavailable — showing paired devices")
            return
        }

        stopScan()
        isScanning = true
        onScanStateChanged(true)
        onStatusMessage("Scanning for nearby ASMAX headsets...")

        val settings = ScanSettings.Builder()
            .setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY)
            .build()

        try {
            scanner.startScan(null, settings, scanCallback)
            mainHandler.postDelayed({ stopScan() }, 10_000L)
        } catch (e: Exception) {
            isScanning = false
            onScanStateChanged(false)
            onStatusMessage("Scan failed: ${e.message ?: "unknown error"}")
        }
    }

    @SuppressLint("MissingPermission")
    fun stopScan() {
        if (!isScanning) return
        isScanning = false
        try {
            adapter?.bluetoothLeScanner?.stopScan(scanCallback)
        } catch (_: Exception) {
            // Ignore
        }
        onScanStateChanged(false)
    }

    @SuppressLint("MissingPermission")
    fun connectToDevice(address: String) {
        if (!hasBluetoothPermissions()) {
            onStatusMessage("Bluetooth permission required to connect")
            return
        }
        val btAdapter = adapter ?: return
        stopScan()

        val device = try {
            btAdapter.getRemoteDevice(address)
        } catch (_: IllegalArgumentException) {
            onStatusMessage("Invalid device address")
            return
        }

        activeGatt?.close()
        activeGatt = null

        val name = device.name ?: foundDevices[address]?.name ?: "Bluetooth Headset"
        onStatusMessage("Connecting to $name...")

        val batteryFallback = readReflectiveBattery(device)
        activeGatt = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            device.connectGatt(context, false, createGattCallback(name, address, batteryFallback), BluetoothDevice.TRANSPORT_LE)
        } else {
            device.connectGatt(context, false, createGattCallback(name, address, batteryFallback))
        }
    }

    @SuppressLint("MissingPermission")
    fun disconnect() {
        activeGatt?.disconnect()
        activeGatt?.close()
        activeGatt = null
        onConnectionChanged(false, null, null, null)
        onStatusMessage("Disconnected")
    }

    fun release() {
        stopScan()
        if (receiverRegistered) {
            try {
                context.unregisterReceiver(btReceiver)
            } catch (_: Exception) {
                // Ignore
            }
            receiverRegistered = false
        }
        try {
            activeGatt?.close()
        } catch (_: Exception) {
            // Ignore
        }
        activeGatt = null
    }

    private fun createGattCallback(
        deviceName: String,
        address: String,
        fallbackBattery: Int?,
    ) = object : BluetoothGattCallback() {
        @SuppressLint("MissingPermission")
        override fun onConnectionStateChange(gatt: BluetoothGatt, status: Int, newState: Int) {
            mainHandler.post {
                if (newState == BluetoothProfile.STATE_CONNECTED) {
                    onConnectionChanged(true, deviceName, address, fallbackBattery)
                    onStatusMessage("Connected to $deviceName")
                    gatt.discoverServices()
                } else if (newState == BluetoothProfile.STATE_DISCONNECTED) {
                    onConnectionChanged(false, null, null, null)
                    onStatusMessage("Disconnected from $deviceName")
                    gatt.close()
                    if (activeGatt == gatt) activeGatt = null
                }
            }
        }

        @SuppressLint("MissingPermission")
        override fun onServicesDiscovered(gatt: BluetoothGatt, status: Int) {
            if (status != BluetoothGatt.GATT_SUCCESS) return
            val batteryChar = gatt.getService(BATTERY_SERVICE_UUID)
                ?.getCharacteristic(BATTERY_LEVEL_CHAR_UUID)
            if (batteryChar != null) {
                gatt.readCharacteristic(batteryChar)
            }
        }

        @Suppress("DEPRECATION")
        @Deprecated("Deprecated in API 33")
        override fun onCharacteristicRead(
            gatt: BluetoothGatt,
            characteristic: BluetoothGattCharacteristic,
            status: Int,
        ) {
            if (status == BluetoothGatt.GATT_SUCCESS && characteristic.uuid == BATTERY_LEVEL_CHAR_UUID) {
                val level = characteristic.value?.firstOrNull()?.toInt()?.and(0xFF)
                if (level != null && level in 0..100) {
                    mainHandler.post {
                        onConnectionChanged(true, deviceName, address, level)
                    }
                }
            }
        }

        override fun onCharacteristicRead(
            gatt: BluetoothGatt,
            characteristic: BluetoothGattCharacteristic,
            value: ByteArray,
            status: Int,
        ) {
            if (status == BluetoothGatt.GATT_SUCCESS && characteristic.uuid == BATTERY_LEVEL_CHAR_UUID) {
                val level = value.firstOrNull()?.toInt()?.and(0xFF)
                if (level != null && level in 0..100) {
                    mainHandler.post {
                        onConnectionChanged(true, deviceName, address, level)
                    }
                }
            }
        }
    }

    private val scanCallback = object : ScanCallback() {
        @SuppressLint("MissingPermission")
        override fun onScanResult(callbackType: Int, result: ScanResult) {
            val device = result.device ?: return
            val name = result.scanRecord?.deviceName ?: device.name ?: return
            if (name.isBlank()) return
            val existing = foundDevices[device.address]
            foundDevices[device.address] = DiscoveredDevice(
                address = device.address,
                name = name,
                isBonded = existing?.isBonded ?: (device.bondState == BluetoothDevice.BOND_BONDED),
                isAsmax = isLikelyAsmax(name),
                rssi = result.rssi,
            )
            mainHandler.post { emitSortedDevices() }
        }
    }

    private fun emitSortedDevices() {
        val sorted = foundDevices.values.sortedWith(
            compareByDescending<DiscoveredDevice> { it.isAsmax }
                .thenByDescending { it.isBonded }
                .thenBy { it.name.lowercase() },
        )
        onDevicesChanged(sorted)
    }

    private fun isLikelyAsmax(name: String): Boolean {
        val upper = name.uppercase()
        return upper.contains("ASMAX") ||
            upper.contains("MOTOHUD") ||
            upper.contains("F1") ||
            upper.contains("Z1") ||
            upper.contains("S1")
    }

    private fun readReflectiveBattery(device: BluetoothDevice): Int? {
        return try {
            val method = device.javaClass.getMethod("getBatteryLevel")
            val level = method.invoke(device) as? Int
            if (level != null && level in 0..100) level else null
        } catch (_: Exception) {
            null
        }
    }
}
