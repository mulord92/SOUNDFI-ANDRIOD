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

private val DarkColorScheme = darkColorScheme(
    primary = NobleGold,
    primaryContainer = GoldContainer,
    secondary = EmeraldGlow,
    secondaryContainer = EmeraldContainer,
    background = MidnightBackground,
    surface = MidnightBackground,
    surfaceVariant = SurfaceNormal,
    onPrimary = MidnightBackground,
    onSecondary = MidnightBackground,
    onBackground = ContentNormal,
    onSurface = ContentNormal,
    onSurfaceVariant = ContentVariant,
    outline = Outline,
    outlineVariant = OutlineVariant,
    error = ErrorColor
)

@Composable
fun MyApplicationTheme(
  content: @Composable () -> Unit,
) {
  MaterialTheme(
    colorScheme = DarkColorScheme,
    typography = Typography,
    content = content
  )
}
