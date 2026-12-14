package com.example.viewmodel

import android.app.Application
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppRepository
import com.example.data.AudioPlayerManager
import com.example.data.LauncherPreferencesRepository
import com.example.data.LocalAudioTrack
import com.example.data.PersistedLayout
import com.example.data.QuickMathEvaluator
import com.example.model.AppCategory
import com.example.model.BatteryStatus
import com.example.model.DynamicIslandMode
import com.example.model.HomeSlotItem
import com.example.model.InstalledApp
import com.example.model.LauncherPage
import com.example.model.LauncherSettings
import com.example.model.WallpaperOption
import com.example.model.WidgetSize
import com.example.model.WidgetType
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class LauncherUiState(
    val isLoading: Boolean = true,
    val installedApps: Map<String, InstalledApp> = emptyMap(),
    val allAppsSorted: List<InstalledApp> = emptyList(),
    val categorizedApps: Map<AppCategory, List<InstalledApp>> = emptyMap(),
    val pages: List<LauncherPage> = emptyList(),
    val dockPackages: List<String> = emptyList(),
    val hiddenPackages: Set<String> = emptySet(),
    val settings: LauncherSettings = LauncherSettings(),
    val batteryStatus: BatteryStatus = BatteryStatus(),
    val isWifiConnected: Boolean = true,
    val isDefaultLauncher: Boolean = false,
    val isJiggleMode: Boolean = false,
    val openedFolder: HomeSlotItem.FolderItem? = null,
    val appContextMenuTarget: InstalledApp? = null,
    val isSpotlightOpen: Boolean = false,
    val spotlightQuery: String = "",
    val spotlightMathResult: String? = null,
    val recentLaunchedPackages: List<String> = emptyList(),
    val isControlCenterOpen: Boolean = false,
    val isLockScreenVisible: Boolean = false,
    val isWidgetGalleryOpen: Boolean = false,
    val isSettingsOpen: Boolean = false,
    val isNoteEditorOpen: Boolean = false,
    val currentPageIndex: Int = 0,
    val dynamicIslandMode: DynamicIslandMode = DynamicIslandMode.COMPACT,
    val isFlashlightOn: Boolean = false,
    val isFocusSilentOn: Boolean = false,
    val mediaVolume: Float = 0.6f,
    val screenBrightness: Float = 0.85f,
    val isMediaPlaying: Boolean = false,
    val audioPlaylist: List<LocalAudioTrack> = emptyList(),
    val currentTrackIndex: Int = 0,
    val mediaTrackTitle: String = "No Music Selected",
    val mediaTrackArtist: String = "Tap + to pick phone audio",
    val audioPositionMs: Long = 0L,
    val audioDurationMs: Long = 0L,
    val timerRemainingSeconds: Int = 0,
    val isTimerRunning: Boolean = false,
    val statusBannerMessage: String? = null
)

class LauncherViewModel(application: Application) : AndroidViewModel(application) {

    private val appRepo = AppRepository(application)
    private val prefsRepo = LauncherPreferencesRepository(application)
    private val audioPlayer = AudioPlayerManager(application)
    private var hasPreparedAudioTrack = false

    private val _uiState = MutableStateFlow(LauncherUiState())
    val uiState: StateFlow<LauncherUiState> = _uiState.asStateFlow()

    init {
        audioPlayer.setOnCompletionListener {
            nextMediaTrack()
        }
        observeSettings()
        refreshInstalledAppsAndLayout()
        loadSavedPlaylist()
        startLiveTelemetryLoop()
    }

    private fun observeSettings() {
        viewModelScope.launch {
            var initialLockApplied = false
            prefsRepo.settingsFlow.collect { settings ->
                _uiState.update { current ->
                    val shouldShowLock = if (!initialLockApplied) {
                        initialLockApplied = true
                        settings.showLockScreenOnBoot
                    } else {
                        current.isLockScreenVisible
                    }
                    current.copy(
                        settings = settings,
                        isLockScreenVisible = shouldShowLock
                    )
                }
            }
        }
    }

