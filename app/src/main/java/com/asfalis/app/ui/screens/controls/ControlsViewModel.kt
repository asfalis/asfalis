package com.asfalis.app.ui.screens.controls

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.asfalis.app.data.repository.FamilyRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ControlsViewModel @Inject constructor(
    familyRepository: FamilyRepository
) : ViewModel() {

    private val _todayScreenTimeMinutes = MutableStateFlow<Int?>(null)
    val todayScreenTimeMinutes: StateFlow<Int?> = _todayScreenTimeMinutes.asStateFlow()

    init {
        viewModelScope.launch {
            familyRepository.observeFamilyOverview()
                .onEach { _todayScreenTimeMinutes.value = it?.todayScreenTimeMinutes }
                .catch { /* Keep showing the last known value on a transient read error. */ }
                .collect { }
        }
    }
}
