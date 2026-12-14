package com.example.ui.components

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.ViewCompat
import com.example.model.BatteryStatus
import com.example.model.DynamicIslandMode
import com.example.ui.theme.IosBlue
import com.example.ui.theme.IosGreen
import com.example.ui.theme.IosOrange
import com.example.ui.theme.IosPurple
import com.example.ui.theme.IosTeal
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun IosStatusBarAndIsland(
    currentTimeMillis: Long,
    batteryStatus: BatteryStatus,
    isWifiConnected: Boolean,
    enableDynamicIsland: Boolean,
    isFullScreenImmersive: Boolean,
    dynamicIslandMode: DynamicIslandMode,
    isJiggleMode: Boolean,
    isMediaPlaying: Boolean,
    mediaTrackTitle: String,
    mediaTrackArtist: String,
    audioPositionMs: Long,
    audioDurationMs: Long,
    hasAudioPlaylist: Boolean,
    timerRemainingSeconds: Int,
    isTimerRunning: Boolean,
    isFlashlightOn: Boolean,
    onToggleIsland: () -> Unit,
    onPickLocalMusic: () -> Unit,
    onToggleMediaPlay: () -> Unit,
    onPreviousMediaTrack: () -> Unit,
    onNextMediaTrack: () -> Unit,
    onStartTimer: () -> Unit,
    onToggleTimerPause: () -> Unit,
    onCancelTimer: () -> Unit,
    onOpenControlCenter: () -> Unit,
    onOpenWidgetGallery: () -> Unit,
    onExitJiggleMode: () -> Unit,
    modifier: Modifier = Modifier
) {
    val timeText = remember(currentTimeMillis / 10000L) {
        SimpleDateFormat("h:mm", Locale.US).format(Date(currentTimeMillis))
    }

    val view = LocalView.current
    val density = LocalDensity.current
    val cutoutTopFromInsets = WindowInsets.displayCutout.asPaddingValues().calculateTopPadding()
    val rootCutout = ViewCompat.getRootWindowInsets(view)?.displayCutout
    val topRectWidthPx = rootCutout?.boundingRects
        ?.filter { it.top <= 16 && it.height() > 0 }
        ?.maxOfOrNull { it.width() }
        ?: 0
    val hasNotch = cutoutTopFromInsets > 14.dp
    val hasWideNotch = hasNotch && with(density) { topRectWidthPx.toDp() > 64.dp }

    // Keep left clock and right battery locked inside the notch ears on notched phones,
    // instead of pushing the whole status bar down below the notch.
    val statusRowHeight = if (hasNotch) cutoutTopFromInsets.coerceAtLeast(36.dp) else 36.dp
    val topOuterPadding = if (isFullScreenImmersive) {
        if (hasNotch) 0.dp else 8.dp
    } else {
        0.dp
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (isFullScreenImmersive) Modifier.padding(top = topOuterPadding)
                else Modifier.statusBarsPadding()
            )
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (isJiggleMode) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = if (hasNotch) cutoutTopFromInsets else 4.dp)
                    .height(44.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0x66FFFFFF))
                        .border(0.8.dp, Color(0x77FFFFFF), RoundedCornerShape(20.dp))
                        .clickable(onClick = onOpenWidgetGallery)
                        .padding(horizontal = 14.dp, vertical = 7.dp)
                        .testTag("add_widget_button")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Add Widget",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "Edit",
                            color = Color.White,
                            style = MaterialTheme.typography.titleMedium,
                            fontSize = 14.sp
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0x99FFFFFF))
                        .clickable(onClick = onExitJiggleMode)
                        .padding(horizontal = 16.dp, vertical = 7.dp)
                        .testTag("done_jiggle_button")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Done",
                            tint = Color.Black,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "Done",
                            color = Color.Black,
                            style = MaterialTheme.typography.titleMedium,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        } else {
            Box(modifier = Modifier.fillMaxWidth()) {
                // Status row pinned in the top ears (clock left, signal + wifi + battery right)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(statusRowHeight),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = timeText,
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.5.sp,
                        modifier = Modifier.padding(start = 6.dp)
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(onClick = onOpenControlCenter)
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                            .testTag("control_center_trigger")
                    ) {
                        IosSignalBars()
                        if (isWifiConnected) {
                            Icon(
                                imageVector = Icons.Default.Wifi,
                                contentDescription = "Wi-Fi Connected",
                                tint = Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                        IosBatteryGlyph(batteryStatus = batteryStatus)
                    }
                }

                // Dynamic Island: on wide-notch phones, keep compact tap target discreet or drop below notch when active/expanded
                if (enableDynamicIsland) {
                    val isExpanded = dynamicIslandMode != DynamicIslandMode.COMPACT
                    val hasActiveActivity = isMediaPlaying || timerRemainingSeconds > 0 || isFlashlightOn
                    val islandTopOffset = when {
                        isExpanded && hasNotch -> cutoutTopFromInsets + 2.dp
                        hasWideNotch && hasActiveActivity -> cutoutTopFromInsets + 2.dp
                        hasWideNotch -> 0.dp
                        hasNotch -> ((cutoutTopFromInsets - 30.dp) / 2f).coerceAtLeast(2.dp)
                        else -> 2.dp
                    }

                    Box(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = islandTopOffset)
                            .animateContentSize(
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioLowBouncy,
                                    stiffness = Spring.StiffnessMediumLow
                                )
                            )
                    ) {
                        if (hasWideNotch && !isExpanded && !hasActiveActivity) {
                            // Invisible/subtle touch pill below notch edge so user can still tap to expand Dynamic Island
                            Box(
                                modifier = Modifier
                                    .padding(top = (cutoutTopFromInsets - 6.dp).coerceAtLeast(18.dp))
                                    .width(90.dp)
                                    .height(14.dp)
                                    .clip(CircleShape)
                                    .background(Color(0x66000000))
                                    .border(0.5.dp, Color(0x33FFFFFF), CircleShape)
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null,
                                        onClick = onToggleIsland
                                    )
                                    .testTag("dynamic_island_capsule")
                            )
                        } else {
                            DynamicIslandCapsule(
                                mode = dynamicIslandMode,
                                isMediaPlaying = isMediaPlaying,
                                mediaTrackTitle = mediaTrackTitle,
                                mediaTrackArtist = mediaTrackArtist,
                                audioPositionMs = audioPositionMs,
                                audioDurationMs = audioDurationMs,
                                hasAudioPlaylist = hasAudioPlaylist,
                                timerRemainingSeconds = timerRemainingSeconds,
                                isTimerRunning = isTimerRunning,
                                isFlashlightOn = isFlashlightOn,
                                onToggleExpand = onToggleIsland,
                                onPickLocalMusic = onPickLocalMusic,
                                onToggleMediaPlay = onToggleMediaPlay,
                                onPreviousMediaTrack = onPreviousMediaTrack,
                                onNextMediaTrack = onNextMediaTrack,
                                onStartTimer = onStartTimer,
                                onToggleTimerPause = onToggleTimerPause,
                                onCancelTimer = onCancelTimer,
                                onOpenControlCenter = onOpenControlCenter
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DynamicIslandCapsule(
    mode: DynamicIslandMode,
    isMediaPlaying: Boolean,
    mediaTrackTitle: String,
    mediaTrackArtist: String,
    audioPositionMs: Long,
    audioDurationMs: Long,
    hasAudioPlaylist: Boolean,
    timerRemainingSeconds: Int,
    isTimerRunning: Boolean,
    isFlashlightOn: Boolean,
    onToggleExpand: () -> Unit,
    onPickLocalMusic: () -> Unit,
    onToggleMediaPlay: () -> Unit,
    onPreviousMediaTrack: () -> Unit,
    onNextMediaTrack: () -> Unit,
    onStartTimer: () -> Unit,
    onToggleTimerPause: () -> Unit,
    onCancelTimer: () -> Unit,
    onOpenControlCenter: () -> Unit
) {
    val isExpanded = mode != DynamicIslandMode.COMPACT
    val hasActiveActivity = isMediaPlaying || timerRemainingSeconds > 0 || isFlashlightOn

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(if (isExpanded) 28.dp else 20.dp))
            .background(Color.Black)
            .border(
                width = 0.7.dp,
                color = Color(0x44FFFFFF),
                shape = RoundedCornerShape(if (isExpanded) 28.dp else 20.dp)
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onToggleExpand
            )
            .testTag("dynamic_island_capsule")
    ) {
        if (!isExpanded) {
            Row(
                modifier = Modifier
                    .height(30.dp)
                    .padding(horizontal = if (hasActiveActivity) 12.dp else 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (isMediaPlaying) {
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(IosPurple, IosBlue))),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.MusicNote,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(10.dp)
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF141824))
                    )
                }

                Spacer(Modifier.width(if (hasActiveActivity) 20.dp else 38.dp))

                if (timerRemainingSeconds > 0) {
                    val mins = timerRemainingSeconds / 60
                    val secs = timerRemainingSeconds % 60
                    Text(
                        text = String.format(Locale.US, "%d:%02d", mins, secs),
                        color = IosOrange,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                } else if (isFlashlightOn) {
                    Icon(
                        imageVector = Icons.Default.FlashlightOn,
                        contentDescription = "Flashlight Active",
                        tint = IosOrange,
                        modifier = Modifier.size(13.dp)
                    )
                } else if (isMediaPlaying) {
                    val eqTransition = rememberInfiniteTransition(label = "islandEq")
                    val bar1 by eqTransition.animateFloat(
                        initialValue = 4f,
                        targetValue = 13f,
                        animationSpec = infiniteRepeatable(tween(420), RepeatMode.Reverse),
                        label = "eq1"
                    )
                    val bar2 by eqTransition.animateFloat(
                        initialValue = 13f,
                        targetValue = 5f,
                        animationSpec = infiniteRepeatable(tween(340), RepeatMode.Reverse),
                        label = "eq2"
                    )
                    val bar3 by eqTransition.animateFloat(
                        initialValue = 6f,
                        targetValue = 12f,
                        animationSpec = infiniteRepeatable(tween(480), RepeatMode.Reverse),
                        label = "eq3"
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(Modifier.width(2.dp).height(bar1.dp).background(IosTeal, CircleShape))
                        Box(Modifier.width(2.dp).height(bar2.dp).background(IosBlue, CircleShape))
                        Box(Modifier.width(2.dp).height(bar3.dp).background(IosPurple, CircleShape))
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .width(334.dp)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (mode == DynamicIslandMode.EXPANDED_TIMER && timerRemainingSeconds > 0) {
                    val mins = timerRemainingSeconds / 60
                    val secs = timerRemainingSeconds % 60
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(IosOrange.copy(alpha = 0.22f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Timer,
                                    contentDescription = "Timer",
                                    tint = IosOrange,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column {
                                Text(text = "Timer", color = Color(0xFFAEAEB2), fontSize = 12.sp)
                                Text(
                                    text = String.format(Locale.US, "%02d:%02d", mins, secs),
                                    color = IosOrange,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            IconButton(
                                onClick = onToggleTimerPause,
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(IosOrange.copy(alpha = 0.25f))
                            ) {
                                Icon(
                                    imageVector = if (isTimerRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                                    contentDescription = "Toggle Timer",
                                    tint = IosOrange
                                )
                            }
                            IconButton(
                                onClick = onCancelTimer,
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(Color(0x33FFFFFF))
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Cancel Timer",
                                    tint = Color.White
                                )
                            }
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(11.dp))
                                    .background(Brush.linearGradient(listOf(Color(0xFFFA243C), IosPurple))),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MusicNote,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = mediaTrackTitle,
                                    color = Color.White,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = mediaTrackArtist,
                                    color = Color(0xFFAEAEB2),
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            if (hasAudioPlaylist) {
                                IconButton(
                                    onClick = onPreviousMediaTrack,
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(Icons.Default.SkipPrevious, contentDescription = "Previous", tint = Color.White, modifier = Modifier.size(20.dp))
                                }
                            }
                            IconButton(
                                onClick = if (hasAudioPlaylist) onToggleMediaPlay else onPickLocalMusic,
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(Color(0x28FFFFFF))
                            ) {
                                Icon(
                                    imageVector = if (isMediaPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                    contentDescription = "Play or Pause",
                                    tint = Color.White
                                )
                            }
                            if (hasAudioPlaylist) {
                                IconButton(
                                    onClick = onNextMediaTrack,
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(Icons.Default.SkipNext, contentDescription = "Next Track", tint = Color.White, modifier = Modifier.size(20.dp))
                                }
                            }
                        }
                    }

                    if (hasAudioPlaylist && audioDurationMs > 0L) {
                        val progress = (audioPositionMs.toFloat() / audioDurationMs.toFloat()).coerceIn(0f, 1f)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .clip(CircleShape)
                                .background(Color(0x33FFFFFF))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(progress)
                                    .height(4.dp)
                                    .background(Color.White, CircleShape)
                            )
                        }
                    }
                }

                // Quick Island Actions Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0x22FFFFFF))
                            .clickable(onClick = onPickLocalMusic)
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(Icons.Default.LibraryMusic, contentDescription = null, tint = Color(0xFFFF375F), modifier = Modifier.size(14.dp))
                            Text("Pick Audio", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0x22FFFFFF))
                            .clickable(onClick = onStartTimer)
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(Icons.Default.Timer, contentDescription = null, tint = IosOrange, modifier = Modifier.size(14.dp))
                            Text("5m Timer", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0x22FFFFFF))
                            .clickable {
                                onToggleExpand()
                                onOpenControlCenter()
                            }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(Icons.Default.Tune, contentDescription = null, tint = IosTeal, modifier = Modifier.size(14.dp))
                            Text("Controls", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun IosSignalBars() {
    Canvas(modifier = Modifier.size(width = 15.dp, height = 10.dp)) {
        val barWidth = size.width / 5.5f
        val gap = barWidth * 0.45f
        val heights = listOf(0.32f, 0.52f, 0.74f, 1.0f)
        heights.forEachIndexed { index, ratio ->
            val h = size.height * ratio
            val x = index * (barWidth + gap)
            drawRoundRect(
                color = Color.White,
                topLeft = Offset(x, size.height - h),
                size = Size(barWidth, h),
                cornerRadius = CornerRadius(2f, 2f)
            )
        }
    }
}

@Composable
private fun IosBatteryGlyph(batteryStatus: BatteryStatus) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
        Box(
            modifier = Modifier
                .width(23.dp)
                .height(11.5.dp)
                .clip(RoundedCornerShape(3.5.dp))
                .border(1.dp, Color(0xBBFFFFFF), RoundedCornerShape(3.5.dp))
                .padding(1.6.dp)
        ) {
            val fraction = (batteryStatus.levelPercent / 100f).coerceIn(0.08f, 1f)
            val fillColor = when {
                batteryStatus.isCharging -> IosGreen
                batteryStatus.levelPercent <= 20 -> Color(0xFFFF3B30)
                else -> Color.White
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction)
                    .height(8.5.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(fillColor)
            )
        }
        if (batteryStatus.isCharging) {
            Icon(
                imageVector = Icons.Default.Bolt,
                contentDescription = "Charging",
                tint = IosGreen,
                modifier = Modifier.size(12.dp)
            )
        } else {
            Text(
                text = "${batteryStatus.levelPercent}%",
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