    private fun startLiveTelemetryLoop() {
        viewModelScope.launch {
            while (true) {
                val battery = appRepo.getBatteryStatus()
                val wifi = appRepo.isWifiConnected()
                val vol = appRepo.getMediaVolumeFraction()
                val isDefault = appRepo.isDefaultLauncher()

                _uiState.update { state ->
                    val nextTimer = if (state.isTimerRunning && state.timerRemainingSeconds > 0) {
                        state.timerRemainingSeconds - 1
                    } else {
                        state.timerRemainingSeconds
                    }
                    val stillRunning = state.isTimerRunning && nextTimer > 0
                    val playingNow = audioPlayer.isActuallyPlaying()
                    val posMs = if (hasPreparedAudioTrack) audioPlayer.getCurrentPositionMs() else state.audioPositionMs
                    val durMs = if (hasPreparedAudioTrack && audioPlayer.getDurationMs() > 0) {
                        audioPlayer.getDurationMs()
                    } else {
                        state.audioDurationMs
                    }
                    state.copy(
                        batteryStatus = battery,
                        isWifiConnected = wifi,
                        mediaVolume = vol,
                        isDefaultLauncher = isDefault,
                        isMediaPlaying = playingNow,
                        audioPositionMs = posMs,
                        audioDurationMs = durMs,
                        timerRemainingSeconds = nextTimer,
                        isTimerRunning = stillRunning
                    )
                }
                delay(1000L)
            }
        }
    }

    private fun loadSavedPlaylist() {
        viewModelScope.launch {
            val savedUris = prefsRepo.loadAudioPlaylistUris()
            if (savedUris.isNotEmpty()) {
                val tracks = savedUris.map { audioPlayer.extractMetadata(it) }
                val first = tracks.first()
                _uiState.update {
                    it.copy(
                        audioPlaylist = tracks,
                        currentTrackIndex = 0,
                        mediaTrackTitle = first.title,
                        mediaTrackArtist = first.artist,
                        audioDurationMs = first.durationMs
                    )
                }
            }
        }
    }

    fun refreshInstalledAppsAndLayout() {
        viewModelScope.launch {
            val apps = appRepo.loadInstalledApps()
            val layout = prefsRepo.loadOrCreateLayout(apps)
            val appMap = apps.associateBy { it.packageName }
            val categorized = apps.groupBy { it.category }
                .toSortedMap(compareBy { it.ordinal })

            _uiState.update { state ->
                state.copy(
                    isLoading = false,
                    installedApps = appMap,
                    allAppsSorted = apps,
                    categorizedApps = categorized,
                    pages = layout.pages,
                    dockPackages = layout.dockPackages,
                    hiddenPackages = layout.hiddenPackages,
                    isDefaultLauncher = appRepo.isDefaultLauncher(),
                    recentLaunchedPackages = apps.take(4).map { it.packageName }
                )
            }
        }
    }

    fun refreshDefaultLauncherStatus() {
        _uiState.update { it.copy(isDefaultLauncher = appRepo.isDefaultLauncher()) }
    }

    fun launchApp(app: InstalledApp) {
        val launched = appRepo.launchApp(app)
        _uiState.update { state ->
            val updatedRecents = (listOf(app.packageName) + state.recentLaunchedPackages)
                .distinct()
                .take(4)
            state.copy(
                recentLaunchedPackages = updatedRecents,
                isSpotlightOpen = false,
                openedFolder = null,
                appContextMenuTarget = null,
                statusBannerMessage = if (launched) null else "Unable to open ${app.label}"
            )
        }
    }

    fun setCurrentPageIndex(index: Int) {
        _uiState.update { it.copy(currentPageIndex = index) }
    }

    fun enterJiggleMode() {
        _uiState.update {
            it.copy(
                isJiggleMode = true,
                appContextMenuTarget = null
            )
        }
    }

    fun exitJiggleMode() {
        _uiState.update { it.copy(isJiggleMode = false) }
    }

    fun openFolder(folder: HomeSlotItem.FolderItem) {
        _uiState.update { it.copy(openedFolder = folder) }
    }

    fun closeFolder() {
        _uiState.update { it.copy(openedFolder = null) }
    }

    fun renameFolder(folderId: String, newName: String) {
        val trimmed = newName.trim().ifEmpty { "Folder" }
        val updatedPages = _uiState.value.pages.map { page ->
            page.copy(
                items = page.items.map { item ->
                    if (item is HomeSlotItem.FolderItem && item.id == folderId) {
                        item.copy(name = trimmed)
                    } else item
                }
            )
        }
        val updatedOpened = _uiState.value.openedFolder?.let {
            if (it.id == folderId) it.copy(name = trimmed) else it
        }
        persistPages(updatedPages)
        _uiState.update { it.copy(pages = updatedPages, openedFolder = updatedOpened) }
    }

