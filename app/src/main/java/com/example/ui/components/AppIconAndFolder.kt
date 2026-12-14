package com.example.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.HomeSlotItem
import com.example.model.InstalledApp
import com.example.ui.theme.IosBlue
import com.example.ui.theme.IosRed

@Composable
fun rememberJiggleAngle(enabled: Boolean, phaseOffset: Int): Float {
    if (!enabled) return 0f
    val transition = rememberInfiniteTransition(label = "jiggle")
    val start = if (phaseOffset % 2 == 0) -1.9f else 1.9f
    val angle by transition.animateFloat(
        initialValue = start,
        targetValue = -start,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 135 + (phaseOffset % 3) * 14),
            repeatMode = RepeatMode.Reverse
        ),
        label = "jiggleAngle"
    )
    return angle
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun IosAppIconTile(
    app: InstalledApp,
    showLabel: Boolean,
    useIosStyleIcons: Boolean = true,
    isJiggleMode: Boolean,
    phaseSeed: Int,
    onTap: () -> Unit,
    onLongPress: () -> Unit,
    onRemove: (() -> Unit)? = null,
    onMoveLeft: (() -> Unit)? = null,
    onMoveRight: (() -> Unit)? = null,
    iconSize: Dp = 60.dp,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.88f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 500f),
        label = "iconPressScale"
    )
    val jiggleAngle = rememberJiggleAngle(isJiggleMode, phaseSeed)

    Column(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                rotationZ = jiggleAngle
            }
            .combinedClickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = { if (!isJiggleMode) onTap() },
                onLongClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onLongPress()
                }
            )
            .padding(vertical = 4.dp)
            .testTag("app_tile_${app.packageName}"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(contentAlignment = Alignment.TopStart) {
            SquircleAppGraphic(app = app, size = iconSize, useIosStyleIcons = useIosStyleIcons)

            if (isJiggleMode && onRemove != null) {
                Box(
                    modifier = Modifier
                        .offset(x = (-6).dp, y = (-6).dp)
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(Color(0xD9E5E5EA))
                        .border(0.6.dp, Color(0x88FFFFFF), CircleShape)
                        .clickable(onClick = onRemove)
                        .testTag("remove_item_${app.packageName}"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Remove,
                        contentDescription = "Remove ${app.label}",
                        tint = Color.Black,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }

        if (isJiggleMode && (onMoveLeft != null || onMoveRight != null)) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(top = 3.dp)
            ) {
                if (onMoveLeft != null) {
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(Color(0x66000000))
                            .clickable(onClick = onMoveLeft),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = "Move Left",
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
                if (onMoveRight != null) {
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(Color(0x66000000))
                            .clickable(onClick = onMoveRight),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "Move Right",
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        } else if (showLabel) {
            Spacer(Modifier.height(5.dp))
            Text(
                text = app.label,
                color = Color.White,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 2.dp)
            )
        }
    }
}

@Composable
fun SquircleAppGraphic(
    app: InstalledApp,
    size: Dp = 60.dp,
    useIosStyleIcons: Boolean = true,
    modifier: Modifier = Modifier
) {
    val cornerRadius = size * 0.24f
    val shape = RoundedCornerShape(cornerRadius)
    val iosPreset = remember(app.packageName, app.label, useIosStyleIcons) {
        if (useIosStyleIcons) resolveIosIconPreset(app) else null
    }
    Box(
        modifier = modifier
            .size(size)
            .shadow(elevation = 6.dp, shape = shape, ambientColor = Color(0x55000000), spotColor = Color(0x55000000))
            .clip(shape)
            .background(Color(0xFFF4F4F6))
            .border(0.6.dp, Color(0x44FFFFFF), shape),
        contentAlignment = Alignment.Center
    ) {
        if (iosPreset != null) {
            IosPresetIconArtwork(preset = iosPreset, size = size)
        } else if (app.icon != null) {
            Image(
                bitmap = app.icon,
                contentDescription = app.label,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(3.dp)
                    .clip(RoundedCornerShape(cornerRadius - 2.dp))
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.linearGradient(listOf(IosBlue, Color(0xFF5856D6)))),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = app.label.take(1).uppercase(),
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = (size.value * 0.42f).sp
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun IosFolderTile(
    folder: HomeSlotItem.FolderItem,
    appsMap: Map<String, InstalledApp>,
    showLabel: Boolean,
    useIosStyleIcons: Boolean = true,
    isJiggleMode: Boolean,
    phaseSeed: Int,
    onTap: () -> Unit,
    onLongPress: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val jiggleAngle = rememberJiggleAngle(isJiggleMode, phaseSeed)
    val previewApps = folder.packageNames.mapNotNull { appsMap[it] }.take(9)

    Column(
        modifier = modifier
            .graphicsLayer { rotationZ = jiggleAngle }
            .combinedClickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = { if (!isJiggleMode) onTap() },
                onLongClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onLongPress()
                }
            )
            .padding(vertical = 4.dp)
            .testTag("folder_tile_${folder.id}"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(contentAlignment = Alignment.TopStart) {
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .background(Color(0x52FFFFFF))
                    .border(0.8.dp, Color(0x66FFFFFF), RoundedCornerShape(15.dp))
                    .padding(6.dp)
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    for (row in 0 until 3) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            for (col in 0 until 3) {
                                val app = previewApps.getOrNull(row * 3 + col)
                                if (app != null) {
                                    SquircleAppGraphic(app = app, size = 14.dp, useIosStyleIcons = useIosStyleIcons)
                                } else {
                                    Spacer(Modifier.size(14.dp))
                                }
                            }
                        }
                    }
                }
            }

            if (isJiggleMode) {
                Box(
                    modifier = Modifier
                        .offset(x = (-6).dp, y = (-6).dp)
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(Color(0xD9E5E5EA))
                        .clickable(onClick = onRemove),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Remove,
                        contentDescription = "Remove Folder",
                        tint = Color.Black,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }

        if (showLabel) {
            Spacer(Modifier.height(5.dp))
            Text(
                text = folder.name,
                color = Color.White,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun ExpandedFolderOverlay(
    folder: HomeSlotItem.FolderItem,
    appsMap: Map<String, InstalledApp>,
    useIosStyleIcons: Boolean = true,
    onRename: (String) -> Unit,
    onLaunchApp: (InstalledApp) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    var folderName by remember(folder.id, folder.name) { mutableStateOf(folder.name) }
    val folderApps = folder.packageNames.mapNotNull { appsMap[it] }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0x77000000))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {
                    onRename(folderName)
                    onDismiss()
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.86f)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                ),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            BasicTextField(
                value = folderName,
                onValueChange = {
                    folderName = it
                    onRename(it)
                },
                singleLine = true,
                textStyle = TextStyle(
                    color = Color.White,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center
                ),
                cursorBrush = SolidColor(Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 22.dp)
                    .testTag("folder_title_input")
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(340.dp)
                    .clip(RoundedCornerShape(34.dp))
                    .background(Color(0x66FFFFFF))
                    .border(1.dp, Color(0x88FFFFFF), RoundedCornerShape(34.dp))
                    .padding(20.dp)
            ) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(folderApps, key = { it.packageName }) { app ->
                        IosAppIconTile(
                            app = app,
                            showLabel = true,
                            useIosStyleIcons = useIosStyleIcons,
                            isJiggleMode = false,
                            phaseSeed = 0,
                            onTap = { onLaunchApp(app) },
                            onLongPress = {}
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AppContextMenuOverlay(
    app: InstalledApp,
    isInDock: Boolean,
    useIosStyleIcons: Boolean = true,
    onDismiss: () -> Unit,
    onEditHomeScreen: () -> Unit,
    onToggleDock: () -> Unit,
    onAppInfo: () -> Unit,
    onUninstall: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0x80000000))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .width(260.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            SquircleAppGraphic(app = app, size = 68.dp, useIosStyleIcons = useIosStyleIcons)
            Text(
                text = app.label,
                color = Color.White,
                style = MaterialTheme.typography.titleLarge
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xEE2C2C2E))
                    .border(0.6.dp, Color(0x33FFFFFF), RoundedCornerShape(16.dp))
            ) {
                ContextMenuRow(
                    label = "Edit Home Screen",
                    icon = Icons.Default.Edit,
                    tint = Color.White,
                    onClick = onEditHomeScreen
                )
                HorizontalDivider(color = Color(0x22FFFFFF), thickness = 0.6.dp)
                ContextMenuRow(
                    label = if (isInDock) "Remove from Dock" else "Pin to Dock",
                    icon = Icons.Default.PushPin,
                    tint = Color.White,
                    onClick = onToggleDock
                )
                HorizontalDivider(color = Color(0x22FFFFFF), thickness = 0.6.dp)
                ContextMenuRow(
                    label = "App Info",
                    icon = Icons.Default.Info,
                    tint = Color.White,
                    onClick = onAppInfo
                )
                if (!app.isSystemApp) {
                    HorizontalDivider(color = Color(0x22FFFFFF), thickness = 0.6.dp)
                    ContextMenuRow(
                        label = "Uninstall App",
                        icon = Icons.Default.DeleteOutline,
                        tint = IosRed,
                        onClick = onUninstall
                    )
                }
            }
        }
    }
}

@Composable
private fun ContextMenuRow(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = tint,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium
        )
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(19.dp)
        )
    }
}
