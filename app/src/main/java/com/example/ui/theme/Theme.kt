package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme =
  darkColorScheme(
    primary = AureliaBrass,
    onPrimary = TerminalDarkBg,
    secondary = TerminalCyan,
    onSecondary = TerminalDarkBg,
    tertiary = AureliaGold,
    background = TerminalDarkBg,
    onBackground = Color(0xFFECEFF1),
    surface = TerminalSurface,
    onSurface = Color(0xFFECEFF1),
    surfaceVariant = TerminalSubSurface,
    onSurfaceVariant = Color(0xFF8E9EB5),
    error = TerminalRed
  )

private val LightColorScheme = DarkColorScheme // Enforce the terminal look uniformly

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = true, // Force dark terminal theme for elite look
  dynamicColor: Boolean = false, // Disable system dynamic coloring to preserve terminal aesthetic
  content: @Composable () -> Unit,
) {
  val colorScheme = DarkColorScheme

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
