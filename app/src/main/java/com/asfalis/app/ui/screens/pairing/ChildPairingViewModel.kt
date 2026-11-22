package com.asfalis.app.ui.screens.pairing

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.WorkManager
import com.asfalis.app.data.local.ChildDeviceSessionStore
import com.asfalis.app.data.repository.PairingRepository
import com.asfalis.app.domain.model.PairingCodeState
import com.asfalis.app.work.UsageUploadWorker
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface ChildPairingUiState {
    data object Idle : ChildPairingUiState
    data object Claiming : ChildPairingUiState
    data object WaitingForParentConfirmation : ChildPairingUiState
    data object Paired : ChildPairingUiState
    data class Error(val message: String) : ChildPairingUiState
}

@HiltViewModel
class ChildPairingViewModel @Inject constructor(
    private val pairingRepository: PairingRepository,
    private val sessionStore: ChildDeviceSessionStore,
    private val workManager: WorkManager
) : ViewModel() {

    private val _uiState = MutableStateFlow<ChildPairingUiState>(ChildPairingUiState.Idle)
    val uiState: StateFlow<ChildPairingUiState> = _uiState.asStateFlow()

    fun submitCode(code: String) {
        _uiState.value = ChildPairingUiState.Claiming
        viewModelScope.launch {
            pairingRepository.claimCode(code)
                .onSuccess {
                    _uiState.value = ChildPairingUiState.WaitingForParentConfirmation
                    pairingRepository.observeCode(code).collect { state ->
                        if (state is PairingCodeState.Paired) {
                            sessionStore.save(state.familyId, state.childId)
                            UsageUploadWorker.schedule(workManager)
                            _uiState.value = ChildPairingUiState.Paired
                        }
                    }
                }
                .onFailure {
                    _uiState.value = ChildPairingUiState.Error(it.message ?: "Couldn't pair this device.")
                }
        }
    }

    fun reset() {
        _uiState.value = ChildPairingUiState.Idle
    }
}
