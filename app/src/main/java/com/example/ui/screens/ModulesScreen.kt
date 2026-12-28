package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.BluetoothAudio
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.FlashlightOff
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.BatteryState
import com.example.model.CapturedNotification
import com.example.model.CityOption
import com.example.model.ConnectivityState
import com.example.model.DownloadItem
import com.example.model.IslandActivity
import com.example.model.SmartHomeDevice
import com.example.model.UzbekistanCities
import com.example.model.WeatherUiState
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentCoral
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.AccentMagenta
import com.example.ui.theme.AccentMint
import com.example.ui.theme.AccentViolet
import com.example.ui.theme.JetBrainsMonoFontFamily

@Composable
fun ModulesScreen(
    notifications: List<CapturedNotification>,
    hasNotifPermission: Boolean,
    battery: BatteryState,
    connectivity: ConnectivityState,
    weatherState: WeatherUiState,
    selectedCityName: String,
    downloads: List<DownloadItem>,
    downloadFeedback: String?,
    compassAzimuth: Int,
    compassCardinal: String,
    torchOn: Boolean,
    clipboardText: String?,
    smartHomeDevices: List<SmartHomeDevice>,
    accentColor: Color,
    onRequestNotifPermission: () -> Unit,
    onClearNotifications: () -> Unit,
    onShowNotificationInIsland: (CapturedNotification) -> Unit,
    onPushBatteryToIsland: () -> Unit,
    onSelectCity: (CityOption) -> Unit,
    onRefreshWeather: () -> Unit,
    onPushWeatherToIsland: () -> Unit,
    onStartDownload: (String, String) -> Unit,
    onRemoveDownload: (Long) -> Unit,
    onPushSpeedToIsland: () -> Unit,
    onPushCompassToIsland: () -> Unit,
    onToggleFlashlight: () -> Unit,
    onPushClipboardToIsland: () -> Unit,
    onToggleSmartHome: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var downloadUrl by remember { mutableStateOf("") }
    var downloadTitle by remember { mutableStateOf("") }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                Text(
                    text = "Jonli modullar",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Real tizim ma’lumotlari va 5 ta asosiy funksiya",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // 1. Smart Battery
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    val battColor = when {
                        battery.isCharging -> AccentMint
                        battery.level <= 20 -> AccentCoral
                        else -> AccentCyan
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (battery.isCharging) Icons.Rounded.BatteryChargingFull
                                else Icons.Rounded.BatteryStd,
                                contentDescription = null,
                                tint = battColor,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text("Smart Battery", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                                Text(
                                    text = if (battery.isCharging) "${battery.chargingSource} • Quvvatlanmoqda" else "Holati: ${battery.healthUz}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Text(
                            text = "${battery.level}%",
                            style = MaterialTheme.typography.headlineMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                            color = battColor
                        )
                    }

                    LinearProgressIndicator(
                        progress = { battery.level / 100f },
                        color = battColor,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(CircleShape)
                    )

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MetricMiniChip("Harorat", "${battery.temperatureC}°C", Modifier.weight(1f))
                        MetricMiniChip("Kuchlanish", "${battery.voltageMv} mV", Modifier.weight(1f))
                        MetricMiniChip(
                            "Qolgan vaqt",
                            battery.remainingMinutes?.let { "~$it daq" } ?: "—",
                            Modifier.weight(1f)
                        )
                    }

                    battery.bluetoothDeviceName?.let { btName ->
                        Surface(
                            color = AccentCyan.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.BluetoothAudio, null, tint = AccentCyan, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Ulangan audio: $btName",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    Button(
                        onClick = onPushBatteryToIsland,
                        colors = ButtonDefaults.buttonColors(containerColor = battColor.copy(alpha = 0.18f), contentColor = battColor),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().testTag("push_battery_island")
                    ) {
                        Text(stringResource(R.string.action_show_in_island))
                    }
                }
            }
        }

        // 2. Live Weather (Real Open-Meteo API)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Cloud, null, tint = AccentCyan, modifier = Modifier.size(26.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text("Live Weather", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                                Text("Open-Meteo real vaqt API", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        IconButton(onClick = onRefreshWeather, modifier = Modifier.testTag("refresh_weather")) {
                            Icon(Icons.Rounded.Refresh, contentDescription = "Yangilash", tint = AccentCyan)
                        }
                    }

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(UzbekistanCities, key = { it.name }) { city ->
                            val active = city.name == selectedCityName
                            Surface(
                                onClick = { onSelectCity(city) },
                                shape = RoundedCornerShape(14.dp),
                                color = if (active) AccentCyan else MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Text(
                                    text = city.name,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (active) Color(0xFF041824) else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }

                    when (weatherState) {
                        WeatherUiState.Loading -> {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator(color = AccentCyan, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(10.dp))
                                Text("Ob-havo yuklanmoqda...", color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        is WeatherUiState.Error -> {
                            Text(
                                text = weatherState.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = AccentCoral
                            )
                        }
                        is WeatherUiState.Success -> {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(
                                        text = "${weatherState.temperatureC}°C",
                                        style = MaterialTheme.typography.displayLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "${weatherState.conditionUz} • Yangilandi: ${weatherState.updatedTime}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = AccentCyan
                                    )
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Rounded.WaterDrop, null, tint = AccentCyan, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Namlik: ${weatherState.humidity}%", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Rounded.Air, null, tint = AccentMint, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Shamol: ${weatherState.windKmh} km/s", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Text(
                                        text = "Yomg‘ir ehtimoli: ${weatherState.rainChance}%",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Button(
                                onClick = onPushWeatherToIsland,
                                colors = ButtonDefaults.buttonColors(containerColor = AccentCyan.copy(alpha = 0.18f), contentColor = AccentCyan),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth().testTag("push_weather_island")
                            ) {
                                Text(stringResource(R.string.action_show_in_island))
                            }
                        }
                    }
                }
            }
        }

        // 3. Smart Notifications
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.NotificationsActive, null, tint = AccentMagenta, modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("Smart Notifications", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                        }
                        if (notifications.isNotEmpty()) {
                            TextButton(onClick = onClearNotifications) {
                                Text(stringResource(R.string.action_clear), color = AccentCoral)
                            }
                        }
                    }

                    if (!hasNotifPermission) {
                        Text(
                            text = "Telegram, WhatsApp va Instagram bildirishnomalarini ushlash uchun ruxsat bering.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(
                            onClick = onRequestNotifPermission,
                            colors = ButtonDefaults.buttonColors(containerColor = AccentMagenta),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("Ruxsat berish")
                        }
                    } else if (notifications.isEmpty()) {
                        Text(
                            text = "Hozircha yangi bildirishnoma kelmadi. Xabar kelganda shu yerda va orolchada paydo bo‘ladi.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        notifications.take(5).forEach { notif ->
                            Surface(
                                onClick = { onShowNotificationInIsland(notif) },
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(
                                            "${notif.appName} • ${notif.title}",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(notif.timeLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        notif.text,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 4. Download Manager (Real Android DownloadManager)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Download, null, tint = AccentCyan, modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("Download Manager", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                            Text("Android tizim yuklamalarini kuzatish", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    OutlinedTextField(
                        value = downloadUrl,
                        onValueChange = { downloadUrl = it },
                        label = { Text("HTTPS fayl havolasi") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("download_url_input")
                    )
                    OutlinedTextField(
                        value = downloadTitle,
                        onValueChange = { downloadTitle = it },
                        label = { Text("Fayl nomi (ixtiyoriy)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    downloadFeedback?.let { msg ->
                        Text(msg, style = MaterialTheme.typography.bodySmall, color = AccentCyan)
                    }
                    Button(
                        onClick = {
                            onStartDownload(downloadUrl, downloadTitle)
                            downloadUrl = ""
                            downloadTitle = ""
                        },
                        enabled = downloadUrl.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().testTag("start_download_button")
                    ) {
                        Text("Yuklashni boshlash")
                    }

                    if (downloads.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        downloads.take(4).forEach { dl ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            "${dl.title} • ${dl.progressPercent}%",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            dl.statusUz,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (dl.isFailed) AccentCoral else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        LinearProgressIndicator(
                                            progress = { dl.progressPercent / 100f },
                                            color = if (dl.isComplete) AccentMint else AccentCyan,
                                            modifier = Modifier.fillMaxWidth().height(4.dp).clip(CircleShape)
                                        )
                                    }
                                    IconButton(onClick = { onRemoveDownload(dl.id) }) {
                                        Icon(Icons.Rounded.DeleteOutline, "O‘chirish", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 5. Real Utility Tools: Internet Speed, Compass, Flash Alert, Clipboard
        item {
            Text(
                text = "Tezkor vositalar",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ToolCard(
                    icon = Icons.Rounded.Speed,
                    title = "Internet",
                    value = "↓ ${connectivity.downKbps} KB/s",
                    sub = "${connectivity.networkType} • ↑ ${connectivity.upKbps}",
                    color = AccentMint,
                    onClick = onPushSpeedToIsland,
                    modifier = Modifier.weight(1f)
                )
                ToolCard(
                    icon = Icons.Rounded.Explore,
                    title = "Kompas",
                    value = "$compassAzimuth°",
                    sub = compassCardinal,
                    color = AccentAmber,
                    onClick = onPushCompassToIsland,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ToolCard(
                    icon = if (torchOn) Icons.Rounded.FlashlightOn else Icons.Rounded.FlashlightOff,
                    title = "Flash Alert",
                    value = if (torchOn) "Yoniq" else "O‘chiq",
                    sub = "Kamera chirog‘i",
                    color = if (torchOn) AccentAmber else AccentViolet,
                    onClick = onToggleFlashlight,
                    modifier = Modifier.weight(1f)
                )
                ToolCard(
                    icon = Icons.Rounded.ContentPaste,
                    title = "Clipboard",
                    value = if (clipboardText.isNullOrBlank()) "Bo‘sh" else "Tayyor",
                    sub = clipboardText?.take(18) ?: "Matn nusxalang",
                    color = AccentCyan,
                    onClick = onPushClipboardToIsland,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 6. Smart Home Control (interactive device panel)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Smart Home Control", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                        Text("Tezkor panel", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    smartHomeDevices.chunked(2).forEach { pair ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            pair.forEach { d ->
                                val icon = when (d.id) {
                                    "light" -> Icons.Rounded.Lightbulb
                                    "ac" -> Icons.Rounded.AcUnit
                                    "tv" -> Icons.Rounded.Tv
                                    else -> Icons.Rounded.Lock
                                }
                                Surface(
                                    onClick = { onToggleSmartHome(d.id) },
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (d.isOn) accentColor.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant,
                                    border = BorderStroke(
                                        1.dp,
                                        if (d.isOn) accentColor.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outline
                                    ),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Icon(
                                            icon,
                                            null,
                                            tint = if (d.isOn) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(22.dp)
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(d.nameUz, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(
                                            if (d.isOn) "Yoniq • ${d.statusDetail}" else "O‘chiq",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricMiniChip(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                value,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun ToolCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    value: String,
    sub: String,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, null, tint = color, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
            }
            Text(
                value,
                style = MaterialTheme.typography.titleLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                color = color,
                maxLines = 1
            )
            Text(
                sub,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
