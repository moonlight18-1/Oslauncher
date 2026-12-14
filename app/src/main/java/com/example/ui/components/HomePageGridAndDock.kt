package com.example.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.BatteryStatus
import com.example.model.HomeSlotItem
import com.example.model.InstalledApp
import com.example.model.LauncherPage
import com.example.model.LauncherSettings
import com.example.model.WidgetSize

private sealed class GridRow {
    data class WidgetPair(val left: HomeSlotItem.WidgetItem, val right: HomeSlotItem.WidgetItem?) : GridRow()
    data class FullWidthWidget(val widget: HomeSlotItem.WidgetItem) : GridRow()
    data class AppRow(val items: List<HomeSlotItem>) : GridRow()
}

private fun packItemsIntoRows(items: List<HomeSlotItem>): List<GridRow> {
    val rows = mutableListOf<GridRow>()
    var pendingSmallWidget: HomeSlotItem.WidgetItem? = null
    val pendingSmallIcons = mutableListOf<HomeSlotItem>()

    fun flushIcons() {
        pendingSmallIcons.chunked(4).forEach { chunk ->
            rows.add(GridRow.AppRow(chunk))
        }
        pendingSmallIcons.clear()
    }

    for (item in items) {
        when (item) {
            is HomeSlotItem.WidgetItem -> {
                flushIcons()
                if (item.size == WidgetSize.SMALL) {
                    val prev = pendingSmallWidget
                    if (prev == null) {
                        pendingSmallWidget = item
                    } else {
                        rows.add(GridRow.WidgetPair(prev, item))
                        pendingSmallWidget = null
                    }
                } else {
                    pendingSmallWidget?.let {
                        rows.add(GridRow.WidgetPair(it, null))
                        pendingSmallWidget = null
                    }
                    rows.add(GridRow.FullWidthWidget(item))
                }
            }
            is HomeSlotItem.AppItem,
            is HomeSlotItem.FolderItem -> {
                pendingSmallWidget?.let {
                    rows.add(GridRow.WidgetPair(it, null))
                    pendingSmallWidget = null
                }
                pendingSmallIcons.add(item)
            }
        }
    }
    pendingSmallWidget?.let { rows.add(GridRow.WidgetPair(it, null)) }
    flushIcons()
    return rows
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomePageGrid(
    page: LauncherPage,
    appsMap: Map<String, InstalledApp>,
    settings: LauncherSettings,
    batteryStatus: BatteryStatus,
    currentTimeMillis: Long,
    musicState: MusicWidgetState,
    isJiggleMode: Boolean,
    onLaunchApp: (InstalledApp) -> Unit,
    onOpenFolder: (HomeSlotItem.FolderItem) -> Unit,
    onAppLongPress: (InstalledApp) -> Unit,
    onEnterJiggleMode: () -> Unit,
    onExitJiggleMode: () -> Unit,
    onRemoveItem: (String) -> Unit,
    onMoveItem: (String, Int) -> Unit,
    onCycleWeather: () -> Unit,
    onOpenNoteEditor: () -> Unit,
    onOpenWidgetGallery: () -> Unit,
    modifier: Modifier = Modifier
) {
    val rows = remember(page.items) { packItemsIntoRows(page.items) }
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .combinedClickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = { if (isJiggleMode) onExitJiggleMode() },
                onLongClick = { if (!isJiggleMode) onEnterJiggleMode() }
            )
            .padding(horizontal = 18.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (rows.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(22.dp))
                        .background(Color(0x33FFFFFF))
                        .border(0.8.dp, Color(0x55FFFFFF), RoundedCornerShape(22.dp))
                        .clickable(onClick = onOpenWidgetGallery)
                        .padding(horizontal = 20.dp, vertical = 14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Add, contentDescription = null, tint = Color.White)
                        Spacer(Modifier.width(8.dp))
                        Text("Tap to add Widgets or drag apps from App Library", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }
        } else {
            rows.forEachIndexed { rowIdx, row ->
                when (row) {
                    is GridRow.WidgetPair -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            IosWidgetCard(
                                widget = row.left,
                                settings = settings,
                                batteryStatus = batteryStatus,
                                currentTimeMillis = currentTimeMillis,
                                musicState = musicState,
                                isJiggleMode = isJiggleMode,
                                phaseSeed = rowIdx * 2,
                                onLongPress = onEnterJiggleMode,
                                onRemove = { onRemoveItem(row.left.id) },
                                onCycleWeather = onCycleWeather,
                                onOpenNoteEditor = onOpenNoteEditor,
                                modifier = Modifier.weight(1f)
                            )
                            if (row.right != null) {
                                IosWidgetCard(
                                    widget = row.right,
                                    settings = settings,
                                    batteryStatus = batteryStatus,
                                    currentTimeMillis = currentTimeMillis,
                                    musicState = musicState,
                                    isJiggleMode = isJiggleMode,
                                    phaseSeed = rowIdx * 2 + 1,
                                    onLongPress = onEnterJiggleMode,
                                    onRemove = { onRemoveItem(row.right.id) },
                                    onCycleWeather = onCycleWeather,
                                    onOpenNoteEditor = onOpenNoteEditor,
                                    modifier = Modifier.weight(1f)
                                )
                            } else {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                    is GridRow.FullWidthWidget -> {
                        IosWidgetCard(
                            widget = row.widget,
                            settings = settings,
                            batteryStatus = batteryStatus,
                            currentTimeMillis = currentTimeMillis,
                            musicState = musicState,
                            isJiggleMode = isJiggleMode,
                            phaseSeed = rowIdx,
                            onLongPress = onEnterJiggleMode,
                            onRemove = { onRemoveItem(row.widget.id) },
                            onCycleWeather = onCycleWeather,
                            onOpenNoteEditor = onOpenNoteEditor,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    is GridRow.AppRow -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            for (col in 0 until 4) {
                                val slot = row.items.getOrNull(col)
                                Box(
                                    modifier = Modifier.weight(1f),
                                    contentAlignment = Alignment.TopCenter
                                ) {
                                    when (slot) {
                                        is HomeSlotItem.AppItem -> {
                                            val app = appsMap[slot.packageName]
                                            if (app != null) {
                                                IosAppIconTile(
                                                    app = app,
                                                    showLabel = settings.showAppLabels,
                                                    useIosStyleIcons = settings.useIosStyleIcons,
                                                    isJiggleMode = isJiggleMode,
                                                    phaseSeed = rowIdx * 4 + col,
                                                    onTap = { onLaunchApp(app) },
                                                    onLongPress = { onAppLongPress(app) },
                                                    onRemove = { onRemoveItem(slot.id) },
                                                    onMoveLeft = { onMoveItem(slot.id, -1) },
                                                    onMoveRight = { onMoveItem(slot.id, 1) }
                                                )
                                            }
                                        }
                                        is HomeSlotItem.FolderItem -> {
                                            IosFolderTile(
                                                folder = slot,
                                                appsMap = appsMap,
                                                showLabel = settings.showAppLabels,
                                                useIosStyleIcons = settings.useIosStyleIcons,
                                                isJiggleMode = isJiggleMode,
                                                phaseSeed = rowIdx * 4 + col,
                                                onTap = { onOpenFolder(slot) },
                                                onLongPress = onEnterJiggleMode,
                                                onRemove = { onRemoveItem(slot.id) }
                                            )
                                        }
                                        else -> Spacer(Modifier.size(60.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
fun IosBottomDockArea(
    pageCount: Int,
    currentPage: Int,
    dockPackages: List<String>,
    appsMap: Map<String, InstalledApp>,
    useIosStyleIcons: Boolean,
    isFullScreenImmersive: Boolean,
    isJiggleMode: Boolean,
    onSelectPage: (Int) -> Unit,
    onOpenSpotlight: () -> Unit,
    onOpenSettings: () -> Unit,
    onLaunchApp: (InstalledApp) -> Unit,
    onAppLongPress: (InstalledApp) -> Unit,
    onRemoveFromDock: (InstalledApp) -> Unit,
    onHomeIndicatorTap: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dockApps = dockPackages.mapNotNull { appsMap[it] }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .then(if (isFullScreenImmersive) Modifier.padding(bottom = 8.dp) else Modifier.navigationBarsPadding())
            .padding(horizontal = 14.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Search Pill + Page Dots Row
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0x44FFFFFF))
                    .border(0.6.dp, Color(0x55FFFFFF), RoundedCornerShape(18.dp))
                    .clickable(onClick = onOpenSpotlight)
                    .padding(horizontal = 12.dp, vertical = 5.dp)
                    .testTag("search_pill_button")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search",
                        tint = Color.White,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = "Search",
                        color = Color.White,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // Page dots (last dot represents App Library)
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                for (i in 0 until pageCount) {
                    val active = i == currentPage
                    Box(
                        modifier = Modifier
                            .size(if (active) 7.5.dp else 6.5.dp)
                            .clip(CircleShape)
                            .background(if (active) Color.White else Color(0x66FFFFFF))
                            .clickable { onSelectPage(i) }
                    )
                }
            }

            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(Color(0x44FFFFFF))
                    .border(0.6.dp, Color(0x55FFFFFF), CircleShape)
                    .clickable(onClick = onOpenSettings)
                    .testTag("home_settings_pill"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = "Launcher Settings",
                    tint = Color.White,
                    modifier = Modifier.size(14.dp)
                )
            }
        }

        // Floating Frosted Glass Dock
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(30.dp))
                .background(Color(0x52FFFFFF))
                .border(0.8.dp, Color(0x66FFFFFF), RoundedCornerShape(30.dp))
                .padding(horizontal = 14.dp, vertical = 10.dp)
                .testTag("ios_bottom_dock")
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (dockApps.isEmpty()) {
                    Text(
                        text = "Long-press any app to pin to Dock",
                        color = Color(0xDDFFFFFF),
                        fontSize = 12.sp,
                        modifier = Modifier.padding(vertical = 18.dp)
                    )
                } else {
                    dockApps.forEachIndexed { idx, app ->
                        IosAppIconTile(
                            app = app,
                            showLabel = false,
                            useIosStyleIcons = useIosStyleIcons,
                            isJiggleMode = isJiggleMode,
                            phaseSeed = idx,
                            onTap = { onLaunchApp(app) },
                            onLongPress = { onAppLongPress(app) },
                            onRemove = { onRemoveFromDock(app) },
                            iconSize = 58.dp
                        )
                    }
                }
            }
        }

        // Authentic iPhone Home Indicator Bar
        Box(
            modifier = Modifier
                .width(136.dp)
                .height(5.dp)
                .clip(CircleShape)
                .background(Color(0xCCFFFFFF))
                .clickable(onClick = onHomeIndicatorTap)
                .testTag("iphone_home_indicator")
        )
    }
}
