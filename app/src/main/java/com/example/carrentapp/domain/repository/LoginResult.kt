package com.example.carrentapp.domain.repository

sealed interface LoginResult {
    data object Success : LoginResult
    data class Invalid(val emailInvalid: Boolean, val passwordInvalid: Boolean) : LoginResult
}