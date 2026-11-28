package com.example.carrentapp.data

import android.content.Context
import androidx.core.content.edit
import com.example.carrentapp.domain.repository.SessionRepository

class SessionRepositoryImpl (context: Context) : SessionRepository {

    private val prefs = context.getSharedPreferences("session", Context.MODE_PRIVATE)

    override fun isLoggedIn() = prefs.getBoolean(KEY_LOGGED_IN, false)

    override fun saveSession(email: String) = prefs.edit {
        putBoolean(KEY_LOGGED_IN, true)
        putString(KEY_EMAIL, email)
    }

    override fun getEmail(): String? = prefs.getString(KEY_EMAIL, null)

    override fun clear() = prefs.edit { clear() }

    private companion object {
        const val KEY_LOGGED_IN = "logged_in"
        const val KEY_EMAIL = "email"
    }
}