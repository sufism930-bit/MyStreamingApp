package com.myapp.streamingapp

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

private val SmflixOled = Color(0xFF050507)

@Composable
fun SmflixAmbientBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val accent = SmflixThemeState.accent
    val motion = rememberInfiniteTransition(label = "ambient-mesh")
    val burgundyX by motion.animateFloat(
        initialValue = 0.08f, targetValue = 0.34f,
        animationSpec = infiniteRepeatable(tween(18000), RepeatMode.Reverse), label = "burgundy-x"
    )
    val blushY by motion.animateFloat(
        initialValue = 0.12f, targetValue = 0.48f,
        animationSpec = infiniteRepeatable(tween(22000), RepeatMode.Reverse), label = "blush-y"
    )
    val indigoX by motion.animateFloat(
        initialValue = 0.92f, targetValue = 0.62f,
        animationSpec = infiniteRepeatable(tween(26000), RepeatMode.Reverse), label = "indigo-x"
    )
    val cyanY by motion.animateFloat(
        initialValue = 0.88f, targetValue = 0.56f,
        animationSpec = infiniteRepeatable(tween(24000), RepeatMode.Reverse), label = "cyan-y"
    )

    Box(modifier = modifier.background(SmflixOled)) {
        Canvas(Modifier.fillMaxSize()) {
            val radius = size.maxDimension * 0.52f
            drawCircle(
                Brush.radialGradient(listOf(Color(0xFF7C1D34).copy(alpha = 0.25f), Color.Transparent), center = Offset(size.width * burgundyX, size.height * 0.18f), radius = radius),
                radius = radius, center = Offset(size.width * burgundyX, size.height * 0.18f)
            )
            drawCircle(
                Brush.radialGradient(listOf(Color(0xFFF2A7B8).copy(alpha = 0.12f), Color.Transparent), center = Offset(size.width * 0.78f, size.height * blushY), radius = radius * 0.78f),
                radius = radius * 0.78f, center = Offset(size.width * 0.78f, size.height * blushY)
            )
            drawCircle(
                Brush.radialGradient(listOf(Color(0xFF3730A3).copy(alpha = 0.18f), Color.Transparent), center = Offset(size.width * indigoX, size.height * 0.72f), radius = radius),
                radius = radius, center = Offset(size.width * indigoX, size.height * 0.72f)
            )
            drawCircle(
                Brush.radialGradient(listOf(Color(0xFF0891B2).copy(alpha = 0.12f), Color.Transparent), center = Offset(size.width * 0.18f, size.height * cyanY), radius = radius * 0.72f),
                radius = radius * 0.72f, center = Offset(size.width * 0.18f, size.height * cyanY)
            )
            drawCircle(
                Brush.radialGradient(
                    listOf(accent.copy(alpha = 0.10f), accent.copy(alpha = 0.025f), Color.Transparent),
                    center = Offset(size.width * 0.52f, size.height * 0.48f),
                    radius = radius * 0.92f
                ),
                radius = radius * 0.92f,
                center = Offset(size.width * 0.52f, size.height * 0.48f)
            )
        }
        content()
    }
}

