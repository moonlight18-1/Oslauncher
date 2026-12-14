package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.AppContextMenuOverlay
import com.example.ui.components.AssistiveTouchOrbOverlay
import com.example.ui.components.ExpandedFolderOverlay
import com.example.ui.components.HomePageGrid
import com.example.ui.components.IosBottomDockArea
import com.example.ui.components.IosStatusBarAndIsland
import com.example.ui.components.MusicWidgetState
import com.example.ui.components.WallpaperBackground
import com.example.ui.screens.AppLibraryScreen
import com.example.ui.screens.ControlCenterOverlay
import com.example.ui.screens.LauncherSettingsScreen
import com.example.ui.screens.LockScreenOverlay
import com.example.ui.screens.QuickNoteEditorDialog
import com.example.ui.screens.SpotlightSearchOverlay
import com.example.ui.screens.WidgetGalleryOverlay
import com.example.ui.theme.OSLauncherTheme
import com.example.viewmodel.LauncherUiState
import com.example.viewmodel.LauncherViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val viewModel: LauncherViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContent {
            val state by viewModel.uiState.collectAsStateWithLifecycle()

            LaunchedEffect(state.settings.isFullScreenImmersive) {
                applyImmersiveSystemBars(state.settings.isFullScreenImmersive)
            }

            OSLauncherTheme(darkTheme = state.settings.isDarkAppearance) {
                OSLauncherRoot(state = state, viewModel = viewModel)
            }
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            applyImmersiveSystemBars(viewModel.uiState.value.settings.isFullScreenImmersive)
        }
    }

    private fun applyImmersiveSystemBars(immersive: Boolean) {
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        if (immersive) {
            controller.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            controller.hide(WindowInsetsCompat.Type.systemBars())
        } else {
            controller.show(WindowInsetsCompat.Type.systemBars())
        }
    }
}

