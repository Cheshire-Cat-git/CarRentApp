package com.example.carrentapp.domain.repository

import com.example.carrentapp.data.model.ThemeMode
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    fun getThemeMode(): ThemeMode
    fun setThemeMode(mode: ThemeMode)
    fun isBiometricRequired(): Boolean
    fun setBiometricRequired(required: Boolean)
}