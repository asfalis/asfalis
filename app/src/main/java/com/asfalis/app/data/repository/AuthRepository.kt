package com.asfalis.app.data.repository

import com.asfalis.app.domain.model.AuthResult
import com.asfalis.app.domain.model.AuthState
import kotlinx.coroutines.flow.StateFlow

/**
 * Parent authentication and session state.
 * Implemented against Firebase Authentication starting in Phase 3.
 */
interface AuthRepository {
    val authState: StateFlow<AuthState>

    suspend fun register(displayName: String, email: String, password: String): AuthResult
    suspend fun login(email: String, password: String): AuthResult
    suspend fun sendPasswordResetEmail(email: String): AuthResult
    suspend fun resendVerificationEmail(): AuthResult
    suspend fun markEmailAsVerified(): AuthResult
    fun logout()
    suspend fun deleteAccount(): AuthResult
}
