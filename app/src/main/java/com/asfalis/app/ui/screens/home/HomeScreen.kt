package com.asfalis.app.ui.screens.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.FamilyRestroom
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.asfalis.app.domain.model.ChildProfile
import com.asfalis.app.domain.model.FamilyOverview
import com.asfalis.app.ui.components.AsfalisCard
import com.asfalis.app.ui.components.EmptyStateView
import com.asfalis.app.ui.components.ErrorStateView
import com.asfalis.app.ui.components.FullScreenLoading
import com.asfalis.app.ui.components.InitialsAvatar
import com.asfalis.app.ui.components.SectionTitle
import com.asfalis.app.ui.components.StatTile

@Composable
fun HomeScreen(
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    when (val state = uiState) {
        is HomeUiState.Loading -> FullScreenLoading(modifier = Modifier.fillMaxSize())
        is HomeUiState.NoFamilyYet -> NoFamilyYetContent(state.parentName)
        is HomeUiState.Content -> HomeContent(state.parentName, state.children, state.overview)
        is HomeUiState.Error -> ErrorStateView(
            message = state.message,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
private fun NoFamilyYetContent(parentName: String) {
    Column(modifier = Modifier.fillMaxSize()) {
        HomeHeader(parentName)
        EmptyStateView(
            icon = Icons.Filled.FamilyRestroom,
            title = "No children added yet",
            description = "Add your first child's profile in Settings. Once you pair " +
                "their device, status, location, and screen-time insights will appear here.",
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
private fun HomeContent(
    parentName: String,
    children: List<ChildProfile>,
    overview: FamilyOverview
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { HomeHeader(parentName) }

        item { SectionTitle("Your Children") }
        items(children, key = { it.id }) { child ->
            AsfalisCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                ) {
                    InitialsAvatar(child.name)
                    Column(modifier = Modifier.padding(start = 12.dp)) {
                        Text(child.name, style = MaterialTheme.typography.titleMedium)
                        Text(
                            "${child.ageYears} years old",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        item { SectionTitle("Family Overview") }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatTile(
                    icon = Icons.Filled.Devices,
                    value = overview.connectedDevicesCount.toString(),
                    label = "Devices",
                    modifier = Modifier.weight(1f)
                )
                StatTile(
                    icon = Icons.Filled.Timer,
                    value = overview.todayScreenTimeMinutes?.let { "$it min" } ?: "—",
                    label = "Screen Time",
                    modifier = Modifier.weight(1f)
                )
                StatTile(
                    icon = Icons.Filled.Shield,
                    value = overview.activeSafetyAlertsCount.toString(),
                    label = "Alerts",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            AsfalisCard {
                Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    androidx.compose.material3.Icon(
                        imageVector = Icons.Filled.Psychology,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Column(modifier = Modifier.padding(start = 12.dp)) {
                        Text("AI Insights", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Coming in Phase 6 — daily reports and digital wellness tips.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeHeader(parentName: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(20.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = "Hello,",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = parentName.ifBlank { "Welcome" },
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
        if (parentName.isNotBlank()) {
            InitialsAvatar(parentName, size = 44.dp)
        }
    }
}
