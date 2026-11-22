package com.asfalis.app.ui.screens.home

import com.asfalis.app.domain.model.ChildProfile
import com.asfalis.app.domain.model.FamilyOverview

sealed interface HomeUiState {
    data object Loading : HomeUiState
    data class NoFamilyYet(val parentName: String) : HomeUiState
    data class Content(
        val parentName: String,
        val children: List<ChildProfile>,
        val overview: FamilyOverview
    ) : HomeUiState
    data class Error(val message: String) : HomeUiState
}
