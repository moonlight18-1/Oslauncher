package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.BatteryStatus
import com.example.model.LauncherSettings
import com.example.ui.theme.IosBlue
import com.example.ui.theme.IosGreen
import com.example.ui.theme.IosYellow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

private data class LockNotification(
    val id: String,
    val title: String,
    val body: String,
    val timeAgo: String
)

@Composable
fun LockScreenOverlay(
    currentTimeMillis: Long,
    settings: LauncherSettings,
    batteryStatus: BatteryStatus,
    isFlashlightOn: Boolean,
    onToggleFlashlight: () -> Unit,
    onOpenCamera: () -> Unit,
    onUnlock: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dragOffsetY = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    val cutoutTop = WindowInsets.displayCutout.asPaddingValues().calculateTopPadding().coerceAtLeast(16.dp)

    var notifications by remember {
        mutableStateOf(
            listOf(
                LockNotification(
                    id = "n1",
                    title = "OS Launcher",
                    body = "Full-screen mode active. Swipe up to unlock.",
                    timeAgo = "now"
                ),
                LockNotification(
                    id = "n2",
                    title = "Weather • ${settings.weatherCity}",
                    body = "${settings.weatherTempC}° ${settings.weatherCondition} today",
                    timeAgo = "5m ago"
                )
            )
        )
    }

    val dateLabel = remember(currentTimeMillis / 60000L) {
        SimpleDateFormat("EEEE, MMMM d", Locale.US).format(Date(currentTimeMillis))
    }
    val clockLabel = remember(currentTimeMillis / 10000L) {
        SimpleDateFormat("h:mm", Locale.US).format(Date(currentTimeMillis))
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .offset { IntOffset(0, dragOffsetY.value.roundToInt()) }
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onVerticalDrag = { change, dragAmount ->
                        change.consume()
                        scope.launch {
                            val next = (dragOffsetY.value + dragAmount).coerceAtMost(0f)
                            dragOffsetY.snapTo(next)
                        }
                    },
                    onDragEnd = {
                        scope.launch {
                            if (dragOffsetY.value < -200f) {
                                dragOffsetY.animateTo(-1600f, spring())
                                onUnlock()
                            } else {
                                dragOffsetY.animateTo(0f, spring())
                            }
                        }
                    }
                )
            }
            .padding(top = cutoutTop, start = 22.dp, end = 22.dp, bottom = 14.dp)
            .testTag("lock_screen_overlay")
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Lock Screen Clock & Inline Widgets
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(top = 28.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.LockOpen,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = dateLabel,
                    color = Color(0xEEFFFFFF),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = clockLabel,
                    color = Color.White,
                    style = MaterialTheme.typography.displayLarge,
                    fontSize = 86.sp
                )
                Spacer(Modifier.height(14.dp))

                // Lock Screen Circular Pill Widgets
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color(0x40000000))
                            .border(0.7.dp, Color(0x55FFFFFF), RoundedCornerShape(18.dp))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Default.WbSunny, contentDescription = null, tint = IosYellow, modifier = Modifier.size(16.dp))
                        Text("${settings.weatherTempC}° ${settings.weatherCity}", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    }

                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color(0x40000000))
                            .border(0.7.dp, Color(0x55FFFFFF), RoundedCornerShape(18.dp))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(Icons.Default.Bolt, contentDescription = null, tint = IosGreen, modifier = Modifier.size(16.dp))
                        Text("${batteryStatus.levelPercent}%", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }

            // Middle Frosted Lock Screen Notification Stack
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                notifications.forEach { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .background(Color(0x661C1C1E))
                            .border(0.7.dp, Color(0x44FFFFFF), RoundedCornerShape(22.dp))
                            .clickable {
                                notifications = notifications.filterNot { it.id == item.id }
                            }
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(IosBlue),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Notifications, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(item.title, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                                Text(item.timeAgo, color = Color(0xAAFFFFFF), fontSize = 11.sp)
                            }
                            Spacer(Modifier.height(2.dp))
                            Text(item.body, color = Color(0xDDFFFFFF), fontSize = 13.sp)
                        }
                    }
                }
            }

            // Bottom Lock Screen Action Buttons (Flashlight & Camera) + Home Bar
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(if (isFlashlightOn) Color.White else Color(0x55000000))
                            .border(0.7.dp, Color(0x44FFFFFF), CircleShape)
                            .clickable(onClick = onToggleFlashlight),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.FlashlightOn,
                            contentDescription = "Flashlight",
                            tint = if (isFlashlightOn) Color.Black else Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color(0x55000000))
                            .border(0.7.dp, Color(0x55FFFFFF), RoundedCornerShape(20.dp))
                            .clickable(onClick = onUnlock)
                            .padding(horizontal = 18.dp, vertical = 10.dp)
                            .testTag("unlock_button")
                    ) {
                        Text(
                            text = "Swipe up to unlock",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(Color(0x55000000))
                            .border(0.7.dp, Color(0x44FFFFFF), CircleShape)
                            .clickable(onClick = onOpenCamera),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.PhotoCamera,
                            contentDescription = "Open Camera",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .width(136.dp)
                        .height(5.dp)
                        .clip(CircleShape)
                        .background(Color(0xDDFFFFFF))
                )
            }
        }
    }
}
