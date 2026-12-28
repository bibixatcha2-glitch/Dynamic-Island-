package com.example.data

import android.Manifest
import android.app.ActivityManager
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothProfile
import android.content.BroadcastReceiver
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.hardware.display.DisplayManager
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.TrafficStats
import android.os.BatteryManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.Display
import android.view.Surface
import androidx.core.content.ContextCompat
import com.example.model.BatteryState
import com.example.model.ConnectivityState
import com.example.model.IslandActivity
import com.example.model.IslandMode
import com.example.model.SystemAlertKind
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.roundToInt

class SystemTelemetryMonitor(private val context: Context) : SensorEventListener {
    private val appContext = context.applicationContext
    private val connectivityManager =
        appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    private val clipboardManager =
        appContext.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    private val sensorManager =
        appContext.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val cameraManager =
        appContext.getSystemService(Context.CAMERA_SERVICE) as CameraManager
    private val displayManager =
        appContext.getSystemService(DisplayManager::class.java)

    private var batteryRegistered = false
    private var networkRegistered = false
    private var clipboardRegistered = false
    private var compassActive = false

    private var lastRxBytes = TrafficStats.getTotalRxBytes().coerceAtLeast(0L)
    private var lastTxBytes = TrafficStats.getTotalTxBytes().coerceAtLeast(0L)
    private var lastSampleTimeMs = System.currentTimeMillis()
    private val baseRxBytes = lastRxBytes
    private val baseTxBytes = lastTxBytes

    private val accelerometerReading = FloatArray(3)
    private val magnetometerReading = FloatArray(3)
    private var hasAccel = false
    private var hasMag = false
    private val rotationMatrix = FloatArray(9)
    private val remappedMatrix = FloatArray(9)
    private val orientationAngles = FloatArray(3)

    private val _azimuthDeg = MutableStateFlow(0)
    val azimuthDeg: StateFlow<Int> = _azimuthDeg.asStateFlow()

    private val _torchOn = MutableStateFlow(false)
    val torchOn: StateFlow<Boolean> = _torchOn.asStateFlow()

    private var lastChargingState: Boolean? = null

    private val batteryReceiver = object : BroadcastReceiver() {
        override fun onReceive(ctx: Context?, intent: Intent?) {
            if (intent == null) return
            val state = parseBatteryIntent(intent)
            IslandStateBus.setBattery(state)
            val prevCharging = lastChargingState
            lastChargingState = state.isCharging
            if (prevCharging != null && prevCharging != state.isCharging &&
                IslandStateBus.settings.value.smartBatteryEnabled
            ) {
                val title = if (state.isCharging) "Quvvatlanmoqda • ${state.level}%" else "Quvvatdan uzildi"
                val subtitle = if (state.isCharging) {
                    state.remainingMinutes?.let { "To‘lishiga ~$it daq • ${state.chargingSource}" }
                        ?: state.chargingSource
                } else {
                    "Qolgan zaryad: ${state.level}%"
                }
                IslandStateBus.setActivity(
                    IslandActivity.SystemAlert(SystemAlertKind.CHARGING, title, subtitle),
                    IslandMode.EXPANDED
                )
            }
        }
    }

