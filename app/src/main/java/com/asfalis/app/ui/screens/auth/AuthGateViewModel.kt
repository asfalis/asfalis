package com.asfalis.app.ui.screens.auth

import androidx.lifecycle.ViewModel
import com.asfalis.app.data.repository.AuthRepository
import com.asfalis.app.domain.model.AuthState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

@HiltViewModel
class AuthGateViewModel @Inject constructor(
    authRepository: AuthRepository
) : ViewModel() {
    val authState: StateFlow<AuthState> = authRepository.authState
}
