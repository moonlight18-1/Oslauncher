package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AirplanemodeActive
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.BrightnessHigh
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.ControlTileDark
import com.example.ui.theme.IosBlue
import com.example.ui.theme.IosGreen
import com.example.ui.theme.IosIndigo
import com.example.ui.theme.IosOrange
import com.example.ui.theme.IosPurple
import kotlin.math.roundToInt

@Composable
fun ControlCenterOverlay(
    isWifiConnected: Boolean,
    isFlashlightOn: Boolean,
    isFocusSilentOn: Boolean,
    isDarkAppearance: Boolean,
    isMediaPlaying: Boolean,
    hasAudioPlaylist: Boolean,
    mediaTrackTitle: String,
    mediaTrackArtist: String,
    brightnessFraction: Float,
    volumeFraction: Float,
    batteryPercent: Int,
    onDismiss: () -> Unit,
    onOpenWifi: () -> Unit,
    onOpenBluetooth: () -> Unit,
    onToggleFocusSilent: () -> Unit,
    onToggleFlashlight: () -> Unit,
    onToggleDarkAppearance: () -> Unit,
    onPickLocalMusic: () -> Unit,
    onToggleMediaPlay: () -> Unit,
    onPreviousMediaTrack: () -> Unit,
    onNextMediaTrack: () -> Unit,
    onStartTimer: () -> Unit,
    onBrightnessChange: (Float) -> Unit,
    onVolumeChange: (Float) -> Unit,
    onShowLockScreen: () -> Unit,
    onOpenLauncherSettings: () -> Unit,
    onOpenSystemSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xAA0A0A0F))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top))
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 14.dp)
            .testTag("control_center_overlay")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Control Center • $batteryPercent%",
                    color = Color(0xCCFFFFFF),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Color(0x33FFFFFF))
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Close Control Center", tint = Color.White, modifier = Modifier.size(18.dp))
                }
            }

            // Row 1: Connectivity 2x2 + Media Card
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(158.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Connectivity 2x2
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(24.dp))
                        .background(ControlTileDark)
                        .border(0.7.dp, Color(0x33FFFFFF), RoundedCornerShape(24.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        ControlCircleIcon(
                            icon = Icons.Default.AirplanemodeActive,
                            contentDescription = "System Settings",
                            active = false,
                            activeColor = IosOrange,
                            onClick = onOpenSystemSettings
                        )
                        ControlCircleIcon(
                            icon = Icons.Default.Wifi,
                            contentDescription = "Wi-Fi",
                            active = isWifiConnected,
                            activeColor = IosBlue,
                            onClick = onOpenWifi
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        ControlCircleIcon(
                            icon = Icons.Default.Bluetooth,
                            contentDescription = "Bluetooth",
                            active = true,
                            activeColor = IosBlue,
                            onClick = onOpenBluetooth
                        )
                        ControlCircleIcon(
                            icon = Icons.Default.NotificationsOff,
                            contentDescription = "Focus Silent",
                            active = isFocusSilentOn,
                            activeColor = IosIndigo,
                            onClick = onToggleFocusSilent
                        )
                    }
                }

                // Media Player Card
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(24.dp))
                        .background(ControlTileDark)
                        .border(0.7.dp, Color(0x33FFFFFF), RoundedCornerShape(24.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(9.dp))
                                .background(Brush.linearGradient(listOf(Color(0xFFFA243C), IosPurple)))
                                .clickable(onClick = onPickLocalMusic),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.LibraryMusic, contentDescription = "Pick Phone Audio", tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clickable(onClick = onPickLocalMusic)
                        ) {
                            Text(
                                text = mediaTrackTitle,
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = mediaTrackArtist,
                                color = Color(0xFFAEAEB2),
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onPreviousMediaTrack, modifier = Modifier.size(34.dp)) {
                            Icon(
                                imageVector = Icons.Default.SkipPrevious,
                                contentDescription = "Previous Track",
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        IconButton(
                            onClick = if (hasAudioPlaylist) onToggleMediaPlay else onPickLocalMusic,
                            modifier = Modifier.size(38.dp)
                        ) {
                            Icon(
                                imageVector = if (isMediaPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = "Play or Pause",
                                tint = Color.White,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        IconButton(onClick = onNextMediaTrack, modifier = Modifier.size(34.dp)) {
                            Icon(
                                imageVector = Icons.Default.SkipNext,
                                contentDescription = "Next Track",
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }

            // Row 2: Quick Toggles Left + Vertical Brightness & Volume Sliders Right
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(158.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ControlActionTile(
                            icon = Icons.Default.DarkMode,
                            label = "Dark",
                            active = isDarkAppearance,
                            activeColor = IosIndigo,
                            onClick = onToggleDarkAppearance,
                            modifier = Modifier.weight(1f)
                        )
                        ControlActionTile(
                            icon = Icons.Default.Lock,
                            label = "Lock",
                            active = false,
                            activeColor = IosBlue,
                            onClick = onShowLockScreen,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ControlActionTile(
                            icon = Icons.Default.FlashlightOn,
                            label = "Torch",
                            active = isFlashlightOn,
                            activeColor = Color(0xFFFFD60A),
                            onClick = onToggleFlashlight,
                            modifier = Modifier.weight(1f)
                        )
                        ControlActionTile(
                            icon = Icons.Default.Timer,
                            label = "Timer",
                            active = false,
                            activeColor = IosOrange,
                            onClick = {
                                onStartTimer()
                                onDismiss()
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Vertical Brightness & Volume Sliders
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    IosVerticalSlider(
                        value = brightnessFraction,
                        icon = Icons.Default.BrightnessHigh,
                        contentDescription = "Screen Brightness",
                        onValueChange = onBrightnessChange,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                    IosVerticalSlider(
                        value = volumeFraction,
                        icon = Icons.Default.VolumeUp,
                        contentDescription = "Media Volume",
                        onValueChange = onVolumeChange,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                }
            }

            // Row 3: Bottom Shortcuts
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ControlWidePill(
                    icon = Icons.Default.Tune,
                    label = "Launcher Settings",
                    tint = IosBlue,
                    onClick = onOpenLauncherSettings,
                    modifier = Modifier.weight(1f)
                )
                ControlWidePill(
                    icon = Icons.Default.Settings,
                    label = "Android Settings",
                    tint = IosGreen,
                    onClick = onOpenSystemSettings,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun ControlCircleIcon(
    icon: ImageVector,
    contentDescription: String,
    active: Boolean,
    activeColor: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(54.dp)
            .clip(CircleShape)
            .background(if (active) activeColor else Color(0x33FFFFFF))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = Color.White,
            modifier = Modifier.size(24.dp)
        )
    }
}

@Composable
private fun ControlActionTile(
    icon: ImageVector,
    label: String,
    active: Boolean,
    activeColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxHeight()
            .clip(RoundedCornerShape(20.dp))
            .background(if (active) Color(0xEEFFFFFF) else ControlTileDark)
            .border(0.7.dp, Color(0x33FFFFFF), RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (active) activeColor else Color.White,
                modifier = Modifier.size(24.dp)
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = label,
                color = if (active) Color.Black else Color(0xCCFFFFFF),
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun IosVerticalSlider(
    value: Float,
    icon: ImageVector,
    contentDescription: String,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    var heightPx = remember { 1 }
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(ControlTileDark)
            .border(0.7.dp, Color(0x33FFFFFF), RoundedCornerShape(24.dp))
            .onSizeChanged { heightPx = it.height.coerceAtLeast(1) }
            .pointerInput(Unit) {
                detectVerticalDragGestures { change, dragAmount ->
                    change.consume()
                    val delta = -dragAmount / heightPx.toFloat()
                    onValueChange((value + delta).coerceIn(0.05f, 1f))
                }
            },
        contentAlignment = Alignment.BottomCenter
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(value.coerceIn(0.08f, 1f))
                .background(Color(0xEEFFFFFF))
        )
        Column(
            modifier = Modifier.padding(bottom = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = if (value > 0.2f) Color(0xFF2C2C2E) else Color.White,
                modifier = Modifier.size(22.dp)
            )
            Text(
                text = "${(value * 100).roundToInt()}%",
                color = if (value > 0.2f) Color(0xFF48484A) else Color.White,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun ControlWidePill(
    icon: ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .height(54.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(ControlTileDark)
            .border(0.7.dp, Color(0x33FFFFFF), RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(tint.copy(alpha = 0.22f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
        }
        Text(label, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}
