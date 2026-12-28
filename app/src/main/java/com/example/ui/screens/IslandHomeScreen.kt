package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BluetoothAudio
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Cast
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Contactless
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SignalCellularAlt
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.SportsSoccer
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.TurnRight
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.BatteryState
import com.example.model.CutoutStyle
import com.example.model.IslandActivity
import com.example.model.IslandMode
import com.example.model.IslandSettings
import com.example.model.SecondaryBubble
import com.example.model.SystemAlertKind
import com.example.ui.MainViewModel
import com.example.ui.components.DynamicIslandView
import com.example.ui.components.IslandCallbacks
import com.example.ui.components.SamsungNowBarCard
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentCoral
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.AccentMagenta
import com.example.ui.theme.AccentMint
import com.example.ui.theme.AccentViolet
import com.example.ui.theme.JetBrainsMonoFontFamily

private data class LiveActivityLauncher(
    val id: String,
    val label: String,
    val subtitle: String,
    val icon: ImageVector,
    val color: Color,
    val onClick: () -> Unit
)

@Composable
fun IslandHomeScreen(
    mode: IslandMode,
    activity: IslandActivity,
    secondaryBubble: SecondaryBubble?,
    settings: IslandSettings,
    battery: BatteryState,
    hasOverlayPermission: Boolean,
    hasNotifPermission: Boolean,
    overlayRunning: Boolean,
    clipboardText: String?,
    onSetMode: (IslandMode) -> Unit,
    onToggleDual: () -> Unit,
    onToggleNowBar: (Boolean) -> Unit,
    onToggleNotchStyle: () -> Unit,
    onIslandTap: () -> Unit,
    onIslandLongPress: () -> Unit,
    onIslandSwipeUp: () -> Unit,
    onRequestOverlayPermission: () -> Unit,
    onRequestNotifPermission: () -> Unit,
    onToggleOverlayService: () -> Unit,
    onLaunchActivity: (IslandActivity) -> Unit,
    onTriggerAlert: (SystemAlertKind) -> Unit,
    onPushBattery: () -> Unit,
    onPushWeather: () -> Unit,
    onPushCompass: () -> Unit,
    onPushSpeed: () -> Unit,
    callbacks: IslandCallbacks,
    modifier: Modifier = Modifier
) {
    val accent = settings.accentPreset.color
    val launchers = listOf(
        LiveActivityLauncher("music", "Musiqa", "Trek va to‘lqin", Icons.Rounded.MusicNote, AccentViolet) {
            onLaunchActivity(IslandActivity.Music(MainViewModel.demoTracks.first()))
        },
        LiveActivityLauncher("call", "Qo‘ng‘iroq", "Kiruvchi qo‘ng‘iroq", Icons.Rounded.Call, AccentMint) {
            onLaunchActivity(IslandActivity.Call("Sardor Aliyev", "Mobil • HD Audio", isIncoming = true))
        },
        LiveActivityLauncher("timer", "Taymer", "03:00 hisoblagich", Icons.Rounded.Timer, AccentAmber) {
            onLaunchActivity(IslandActivity.Timer("Taymer", remainingSec = 180, totalSec = 180, isRunning = true))
        },
        LiveActivityLauncher("nav", "Navigatsiya", "Yo‘nalish va ETA", Icons.Rounded.TurnRight, AccentMint) {
            onLaunchActivity(IslandActivity.Navigation())
        },
        LiveActivityLauncher("voice", "Ovoz yozish", "Jonli mikrofon", Icons.Rounded.Mic, AccentCoral) {
            onLaunchActivity(IslandActivity.VoiceRecord(durationSec = 14, isRecording = true))
        },
        LiveActivityLauncher("sports", "Sport", "Jonli hisob 2:1", Icons.Rounded.SportsSoccer, AccentCyan) {
            onLaunchActivity(IslandActivity.Sports())
        },
        LiveActivityLauncher("delivery", "Yetkazish", "Kuryer yo‘lda", Icons.Rounded.LocalShipping, AccentAmber) {
            onLaunchActivity(IslandActivity.Delivery())
        },
        LiveActivityLauncher("gaming", "O‘yin rejimi", "RAM va harorat", Icons.Rounded.SportsEsports, AccentMagenta) {
            onLaunchActivity(IslandActivity.GamingMode(60, 0, 62, battery.temperatureC))
        },
        LiveActivityLauncher("battery", "Batareya", "${battery.level}% holati", Icons.Rounded.BatteryChargingFull, AccentMint, onPushBattery),
        LiveActivityLauncher("weather", "Ob-havo", "Jonli ma’lumot", Icons.Rounded.Cloud, AccentCyan, onPushWeather),
        LiveActivityLauncher("compass", "Kompas", "Real sensor", Icons.Rounded.Explore, AccentAmber, onPushCompass),
        LiveActivityLauncher("speed", "Internet", "Jonli tezlik", Icons.Rounded.Speed, AccentMint, onPushSpeed),
        LiveActivityLauncher("clipboard", "Clipboard", "Nusxalangan matn", Icons.Rounded.ContentPaste, AccentViolet) {
            onLaunchActivity(
                IslandActivity.Clipboard(
                    clipboardText ?: "Dynamic Island — Android uchun eng qulay interaktiv orolcha!"
                )
            )
        }
    )

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Dynamic Island",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = if (settings.nowBarStyle) "Samsung Now Bar rejimi faol"
                        else "Interaktiv qora orolcha studiyasi",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (overlayRunning) AccentMint.copy(alpha = 0.16f)
                    else MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.border(
                        1.dp,
                        if (overlayRunning) AccentMint.copy(alpha = 0.4f)
                        else MaterialTheme.colorScheme.outline,
                        RoundedCornerShape(16.dp)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(if (overlayRunning) AccentMint else MaterialTheme.colorScheme.onSurfaceVariant)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (overlayRunning) "Faol" else "Tayyor",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (overlayRunning) AccentMint else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Interactive Phone Top Stage (Hero Dynamic Island / Now Bar Preview)
        item {
            InteractiveIslandStage(
                mode = mode,
                activity = activity,
                secondaryBubble = secondaryBubble,
                settings = settings,
                batteryLevel = battery.level,
                onTap = onIslandTap,
                onLongPress = onIslandLongPress,
                onSwipeUp = onIslandSwipeUp,
                callbacks = callbacks
            )
        }

        // Mode Chips: Hidden, Minimal, Compact, Expanded, Dual Activity, Now Bar
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    ModePill(
                        label = stringResource(R.string.mode_hidden),
                        selected = !settings.nowBarStyle && mode == IslandMode.HIDDEN,
                        accent = accent,
                        testTag = "mode_hidden",
                        onClick = {
                            onToggleNowBar(false)
                            onSetMode(IslandMode.HIDDEN)
                        }
                    )
                }
                item {
                    ModePill(
                        label = stringResource(R.string.mode_minimal),
                        selected = !settings.nowBarStyle && mode == IslandMode.MINIMAL,
                        accent = accent,
                        testTag = "mode_minimal",
                        onClick = {
                            onToggleNowBar(false)
                            onSetMode(IslandMode.MINIMAL)
                        }
                    )
                }
                item {
                    ModePill(
                        label = stringResource(R.string.mode_compact),
                        selected = !settings.nowBarStyle && mode == IslandMode.COMPACT,
                        accent = accent,
                        testTag = "mode_compact",
                        onClick = {
                            onToggleNowBar(false)
                            onSetMode(IslandMode.COMPACT)
                        }
                    )
                }
                item {
                    ModePill(
                        label = stringResource(R.string.mode_expanded),
                        selected = !settings.nowBarStyle && mode == IslandMode.EXPANDED,
                        accent = accent,
                        testTag = "mode_expanded",
                        onClick = {
                            onToggleNowBar(false)
                            onSetMode(IslandMode.EXPANDED)
                        }
                    )
                }
                item {
                    ModePill(
                        label = stringResource(R.string.mode_dual),
                        selected = secondaryBubble != null,
                        accent = AccentAmber,
                        testTag = "mode_dual",
                        onClick = onToggleDual
                    )
                }
                item {
                    ModePill(
                        label = stringResource(R.string.mode_now_bar),
                        selected = settings.nowBarStyle,
                        accent = AccentCyan,
                        testTag = "mode_now_bar",
                        onClick = { onToggleNowBar(!settings.nowBarStyle) }
                    )
                }
                item {
                    ModePill(
                        label = if (settings.cutoutStyle == CutoutStyle.WATERDROP_NOTCH) "Tomchi notch ✓" else "Tomchi notch",
                        selected = settings.cutoutStyle == CutoutStyle.WATERDROP_NOTCH,
                        accent = AccentMagenta,
                        testTag = "mode_waterdrop_notch",
                        onClick = onToggleNotchStyle
                    )
                }
            }
        }

        // System Overlay & Notification Listener Control Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(24.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(accent.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.Layers, null, tint = accent, modifier = Modifier.size(22.dp))
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Tizim bo‘ylab qatlam",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (hasOverlayPermission) "Ruxsat berilgan" else "Display Over Other Apps kerak",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        if (hasOverlayPermission) {
                            Button(
                                onClick = onToggleOverlayService,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (overlayRunning) AccentCoral else accent
                                ),
                                shape = RoundedCornerShape(14.dp),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                                modifier = Modifier.testTag("toggle_overlay_button")
                            ) {
                                Icon(Icons.Rounded.PowerSettingsNew, null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (overlayRunning) "O‘chirish" else "Yoqish")
                            }
                        } else {
                            Button(
                                onClick = onRequestOverlayPermission,
                                colors = ButtonDefaults.buttonColors(containerColor = accent),
                                shape = RoundedCornerShape(14.dp),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                                modifier = Modifier.testTag("grant_overlay_button")
                            ) {
                                Text(stringResource(R.string.perm_enable))
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .clickable(onClick = onRequestNotifPermission)
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(
                                imageVector = if (hasNotifPermission) Icons.Rounded.CheckCircle else Icons.Rounded.NotificationsActive,
                                contentDescription = null,
                                tint = if (hasNotifPermission) AccentMint else AccentAmber,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = stringResource(R.string.perm_notif_title),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (hasNotifPermission) "Ulangan — xabarlar kuzatilmoqda" else "Telegram, WhatsApp, Instagram uchun yoqing",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Text(
                            text = if (hasNotifPermission) stringResource(R.string.perm_granted) else stringResource(R.string.perm_enable),
                            style = MaterialTheme.typography.labelLarge,
                            color = if (hasNotifPermission) AccentMint else AccentAmber
                        )
                    }
                }
            }
        }

        // Transient System Alerts Strip
        item {
            SectionTitle("Tizim ogohlantirishlari", "Vaqtincha kattalashib, yana kichrayadi")
            Spacer(modifier = Modifier.height(8.dp))
            val alerts = listOf(
                Triple(SystemAlertKind.FACE_UNLOCK, Icons.Rounded.Face, AccentCyan),
                Triple(SystemAlertKind.NFC_PAY, Icons.Rounded.Contactless, AccentMint),
                Triple(SystemAlertKind.BLUETOOTH_BUDS, Icons.Rounded.BluetoothAudio, AccentCyan),
                Triple(SystemAlertKind.CHARGING, Icons.Rounded.BatteryChargingFull, AccentMint),
                Triple(SystemAlertKind.PRIVACY_CAMERA, Icons.Rounded.Videocam, AccentMint),
                Triple(SystemAlertKind.PRIVACY_MIC, Icons.Rounded.Mic, AccentAmber),
                Triple(SystemAlertKind.SILENT_ON, Icons.Rounded.DoNotDisturbOn, AccentCoral),
                Triple(SystemAlertKind.FOCUS_ON, Icons.Rounded.DoNotDisturbOn, AccentViolet),
                Triple(SystemAlertKind.QUICK_SHARE, Icons.Rounded.Share, AccentCyan),
                Triple(SystemAlertKind.SMART_VIEW, Icons.Rounded.Cast, AccentViolet),
                Triple(SystemAlertKind.WIFI_CHANGED, Icons.Rounded.Wifi, AccentMint),
                Triple(SystemAlertKind.ALARM, Icons.Rounded.Alarm, AccentAmber)
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(alerts, key = { it.first.name }) { (kind, icon, color) ->
                    Surface(
                        onClick = { onTriggerAlert(kind) },
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.testTag("alert_${kind.name.lowercase()}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(icon, null, tint = color, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = kind.labelUz,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        // Live Activities Grid (2 columns inside LazyColumn)
        item {
            SectionTitle("Jonli faoliyatlar", "Orolchaga chiqarish uchun bosing")
            Spacer(modifier = Modifier.height(10.dp))
            Column(
                modifier = Modifier.padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                launchers.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pair.forEach { item ->
                            val isSelected = activity.id == item.id
                            ActivityTileCard(
                                item = item,
                                selected = isSelected,
                                onClick = item.onClick,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        // Dynamic Island vs Samsung Now Bar Comparison Table
        item {
            ComparisonCard(modifier = Modifier.padding(horizontal = 20.dp))
        }
    }
}

@Composable
private fun InteractiveIslandStage(
    mode: IslandMode,
    activity: IslandActivity,
    secondaryBubble: SecondaryBubble?,
    settings: IslandSettings,
    batteryLevel: Int,
    onTap: () -> Unit,
    onLongPress: () -> Unit,
    onSwipeUp: () -> Unit,
    callbacks: IslandCallbacks
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_island_backdrop_1798434531766)
    } else null

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .height(276.dp)
            .clip(RoundedCornerShape(34.dp))
            .border(
                1.dp,
                Brush.linearGradient(
                    listOf(Color.White.copy(alpha = 0.25f), settings.accentPreset.color.copy(alpha = 0.35f))
                ),
                RoundedCornerShape(34.dp)
            )
    ) {
        AsyncImage(
            model = R.drawable.img_island_backdrop_1798434531766,
            contentDescription = stringResource(R.string.cd_island_backdrop),
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0x11000000), Color(0x660A0B0F), Color(0xCC0A0B0F))
                    )
                )
        )

        if (!settings.nowBarStyle) {
            val isNotch = settings.cutoutStyle == CutoutStyle.WATERDROP_NOTCH
            if (isNotch) {
                // Flush bezel-merged waterdrop / U-V notch layout
                Box(modifier = Modifier.fillMaxSize()) {
                    // Thin black top bezel rim matching hardware frame
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .background(Color.Black)
                            .align(Alignment.TopCenter)
                    )
                    // Status bar info placed cleanly left & right of the notch
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 10.dp)
                            .align(Alignment.TopCenter),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "09:41",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = if (mode == IslandMode.EXPANDED) Color.Transparent else Color.White
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Rounded.SignalCellularAlt,
                                null,
                                tint = if (mode == IslandMode.EXPANDED) Color.Transparent else Color.White,
                                modifier = Modifier.size(15.dp)
                            )
                            Icon(
                                Icons.Rounded.Wifi,
                                null,
                                tint = if (mode == IslandMode.EXPANDED) Color.Transparent else Color.White,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                "$batteryLevel%",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (mode == IslandMode.EXPANDED) Color.Transparent else Color.White
                            )
                        }
                    }
                    DynamicIslandView(
                        mode = mode,
                        activity = activity,
                        secondaryBubble = secondaryBubble,
                        settings = settings,
                        onTap = onTap,
                        onLongPress = onLongPress,
                        onSwipeUp = onSwipeUp,
                        callbacks = callbacks,
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 2.dp)
                    )
                }
            } else {
                // Top Status Bar + floating Punch-hole Dynamic Island
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = settings.yOffsetDp.coerceIn(6f, 24f).dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (mode != IslandMode.EXPANDED) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "09:41",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = Color.White
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.SignalCellularAlt, null, tint = Color.White, modifier = Modifier.size(15.dp))
                                Icon(Icons.Rounded.Wifi, null, tint = Color.White, modifier = Modifier.size(15.dp))
                                Text(
                                    "$batteryLevel%",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                    }
                    DynamicIslandView(
                        mode = mode,
                        activity = activity,
                        secondaryBubble = secondaryBubble,
                        settings = settings,
                        onTap = onTap,
                        onLongPress = onLongPress,
                        onSwipeUp = onSwipeUp,
                        callbacks = callbacks
                    )
                }
            }
        } else {
            // Samsung Now Bar (Lock Screen & AOD style)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 20.dp, bottom = 38.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "09:41",
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontSize = 48.sp,
                            fontFamily = JetBrainsMonoFontFamily
                        ),
                        color = Color.White
                    )
                    Text(
                        text = "Samsung Now Bar • Lock Screen & AOD",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.78f)
                    )
                }
                SamsungNowBarCard(
                    activity = activity,
                    accentColor = settings.accentPreset.color,
                    animate = !settings.batterySaver,
                    onTap = onTap,
                    callbacks = callbacks
                )
            }
        }

        // Gesture Hint Pill at bottom of stage
        Surface(
            color = Color(0x990A0B0F),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 10.dp)
        ) {
            Text(
                text = "Bosish: ochish  •  Uzoq bosish: kengaytirish  •  Tepaga surish: yopish",
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFFD5DAE8),
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
            )
        }
    }
}

