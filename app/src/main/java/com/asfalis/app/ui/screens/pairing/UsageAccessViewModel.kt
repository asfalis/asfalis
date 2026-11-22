package com.asfalis.app.ui.screens.pairing

import androidx.lifecycle.ViewModel
import com.asfalis.app.data.usage.UsageStatsCollector
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class UsageAccessViewModel @Inject constructor(
    private val usageStatsCollector: UsageStatsCollector
) : ViewModel() {

    private val _isGranted = MutableStateFlow(usageStatsCollector.hasPermission())
    val isGranted: StateFlow<Boolean> = _isGranted.asStateFlow()

    fun refresh() {
        _isGranted.value = usageStatsCollector.hasPermission()
    }
}
