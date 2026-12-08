package com.example.calculadora.data

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

class SettingsStore(context: Context) {
    private val prefs = context.getSharedPreferences("calculadora_settings", Context.MODE_PRIVATE)

    var accentArgb by mutableStateOf(prefs.getLong(KEY_ACCENT, DEFAULT_ACCENT))
        private set

    var scientific by mutableStateOf(prefs.getBoolean(KEY_SCIENTIFIC, false))
        private set

    fun setAccent(color: Long) {
        accentArgb = color
        prefs.edit().putLong(KEY_ACCENT, color).apply()
    }

    fun persistScientific(value: Boolean) {
        scientific = value
        prefs.edit().putBoolean(KEY_SCIENTIFIC, value).apply()
    }

    companion object {
        const val KEY_ACCENT = "accent_argb"
        const val KEY_SCIENTIFIC = "scientific"
        const val DEFAULT_ACCENT = 0xFF4C8DFFL
    }
}