    fun showAppContextMenu(app: InstalledApp) {
        if (!_uiState.value.isJiggleMode) {
            _uiState.update { it.copy(appContextMenuTarget = app) }
        }
    }

    fun dismissAppContextMenu() {
        _uiState.update { it.copy(appContextMenuTarget = null) }
    }

    fun openAppInfo(packageName: String) {
        _uiState.update { it.copy(appContextMenuTarget = null) }
        appRepo.openAppInfo(packageName)
    }

    fun uninstallApp(packageName: String) {
        _uiState.update { it.copy(appContextMenuTarget = null) }
        appRepo.uninstallApp(packageName)
    }

    fun addAppToHomeScreen(app: InstalledApp) {
        val targetPage = _uiState.value.currentPageIndex.coerceIn(
            0,
            (_uiState.value.pages.size - 1).coerceAtLeast(0)
        )
        val currentPages = _uiState.value.pages.toMutableList()
        if (currentPages.isEmpty()) {
            currentPages.add(LauncherPage(0, emptyList()))
        }
        val alreadyOnHome = currentPages.any { page ->
            page.items.any { it is HomeSlotItem.AppItem && it.packageName == app.packageName }
        } || app.packageName in _uiState.value.dockPackages

        if (alreadyOnHome) {
            showBanner("${app.label} is already on your Home Screen")
            return
        }

        val page = currentPages[targetPage]
        val newItem = HomeSlotItem.AppItem(
            id = "app_${app.packageName}_${UUID.randomUUID().toString().take(4)}",
            packageName = app.packageName
        )
        currentPages[targetPage] = page.copy(items = page.items + newItem)
        persistPages(currentPages)
        _uiState.update { it.copy(pages = currentPages) }
        showBanner("Added ${app.label} to Home Screen")
    }

    fun toggleAppInDock(app: InstalledApp) {
        val currentDock = _uiState.value.dockPackages.toMutableList()
        val currentPages = _uiState.value.pages.toMutableList()

        if (app.packageName in currentDock) {
            currentDock.remove(app.packageName)
            if (currentPages.isNotEmpty()) {
                currentPages[0] = currentPages[0].copy(
                    items = currentPages[0].items + HomeSlotItem.AppItem(
                        id = "app_${app.packageName}_${UUID.randomUUID().toString().take(4)}",
                        packageName = app.packageName
                    )
                )
            }
            showBanner("Removed ${app.label} from Dock")
        } else {
            if (currentDock.size >= 4) {
                val displaced = currentDock.removeAt(currentDock.lastIndex)
                if (currentPages.isNotEmpty()) {
                    currentPages[0] = currentPages[0].copy(
                        items = currentPages[0].items + HomeSlotItem.AppItem(
                            id = "app_${displaced}_${UUID.randomUUID().toString().take(4)}",
                            packageName = displaced
                        )
                    )
                }
            }
            // Remove from pages if present
            for (i in currentPages.indices) {
                currentPages[i] = currentPages[i].copy(
                    items = currentPages[i].items.filterNot {
                        it is HomeSlotItem.AppItem && it.packageName == app.packageName
                    }
                )
            }
            currentDock.add(app.packageName)
            showBanner("Pinned ${app.label} to Dock")
        }

        persistLayout(currentPages, currentDock)
        _uiState.update {
            it.copy(
                pages = currentPages,
                dockPackages = currentDock,
                appContextMenuTarget = null
            )
        }
    }

    fun removeSlotItem(pageIndex: Int, itemId: String) {
        val updatedPages = _uiState.value.pages.mapIndexed { idx, page ->
            if (idx == pageIndex) {
                page.copy(items = page.items.filterNot { it.id == itemId })
            } else page
        }
        persistPages(updatedPages)
        _uiState.update { it.copy(pages = updatedPages) }
    }

    fun moveSlotItem(pageIndex: Int, itemId: String, delta: Int) {
        val pages = _uiState.value.pages.toMutableList()
        val page = pages.getOrNull(pageIndex) ?: return
        val items = page.items.toMutableList()
        val idx = items.indexOfFirst { it.id == itemId }
        if (idx == -1) return
        val targetIdx = (idx + delta).coerceIn(0, items.lastIndex)
        if (targetIdx == idx) return
        val item = items.removeAt(idx)
        items.add(targetIdx, item)
        pages[pageIndex] = page.copy(items = items)
        persistPages(pages)
        _uiState.update { it.copy(pages = pages) }
    }

