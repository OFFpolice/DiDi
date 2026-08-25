package com.offpolice.didi.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Sophisticated Dark Color Scheme
val SophisticatedDarkColorScheme = darkColorScheme(
    primary = SophisticatedPrimary,
    onPrimary = SophisticatedOnPrimary,
    primaryContainer = SophisticatedPrimaryContainer,
    onPrimaryContainer = SophisticatedOnPrimaryContainer,
    secondary = SophisticatedSecondary,
    onSecondary = SophisticatedOnSecondary,
    tertiary = SophisticatedTertiary,
    background = SophisticatedBackground,
    onBackground = SophisticatedText,
    surface = SophisticatedSurface,
    onSurface = SophisticatedText,
    surfaceVariant = SophisticatedSurfaceVariant,
    onSurfaceVariant = SophisticatedTextMuted,
    outline = SophisticatedOutline,
    outlineVariant = SophisticatedSurfaceHigh
)

// Incognito Sophisticated Color Scheme
val SophisticatedIncognitoColorScheme = darkColorScheme(
    primary = SophisticatedIncognitoAccent,
    onPrimary = SophisticatedIncognitoOnAccent,
    primaryContainer = SophisticatedIncognitoContainer,
    onPrimaryContainer = SophisticatedIncognitoAccent,
    secondary = SophisticatedSecondary,
    background = SophisticatedBackground,
    onBackground = SophisticatedText,
    surface = SophisticatedSurface,
    onSurface = SophisticatedText,
    surfaceVariant = SophisticatedSurfaceVariant,
    onSurfaceVariant = SophisticatedTextMuted,
    outline = SophisticatedOutline,
    outlineVariant = SophisticatedIncognitoContainer
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true,
    isIncognito: Boolean = false,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme: ColorScheme = if (isIncognito) {
        SophisticatedIncognitoColorScheme
    } else {
        SophisticatedDarkColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
