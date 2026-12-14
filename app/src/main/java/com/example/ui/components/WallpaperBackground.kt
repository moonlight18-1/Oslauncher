package com.example.ui.components

import android.net.Uri
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImage
import com.example.R
import com.example.model.WallpaperOption

@Composable
fun WallpaperBackground(
    wallpaper: WallpaperOption,
    customWallpaperUri: String?,
    isOverlayDimmed: Boolean,
    brightnessFraction: Float,
    modifier: Modifier = Modifier
) {
    val dimAlpha by animateFloatAsState(
        targetValue = if (isOverlayDimmed) 0.48f else 0.08f,
        animationSpec = tween(250),
        label = "wallpaperDim"
    )
    val brightnessDim = ((1f - brightnessFraction).coerceIn(0f, 0.7f)) * 0.75f

    Box(modifier = modifier.fillMaxSize()) {
        when (wallpaper) {
            WallpaperOption.AURORA -> {
                Image(
                    painter = painterResource(id = R.drawable.img_wallpaper_aurora),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            WallpaperOption.PRISM -> {
                Image(
                    painter = painterResource(id = R.drawable.img_wallpaper_prism),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            WallpaperOption.SUNSET -> {
                Image(
                    painter = painterResource(id = R.drawable.img_wallpaper_sunset),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            WallpaperOption.MIDNIGHT_MESH -> {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF060B19),
                                Color(0xFF0E1D3B),
                                Color(0xFF1A103D),
                                Color(0xFF070913)
                            )
                        )
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0x660A84FF), Color.Transparent),
                            center = Offset(size.width * 0.2f, size.height * 0.25f),
                            radius = size.width * 0.85f
                        ),
                        radius = size.width * 0.85f,
                        center = Offset(size.width * 0.2f, size.height * 0.25f)
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0x55AF52DE), Color.Transparent),
                            center = Offset(size.width * 0.85f, size.height * 0.65f),
                            radius = size.width * 0.9f
                        ),
                        radius = size.width * 0.9f,
                        center = Offset(size.width * 0.85f, size.height * 0.65f)
                    )
                }
            }
            WallpaperOption.CUSTOM_PHOTO -> {
                if (customWallpaperUri != null) {
                    AsyncImage(
                        model = Uri.parse(customWallpaperUri),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Image(
                        painter = painterResource(id = R.drawable.img_wallpaper_aurora),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = (dimAlpha + brightnessDim).coerceIn(0f, 0.85f)))
        )
    }
}
