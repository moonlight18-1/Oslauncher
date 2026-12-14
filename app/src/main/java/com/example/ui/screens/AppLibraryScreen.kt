package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppCategory
import com.example.model.InstalledApp
import com.example.ui.components.SquircleAppGraphic
import com.example.ui.theme.IosBlue

@Composable
fun AppLibraryScreen(
    categorizedApps: Map<AppCategory, List<InstalledApp>>,
    allAppsSorted: List<InstalledApp>,
    useIosStyleIcons: Boolean = true,
    onLaunchApp: (InstalledApp) -> Unit,
    onAddAppToHome: (InstalledApp) -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var expandedCategory by remember { mutableStateOf<AppCategory?>(null) }

    val filteredApps = remember(searchQuery, allAppsSorted) {
        if (searchQuery.isBlank()) allAppsSorted
        else allAppsSorted.filter {
            it.label.contains(searchQuery, ignoreCase = true) ||
                it.packageName.contains(searchQuery, ignoreCase = true)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .padding(horizontal = 18.dp, vertical = 10.dp)
    ) {
        // App Library Search Pill
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0x44FFFFFF))
                .border(0.7.dp, Color(0x55FFFFFF), RoundedCornerShape(16.dp))
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "Search App Library",
                tint = Color(0xCCFFFFFF),
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(8.dp))
            Box(modifier = Modifier.weight(1f)) {
                if (searchQuery.isEmpty()) {
                    Text(
                        text = "App Library",
                        color = Color(0xBBFFFFFF),
                        fontSize = 15.sp
                    )
                }
                BasicTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    singleLine = true,
                    textStyle = TextStyle(color = Color.White, fontSize = 15.sp),
                    cursorBrush = SolidColor(Color.White),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("app_library_search_input")
                )
            }
            if (searchQuery.isNotEmpty()) {
                IconButton(
                    onClick = { searchQuery = "" },
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Clear Search",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        if (searchQuery.isNotBlank()) {
            // Alphabetical Search List
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(filteredApps, key = { it.packageName }) { app ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0x38000000))
                            .clickable { onLaunchApp(app) }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            SquircleAppGraphic(app = app, size = 44.dp, useIosStyleIcons = useIosStyleIcons)
                            Column {
                                Text(
                                    text = app.label,
                                    color = Color.White,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = app.category.displayName,
                                    color = Color(0xAAFFFFFF),
                                    fontSize = 12.sp
                                )
                            }
                        }
                        IconButton(onClick = { onAddAppToHome(app) }) {
                            Icon(
                                imageVector = Icons.Default.AddCircleOutline,
                                contentDescription = "Add ${app.label} to Home Screen",
                                tint = Color.White
                            )
                        }
                    }
                }
            }
        } else if (expandedCategory != null) {
            val cat = expandedCategory!!
            val catApps = categorizedApps[cat].orEmpty()
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = cat.displayName,
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Back",
                        color = IosBlue,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xCCFFFFFF))
                            .clickable { expandedCategory = null }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
                Spacer(Modifier.height(14.dp))
                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(catApps, key = { it.packageName }) { app ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.clickable { onLaunchApp(app) }
                        ) {
                            SquircleAppGraphic(app = app, size = 58.dp, useIosStyleIcons = useIosStyleIcons)
                            Spacer(Modifier.height(5.dp))
                            Text(
                                text = app.label,
                                color = Color.White,
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        } else {
            val categories = categorizedApps.entries.toList()
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
                contentPadding = PaddingValues(bottom = 24.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(categories, key = { it.key.name }) { (category, apps) ->
                    AppLibraryCategoryCard(
                        category = category,
                        apps = apps,
                        useIosStyleIcons = useIosStyleIcons,
                        onLaunchApp = onLaunchApp,
                        onOpenCategory = { expandedCategory = category }
                    )
                }
            }
        }
    }
}

@Composable
private fun AppLibraryCategoryCard(
    category: AppCategory,
    apps: List<InstalledApp>,
    useIosStyleIcons: Boolean,
    onLaunchApp: (InstalledApp) -> Unit,
    onOpenCategory: () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(162.dp)
                .clip(RoundedCornerShape(26.dp))
                .background(Color(0x46FFFFFF))
                .border(0.8.dp, Color(0x66FFFFFF), RoundedCornerShape(26.dp))
                .clickable(onClick = onOpenCategory)
                .padding(14.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    apps.getOrNull(0)?.let { app ->
                        Box(modifier = Modifier.clickable { onLaunchApp(app) }) {
                            SquircleAppGraphic(app = app, size = 58.dp, useIosStyleIcons = useIosStyleIcons)
                        }
                    }
                    apps.getOrNull(1)?.let { app ->
                        Box(modifier = Modifier.clickable { onLaunchApp(app) }) {
                            SquircleAppGraphic(app = app, size = 58.dp, useIosStyleIcons = useIosStyleIcons)
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    apps.getOrNull(2)?.let { app ->
                        Box(modifier = Modifier.clickable { onLaunchApp(app) }) {
                            SquircleAppGraphic(app = app, size = 58.dp, useIosStyleIcons = useIosStyleIcons)
                        }
                    } ?: Spacer(Modifier.size(58.dp))

                    // Bottom-right 2x2 mini cluster (signature iOS App Library look)
                    val remaining = apps.drop(3).take(4)
                    if (remaining.isNotEmpty()) {
                        Column(
                            modifier = Modifier
                                .size(58.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable(onClick = onOpenCategory)
                                .padding(2.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                remaining.getOrNull(0)?.let { SquircleAppGraphic(it, size = 24.dp, useIosStyleIcons = useIosStyleIcons) }
                                remaining.getOrNull(1)?.let { SquircleAppGraphic(it, size = 24.dp, useIosStyleIcons = useIosStyleIcons) }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                remaining.getOrNull(2)?.let { SquircleAppGraphic(it, size = 24.dp, useIosStyleIcons = useIosStyleIcons) }
                                remaining.getOrNull(3)?.let { SquircleAppGraphic(it, size = 24.dp, useIosStyleIcons = useIosStyleIcons) }
                            }
                        }
                    } else {
                        Spacer(Modifier.size(58.dp))
                    }
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = category.displayName,
            color = Color.White,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
