package com.example.carrentapp.data

import android.content.Context
import androidx.core.content.edit
import com.example.carrentapp.domain.model.ThemeMode
import com.example.carrentapp.domain.repository.SettingsRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class SettingsRepositoryImpl @Inject constructor(
    @ApplicationContext context: Context
) : SettingsRepository {

    private val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)

    override fun getThemeMode(): ThemeMode {
        val stored = prefs.getString(KEY_THEME, null)
        return ThemeMode.entries.firstOrNull { it.name == stored } ?: ThemeMode.SYSTEM
    }

    override fun setThemeMode(mode: ThemeMode) = prefs.edit { putString(KEY_THEME, mode.name) }

    override fun isBiometricRequired() = prefs.getBoolean(KEY_BIOMETRIC, true)

    override fun setBiometricRequired(required: Boolean) =
        prefs.edit { putBoolean(KEY_BIOMETRIC, required) }

    private companion object {
        const val KEY_THEME = "theme_mode"
        const val KEY_BIOMETRIC = "biometric_required"
    }
}
