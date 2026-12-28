package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.SportsSoccer
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.TurnRight
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.AnimationStyle
import com.example.model.CutoutStyle
import com.example.model.IslandActivity
import com.example.model.IslandMode
import com.example.model.IslandSettings
import com.example.model.SecondaryBubble
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentCoral
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.AccentMagenta
import com.example.ui.theme.AccentMint
import com.example.ui.theme.AccentViolet
import com.example.ui.theme.IslandPitchBlack
import com.example.ui.theme.JetBrainsMonoFontFamily

@OptIn(ExperimentalFoundationApi::class, ExperimentalAnimationApi::class)
@Composable
fun DynamicIslandView(
    mode: IslandMode,
    activity: IslandActivity,
    secondaryBubble: SecondaryBubble?,
    settings: IslandSettings,
    onTap: () -> Unit,
    onLongPress: () -> Unit,
    onSwipeUp: () -> Unit,
    callbacks: IslandCallbacks,
    modifier: Modifier = Modifier
) {
    val accent = settings.accentPreset.color
    val animate = !settings.batterySaver

    val dpSpec = when {
        settings.batterySaver -> tween<Dp>(durationMillis = 90)
        settings.animationStyle == AnimationStyle.SPRING -> spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMediumLow * settings.animationSpeed
        )
        settings.animationStyle == AnimationStyle.SNAPPY -> tween(
            durationMillis = (180 / settings.animationSpeed).toInt().coerceIn(90, 320),
            easing = FastOutSlowInEasing
        )
        else -> tween(
            durationMillis = (340 / settings.animationSpeed).toInt().coerceIn(180, 520),
            easing = FastOutSlowInEasing
        )
    }

    val isNotch = settings.cutoutStyle == CutoutStyle.WATERDROP_NOTCH
    val targetWidth = when (mode) {
        IslandMode.HIDDEN -> if (isNotch) 52.dp else 76.dp
        IslandMode.MINIMAL -> (if (isNotch) 108.dp else 118.dp) * settings.widthScale
        IslandMode.COMPACT -> (if (secondaryBubble != null) 184.dp else 212.dp) * settings.widthScale
        IslandMode.EXPANDED -> 344.dp
    }.coerceAtMost(356.dp)

    val targetCorner = when (mode) {
        IslandMode.HIDDEN -> if (isNotch) 22.dp else settings.cornerRadiusDp.dp
        IslandMode.EXPANDED -> (settings.cornerRadiusDp + 6f).coerceIn(22f, 38f).dp
        else -> settings.cornerRadiusDp.dp
    }

    val width by animateDpAsState(targetWidth, animationSpec = dpSpec, label = "island_width")
    val corner by animateDpAsState(targetCorner, animationSpec = dpSpec, label = "island_corner")
    val islandShape = if (isNotch) {
        RoundedCornerShape(topStart = 0.dp, topEnd = 0.dp, bottomStart = corner, bottomEnd = corner)
    } else {
        RoundedCornerShape(corner)
    }

    val borderBrush = if (mode == IslandMode.EXPANDED) {
        Brush.linearGradient(
            listOf(
                accent.copy(alpha = 0.55f),
                Color.White.copy(alpha = 0.14f),
                AccentCyan.copy(alpha = 0.35f)
            )
        )
    } else {
        Brush.linearGradient(
            listOf(
                Color.White.copy(alpha = 0.16f),
                Color.White.copy(alpha = 0.06f)
            )
        )
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = if (isNotch) 0.dp else 8.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = if (isNotch) Alignment.Top else Alignment.CenterVertically
    ) {
        if (isNotch) {
            NotchEar(flipHorizontal = false, size = 12.dp)
        }
        Box(
            modifier = Modifier
                .testTag("dynamic_island_capsule")
                .semantics { contentDescription = "Dynamic Island ${mode.labelUz}" }
                .shadow(
                    elevation = if (mode == IslandMode.EXPANDED) 24.dp else 10.dp,
                    shape = islandShape,
                    ambientColor = accent.copy(alpha = 0.35f),
                    spotColor = accent.copy(alpha = 0.45f)
                )
                .width(width)
                .clip(islandShape)
                .background(IslandPitchBlack)
                .then(
                    if (isNotch) Modifier else Modifier.border(1.dp, borderBrush, islandShape)
                )
                .pointerInput(mode) {
                    detectVerticalDragGestures { _, dragAmount ->
                        if (dragAmount < -14f) onSwipeUp()
                    }
                }
                .combinedClickable(
                    onClick = onTap,
                    onLongClick = onLongPress
                )
                .padding(top = if (isNotch && mode == IslandMode.EXPANDED) 6.dp else 0.dp),
            contentAlignment = Alignment.Center
        ) {
            AnimatedContent(
                targetState = Pair(mode, activity),
                transitionSpec = {
                    if (animate) {
                        (fadeIn(tween(220)) + scaleIn(initialScale = 0.94f, animationSpec = tween(220)))
                            .togetherWith(fadeOut(tween(140)) + scaleOut(targetScale = 0.94f))
                    } else {
                        fadeIn(tween(60)).togetherWith(fadeOut(tween(60)))
                    }
                },
                label = "island_content"
            ) { (currentMode, currentActivity) ->
                when (currentMode) {
                    IslandMode.HIDDEN -> {
                        Box(
                            modifier = Modifier
                                .height(if (isNotch) 30.dp else 26.dp)
                                .fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(if (isNotch) 10.dp else 12.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF1A1F2E))
                            )
                        }
                    }

                    IslandMode.MINIMAL -> {
                        Row(
                            modifier = Modifier
                                .height((36.dp * settings.heightScale).coerceIn(32.dp, 46.dp))
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CompactLeadingVisual(currentActivity, accent)
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF161A26))
                            )
                            CompactTrailingDot(currentActivity, accent)
                        }
                    }

                    IslandMode.COMPACT -> {
                        CompactIslandRow(
                            activity = currentActivity,
                            height = (38.dp * settings.heightScale).coerceIn(34.dp, 48.dp),
                            accentColor = accent,
                            animate = animate
                        )
                    }

                    IslandMode.EXPANDED -> {
                        IslandExpandedContent(
                            activity = currentActivity,
                            accentColor = accent,
                            animate = animate,
                            callbacks = callbacks
                        )
                    }
                }
            }
        }
        if (isNotch) {
            NotchEar(flipHorizontal = true, size = 12.dp)
        }

        // Detached secondary bubble for Dual Activity mode
        AnimatedVisibility(
            visible = secondaryBubble != null && mode != IslandMode.EXPANDED && mode != IslandMode.HIDDEN,
            enter = fadeIn() + scaleIn(spring(dampingRatio = Spring.DampingRatioMediumBouncy)),
            exit = fadeOut() + scaleOut()
        ) {
            secondaryBubble?.let { bubble ->
                Row {
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .testTag("dynamic_island_secondary_bubble")
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(IslandPitchBlack)
                            .border(
                                1.dp,
                                Color(bubble.accentHex).copy(alpha = 0.55f),
                                CircleShape
                            )
                            .combinedClickable(onClick = onLongPress),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Timer,
                            contentDescription = bubble.label,
                            tint = Color(bubble.accentHex),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactIslandRow(
    activity: IslandActivity,
    height: Dp,
    accentColor: Color,
    animate: Boolean
) {
    Row(
        modifier = Modifier
            .height(height)
            .fillMaxWidth()
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f, fill = false)
        ) {
            CompactLeadingVisual(activity, accentColor)
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = compactPrimaryText(activity),
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = if (activity is IslandActivity.Call || activity is IslandActivity.Timer)
                        JetBrainsMonoFontFamily else MaterialTheme.typography.titleSmall.fontFamily,
                    fontWeight = FontWeight.SemiBold
                ),
                color = compactTextColor(activity),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        when (activity) {
            is IslandActivity.Music -> AnimatedWaveformBars(
                isPlaying = activity.track.isPlaying,
                colors = listOf(AccentViolet, AccentMagenta, AccentCyan),
                width = 24.dp,
                height = 16.dp,
                animate = animate
            )
            is IslandActivity.Call -> AnimatedWaveformBars(
                isPlaying = true,
                colors = listOf(AccentMint, AccentAmber, AccentCoral),
                width = 24.dp,
                height = 16.dp,
                animate = animate
            )
            is IslandActivity.VoiceRecord -> AnimatedWaveformBars(
                isPlaying = activity.isRecording,
                colors = listOf(AccentCoral, AccentAmber),
                width = 24.dp,
                height = 16.dp,
                animate = animate
            )
            is IslandActivity.Battery -> Text(
                text = "${activity.level}%",
                style = MaterialTheme.typography.labelMedium,
                color = if (activity.isCharging) AccentMint else AccentCyan
            )
            is IslandActivity.Weather -> Text(
                text = "${activity.tempC}°C",
                style = MaterialTheme.typography.labelMedium,
                color = AccentCyan
            )
            is IslandActivity.Download -> Text(
                text = "${activity.progressPercent}%",
                style = MaterialTheme.typography.labelMedium,
                color = AccentCyan
            )
            is IslandActivity.Compass -> Text(
                text = "${activity.azimuthDeg}°",
                style = MaterialTheme.typography.labelMedium,
                color = AccentAmber
            )
            is IslandActivity.NetworkSpeed -> Text(
                text = "↓${activity.downKbps}",
                style = MaterialTheme.typography.labelSmall,
                color = AccentMint
            )
            else -> CompactTrailingDot(activity, accentColor)
        }
    }
}

@Composable
private fun CompactLeadingVisual(activity: IslandActivity, accentColor: Color) {
    when (activity) {
        is IslandActivity.Music -> {
            val previewPainter = if (LocalInspectionMode.current) {
                painterResource(R.drawable.img_album_gravity_1798434532340)
            } else null
            AsyncImage(
                model = R.drawable.img_album_gravity_1798434532340,
                contentDescription = null,
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(22.dp)
                    .clip(RoundedCornerShape(6.dp))
            )
        }
        is IslandActivity.Call -> Icon(Icons.Rounded.Call, null, tint = AccentMint, modifier = Modifier.size(16.dp))
        is IslandActivity.Timer -> Icon(Icons.Rounded.Timer, null, tint = AccentAmber, modifier = Modifier.size(16.dp))
        is IslandActivity.Battery -> Icon(
            Icons.Rounded.BatteryChargingFull,
            null,
            tint = if (activity.isCharging) AccentMint else AccentCyan,
            modifier = Modifier.size(16.dp)
        )
        is IslandActivity.Weather -> Icon(Icons.Rounded.Cloud, null, tint = AccentCyan, modifier = Modifier.size(16.dp))
        is IslandActivity.Download -> Icon(Icons.Rounded.Download, null, tint = AccentCyan, modifier = Modifier.size(16.dp))
        is IslandActivity.Notification -> Icon(Icons.Rounded.NotificationsActive, null, tint = AccentMagenta, modifier = Modifier.size(15.dp))
        is IslandActivity.Navigation -> Icon(Icons.Rounded.TurnRight, null, tint = AccentMint, modifier = Modifier.size(16.dp))
        is IslandActivity.VoiceRecord -> Icon(Icons.Rounded.Mic, null, tint = AccentCoral, modifier = Modifier.size(15.dp))
        is IslandActivity.Sports -> Icon(Icons.Rounded.SportsSoccer, null, tint = AccentMint, modifier = Modifier.size(15.dp))
        is IslandActivity.Delivery -> Icon(Icons.Rounded.LocalShipping, null, tint = AccentAmber, modifier = Modifier.size(15.dp))
        is IslandActivity.Clipboard -> Icon(Icons.Rounded.ContentPaste, null, tint = AccentViolet, modifier = Modifier.size(15.dp))
        is IslandActivity.NetworkSpeed -> Icon(Icons.Rounded.Speed, null, tint = AccentMint, modifier = Modifier.size(15.dp))
        is IslandActivity.Compass -> Icon(Icons.Rounded.Explore, null, tint = AccentAmber, modifier = Modifier.size(15.dp))
        is IslandActivity.GamingMode -> Icon(Icons.Rounded.SportsEsports, null, tint = AccentMagenta, modifier = Modifier.size(15.dp))
        is IslandActivity.AiReply -> Icon(Icons.Rounded.AutoAwesome, null, tint = accentColor, modifier = Modifier.size(15.dp))
        is IslandActivity.SystemAlert -> Icon(Icons.Rounded.Verified, null, tint = accentColor, modifier = Modifier.size(15.dp))
        IslandActivity.Idle -> Box(
            modifier = Modifier
                .size(9.dp)
                .clip(CircleShape)
                .background(accentColor)
        )
    }
}

@Composable
private fun CompactTrailingDot(activity: IslandActivity, accentColor: Color) {
    val dotColor = when (activity) {
        is IslandActivity.Call, is IslandActivity.Navigation -> AccentMint
        is IslandActivity.VoiceRecord -> AccentCoral
        is IslandActivity.Timer, is IslandActivity.Delivery -> AccentAmber
        is IslandActivity.Weather, is IslandActivity.Download -> AccentCyan
        else -> accentColor
    }
    Box(
        modifier = Modifier
            .size(8.dp)
            .clip(CircleShape)
            .background(dotColor)
    )
}

private fun compactPrimaryText(activity: IslandActivity): String = when (activity) {
    is IslandActivity.Music -> activity.track.title
    is IslandActivity.Call -> if (activity.isIncoming) "Qo‘ng‘iroq" else formatDuration(activity.durationSec)
    is IslandActivity.Timer -> formatDuration(activity.remainingSec)
    is IslandActivity.Navigation -> activity.distanceText
    is IslandActivity.VoiceRecord -> formatDuration(activity.durationSec)
    is IslandActivity.Sports -> "${activity.homeScore}:${activity.awayScore}"
    is IslandActivity.Delivery -> "${activity.etaMinutes} daq"
    is IslandActivity.Battery -> if (activity.isCharging) "Zaryad" else "Batareya"
    is IslandActivity.Weather -> activity.city
    is IslandActivity.Download -> activity.title
    is IslandActivity.Notification -> activity.appName
    is IslandActivity.Clipboard -> "Nusxa"
    is IslandActivity.NetworkSpeed -> activity.networkType
    is IslandActivity.Compass -> activity.cardinalUz
    is IslandActivity.GamingMode -> "${activity.fpsEstimate} FPS"
    is IslandActivity.AiReply -> "Gemini AI"
    is IslandActivity.SystemAlert -> activity.title
    IslandActivity.Idle -> "Tayyor"
}

private fun compactTextColor(activity: IslandActivity): Color = when (activity) {
    is IslandActivity.Call -> AccentMint
    is IslandActivity.Timer -> AccentAmber
    is IslandActivity.VoiceRecord -> AccentCoral
    else -> Color.White
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SamsungNowBarCard(
    activity: IslandActivity,
    accentColor: Color,
    animate: Boolean,
    onTap: () -> Unit,
    callbacks: IslandCallbacks,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .testTag("samsung_now_bar")
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .shadow(20.dp, RoundedCornerShape(28.dp), ambientColor = accentColor.copy(alpha = 0.25f))
            .clip(RoundedCornerShape(28.dp))
            .background(
                Brush.linearGradient(
                    listOf(
                        Color(0xEE11141E),
                        Color(0xF50B0C12)
                    )
                )
            )
            .border(
                1.dp,
                Brush.linearGradient(
                    listOf(Color.White.copy(alpha = 0.22f), accentColor.copy(alpha = 0.35f))
                ),
                RoundedCornerShape(28.dp)
            )
            .combinedClickable(onClick = onTap, onLongClick = onTap)
    ) {
        IslandExpandedContent(
            activity = activity,
            accentColor = accentColor,
            animate = animate,
            callbacks = callbacks
        )
    }
}

/**
 * Draws the subtle inverted concave corner fillet ("ear") so a bezel-merged
 * waterdrop/U/V camera notch flows smoothly out of the phone's top frame.
 */
@Composable
private fun NotchEar(
    flipHorizontal: Boolean,
    size: Dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val path = if (!flipHorizontal) {
            Path().apply {
                moveTo(w, 0f)
                lineTo(0f, 0f)
                quadraticTo(w, 0f, w, h)
                close()
            }
        } else {
            Path().apply {
                moveTo(0f, 0f)
                lineTo(w, 0f)
                quadraticTo(0f, 0f, 0f, h)
                close()
            }
        }
        drawPath(path = path, color = IslandPitchBlack)
    }
}
