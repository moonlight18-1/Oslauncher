package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
    timerRemainingSeconds: Int,
    isTimerRunning: Boolean,
    isFlashlightOn: Boolean,
    onToggleIsland: () -> Unit,
    onToggleMediaPlay: () -> Unit,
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
    val cutoutTopPadding = WindowInsets.displayCutout.asPaddingValues().calculateTopPadding()
    val immersiveTopPadding = if (cutoutTopPadding > 8.dp) cutoutTopPadding else 10.dp

    Column(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (isFullScreenImmersive) Modifier.padding(top = immersiveTopPadding)
                else Modifier.statusBarsPadding()
            )
            .padding(horizontal = 18.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (isJiggleMode) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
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
            Box(
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(34.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Left: iOS Status Clock
                    Text(
                        text = timeText,
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                        modifier = Modifier.padding(start = 4.dp)
                    )

                    // Right: Signal + Wi-Fi + Battery + Control Center tap
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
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
                                modifier = Modifier.size(15.dp)
                            )
                        }
                        IosBatteryGlyph(batteryStatus = batteryStatus)
                    }
                }

                // Center: Interactive Dynamic Island
                if (enableDynamicIsland) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .animateContentSize(
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioLowBouncy,
                                    stiffness = Spring.StiffnessMediumLow
                                )
                            )
                    ) {
                        DynamicIslandCapsule(
                            mode = dynamicIslandMode,
                            isMediaPlaying = isMediaPlaying,
                            mediaTrackTitle = mediaTrackTitle,
                            mediaTrackArtist = mediaTrackArtist,
                            timerRemainingSeconds = timerRemainingSeconds,
                            isTimerRunning = isTimerRunning,
                            isFlashlightOn = isFlashlightOn,
                            onToggleExpand = onToggleIsland,
                            onToggleMediaPlay = onToggleMediaPlay,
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

@Composable
private fun DynamicIslandCapsule(
    mode: DynamicIslandMode,
    isMediaPlaying: Boolean,
    mediaTrackTitle: String,
    mediaTrackArtist: String,
    timerRemainingSeconds: Int,
    isTimerRunning: Boolean,
    isFlashlightOn: Boolean,
    onToggleExpand: () -> Unit,
    onToggleMediaPlay: () -> Unit,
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
                    .height(32.dp)
                    .padding(horizontal = if (hasActiveActivity) 12.dp else 18.dp),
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
                    // Subtle camera lens dot
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF141824))
                    )
                }

                Spacer(Modifier.width(if (hasActiveActivity) 24.dp else 44.dp))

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
                    .width(332.dp)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (mode == DynamicIslandMode.EXPANDED_TIMER || timerRemainingSeconds > 0) {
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
                                Text(
                                    text = "Timer",
                                    color = Color(0xFFAEAEB2),
                                    fontSize = 12.sp
                                )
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
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(11.dp))
                                    .background(Brush.linearGradient(listOf(IosPurple, IosBlue))),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MusicNote,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp)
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
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            IconButton(
                                onClick = onToggleMediaPlay,
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(Color(0x28FFFFFF))
                            ) {
                                Icon(
                                    imageVector = if (isMediaPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                    contentDescription = "Play or Pause",
                                    tint = Color.White
                                )
                            }
                            IconButton(
                                onClick = onNextMediaTrack,
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(Color(0x28FFFFFF))
                            ) {
                                Icon(
                                    imageVector = Icons.Default.SkipNext,
                                    contentDescription = "Next Track",
                                    tint = Color.White
                                )
                            }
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
                            .clickable(onClick = onStartTimer)
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Timer,
                                contentDescription = null,
                                tint = IosOrange,
                                modifier = Modifier.size(15.dp)
                            )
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
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Tune,
                                contentDescription = null,
                                tint = IosTeal,
                                modifier = Modifier.size(15.dp)
                            )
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
    Canvas(modifier = Modifier.size(width = 16.dp, height = 11.dp)) {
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
                .width(24.dp)
                .height(12.dp)
                .clip(RoundedCornerShape(4.dp))
                .border(1.dp, Color(0xBBFFFFFF), RoundedCornerShape(4.dp))
                .padding(1.8.dp)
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
                    .height(9.dp)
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
