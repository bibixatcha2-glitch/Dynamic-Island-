package com.example.ui

import android.app.Application
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.provider.Settings
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.GeminiAiRepository
import com.example.data.DownloadTracker
import com.example.data.IslandPreferences
import com.example.data.IslandStateBus
import com.example.data.SystemTelemetryMonitor
import com.example.data.WeatherClient
import com.example.model.AiUiState
import com.example.model.BatteryState
import com.example.model.CapturedNotification
import com.example.model.ChatEntry
import com.example.model.CityOption
import com.example.model.ConnectivityState
import com.example.model.DownloadItem
import com.example.model.IslandActivity
import com.example.model.IslandMode
import com.example.model.IslandSettings
import com.example.model.MainTab
import com.example.model.SecondaryBubble
import com.example.model.SmartHomeDevice
import com.example.model.SystemAlertKind
import com.example.model.TrackInfo
import com.example.model.TranslateLang
import com.example.model.UzbekistanCities
import com.example.model.WeatherUiState
import com.example.service.DynamicIslandOverlayService
import com.example.service.IslandNotificationListenerService
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

private const val TAG = "MainViewModel"

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val appContext = application.applicationContext
    private val preferences = IslandPreferences(appContext)
    val telemetry = SystemTelemetryMonitor(appContext)
    private val downloadTracker = DownloadTracker(appContext)
    private val aiRepository = GeminiAiRepository()

    val islandMode: StateFlow<IslandMode> = IslandStateBus.mode
    val activeActivity: StateFlow<IslandActivity> = IslandStateBus.activity
    val secondaryBubble: StateFlow<SecondaryBubble?> = IslandStateBus.secondaryBubble
    val settings: StateFlow<IslandSettings> = preferences.settings
    val capturedNotifications: StateFlow<List<CapturedNotification>> = IslandStateBus.notifications
    val batteryState: StateFlow<BatteryState> = IslandStateBus.battery
    val connectivityState: StateFlow<ConnectivityState> = IslandStateBus.connectivity
    val clipboardText: StateFlow<String?> = IslandStateBus.clipboardText
    val overlayRunning: StateFlow<Boolean> = IslandStateBus.overlayRunning
    val compassAzimuth: StateFlow<Int> = telemetry.azimuthDeg
    val torchOn: StateFlow<Boolean> = telemetry.torchOn

    private val _selectedTab = MutableStateFlow(MainTab.ISLAND)
    val selectedTab: StateFlow<MainTab> = _selectedTab.asStateFlow()

    private val _hasOverlayPermission = MutableStateFlow(false)
    val hasOverlayPermission: StateFlow<Boolean> = _hasOverlayPermission.asStateFlow()

    private val _hasNotifPermission = MutableStateFlow(false)
    val hasNotifPermission: StateFlow<Boolean> = _hasNotifPermission.asStateFlow()

    private val _weatherState = MutableStateFlow<WeatherUiState>(WeatherUiState.Loading)
    val weatherState: StateFlow<WeatherUiState> = _weatherState.asStateFlow()

    private val _downloads = MutableStateFlow<List<DownloadItem>>(emptyList())
    val downloads: StateFlow<List<DownloadItem>> = _downloads.asStateFlow()

    private val _downloadFeedback = MutableStateFlow<String?>(null)
    val downloadFeedback: StateFlow<String?> = _downloadFeedback.asStateFlow()

    private val _ramFreePercent = MutableStateFlow(64)
    val ramFreePercent: StateFlow<Int> = _ramFreePercent.asStateFlow()

    private val _smartHomeDevices = MutableStateFlow(
        listOf(
            SmartHomeDevice("light", "Mehmonxona chirog‘i", "Yorug‘lik", true, "78% iliq"),
            SmartHomeDevice("ac", "Konditsioner", "Harorat", true, "22°C sovutish"),
            SmartHomeDevice("tv", "Smart TV", "Media", false, "Kutish rejimida"),
            SmartHomeDevice("lock", "Asosiy eshik", "Xavfsizlik", true, "Qulflangan")
        )
    )
    val smartHomeDevices: StateFlow<List<SmartHomeDevice>> = _smartHomeDevices.asStateFlow()

    // AI Assistant state
    private val _chatHistory = MutableStateFlow<List<ChatEntry>>(emptyList())
    val chatHistory: StateFlow<List<ChatEntry>> = _chatHistory.asStateFlow()

    private val _assistantState = MutableStateFlow<AiUiState>(AiUiState.Idle)
    val assistantState: StateFlow<AiUiState> = _assistantState.asStateFlow()

    // Live Translate state
    private val _translateState = MutableStateFlow<AiUiState>(AiUiState.Idle)
    val translateState: StateFlow<AiUiState> = _translateState.asStateFlow()

    private val _sourceLang = MutableStateFlow(TranslateLang.UZ)
    val sourceLang: StateFlow<TranslateLang> = _sourceLang.asStateFlow()

    private val _targetLang = MutableStateFlow(TranslateLang.EN)
    val targetLang: StateFlow<TranslateLang> = _targetLang.asStateFlow()

    private var alertAutoCollapseJob: Job? = null

    init {
        IslandStateBus.updateSettings(preferences.settings.value)
        telemetry.start()
        refreshPermissions()
        refreshDownloads()
        val initialCity = UzbekistanCities.find { it.name == preferences.settings.value.selectedCityName }
            ?: UzbekistanCities.first()
        fetchWeather(initialCity)
        startLiveTickers()
    }

    private fun startLiveTickers() {
        viewModelScope.launch {
            while (isActive) {
                delay(1000L)
                tickActiveActivity()
                if (activeActivity.value is IslandActivity.Compass) {
                    val deg = telemetry.azimuthDeg.value
                    IslandStateBus.setActivity(
                        IslandActivity.Compass(deg, telemetry.cardinalDirectionUz(deg))
                    )
                }
            }
        }
        viewModelScope.launch {
            while (isActive) {
                delay(1600L)
                val net = telemetry.sampleNetworkSpeed()
                _ramFreePercent.value = telemetry.readRamFreePercent()
                if (activeActivity.value is IslandActivity.NetworkSpeed) {
                    IslandStateBus.setActivity(
                        IslandActivity.NetworkSpeed(net.downKbps, net.upKbps, net.networkType)
                    )
                }
                refreshDownloads()
            }
        }
    }

    private fun tickActiveActivity() {
        when (val current = activeActivity.value) {
            is IslandActivity.Music -> {
                if (current.track.isPlaying) {
                    val nextPos = (current.track.positionSec + 1) % current.track.durationSec.coerceAtLeast(1)
                    IslandStateBus.setActivity(current.copy(track = current.track.copy(positionSec = nextPos)))
                }
            }
            is IslandActivity.Call -> {
                if (!current.isIncoming) {
                    IslandStateBus.setActivity(current.copy(durationSec = current.durationSec + 1))
                }
            }
            is IslandActivity.Timer -> {
                if (current.isRunning) {
                    val next = if (current.isStopwatch) {
                        current.remainingSec + 1
                    } else {
                        (current.remainingSec - 1).coerceAtLeast(0)
                    }
                    IslandStateBus.setActivity(
                        current.copy(
                            remainingSec = next,
                            isRunning = current.isStopwatch || next > 0
                        )
                    )
                    if (!current.isStopwatch && next == 0) {
                        telemetry.triggerHaptic(heavy = true)
                    }
                }
            }
            is IslandActivity.VoiceRecord -> {
                if (current.isRecording) {
                    val pulse = 0.28f + ((current.durationSec * 37) % 60) / 100f
                    IslandStateBus.setActivity(
                        current.copy(durationSec = current.durationSec + 1, amplitude = pulse)
                    )
                }
            }
            is IslandActivity.GamingMode -> {
                IslandStateBus.setActivity(
                    current.copy(
                        durationSec = current.durationSec + 1,
                        ramFreePercent = _ramFreePercent.value,
                        tempC = batteryState.value.temperatureC
                    )
                )
            }
            else -> Unit
        }
    }

    fun selectTab(tab: MainTab) {
        _selectedTab.value = tab
        if (tab == MainTab.MODULES) {
            telemetry.startCompass()
            refreshDownloads()
        } else if (activeActivity.value !is IslandActivity.Compass) {
            telemetry.stopCompass()
        }
    }

    fun refreshPermissions() {
        _hasOverlayPermission.value = Settings.canDrawOverlays(appContext)
        _hasNotifPermission.value = IslandNotificationListenerService.isEnabled(appContext)
    }

    fun toggleOverlayService() {
        refreshPermissions()
        if (!_hasOverlayPermission.value) return
        val running = overlayRunning.value
        if (running) {
            DynamicIslandOverlayService.stop(appContext)
            preferences.update { it.copy(overlayEnabled = false) }
        } else {
            DynamicIslandOverlayService.start(appContext)
            preferences.update { it.copy(overlayEnabled = true) }
        }
        telemetry.triggerHaptic()
    }

    fun setIslandMode(mode: IslandMode) {
        alertAutoCollapseJob?.cancel()
        IslandStateBus.setMode(mode)
        telemetry.triggerHaptic(heavy = mode == IslandMode.EXPANDED)
    }

    fun onIslandTap() {
        val current = islandMode.value
        val next = when (current) {
            IslandMode.HIDDEN -> IslandMode.COMPACT
            IslandMode.MINIMAL -> IslandMode.COMPACT
            IslandMode.COMPACT -> IslandMode.EXPANDED
            IslandMode.EXPANDED -> IslandMode.COMPACT
        }
        setIslandMode(next)
    }

    fun onIslandLongPress() {
        setIslandMode(IslandMode.EXPANDED)
    }

    fun onIslandSwipeUp() {
        if (islandMode.value == IslandMode.EXPANDED) {
            setIslandMode(IslandMode.COMPACT)
        }
    }

    fun toggleDualActivity() {
        val current = secondaryBubble.value
        if (current != null) {
            IslandStateBus.setSecondaryBubble(null)
        } else {
            IslandStateBus.setSecondaryBubble(
                SecondaryBubble(
                    label = "02:45",
                    activityType = "timer",
                    accentHex = 0xFFF59E0B
                )
            )
            if (islandMode.value == IslandMode.HIDDEN) {
                IslandStateBus.setMode(IslandMode.COMPACT)
            }
        }
        telemetry.triggerHaptic()
    }

    fun toggleNowBarStyle(enabled: Boolean) {
        preferences.update { it.copy(nowBarStyle = enabled) }
        telemetry.triggerHaptic()
    }

    fun updateSettings(transform: (IslandSettings) -> IslandSettings) {
        preferences.update(transform)
    }

    fun toggleAppSelection(packageName: String) {
        preferences.update { s ->
            val updated = if (packageName in s.selectedApps) {
                s.selectedApps - packageName
            } else {
                s.selectedApps + packageName
            }
            s.copy(selectedApps = updated)
        }
    }

    fun launchActivity(activity: IslandActivity, mode: IslandMode = IslandMode.EXPANDED) {
        alertAutoCollapseJob?.cancel()
        if (activity is IslandActivity.Compass) {
            telemetry.startCompass()
        } else if (selectedTab.value != MainTab.MODULES) {
            telemetry.stopCompass()
        }
        IslandStateBus.setActivity(activity, mode)
        telemetry.triggerHaptic()
    }

    fun triggerSystemAlert(kind: SystemAlertKind) {
        val (title, subtitle) = when (kind) {
            SystemAlertKind.FACE_UNLOCK -> "Face Unlock" to "Qurilma muvaffaqiyatli ochildi"
            SystemAlertKind.NFC_PAY -> "NFC To‘lov" to "To‘lov tasdiqlandi • 48 000 so‘m"
            SystemAlertKind.BLUETOOTH_BUDS -> (batteryState.value.bluetoothDeviceName ?: "Galaxy Buds Pro") to "Ulandi • Batareya 92%"
            SystemAlertKind.CHARGING -> "Zaryad ${batteryState.value.level}%" to batteryState.value.chargingSource
            SystemAlertKind.PRIVACY_CAMERA -> "Kamera faol" to "Maxfiylik indikatori yoqildi"
            SystemAlertKind.PRIVACY_MIC -> "Mikrofon faol" to "Ovoz yozuvchi ilova ishlatmoqda"
            SystemAlertKind.SILENT_ON -> "Jim rejim" to "Bildirishnomalar ovozsiz"
            SystemAlertKind.FOCUS_ON -> "Fokus rejimi" to "Diqqatni jamlash yoqildi"
            SystemAlertKind.QUICK_SHARE -> "Quick Share" to "Fayl yuborilmoqda • 84%"
            SystemAlertKind.SMART_VIEW -> "Smart View" to "Ekran TV ga uzatilmoqda"
            SystemAlertKind.WIFI_CHANGED -> connectivityState.value.networkType to if (connectivityState.value.isOnline) "Tarmoqqa ulangan" else "Aloqa uzildi"
            SystemAlertKind.ALARM -> "Budilnik" to "Ertaga 07:00 • 8 soat 15 daq qoldi"
        }
        IslandStateBus.setActivity(
            IslandActivity.SystemAlert(kind, title, subtitle),
            IslandMode.EXPANDED
        )
        telemetry.triggerHaptic(heavy = kind == SystemAlertKind.NFC_PAY)

        alertAutoCollapseJob?.cancel()
        alertAutoCollapseJob = viewModelScope.launch {
            delay(3600L)
            if (activeActivity.value is IslandActivity.SystemAlert) {
                IslandStateBus.setMode(IslandMode.COMPACT)
            }
        }
    }

    // Music Controls
    fun toggleMusicPlayPause() {
        val current = activeActivity.value as? IslandActivity.Music ?: return
        IslandStateBus.setActivity(
            current.copy(track = current.track.copy(isPlaying = !current.track.isPlaying))
        )
        telemetry.triggerHaptic()
    }

    fun seekMusic(positionSec: Int) {
        val current = activeActivity.value as? IslandActivity.Music ?: return
        IslandStateBus.setActivity(
            current.copy(track = current.track.copy(positionSec = positionSec.coerceIn(0, current.track.durationSec)))
        )
    }

    fun nextTrack() {
        val current = activeActivity.value as? IslandActivity.Music ?: return
        val tracks = demoTracks
        val idx = tracks.indexOfFirst { it.title == current.track.title }
        val next = tracks[(idx + 1) % tracks.size]
        IslandStateBus.setActivity(current.copy(track = next.copy(isPlaying = true)))
        telemetry.triggerHaptic()
    }

    fun prevTrack() {
        val current = activeActivity.value as? IslandActivity.Music ?: return
        val tracks = demoTracks
        val idx = tracks.indexOfFirst { it.title == current.track.title }
        val prev = tracks[(idx - 1 + tracks.size) % tracks.size]
        IslandStateBus.setActivity(current.copy(track = prev.copy(isPlaying = true)))
        telemetry.triggerHaptic()
    }

    // Call Controls
    fun acceptCall() {
        val current = activeActivity.value as? IslandActivity.Call ?: return
        IslandStateBus.setActivity(current.copy(isIncoming = false, durationSec = 0))
        telemetry.triggerHaptic()
    }

    fun declineOrEndCall() {
        IslandStateBus.setActivity(IslandActivity.Music(demoTracks.first()), IslandMode.COMPACT)
        telemetry.triggerHaptic(heavy = true)
    }

    fun toggleCallMute() {
        val current = activeActivity.value as? IslandActivity.Call ?: return
        IslandStateBus.setActivity(current.copy(isMuted = !current.isMuted))
    }

    // Timer Controls
    fun toggleTimerRunning() {
        val current = activeActivity.value as? IslandActivity.Timer ?: return
        IslandStateBus.setActivity(current.copy(isRunning = !current.isRunning))
        telemetry.triggerHaptic()
    }

    fun resetTimer() {
        val current = activeActivity.value as? IslandActivity.Timer ?: return
        IslandStateBus.setActivity(
            current.copy(
                remainingSec = if (current.isStopwatch) 0 else current.totalSec,
                isRunning = false
            )
        )
    }

    // Voice Recording toggle
    fun toggleVoiceRecording() {
        val current = activeActivity.value as? IslandActivity.VoiceRecord ?: return
        IslandStateBus.setActivity(current.copy(isRecording = !current.isRecording))
        telemetry.triggerHaptic()
    }

    // Weather (Real Open-Meteo API)
    fun selectCity(city: CityOption) {
        preferences.update { it.copy(selectedCityName = city.name) }
        fetchWeather(city)
    }

    fun fetchWeather(city: CityOption) {
        viewModelScope.launch {
            _weatherState.value = WeatherUiState.Loading
            try {
                val res = WeatherClient.api.getForecast(city.lat, city.lon)
                val curr = res.current ?: throw IllegalStateException("Bo‘sh javob keldi")
                val rainProb = res.hourly?.precipitationProbability?.firstOrNull() ?: 0
                val nowStr = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
                val condition = WeatherClient.weatherCodeToUzbek(curr.weatherCode)
                _weatherState.value = WeatherUiState.Success(
                    city = city.name,
                    temperatureC = curr.temperature2m.toInt(),
                    apparentTempC = curr.apparentTemperature.toInt(),
                    humidity = curr.humidity,
                    windKmh = curr.windSpeed.toInt(),
                    rainChance = rainProb,
                    conditionUz = condition,
                    weatherCode = curr.weatherCode,
                    updatedTime = nowStr
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Weather fetch failed", e)
                _weatherState.value = WeatherUiState.Error(
                    "Ob-havo yuklanmadi. Internet ulanishini tekshiring."
                )
            }
        }
    }

    fun pushWeatherToIsland() {
        val w = _weatherState.value as? WeatherUiState.Success ?: return
        launchActivity(
            IslandActivity.Weather(
                city = w.city,
                tempC = w.temperatureC,
                conditionUz = w.conditionUz,
                windKmh = w.windKmh,
                rainChance = w.rainChance
            )
        )
    }

    // Downloads (Real Android DownloadManager)
    fun refreshDownloads() {
        val list = downloadTracker.queryDownloads()
        _downloads.value = list
    }

    fun startDownload(url: String, title: String) {
        val res = downloadTracker.enqueueDownload(url, title)
        res.onSuccess {
            _downloadFeedback.value = "Yuklama navbatga qo‘shildi"
            refreshDownloads()
            launchActivity(
                IslandActivity.Download(
                    title = title.ifBlank { "Fayl" },
                    progressPercent = 0,
                    speedLabel = "Boshlanmoqda",
                    etaLabel = "Android DM"
                )
            )
        }.onFailure { err ->
            _downloadFeedback.value = err.localizedMessage ?: "Havola noto‘g‘ri"
        }
    }

    fun removeDownload(id: Long) {
        downloadTracker.remove(id)
        refreshDownloads()
    }

    fun clearDownloadFeedback() {
        _downloadFeedback.value = null
    }

    // Notifications
    fun clearNotifications() {
        IslandStateBus.clearNotifications()
    }

    fun pushBatteryToIsland() {
        val b = batteryState.value
        launchActivity(
            IslandActivity.Battery(
                level = b.level,
                isCharging = b.isCharging,
                chargingSource = b.chargingSource,
                remainingMinutes = b.remainingMinutes,
                temperatureC = b.temperatureC
            )
        )
    }

    fun pushCompassToIsland() {
        telemetry.startCompass()
        val deg = telemetry.azimuthDeg.value
        launchActivity(IslandActivity.Compass(deg, telemetry.cardinalDirectionUz(deg)))
    }

    fun pushNetworkSpeedToIsland() {
        val n = telemetry.sampleNetworkSpeed()
        launchActivity(IslandActivity.NetworkSpeed(n.downKbps, n.upKbps, n.networkType))
    }

    fun toggleFlashlight() {
        val ok = telemetry.toggleFlashlight()
        if (ok) {
            val isOn = telemetry.torchOn.value
            IslandStateBus.setActivity(
                IslandActivity.SystemAlert(
                    SystemAlertKind.PRIVACY_CAMERA,
                    if (isOn) "Chiroq yoqildi" else "Chiroq o‘chirildi",
                    "Flash Alert / Tezkor chiroq"
                ),
                IslandMode.COMPACT
            )
            telemetry.triggerHaptic()
        }
    }

    fun toggleSmartHomeDevice(deviceId: String) {
        _smartHomeDevices.value = _smartHomeDevices.value.map { d ->
            if (d.id == deviceId) d.copy(isOn = !d.isOn) else d
        }
        telemetry.triggerHaptic()
    }

    fun copyToClipboard(text: String) {
        val cm = appContext.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(ClipData.newPlainText("Dynamic Island", text))
        IslandStateBus.setClipboard(text)
    }

    // AI Assistant (Firebase AI Logic streaming!)
    fun sendAssistantPrompt(prompt: String, pushToIsland: Boolean = false) {
        val clean = prompt.trim()
        if (clean.isEmpty()) return
        val userEntry = ChatEntry(id = UUID.randomUUID().toString(), isUser = true, text = clean)
        val botId = UUID.randomUUID().toString()
        _chatHistory.value = _chatHistory.value + userEntry + ChatEntry(botId, false, "", isStreaming = true)
        _assistantState.value = AiUiState.Loading
        if (pushToIsland) {
            IslandStateBus.setActivity(
                IslandActivity.AiReply("AI Yordamchi", "Javob tayyorlanmoqda...", isLoading = true),
                IslandMode.EXPANDED
            )
        }

        viewModelScope.launch {
            try {
                val result = aiRepository.streamAssistantReply(clean) { partial ->
                    _assistantState.value = AiUiState.Streaming(partial)
                    _chatHistory.value = _chatHistory.value.map {
                        if (it.id == botId) it.copy(text = partial, isStreaming = true) else it
                    }
                    if (pushToIsland) {
                        IslandStateBus.setActivity(
                            IslandActivity.AiReply("AI Yordamchi", partial, isLoading = true)
                        )
                    }
                }
                if (result.isBlank()) {
                    throw IllegalStateException("AI bo‘sh javob qaytardi.")
                }
                _assistantState.value = AiUiState.Success(result)
                _chatHistory.value = _chatHistory.value.map {
                    if (it.id == botId) it.copy(text = result, isStreaming = false) else it
                }
                if (pushToIsland) {
                    IslandStateBus.setActivity(IslandActivity.AiReply("AI Yordamchi", result, isLoading = false))
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI assistant timed out", e)
                val msg = "So‘rov vaqti tugadi. Qayta urinib ko‘ring."
                _assistantState.value = AiUiState.Error(msg)
                _chatHistory.value = _chatHistory.value.filterNot { it.id == botId }
                if (pushToIsland) IslandStateBus.setActivity(IslandActivity.AiReply("Xatolik", msg))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI assistant error", e)
                val msg = e.localizedMessage ?: "AI xizmatida xatolik yuz berdi."
                _assistantState.value = AiUiState.Error(msg)
                _chatHistory.value = _chatHistory.value.filterNot { it.id == botId }
                if (pushToIsland) IslandStateBus.setActivity(IslandActivity.AiReply("Xatolik", msg))
            }
        }
    }

    fun clearChat() {
        _chatHistory.value = emptyList()
        _assistantState.value = AiUiState.Idle
    }

    // Live Translate (Firebase AI Logic streaming!)
    fun setSourceLang(lang: TranslateLang) {
        _sourceLang.value = lang
    }

    fun setTargetLang(lang: TranslateLang) {
        _targetLang.value = lang
    }

    fun swapLanguages() {
        val prevSource = _sourceLang.value
        _sourceLang.value = _targetLang.value
        _targetLang.value = prevSource
        telemetry.triggerHaptic()
    }

    fun translateText(text: String, pushToIsland: Boolean = false) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        val from = _sourceLang.value.labelUz
        val to = _targetLang.value.labelUz
        _translateState.value = AiUiState.Loading
        if (pushToIsland) {
            IslandStateBus.setActivity(
                IslandActivity.AiReply("Tarjima ($from → $to)", "Tarjima qilinmoqda...", isLoading = true),
                IslandMode.EXPANDED
            )
        }
        viewModelScope.launch {
            try {
                val translated = aiRepository.streamTranslation(clean, from, to) { partial ->
                    _translateState.value = AiUiState.Streaming(partial)
                    if (pushToIsland) {
                        IslandStateBus.setActivity(
                            IslandActivity.AiReply("Tarjima ($from → $to)", partial, isLoading = true)
                        )
                    }
                }
                if (translated.isBlank()) throw IllegalStateException("Bo‘sh tarjima qaytdi.")
                _translateState.value = AiUiState.Success(translated)
                if (pushToIsland) {
                    IslandStateBus.setActivity(
                        IslandActivity.AiReply("Tarjima ($from → $to)", translated, isLoading = false)
                    )
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Translation timed out", e)
                _translateState.value = AiUiState.Error("Tarjima vaqti tugadi. Qayta urinib ko‘ring.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Translation error", e)
                _translateState.value = AiUiState.Error(e.localizedMessage ?: "Tarjima xatoligi.")
            }
        }
    }

    override fun onCleared() {
        telemetry.stop()
        super.onCleared()
    }

    companion object {
        val demoTracks = listOf(
            TrackInfo("Gravity", "Cosmic Waves", 215, 81, true),
            TrackInfo("Entropy", "Night Bloom", 221, 170, true),
            TrackInfo("Toshkent Kechasi", "Neon Horizon", 198, 42, true)
        )
    }
}
