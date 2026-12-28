package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.AccentPreset
import com.example.model.AnimationStyle
import com.example.model.CutoutStyle
import com.example.model.IslandActivity
import com.example.model.IslandMode
import com.example.model.IslandSettings
import com.example.model.MonitoredApp
import com.example.ui.components.DynamicIslandView
import com.example.ui.components.IslandCallbacks
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentMint
import com.example.ui.theme.JetBrainsMonoFontFamily

@Composable
fun SettingsScreen(
    settings: IslandSettings,
    activeActivity: IslandActivity,
    hasOverlayPermission: Boolean,
    hasNotifPermission: Boolean,
    onUpdateSettings: ((IslandSettings) -> IslandSettings) -> Unit,
    onToggleApp: (String) -> Unit,
    onRequestOverlayPermission: () -> Unit,
    onRequestNotifPermission: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = settings.accentPreset.color
    val view = LocalView.current
    var detectMessage by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                Text(
                    text = "Smart Settings",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Orolchaning o‘lchami, animatsiyasi, rangi va funksiyalarini moslang",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Live Miniature Preview
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 18.dp, horizontal = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Jonli ko‘rinish",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    DynamicIslandView(
                        mode = IslandMode.COMPACT,
                        activity = activeActivity,
                        secondaryBubble = null,
                        settings = settings,
                        onTap = {},
                        onLongPress = {},
                        onSwipeUp = {},
                        callbacks = IslandCallbacks()
                    )
                }
            }
        }

        // 1. Theme & Now Bar Style
        item {
            SettingsCard(title = "Tashqi ko‘rinish va mavzu") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AccentPreset.entries.forEach { preset ->
                        val selected = settings.accentPreset == preset
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(preset.color)
                                .border(
                                    width = if (selected) 3.dp else 0.dp,
                                    color = Color.White,
                                    shape = CircleShape
                                )
                                .clickable { onUpdateSettings { it.copy(accentPreset = preset) } }
                                .testTag("accent_${preset.key}"),
                            contentAlignment = Alignment.Center
                        ) {
                            if (selected) {
                                Icon(Icons.Rounded.Check, preset.labelUz, tint = Color(0xFF0A0B0F), modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                SettingToggleRow("Tungi rejim (OLED)", "Qora AMOLED fonda mukammal birlashish", settings.nightMode) { v ->
                    onUpdateSettings { it.copy(nightMode = v) }
                }
                SettingToggleRow("Samsung Now Bar uslubi", "Qulflangan ekran pastki paneli ko‘rinishi", settings.nowBarStyle) { v ->
                    onUpdateSettings { it.copy(nowBarStyle = v) }
                }
            }
        }

        // 1b. Camera Cutout Type (Punch-hole vs Waterdrop/U-V Notch)
        item {
            SettingsCard(title = "Kamera kesigi turi") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    CutoutStyle.entries.forEach { style ->
                        val selected = settings.cutoutStyle == style
                        Surface(
                            onClick = { onUpdateSettings { it.copy(cutoutStyle = style) } },
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) accent.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, if (selected) accent else Color.Transparent),
                            modifier = Modifier.fillMaxWidth().testTag("cutout_${style.name.lowercase()}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(style.labelUz, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                                    Text(style.descUz, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                if (selected) Icon(Icons.Rounded.CheckCircle, null, tint = accent, modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                    OutlinedButton(
                        onClick = {
                            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
                                val cutout = view.rootWindowInsets?.displayCutout
                                val topRect = cutout?.boundingRects?.firstOrNull { it.bottom > 0 && it.top <= 120 }
                                if (topRect != null) {
                                    val density = view.resources.displayMetrics.density.coerceAtLeast(1f)
                                    if (topRect.top <= 4) {
                                        onUpdateSettings {
                                            it.copy(cutoutStyle = CutoutStyle.WATERDROP_NOTCH, yOffsetDp = 0f)
                                        }
                                        detectMessage = "Birlashgan notch aniqlandi (top=0px) ✓"
                                    } else {
                                        val topDp = (topRect.top / density).coerceIn(0f, 48f)
                                        onUpdateSettings {
                                            it.copy(cutoutStyle = CutoutStyle.PUNCH_HOLE, yOffsetDp = topDp)
                                        }
                                        detectMessage = "Alohida punch-hole aniqlandi (${topDp.toInt()} dp) ✓"
                                    }
                                } else {
                                    detectMessage = "Kesik topilmadi — qo‘lda tanlang"
                                }
                            } else {
                                detectMessage = "Bu funksiya Android 9+ talab qiladi"
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().testTag("auto_detect_cutout")
                    ) {
                        Text("Kesikni avtomatik aniqlash")
                    }
                    detectMessage?.let { msg ->
                        Text(msg, style = MaterialTheme.typography.bodySmall, color = AccentMint)
                    }
                }
            }
        }

        // 2. Animation Settings
        item {
            SettingsCard(title = "Animatsiya sozlamalari") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    AnimationStyle.entries.forEach { style ->
                        val selected = settings.animationStyle == style
                        Surface(
                            onClick = { onUpdateSettings { it.copy(animationStyle = style) } },
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) accent.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(
                                1.dp,
                                if (selected) accent else Color.Transparent
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(style.labelUz, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                                    Text(style.descUz, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                if (selected) Icon(Icons.Rounded.CheckCircle, null, tint = accent, modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                SliderRow("Animatsiya tezligi", "${"%.1f".format(settings.animationSpeed)}x", settings.animationSpeed, 0.6f..1.5f) { v ->
                    onUpdateSettings { it.copy(animationSpeed = v) }
                }
                SettingToggleRow("Vibratsiya (Haptic)", "Bosish va kengayishda yengil tebranish", settings.hapticsEnabled) { v ->
                    onUpdateSettings { it.copy(hapticsEnabled = v) }
                }
                SettingToggleRow("Batareya tejash", "Murakkab animatsiyalarni kamaytiradi", settings.batterySaver) { v ->
                    onUpdateSettings { it.copy(batterySaver = v) }
                }
            }
        }

        // 3. Island Size & Position
        item {
            SettingsCard(title = "Orolcha o‘lchami va joylashuvi") {
                SliderRow("Kenglik", "${(settings.widthScale * 100).toInt()}%", settings.widthScale, 0.8f..1.25f) { v ->
                    onUpdateSettings { it.copy(widthScale = v) }
                }
                SliderRow("Balandlik", "${(settings.heightScale * 100).toInt()}%", settings.heightScale, 0.85f..1.3f) { v ->
                    onUpdateSettings { it.copy(heightScale = v) }
                }
                SliderRow("Yuqoridan masofa (Y)", "${settings.yOffsetDp.toInt()} dp", settings.yOffsetDp, 0f..48f) { v ->
                    onUpdateSettings { it.copy(yOffsetDp = v) }
                }
                SliderRow("Burchak radiusi", "${settings.cornerRadiusDp.toInt()} dp", settings.cornerRadiusDp, 14f..36f) { v ->
                    onUpdateSettings { it.copy(cornerRadiusDp = v) }
                }
            }
        }

        // 4. App Selection
        item {
            SettingsCard(title = "Ilovalarni tanlash") {
                Text(
                    "Qaysi ilovalarning bildirishnomalari orolchada chiqishini belgilang",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                MonitoredApp.entries.chunked(2).forEach { pair ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        pair.forEach { app ->
                            val enabled = app.packageName in settings.selectedApps
                            Surface(
                                onClick = { onToggleApp(app.packageName) },
                                shape = RoundedCornerShape(14.dp),
                                color = if (enabled) app.accentColor.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(1.dp, if (enabled) app.accentColor.copy(alpha = 0.6f) else Color.Transparent),
                                modifier = Modifier.weight(1f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(app.label, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                                    if (enabled) Icon(Icons.Rounded.Check, null, tint = app.accentColor, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        // 5. Notification Control & Feature Control
        item {
            SettingsCard(title = "Bildirishnoma va funksiyalar") {
                SettingToggleRow("Xabarlarni ko‘rsatish", "Telegram, WhatsApp va SMS", settings.showMessagesInNotif) { v ->
                    onUpdateSettings { it.copy(showMessagesInNotif = v) }
                }
                SettingToggleRow("Qo‘ng‘iroqlarni ko‘rsatish", "Kiruvchi va davom etayotgan qo‘ng‘iroq", settings.showCallsInNotif) { v ->
                    onUpdateSettings { it.copy(showCallsInNotif = v) }
                }
                SettingToggleRow("Smart Battery", "Quvvatlanish hodisalarini chiqarish", settings.smartBatteryEnabled) { v ->
                    onUpdateSettings { it.copy(smartBatteryEnabled = v) }
                }
                SettingToggleRow("Live Weather", "Ob-havo o‘zgarishlari va bildirishnomalar", settings.liveWeatherEnabled) { v ->
                    onUpdateSettings { it.copy(liveWeatherEnabled = v) }
                }
                SettingToggleRow("Smart Clipboard", "Nusxalangan matn haqida tezkor karta", settings.smartClipboardEnabled) { v ->
                    onUpdateSettings { it.copy(smartClipboardEnabled = v) }
                }
                SettingToggleRow("Internet tezligi", "Jonli yuklash / yuborish indikatori", settings.internetSpeedEnabled) { v ->
                    onUpdateSettings { it.copy(internetSpeedEnabled = v) }
                }
                SettingToggleRow("Privacy Alert", "Kamera va mikrofon ishlatilganda ogohlantirish", settings.privacyAlertsEnabled) { v ->
                    onUpdateSettings { it.copy(privacyAlertsEnabled = v) }
                }
            }
        }

        // 6. Privacy & System Permissions
        item {
            SettingsCard(title = "Maxfiylik va tizim ruxsatlari") {
                PermissionRow(
                    title = "Boshqa ilovalar ustida ko‘rsatish",
                    granted = hasOverlayPermission,
                    onClick = onRequestOverlayPermission
                )
                PermissionRow(
                    title = "Bildirishnomalarni o‘qish",
                    granted = hasNotifPermission,
                    onClick = onRequestNotifPermission
                )
                Spacer(modifier = Modifier.height(4.dp))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Qurilma: ${android.os.Build.MANUFACTURER} ${android.os.Build.MODEL} • Android ${android.os.Build.VERSION.RELEASE}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "One UI 9.0 maslahati: orolcha uzilib qolmasligi uchun Ilova ma’lumotlari → Batareya → Cheklanmagan rejimini yoqing. Samsung Now Bar uslubi ham yuqoridan yoqiladi.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsCard(title: String, content: @Composable () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Tune, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold)
            }
            content()
        }
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun SliderRow(
    label: String,
    valueLabel: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onChange: (Float) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
            Text(
                valueLabel,
                style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                color = MaterialTheme.colorScheme.primary
            )
        }
        Slider(value = value, onValueChange = onChange, valueRange = range)
    }
}

@Composable
private fun PermissionRow(title: String, granted: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
            Text(
                text = if (granted) "Faol" else "Yoqish",
                style = MaterialTheme.typography.labelLarge,
                color = if (granted) AccentMint else AccentAmber
            )
        }
    }
}
