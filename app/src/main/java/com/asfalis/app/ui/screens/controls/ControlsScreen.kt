package com.asfalis.app.ui.screens.controls

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Public
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.asfalis.app.ui.components.AsfalisCard
import com.asfalis.app.ui.components.ScreenTitleBar
import com.asfalis.app.ui.components.SectionTitle
import com.asfalis.app.ui.components.StatTile

@Composable
fun ControlsScreen(viewModel: ControlsViewModel = hiltViewModel()) {
    val todayScreenTimeMinutes by viewModel.todayScreenTimeMinutes.collectAsState()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { ScreenTitleBar("App Control") }
        item { ControlsHeader(todayScreenTimeMinutes) }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatTile(icon = Icons.Filled.Block, value = "—", label = "Blocked Apps", modifier = Modifier.weight(1f))
                StatTile(icon = Icons.Filled.Public, value = "—", label = "Blocked Websites", modifier = Modifier.weight(1f))
            }
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatTile(icon = Icons.Filled.LocationOn, value = "—", label = "Geofence Locations", modifier = Modifier.weight(1f))
                StatTile(icon = Icons.Filled.PhoneAndroid, value = "—", label = "Limited App Access", modifier = Modifier.weight(1f))
            }
        }

        item { SectionTitle("App Limits") }
        item {
            AsfalisCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Block,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Column(modifier = Modifier.padding(start = 12.dp)) {
                        Text("No app limits yet", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "App usage, blocked apps, websites, and geofence controls will " +
                                "appear here once a child's device is paired (Phase 4) and " +
                                "monitoring is connected (Phase 5).",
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
private fun ControlsHeader(todayScreenTimeMinutes: Int?) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                todayScreenTimeMinutes?.let { "${it / 60}h ${it % 60}m" } ?: "— hrs",
                style = MaterialTheme.typography.headlineSmall
            )
            Text(
                "Total Screen Time",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