    private val networkCallback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) = refreshConnectivity()
        override fun onLost(network: Network) = refreshConnectivity()
        override fun onCapabilitiesChanged(network: Network, caps: NetworkCapabilities) =
            refreshConnectivity()
    }

    private val clipboardListener = ClipboardManager.OnPrimaryClipChangedListener {
        if (!IslandStateBus.settings.value.smartClipboardEnabled) return@OnPrimaryClipChangedListener
        val text = runCatching {
            clipboardManager.primaryClip?.getItemAt(0)?.coerceToText(appContext)?.toString()
        }.getOrNull()?.trim()
        if (!text.isNullOrEmpty()) {
            IslandStateBus.setClipboard(text)
            IslandStateBus.setActivity(IslandActivity.Clipboard(text), IslandMode.EXPANDED)
        }
    }

    fun start() {
        if (!batteryRegistered) {
            val sticky = appContext.registerReceiver(
                batteryReceiver,
                IntentFilter(Intent.ACTION_BATTERY_CHANGED)
            )
            sticky?.let {
                val state = parseBatteryIntent(it)
                lastChargingState = state.isCharging
                IslandStateBus.setBattery(state)
            }
            batteryRegistered = true
        }
        if (!networkRegistered) {
            runCatching {
                connectivityManager.registerDefaultNetworkCallback(networkCallback)
                networkRegistered = true
            }
            refreshConnectivity()
        }
        if (!clipboardRegistered) {
            runCatching {
                clipboardManager.addPrimaryClipChangedListener(clipboardListener)
                clipboardRegistered = true
            }
        }
    }

    fun stop() {
        if (batteryRegistered) {
            runCatching { appContext.unregisterReceiver(batteryReceiver) }
            batteryRegistered = false
        }
        if (networkRegistered) {
            runCatching { connectivityManager.unregisterNetworkCallback(networkCallback) }
            networkRegistered = false
        }
        if (clipboardRegistered) {
            runCatching { clipboardManager.removePrimaryClipChangedListener(clipboardListener) }
            clipboardRegistered = false
        }
        stopCompass()
    }

    fun startCompass() {
        if (compassActive) return
        val accel = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val mag = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)
        if (accel != null && mag != null) {
            sensorManager.registerListener(this, accel, SensorManager.SENSOR_DELAY_UI)
            sensorManager.registerListener(this, mag, SensorManager.SENSOR_DELAY_UI)
            compassActive = true
        }
    }

    fun stopCompass() {
        if (!compassActive) return
        sensorManager.unregisterListener(this)
        compassActive = false
    }

    override fun onSensorChanged(event: SensorEvent) {
        when (event.sensor.type) {
            Sensor.TYPE_ACCELEROMETER -> {
                System.arraycopy(event.values, 0, accelerometerReading, 0, 3)
                hasAccel = true
            }
            Sensor.TYPE_MAGNETIC_FIELD -> {
                System.arraycopy(event.values, 0, magnetometerReading, 0, 3)
                hasMag = true
            }
        }
        if (hasAccel && hasMag) {
            val ok = SensorManager.getRotationMatrix(
                rotationMatrix,
                null,
                accelerometerReading,
                magnetometerReading
            )
            if (ok) {
                val rotation = displayManager?.getDisplay(Display.DEFAULT_DISPLAY)?.rotation
                    ?: Surface.ROTATION_0
                val (axisX, axisY) = when (rotation) {
                    Surface.ROTATION_90 -> SensorManager.AXIS_Y to SensorManager.AXIS_MINUS_X
                    Surface.ROTATION_180 -> SensorManager.AXIS_MINUS_X to SensorManager.AXIS_MINUS_Y
                    Surface.ROTATION_270 -> SensorManager.AXIS_MINUS_Y to SensorManager.AXIS_X
                    else -> SensorManager.AXIS_X to SensorManager.AXIS_Y
                }
                SensorManager.remapCoordinateSystem(rotationMatrix, axisX, axisY, remappedMatrix)
                SensorManager.getOrientation(remappedMatrix, orientationAngles)
                val deg = ((Math.toDegrees(orientationAngles[0].toDouble()) + 360.0) % 360.0).roundToInt()
                _azimuthDeg.value = deg
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    fun cardinalDirectionUz(deg: Int): String = when (((deg % 360) + 360) % 360) {
        in 338..360, in 0..22 -> "Shimol"
        in 23..67 -> "Shimoli-sharq"
        in 68..112 -> "Sharq"
        in 113..157 -> "Janubi-sharq"
        in 158..202 -> "Janub"
        in 203..247 -> "Janubi-g‘arb"
        in 248..292 -> "G‘arb"
        else -> "Shimoli-g‘arb"
    }

    fun sampleNetworkSpeed(): ConnectivityState {
        val now = System.currentTimeMillis()
        val elapsedSec = ((now - lastSampleTimeMs).coerceAtLeast(250L)) / 1000.0
        val currentRx = TrafficStats.getTotalRxBytes().coerceAtLeast(0L)
        val currentTx = TrafficStats.getTotalTxBytes().coerceAtLeast(0L)
        val rxDelta = (currentRx - lastRxBytes).coerceAtLeast(0L)
        val txDelta = (currentTx - lastTxBytes).coerceAtLeast(0L)
        lastRxBytes = currentRx
        lastTxBytes = currentTx
        lastSampleTimeMs = now

        val downKbps = ((rxDelta / 1024.0) / elapsedSec).roundToInt().toLong().coerceAtLeast(0L)
        val upKbps = ((txDelta / 1024.0) / elapsedSec).roundToInt().toLong().coerceAtLeast(0L)
        val (online, netType) = readNetworkType()
        val state = ConnectivityState(
            isOnline = online,
            networkType = netType,
            downKbps = downKbps,
            upKbps = upKbps,
            sessionRxBytes = (currentRx - baseRxBytes).coerceAtLeast(0L),
            sessionTxBytes = (currentTx - baseTxBytes).coerceAtLeast(0L)
        )
        IslandStateBus.setConnectivity(state)
        return state
    }

    private fun refreshConnectivity() {
        val (online, netType) = readNetworkType()
        val prev = IslandStateBus.connectivity.value
        IslandStateBus.setConnectivity(prev.copy(isOnline = online, networkType = netType))
    }

    private fun readNetworkType(): Pair<Boolean, String> {
        val network = connectivityManager.activeNetwork ?: return false to "Oflayn"
        val caps = connectivityManager.getNetworkCapabilities(network) ?: return false to "Oflayn"
        val hasInternet = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        val type = when {
            caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Wi-Fi"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "Mobil tarmoq"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "Ethernet"
            else -> if (hasInternet) "Tarmoq" else "Oflayn"
        }
        return hasInternet to type
    }

    private fun parseBatteryIntent(intent: Intent): BatteryState {
        val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100).coerceAtLeast(1)
        val percent = if (level >= 0) (level * 100 / scale).coerceIn(0, 100) else 80
        val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL
        val plugged = intent.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0)
        val source = when (plugged) {
            BatteryManager.BATTERY_PLUGGED_AC -> "Tezkor quvvat (AC)"
            BatteryManager.BATTERY_PLUGGED_USB -> "USB orqali"
            BatteryManager.BATTERY_PLUGGED_WIRELESS -> "Simsiz quvvat"
            else -> if (isCharging) "Quvvatlanmoqda" else "Batareya"
        }
        val tempTenths = intent.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 290)
        val voltageMv = intent.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 4100)
        val health = when (intent.getIntExtra(BatteryManager.EXTRA_HEALTH, -1)) {
            BatteryManager.BATTERY_HEALTH_GOOD -> "Yaxshi"
            BatteryManager.BATTERY_HEALTH_OVERHEAT -> "Qizib ketgan"
            BatteryManager.BATTERY_HEALTH_DEAD -> "Zaiflashgan"
            BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE -> "Yuqori kuchlanish"
            else -> "Barqaror"
        }
        val bm = appContext.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
        val remainingMin = if (isCharging && Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val ms = bm.computeChargeTimeRemaining()
            if (ms > 0) (ms / 60_000L).toInt().coerceAtLeast(1) else null
        } else if (isCharging && percent < 100) {
            ((100 - percent) * 0.9f).roundToInt().coerceAtLeast(2)
        } else {
            null
        }
        return BatteryState(
            level = percent,
            isCharging = isCharging,
            chargingSource = source,
            temperatureC = tempTenths / 10f,
            voltageMv = voltageMv,
            healthUz = health,
            remainingMinutes = remainingMin,
            bluetoothDeviceName = readConnectedBluetoothAudioName()
        )
    }

    private fun readConnectedBluetoothAudioName(): String? {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
            ContextCompat.checkSelfPermission(
                appContext,
                Manifest.permission.BLUETOOTH_CONNECT
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return null
        }
        return runCatching {
            val bm = appContext.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
            val adapter: BluetoothAdapter = bm?.adapter ?: return null
            if (!adapter.isEnabled) return null
            val isHeadsetConnected =
                adapter.getProfileConnectionState(BluetoothProfile.HEADSET) == BluetoothProfile.STATE_CONNECTED ||
                    adapter.getProfileConnectionState(BluetoothProfile.A2DP) == BluetoothProfile.STATE_CONNECTED
            if (!isHeadsetConnected) return null
            adapter.bondedDevices?.firstOrNull()?.name ?: "Bluetooth audio"
        }.getOrNull()
    }

    fun readRamFreePercent(): Int {
        val am = appContext.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        am.getMemoryInfo(memInfo)
        if (memInfo.totalMem <= 0L) return 50
        return ((memInfo.availMem.toDouble() / memInfo.totalMem.toDouble()) * 100.0).roundToInt()
            .coerceIn(5, 99)
    }

    fun toggleFlashlight(): Boolean {
        return runCatching {
            val cameraId = cameraManager.cameraIdList.firstOrNull { id ->
                cameraManager.getCameraCharacteristics(id)
                    .get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            } ?: return false
            val next = !_torchOn.value
            cameraManager.setTorchMode(cameraId, next)
            _torchOn.value = next
            true
        }.getOrDefault(false)
    }

    fun triggerHaptic(heavy: Boolean = false) {
        if (!IslandStateBus.settings.value.hapticsEnabled) return
        runCatching {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = appContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
                vm.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                appContext.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            }
            if (!vibrator.hasVibrator()) return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val effectId = if (heavy) VibrationEffect.EFFECT_HEAVY_CLICK else VibrationEffect.EFFECT_CLICK
                vibrator.vibrate(VibrationEffect.createPredefined(effectId))
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(
                    VibrationEffect.createOneShot(
                        if (heavy) 32L else 14L,
                        VibrationEffect.DEFAULT_AMPLITUDE
                    )
                )
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(if (heavy) 30L else 12L)
            }
        }
    }
}
