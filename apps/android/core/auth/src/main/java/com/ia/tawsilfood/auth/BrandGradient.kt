package com.ia.tawsilfood.auth

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

// Brand hero backdrop, echoed from the Web login page's orange radial glow.
// Light mode: warm orange gradient. Dark mode: deep orange fading into the
// warm dark background.
@Composable
fun brandHeroBrush(): Brush {
    val scheme = MaterialTheme.colorScheme
    return if (scheme.background.luminance() < 0.5f) {
        Brush.verticalGradient(
            listOf(scheme.primaryContainer, scheme.background),
        )
    } else {
        Brush.linearGradient(
            listOf(
                Color(0xFFED6B32),
                scheme.primary,
                Color(0xFFC85425),
            ),
        )
    }
}

@Composable
fun brandHeroContentColor(): Color =
    if (MaterialTheme.colorScheme.background.luminance() < 0.5f) {
        MaterialTheme.colorScheme.onBackground
    } else {
        Color.White
    }
