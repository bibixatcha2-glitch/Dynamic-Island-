package com.example.data

import android.content.Context
import android.content.SharedPreferences
import com.example.model.AccentPreset
import com.example.model.AnimationStyle
import com.example.model.CutoutStyle
import com.example.model.IslandSettings
import com.example.model.MonitoredApp
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class IslandPreferences(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences("dynamic_island_prefs", Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(loadSettings())
    val settings: StateFlow<IslandSettings> = _settings.asStateFlow()

    private fun loadSettings(): IslandSettings {
        val defaultApps = MonitoredApp.entries.map { it.packageName }.toSet()
        val animName = prefs.getString("animation_style", AnimationStyle.SPRING.name)
        val accentKey = prefs.getString("accent_preset", AccentPreset.VIOLET.key)
        val cutoutName = prefs.getString("cutout_style", CutoutStyle.PUNCH_HOLE.name)
        return IslandSettings(
            overlayEnabled = prefs.getBoolean("overlay_enabled", false),
            nowBarStyle = prefs.getBoolean("now_bar_style", false),
            nightMode = prefs.getBoolean("night_mode", true),
            batterySaver = prefs.getBoolean("battery_saver", false),
            hapticsEnabled = prefs.getBoolean("haptics_enabled", true),
            animationStyle = AnimationStyle.entries.find { it.name == animName } ?: AnimationStyle.SPRING,
            animationSpeed = prefs.getFloat("animation_speed", 1.0f).coerceIn(0.6f, 1.5f),
            accentPreset = AccentPreset.entries.find { it.key == accentKey } ?: AccentPreset.VIOLET,
            widthScale = prefs.getFloat("width_scale", 1.0f).coerceIn(0.8f, 1.25f),
            heightScale = prefs.getFloat("height_scale", 1.0f).coerceIn(0.85f, 1.3f),
            yOffsetDp = prefs.getFloat("y_offset_dp", 12f).coerceIn(0f, 48f),
            cornerRadiusDp = prefs.getFloat("corner_radius_dp", 26f).coerceIn(14f, 36f),
            cutoutStyle = CutoutStyle.entries.find { it.name == cutoutName } ?: CutoutStyle.PUNCH_HOLE,
            smartNotificationsEnabled = prefs.getBoolean("feat_notif", true),
            smartBatteryEnabled = prefs.getBoolean("feat_battery", true),
            liveWeatherEnabled = prefs.getBoolean("feat_weather", true),
            downloadManagerEnabled = prefs.getBoolean("feat_download", true),
            smartClipboardEnabled = prefs.getBoolean("feat_clipboard", true),
            internetSpeedEnabled = prefs.getBoolean("feat_speed", false),
            flashAlertEnabled = prefs.getBoolean("feat_flash", false),
            privacyAlertsEnabled = prefs.getBoolean("feat_privacy", true),
            selectedApps = prefs.getStringSet("selected_apps", defaultApps)?.toSet() ?: defaultApps,
            showMessagesInNotif = prefs.getBoolean("notif_messages", true),
            showMediaInNotif = prefs.getBoolean("notif_media", true),
            showCallsInNotif = prefs.getBoolean("notif_calls", true),
            selectedCityName = prefs.getString("selected_city", "Toshkent") ?: "Toshkent"
        )
    }

    fun update(transform: (IslandSettings) -> IslandSettings) {
        val next = transform(_settings.value)
        _settings.value = next
        IslandStateBus.updateSettings(next)
        save(next)
    }

    private fun save(s: IslandSettings) {
        prefs.edit()
            .putBoolean("overlay_enabled", s.overlayEnabled)
            .putBoolean("now_bar_style", s.nowBarStyle)
            .putBoolean("night_mode", s.nightMode)
            .putBoolean("battery_saver", s.batterySaver)
            .putBoolean("haptics_enabled", s.hapticsEnabled)
            .putString("animation_style", s.animationStyle.name)
            .putFloat("animation_speed", s.animationSpeed)
            .putString("accent_preset", s.accentPreset.key)
            .putFloat("width_scale", s.widthScale)
            .putFloat("height_scale", s.heightScale)
            .putFloat("y_offset_dp", s.yOffsetDp)
            .putFloat("corner_radius_dp", s.cornerRadiusDp)
            .putString("cutout_style", s.cutoutStyle.name)
            .putBoolean("feat_notif", s.smartNotificationsEnabled)
            .putBoolean("feat_battery", s.smartBatteryEnabled)
            .putBoolean("feat_weather", s.liveWeatherEnabled)
            .putBoolean("feat_download", s.downloadManagerEnabled)
            .putBoolean("feat_clipboard", s.smartClipboardEnabled)
            .putBoolean("feat_speed", s.internetSpeedEnabled)
            .putBoolean("feat_flash", s.flashAlertEnabled)
            .putBoolean("feat_privacy", s.privacyAlertsEnabled)
            .putStringSet("selected_apps", s.selectedApps)
            .putBoolean("notif_messages", s.showMessagesInNotif)
            .putBoolean("notif_media", s.showMediaInNotif)
            .putBoolean("notif_calls", s.showCallsInNotif)
            .putString("selected_city", s.selectedCityName)
            .apply()
    }
}
