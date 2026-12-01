package com.example.carrentapp.domain.repository

interface SessionRepository {
    fun isLoggedIn(): Boolean
    fun getUserId(): String?
    fun getEmail(): String?
    fun clear()
}