package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.BluetoothAudio
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CallEnd
import androidx.compose.material.icons.rounded.Cast
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.FastRewind
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.SportsSoccer
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.TurnRight
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.Contactless
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
import com.example.model.IslandActivity
import com.example.model.SystemAlertKind
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentCoral
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.AccentMagenta
import com.example.ui.theme.AccentMint
import com.example.ui.theme.AccentViolet

data class IslandCallbacks(
    val onToggleMusic: () -> Unit = {},
    val onPrevTrack: () -> Unit = {},
    val onNextTrack: () -> Unit = {},
    val onSeekMusic: (Int) -> Unit = {},
    val onAcceptCall: () -> Unit = {},
    val onDeclineCall: () -> Unit = {},
    val onToggleMute: () -> Unit = {},
    val onToggleTimer: () -> Unit = {},
    val onResetTimer: () -> Unit = {},
    val onToggleVoice: () -> Unit = {},
    val onTranslateClipboard: (String) -> Unit = {}
)

@Composable
fun IslandExpandedContent(
    activity: IslandActivity,
    accentColor: Color,
    animate: Boolean,
    callbacks: IslandCallbacks
) {
    when (activity) {
        is IslandActivity.Music -> ExpandedMusicCard(activity, accentColor, animate, callbacks)
        is IslandActivity.Call -> ExpandedCallCard(activity, callbacks)
        is IslandActivity.Timer -> ExpandedTimerCard(activity, callbacks)
        is IslandActivity.Navigation -> ExpandedNavCard(activity)
        is IslandActivity.VoiceRecord -> ExpandedVoiceCard(activity, animate, callbacks)
        is IslandActivity.Sports -> ExpandedSportsCard(activity)
        is IslandActivity.Delivery -> ExpandedDeliveryCard(activity)
        is IslandActivity.Battery -> ExpandedBatteryCard(activity)
        is IslandActivity.Weather -> ExpandedWeatherCard(activity)
        is IslandActivity.Download -> ExpandedDownloadCard(activity, accentColor)
        is IslandActivity.Notification -> ExpandedNotificationCard(activity)
        is IslandActivity.Clipboard -> ExpandedClipboardCard(activity, callbacks)
        is IslandActivity.NetworkSpeed -> ExpandedSpeedCard(activity)
        is IslandActivity.Compass -> ExpandedCompassCard(activity)
        is IslandActivity.GamingMode -> ExpandedGamingCard(activity)
        is IslandActivity.AiReply -> ExpandedAiCard(activity, accentColor)
        is IslandActivity.SystemAlert -> ExpandedSystemAlertCard(activity)
        IslandActivity.Idle -> ExpandedIdleCard(accentColor)
    }
}

