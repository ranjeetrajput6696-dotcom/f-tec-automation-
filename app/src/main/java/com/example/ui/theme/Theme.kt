package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

import androidx.compose.ui.graphics.Color

private val DarkColorScheme =
  darkColorScheme(
    primary = NeonCyan,
    onPrimary = DeepSlate,
    secondary = NeonBlue,
    onSecondary = TextLightPrimary,
    tertiary = NeonEmerald,
    onTertiary = DeepSlate,
    background = DeepSlate,
    onBackground = TextLightPrimary,
    surface = MediumSlate,
    onSurface = TextLightPrimary,
    primaryContainer = MediumSlate,
    onPrimaryContainer = TextLightPrimary,
    secondaryContainer = Color(0xFF1E293B),
    onSecondaryContainer = NeonCyan,
    surfaceVariant = Color(0xFF334155),
    onSurfaceVariant = TextLightSecondary,
    outline = Color(0xFF475569)
  )

private val LightColorScheme =
  lightColorScheme(
    primary = BrandIndigo,
    onPrimary = Color.White,
    secondary = AccentSky,
    onSecondary = Color.White,
    tertiary = AccentTeal,
    onTertiary = Color.White,
    background = BackgroundLight,
    onBackground = TextDarkPrimary,
    surface = SurfaceLight,
    onSurface = TextDarkPrimary,
    primaryContainer = BrandIndigo,
    onPrimaryContainer = Color.White,
    secondaryContainer = Color(0xFFEFF6FF),
    onSecondaryContainer = BrandIndigo,
    surfaceVariant = Color(0xFFF1F5F9),
    onSurfaceVariant = TextDarkSecondary,
    outline = Color(0xFFCBD5E1)
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  dynamicColor: Boolean = false, // Set to false to enforce premium brand colors
  content: @Composable () -> Unit,
) {
  val colorScheme =
    when {
      dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
        val context = LocalContext.current
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
      }

      darkTheme -> DarkColorScheme
      else -> LightColorScheme
    }

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
