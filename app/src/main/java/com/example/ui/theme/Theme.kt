package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val RomanticLightColorScheme = lightColorScheme(
    primary = RomanticRed,
    secondary = RomanticPink,
    tertiary = HeartPink,
    background = LightPinkBg,
    surface = Color.White,
    onPrimary = Color.White,
    onSecondary = Color.Black,
    onBackground = DeepRed,
    onSurface = DeepRed
)

private val RomanticDarkColorScheme = darkColorScheme(
    primary = RomanticPink,
    secondary = RomanticRed,
    tertiary = HeartPink,
    background = DarkPinkBg,
    surface = DarkSurface,
    onPrimary = Color.Black,
    onSecondary = Color.White,
    onBackground = Color(0xFFFFEBEE),
    onSurface = Color(0xFFFFEBEE)
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Force our custom romantic scheme
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) RomanticDarkColorScheme else RomanticLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