@Composable
private fun ExpandedMusicCard(
    activity: IslandActivity.Music,
    accentColor: Color,
    animate: Boolean,
    callbacks: IslandCallbacks
) {
    val track = activity.track
    val progress = if (track.durationSec > 0) track.positionSec.toFloat() / track.durationSec else 0f
    val remaining = (track.durationSec - track.positionSec).coerceAtLeast(0)
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_album_gravity_1798434532340)
    } else null

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = R.drawable.img_album_gravity_1798434532340,
                contentDescription = stringResource(R.string.cd_album_art),
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(14.dp))
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = track.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = track.artist,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF9EA5BD),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            AnimatedWaveformBars(
                isPlaying = track.isPlaying,
                colors = listOf(AccentViolet, AccentMagenta, Color(0xFFC4B5FD)),
                width = 30.dp,
                height = 22.dp,
                animate = animate
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = formatDuration(track.positionSec),
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF9EA5BD)
            )
            Slider(
                value = progress,
                onValueChange = { callbacks.onSeekMusic((it * track.durationSec).toInt()) },
                colors = SliderDefaults.colors(
                    thumbColor = Color.White,
                    activeTrackColor = Color.White,
                    inactiveTrackColor = Color(0xFF333645)
                ),
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 6.dp)
                    .height(24.dp)
            )
            Text(
                text = "-${formatDuration(remaining)}",
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF9EA5BD)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Spacer(modifier = Modifier.width(36.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = callbacks.onPrevTrack,
                    modifier = Modifier.testTag("island_music_prev")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.FastRewind,
                        contentDescription = stringResource(R.string.cd_prev_track),
                        tint = Color.White,
                        modifier = Modifier.size(30.dp)
                    )
                }
                IconButton(
                    onClick = callbacks.onToggleMusic,
                    modifier = Modifier.testTag("island_music_play_pause")
                ) {
                    Icon(
                        imageVector = if (track.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = stringResource(R.string.cd_play_pause),
                        tint = Color.White,
                        modifier = Modifier.size(38.dp)
                    )
                }
                IconButton(
                    onClick = callbacks.onNextTrack,
                    modifier = Modifier.testTag("island_music_next")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.FastForward,
                        contentDescription = stringResource(R.string.cd_next_track),
                        tint = Color.White,
                        modifier = Modifier.size(30.dp)
                    )
                }
            }
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Headphones,
                    contentDescription = activity.outputLabel,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun ExpandedCallCard(
    activity: IslandActivity.Call,
    callbacks: IslandCallbacks
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_caller_avatar_1798434532563)
    } else null

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(
            model = R.drawable.img_caller_avatar_1798434532563,
            contentDescription = stringResource(R.string.cd_caller_avatar),
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = if (activity.isIncoming) activity.deviceLabel else formatDuration(activity.durationSec),
                style = MaterialTheme.typography.labelSmall,
                color = if (activity.isIncoming) Color(0xFF9EA5BD) else AccentMint
            )
            Text(
                text = activity.callerName,
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (activity.isIncoming) {
            IconButton(
                onClick = callbacks.onDeclineCall,
                modifier = Modifier.testTag("island_call_decline")
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(AccentCoral),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CallEnd,
                        contentDescription = stringResource(R.string.cd_decline_call),
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            IconButton(
                onClick = callbacks.onAcceptCall,
                modifier = Modifier.testTag("island_call_accept")
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(AccentMint),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Call,
                        contentDescription = stringResource(R.string.cd_accept_call),
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        } else {
            IconButton(
                onClick = callbacks.onToggleMute,
                modifier = Modifier.testTag("island_call_mute")
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(if (activity.isMuted) Color.White else Color(0xFF282B38)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (activity.isMuted) Icons.AutoMirrored.Rounded.VolumeOff
                        else Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = stringResource(R.string.cd_mute_call),
                        tint = if (activity.isMuted) Color.Black else Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            IconButton(
                onClick = callbacks.onDeclineCall,
                modifier = Modifier.testTag("island_call_end")
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(AccentCoral),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CallEnd,
                        contentDescription = stringResource(R.string.cd_decline_call),
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ExpandedTimerCard(
    activity: IslandActivity.Timer,
    callbacks: IslandCallbacks
) {
    val progress = if (activity.isStopwatch || activity.totalSec <= 0) 1f
    else (activity.remainingSec.toFloat() / activity.totalSec).coerceIn(0f, 1f)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = callbacks.onToggleTimer,
            modifier = Modifier.testTag("island_timer_toggle")
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(AccentAmber.copy(alpha = 0.22f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (activity.isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = stringResource(R.string.cd_play_pause),
                    tint = AccentAmber,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
        IconButton(
            onClick = callbacks.onResetTimer,
            modifier = Modifier.testTag("island_timer_reset")
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF252836)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = stringResource(R.string.action_clear),
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        Spacer(modifier = Modifier.weight(1f))
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = activity.label,
                style = MaterialTheme.typography.labelSmall,
                color = AccentAmber
            )
            Text(
                text = formatDuration(activity.remainingSec),
                style = MaterialTheme.typography.displayMedium.copy(
                    fontFamily = com.example.ui.theme.JetBrainsMonoFontFamily,
                    fontSize = 28.sp
                ),
                color = AccentAmber
            )
            if (!activity.isStopwatch) {
                Spacer(modifier = Modifier.height(4.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    color = AccentAmber,
                    trackColor = Color(0xFF2B2314),
                    modifier = Modifier
                        .width(96.dp)
                        .height(4.dp)
                        .clip(CircleShape)
                )
            }
        }
    }
}

@Composable
private fun ExpandedNavCard(activity: IslandActivity.Navigation) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(AccentMint.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.TurnRight,
                contentDescription = activity.instruction,
                tint = AccentMint,
                modifier = Modifier.size(28.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "${activity.distanceText} • ${activity.instruction}",
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = activity.street,
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF9EA5BD),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Surface(
            color = AccentMint.copy(alpha = 0.16f),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(
                text = activity.etaText,
                style = MaterialTheme.typography.labelMedium,
                color = AccentMint,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
            )
        }
    }
}

@Composable
private fun ExpandedVoiceCard(
    activity: IslandActivity.VoiceRecord,
    animate: Boolean,
    callbacks: IslandCallbacks
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .clip(CircleShape)
                .background(AccentCoral)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Ovoz yozish",
                style = MaterialTheme.typography.labelSmall,
                color = AccentCoral
            )
            Text(
                text = formatDuration(activity.durationSec),
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontFamily = com.example.ui.theme.JetBrainsMonoFontFamily
                ),
                color = Color.White
            )
        }
        AnimatedWaveformBars(
            isPlaying = activity.isRecording,
            colors = listOf(AccentCoral, AccentAmber, AccentMagenta),
            barCount = 9,
            width = 64.dp,
            height = 28.dp,
            amplitudeScale = activity.amplitude.coerceIn(0.4f, 1f),
            animate = animate
        )
        Spacer(modifier = Modifier.width(8.dp))
        IconButton(onClick = callbacks.onToggleVoice) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(AccentCoral.copy(alpha = 0.22f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (activity.isRecording) Icons.Rounded.Stop else Icons.Rounded.Mic,
                    contentDescription = "Yozishni boshqarish",
                    tint = AccentCoral,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun ExpandedSportsCard(activity: IslandActivity.Sports) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
            Icon(Icons.Rounded.SportsSoccer, null, tint = AccentCyan, modifier = Modifier.size(22.dp))
            Spacer(modifier = Modifier.height(4.dp))
            Text(activity.homeTeam, color = Color.White, style = MaterialTheme.typography.titleSmall, maxLines = 1)
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "${activity.homeScore} : ${activity.awayScore}",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontFamily = com.example.ui.theme.JetBrainsMonoFontFamily
                ),
                color = Color.White
            )
            Text(
                text = "JONLI • ${activity.minute}",
                style = MaterialTheme.typography.labelSmall,
                color = AccentMint
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
            Icon(Icons.Rounded.SportsSoccer, null, tint = AccentAmber, modifier = Modifier.size(22.dp))
            Spacer(modifier = Modifier.height(4.dp))
            Text(activity.awayTeam, color = Color.White, style = MaterialTheme.typography.titleSmall, maxLines = 1)
        }
    }
}

@Composable
private fun ExpandedDeliveryCard(activity: IslandActivity.Delivery) {
    val progress by animateFloatAsState(activity.progress, label = "delivery_prog")
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.LocalShipping, null, tint = AccentAmber, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(activity.serviceName, color = Color.White, style = MaterialTheme.typography.titleMedium)
                Text(activity.statusText, color = Color(0xFF9EA5BD), style = MaterialTheme.typography.bodySmall)
            }
            Text(
                text = "${activity.etaMinutes} daq",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = com.example.ui.theme.JetBrainsMonoFontFamily
                ),
                color = AccentAmber
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        LinearProgressIndicator(
            progress = { progress },
            color = AccentAmber,
            trackColor = Color(0xFF2B2314),
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(CircleShape)
        )
    }
}

@Composable
private fun ExpandedBatteryCard(activity: IslandActivity.Battery) {
    val color = when {
        activity.isCharging -> AccentMint
        activity.level <= 20 -> AccentCoral
        else -> AccentCyan
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = if (activity.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
                contentDescription = "Batareya",
                tint = color,
                modifier = Modifier.size(30.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (activity.isCharging) "Quvvatlanmoqda" else "Batareya holati",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White
                )
                Text(
                    text = buildString {
                        append(activity.chargingSource)
                        append(" • ${activity.temperatureC}°C")
                        activity.remainingMinutes?.let { append(" • ~$it daq") }
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF9EA5BD)
                )
            }
            Text(
                text = "${activity.level}%",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontFamily = com.example.ui.theme.JetBrainsMonoFontFamily
                ),
                color = color
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        LinearProgressIndicator(
            progress = { activity.level / 100f },
            color = color,
            trackColor = Color(0xFF242836),
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(CircleShape)
        )
    }
}

@Composable
private fun ExpandedWeatherCard(activity: IslandActivity.Weather) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(AccentCyan.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Rounded.Cloud, null, tint = AccentCyan, modifier = Modifier.size(26.dp))
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "${activity.city} • ${activity.conditionUz}",
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "Shamol: ${activity.windKmh} km/s • Yomg‘ir: ${activity.rainChance}%",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF9EA5BD)
            )
        }
        Text(
            text = "${activity.tempC}°",
            style = MaterialTheme.typography.displayMedium.copy(
                fontFamily = com.example.ui.theme.JetBrainsMonoFontFamily
            ),
            color = Color.White
        )
    }
}