    fun addWidget(type: WidgetType, size: WidgetSize) {
        val currentPages = _uiState.value.pages.toMutableList()
        if (currentPages.isEmpty()) {
            currentPages.add(LauncherPage(0, emptyList()))
        }
        val targetPage = _uiState.value.currentPageIndex.coerceIn(0, currentPages.lastIndex)
        val widgetItem = HomeSlotItem.WidgetItem(
            id = "w_${type.name.lowercase()}_${UUID.randomUUID().toString().take(6)}",
            type = type,
            size = size
        )
        val page = currentPages[targetPage]
        currentPages[targetPage] = page.copy(items = listOf(widgetItem) + page.items)
        persistPages(currentPages)
        _uiState.update {
            it.copy(
                pages = currentPages,
                isWidgetGalleryOpen = false
            )
        }
        showBanner("${type.title} widget added")
    }

    fun addBlankHomePage() {
        val nextIdx = _uiState.value.pages.size
        val updated = _uiState.value.pages + LauncherPage(pageIndex = nextIdx, items = emptyList())
        persistPages(updated)
        _uiState.update { it.copy(pages = updated, currentPageIndex = nextIdx) }
    }

    fun openSpotlight() {
        _uiState.update {
            it.copy(
                isSpotlightOpen = true,
                isControlCenterOpen = false,
                spotlightQuery = "",
                spotlightMathResult = null
            )
        }
    }

    fun closeSpotlight() {
        _uiState.update {
            it.copy(
                isSpotlightOpen = false,
                spotlightQuery = "",
                spotlightMathResult = null
            )
        }
    }

    fun updateSpotlightQuery(query: String) {
        val mathResult = QuickMathEvaluator.evaluate(query)
        _uiState.update {
            it.copy(
                spotlightQuery = query,
                spotlightMathResult = mathResult
            )
        }
    }

    fun searchOnWeb(query: String) {
        appRepo.openWebSearch(query)
        closeSpotlight()
    }

    fun openControlCenter() {
        _uiState.update {
            it.copy(
                isControlCenterOpen = true,
                isSpotlightOpen = false,
                appContextMenuTarget = null
            )
        }
    }

    fun closeControlCenter() {
        _uiState.update { it.copy(isControlCenterOpen = false) }
    }

    fun openWidgetGallery() {
        _uiState.update { it.copy(isWidgetGalleryOpen = true) }
    }

    fun closeWidgetGallery() {
        _uiState.update { it.copy(isWidgetGalleryOpen = false) }
    }

    fun openSettings() {
        _uiState.update {
            it.copy(
                isSettingsOpen = true,
                isControlCenterOpen = false
            )
        }
    }

    fun closeSettings() {
        _uiState.update { it.copy(isSettingsOpen = false) }
    }

    fun showLockScreen() {
        _uiState.update {
            it.copy(
                isLockScreenVisible = true,
                isControlCenterOpen = false,
                isSpotlightOpen = false
            )
        }
    }

    fun unlockScreen() {
        _uiState.update { it.copy(isLockScreenVisible = false) }
    }

    fun openNoteEditor() {
        _uiState.update { it.copy(isNoteEditorOpen = true) }
    }

    fun closeNoteEditor() {
        _uiState.update { it.copy(isNoteEditorOpen = false) }
    }

    fun saveQuickNote(note: String) {
        viewModelScope.launch {
            prefsRepo.updateSettings { it.copy(quickNoteText = note) }
        }
        _uiState.update { it.copy(isNoteEditorOpen = false) }
    }

    fun toggleDynamicIslandExpand() {
        _uiState.update { state ->
            val next = when (state.dynamicIslandMode) {
                DynamicIslandMode.COMPACT -> if (state.isTimerRunning) DynamicIslandMode.EXPANDED_TIMER else DynamicIslandMode.EXPANDED_MEDIA
                DynamicIslandMode.EXPANDED_MEDIA,
                DynamicIslandMode.EXPANDED_TIMER -> DynamicIslandMode.COMPACT
            }
            state.copy(dynamicIslandMode = next)
        }
    }

    fun collapseDynamicIsland() {
        _uiState.update { it.copy(dynamicIslandMode = DynamicIslandMode.COMPACT) }
    }

