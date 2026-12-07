package com.hilgers.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    // Portal green anchors actions and selected states.
    primary = Color(0xFF2D620E),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFBCF28B),
    onPrimaryContainer = Color(0xFF102800),
    inversePrimary = Color(0xFF91EB53),
    // Rick's hair supplies the blue-gray accent.
    secondary = Color(0xFF456075),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD0E7F7),
    onSecondaryContainer = Color(0xFF162E40),
    // Morty clothing color supply the navy accent.
    tertiary = Color(0xFF344976),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFDCE4FF),
    onTertiaryContainer = Color(0xFF16264B),
    background = Color(0xFFF7FAFC),
    onBackground = Color(0xFF18232E),
    surface = Color(0xFFF7FAFC),
    onSurface = Color(0xFF18232E),
    surfaceVariant = Color(0xFFDFE8EF),
    onSurfaceVariant = Color(0xFF3B4B5A),
    surfaceTint = Color(0xFF2D620E),
    inverseSurface = Color(0xFF273748),
    inverseOnSurface = Color(0xFFEEF5FA),
    outline = Color(0xFF6A7B8C),
    outlineVariant = Color(0xFFBECBD8),
    surfaceDim = Color(0xFFD6E0E9),
    surfaceBright = Color(0xFFF7FAFC),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFEDF3F7),
    surfaceContainer = Color(0xFFE6EEF5),
    surfaceContainerHigh = Color(0xFFDFE8F0),
    surfaceContainerHighest = Color(0xFFD8E3ED),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF91EB53),
    onPrimary = Color(0xFF142900),
    primaryContainer = Color(0xFF244915),
    onPrimaryContainer = Color(0xFFBCF28B),
    inversePrimary = Color(0xFF2D620E),
    secondary = Color(0xFFA8CBDF),
    onSecondary = Color(0xFF123044),
    secondaryContainer = Color(0xFF284557),
    onSecondaryContainer = Color(0xFFD0E7F7),
    tertiary = Color(0xFFB4C7FF),
    onTertiary = Color(0xFF16264B),
    tertiaryContainer = Color(0xFF293C64),
    onTertiaryContainer = Color(0xFFDCE4FF),
    background = Color(0xFF101925),
    onBackground = Color(0xFFE5EEF7),
    surface = Color(0xFF101925),
    onSurface = Color(0xFFE5EEF7),
    surfaceVariant = Color(0xFF2C3B4B),
    onSurfaceVariant = Color(0xFFC0D0E0),
    surfaceTint = Color(0xFF91EB53),
    inverseSurface = Color(0xFFE5EEF7),
    inverseOnSurface = Color(0xFF273748),
    outline = Color(0xFF899DB1),
    outlineVariant = Color(0xFF405265),
    surfaceDim = Color(0xFF101925),
    surfaceBright = Color(0xFF334556),
    surfaceContainerLowest = Color(0xFF0B121C),
    surfaceContainerLow = Color(0xFF162230),
    surfaceContainer = Color(0xFF1C2A3A),
    surfaceContainerHigh = Color(0xFF233244),
    surfaceContainerHighest = Color(0xFF2B3C4F),
)

@Composable
fun AppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content,
    )
}
