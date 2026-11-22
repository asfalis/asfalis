package com.asfalis.app.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.asfalis.app.data.repository.PairingRepository
import com.asfalis.app.domain.model.PairingCodeState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface PairDeviceUiState {
    data object Idle : PairDeviceUiState
    data object Generating : PairDeviceUiState
    data class WaitingForDevice(val code: String) : PairDeviceUiState
    data class ReadyToConfirm(val code: String, val deviceName: String) : PairDeviceUiState
    data object Confirming : PairDeviceUiState
    data class Paired(val deviceName: String) : PairDeviceUiState
    data class Error(val message: String) : PairDeviceUiState
}

@HiltViewModel
class PairDeviceViewModel @Inject constructor(
    private val pairingRepository: PairingRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<PairDeviceUiState>(PairDeviceUiState.Idle)
    val uiState: StateFlow<PairDeviceUiState> = _uiState.asStateFlow()

    private var observeJob: Job? = null

    fun start(childId: String, childName: String) {
        _uiState.value = PairDeviceUiState.Generating
        viewModelScope.launch {
            pairingRepository.generateCode(childId, childName)
                .onSuccess { code ->
                    _uiState.value = PairDeviceUiState.WaitingForDevice(code)
                    observeJob?.cancel()
                    observeJob = viewModelScope.launch {
                        pairingRepository.observeCode(code).collect { state ->
                            _uiState.value = when (state) {
                                is PairingCodeState.Pending -> PairDeviceUiState.WaitingForDevice(code)
                                is PairingCodeState.Claimed -> PairDeviceUiState.ReadyToConfirm(code, state.claimedDeviceName)
                                is PairingCodeState.Paired -> PairDeviceUiState.Paired(state.claimedDeviceName)
                                is PairingCodeState.Expired -> PairDeviceUiState.Error("This code expired. Try again.")
                                is PairingCodeState.NotFound -> PairDeviceUiState.Error("Pairing session was lost. Try again.")
                            }
                        }
                    }
                }
                .onFailure { _uiState.value = PairDeviceUiState.Error(it.message ?: "Couldn't generate a code.") }
        }
    }

    fun confirm() {
        val state = _uiState.value as? PairDeviceUiState.ReadyToConfirm ?: return
        _uiState.value = PairDeviceUiState.Confirming
        viewModelScope.launch {
            pairingRepository.confirmPairing(state.code)
                .onSuccess { _uiState.value = PairDeviceUiState.Paired(state.deviceName) }
                .onFailure { _uiState.value = PairDeviceUiState.Error(it.message ?: "Couldn't confirm pairing.") }
        }
    }

    fun reset() {
        observeJob?.cancel()
        _uiState.value = PairDeviceUiState.Idle
    }

    override fun onCleared() {
        observeJob?.cancel()
    }
}