    fun addLocalAudioUris(uris: List<Uri>) {
        if (uris.isEmpty()) return
        val contentResolver = getApplication<Application>().contentResolver
        uris.forEach { uri ->
            runCatching {
                contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
        }
        viewModelScope.launch {
            val newTracks = uris.map { audioPlayer.extractMetadata(it.toString()) }
            val existing = _uiState.value.audioPlaylist
            val merged = (existing + newTracks).distinctBy { it.uriString }
            val startIdx = existing.size.coerceAtMost((merged.size - 1).coerceAtLeast(0))
            prefsRepo.saveAudioPlaylistUris(merged.map { it.uriString })

            val targetTrack = merged.getOrNull(startIdx) ?: return@launch
            val started = audioPlayer.playUri(targetTrack.uriString)
            hasPreparedAudioTrack = started
            _uiState.update {
                it.copy(
                    audioPlaylist = merged,
                    currentTrackIndex = startIdx,
                    mediaTrackTitle = targetTrack.title,
                    mediaTrackArtist = targetTrack.artist,
                    audioDurationMs = targetTrack.durationMs,
                    audioPositionMs = 0L,
                    isMediaPlaying = started,
                    statusBannerMessage = if (started) "Playing ${targetTrack.title}" else "Could not play selected audio file"
                )
            }
        }
    }

    fun toggleMediaPlayback() {
        val state = _uiState.value
        if (state.audioPlaylist.isEmpty()) {
            showBanner("Tap + on Music player to choose audio files from your phone")
            return
        }
        if (state.isMediaPlaying) {
            audioPlayer.pause()
            _uiState.update { it.copy(isMediaPlaying = false) }
        } else {
            val resumed = if (hasPreparedAudioTrack) audioPlayer.resume() else false
            if (resumed) {
                _uiState.update { it.copy(isMediaPlaying = true) }
            } else {
                playTrackAtIndex(state.currentTrackIndex)
            }
        }
    }

    fun nextMediaTrack() {
        val playlist = _uiState.value.audioPlaylist
        if (playlist.isEmpty()) {
            showBanner("Tap + to add songs from your phone")
            return
        }
        val nextIdx = (_uiState.value.currentTrackIndex + 1) % playlist.size
        playTrackAtIndex(nextIdx)
    }

    fun previousMediaTrack() {
        val playlist = _uiState.value.audioPlaylist
        if (playlist.isEmpty()) return
        val prevIdx = if (_uiState.value.currentTrackIndex <= 0) playlist.lastIndex else _uiState.value.currentTrackIndex - 1
        playTrackAtIndex(prevIdx)
    }

    fun seekMediaToFraction(fraction: Float) {
        val dur = _uiState.value.audioDurationMs
        if (dur <= 0L || !hasPreparedAudioTrack) return
        val targetMs = (fraction.coerceIn(0f, 1f) * dur).toInt()
        audioPlayer.seekTo(targetMs)
        _uiState.update { it.copy(audioPositionMs = targetMs.toLong()) }
    }

    private fun playTrackAtIndex(index: Int) {
        val playlist = _uiState.value.audioPlaylist
        val track = playlist.getOrNull(index) ?: return
        val started = audioPlayer.playUri(track.uriString)
        hasPreparedAudioTrack = started
        _uiState.update {
            it.copy(
                currentTrackIndex = index,
                mediaTrackTitle = track.title,
                mediaTrackArtist = track.artist,
                audioDurationMs = track.durationMs,
                audioPositionMs = 0L,
                isMediaPlaying = started,
                statusBannerMessage = if (!started) "Unable to play ${track.title}" else null
            )
        }
    }

    override fun onCleared() {
        super.onCleared()
        audioPlayer.release()
    }

    fun startQuickTimer(seconds: Int = 300) {
        _uiState.update {
            it.copy(
                timerRemainingSeconds = seconds,
                isTimerRunning = true,
                dynamicIslandMode = DynamicIslandMode.EXPANDED_TIMER
            )
        }
    }

    fun toggleTimerPause() {
        _uiState.update { state ->
            if (state.timerRemainingSeconds <= 0) state
            else state.copy(isTimerRunning = !state.isTimerRunning)
        }
    }

    fun cancelTimer() {
        _uiState.update {
            it.copy(
                timerRemainingSeconds = 0,
                isTimerRunning = false,
                dynamicIslandMode = DynamicIslandMode.COMPACT
            )
        }
    }

    fun toggleFlashlight() {
        val desired = !_uiState.value.isFlashlightOn
        val success = appRepo.toggleFlashlight(desired)
        _uiState.update {
            it.copy(
                isFlashlightOn = if (success) desired else desired,
                statusBannerMessage = if (!success && desired) "Flashlight toggled (no physical flash detected)" else null
            )
        }
    }

    fun toggleFocusSilent() {
        _uiState.update { it.copy(isFocusSilentOn = !it.isFocusSilentOn) }
    }

    fun updateMediaVolume(fraction: Float) {
        appRepo.setMediaVolumeFraction(fraction)
        _uiState.update { it.copy(mediaVolume = fraction.coerceIn(0f, 1f)) }
    }

    fun updateScreenBrightness(fraction: Float) {
        _uiState.update { it.copy(screenBrightness = fraction.coerceIn(0.25f, 1f)) }
    }

    fun openWifiSettings() = appRepo.openWifiSettings()
    fun openBluetoothSettings() = appRepo.openBluetoothSettings()
    fun openSystemSettings() = appRepo.openSystemSettings()
    fun openHomeLauncherPicker() = appRepo.openHomeLauncherPicker()
    fun openCameraApp() = appRepo.openCameraApp()

    fun setWallpaper(option: WallpaperOption, customUri: String? = null) {
        viewModelScope.launch {
            prefsRepo.updateSettings {
                it.copy(
                    wallpaper = option,
                    customWallpaperUri = customUri ?: it.customWallpaperUri
                )
            }
        }
    }

    fun toggleDarkAppearance() {
        viewModelScope.launch {
            prefsRepo.updateSettings { it.copy(isDarkAppearance = !it.isDarkAppearance) }
        }
    }

    fun toggleShowAppLabels() {
        viewModelScope.launch {
            prefsRepo.updateSettings { it.copy(showAppLabels = !it.showAppLabels) }
        }
    }

    fun toggleEnableDynamicIsland() {
        viewModelScope.launch {
            prefsRepo.updateSettings { it.copy(enableDynamicIsland = !it.enableDynamicIsland) }
        }
    }

    fun toggleShowLockScreenOnBoot() {
        viewModelScope.launch {
            prefsRepo.updateSettings { it.copy(showLockScreenOnBoot = !it.showLockScreenOnBoot) }
        }
    }

    fun toggleFullScreenImmersive() {
        viewModelScope.launch {
            prefsRepo.updateSettings { it.copy(isFullScreenImmersive = !it.isFullScreenImmersive) }
        }
    }

    fun toggleUseIosStyleIcons() {
        viewModelScope.launch {
            prefsRepo.updateSettings { it.copy(useIosStyleIcons = !it.useIosStyleIcons) }
        }
    }

    fun toggleAssistiveTouch() {
        viewModelScope.launch {
            prefsRepo.updateSettings { it.copy(enableAssistiveTouch = !it.enableAssistiveTouch) }
        }
    }

    fun cycleWeatherLocation() {
        val presets = listOf(
            Triple("Cupertino", 21, "Partly Cloudy"),
            Triple("New York", 14, "Clear Sky"),
            Triple("Tokyo", 18, "Light Breeze"),
            Triple("London", 12, "Mist & Clouds")
        )
        val cur = _uiState.value.settings.weatherCity
        val next = presets[(presets.indexOfFirst { it.first == cur } + 1) % presets.size]
        viewModelScope.launch {
            prefsRepo.updateSettings {
                it.copy(
                    weatherCity = next.first,
                    weatherTempC = next.second,
                    weatherCondition = next.third
                )
            }
        }
    }

    fun resetHomeLayout() {
        viewModelScope.launch {
            val reset = prefsRepo.resetLayoutToDefault(_uiState.value.allAppsSorted)
            _uiState.update {
                it.copy(
                    pages = reset.pages,
                    dockPackages = reset.dockPackages,
                    hiddenPackages = reset.hiddenPackages,
                    isJiggleMode = false,
                    currentPageIndex = 0
                )
            }
            showBanner("Home Screen layout reset")
        }
    }

    fun dismissBanner() {
        _uiState.update { it.copy(statusBannerMessage = null) }
    }

    private fun showBanner(message: String) {
        _uiState.update { it.copy(statusBannerMessage = message) }
    }

    private fun persistPages(pages: List<LauncherPage>) {
        persistLayout(pages, _uiState.value.dockPackages)
    }

    private fun persistLayout(pages: List<LauncherPage>, dock: List<String>) {
        viewModelScope.launch {
            prefsRepo.saveLayout(
                PersistedLayout(
                    pages = pages,
                    dockPackages = dock,
                    hiddenPackages = _uiState.value.hiddenPackages
                )
            )
        }
    }
}
