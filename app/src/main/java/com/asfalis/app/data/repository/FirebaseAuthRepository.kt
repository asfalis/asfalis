package com.asfalis.app.data.repository

import com.asfalis.app.domain.model.AuthResult
import com.asfalis.app.domain.model.AuthState
import com.asfalis.app.domain.model.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.userProfileChangeRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Phase 3: real parent authentication backed by Firebase Authentication.
 * Replaces the Phase 1/2 in-memory placeholder. Email verification is a real
 * email sent by Firebase; nothing here is simulated.
 */
@Singleton
class FirebaseAuthRepository @Inject constructor(
    private val firebaseAuth: FirebaseAuth
) : AuthRepository {

    private val _authState = MutableStateFlow(firebaseAuth.currentUser.toAuthState())
    override val authState: StateFlow<AuthState> = _authState.asStateFlow()

    init {
        firebaseAuth.addAuthStateListener { auth ->
            if (auth.currentUser == null) {
                _authState.value = AuthState.SignedOut
            }
        }
    }

    override suspend fun register(displayName: String, email: String, password: String): AuthResult =
        runCatching {
            val result = firebaseAuth.createUserWithEmailAndPassword(email, password).await()
            val firebaseUser = result.user ?: error("Account creation did not return a user.")
            firebaseUser.updateProfile(userProfileChangeRequest { this.displayName = displayName }).await()
            firebaseUser.sendEmailVerification().await()
            _authState.value = AuthState.NeedsEmailVerification(firebaseUser.toUser(displayNameOverride = displayName))
            AuthResult.Success
        }.getOrElse { it.toAuthFailure() }

    override suspend fun login(email: String, password: String): AuthResult =
        runCatching {
            val result = firebaseAuth.signInWithEmailAndPassword(email, password).await()
            val firebaseUser = result.user ?: error("Sign-in did not return a user.")
            firebaseUser.reload().await()
            _authState.value = firebaseUser.toAuthState()
            AuthResult.Success
        }.getOrElse { it.toAuthFailure() }

    override suspend fun sendPasswordResetEmail(email: String): AuthResult =
        runCatching {
            firebaseAuth.sendPasswordResetEmail(email).await()
            AuthResult.Success
        }.getOrElse {
            // Never reveal whether the email is registered.
            AuthResult.Success
        }

    override suspend fun resendVerificationEmail(): AuthResult =
        runCatching {
            val firebaseUser = firebaseAuth.currentUser ?: error("No pending email verification.")
            firebaseUser.sendEmailVerification().await()
            AuthResult.Success
        }.getOrElse { it.toAuthFailure() }

    override suspend fun markEmailAsVerified(): AuthResult =
        runCatching {
            val firebaseUser = firebaseAuth.currentUser ?: error("No pending email verification.")
            firebaseUser.reload().await()
            if (!firebaseUser.isEmailVerified) {
                return AuthResult.Failure("Your email isn't verified yet. Check your inbox and try again.")
            }
            _authState.value = AuthState.SignedIn(firebaseUser.toUser())
            AuthResult.Success
        }.getOrElse { it.toAuthFailure() }

    override fun logout() {
        firebaseAuth.signOut()
        _authState.value = AuthState.SignedOut
    }

    override suspend fun deleteAccount(): AuthResult =
        runCatching {
            val firebaseUser = firebaseAuth.currentUser ?: error("Not signed in.")
            firebaseUser.delete().await()
            _authState.value = AuthState.SignedOut
            AuthResult.Success
        }.getOrElse { it.toAuthFailure() }

    private fun FirebaseUser?.toAuthState(): AuthState = when {
        this == null -> AuthState.SignedOut
        // An anonymous session belongs to a child device completing Phase 4 pairing,
        // not a parent account — it never has a parent dashboard to sign into.
        isAnonymous -> AuthState.SignedOut
        isEmailVerified -> AuthState.SignedIn(toUser())
        else -> AuthState.NeedsEmailVerification(toUser())
    }

    private fun FirebaseUser.toUser(displayNameOverride: String? = null) = User(
        id = uid,
        displayName = displayNameOverride ?: displayName.orEmpty(),
        email = email.orEmpty(),
        emailVerified = isEmailVerified
    )

    private fun Throwable.toAuthFailure() = AuthResult.Failure(message ?: "Something went wrong. Please try again.")
}
