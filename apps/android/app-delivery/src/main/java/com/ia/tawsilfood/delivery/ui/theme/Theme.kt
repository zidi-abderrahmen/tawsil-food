package com.ia.tawsilfood.delivery.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

// Corner radii transcribed from the Web: 9px inputs/buttons, 11px brand mark,
// 20px cards.
private val TawsilShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(9.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

// Brand theme. Dynamic (wallpaper-based) color is intentionally disabled so
// the TawsilFood identity stays consistent on every device, in light and dark.
@Composable
fun TawsilFoodTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) TawsilDarkColors else TawsilLightColors
    MaterialTheme(
        colorScheme = colorScheme,
        typography = TawsilTypography,
        shapes = TawsilShapes,
        content = content,
    )
}
