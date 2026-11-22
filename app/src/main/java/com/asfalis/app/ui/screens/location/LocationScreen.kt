package com.asfalis.app.ui.screens.location

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DonutLarge
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.asfalis.app.ui.components.AsfalisCard
import com.asfalis.app.ui.components.ScreenTitleBar
import com.asfalis.app.ui.components.SectionTitle
import com.asfalis.app.ui.components.StatTile

@Composable
fun LocationScreen() {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { ScreenTitleBar("Activities") }

        item {
            AsfalisCard {
                Column(
                    modifier = Modifier.fillMaxWidth().height(160.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.DonutLarge,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        "Today's activity breakdown",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier
                    )
                    Text(
                        "— hrs — mins",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item { SectionTitle("Live Location") }
        item {
            AsfalisCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.LocationOn,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Column {
                        Text(
                            "Location monitoring — coming in Phase 5",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            "Live location, safe zones, and geofence alerts will appear here " +
                                "once device pairing and location permissions are implemented.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        item { SectionTitle("Activity Stats") }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatTile(icon = Icons.Filled.DonutLarge, value = "—", label = "Misc Activities", modifier = Modifier.weight(1f))
                StatTile(icon = Icons.Filled.DonutLarge, value = "—", label = "Unlocks", modifier = Modifier.weight(1f))
                StatTile(icon = Icons.Filled.DonutLarge, value = "—", label = "Notifications", modifier = Modifier.weight(1f))
            }
        }
    }
}
