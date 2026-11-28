package com.example.carrentapp.domain.usecases.login

import com.example.carrentapp.domain.repository.LoginResult
import com.example.carrentapp.domain.repository.SessionRepository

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