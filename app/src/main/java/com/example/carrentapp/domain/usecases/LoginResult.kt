package com.example.carrentapp.domain.usecases

import com.example.carrentapp.domain.repository.SessionRepository

sealed interface LoginResult {
    data object Success : LoginResult
    data class Invalid(val emailInvalid: Boolean, val passwordInvalid: Boolean) : LoginResult
}

class LoginUseCase(private val session: SessionRepository) {

    private val emailRegex = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    operator fun invoke(email: String, password: String): LoginResult {
        val emailInvalid = !emailRegex.matches(email.trim())
        val passwordInvalid = password.length < 6
        if (emailInvalid || passwordInvalid) {
            return LoginResult.Invalid(emailInvalid, passwordInvalid)
        }
        session.saveSession(email.trim())
        return LoginResult.Success
    }
}

class IsLoggedInUseCase(private val session: SessionRepository) {
    operator fun invoke(): Boolean = session.isLoggedIn()
}

class LogoutUseCase(private val session: SessionRepository) {
    operator fun invoke() = session.clear()
}