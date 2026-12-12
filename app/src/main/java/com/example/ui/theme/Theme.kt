package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val QabiltooLightColorScheme = lightColorScheme(
    primary = QabiltooEmerald,
    onPrimary = Color.White,
    primaryContainer = QabiltooEmeraldContainer,
    onPrimaryContainer = QabiltooOnEmeraldContainer,
    secondary = QabiltooGoldDeep,
    onSecondary = Color.White,
    secondaryContainer = QabiltooGoldContainer,
    onSecondaryContainer = QabiltooOnGoldContainer,
    tertiary = QabiltooEmeraldMid,
    onTertiary = Color.White,
    background = QabiltooIvory,
    onBackground = QabiltooInk,
    surface = QabiltooSurfaceHigh,
    onSurface = QabiltooInk,
    surfaceVariant = QabiltooParchment,
    onSurfaceVariant = QabiltooInkMuted,
    outline = QabiltooBorder,
    outlineVariant = Color(0xFFEBE3D5),
    error = QabiltooRoseError,
    onError = Color.White,
    errorContainer = QabiltooRoseContainer,
    onErrorContainer = Color(0xFF410E0B),
)

private val QabiltooDarkColorScheme = darkColorScheme(
    primary = DarkEmeraldPrimary,
    onPrimary = DarkEmeraldOnPrimary,
    primaryContainer = DarkEmeraldContainer,
    onPrimaryContainer = Color(0xFFC5F4E8),
    secondary = DarkGoldSecondary,
    onSecondary = DarkGoldOnSecondary,
    secondaryContainer = Color(0xFF4F3E0A),
    onSecondaryContainer = QabiltooGoldContainer,
    tertiary = Color(0xFF7AD9C2),
    onTertiary = Color(0xFF00382D),
    background = DarkEmeraldBg,
    onBackground = DarkInk,
    surface = DarkEmeraldSurface,
    onSurface = DarkInk,
    surfaceVariant = DarkEmeraldSurfaceHigh,
    onSurfaceVariant = DarkInkMuted,
    outline = DarkBorder,
    outlineVariant = Color(0xFF1F332D),
    error = Color(0xFFF2B8B5),
    onError = Color(0xFF601410),
)

val QabiltooShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun QabiltooTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) QabiltooDarkColorScheme else QabiltooLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = QabiltooTypography,
        shapes = QabiltooShapes,
        content = content,
    )
}
