package com.ia.tawsilfood.delivery.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// Brand accents transcribed from the Web identity (apps/web/src/App.css).
// Web button orange: #e85f29, brand mark: #ed6b32, eyebrow text: #c85425,
// page background: #f7f8fa, headings: #17212b, muted text: #69737f,
// borders: #e8e9ed.

// Light scheme — mirrors the Web light palette.
val LightPrimary = Color(0xFFE85F29)
val LightOnPrimary = Color(0xFFFFFFFF)
val LightPrimaryContainer = Color(0xFFFFD9C6)
val LightOnPrimaryContainer = Color(0xFF4A1602)
val LightSecondary = Color(0xFF75574A)
val LightOnSecondary = Color(0xFFFFFFFF)
val LightSecondaryContainer = Color(0xFFFFDBC8)
val LightOnSecondaryContainer = Color(0xFF2B160B)
val LightTertiary = Color(0xFF6E5B10)
val LightOnTertiary = Color(0xFFFFFFFF)
val LightTertiaryContainer = Color(0xFFF6E188)
val LightOnTertiaryContainer = Color(0xFF231B00)
val LightError = Color(0xFFBA1A1A)
val LightOnError = Color(0xFFFFFFFF)
val LightErrorContainer = Color(0xFFFFDAD6)
val LightOnErrorContainer = Color(0xFF410002)
val LightBackground = Color(0xFFF7F8FA)
val LightOnBackground = Color(0xFF1A242E)
val LightSurface = Color(0xFFFFFFFF)
val LightOnSurface = Color(0xFF1A242E)
val LightSurfaceVariant = Color(0xFFEFF0F3)
val LightOnSurfaceVariant = Color(0xFF69737F)
val LightOutline = Color(0xFF8A929B)
val LightOutlineVariant = Color(0xFFE8E9ED)
val LightInverseSurface = Color(0xFF2E363E)
val LightInverseOnSurface = Color(0xFFF0F1F4)
val LightInversePrimary = Color(0xFFFFB68C)
val LightSurfaceDim = Color(0xFFDBDDE0)
val LightSurfaceBright = Color(0xFFFFFFFF)
val LightSurfaceContainerLowest = Color(0xFFFFFFFF)
val LightSurfaceContainerLow = Color(0xFFF9FAFB)
val LightSurfaceContainer = Color(0xFFF1F2F5)
val LightSurfaceContainerHigh = Color(0xFFEBEDEF)
val LightSurfaceContainerHighest = Color(0xFFE5E7EA)

// Dark scheme — warm dark neutrals so the orange stays the accent.
val DarkPrimary = Color(0xFFFFB68C)
val DarkOnPrimary = Color(0xFF552000)
val DarkPrimaryContainer = Color(0xFF7A2F00)
val DarkOnPrimaryContainer = Color(0xFFFFD9C6)
val DarkSecondary = Color(0xFFE4BFAF)
val DarkOnSecondary = Color(0xFF442B1F)
val DarkSecondaryContainer = Color(0xFF5C4134)
val DarkOnSecondaryContainer = Color(0xFFFFDBC8)
val DarkTertiary = Color(0xFFD9C56C)
val DarkOnTertiary = Color(0xFF3B2F00)
val DarkTertiaryContainer = Color(0xFF554700)
val DarkOnTertiaryContainer = Color(0xFFF6E188)
val DarkError = Color(0xFFFFB4AB)
val DarkOnError = Color(0xFF690005)
val DarkErrorContainer = Color(0xFF93000A)
val DarkOnErrorContainer = Color(0xFFFFDAD6)
val DarkBackground = Color(0xFF171310)
val DarkOnBackground = Color(0xFFF2E3DB)
val DarkSurface = Color(0xFF1E1815)
val DarkOnSurface = Color(0xFFF2E3DB)
val DarkSurfaceVariant = Color(0xFF33291F)
val DarkOnSurfaceVariant = Color(0xFFD3C2B8)
val DarkOutline = Color(0xFF9C8B80)
val DarkOutlineVariant = Color(0xFF463C35)
val DarkInverseSurface = Color(0xFFF2E3DB)
val DarkInverseOnSurface = Color(0xFF33291F)
val DarkInversePrimary = Color(0xFFE85F29)
val DarkSurfaceDim = Color(0xFF171310)
val DarkSurfaceBright = Color(0xFF3E3733)
val DarkSurfaceContainerLowest = Color(0xFF120F0D)
val DarkSurfaceContainerLow = Color(0xFF1E1815)
val DarkSurfaceContainer = Color(0xFF221C19)
val DarkSurfaceContainerHigh = Color(0xFF2D2622)
val DarkSurfaceContainerHighest = Color(0xFF38302C)

val TawsilLightColors = lightColorScheme(
    primary = LightPrimary,
    onPrimary = LightOnPrimary,
    primaryContainer = LightPrimaryContainer,
    onPrimaryContainer = LightOnPrimaryContainer,
    secondary = LightSecondary,
    onSecondary = LightOnSecondary,
    secondaryContainer = LightSecondaryContainer,
    onSecondaryContainer = LightOnSecondaryContainer,
    tertiary = LightTertiary,
    onTertiary = LightOnTertiary,
    tertiaryContainer = LightTertiaryContainer,
    onTertiaryContainer = LightOnTertiaryContainer,
    error = LightError,
    onError = LightOnError,
    errorContainer = LightErrorContainer,
    onErrorContainer = LightOnErrorContainer,
    background = LightBackground,
    onBackground = LightOnBackground,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
    inverseSurface = LightInverseSurface,
    inverseOnSurface = LightInverseOnSurface,
    inversePrimary = LightInversePrimary,
    surfaceDim = LightSurfaceDim,
    surfaceBright = LightSurfaceBright,
    surfaceContainerLowest = LightSurfaceContainerLowest,
    surfaceContainerLow = LightSurfaceContainerLow,
    surfaceContainer = LightSurfaceContainer,
    surfaceContainerHigh = LightSurfaceContainerHigh,
    surfaceContainerHighest = LightSurfaceContainerHighest,
)

val TawsilDarkColors = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    secondary = DarkSecondary,
    onSecondary = DarkOnSecondary,
    secondaryContainer = DarkSecondaryContainer,
    onSecondaryContainer = DarkOnSecondaryContainer,
    tertiary = DarkTertiary,
    onTertiary = DarkOnTertiary,
    tertiaryContainer = DarkTertiaryContainer,
    onTertiaryContainer = DarkOnTertiaryContainer,
    error = DarkError,
    onError = DarkOnError,
    errorContainer = DarkErrorContainer,
    onErrorContainer = DarkOnErrorContainer,
    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    inverseSurface = DarkInverseSurface,
    inverseOnSurface = DarkInverseOnSurface,
    inversePrimary = DarkInversePrimary,
    surfaceDim = DarkSurfaceDim,
    surfaceBright = DarkSurfaceBright,
    surfaceContainerLowest = DarkSurfaceContainerLowest,
    surfaceContainerLow = DarkSurfaceContainerLow,
    surfaceContainer = DarkSurfaceContainer,
    surfaceContainerHigh = DarkSurfaceContainerHigh,
    surfaceContainerHighest = DarkSurfaceContainerHighest,
)
