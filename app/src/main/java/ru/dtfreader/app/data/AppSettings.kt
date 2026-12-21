package ru.dtfreader.app.data

import android.content.Context
import androidx.compose.runtime.mutableStateOf

enum class ThemeMode(val label: String) {
    SYSTEM("Системная"),
    LIGHT("Светлая"),
    DARK("Тёмная"),
    AMOLED("AMOLED")
}

enum class Accent(val label: String, val value: Long) {
    ORANGE("Оранжевый", 0xFFFF7A1A),
    BLUE("Синий", 0xFF2F6FED),
    GREEN("Зелёный", 0xFF1E9E6A),
    PURPLE("Фиолетовый", 0xFF8E5CF0),
    PINK("Розовый", 0xFFE05299)
}

class AppSettings(context: Context) {
    private val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)

    private val _themeMode = mutableStateOf(
        ThemeMode.valueOf(prefs.getString("theme_mode", ThemeMode.SYSTEM.name)!!)
    )
    var themeMode: ThemeMode
        get() = _themeMode.value
        set(value) {
            _themeMode.value = value
            prefs.edit().putString("theme_mode", value.name).apply()
        }

    private val _accent = mutableStateOf(
        Accent.valueOf(prefs.getString("accent", Accent.ORANGE.name)!!)
    )
    var accent: Accent
        get() = _accent.value
        set(value) {
            _accent.value = value
            prefs.edit().putString("accent", value.name).apply()
        }

    private val _fontScale = mutableStateOf(prefs.getFloat("font_scale", 1f))
    var fontScale: Float
        get() = _fontScale.value
        set(value) {
            _fontScale.value = value
            prefs.edit().putFloat("font_scale", value).apply()
        }

    private val _isLoggedIn = mutableStateOf(prefs.getBoolean("logged_in", false))
    var isLoggedIn: Boolean
        get() = _isLoggedIn.value
        set(value) {
            _isLoggedIn.value = value
            prefs.edit().putBoolean("logged_in", value).apply()
        }
}
