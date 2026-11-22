package com.asfalis.app.ui.screens.pairing

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.asfalis.app.ui.components.InlineErrorBanner
import com.asfalis.app.ui.components.PrimaryLoadingButton

@Composable
fun ChildPairingScreen(
    onPaired: () -> Unit,
    onCancel: () -> Unit,
    viewModel: ChildPairingViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    var code by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        when (val s = state) {
            is ChildPairingUiState.Paired -> {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
                Text("You're all set!", style = MaterialTheme.typography.headlineSmall)
                Text(
                    "This device is now paired. One more step to turn on monitoring.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(24.dp))
                PrimaryLoadingButton(text = "Continue", isLoading = false, onClick = onPaired)
            }

            is ChildPairingUiState.WaitingForParentConfirmation -> {
                Icon(
                    imageVector = Icons.Filled.PhoneAndroid,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
                Text("Almost there", style = MaterialTheme.typography.headlineSmall)
                Text(
                    "Ask your parent to confirm the pairing on their phone.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            else -> {
                Text("Pair this device", style = MaterialTheme.typography.headlineSmall)
                Text(
                    "Enter the 6-digit code shown on your parent's phone.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(24.dp))
                OutlinedTextField(
                    value = code,
                    onValueChange = { code = it.filter { c -> c.isDigit() }.take(6) },
                    label = { Text("6-digit code") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                if (s is ChildPairingUiState.Error) {
                    InlineErrorBanner(s.message)
                }
                Spacer(modifier = Modifier.height(16.dp))
                PrimaryLoadingButton(
                    text = "Pair",
                    isLoading = s is ChildPairingUiState.Claiming,
                    enabled = code.length == 6,
                    onClick = { viewModel.submitCode(code) }
                )
                Spacer(modifier = Modifier.height(8.dp))
                TextButton(onClick = onCancel) { Text("Cancel") }
            }
        }
    }
}
