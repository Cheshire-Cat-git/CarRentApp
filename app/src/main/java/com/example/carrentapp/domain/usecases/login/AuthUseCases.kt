package com.example.carrentapp.domain.usecases.login

import com.example.carrentapp.domain.model.AuthError
import com.example.carrentapp.domain.model.AuthException
import com.example.carrentapp.domain.repository.AuthRepository
import com.example.carrentapp.domain.repository.SessionRepository

object AuthValidation {
    private val emailRegex = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    fun isEmailValid(email: String) = emailRegex.matches(email.trim())
    fun isPasswordValid(password: String) = password.length >= 6
}

sealed interface AuthResult {
    data object Success : AuthResult
    data class InvalidInput(
        val emailInvalid: Boolean,
        val passwordInvalid: Boolean,
        val confirmInvalid: Boolean = false
    ) : AuthResult
    data class Failure(val error: AuthError) : AuthResult
}

private fun Result<Unit>.toAuthResult(): AuthResult = fold(
    onSuccess = { AuthResult.Success },
    onFailure = { AuthResult.Failure((it as? AuthException)?.error ?: AuthError.UNKNOWN) }
)

class SignUpUseCase(private val auth: AuthRepository) {
    suspend operator fun invoke(email: String, password: String, confirm: String): AuthResult {
        val emailInvalid = !AuthValidation.isEmailValid(email)
        val passwordInvalid = !AuthValidation.isPasswordValid(password)
        val confirmInvalid = !passwordInvalid && password != confirm

        if (emailInvalid || passwordInvalid || confirmInvalid) {
            return AuthResult.InvalidInput(emailInvalid, passwordInvalid, confirmInvalid)
        }
        return auth.signUp(email.trim(), password).toAuthResult()
    }
}

class SignInUseCase(private val auth: AuthRepository) {
    suspend operator fun invoke(email: String, password: String): AuthResult {
        val emailInvalid = !AuthValidation.isEmailValid(email)
        val passwordInvalid = !AuthValidation.isPasswordValid(password)

        if (emailInvalid || passwordInvalid) {
            return AuthResult.InvalidInput(emailInvalid, passwordInvalid)
        }
        return auth.signIn(email.trim(), password).toAuthResult()
    }
}

class IsLoggedInUseCase(private val session: SessionRepository) {
    operator fun invoke(): Boolean = session.isLoggedIn()
}

class LogoutUseCase(private val session: SessionRepository) {
    operator fun invoke() = session.clear()
}

class GetUserEmailUseCase(private val session: SessionRepository) {
    operator fun invoke(): String? = session.getEmail()
}
