package com.example

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.speech.RecognizerIntent
import androidx.core.content.ContextCompat
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SmartButton
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SmartButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ai.configureAppCheck
import com.example.model.IslandActivity
import com.example.model.IslandMode
import com.example.model.MainTab
import com.example.model.UzbekistanCities
import com.example.ui.MainViewModel
import com.example.ui.components.IslandCallbacks
import com.example.ui.screens.AiStudioScreen
import com.example.ui.screens.IslandHomeScreen
import com.example.ui.screens.ModulesScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.DynamicIslandTheme
import java.util.Locale

class MainActivity : ComponentActivity() {
    private var mainViewModelRef: MainViewModel? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configure Firebase App Check with launch intent before UI or ViewModel creation.
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        setContent {
            val vm: MainViewModel = viewModel()
            mainViewModelRef = vm
            val settings by vm.settings.collectAsStateWithLifecycle()

            DynamicIslandTheme(
                darkTheme = settings.nightMode,
                accentColor = settings.accentPreset.color
            ) {
                DynamicIslandApp(
                    vm = vm,
                    onOpenOverlaySettings = { openOverlayPermissionSettings() },
                    onOpenNotifSettings = { openNotificationListenerSettings() }
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        mainViewModelRef?.refreshPermissions()
    }

    private fun openOverlayPermissionSettings() {
        val intent = Intent(
            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
            Uri.parse("package:$packageName")
        )
        runCatching { startActivity(intent) }
    }

    private fun openNotificationListenerSettings() {
        runCatching { startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)) }
    }
}

