package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.AccentMagenta
import com.example.ui.theme.AccentMint
import com.example.ui.theme.AccentViolet

enum class MainTab(val label: String) {
    ISLAND("Orolcha"),
    MODULES("Faoliyat"),
    AI("AI Studio"),
    SETTINGS("Sozlamalar")
}

enum class IslandMode(val labelUz: String) {
    HIDDEN("Yashirin"),
    MINIMAL("Minimal"),
    COMPACT("Kichik"),
    EXPANDED("Kengaytirilgan")
}

enum class CutoutStyle(val labelUz: String, val descUz: String) {
    PUNCH_HOLE("Alohida kesik", "Ekranda suzib yuruvchi teshik (Punch-hole)"),
    WATERDROP_NOTCH("Birlashgan notch", "Ramka bilan birlashgan tomchi kamera (U/V)")
}

enum class AnimationStyle(val labelUz: String, val descUz: String) {
    SPRING("Bahor (Spring)", "Elastik va jonli sakrash"),
    SMOOTH("Silliq (Smooth)", "Sokkin va ravon o‘tish"),
    SNAPPY("Tez (Snappy)", "Minimal kechikish, tezkor")
}

enum class AccentPreset(val key: String, val labelUz: String, val color: Color) {
    VIOLET("violet", "Binafsha", AccentViolet),
    CYAN("cyan", "Moviy", AccentCyan),
    MINT("mint", "Yashil", AccentMint),
    AMBER("amber", "Oltin", AccentAmber),
    MAGENTA("magenta", "Pushti", AccentMagenta)
}

enum class MonitoredApp(
    val packageName: String,
    val label: String,
    val shortBadge: String,
    val accentColor: Color
) {
    TELEGRAM("org.telegram.messenger", "Telegram", "TG", Color(0xFF2AABEE)),
    WHATSAPP("com.whatsapp", "WhatsApp", "WA", Color(0xFF25D366)),
    INSTAGRAM("com.instagram.android", "Instagram", "IG", Color(0xFFE1306C)),
    YOUTUBE("com.google.android.youtube", "YouTube", "YT", Color(0xFFFF0000)),
    SPOTIFY("com.spotify.music", "Spotify", "SP", Color(0xFF1DB954)),
    MESSAGES("com.google.android.apps.messaging", "Xabarlar", "MS", Color(0xFF38BDF8)),
    PHONE("com.google.android.dialer", "Telefon", "PH", Color(0xFF22C55E)),
    CLOCK("com.google.android.deskclock", "Soat", "CL", Color(0xFFF59E0B))
}

data class TrackInfo(
    val title: String,
    val artist: String,
    val durationSec: Int,
    val positionSec: Int,
    val isPlaying: Boolean
)

sealed class IslandActivity(val id: String, val titleUz: String) {
    data object Idle : IslandActivity("idle", "Tinch holat")

    data class Music(
        val track: TrackInfo,
        val outputLabel: String = "Galaxy Buds"
    ) : IslandActivity("music", "Musiqa")

    data class Call(
        val callerName: String,
        val deviceLabel: String = "Mobil qo‘ng‘iroq",
        val isIncoming: Boolean = true,
        val durationSec: Int = 0,
        val isMuted: Boolean = false,
        val isSpeaker: Boolean = false
    ) : IslandActivity("call", "Qo‘ng‘iroq")

    data class Timer(
        val label: String = "Taymer",
        val remainingSec: Int = 180,
        val totalSec: Int = 180,
        val isRunning: Boolean = true,
        val isStopwatch: Boolean = false
    ) : IslandActivity("timer", "Taymer")

    data class Navigation(
        val instruction: String = "O‘ngga buriling",
        val street: String = "Amir Temur shoh ko‘chasi",
        val distanceText: String = "350 m",
        val etaText: String = "12 daq"
    ) : IslandActivity("nav", "Navigatsiya")

    data class VoiceRecord(
        val durationSec: Int = 0,
        val isRecording: Boolean = true,
        val amplitude: Float = 0.45f
    ) : IslandActivity("voice", "Ovoz yozish")

    data class Sports(
        val homeTeam: String = "Paxtakor",
        val awayTeam: String = "Nasaf",
        val homeScore: Int = 2,
        val awayScore: Int = 1,
        val minute: String = "74'"
    ) : IslandActivity("sports", "Sport")

    data class Delivery(
        val serviceName: String = "Yetkazib berish",
        val statusText: String = "Kuryer yo‘lda",
        val etaMinutes: Int = 8,
        val progress: Float = 0.72f
    ) : IslandActivity("delivery", "Taksi / Yetkazish")

    data class Battery(
        val level: Int,
        val isCharging: Boolean,
        val chargingSource: String,
        val remainingMinutes: Int?,
        val temperatureC: Float
    ) : IslandActivity("battery", "Batareya")

    data class Weather(
        val city: String,
        val tempC: Int,
        val conditionUz: String,
        val windKmh: Int,
        val rainChance: Int
    ) : IslandActivity("weather", "Ob-havo")

    data class Download(
        val title: String,
        val progressPercent: Int,
        val speedLabel: String,
        val etaLabel: String
    ) : IslandActivity("download", "Yuklama")

    data class Notification(
        val appName: String,
        val sender: String,
        val message: String,
        val packageName: String,
        val timeLabel: String
    ) : IslandActivity("notification", "Bildirishnoma")

    data class Clipboard(
        val text: String
    ) : IslandActivity("clipboard", "Clipboard")

    data class NetworkSpeed(
        val downKbps: Long,
        val upKbps: Long,
        val networkType: String
    ) : IslandActivity("speed", "Internet tezligi")

    data class Compass(
        val azimuthDeg: Int,
        val cardinalUz: String
    ) : IslandActivity("compass", "Kompas")

