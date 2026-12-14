package com.example.model

import androidx.compose.ui.graphics.ImageBitmap

enum class AppCategory(val displayName: String) {
    SOCIAL("Social"),
    PRODUCTIVITY("Productivity & Finance"),
    ENTERTAINMENT("Entertainment"),
    CREATIVITY("Creativity"),
    UTILITIES("Utilities"),
    INFORMATION("Information & Reading"),
    GAMES("Games"),
    OTHER("Other")
}

data class InstalledApp(
    val packageName: String,
    val activityName: String,
    val label: String,
    val category: AppCategory,
    val icon: ImageBitmap?,
    val isSystemApp: Boolean
)

enum class WidgetType(
    val title: String,
    val subtitle: String,
    val supportedSizes: List<WidgetSize>
) {
    WEATHER("Weather", "Live sky conditions & hourly forecast", listOf(WidgetSize.SMALL, WidgetSize.MEDIUM)),
    CLOCK_ANALOG("Clock", "Classic sweeping second hand clock", listOf(WidgetSize.SMALL)),
    WORLD_CLOCK("World Clock", "Time zones across Cupertino, London & Tokyo", listOf(WidgetSize.MEDIUM)),
    CALENDAR("Calendar", "Day, date & week glance", listOf(WidgetSize.SMALL, WidgetSize.MEDIUM)),
    BATTERY("Batteries", "Device charge level & power status", listOf(WidgetSize.SMALL, WidgetSize.MEDIUM)),
    FITNESS("Fitness", "Activity rings for Move, Exercise & Stand", listOf(WidgetSize.SMALL)),
    PHOTOS("Photos", "Featured memories & wallpaper art", listOf(WidgetSize.SMALL, WidgetSize.MEDIUM)),
    QUICK_NOTES("Notes", "Tap to jot down a quick pinned note", listOf(WidgetSize.MEDIUM)),
    MUSIC("Music", "Play audio files from your phone", listOf(WidgetSize.MEDIUM))
}

enum class WidgetSize(val spanColumns: Int, val spanRows: Int, val label: String) {
    SMALL(2, 2, "Small"),
    MEDIUM(4, 2, "Medium"),
    LARGE(4, 4, "Large")
}

sealed class HomeSlotItem {
    abstract val id: String

    data class AppItem(
        override val id: String,
        val packageName: String
    ) : HomeSlotItem()

    data class FolderItem(
        override val id: String,
        val name: String,
        val packageNames: List<String>
    ) : HomeSlotItem()

    data class WidgetItem(
        override val id: String,
        val type: WidgetType,
        val size: WidgetSize
    ) : HomeSlotItem()
}

data class LauncherPage(
    val pageIndex: Int,
    val items: List<HomeSlotItem>
)

enum class WallpaperOption(val displayName: String) {
    AURORA("Aurora Silk"),
    PRISM("Titanium Prism"),
    SUNSET("Coral Dusk"),
    MIDNIGHT_MESH("Midnight Mesh"),
    CUSTOM_PHOTO("Custom Photo")
}

enum class DynamicIslandMode {
    COMPACT,
    EXPANDED_MEDIA,
    EXPANDED_TIMER
}

data class BatteryStatus(
    val levelPercent: Int = 86,
    val isCharging: Boolean = false
)

data class LauncherSettings(
    val wallpaper: WallpaperOption = WallpaperOption.AURORA,
    val customWallpaperUri: String? = null,
    val isDarkAppearance: Boolean = true,
    val showAppLabels: Boolean = true,
    val enableDynamicIsland: Boolean = true,
    val showLockScreenOnBoot: Boolean = false,
    val isFullScreenImmersive: Boolean = true,
    val useIosStyleIcons: Boolean = true,
    val enableAssistiveTouch: Boolean = false,
    val quickNoteText: String = "Tap to edit quick note…\n• Set OS Launcher as default\n• Long-press icons for Edit Mode",
    val weatherCity: String = "Cupertino",
    val weatherTempC: Int = 21,
    val weatherCondition: String = "Partly Cloudy"
)
