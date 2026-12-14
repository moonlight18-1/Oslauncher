package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.R
import com.example.model.LauncherSettings
import com.example.model.WallpaperOption
import com.example.ui.theme.IosBlue
import com.example.ui.theme.IosGreen
import com.example.ui.theme.IosOrange
import com.example.ui.theme.IosRed

@Composable
fun LauncherSettingsScreen(
    settings: LauncherSettings,
    isDefaultLauncher: Boolean,
    onClose: () -> Unit,
    onSetDefaultLauncher: () -> Unit,
    onSelectWallpaper: (WallpaperOption, String?) -> Unit,
    onToggleDarkAppearance: () -> Unit,
    onToggleShowAppLabels: () -> Unit,
    onToggleDynamicIsland: () -> Unit,
    onToggleLockScreenOnBoot: () -> Unit,
    onToggleFullScreenImmersive: () -> Unit,
    onToggleUseIosStyleIcons: () -> Unit,
    onToggleAssistiveTouch: () -> Unit,
    onPreviewLockScreen: () -> Unit,
    onAddBlankPage: () -> Unit,
    onRefreshApps: () -> Unit,
    onResetLayout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            if (uri != null) {
                onSelectWallpaper(WallpaperOption.CUSTOM_PHOTO, uri.toString())
            }
        }
    )

    val bg = if (settings.isDarkAppearance) Color(0xFF000000) else Color(0xFFF2F2F7)
    val cardBg = if (settings.isDarkAppearance) Color(0xFF1C1C1E) else Color.White
    val primaryText = if (settings.isDarkAppearance) Color.White else Color(0xFF1C1C1E)
    val secondaryText = if (settings.isDarkAppearance) Color(0xFFAEAEB2) else Color(0xFF636366)
    val dividerColor = if (settings.isDarkAppearance) Color(0xFF2C2C2E) else Color(0xFFE5E5EA)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(bg)
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top))
            .navigationBarsPadding()
            .testTag("launcher_settings_screen")
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Launcher Settings",
                color = primaryText,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )
            IconButton(onClick = onClose) {
                Icon(Icons.Default.Close, contentDescription = "Close Settings", tint = primaryText)
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Default Launcher Banner
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(cardBg)
                        .clickable(onClick = onSetDefaultLauncher)
                        .padding(16.dp)
                        .testTag("set_default_launcher_row"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isDefaultLauncher) IosGreen else IosBlue),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isDefaultLauncher) Icons.Default.CheckCircle else Icons.Default.Home,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                        Column {
                            Text(
                                text = if (isDefaultLauncher) "Default Home App Active" else "Set as Default Launcher",
                                color = primaryText,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = if (isDefaultLauncher) "OS Launcher is your active home screen" else "Tap to choose OS Launcher as Home",
                                color = secondaryText,
                                fontSize = 12.sp
                            )
                        }
                    }
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = secondaryText)
                }
            }

            // Wallpaper Picker
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("WALLPAPER", color = secondaryText, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(IosBlue.copy(alpha = 0.14f))
                                .clickable {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                }
                                .padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(Icons.Default.PhotoLibrary, contentDescription = null, tint = IosBlue, modifier = Modifier.size(15.dp))
                            Text("Choose Photo", color = IosBlue, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }

                    val options = listOf(
                        WallpaperOption.AURORA,
                        WallpaperOption.PRISM,
                        WallpaperOption.SUNSET,
                        WallpaperOption.MIDNIGHT_MESH
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(options) { option ->
                            val selected = settings.wallpaper == option
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.clickable { onSelectWallpaper(option, null) }
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(86.dp)
                                        .height(148.dp)
                                        .clip(RoundedCornerShape(18.dp))
                                        .border(
                                            width = if (selected) 3.dp else 1.dp,
                                            color = if (selected) IosBlue else dividerColor,
                                            shape = RoundedCornerShape(18.dp)
                                        )
                                ) {
                                    when (option) {
                                        WallpaperOption.AURORA -> Image(
                                            painter = painterResource(R.drawable.img_wallpaper_aurora),
                                            contentDescription = option.displayName,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                        WallpaperOption.PRISM -> Image(
                                            painter = painterResource(R.drawable.img_wallpaper_prism),
                                            contentDescription = option.displayName,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                        WallpaperOption.SUNSET -> Image(
                                            painter = painterResource(R.drawable.img_wallpaper_sunset),
                                            contentDescription = option.displayName,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                        else -> Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(
                                                    Brush.verticalGradient(
                                                        listOf(Color(0xFF060B19), Color(0xFF1A103D), Color(0xFF070913))
                                                    )
                                                )
                                        )
                                    }
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = option.displayName,
                                    color = if (selected) IosBlue else secondaryText,
                                    fontSize = 11.5.sp,
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                                )
                            }
                        }
                    }
                }
            }

            // Interface Toggles
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("INTERFACE & EFFECTS", color = secondaryText, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(cardBg)
                    ) {
                        SettingsSwitchRow(
                            title = "Dark Appearance",
                            subtitle = "Dark glass widgets and settings surfaces",
                            checked = settings.isDarkAppearance,
                            textColor = primaryText,
                            subtitleColor = secondaryText,
                            onCheckedChange = { onToggleDarkAppearance() }
                        )
                        HorizontalDivider(color = dividerColor, thickness = 0.6.dp)
                        SettingsSwitchRow(
                            title = "Show App Labels",
                            subtitle = "Display app and widget titles below icons",
                            checked = settings.showAppLabels,
                            textColor = primaryText,
                            subtitleColor = secondaryText,
                            onCheckedChange = { onToggleShowAppLabels() }
                        )
                        HorizontalDivider(color = dividerColor, thickness = 0.6.dp)
                        SettingsSwitchRow(
                            title = "Dynamic Island",
                            subtitle = "Interactive top capsule for media, timer & torch",
                            checked = settings.enableDynamicIsland,
                            textColor = primaryText,
                            subtitleColor = secondaryText,
                            onCheckedChange = { onToggleDynamicIsland() }
                        )
                        HorizontalDivider(color = dividerColor, thickness = 0.6.dp)
                        SettingsSwitchRow(
                            title = "Lock Screen on Launch",
                            subtitle = "Show iOS Lock Screen when opening launcher",
                            checked = settings.showLockScreenOnBoot,
                            textColor = primaryText,
                            subtitleColor = secondaryText,
                            onCheckedChange = { onToggleLockScreenOnBoot() }
                        )
                        HorizontalDivider(color = dividerColor, thickness = 0.6.dp)
                        SettingsSwitchRow(
                            title = "Full-Screen Mode (Hide Nav Bar)",
                            subtitle = "Hide Android navigation buttons & system status bar",
                            checked = settings.isFullScreenImmersive,
                            textColor = primaryText,
                            subtitleColor = secondaryText,
                            onCheckedChange = { onToggleFullScreenImmersive() }
                        )
                        HorizontalDivider(color = dividerColor, thickness = 0.6.dp)
                        SettingsSwitchRow(
                            title = "iOS Style System Icons",
                            subtitle = "Use authentic iPhone icons for built-in apps",
                            checked = settings.useIosStyleIcons,
                            textColor = primaryText,
                            subtitleColor = secondaryText,
                            onCheckedChange = { onToggleUseIosStyleIcons() }
                        )
                        HorizontalDivider(color = dividerColor, thickness = 0.6.dp)
                        SettingsSwitchRow(
                            title = "AssistiveTouch Orb",
                            subtitle = "Floating iPhone quick navigation menu button",
                            checked = settings.enableAssistiveTouch,
                            textColor = primaryText,
                            subtitleColor = secondaryText,
                            onCheckedChange = { onToggleAssistiveTouch() }
                        )
                    }
                }
            }

            // Actions
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("LAYOUT & TOOLS", color = secondaryText, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(cardBg)
                    ) {
                        SettingsActionRow(
                            icon = Icons.Default.Lock,
                            iconBg = IosBlue,
                            title = "Preview Lock Screen",
                            textColor = primaryText,
                            onClick = onPreviewLockScreen
                        )
                        HorizontalDivider(color = dividerColor, thickness = 0.6.dp)
                        SettingsActionRow(
                            icon = Icons.Default.Widgets,
                            iconBg = IosOrange,
                            title = "Add New Home Page",
                            textColor = primaryText,
                            onClick = onAddBlankPage
                        )
                        HorizontalDivider(color = dividerColor, thickness = 0.6.dp)
                        SettingsActionRow(
                            icon = Icons.Default.Refresh,
                            iconBg = IosGreen,
                            title = "Reload Installed Apps",
                            textColor = primaryText,
                            onClick = onRefreshApps
                        )
                        HorizontalDivider(color = dividerColor, thickness = 0.6.dp)
                        SettingsActionRow(
                            icon = Icons.Default.RestartAlt,
                            iconBg = IosRed,
                            title = "Reset Home Screen Layout",
                            textColor = IosRed,
                            onClick = onResetLayout
                        )
                    }
                }
            }

            item {
                Text(
                    text = "OS Launcher • Version ${BuildConfig.VERSION_NAME}",
                    color = secondaryText,
                    fontSize = 12.sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    textColor: Color,
    subtitleColor: Color,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, color = textColor, fontSize = 15.sp, fontWeight = FontWeight.Medium)
            Text(subtitle, color = subtitleColor, fontSize = 12.sp)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = IosGreen
            )
        )
    }
}

@Composable
private fun SettingsActionRow(
    icon: ImageVector,
    iconBg: Color,
    title: String,
    textColor: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(iconBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(17.dp))
        }
        Text(title, color = textColor, fontSize = 15.sp, fontWeight = FontWeight.Medium)
    }
}
