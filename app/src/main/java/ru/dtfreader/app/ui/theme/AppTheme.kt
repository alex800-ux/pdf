package ru.dtfreader.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import ru.dtfreader.app.data.AppSettings
import ru.dtfreader.app.data.ThemeMode

private val LightColors = lightColorScheme(
    primary = Color(0xFFFF7A1A),
    background = Color(0xFFFFFBF5),
    surface = Color.White
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFFF9E50),
    background = Color(0xFF121212),
    surface = Color(0xFF1E1E1E)
)

private val AmoledColors = darkColorScheme(
    primary = Color(0xFFFF9E50),
    background = Color.Black,
    surface = Color(0xFF0A0A0A)
)

private fun scaledTypography(scale: Float): Typography {
    val base = Typography()
    fun scale(size: androidx.compose.ui.text.TextStyle) =
        size.copy(fontSize = size.fontSize * scale)
    return Typography(
        headlineSmall = scale(base.headlineSmall),
        titleLarge = scale(base.titleLarge),
        titleMedium = scale(base.titleMedium),
        bodyLarge = scale(base.bodyLarge),
        bodyMedium = scale(base.bodyMedium),
        labelLarge = scale(base.labelLarge)
    )
}

@Composable
fun DtfTheme(settings: AppSettings, content: @Composable () -> Unit) {
    val base = when (settings.themeMode) {
        ThemeMode.SYSTEM -> if (isSystemInDarkTheme()) DarkColors else LightColors
        ThemeMode.LIGHT -> LightColors
        ThemeMode.DARK -> DarkColors
        ThemeMode.AMOLED -> AmoledColors
    }
    MaterialTheme(
        colorScheme = base.copy(primary = Color(settings.accent.value)),
        typography = scaledTypography(settings.fontScale),
        content = content
    )
}
