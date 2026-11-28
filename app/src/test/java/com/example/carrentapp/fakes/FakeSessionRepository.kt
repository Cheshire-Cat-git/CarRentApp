package com.example.carrentapp.fakes

import com.example.carrentapp.domain.repository.SessionRepository

class FakeSessionRepository : SessionRepository {
    private var email: String? = null

    override fun isLoggedIn(): Boolean = email != null

    override fun saveSession(email: String) {
        this.email = email
    }

    override fun getEmail(): String? = email

    override fun clear() {
        email = null
    }
}
