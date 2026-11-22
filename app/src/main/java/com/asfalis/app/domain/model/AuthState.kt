package com.asfalis.app.domain.model

sealed interface AuthState {
    data object SignedOut : AuthState
    data class NeedsEmailVerification(val user: User) : AuthState
    data class SignedIn(val user: User) : AuthState
}

sealed interface AuthResult {
    data object Success : AuthResult
    data class Failure(val message: String) : AuthResult
}
