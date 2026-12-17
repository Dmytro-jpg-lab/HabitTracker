package com.example.habittracker.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColors = darkColorScheme(
    primary = DarkAccent,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF0A3D73),
    onPrimaryContainer = Color.White,
    secondary = DarkSecondaryText,
    onSecondary = Color.White,
    background = DarkBackground,
    onBackground = Color.White,
    surface = DarkBackground,
    onSurface = Color.White,
    surfaceVariant = DarkCardHigh,
    onSurfaceVariant = DarkSecondaryText,
    surfaceContainerLowest = DarkBackground,
    surfaceContainerLow = DarkCard,
    surfaceContainer = DarkCard,
    surfaceContainerHigh = DarkCardHigh,
    surfaceContainerHighest = DarkCardHigh,
    outline = DarkSeparator,
    outlineVariant = DarkSeparator,
    error = Color(0xFFFF453A),
    onError = Color.White
)

private val LightColors = lightColorScheme(
    primary = LightAccent,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD6E8FF),
    onPrimaryContainer = Color(0xFF002A5C),
    secondary = LightSecondaryText,
    onSecondary = Color.White,
    background = LightBackground,
    onBackground = Color.Black,
    surface = LightBackground,
    onSurface = Color.Black,
    surfaceVariant = LightCardHigh,
    onSurfaceVariant = LightSecondaryText,
    surfaceContainerLowest = LightCard,
    surfaceContainerLow = LightCard,
    surfaceContainer = LightCard,
    surfaceContainerHigh = LightCardHigh,
    surfaceContainerHighest = LightCardHigh,
    outline = LightSeparator,
    outlineVariant = LightSeparator,
    error = Color(0xFFFF3B30),
    onError = Color.White
)

/** Barvy, které si uživatel může vybrat pro návyk (index se ukládá do JSON). Systémové barvy iOS. */
val HabitColors = listOf(
    Color(0xFF30D158), // zelená
    Color(0xFF0A84FF), // modrá
    Color(0xFF64D2FF), // tyrkysová
    Color(0xFFFF9F0A), // oranžová
    Color(0xFFBF5AF2), // fialová
    Color(0xFFFF375F), // růžová
    Color(0xFFFFD60A), // žlutá
    Color(0xFF5E5CE6)  // indigo
)

fun habitColor(index: Int): Color = HabitColors[index.mod(HabitColors.size)]

/** Motiv aplikace – světlá a tmavá (noční) sada barev. */
@Composable
fun HabitTrackerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = Typography,
        shapes = Shapes,
        content = content
    )
}
