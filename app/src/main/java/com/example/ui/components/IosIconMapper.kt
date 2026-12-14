package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Mail
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.InstalledApp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class IosIconPreset {
    PHONE,
    MESSAGES,
    SAFARI,
    CAMERA,
    PHOTOS,
    SETTINGS,
    CLOCK,
    CALCULATOR,
    CALENDAR,
    MAIL,
    MAPS,
    MUSIC,
    FILES,
    CONTACTS,
    APP_STORE
}

fun resolveIosIconPreset(app: InstalledApp): IosIconPreset? {
    val pkg = app.packageName.lowercase()
    val lbl = app.label.lowercase()
    return when {
        pkg.contains("dialer") || lbl == "phone" -> IosIconPreset.PHONE
        pkg.contains("messaging") || pkg.contains(".mms") || lbl == "messages" -> IosIconPreset.MESSAGES
        pkg.contains("chrome") || pkg.contains("browser") || lbl == "browser" -> IosIconPreset.SAFARI
        pkg.contains("camera") || lbl == "camera" -> IosIconPreset.CAMERA
        pkg.contains("photos") || pkg.contains("gallery") || lbl == "photos" || lbl == "gallery" -> IosIconPreset.PHOTOS
        pkg == "com.android.settings" || lbl == "settings" -> IosIconPreset.SETTINGS
        pkg.contains("deskclock") || lbl == "clock" -> IosIconPreset.CLOCK
        pkg.contains("calculator") || lbl == "calculator" -> IosIconPreset.CALCULATOR
        pkg.contains("calendar") || lbl == "calendar" -> IosIconPreset.CALENDAR
        pkg.contains("gm") && lbl.contains("mail") || pkg.contains("email") || lbl == "gmail" -> IosIconPreset.MAIL
        pkg.contains("maps") || lbl == "maps" -> IosIconPreset.MAPS
        pkg.contains("music") || pkg.contains("ytmusic") || lbl == "music" -> IosIconPreset.MUSIC
        pkg.contains("documentsui") || pkg.contains("files") || lbl == "files" -> IosIconPreset.FILES
        pkg.contains("contacts") || lbl == "contacts" -> IosIconPreset.CONTACTS
        pkg.contains("vending") || lbl.contains("play store") -> IosIconPreset.APP_STORE
        else -> null
    }
}