@Composable
private fun ExpandedDownloadCard(activity: IslandActivity.Download, accentColor: Color) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.Download, null, tint = AccentCyan, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = activity.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${activity.speedLabel} • ${activity.etaLabel}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF9EA5BD)
                )
            }
            Text(
                text = "${activity.progressPercent}%",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = com.example.ui.theme.JetBrainsMonoFontFamily
                ),
                color = accentColor
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        LinearProgressIndicator(
            progress = { (activity.progressPercent / 100f).coerceIn(0f, 1f) },
            color = AccentCyan,
            trackColor = Color(0xFF242836),
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(CircleShape)
        )
    }
}

@Composable
private fun ExpandedNotificationCard(activity: IslandActivity.Notification) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(AccentMagenta.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Rounded.NotificationsActive, null, tint = AccentMagenta, modifier = Modifier.size(22.dp))
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${activity.appName} • ${activity.sender}",
                    style = MaterialTheme.typography.titleSmall,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = activity.timeLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF9EA5BD)
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = activity.message,
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFFD2D6E6),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ExpandedClipboardCard(
    activity: IslandActivity.Clipboard,
    callbacks: IslandCallbacks
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Rounded.ContentPaste, null, tint = AccentViolet, modifier = Modifier.size(22.dp))
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text("Nusxalangan matn", style = MaterialTheme.typography.labelSmall, color = AccentViolet)
            Text(
                text = activity.text,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        Surface(
            onClick = { callbacks.onTranslateClipboard(activity.text) },
            shape = RoundedCornerShape(14.dp),
            color = AccentViolet.copy(alpha = 0.22f)
        ) {
            Text(
                text = "Tarjima",
                style = MaterialTheme.typography.labelLarge,
                color = Color.White,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
            )
        }
    }
}

