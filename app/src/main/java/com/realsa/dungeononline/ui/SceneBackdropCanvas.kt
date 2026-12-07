package com.realsa.dungeononline.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.ContentScale

@Composable
fun SceneBackdropCanvas(
    theme: String,
    customPhoto: ImageBitmap?,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize()) {
        if (customPhoto != null) {
            Image(
                bitmap = customPhoto,
                contentDescription = "Latar Adegan",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xB8090B10), Color(0x88090B10), Color(0xE6090B10))
                        )
                    )
            )
        } else {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val skyColors = when (theme) {
                    "HARBOR" -> listOf(Color(0xFF0A1420), Color(0xFF132638), Color(0xFF0B0E14))
                    "TOWER" -> listOf(Color(0xFF141024), Color(0xFF231A3D), Color(0xFF0B0E14))
                    "COUNCIL" -> listOf(Color(0xFF221316), Color(0xFF3A1D1B), Color(0xFF0B0E14))
                    else -> listOf(Color(0xFF10131C), Color(0xFF261D17), Color(0xFF0B0E14))
                }
                drawRect(brush = Brush.verticalGradient(skyColors))

                val moonColor = when (theme) {
                    "HARBOR" -> Color(0x3381D4FA)
                    "TOWER" -> Color(0x33CE93D8)
                    "COUNCIL" -> Color(0x33FFAB91)
                    else -> Color(0x33FFD54F)
                }
                drawCircle(color = moonColor, radius = w * 0.24f, center = Offset(w * 0.72f, h * 0.22f))

                val horizon = Path().apply {
                    moveTo(0f, h * 0.62f)
                    lineTo(w * 0.22f, h * 0.48f)
                    lineTo(w * 0.45f, h * 0.56f)
                    lineTo(w * 0.75f, h * 0.44f)
                    lineTo(w, h * 0.55f)
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                }
                drawPath(horizon, color = Color(0xCC0D1017))

                drawRect(color = Color(0xAA0A0C12), topLeft = Offset(w * 0.14f, h * 0.36f), size = Size(w * 0.10f, h * 0.36f))
                drawRect(color = Color(0xAA0A0C12), topLeft = Offset(w * 0.76f, h * 0.34f), size = Size(w * 0.11f, h * 0.38f))
                drawCircle(color = Color(0x44FF8F00), radius = w * 0.18f, center = Offset(w * 0.5f, h * 0.54f))
            }
        }
    }
}
