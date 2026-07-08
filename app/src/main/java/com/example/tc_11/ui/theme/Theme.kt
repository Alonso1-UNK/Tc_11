package com.example.tc_11.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = ClinicTealDark,
    secondary = ClinicBlueDark,
    tertiary = ClinicCoralDark,
    background = ClinicInk,
    surface = Color(0xFF203A42),
    onPrimary = Color(0xFF073B35),
    onSecondary = Color(0xFF082B55),
    onTertiary = Color(0xFF5C160F),
    onBackground = Color.White,
    onSurface = Color.White
)

private val LightColorScheme = lightColorScheme(
    primary = ClinicTeal,
    secondary = ClinicBlue,
    tertiary = ClinicCoral,
    background = ClinicCanvas,
    surface = Color.White,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = ClinicInk,
    onSurface = ClinicInk
)

@Composable
fun Tc_11Theme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
