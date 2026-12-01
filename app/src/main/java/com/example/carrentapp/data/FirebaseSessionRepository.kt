package com.example.carrentapp.data

import com.example.carrentapp.domain.repository.SessionRepository
import com.google.firebase.auth.FirebaseAuth
import javax.inject.Inject

class FirebaseSessionRepository @Inject constructor(
    private val auth: FirebaseAuth
) : SessionRepository {

    override fun isLoggedIn(): Boolean = auth.currentUser != null
    override fun getUserId(): String? = auth.currentUser?.uid
    override fun getEmail(): String? = auth.currentUser?.email
    override fun clear() = auth.signOut()
}
