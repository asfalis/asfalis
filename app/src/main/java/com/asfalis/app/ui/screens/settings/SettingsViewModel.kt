package com.asfalis.app.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.asfalis.app.data.repository.AuthRepository
import com.asfalis.app.data.repository.ChildRepository
import com.asfalis.app.data.repository.DeviceRepository
import com.asfalis.app.domain.model.AuthState
import com.asfalis.app.domain.model.ChildProfile
import com.asfalis.app.domain.model.Device
import com.asfalis.app.domain.model.User
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val childFormError: String? = null
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val childRepository: ChildRepository,
    private val deviceRepository: DeviceRepository
) : ViewModel() {

    val currentUser: StateFlow<User?> = authRepository.authState
        .map { state -> (state as? AuthState.SignedIn)?.user }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val children: StateFlow<List<ChildProfile>> = childRepository.observeChildren()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val devices: StateFlow<List<Device>> = deviceRepository.observeDevices()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    fun addChild(name: String, ageYears: Int) {
        if (name.isBlank()) {
            _uiState.update { it.copy(childFormError = "Enter the child's name.") }
            return
        }
        if (ageYears !in 1..17) {
            _uiState.update { it.copy(childFormError = "Enter an age between 1 and 17.") }
            return
        }
        _uiState.update { it.copy(childFormError = null) }
        viewModelScope.launch { childRepository.addChild(name.trim(), ageYears) }
    }

    fun removeChild(id: String) {
        viewModelScope.launch { childRepository.removeChild(id) }
    }

    fun logout() {
        authRepository.logout()
    }

    fun deleteAccount() {
        viewModelScope.launch { authRepository.deleteAccount() }
    }
}