@Composable
private fun ExpandedSpeedCard(activity: IslandActivity.NetworkSpeed) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.Speed, null, tint = AccentMint, modifier = Modifier.size(26.dp))
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(activity.networkType, style = MaterialTheme.typography.labelSmall, color = Color(0xFF9EA5BD))
                Text("Jonli tezlik", style = MaterialTheme.typography.titleSmall, color = Color.White)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Column(horizontalAlignment = Alignment.End) {
                Text("↓ Yuklash", style = MaterialTheme.typography.labelSmall, color = AccentMint)
                Text(
                    "${activity.downKbps} KB/s",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = com.example.ui.theme.JetBrainsMonoFontFamily
                    ),
                    color = Color.White
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("↑ Yuborish", style = MaterialTheme.typography.labelSmall, color = AccentCyan)
                Text(
                    "${activity.upKbps} KB/s",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = com.example.ui.theme.JetBrainsMonoFontFamily
                    ),
                    color = Color.White
                )
            }
        }
    }
}

@Composable
private fun ExpandedCompassCard(activity: IslandActivity.Compass) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Rounded.Explore, null, tint = AccentAmber, modifier = Modifier.size(30.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(activity.cardinalUz, style = MaterialTheme.typography.titleMedium, color = Color.White)
            Text("Real vaqt kompas sensori", style = MaterialTheme.typography.bodySmall, color = Color(0xFF9EA5BD))
        }
        Text(
            text = "${activity.azimuthDeg}°",
            style = MaterialTheme.typography.headlineLarge.copy(
                fontFamily = com.example.ui.theme.JetBrainsMonoFontFamily
            ),
            color = AccentAmber
        )
    }
}