@Composable
private fun OSLauncherRoot(
    state: LauncherUiState,
    viewModel: LauncherViewModel
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshDefaultLauncherStatus()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    var currentTimeMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            currentTimeMillis = System.currentTimeMillis()
            delay(1000L)
        }
    }

    LaunchedEffect(state.statusBannerMessage) {
        if (state.statusBannerMessage != null) {
            delay(2400L)
            viewModel.dismissBanner()
        }
    }

    val audioPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isNotEmpty()) {
            viewModel.addLocalAudioUris(uris)
        }
    }
    val pickLocalMusic: () -> Unit = {
        audioPickerLauncher.launch(arrayOf("audio/*"))
    }
    val musicWidgetState = remember(
        state.isMediaPlaying,
        state.mediaTrackTitle,
        state.mediaTrackArtist,
        state.audioPositionMs,
        state.audioDurationMs,
        state.audioPlaylist.isNotEmpty()
    ) {
        MusicWidgetState(
            isPlaying = state.isMediaPlaying,
            trackTitle = state.mediaTrackTitle,
            trackArtist = state.mediaTrackArtist,
            positionMs = state.audioPositionMs,
            durationMs = state.audioDurationMs,
            hasPlaylist = state.audioPlaylist.isNotEmpty(),
            onPickMusic = pickLocalMusic,
            onTogglePlay = viewModel::toggleMediaPlayback,
            onPrevious = viewModel::previousMediaTrack,
            onNext = viewModel::nextMediaTrack
        )
    }

    val totalPages = state.pages.size.coerceAtLeast(1) + 1 // +1 for App Library
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { totalPages })
    val scope = rememberCoroutineScope()

    LaunchedEffect(pagerState.currentPage) {
        viewModel.setCurrentPageIndex(pagerState.currentPage.coerceAtMost((state.pages.size - 1).coerceAtLeast(0)))
    }

    // Back handling for Launcher overlays & navigation
    val hasActiveOverlay = state.isLockScreenVisible ||
        state.isSettingsOpen ||
        state.isWidgetGalleryOpen ||
        state.isControlCenterOpen ||
        state.isSpotlightOpen ||
        state.openedFolder != null ||
        state.appContextMenuTarget != null ||
        state.isJiggleMode ||
        pagerState.currentPage > 0

    BackHandler(enabled = hasActiveOverlay) {
        when {
            state.appContextMenuTarget != null -> viewModel.dismissAppContextMenu()
            state.openedFolder != null -> viewModel.closeFolder()
            state.isWidgetGalleryOpen -> viewModel.closeWidgetGallery()
            state.isSettingsOpen -> viewModel.closeSettings()
            state.isControlCenterOpen -> viewModel.closeControlCenter()
            state.isSpotlightOpen -> viewModel.closeSpotlight()
            state.isJiggleMode -> viewModel.exitJiggleMode()
            pagerState.currentPage > 0 -> scope.launch { pagerState.animateScrollToPage(0) }
        }
    }

    val isOverlayDimmed = state.isSpotlightOpen ||
        state.isControlCenterOpen ||
        state.openedFolder != null ||
        state.appContextMenuTarget != null ||
        state.isWidgetGalleryOpen ||
        pagerState.currentPage == totalPages - 1

    var rootWidthPx = remember { 1080 }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .onSizeChanged { rootWidthPx = it.width.coerceAtLeast(1) }
    ) {
        WallpaperBackground(
            wallpaper = state.settings.wallpaper,
            customWallpaperUri = state.settings.customWallpaperUri,
            isOverlayDimmed = isOverlayDimmed,
            brightnessFraction = state.screenBrightness
        )

        if (state.isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Color.White)
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(state.isJiggleMode, state.isLockScreenVisible) {
                        var startX = 0f
                        var cumulativeDragY = 0f
                        detectVerticalDragGestures(
                            onDragStart = { offset ->
                                startX = offset.x
                                cumulativeDragY = 0f
                            },
                            onVerticalDrag = { _, dragAmount ->
                                cumulativeDragY += dragAmount
                            },
                            onDragEnd = {
                                if (!state.isJiggleMode && !state.isLockScreenVisible && cumulativeDragY > 90f) {
                                    if (startX > rootWidthPx * 0.62f) {
                                        viewModel.openControlCenter()
                                    } else {
                                        viewModel.openSpotlight()
                                    }
                                }
                            }
                        )
                    }
            ) {
                IosStatusBarAndIsland(
                    currentTimeMillis = currentTimeMillis,
                    batteryStatus = state.batteryStatus,
                    isWifiConnected = state.isWifiConnected,
                    enableDynamicIsland = state.settings.enableDynamicIsland,
                    isFullScreenImmersive = state.settings.isFullScreenImmersive,
                    dynamicIslandMode = state.dynamicIslandMode,
                    isJiggleMode = state.isJiggleMode,
                    isMediaPlaying = state.isMediaPlaying,
                    mediaTrackTitle = state.mediaTrackTitle,
                    mediaTrackArtist = state.mediaTrackArtist,
                    audioPositionMs = state.audioPositionMs,
                    audioDurationMs = state.audioDurationMs,
                    hasAudioPlaylist = state.audioPlaylist.isNotEmpty(),
                    timerRemainingSeconds = state.timerRemainingSeconds,
                    isTimerRunning = state.isTimerRunning,
                    isFlashlightOn = state.isFlashlightOn,
                    onToggleIsland = viewModel::toggleDynamicIslandExpand,
                    onPickLocalMusic = pickLocalMusic,
                    onToggleMediaPlay = viewModel::toggleMediaPlayback,
                    onPreviousMediaTrack = viewModel::previousMediaTrack,
                    onNextMediaTrack = viewModel::nextMediaTrack,
                    onStartTimer = { viewModel.startQuickTimer(300) },
                    onToggleTimerPause = viewModel::toggleTimerPause,
                    onCancelTimer = viewModel::cancelTimer,
                    onOpenControlCenter = viewModel::openControlCenter,
                    onOpenWidgetGallery = viewModel::openWidgetGallery,
                    onExitJiggleMode = viewModel::exitJiggleMode
                )

                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) { pageIdx ->
                    if (pageIdx < state.pages.size) {
                        HomePageGrid(
                            page = state.pages[pageIdx],
                            appsMap = state.installedApps,
                            settings = state.settings,
                            batteryStatus = state.batteryStatus,
                            currentTimeMillis = currentTimeMillis,
                            musicState = musicWidgetState,
                            isJiggleMode = state.isJiggleMode,
                            onLaunchApp = viewModel::launchApp,
                            onOpenFolder = viewModel::openFolder,
                            onAppLongPress = viewModel::showAppContextMenu,
                            onEnterJiggleMode = viewModel::enterJiggleMode,
                            onExitJiggleMode = viewModel::exitJiggleMode,
                            onRemoveItem = { itemId -> viewModel.removeSlotItem(pageIdx, itemId) },
                            onMoveItem = { itemId, delta -> viewModel.moveSlotItem(pageIdx, itemId, delta) },
                            onCycleWeather = viewModel::cycleWeatherLocation,
                            onOpenNoteEditor = viewModel::openNoteEditor,
                            onOpenWidgetGallery = viewModel::openWidgetGallery
                        )
                    } else {
                        AppLibraryScreen(
                            categorizedApps = state.categorizedApps,
                            allAppsSorted = state.allAppsSorted,
                            useIosStyleIcons = state.settings.useIosStyleIcons,
                            onLaunchApp = viewModel::launchApp,
                            onAddAppToHome = { app ->
                                viewModel.addAppToHomeScreen(app)
                            }
                        )
                    }
                }

                // Hide Dock on App Library page just like iPhone
                AnimatedVisibility(
                    visible = pagerState.currentPage < totalPages - 1,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    IosBottomDockArea(
                        pageCount = totalPages,
                        currentPage = pagerState.currentPage,
                        dockPackages = state.dockPackages,
                        appsMap = state.installedApps,
                        useIosStyleIcons = state.settings.useIosStyleIcons,
                        isFullScreenImmersive = state.settings.isFullScreenImmersive,
                        isJiggleMode = state.isJiggleMode,
                        onSelectPage = { idx -> scope.launch { pagerState.animateScrollToPage(idx) } },
                        onOpenSpotlight = viewModel::openSpotlight,
                        onOpenSettings = viewModel::openSettings,
                        onLaunchApp = viewModel::launchApp,
                        onAppLongPress = viewModel::showAppContextMenu,
                        onRemoveFromDock = viewModel::toggleAppInDock,
                        onHomeIndicatorTap = {
                            if (state.isJiggleMode) {
                                viewModel.exitJiggleMode()
                            } else {
                                scope.launch { pagerState.animateScrollToPage(0) }
                            }
                        }
                    )
                }
            }
        }

        // Optional Floating iPhone AssistiveTouch Orb
        if (state.settings.enableAssistiveTouch && !state.isLockScreenVisible && !state.isLoading) {
            AssistiveTouchOrbOverlay(
                onGoHome = {
                    viewModel.closeControlCenter()
                    viewModel.closeSpotlight()
                    viewModel.closeSettings()
                    viewModel.closeFolder()
                    scope.launch { pagerState.animateScrollToPage(0) }
                },
                onOpenControlCenter = viewModel::openControlCenter,
                onOpenSpotlight = viewModel::openSpotlight,
                onOpenLockScreen = viewModel::showLockScreen,
                onOpenWidgetGallery = viewModel::openWidgetGallery,
                onOpenSettings = viewModel::openSettings
            )
        }

        // Expanded Folder Overlay
        AnimatedVisibility(
            visible = state.openedFolder != null,
            enter = fadeIn() + scaleIn(initialScale = 0.85f),
            exit = fadeOut() + scaleOut(targetScale = 0.85f)
        ) {
            state.openedFolder?.let { folder ->
                ExpandedFolderOverlay(
                    folder = folder,
                    appsMap = state.installedApps,
                    useIosStyleIcons = state.settings.useIosStyleIcons,
                    onRename = { newName -> viewModel.renameFolder(folder.id, newName) },
                    onLaunchApp = viewModel::launchApp,
                    onDismiss = viewModel::closeFolder
                )
            }
        }

        // Haptic Touch Context Menu Overlay
        AnimatedVisibility(
            visible = state.appContextMenuTarget != null,
            enter = fadeIn() + scaleIn(initialScale = 0.9f),
            exit = fadeOut() + scaleOut(targetScale = 0.9f)
        ) {
            state.appContextMenuTarget?.let { target ->
                AppContextMenuOverlay(
                    app = target,
                    isInDock = target.packageName in state.dockPackages,
                    useIosStyleIcons = state.settings.useIosStyleIcons,
                    onDismiss = viewModel::dismissAppContextMenu,
                    onEditHomeScreen = viewModel::enterJiggleMode,
                    onToggleDock = { viewModel.toggleAppInDock(target) },
                    onAppInfo = { viewModel.openAppInfo(target.packageName) },
                    onUninstall = { viewModel.uninstallApp(target.packageName) }
                )
            }
        }

        // Spotlight Search Overlay
        AnimatedVisibility(
            visible = state.isSpotlightOpen,
            enter = fadeIn() + slideInVertically { -it / 6 },
            exit = fadeOut() + slideOutVertically { -it / 6 }
        ) {
            SpotlightSearchOverlay(
                query = state.spotlightQuery,
                mathResult = state.spotlightMathResult,
                allApps = state.allAppsSorted,
                recentPackages = state.recentLaunchedPackages,
                appsMap = state.installedApps,
                useIosStyleIcons = state.settings.useIosStyleIcons,
                onQueryChange = viewModel::updateSpotlightQuery,
                onLaunchApp = viewModel::launchApp,
                onSearchWeb = viewModel::searchOnWeb,
                onDismiss = viewModel::closeSpotlight
            )
        }

        // Control Center Overlay
        AnimatedVisibility(
            visible = state.isControlCenterOpen,
            enter = fadeIn() + slideInVertically { -it / 4 },
            exit = fadeOut() + slideOutVertically { -it / 4 }
        ) {
            ControlCenterOverlay(
                isWifiConnected = state.isWifiConnected,
                isFlashlightOn = state.isFlashlightOn,
                isFocusSilentOn = state.isFocusSilentOn,
                isDarkAppearance = state.settings.isDarkAppearance,
                isMediaPlaying = state.isMediaPlaying,
                hasAudioPlaylist = state.audioPlaylist.isNotEmpty(),
                mediaTrackTitle = state.mediaTrackTitle,
                mediaTrackArtist = state.mediaTrackArtist,
                brightnessFraction = state.screenBrightness,
                volumeFraction = state.mediaVolume,
                batteryPercent = state.batteryStatus.levelPercent,
                onDismiss = viewModel::closeControlCenter,
                onOpenWifi = viewModel::openWifiSettings,
                onOpenBluetooth = viewModel::openBluetoothSettings,
                onToggleFocusSilent = viewModel::toggleFocusSilent,
                onToggleFlashlight = viewModel::toggleFlashlight,
                onToggleDarkAppearance = viewModel::toggleDarkAppearance,
                onPickLocalMusic = pickLocalMusic,
                onToggleMediaPlay = viewModel::toggleMediaPlayback,
                onPreviousMediaTrack = viewModel::previousMediaTrack,
                onNextMediaTrack = viewModel::nextMediaTrack,
                onStartTimer = { viewModel.startQuickTimer(300) },
                onBrightnessChange = viewModel::updateScreenBrightness,
                onVolumeChange = viewModel::updateMediaVolume,
                onShowLockScreen = viewModel::showLockScreen,
                onOpenLauncherSettings = viewModel::openSettings,
                onOpenSystemSettings = viewModel::openSystemSettings
            )
        }

        // Widget Gallery Sheet
        AnimatedVisibility(
            visible = state.isWidgetGalleryOpen,
            enter = fadeIn() + slideInVertically { it },
            exit = fadeOut() + slideOutVertically { it }
        ) {
            WidgetGalleryOverlay(
                onAddWidget = viewModel::addWidget,
                onDismiss = viewModel::closeWidgetGallery
            )
        }

        // Launcher Settings Screen
        AnimatedVisibility(
            visible = state.isSettingsOpen,
            enter = fadeIn() + slideInVertically { it / 3 },
            exit = fadeOut() + slideOutVertically { it / 3 }
        ) {
            LauncherSettingsScreen(
                settings = state.settings,
                isDefaultLauncher = state.isDefaultLauncher,
                onClose = viewModel::closeSettings,
                onSetDefaultLauncher = viewModel::openHomeLauncherPicker,
                onSelectWallpaper = viewModel::setWallpaper,
                onToggleDarkAppearance = viewModel::toggleDarkAppearance,
                onToggleShowAppLabels = viewModel::toggleShowAppLabels,
                onToggleDynamicIsland = viewModel::toggleEnableDynamicIsland,
                onToggleLockScreenOnBoot = viewModel::toggleShowLockScreenOnBoot,
                onToggleFullScreenImmersive = viewModel::toggleFullScreenImmersive,
                onToggleUseIosStyleIcons = viewModel::toggleUseIosStyleIcons,
                onToggleAssistiveTouch = viewModel::toggleAssistiveTouch,
                onPreviewLockScreen = {
                    viewModel.closeSettings()
                    viewModel.showLockScreen()
                },
                onAddBlankPage = {
                    viewModel.addBlankHomePage()
                    viewModel.closeSettings()
                },
                onRefreshApps = {
                    viewModel.refreshInstalledAppsAndLayout()
                    viewModel.closeSettings()
                },
                onResetLayout = {
                    viewModel.resetHomeLayout()
                    viewModel.closeSettings()
                }
            )
        }

        // Lock Screen Overlay
        AnimatedVisibility(
            visible = state.isLockScreenVisible,
            enter = fadeIn() + slideInVertically { -it },
            exit = fadeOut() + slideOutVertically { -it }
        ) {
            LockScreenOverlay(
                currentTimeMillis = currentTimeMillis,
                settings = state.settings,
                batteryStatus = state.batteryStatus,
                isFlashlightOn = state.isFlashlightOn,
                onToggleFlashlight = viewModel::toggleFlashlight,
                onOpenCamera = {
                    viewModel.unlockScreen()
                    viewModel.openCameraApp()
                },
                onUnlock = viewModel::unlockScreen
            )
        }

        // Quick Note Editor Dialog
        if (state.isNoteEditorOpen) {
            QuickNoteEditorDialog(
                initialNote = state.settings.quickNoteText,
                onSave = viewModel::saveQuickNote,
                onDismiss = viewModel::closeNoteEditor
            )
        }

        // Floating Status Pill Banner
        val bannerTop = WindowInsets.displayCutout.asPaddingValues().calculateTopPadding().coerceAtLeast(10.dp) + 46.dp
        AnimatedVisibility(
            visible = state.statusBannerMessage != null,
            enter = fadeIn() + slideInVertically { -it },
            exit = fadeOut() + slideOutVertically { -it },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = bannerTop)
        ) {
            state.statusBannerMessage?.let { msg ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xEE1C1C1E))
                        .padding(horizontal = 16.dp, vertical = 9.dp)
                ) {
                    Text(msg, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}
