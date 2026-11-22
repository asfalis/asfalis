package com.asfalis.app.ui.screens.assistant

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.asfalis.app.ui.components.EmptyStateView
import com.asfalis.app.ui.components.ScreenTitleBar

@Composable
fun AiAssistantScreen() {
    Column(modifier = Modifier.fillMaxSize()) {
        ScreenTitleBar("AI Assistant", modifier = Modifier.padding(top = 20.dp, bottom = 4.dp))
        Box(modifier = Modifier.weight(1f)) {
            EmptyStateView(
                icon = Icons.Filled.Psychology,
                title = "AI Parent Assistant — coming in Phase 6",
                description = "You'll be able to ask about screen time, app usage, and digital " +
                    "wellness here once the secure AI backend is connected.",
                modifier = Modifier.fillMaxSize()
            )
        }
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = "",
                    onValueChange = {},
                    enabled = false,
                    placeholder = { Text("Ask me anything...") },
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = {}, enabled = false) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Send",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
