package com.example.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class PreferencesRepository(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _themeMode = MutableStateFlow(
        ThemeMode.fromKey(prefs.getString(KEY_THEME, ThemeMode.DARK.key))
    )
    val themeMode: StateFlow<ThemeMode> = _themeMode.asStateFlow()

    private val _loveLevel = MutableStateFlow(
        LoveLevel.fromKey(prefs.getString(KEY_LEVEL, LoveLevel.WAALI.key))
    )
    val loveLevel: StateFlow<LoveLevel> = _loveLevel.asStateFlow()

    private val _autoReadEnabled = MutableStateFlow(
        prefs.getBoolean(KEY_AUTO_READ, false)
    )
    val autoReadEnabled: StateFlow<Boolean> = _autoReadEnabled.asStateFlow()

    fun setThemeMode(mode: ThemeMode) {
        _themeMode.value = mode
        prefs.edit().putString(KEY_THEME, mode.key).apply()
    }

    fun toggleDarkLight() {
        val next = if (_themeMode.value == ThemeMode.LIGHT) ThemeMode.DARK else ThemeMode.LIGHT
        setThemeMode(next)
    }

    fun setLoveLevel(level: LoveLevel) {
        _loveLevel.value = level
        prefs.edit().putString(KEY_LEVEL, level.key).apply()
    }

    fun setAutoReadEnabled(enabled: Boolean) {
        _autoReadEnabled.value = enabled
        prefs.edit().putBoolean(KEY_AUTO_READ, enabled).apply()
    }

    private companion object {
        const val PREFS_NAME = "lovely_prefs"
        const val KEY_THEME = "lovely_theme"
        const val KEY_LEVEL = "lovely_level"
        const val KEY_AUTO_READ = "lovely_auto"
    }
}
