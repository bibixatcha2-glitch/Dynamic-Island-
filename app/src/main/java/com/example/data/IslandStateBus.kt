package com.example.data

import com.example.model.BatteryState
import com.example.model.CapturedNotification
import com.example.model.ConnectivityState
import com.example.model.IslandActivity
import com.example.model.IslandMode
import com.example.model.IslandSettings
import com.example.model.SecondaryBubble
import com.example.model.TrackInfo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Process-wide reactive hub connecting the system overlay service,
 * NotificationListenerService, telemetry monitors, and the Compose UI.
 */
object IslandStateBus {
    private val defaultTrack = TrackInfo(
        title = "Gravity",
        artist = "Cosmic Waves",
        durationSec = 215,
        positionSec = 81,
        isPlaying = true
    )

    private val _mode = MutableStateFlow(IslandMode.COMPACT)
    val mode: StateFlow<IslandMode> = _mode.asStateFlow()

    private val _activity = MutableStateFlow<IslandActivity>(IslandActivity.Music(defaultTrack))
    val activity: StateFlow<IslandActivity> = _activity.asStateFlow()

    private val _secondaryBubble = MutableStateFlow<SecondaryBubble?>(null)
    val secondaryBubble: StateFlow<SecondaryBubble?> = _secondaryBubble.asStateFlow()

    private val _settings = MutableStateFlow(IslandSettings())
    val settings: StateFlow<IslandSettings> = _settings.asStateFlow()

    private val _notifications = MutableStateFlow<List<CapturedNotification>>(emptyList())
    val notifications: StateFlow<List<CapturedNotification>> = _notifications.asStateFlow()

    private val _battery = MutableStateFlow(BatteryState())
    val battery: StateFlow<BatteryState> = _battery.asStateFlow()

    private val _connectivity = MutableStateFlow(ConnectivityState())
    val connectivity: StateFlow<ConnectivityState> = _connectivity.asStateFlow()

    private val _clipboardText = MutableStateFlow<String?>(null)
    val clipboardText: StateFlow<String?> = _clipboardText.asStateFlow()

    private val _overlayRunning = MutableStateFlow(false)
    val overlayRunning: StateFlow<Boolean> = _overlayRunning.asStateFlow()

    fun setMode(mode: IslandMode) {
        _mode.value = mode
    }

    fun setActivity(activity: IslandActivity, mode: IslandMode? = null) {
        _activity.value = activity
        if (mode != null) _mode.value = mode
    }

    fun setSecondaryBubble(bubble: SecondaryBubble?) {
        _secondaryBubble.value = bubble
    }

    fun updateSettings(settings: IslandSettings) {
        _settings.value = settings
    }

    fun setBattery(state: BatteryState) {
        _battery.value = state
    }

    fun setConnectivity(state: ConnectivityState) {
        _connectivity.value = state
    }

    fun setClipboard(text: String?) {
        _clipboardText.value = text
    }

    fun setOverlayRunning(running: Boolean) {
        _overlayRunning.value = running
    }

    fun addNotification(notification: CapturedNotification) {
        val current = _notifications.value.filterNot { it.key == notification.key }
        _notifications.value = (listOf(notification) + current).take(30)
        if (_settings.value.smartNotificationsEnabled) {
            _activity.value = IslandActivity.Notification(
                appName = notification.appName,
                sender = notification.title,
                message = notification.text,
                packageName = notification.packageName,
                timeLabel = notification.timeLabel
            )
            _mode.value = IslandMode.EXPANDED
        }
    }

    fun removeNotification(key: String) {
        _notifications.value = _notifications.value.filterNot { it.key == key }
    }

    fun clearNotifications() {
        _notifications.value = emptyList()
    }
}
