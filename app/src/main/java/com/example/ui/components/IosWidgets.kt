package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.BatteryStatus
import com.example.model.HomeSlotItem
import com.example.model.LauncherSettings
import com.example.model.WidgetSize
import com.example.model.WidgetType
import com.example.ui.theme.FitnessExerciseGreen
import com.example.ui.theme.FitnessMoveRed
import com.example.ui.theme.FitnessStandCyan
import com.example.ui.theme.IosBlue
import com.example.ui.theme.IosGreen
import com.example.ui.theme.IosOrange
import com.example.ui.theme.IosRed
import com.example.ui.theme.IosYellow
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.cos
import kotlin.math.sin

data class MusicWidgetState(
    val isPlaying: Boolean = false,
    val trackTitle: String = "No Music Selected",
    val trackArtist: String = "Tap + to pick phone audio",
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val hasPlaylist: Boolean = false,
    val onPickMusic: () -> Unit = {},
    val onTogglePlay: () -> Unit = {},
    val onPrevious: () -> Unit = {},
    val onNext: () -> Unit = {}
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun IosWidgetCard(
    widget: HomeSlotItem.WidgetItem,
    settings: LauncherSettings,
    batteryStatus: BatteryStatus,
    currentTimeMillis: Long,
    musicState: MusicWidgetState,
    isJiggleMode: Boolean,
    phaseSeed: Int,
    onLongPress: () -> Unit,
    onRemove: () -> Unit,
    onCycleWeather: () -> Unit,
    onOpenNoteEditor: () -> Unit,
    modifier: Modifier = Modifier
) {
    val jiggleAngle = rememberJiggleAngle(isJiggleMode, phaseSeed)
    val heightDp = if (widget.size == WidgetSize.LARGE) 316.dp else 154.dp

    Column(
        modifier = modifier
            .graphicsLayer { rotationZ = jiggleAngle }
            .combinedClickable(
                onClick = {
                    if (!isJiggleMode) {
                        when (widget.type) {
                            WidgetType.WEATHER -> onCycleWeather()
                            WidgetType.QUICK_NOTES -> onOpenNoteEditor()
                            WidgetType.MUSIC -> if (!musicState.hasPlaylist) musicState.onPickMusic()
                            else -> Unit
                        }
                    }
                },
                onLongClick = onLongPress
            )
            .testTag("widget_card_${widget.id}"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(heightDp)
                    .shadow(8.dp, RoundedCornerShape(24.dp), ambientColor = Color(0x55000000))
                    .clip(RoundedCornerShape(24.dp))
            ) {
                when (widget.type) {
                    WidgetType.WEATHER -> WeatherWidgetContent(widget.size, settings)
                    WidgetType.CLOCK_ANALOG -> AnalogClockWidgetContent(currentTimeMillis, settings.isDarkAppearance)
                    WidgetType.WORLD_CLOCK -> WorldClockWidgetContent(currentTimeMillis)
                    WidgetType.CALENDAR -> CalendarWidgetContent(widget.size, currentTimeMillis, settings.isDarkAppearance)
                    WidgetType.BATTERY -> BatteryWidgetContent(widget.size, batteryStatus, settings.isDarkAppearance)
                    WidgetType.FITNESS -> FitnessWidgetContent()
                    WidgetType.PHOTOS -> PhotosWidgetContent()
                    WidgetType.QUICK_NOTES -> QuickNotesWidgetContent(settings.quickNoteText, settings.isDarkAppearance)
                    WidgetType.MUSIC -> MusicWidgetContent(musicState)
                }
            }

            if (isJiggleMode) {
                Box(
                    modifier = Modifier
                        .offset(x = (-5).dp, y = (-5).dp)
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(Color(0xE6E5E5EA))
                        .border(0.7.dp, Color.White, CircleShape)
                        .clickable(onClick = onRemove)
                        .testTag("remove_widget_${widget.id}"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Remove,
                        contentDescription = "Remove ${widget.type.title} widget",
                        tint = Color.Black,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }

        if (settings.showAppLabels) {
            Spacer(Modifier.height(4.dp))
            Text(
                text = widget.type.title,
                color = Color.White,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun WeatherWidgetContent(size: WidgetSize, settings: LauncherSettings) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF1F6FEB), Color(0xFF4AA8FF), Color(0xFF79C4FF))
                )
            )
            .padding(14.dp)
    ) {
        if (size == WidgetSize.SMALL) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = settings.weatherCity,
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "${settings.weatherTempC}°",
                        color = Color.White,
                        fontSize = 38.sp,
                        fontWeight = FontWeight.Light
                    )
                }
                Column {
                    Icon(
                        imageVector = Icons.Default.WbSunny,
                        contentDescription = null,
                        tint = IosYellow,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = settings.weatherCondition,
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "H:${settings.weatherTempC + 4}°  L:${settings.weatherTempC - 6}°",
                        color = Color(0xDDF0F8FF),
                        fontSize = 11.sp
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column {
                        Text(settings.weatherCity, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                        Text("${settings.weatherTempC}°", color = Color.White, fontSize = 36.sp, fontWeight = FontWeight.Light)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Icon(Icons.Default.WbSunny, contentDescription = null, tint = IosYellow, modifier = Modifier.size(24.dp))
                        Text(settings.weatherCondition, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        Text("H:${settings.weatherTempC + 4}°  L:${settings.weatherTempC - 6}°", color = Color(0xDDF0F8FF), fontSize = 11.sp)
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    listOf("Now" to 0, "1PM" to 1, "2PM" to 2, "3PM" to 2, "4PM" to 0, "5PM" to -1).forEach { (hr, delta) ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(hr, color = Color(0xDDF0F8FF), fontSize = 10.sp)
                            Spacer(Modifier.height(3.dp))
                            Icon(
                                imageVector = if (delta >= 0) Icons.Default.WbSunny else Icons.Default.Cloud,
                                contentDescription = null,
                                tint = if (delta >= 0) IosYellow else Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.height(3.dp))
                            Text("${settings.weatherTempC + delta}°", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AnalogClockWidgetContent(currentTimeMillis: Long, darkMode: Boolean) {
    val cal = remember(currentTimeMillis / 1000L) {
        Calendar.getInstance().apply { timeInMillis = currentTimeMillis }
    }
    val seconds = cal.get(Calendar.SECOND)
    val minutes = cal.get(Calendar.MINUTE) + seconds / 60f
    val hours = (cal.get(Calendar.HOUR) % 12) + minutes / 60f

    val bgColor = if (darkMode) Color(0xFF1C1C1E) else Color(0xFFF9F9FB)
    val faceColor = if (darkMode) Color(0xFF2C2C2E) else Color.White
    val handColor = if (darkMode) Color.White else Color(0xFF1C1C1E)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor)
            .padding(10.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val radius = size.minDimension / 2f
            val center = Offset(size.width / 2f, size.height / 2f)
            drawCircle(color = faceColor, radius = radius, center = center)

            for (i in 0 until 12) {
                val angleRad = Math.toRadians((i * 30 - 90).toDouble())
                val inner = radius * 0.76f
                val outer = radius * 0.89f
                drawLine(
                    color = handColor.copy(alpha = if (i % 3 == 0) 0.9f else 0.45f),
                    start = Offset(center.x + (cos(angleRad) * inner).toFloat(), center.y + (sin(angleRad) * inner).toFloat()),
                    end = Offset(center.x + (cos(angleRad) * outer).toFloat(), center.y + (sin(angleRad) * outer).toFloat()),
                    strokeWidth = if (i % 3 == 0) 3.5f else 2f,
                    cap = StrokeCap.Round
                )
            }

            // Hour hand
            val hourAngle = Math.toRadians((hours * 30 - 90).toDouble())
            drawLine(
                color = handColor,
                start = center,
                end = Offset(
                    center.x + (cos(hourAngle) * radius * 0.48f).toFloat(),
                    center.y + (sin(hourAngle) * radius * 0.48f).toFloat()
                ),
                strokeWidth = 6.5f,
                cap = StrokeCap.Round
            )

            // Minute hand
            val minAngle = Math.toRadians((minutes * 6 - 90).toDouble())
            drawLine(
                color = handColor,
                start = center,
                end = Offset(
                    center.x + (cos(minAngle) * radius * 0.72f).toFloat(),
                    center.y + (sin(minAngle) * radius * 0.72f).toFloat()
                ),
                strokeWidth = 4.5f,
                cap = StrokeCap.Round
            )

            // Second sweep hand (signature iOS Orange)
            val secAngle = Math.toRadians((seconds * 6 - 90).toDouble())
            drawLine(
                color = IosOrange,
                start = Offset(
                    center.x - (cos(secAngle) * radius * 0.16f).toFloat(),
                    center.y - (sin(secAngle) * radius * 0.16f).toFloat()
                ),
                end = Offset(
                    center.x + (cos(secAngle) * radius * 0.80f).toFloat(),
                    center.y + (sin(secAngle) * radius * 0.80f).toFloat()
                ),
                strokeWidth = 2.4f,
                cap = StrokeCap.Round
            )

            drawCircle(color = IosOrange, radius = 5f, center = center)
        }
    }
}

@Composable
private fun WorldClockWidgetContent(currentTimeMillis: Long) {
    val zones = listOf(
        "Cupertino" to "America/Los_Angeles",
        "London" to "Europe/London",
        "Tokyo" to "Asia/Tokyo"
    )
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF1C1C1E))
            .padding(14.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "WORLD CLOCK",
                color = IosOrange,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                zones.forEach { (city, tzId) ->
                    val sdf = SimpleDateFormat("HH:mm", Locale.US).apply {
                        timeZone = TimeZone.getTimeZone(tzId)
                    }
                    Column {
                        Text(city, color = Color(0xFFAEAEB2), fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = sdf.format(Date(currentTimeMillis)),
                            color = Color.White,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
            Text("Synchronized automatically", color = Color(0xFF636366), fontSize = 11.sp)
        }
    }
}

@Composable
private fun CalendarWidgetContent(size: WidgetSize, currentTimeMillis: Long, darkMode: Boolean) {
    val date = remember(currentTimeMillis / 60000L) { Date(currentTimeMillis) }
    val weekday = SimpleDateFormat("EEEE", Locale.US).format(date).uppercase(Locale.US)
    val dayNumber = SimpleDateFormat("d", Locale.US).format(date)
    val monthYear = SimpleDateFormat("MMMM yyyy", Locale.US).format(date)
    val bg = if (darkMode) Color(0xFF1C1C1E) else Color.White
    val primaryText = if (darkMode) Color.White else Color(0xFF1C1C1E)
    val mutedText = if (darkMode) Color(0xFFAEAEB2) else Color(0xFF636366)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bg)
            .padding(14.dp)
    ) {
        if (size == WidgetSize.SMALL) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = weekday,
                        color = IosRed,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )
                    Text(
                        text = dayNumber,
                        color = primaryText,
                        fontSize = 42.sp,
                        fontWeight = FontWeight.Light
                    )
                }
                Text(
                    text = monthYear,
                    color = mutedText,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        } else {
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(weekday, color = IosRed, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text(dayNumber, color = primaryText, fontSize = 48.sp, fontWeight = FontWeight.Light)
                    Text(monthYear, color = mutedText, fontSize = 12.sp)
                }
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (darkMode) Color(0xFF2C2C2E) else Color(0xFFF2F2F7))
                        .padding(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Box(Modifier.width(3.dp).height(24.dp).background(IosBlue, CircleShape))
                        Column {
                            Text("Design Review", color = primaryText, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            Text("10:00 – 11:00 AM", color = mutedText, fontSize = 11.sp)
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Box(Modifier.width(3.dp).height(24.dp).background(IosGreen, CircleShape))
                        Column {
                            Text("Evening Run", color = primaryText, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            Text("6:30 PM", color = mutedText, fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BatteryWidgetContent(size: WidgetSize, batteryStatus: BatteryStatus, darkMode: Boolean) {
    val bg = if (darkMode) Color(0xFF1C1C1E) else Color.White
    val primaryText = if (darkMode) Color.White else Color(0xFF1C1C1E)
    val trackColor = if (darkMode) Color(0xFF3A3A3C) else Color(0xFFE5E5EA)
    val ringColor = if (batteryStatus.levelPercent <= 20) IosRed else IosGreen
    val sweep = (batteryStatus.levelPercent / 100f) * 360f

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bg)
            .padding(14.dp)
    ) {
        if (size == WidgetSize.SMALL) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier.size(58.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val stroke = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round)
                        drawArc(trackColor, -90f, 360f, false, style = stroke)
                        drawArc(ringColor, -90f, sweep, false, style = stroke)
                    }
                    Icon(
                        imageVector = Icons.Default.Bolt,
                        contentDescription = null,
                        tint = if (batteryStatus.isCharging) IosGreen else primaryText,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column {
                    Text(
                        text = "${batteryStatus.levelPercent}%",
                        color = primaryText,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = if (batteryStatus.isCharging) "Charging" else "Device Power",
                        color = Color(0xFF8E8E93),
                        fontSize = 12.sp
                    )
                }
            }
        } else {
            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Box(modifier = Modifier.size(68.dp), contentAlignment = Alignment.Center) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val stroke = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
                            drawArc(trackColor, -90f, 360f, false, style = stroke)
                            drawArc(ringColor, -90f, sweep, false, style = stroke)
                        }
                        Text("${batteryStatus.levelPercent}%", color = primaryText, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                    Column {
                        Text("Phone Battery", color = primaryText, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                        Text(
                            if (batteryStatus.isCharging) "Power Adapter Connected" else "Optimized Battery",
                            color = Color(0xFF8E8E93),
                            fontSize = 12.sp
                        )
                    }
                }
                Icon(
                    imageVector = Icons.Default.Bolt,
                    contentDescription = null,
                    tint = ringColor,
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    }
}

@Composable
private fun FitnessWidgetContent() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF141416))
            .padding(14.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier.size(72.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val rings = listOf(
                        Triple(FitnessMoveRed, 0.82f, 0f),
                        Triple(FitnessExerciseGreen, 0.68f, 11f.dp.toPx()),
                        Triple(FitnessStandCyan, 0.90f, 22f.dp.toPx())
                    )
                    rings.forEach { (color, progress, inset) ->
                        val strokeWidth = 8.dp.toPx()
                        val diameter = size.minDimension - inset * 2 - strokeWidth
                        if (diameter > 0f) {
                            val topLeft = Offset(center.x - diameter / 2f, center.y - diameter / 2f)
                            val arcSize = Size(diameter, diameter)
                            drawArc(color.copy(alpha = 0.22f), -90f, 360f, false, topLeft, arcSize, style = Stroke(strokeWidth, cap = StrokeCap.Round))
                            drawArc(color, -90f, 360f * progress, false, topLeft, arcSize, style = Stroke(strokeWidth, cap = StrokeCap.Round))
                        }
                    }
                }
            }
            Column {
                Text("MOVE 410 CAL", color = FitnessMoveRed, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Text("EX 24 MIN  •  ST 11 HR", color = Color(0xFFAEAEB2), fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun PhotosWidgetContent() {
    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.img_wallpaper_sunset),
            contentDescription = "Featured Memory",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(listOf(Color.Transparent, Color(0xAA000000)))
                )
                .padding(12.dp),
            contentAlignment = Alignment.BottomStart
        ) {
            Column {
                Text("MEMORIES", color = Color(0xCCFFFFFF), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp)
                Text("Golden Horizon", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun QuickNotesWidgetContent(noteText: String, darkMode: Boolean) {
    val bodyBg = if (darkMode) Color(0xFF1C1C1E) else Color(0xFFFFFDF7)
    val textColor = if (darkMode) Color.White else Color(0xFF1C1C1E)
    Column(modifier = Modifier.fillMaxSize().background(bodyBg)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.horizontalGradient(listOf(Color(0xFFFFC929), Color(0xFFFFB000))))
                .padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Notes", color = Color(0xFF1C1C1E), fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Icon(Icons.Default.Edit, contentDescription = "Edit Note", tint = Color(0xFF1C1C1E), modifier = Modifier.size(14.dp))
        }
        Text(
            text = noteText,
            color = textColor,
            fontSize = 12.5.sp,
            lineHeight = 17.sp,
            maxLines = 4,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(12.dp)
        )
    }
}

@Composable
private fun MusicWidgetContent(musicState: MusicWidgetState) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFFFA243C), Color(0xFFDF1B4F), Color(0xFF8E1B5E))
                )
            )
            .padding(14.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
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
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0x33FFFFFF)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.MusicNote,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = musicState.trackTitle,
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = musicState.trackArtist,
                            color = Color(0xDDFFE5EC),
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0x38FFFFFF))
                        .clickable(onClick = musicState.onPickMusic)
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                        .testTag("widget_pick_music_button")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Default.LibraryMusic, contentDescription = "Pick Audio", tint = Color.White, modifier = Modifier.size(14.dp))
                        Text("Files", color = Color.White, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            if (musicState.hasPlaylist && musicState.durationMs > 0L) {
                val progress = (musicState.positionMs.toFloat() / musicState.durationMs.toFloat()).coerceIn(0f, 1f)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(Color(0x44FFFFFF))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progress)
                            .height(4.dp)
                            .background(Color.White, CircleShape)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = musicState.onPrevious,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(Icons.Default.SkipPrevious, contentDescription = "Previous Track", tint = Color.White, modifier = Modifier.size(24.dp))
                }
                IconButton(
                    onClick = if (musicState.hasPlaylist) musicState.onTogglePlay else musicState.onPickMusic,
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(Color(0x38FFFFFF))
                ) {
                    Icon(
                        imageVector = if (musicState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = "Play or Pause",
                        tint = Color.White,
                        modifier = Modifier.size(26.dp)
                    )
                }
                IconButton(
                    onClick = musicState.onNext,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(Icons.Default.SkipNext, contentDescription = "Next Track", tint = Color.White, modifier = Modifier.size(24.dp))
                }
            }
        }
    }
}
