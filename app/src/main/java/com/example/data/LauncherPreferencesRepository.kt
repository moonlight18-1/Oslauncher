package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.HomeSlotItem
import com.example.model.InstalledApp
import com.example.model.LauncherPage
import com.example.model.LauncherSettings
import com.example.model.WallpaperOption
import com.example.model.WidgetSize
import com.example.model.WidgetType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

private val Context.launcherDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "os_launcher_prefs"
)

data class PersistedLayout(
    val pages: List<LauncherPage>,
    val dockPackages: List<String>,
    val hiddenPackages: Set<String>
)

class LauncherPreferencesRepository(private val context: Context) {

    private object Keys {
        val PAGES_JSON = stringPreferencesKey("pages_json")
        val DOCK_JSON = stringPreferencesKey("dock_json")
        val HIDDEN_JSON = stringPreferencesKey("hidden_json")
        val WALLPAPER = stringPreferencesKey("wallpaper")
        val CUSTOM_WALLPAPER_URI = stringPreferencesKey("custom_wallpaper_uri")
        val DARK_APPEARANCE = booleanPreferencesKey("dark_appearance")
        val SHOW_APP_LABELS = booleanPreferencesKey("show_app_labels")
        val ENABLE_DYNAMIC_ISLAND = booleanPreferencesKey("enable_dynamic_island")
        val SHOW_LOCK_SCREEN = booleanPreferencesKey("show_lock_screen")
        val FULL_SCREEN_IMMERSIVE = booleanPreferencesKey("full_screen_immersive")
        val USE_IOS_STYLE_ICONS = booleanPreferencesKey("use_ios_style_icons")
        val ENABLE_ASSISTIVE_TOUCH = booleanPreferencesKey("enable_assistive_touch")
        val QUICK_NOTE_TEXT = stringPreferencesKey("quick_note_text")
        val WEATHER_CITY = stringPreferencesKey("weather_city")
        val WEATHER_TEMP_C = intPreferencesKey("weather_temp_c")
        val WEATHER_CONDITION = stringPreferencesKey("weather_condition")
        val AUDIO_PLAYLIST_JSON = stringPreferencesKey("audio_playlist_json")
    }

    val settingsFlow: Flow<LauncherSettings> = context.launcherDataStore.data.map { prefs ->
        val wallpaperName = prefs[Keys.WALLPAPER] ?: WallpaperOption.AURORA.name
        val wallpaper = WallpaperOption.entries.firstOrNull { it.name == wallpaperName }
            ?: WallpaperOption.AURORA
        LauncherSettings(
            wallpaper = wallpaper,
            customWallpaperUri = prefs[Keys.CUSTOM_WALLPAPER_URI],
            isDarkAppearance = prefs[Keys.DARK_APPEARANCE] ?: true,
            showAppLabels = prefs[Keys.SHOW_APP_LABELS] ?: true,
            enableDynamicIsland = prefs[Keys.ENABLE_DYNAMIC_ISLAND] ?: true,
            showLockScreenOnBoot = prefs[Keys.SHOW_LOCK_SCREEN] ?: false,
            isFullScreenImmersive = prefs[Keys.FULL_SCREEN_IMMERSIVE] ?: true,
            useIosStyleIcons = prefs[Keys.USE_IOS_STYLE_ICONS] ?: true,
            enableAssistiveTouch = prefs[Keys.ENABLE_ASSISTIVE_TOUCH] ?: false,
            quickNoteText = prefs[Keys.QUICK_NOTE_TEXT]
                ?: "Tap to edit quick note…\n• Swipe down for Spotlight\n• Swipe top-right for Control Center",
            weatherCity = prefs[Keys.WEATHER_CITY] ?: "Cupertino",
            weatherTempC = prefs[Keys.WEATHER_TEMP_C] ?: 21,
            weatherCondition = prefs[Keys.WEATHER_CONDITION] ?: "Partly Cloudy"
        )
    }

    suspend fun loadOrCreateLayout(installedApps: List<InstalledApp>): PersistedLayout {
        val prefs = context.launcherDataStore.data.first()
        val pagesJson = prefs[Keys.PAGES_JSON]
        val dockJson = prefs[Keys.DOCK_JSON]
        val hiddenJson = prefs[Keys.HIDDEN_JSON]

        if (pagesJson != null && dockJson != null) {
            val validPackages = installedApps.map { it.packageName }.toSet()
            val parsedPages = decodePages(pagesJson, validPackages)
            val parsedDock = decodeStringList(dockJson).filter { it in validPackages }.take(4)
            val parsedHidden = decodeStringList(hiddenJson ?: "[]").toSet()
            if (parsedPages.isNotEmpty()) {
                return PersistedLayout(parsedPages, parsedDock, parsedHidden)
            }
        }

        val initial = buildDefaultLayout(installedApps)
        saveLayout(initial)
        return initial
    }