    data class GamingMode(
        val fpsEstimate: Int,
        val durationSec: Int,
        val ramFreePercent: Int,
        val tempC: Float
    ) : IslandActivity("gaming", "O‘yin rejimi")

    data class AiReply(
        val title: String,
        val body: String,
        val isLoading: Boolean = false
    ) : IslandActivity("ai", "AI Yordamchi")

    data class SystemAlert(
        val kind: SystemAlertKind,
        val title: String,
        val subtitle: String
    ) : IslandActivity("alert_${kind.name}", kind.labelUz)
}

enum class SystemAlertKind(val labelUz: String) {
    FACE_UNLOCK("Face Unlock"),
    NFC_PAY("NFC To‘lov"),
    BLUETOOTH_BUDS("Bluetooth Buds"),
    CHARGING("Zaryad"),
    PRIVACY_CAMERA("Kamera faol"),
    PRIVACY_MIC("Mikrofon faol"),
    SILENT_ON("Jim rejim"),
    FOCUS_ON("Fokus rejimi"),
    QUICK_SHARE("Quick Share"),
    SMART_VIEW("Smart View"),
    WIFI_CHANGED("Wi-Fi holati"),
    ALARM("Budilnik")
}

data class SecondaryBubble(
    val label: String,
    val activityType: String,
    val accentHex: Long
)

data class CapturedNotification(
    val key: String,
    val packageName: String,
    val appName: String,
    val title: String,
    val text: String,
    val timestamp: Long,
    val timeLabel: String
)

data class BatteryState(
    val level: Int = 82,
    val isCharging: Boolean = false,
    val chargingSource: String = "Batareya",
    val temperatureC: Float = 29.0f,
    val voltageMv: Int = 4100,
    val healthUz: String = "Yaxshi",
    val remainingMinutes: Int? = null,
    val bluetoothDeviceName: String? = null
)

data class ConnectivityState(
    val isOnline: Boolean = true,
    val networkType: String = "Wi-Fi",
    val downKbps: Long = 0L,
    val upKbps: Long = 0L,
    val sessionRxBytes: Long = 0L,
    val sessionTxBytes: Long = 0L
)

data class CityOption(
    val name: String,
    val lat: Double,
    val lon: Double
)

val UzbekistanCities = listOf(
    CityOption("Toshkent", 41.2995, 69.2401),
    CityOption("Samarqand", 39.6542, 66.9597),
    CityOption("Buxoro", 39.7747, 64.4286),
    CityOption("Andijon", 40.7821, 72.3442),
    CityOption("Namangan", 40.9983, 71.6726),
    CityOption("Farg‘ona", 40.3864, 71.7864),
    CityOption("Xiva", 41.3775, 60.3639),
    CityOption("Qarshi", 38.8606, 65.7891)
)

sealed interface WeatherUiState {
    data object Loading : WeatherUiState
    data class Success(
        val city: String,
        val temperatureC: Int,
        val apparentTempC: Int,
        val humidity: Int,
        val windKmh: Int,
        val rainChance: Int,
        val conditionUz: String,
        val weatherCode: Int,
        val updatedTime: String
    ) : WeatherUiState
    data class Error(val message: String) : WeatherUiState
}

data class DownloadItem(
    val id: Long,
    val title: String,
    val statusUz: String,
    val progressPercent: Int,
    val bytesDownloaded: Long,
    val bytesTotal: Long,
    val isComplete: Boolean,
    val isFailed: Boolean
)

data class SmartHomeDevice(
    val id: String,
    val nameUz: String,
    val roomUz: String,
    val isOn: Boolean,
    val statusDetail: String
)

data class IslandSettings(
    val overlayEnabled: Boolean = false,
    val nowBarStyle: Boolean = false,
    val nightMode: Boolean = true,
    val batterySaver: Boolean = false,
    val hapticsEnabled: Boolean = true,
    val animationStyle: AnimationStyle = AnimationStyle.SPRING,
    val animationSpeed: Float = 1.0f, // 0.6f..1.5f
    val accentPreset: AccentPreset = AccentPreset.VIOLET,
    val widthScale: Float = 1.0f, // 0.8f..1.25f
    val heightScale: Float = 1.0f, // 0.85f..1.3f
    val yOffsetDp: Float = 12f, // 0f..48f
    val cornerRadiusDp: Float = 26f, // 14f..36f
    val cutoutStyle: CutoutStyle = CutoutStyle.PUNCH_HOLE,
    val smartNotificationsEnabled: Boolean = true,
    val smartBatteryEnabled: Boolean = true,
    val liveWeatherEnabled: Boolean = true,
    val downloadManagerEnabled: Boolean = true,
    val smartClipboardEnabled: Boolean = true,
    val internetSpeedEnabled: Boolean = false,
    val flashAlertEnabled: Boolean = false,
    val privacyAlertsEnabled: Boolean = true,
    val selectedApps: Set<String> = MonitoredApp.entries.map { it.packageName }.toSet(),
    val showMessagesInNotif: Boolean = true,
    val showMediaInNotif: Boolean = true,
    val showCallsInNotif: Boolean = true,
    val selectedCityName: String = "Toshkent"
)

enum class TranslateLang(val code: String, val labelUz: String) {
    UZ("uz", "O‘zbekcha"),
    EN("en", "Inglizcha"),
    RU("ru", "Ruscha"),
    TR("tr", "Turkcha"),
    AR("ar", "Arabcha")
}

sealed interface AiUiState {
    data object Idle : AiUiState
    data object Loading : AiUiState
    data class Streaming(val text: String) : AiUiState
    data class Success(val text: String) : AiUiState
    data class Error(val message: String) : AiUiState
}

data class ChatEntry(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val isStreaming: Boolean = false
)