@Composable
private fun ExpandedGamingCard(activity: IslandActivity.GamingMode) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.SportsEsports, null, tint = AccentMagenta, modifier = Modifier.size(28.dp))
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text("O‘yin rejimi", style = MaterialTheme.typography.titleSmall, color = Color.White)
                Text(
                    "Davomiyligi ${formatDuration(activity.durationSec)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF9EA5BD)
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(horizontalAlignment = Alignment.End) {
                Text("${activity.ramFreePercent}%", color = AccentMint, style = MaterialTheme.typography.titleSmall)
                Text("Bo‘sh RAM", color = Color(0xFF9EA5BD), style = MaterialTheme.typography.labelSmall)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("${activity.tempC}°C", color = AccentAmber, style = MaterialTheme.typography.titleSmall)
                Text("Harorat", color = Color(0xFF9EA5BD), style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

@Composable
private fun ExpandedAiCard(activity: IslandActivity.AiReply, accentColor: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(accentColor.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center
        ) {
            if (activity.isLoading) {
                CircularProgressIndicator(
                    color = accentColor,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(18.dp)
                )
            } else {
                Icon(Icons.Rounded.AutoAwesome, null, tint = accentColor, modifier = Modifier.size(18.dp))
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(activity.title, style = MaterialTheme.typography.labelMedium, color = accentColor)
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = activity.body,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White,
                maxLines = 4,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ExpandedSystemAlertCard(activity: IslandActivity.SystemAlert) {
    val (icon, tint) = when (activity.kind) {
        SystemAlertKind.FACE_UNLOCK -> Icons.Rounded.Face to AccentCyan
        SystemAlertKind.NFC_PAY -> Icons.Rounded.Contactless to AccentMint
        SystemAlertKind.BLUETOOTH_BUDS -> Icons.Rounded.BluetoothAudio to AccentCyan
        SystemAlertKind.CHARGING -> Icons.Rounded.BatteryChargingFull to AccentMint
        SystemAlertKind.PRIVACY_CAMERA -> Icons.Rounded.Videocam to AccentMint
        SystemAlertKind.PRIVACY_MIC -> Icons.Rounded.Mic to AccentAmber
        SystemAlertKind.SILENT_ON -> Icons.Rounded.DoNotDisturbOn to AccentCoral
        SystemAlertKind.FOCUS_ON -> Icons.Rounded.DoNotDisturbOn to AccentViolet
        SystemAlertKind.QUICK_SHARE -> Icons.Rounded.Share to AccentCyan
        SystemAlertKind.SMART_VIEW -> Icons.Rounded.Cast to AccentViolet
        SystemAlertKind.WIFI_CHANGED -> Icons.Rounded.Wifi to AccentMint
        SystemAlertKind.ALARM -> Icons.Rounded.Alarm to AccentAmber
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(tint.copy(alpha = 0.18f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = activity.title, tint = tint, modifier = Modifier.size(24.dp))
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = activity.title,
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = activity.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF9EA5BD),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Icon(Icons.Rounded.CheckCircle, null, tint = tint, modifier = Modifier.size(22.dp))
    }
}

@Composable
private fun ExpandedIdleCard(accentColor: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(Icons.Rounded.GraphicEq, null, tint = accentColor, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = "Dynamic Island tayyor • faoliyat tanlang",
            style = MaterialTheme.typography.bodyMedium,
            color = Color(0xFFD2D6E6)
        )
    }
}
