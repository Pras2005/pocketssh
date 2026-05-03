package com.mad.mobileassist.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFF18211C),
    onPrimary = Color(0xFFF3F5EE),
    primaryContainer = Color(0xFFCAD8C8),
    onPrimaryContainer = Color(0xFF101612),
    secondary = Color(0xFF42534A),
    onSecondary = Color(0xFFF4F6F0),
    secondaryContainer = Color(0xFFD6E4DA),
    onSecondaryContainer = Color(0xFF152019),
    tertiary = Color(0xFF8B6131),
    onTertiary = Color(0xFFFFF7F0),
    tertiaryContainer = Color(0xFFF1D5B5),
    onTertiaryContainer = Color(0xFF34200E),
    background = Color(0xFFECE5DA),
    onBackground = Color(0xFF171C18),
    surface = Color(0xFFF7F2EA),
    onSurface = Color(0xFF171C18),
    surfaceVariant = Color(0xFFE6DED1),
    onSurfaceVariant = Color(0xFF5A625D),
    outline = Color(0xFF9AA59D)
)

@Composable
fun MobileAssistTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        typography = Typography,
        content = content
    )
}
