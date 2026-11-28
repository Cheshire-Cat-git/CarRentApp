package com.example.carrentapp.domain.repository

interface SessionRepository {
    fun isLoggedIn(): Boolean
    fun saveSession(email: String)
    fun getEmail(): String?
    fun clear()
}