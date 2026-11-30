package com.example.labqrscanner.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = KitGreen,
    onPrimary = Color.White,
    primaryContainer = KitGreenLight,
    onPrimaryContainer = Color(0xFF002019),
    secondary = KitBlue,
    onSecondary = Color.White,
    secondaryContainer = KitBlueLight,
    onSecondaryContainer = Color(0xFF101C33),
    tertiary = KitOrange,
    onTertiary = Color.White,
    tertiaryContainer = KitOrangeLight,
    onTertiaryContainer = Color(0xFF2B1D00),
    error = KitRed,
    onError = Color.White,
    errorContainer = KitRedLight,
    onErrorContainer = Color(0xFF40000A),
    background = SurfaceLight,
    onBackground = OnSurfaceLight,
    surface = SurfaceLight,
    onSurface = OnSurfaceLight,
    surfaceVariant = SurfaceContainerLight,
    onSurfaceVariant = OnSurfaceVariantLight,
    surfaceContainer = SurfaceContainerLight,
    surfaceContainerHigh = Color(0xFFDDE8E4),
    outline = OutlineLight,
    outlineVariant = Color(0xFFD5E0DC)
)

private val DarkColorScheme = darkColorScheme(
    primary = KitGreenLight,
    onPrimary = Color(0xFF003730),
    primaryContainer = KitGreenDark,
    onPrimaryContainer = Color(0xFFBDF0E6),
    secondary = KitBlueLight,
    onSecondary = Color(0xFF1B2C4D),
    secondaryContainer = Color(0xFF2F4577),
    onSecondaryContainer = Color(0xFFD8E1F5),
    tertiary = KitOrangeLight,
    onTertiary = Color(0xFF452F00),
    tertiaryContainer = Color(0xFF9A6A08),
    onTertiaryContainer = Color(0xFFFFE6B8),
    error = KitRedLight,
    onError = Color(0xFF61100F),
    errorContainer = Color(0xFF8A1C1D),
    onErrorContainer = Color(0xFFFFDAD8),
    background = SurfaceDark,
    onBackground = OnSurfaceDark,
    surface = SurfaceDark,
    onSurface = OnSurfaceDark,
    surfaceVariant = SurfaceContainerDark,
    onSurfaceVariant = OnSurfaceVariantDark,
    surfaceContainer = SurfaceContainerDark,
    surfaceContainerHigh = Color(0xFF263130),
    outline = OutlineDark,
    outlineVariant = Color(0xFF3A4745)
)

@Composable
fun LabQRScannerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = Typography,
        content = content
    )
}
