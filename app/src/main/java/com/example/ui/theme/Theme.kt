package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme =
  darkColorScheme(
    primary = SlateLight,
    onPrimary = Color.Black,
    secondary = AccentGold,
    onSecondary = Color.Black,
    tertiary = SlateGrey,
    background = DarkSurface,
    surface = DarkSurface,
    onBackground = Color(0xFFF8F9FA),
    onSurface = Color(0xFFF8F9FA)
  )

private val LightColorScheme =
  lightColorScheme(
    primary = SlateDark,
    onPrimary = Color.White,
    secondary = AccentGold,
    onSecondary = Color.Black,
    tertiary = SlateLight,
    background = CoolGreyBg,
    surface = Color.White,
    onBackground = Color(0xFF212529),
    onSurface = Color(0xFF212529)
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

  MaterialTheme(
    colorScheme = colorScheme,
    typography = androidx.compose.material3.Typography(),

    content = content
  )
}
