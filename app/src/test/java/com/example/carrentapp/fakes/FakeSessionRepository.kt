package com.example.carrentapp.fakes

import com.example.carrentapp.domain.repository.SessionRepository

class FakeSessionRepository(
    private var loggedIn: Boolean = true,
    private var email: String? = "test@example.com",
    private var userId: String? = "test_user_id"
) : SessionRepository {

    override fun isLoggedIn(): Boolean = loggedIn
    override fun getUserId(): String? = userId
    override fun getEmail(): String? = email
    override fun clear() {
        loggedIn = false
        email = null
        userId = null
    }
}
