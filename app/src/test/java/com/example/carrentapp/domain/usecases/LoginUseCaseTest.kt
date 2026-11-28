package com.example.carrentapp.domain.usecases

import com.example.carrentapp.domain.model.LoginResult
import com.example.carrentapp.domain.usecases.login.LoginUseCase
import com.example.carrentapp.fakes.FakeSessionRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class LoginUseCaseTest {

    private lateinit var sessionRepository: FakeSessionRepository
    private lateinit var loginUseCase: LoginUseCase

    @Before
    fun setUp() {
        sessionRepository = FakeSessionRepository()
        loginUseCase = LoginUseCase(sessionRepository)
    }

    @Test
    fun validCredentials_returnsSuccessAndSavesSession() {
        val result = loginUseCase("test@example.com", "password123")

        assertEquals(LoginResult.Success, result)
        assertTrue(sessionRepository.isLoggedIn())
        assertEquals("test@example.com", sessionRepository.getEmail())
    }

    @Test
    fun invalidEmail_returnsInvalidResult() {
        val result = loginUseCase("invalid-email", "password123")

        assertTrue(result is LoginResult.Invalid)
        val invalidResult = result as LoginResult.Invalid
        assertTrue(invalidResult.emailInvalid)
    }

    @Test
    fun shortPassword_returnsInvalidResult() {
        val result = loginUseCase("test@example.com", "123")

        assertTrue(result is LoginResult.Invalid)
        val invalidResult = result as LoginResult.Invalid
        assertTrue(invalidResult.passwordInvalid)
    }
}