@Composable
private fun ModePill(
    label: String,
    selected: Boolean,
    accent: Color,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = if (selected) accent else MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (selected) accent else MaterialTheme.colorScheme.outline
        ),
        modifier = Modifier.testTag(testTag)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) Color(0xFF0A0B0F) else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
        )
    }
}

@Composable
private fun ActivityTileCard(
    item: LiveActivityLauncher,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = if (selected) item.color.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (selected) item.color.copy(alpha = 0.65f) else MaterialTheme.colorScheme.outline
        ),
        modifier = modifier.testTag("launch_${item.id}")
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(item.color.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(item.icon, contentDescription = item.label, tint = item.color, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.label,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = item.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun SectionTitle(title: String, subtitle: String) {
    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun ComparisonCard(modifier: Modifier = Modifier) {
    val rows = listOf(
        Triple("Joylashuvi", "Kamera kesigi atrofida", "Qulflangan ekran & AOD"),
        Triple("Ko‘rinishi", "Qora interaktiv orolcha", "Axborot paneli"),
        Triple("Animatsiya", "Shaklini o‘zgartiradi", "Panel ko‘rinishida"),
        Triple("Boshqaruv", "Bosish / uzoq bosish", "Panel bilan aloqa")
    )
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(24.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "Dynamic Island va Samsung Now Bar",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Row(modifier = Modifier.fillMaxWidth()) {
                Text("Xususiyat", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(0.9f))
                Text("Dynamic Island", style = MaterialTheme.typography.labelSmall, color = AccentViolet, modifier = Modifier.weight(1.1f))
                Text("Now Bar", style = MaterialTheme.typography.labelSmall, color = AccentCyan, modifier = Modifier.weight(1.0f))
            }
            rows.forEach { (feature, island, nowBar) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(feature, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(0.9f))
                    Text(island, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1.1f))
                    Text(nowBar, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1.0f))
                }
            }
        }
    }
}