    suspend fun saveLayout(layout: PersistedLayout) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.PAGES_JSON] = encodePages(layout.pages)
            prefs[Keys.DOCK_JSON] = encodeStringList(layout.dockPackages)
            prefs[Keys.HIDDEN_JSON] = encodeStringList(layout.hiddenPackages.toList())
        }
    }

    suspend fun loadAudioPlaylistUris(): List<String> {
        val prefs = context.launcherDataStore.data.first()
        return decodeStringList(prefs[Keys.AUDIO_PLAYLIST_JSON] ?: "[]")
    }

    suspend fun saveAudioPlaylistUris(uris: List<String>) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.AUDIO_PLAYLIST_JSON] = encodeStringList(uris)
        }
    }

    suspend fun updateSettings(transform: (LauncherSettings) -> LauncherSettings) {
        val current = settingsFlow.first()
        val next = transform(current)
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.WALLPAPER] = next.wallpaper.name
            if (next.customWallpaperUri != null) {
                prefs[Keys.CUSTOM_WALLPAPER_URI] = next.customWallpaperUri
            } else {
                prefs.remove(Keys.CUSTOM_WALLPAPER_URI)
            }
            prefs[Keys.DARK_APPEARANCE] = next.isDarkAppearance
            prefs[Keys.SHOW_APP_LABELS] = next.showAppLabels
            prefs[Keys.ENABLE_DYNAMIC_ISLAND] = next.enableDynamicIsland
            prefs[Keys.SHOW_LOCK_SCREEN] = next.showLockScreenOnBoot
            prefs[Keys.FULL_SCREEN_IMMERSIVE] = next.isFullScreenImmersive
            prefs[Keys.USE_IOS_STYLE_ICONS] = next.useIosStyleIcons
            prefs[Keys.ENABLE_ASSISTIVE_TOUCH] = next.enableAssistiveTouch
            prefs[Keys.QUICK_NOTE_TEXT] = next.quickNoteText
            prefs[Keys.WEATHER_CITY] = next.weatherCity
            prefs[Keys.WEATHER_TEMP_C] = next.weatherTempC
            prefs[Keys.WEATHER_CONDITION] = next.weatherCondition
        }
    }

    suspend fun resetLayoutToDefault(installedApps: List<InstalledApp>): PersistedLayout {
        val initial = buildDefaultLayout(installedApps)
        saveLayout(initial)
        return initial
    }

    fun buildDefaultLayout(installedApps: List<InstalledApp>): PersistedLayout {
        val dockPriorityKeywords = listOf("dialer", "phone", "chrome", "browser", "messaging", "messages", "camera", "contacts")
        val dockApps = mutableListOf<String>()
        for (keyword in dockPriorityKeywords) {
            if (dockApps.size >= 4) break
            val match = installedApps.firstOrNull { app ->
                app.packageName !in dockApps &&
                    (app.packageName.lowercase().contains(keyword) || app.label.lowercase().contains(keyword))
            }
            if (match != null) dockApps.add(match.packageName)
        }
        for (app in installedApps) {
            if (dockApps.size >= 4) break
            if (app.packageName !in dockApps) dockApps.add(app.packageName)
        }

        val remainingApps = installedApps.filter { it.packageName !in dockApps }
        val page0Items = mutableListOf<HomeSlotItem>()
        // Top row on iPhone home screen: Weather (2x2) + Calendar (2x2)
        page0Items.add(
            HomeSlotItem.WidgetItem(
                id = "w_weather_default",
                type = WidgetType.WEATHER,
                size = WidgetSize.SMALL
            )
        )
        page0Items.add(
            HomeSlotItem.WidgetItem(
                id = "w_calendar_default",
                type = WidgetType.CALENDAR,
                size = WidgetSize.SMALL
            )
        )

        // Add up to 11 apps + 1 Utilities folder on Page 0 (classic iPhone page 1 density)
        val utilityApps = remainingApps.filter {
            val l = it.label.lowercase()
            val p = it.packageName.lowercase()
            l.contains("calc") || l.contains("clock") || l.contains("file") ||
                p.contains("settings") || l.contains("recorder") || l.contains("sim")
        }.take(6)
        val utilityPkgs = utilityApps.map { it.packageName }.toSet()
        val page0Candidates = remainingApps.filter { it.packageName !in utilityPkgs }.take(11)

        page0Candidates.forEach { app ->
            page0Items.add(HomeSlotItem.AppItem(id = "app_${app.packageName}", packageName = app.packageName))
        }
        if (utilityApps.isNotEmpty()) {
            page0Items.add(
                HomeSlotItem.FolderItem(
                    id = "folder_utilities_${UUID.randomUUID().toString().take(6)}",
                    name = "Utilities",
                    packageNames = utilityApps.map { it.packageName }
                )
            )
        }

        // Page 1: Medium Battery/World Clock + Photos/Notes + remaining apps
        val usedPackages = (dockApps + page0Candidates.map { it.packageName } + utilityPkgs).toSet()
        val page1Remaining = installedApps.filter { it.packageName !in usedPackages }

        val pages = mutableListOf<LauncherPage>()
        pages.add(LauncherPage(pageIndex = 0, items = page0Items))

        val page1Items = mutableListOf<HomeSlotItem>()
        page1Items.add(
            HomeSlotItem.WidgetItem(
                id = "w_battery_default",
                type = WidgetType.BATTERY,
                size = WidgetSize.SMALL
            )
        )
        page1Items.add(
            HomeSlotItem.WidgetItem(
                id = "w_clock_default",
                type = WidgetType.CLOCK_ANALOG,
                size = WidgetSize.SMALL
            )
        )
        page1Items.add(
            HomeSlotItem.WidgetItem(
                id = "w_music_default",
                type = WidgetType.MUSIC,
                size = WidgetSize.MEDIUM
            )
        )
        page1Items.add(
            HomeSlotItem.WidgetItem(
                id = "w_notes_default",
                type = WidgetType.QUICK_NOTES,
                size = WidgetSize.MEDIUM
            )
        )

        // Chunk remaining apps (up to 8 on page 1, then 20 per subsequent page)
        val firstChunk = page1Remaining.take(8)
        firstChunk.forEach { app ->
            page1Items.add(HomeSlotItem.AppItem(id = "app_${app.packageName}", packageName = app.packageName))
        }
        pages.add(LauncherPage(pageIndex = 1, items = page1Items))

        val overflow = page1Remaining.drop(8)
        overflow.chunked(20).forEachIndexed { idx, chunk ->
            val items = chunk.map { app ->
                HomeSlotItem.AppItem(id = "app_${app.packageName}", packageName = app.packageName)
            }
            pages.add(LauncherPage(pageIndex = 2 + idx, items = items))
        }

        return PersistedLayout(
            pages = pages,
            dockPackages = dockApps,
            hiddenPackages = emptySet()
        )
    }

    private fun encodePages(pages: List<LauncherPage>): String {
        val arr = JSONArray()
        for (page in pages) {
            val pageObj = JSONObject()
            pageObj.put("pageIndex", page.pageIndex)
            val itemsArr = JSONArray()
            for (item in page.items) {
                val itemObj = JSONObject()
                itemObj.put("id", item.id)
                when (item) {
                    is HomeSlotItem.AppItem -> {
                        itemObj.put("kind", "app")
                        itemObj.put("packageName", item.packageName)
                    }
                    is HomeSlotItem.FolderItem -> {
                        itemObj.put("kind", "folder")
                        itemObj.put("name", item.name)
                        itemObj.put("packageNames", JSONArray(item.packageNames))
                    }
                    is HomeSlotItem.WidgetItem -> {
                        itemObj.put("kind", "widget")
                        itemObj.put("type", item.type.name)
                        itemObj.put("size", item.size.name)
                    }
                }
                itemsArr.put(itemObj)
            }
            pageObj.put("items", itemsArr)
            arr.put(pageObj)
        }
        return arr.toString()
    }

    private fun decodePages(json: String, validPackages: Set<String>): List<LauncherPage> {
        return runCatching {
            val arr = JSONArray(json)
            val pages = mutableListOf<LauncherPage>()
            for (i in 0 until arr.length()) {
                val pageObj = arr.getJSONObject(i)
                val itemsArr = pageObj.getJSONArray("items")
                val items = mutableListOf<HomeSlotItem>()
                for (j in 0 until itemsArr.length()) {
                    val obj = itemsArr.getJSONObject(j)
                    val id = obj.getString("id")
                    when (obj.getString("kind")) {
                        "app" -> {
                            val pkg = obj.getString("packageName")
                            if (pkg in validPackages) {
                                items.add(HomeSlotItem.AppItem(id = id, packageName = pkg))
                            }
                        }
                        "folder" -> {
                            val name = obj.getString("name")
                            val pkgArr = obj.getJSONArray("packageNames")
                            val pkgs = (0 until pkgArr.length())
                                .map { pkgArr.getString(it) }
                                .filter { it in validPackages }
                            if (pkgs.isNotEmpty()) {
                                items.add(HomeSlotItem.FolderItem(id = id, name = name, packageNames = pkgs))
                            }
                        }
                        "widget" -> {
                            val type = WidgetType.entries.firstOrNull { it.name == obj.getString("type") }
                            val size = WidgetSize.entries.firstOrNull { it.name == obj.getString("size") }
                            if (type != null && size != null) {
                                items.add(HomeSlotItem.WidgetItem(id = id, type = type, size = size))
                            }
                        }
                    }
                }
                pages.add(LauncherPage(pageIndex = i, items = items))
            }
            pages
        }.getOrDefault(emptyList())
    }

    private fun encodeStringList(list: List<String>): String = JSONArray(list).toString()

    private fun decodeStringList(json: String): List<String> {
        return runCatching {
            val arr = JSONArray(json)
            (0 until arr.length()).map { arr.getString(it) }
        }.getOrDefault(emptyList())
    }
}
