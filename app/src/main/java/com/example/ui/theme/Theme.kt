package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DiaryColorScheme = lightColorScheme(
    primary = InkDark,
    onPrimary = PaperBackground,
    primaryContainer = PaperAged,
    onPrimaryContainer = InkDark,
    secondary = GoldFoil,
    onSecondary = Color.White,
    tertiary = RibbonCrimson,
    background = PaperBackground,
    onBackground = InkDark,
    surface = PaperBackground,
    onSurface = InkDark,
    surfaceVariant = PaperAged,
    onSurfaceVariant = InkMuted,
    outline = PaperLine
)

private val DiaryDarkColorScheme = darkColorScheme(
    primary = PaperBackground,
    onPrimary = InkDark,
    primaryContainer = LeatherDarkBrown,
    onPrimaryContainer = GoldFoil,
    secondary = GoldFoil,
    onSecondary = InkDark,
    tertiary = RibbonCrimson,
    background = LeatherDarkBrown,
    onBackground = PaperBackground,
    surface = LeatherDarkBrown,
    onSurface = PaperBackground,
    surfaceVariant = Color(0xFF22160C),
    onSurfaceVariant = PaperAged,
    outline = GoldFoil.copy(alpha = 0.3f)
)

@Composable
fun DiaryTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DiaryDarkColorScheme else DiaryColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    DiaryTheme(darkTheme = darkTheme, content = content)
}