@Composable
private fun DynamicIslandApp(
    vm: MainViewModel,
    onOpenOverlaySettings: () -> Unit,
    onOpenNotifSettings: () -> Unit
) {
    val selectedTab by vm.selectedTab.collectAsStateWithLifecycle()
    val mode by vm.islandMode.collectAsStateWithLifecycle()
    val activity by vm.activeActivity.collectAsStateWithLifecycle()
    val secondaryBubble by vm.secondaryBubble.collectAsStateWithLifecycle()
    val settings by vm.settings.collectAsStateWithLifecycle()
    val battery by vm.batteryState.collectAsStateWithLifecycle()
    val connectivity by vm.connectivityState.collectAsStateWithLifecycle()
    val notifications by vm.capturedNotifications.collectAsStateWithLifecycle()
    val hasOverlay by vm.hasOverlayPermission.collectAsStateWithLifecycle()
    val hasNotif by vm.hasNotifPermission.collectAsStateWithLifecycle()
    val overlayRunning by vm.overlayRunning.collectAsStateWithLifecycle()
    val weatherState by vm.weatherState.collectAsStateWithLifecycle()
    val downloads by vm.downloads.collectAsStateWithLifecycle()
    val downloadFeedback by vm.downloadFeedback.collectAsStateWithLifecycle()
    val compassAzimuth by vm.compassAzimuth.collectAsStateWithLifecycle()
    val torchOn by vm.torchOn.collectAsStateWithLifecycle()
    val clipboardText by vm.clipboardText.collectAsStateWithLifecycle()
    val smartHomeDevices by vm.smartHomeDevices.collectAsStateWithLifecycle()
    val chatHistory by vm.chatHistory.collectAsStateWithLifecycle()
    val assistantState by vm.assistantState.collectAsStateWithLifecycle()
    val translateState by vm.translateState.collectAsStateWithLifecycle()
    val sourceLang by vm.sourceLang.collectAsStateWithLifecycle()
    val targetLang by vm.targetLang.collectAsStateWithLifecycle()

    val context = androidx.compose.ui.platform.LocalContext.current
    val notifPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) {
        vm.toggleOverlayService()
    }

    var pendingVoiceCallback by remember { mutableStateOf<((String) -> Unit)?>(null) }
    val voiceLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val matches = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            val spoken = matches?.firstOrNull()
            if (!spoken.isNullOrBlank()) pendingVoiceCallback?.invoke(spoken)
        }
        pendingVoiceCallback = null
    }

    if (selectedTab != MainTab.ISLAND) {
        BackHandler { vm.selectTab(MainTab.ISLAND) }
    }

    val callbacks = remember(vm) {
        IslandCallbacks(
            onToggleMusic = { vm.toggleMusicPlayPause() },
            onPrevTrack = { vm.prevTrack() },
            onNextTrack = { vm.nextTrack() },
            onSeekMusic = { vm.seekMusic(it) },
            onAcceptCall = { vm.acceptCall() },
            onDeclineCall = { vm.declineOrEndCall() },
            onToggleMute = { vm.toggleCallMute() },
            onToggleTimer = { vm.toggleTimerRunning() },
            onResetTimer = { vm.resetTimer() },
            onToggleVoice = { vm.toggleVoiceRecording() },
            onTranslateClipboard = { text ->
                vm.selectTab(MainTab.AI)
                vm.translateText(text, pushToIsland = true)
            }
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 0.dp
                    ) {
                        MainTab.entries.forEach { tab ->
                            val selected = selectedTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { vm.selectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = tabIcon(tab, selected),
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = settings.accentPreset.color,
                                    selectedTextColor = settings.accentPreset.color,
                                    indicatorColor = settings.accentPreset.color.copy(alpha = 0.16f)
                                ),
                                modifier = Modifier.testTag("nav_${tab.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                        MainTab.entries.forEach { tab ->
                            val selected = selectedTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { vm.selectTab(tab) },
                                icon = { Icon(tabIcon(tab, selected), contentDescription = tab.label) },
                                label = { Text(tab.label) }
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    Crossfade(targetState = selectedTab, label = "tab_crossfade") { tab ->
                        when (tab) {
                            MainTab.ISLAND -> IslandHomeScreen(
                                mode = mode,
                                activity = activity,
                                secondaryBubble = secondaryBubble,
                                settings = settings,
                                battery = battery,
                                hasOverlayPermission = hasOverlay,
                                hasNotifPermission = hasNotif,
                                overlayRunning = overlayRunning,
                                clipboardText = clipboardText,
                                onSetMode = vm::setIslandMode,
                                onToggleDual = vm::toggleDualActivity,
                                onToggleNowBar = vm::toggleNowBarStyle,
                                onToggleNotchStyle = {
                                    vm.updateSettings { s ->
                                        val next = if (s.cutoutStyle == com.example.model.CutoutStyle.WATERDROP_NOTCH)
                                            com.example.model.CutoutStyle.PUNCH_HOLE
                                        else
                                            com.example.model.CutoutStyle.WATERDROP_NOTCH
                                        s.copy(cutoutStyle = next, nowBarStyle = false)
                                    }
                                },
                                onIslandTap = vm::onIslandTap,
                                onIslandLongPress = vm::onIslandLongPress,
                                onIslandSwipeUp = vm::onIslandSwipeUp,
                                onRequestOverlayPermission = onOpenOverlaySettings,
                                onRequestNotifPermission = onOpenNotifSettings,
                                onToggleOverlayService = {
                                    if (!overlayRunning &&
                                        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                        ContextCompat.checkSelfPermission(
                                            context,
                                            Manifest.permission.POST_NOTIFICATIONS
                                        ) != PackageManager.PERMISSION_GRANTED
                                    ) {
                                        notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    } else {
                                        vm.toggleOverlayService()
                                    }
                                },
                                onLaunchActivity = { vm.launchActivity(it, IslandMode.EXPANDED) },
                                onTriggerAlert = vm::triggerSystemAlert,
                                onPushBattery = vm::pushBatteryToIsland,
                                onPushWeather = vm::pushWeatherToIsland,
                                onPushCompass = vm::pushCompassToIsland,
                                onPushSpeed = vm::pushNetworkSpeedToIsland,
                                callbacks = callbacks
                            )

                            MainTab.MODULES -> ModulesScreen(
                                notifications = notifications,
                                hasNotifPermission = hasNotif,
                                battery = battery,
                                connectivity = connectivity,
                                weatherState = weatherState,
                                selectedCityName = settings.selectedCityName,
                                downloads = downloads,
                                downloadFeedback = downloadFeedback,
                                compassAzimuth = compassAzimuth,
                                compassCardinal = vm.telemetry.cardinalDirectionUz(compassAzimuth),
                                torchOn = torchOn,
                                clipboardText = clipboardText,
                                smartHomeDevices = smartHomeDevices,
                                accentColor = settings.accentPreset.color,
                                onRequestNotifPermission = onOpenNotifSettings,
                                onClearNotifications = vm::clearNotifications,
                                onShowNotificationInIsland = { n ->
                                    vm.launchActivity(
                                        IslandActivity.Notification(
                                            n.appName,
                                            n.title,
                                            n.text,
                                            n.packageName,
                                            n.timeLabel
                                        )
                                    )
                                    vm.selectTab(MainTab.ISLAND)
                                },
                                onPushBatteryToIsland = {
                                    vm.pushBatteryToIsland()
                                    vm.selectTab(MainTab.ISLAND)
                                },
                                onSelectCity = vm::selectCity,
                                onRefreshWeather = {
                                    val city = UzbekistanCities.find { it.name == settings.selectedCityName }
                                        ?: UzbekistanCities.first()
                                    vm.fetchWeather(city)
                                },
                                onPushWeatherToIsland = {
                                    vm.pushWeatherToIsland()
                                    vm.selectTab(MainTab.ISLAND)
                                },
                                onStartDownload = vm::startDownload,
                                onRemoveDownload = vm::removeDownload,
                                onPushSpeedToIsland = {
                                    vm.pushNetworkSpeedToIsland()
                                    vm.selectTab(MainTab.ISLAND)
                                },
                                onPushCompassToIsland = {
                                    vm.pushCompassToIsland()
                                    vm.selectTab(MainTab.ISLAND)
                                },
                                onToggleFlashlight = vm::toggleFlashlight,
                                onPushClipboardToIsland = {
                                    vm.launchActivity(
                                        IslandActivity.Clipboard(
                                            clipboardText ?: "Nusxalangan matn mavjud emas"
                                        )
                                    )
                                    vm.selectTab(MainTab.ISLAND)
                                },
                                onToggleSmartHome = vm::toggleSmartHomeDevice
                            )

                            MainTab.AI -> AiStudioScreen(
                                chatHistory = chatHistory,
                                assistantState = assistantState,
                                translateState = translateState,
                                sourceLang = sourceLang,
                                targetLang = targetLang,
                                clipboardText = clipboardText,
                                accentColor = settings.accentPreset.color,
                                onSendPrompt = vm::sendAssistantPrompt,
                                onClearChat = vm::clearChat,
                                onSelectSourceLang = vm::setSourceLang,
                                onSelectTargetLang = vm::setTargetLang,
                                onSwapLangs = vm::swapLanguages,
                                onTranslate = vm::translateText,
                                onCopyText = vm::copyToClipboard,
                                onStartVoiceInput = { callback ->
                                    pendingVoiceCallback = callback
                                    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                        putExtra(
                                            RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                                            RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                                        )
                                        putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale("uz", "UZ").toLanguageTag())
                                        putExtra(RecognizerIntent.EXTRA_PROMPT, "Savolingizni ayting")
                                    }
                                    runCatching { voiceLauncher.launch(intent) }
                                }
                            )

                            MainTab.SETTINGS -> SettingsScreen(
                                settings = settings,
                                activeActivity = activity,
                                hasOverlayPermission = hasOverlay,
                                hasNotifPermission = hasNotif,
                                onUpdateSettings = vm::updateSettings,
                                onToggleApp = vm::toggleAppSelection,
                                onRequestOverlayPermission = onOpenOverlaySettings,
                                onRequestNotifPermission = onOpenNotifSettings
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun tabIcon(tab: MainTab, selected: Boolean) = when (tab) {
    MainTab.ISLAND -> if (selected) Icons.Rounded.SmartButton else Icons.Outlined.SmartButton
    MainTab.MODULES -> if (selected) Icons.Rounded.GridView else Icons.Outlined.GridView
    MainTab.AI -> if (selected) Icons.Rounded.AutoAwesome else Icons.Outlined.AutoAwesome
    MainTab.SETTINGS -> if (selected) Icons.Rounded.Settings else Icons.Outlined.Settings
}
