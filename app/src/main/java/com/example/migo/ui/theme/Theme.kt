package com.example.migo.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val DarkColorScheme = darkColorScheme(
    primary          = MigoAccentDark,
    onPrimary        = Color(0xFF2B0E00),
    primaryContainer = Color(0xFF5A2410),
    onPrimaryContainer = Color(0xFFFFDCCB),
    secondary        = Color(0xFF3DDCB4),
    onSecondary      = Color(0xFF00382B),
    secondaryContainer = Color(0xFF0B4A3C),
    onSecondaryContainer = ClayMintSoft,
    tertiary         = Color(0xFF7FB6FF),
    onTertiary       = Color(0xFF00315F),
    tertiaryContainer = Color(0xFF1C3D66),
    onTertiaryContainer = ClaySkySoft,
    background       = ClayNight,
    onBackground     = ClayNightInk,
    surface          = ClayNightSurface,
    onSurface        = ClayNightInk,
    surfaceVariant   = ClayNightAlt,
    onSurfaceVariant = ClayNightMuted,
    surfaceTint      = Color.Transparent,
    outline          = ClayNightLine,
    outlineVariant   = ClayNightLine,
    error            = Color(0xFFFF8A80),
    onError          = Color(0xFF4A0905),
    errorContainer   = Color(0xFF5C1712),
    onErrorContainer = ClayRedSoft,
    scrim            = Color.Black.copy(alpha = 0.5f)
)

private val LightColorScheme = lightColorScheme(
    primary          = ClayOrange,
    onPrimary        = Color.White,
    primaryContainer = ClayOrangeSoft,
    onPrimaryContainer = Color(0xFF6B2200),
    secondary        = ClayMint,
    onSecondary      = Color.White,
    secondaryContainer = ClayMintSoft,
    onSecondaryContainer = Color(0xFF00382B),
    tertiary         = ClaySky,
    onTertiary       = Color.White,
    tertiaryContainer = ClaySkySoft,
    onTertiaryContainer = Color(0xFF0B2F5E),
    background       = ClayCream,
    onBackground     = ClayInk,
    surface          = ClayPaper,
    onSurface        = ClayInk,
    surfaceVariant   = ClayCreamDeep,
    onSurfaceVariant = ClayMuted,
    surfaceTint      = Color.Transparent,
    outline          = ClayLine,
    outlineVariant   = ClayLine,
    error            = ClayRed,
    onError          = Color.White,
    errorContainer   = ClayRedSoft,
    onErrorContainer = Color(0xFF6B120B),
    scrim            = Color.Black.copy(alpha = 0.3f)
)

private val MigoShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small      = RoundedCornerShape(14.dp),
    medium     = RoundedCornerShape(20.dp),
    large      = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(34.dp)
)

@Composable
fun MigoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography  = MigoTypography,
        shapes      = MigoShapes,
        content     = content
    )
}