@Composable
fun IosPresetIconArtwork(
    preset: IosIconPreset,
    size: Dp,
    modifier: Modifier = Modifier
) {
    val scale = size.value / 60f
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        when (preset) {
            IosIconPreset.PHONE -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.verticalGradient(listOf(Color(0xFF5CE676), Color(0xFF28C840)))),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Call, contentDescription = null, tint = Color.White, modifier = Modifier.size((32 * scale).dp))
                }
            }
            IosIconPreset.MESSAGES -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.verticalGradient(listOf(Color(0xFF64F27D), Color(0xFF25C93F)))),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.ChatBubble, contentDescription = null, tint = Color.White, modifier = Modifier.size((30 * scale).dp))
                }
            }
            IosIconPreset.SAFARI -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.White)
                        .padding((5 * scale).dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val center = Offset(this.size.width / 2f, this.size.height / 2f)
                        val r = this.size.minDimension / 2f
                        drawCircle(
                            brush = Brush.verticalGradient(listOf(Color(0xFF36B3FF), Color(0xFF0066FF))),
                            radius = r,
                            center = center
                        )
                        for (i in 0 until 24) {
                            val deg = i * 15f
                            rotate(deg, pivot = center) {
                                drawLine(
                                    color = Color.White.copy(alpha = 0.75f),
                                    start = Offset(center.x, center.y - r * 0.88f),
                                    end = Offset(center.x, center.y - r * (if (i % 2 == 0) 0.74f else 0.81f)),
                                    strokeWidth = if (i % 2 == 0) 2.2f * scale else 1.3f * scale,
                                    cap = StrokeCap.Round
                                )
                            }
                        }
                        rotate(42f, pivot = center) {
                            val redTip = Path().apply {
                                moveTo(center.x, center.y - r * 0.68f)
                                lineTo(center.x - r * 0.14f, center.y)
                                lineTo(center.x + r * 0.14f, center.y)
                                close()
                            }
                            drawPath(redTip, color = Color(0xFFFF3B30))
                            val whiteTip = Path().apply {
                                moveTo(center.x, center.y + r * 0.68f)
                                lineTo(center.x - r * 0.14f, center.y)
                                lineTo(center.x + r * 0.14f, center.y)
                                close()
                            }
                            drawPath(whiteTip, color = Color.White)
                        }
                    }
                }
            }
            IosIconPreset.CAMERA -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.verticalGradient(listOf(Color(0xFFE5E5EA), Color(0xFFA2A2A8)))),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.PhotoCamera, contentDescription = null, tint = Color(0xFF1C1C1E), modifier = Modifier.size((32 * scale).dp))
                }
            }
            IosIconPreset.PHOTOS -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.White)
                        .padding((6 * scale).dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val center = Offset(this.size.width / 2f, this.size.height / 2f)
                        val petalColors = listOf(
                            Color(0xFFFF9500),
                            Color(0xFFFFCC00),
                            Color(0xFF34C759),
                            Color(0xFF5AC8FA),
                            Color(0xFF007AFF),
                            Color(0xFFAF52DE),
                            Color(0xFFFF2D55),
                            Color(0xFFFF3B30)
                        )
                        val petalW = this.size.width * 0.27f
                        val petalH = this.size.height * 0.42f
                        petalColors.forEachIndexed { idx, color ->
                            rotate(idx * 45f, pivot = center) {
                                drawRoundRect(
                                    color = color.copy(alpha = 0.86f),
                                    topLeft = Offset(center.x - petalW / 2f, center.y - petalH - 2f),
                                    size = Size(petalW, petalH),
                                    cornerRadius = CornerRadius(petalW / 2f, petalW / 2f)
                                )
                            }
                        }
                    }
                }
            }
            IosIconPreset.SETTINGS -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.verticalGradient(listOf(Color(0xFF8E8E93), Color(0xFF48484A)))),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Settings, contentDescription = null, tint = Color(0xFFF2F2F7), modifier = Modifier.size((34 * scale).dp))
                }
            }
            IosIconPreset.CLOCK -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFF1C1C1E))
                        .padding((5 * scale).dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val c = Offset(this.size.width / 2f, this.size.height / 2f)
                        val r = this.size.minDimension / 2f
                        drawCircle(Color.White, radius = r, center = c)
                        drawLine(Color(0xFF1C1C1E), c, Offset(c.x - r * 0.42f, c.y - r * 0.25f), strokeWidth = 3f * scale, cap = StrokeCap.Round)
                        drawLine(Color(0xFF1C1C1E), c, Offset(c.x + r * 0.45f, c.y - r * 0.55f), strokeWidth = 2.4f * scale, cap = StrokeCap.Round)
                        drawLine(Color(0xFFFF9500), c, Offset(c.x, c.y + r * 0.65f), strokeWidth = 1.6f * scale, cap = StrokeCap.Round)
                    }
                }
            }
            IosIconPreset.CALCULATOR -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFF1C1C1E))
                        .padding((7 * scale).dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height((11 * scale).dp)
                            .clip(RoundedCornerShape((3 * scale).dp))
                            .background(Color(0xFF2C2C2E))
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Box(Modifier.size((11 * scale).dp).clip(CircleShape).background(Color(0xFF505054)))
                        Box(Modifier.size((11 * scale).dp).clip(CircleShape).background(Color(0xFF505054)))
                        Box(Modifier.size((11 * scale).dp).clip(CircleShape).background(Color(0xFFFF9F0A)))
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Box(Modifier.width((24 * scale).dp).height((11 * scale).dp).clip(CircleShape).background(Color(0xFF505054)))
                        Box(Modifier.size((11 * scale).dp).clip(CircleShape).background(Color(0xFFFF9F0A)))
                    }
                }
            }
            IosIconPreset.CALENDAR -> {
                val now = Date()
                val dayNum = SimpleDateFormat("d", Locale.US).format(now)
                val weekday = SimpleDateFormat("EEE", Locale.US).format(now).uppercase(Locale.US)
                Column(
                    modifier = Modifier.fillMaxSize().background(Color.White),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(weekday, color = Color(0xFFFF3B30), fontSize = (10 * scale).sp, fontWeight = FontWeight.Bold)
                    Text(dayNum, color = Color(0xFF1C1C1E), fontSize = (24 * scale).sp, fontWeight = FontWeight.Light)
                }
            }
            IosIconPreset.MAIL -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.verticalGradient(listOf(Color(0xFF1B7BFF), Color(0xFF5BC6FF)))),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Mail, contentDescription = null, tint = Color.White, modifier = Modifier.size((32 * scale).dp))
                }
            }
            IosIconPreset.MAPS -> {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawRect(Color(0xFFBCE6A8))
                    drawRect(Color(0xFF70C4FF), topLeft = Offset(0f, this.size.height * 0.55f), size = Size(this.size.width * 0.55f, this.size.height * 0.45f))
                    drawLine(Color.White, Offset(0f, this.size.height * 0.45f), Offset(this.size.width, this.size.height * 0.45f), strokeWidth = 10f * scale)
                    drawLine(Color(0xFF007AFF), Offset(this.size.width * 0.65f, 0f), Offset(this.size.width * 0.65f, this.size.height), strokeWidth = 9f * scale)
                    drawCircle(Color(0xFF007AFF), radius = 8f * scale, center = Offset(this.size.width * 0.65f, this.size.height * 0.45f))
                    drawCircle(Color.White, radius = 8f * scale, center = Offset(this.size.width * 0.65f, this.size.height * 0.45f), style = Stroke(2.5f * scale))
                }
            }
            IosIconPreset.MUSIC -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.verticalGradient(listOf(Color(0xFFFA5872), Color(0xFFFA233B)))),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.MusicNote, contentDescription = null, tint = Color.White, modifier = Modifier.size((33 * scale).dp))
                }
            }
            IosIconPreset.FILES -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.White),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Folder, contentDescription = null, tint = Color(0xFF289AFF), modifier = Modifier.size((34 * scale).dp))
                }
            }
            IosIconPreset.CONTACTS -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.verticalGradient(listOf(Color(0xFFF2F2F7), Color(0xFFD1D1D6)))),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Person, contentDescription = null, tint = Color(0xFF636366), modifier = Modifier.size((32 * scale).dp))
                }
            }
            IosIconPreset.APP_STORE -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.verticalGradient(listOf(Color(0xFF1FC6FF), Color(0xFF007AFF)))),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Storefront, contentDescription = null, tint = Color.White, modifier = Modifier.size((30 * scale).dp))
                }
            }
        }
    }
}
