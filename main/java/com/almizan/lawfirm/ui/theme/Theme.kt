package com.almizan.lawfirm.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection

val NavyPrimary = Color(0xFF1A237E)
val GoldAccent = Color(0xFFC5A059)
val LightBg = Color(0xFFF8F9FA)
val DarkBg = Color(0xFF0B1120)

private val LightColors = lightColorScheme(
    primary = NavyPrimary,
    secondary = GoldAccent,
    background = LightBg,
    surface = Color.White,
    onPrimary = Color.White,
    onBackground = Color(0xFF111827)
)

private val DarkColors = darkColorScheme(
    primary = GoldAccent,
    secondary = NavyPrimary,
    background = DarkBg,
    surface = Color(0xFF111827),
    onPrimary = Color(0xFF0B1120),
    onBackground = Color(0xFFF1F5F9)
)

@Composable
fun AlMizanTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColors else LightColors,
            content = content
        )
    }
}
