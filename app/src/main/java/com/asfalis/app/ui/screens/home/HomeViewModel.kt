package com.asfalis.app.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.asfalis.app.data.repository.AuthRepository
import com.asfalis.app.data.repository.ChildRepository
import com.asfalis.app.data.repository.FamilyRepository
import com.asfalis.app.domain.model.AuthState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val familyRepository: FamilyRepository,
    private val childRepository: ChildRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        observeDashboard()
    }

    private fun observeDashboard() {
        viewModelScope.launch {
            combine(
                authRepository.authState,
                childRepository.observeChildren(),
                familyRepository.observeFamilyOverview()
            ) { authState, children, overview ->
                val parentName = when (authState) {
                    is AuthState.SignedIn -> authState.user.displayName
                    else -> ""
                }
                if (overview == null) {
                    HomeUiState.NoFamilyYet(parentName)
                } else {
                    HomeUiState.Content(parentName, children, overview)
                }
            }
                .onEach { _uiState.value = it }
                .catch { throwable ->
                    _uiState.value = HomeUiState.Error(
                        throwable.message ?: "Unable to load your family dashboard."
                    )
                }
                .collect()
        }
    }
}
