package com.asfalis.app.ui.screens.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.asfalis.app.domain.model.ChildProfile
import com.asfalis.app.domain.model.Device
import com.asfalis.app.domain.model.User
import com.asfalis.app.ui.components.InlineErrorBanner
import com.asfalis.app.ui.components.InitialsAvatar
import com.asfalis.app.ui.components.AsfalisCard

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val user by viewModel.currentUser.collectAsState()
    val children by viewModel.children.collectAsState()
    val devices by viewModel.devices.collectAsState()
    val uiState by viewModel.uiState.collectAsState()

    var showAddChildDialog by remember { mutableStateOf(false) }
    var showDeleteAccountDialog by remember { mutableStateOf(false) }
    var pairingChild by remember { mutableStateOf<ChildProfile?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item { ProfileCard(user) }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Children", style = MaterialTheme.typography.titleLarge)
                IconButton(onClick = { showAddChildDialog = true }) {
                    Icon(Icons.Filled.Add, contentDescription = "Add child")
                }
            }
        }

        if (children.isEmpty()) {
            item {
                Text(
                    "No children added yet. Tap + to add one.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            items(children, key = { it.id }) { child ->
                val pairedDevice = devices.firstOrNull { it.childId == child.id }
                ChildRow(
                    child = child,
                    pairedDevice = pairedDevice,
                    onRemove = { viewModel.removeChild(child.id) },
                    onPairDevice = { pairingChild = child }
                )
            }
        }

        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = { viewModel.logout() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Log out")
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = { showDeleteAccountDialog = true },
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Delete account")
                }
            }
        }
    }

    if (showAddChildDialog) {
        AddChildDialog(
            errorMessage = uiState.childFormError,
            onDismiss = { showAddChildDialog = false },
            onConfirm = { name, age ->
                viewModel.addChild(name, age)
                if (uiState.childFormError == null) showAddChildDialog = false
            }
        )
    }

    pairingChild?.let { child ->
        PairDeviceDialog(
            childId = child.id,
            childName = child.name,
            onDismiss = { pairingChild = null }
        )
    }

    if (showDeleteAccountDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteAccountDialog = false },
            title = { Text("Delete your account?") },
            text = { Text("This permanently removes your parent account and family data stored in this phase's local session.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteAccount()
                    showDeleteAccountDialog = false
                }) { Text("Delete", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteAccountDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun ProfileCard(user: User?) {
    AsfalisCard {
        Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
            InitialsAvatar(user?.displayName.orEmpty(), size = 48.dp)
            Column(modifier = Modifier.padding(start = 14.dp)) {
                Text(user?.displayName ?: "—", style = MaterialTheme.typography.titleMedium)
                Text(
                    user?.email ?: "—",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun ChildRow(
    child: ChildProfile,
    pairedDevice: Device?,
    onRemove: () -> Unit,
    onPairDevice: () -> Unit
) {
    AsfalisCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
        ) {
            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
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
            IconButton(onClick = onRemove) {
                Icon(Icons.Filled.Delete, contentDescription = "Remove ${child.name}")
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Filled.PhoneAndroid,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.width(16.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            if (pairedDevice != null) {
                Text(
                    "Paired with ${pairedDevice.deviceName}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                TextButton(onClick = onPairDevice) {
                    Text("Pair a device")
                }
            }
        }
    }
}

@Composable
private fun PairDeviceDialog(
    childId: String,
    childName: String,
    onDismiss: () -> Unit,
    viewModel: PairDeviceViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()

    androidx.compose.runtime.LaunchedEffect(childId) {
        viewModel.start(childId, childName)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Pair $childName's device") },
        text = {
            Column(horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally) {
                when (val s = state) {
                    is PairDeviceUiState.Idle, is PairDeviceUiState.Generating -> {
                        CircularProgressIndicator(modifier = Modifier.padding(16.dp))
                        Text("Generating a pairing code…", style = MaterialTheme.typography.bodyMedium)
                    }

                    is PairDeviceUiState.WaitingForDevice -> {
                        Text(
                            s.code,
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "On the child's device, open Asfalís, tap \"Setting up your child's device?\" " +
                                "and enter this code. It expires in 15 minutes.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        CircularProgressIndicator(modifier = Modifier.padding(8.dp))
                        Text(
                            "Waiting for the device…",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    is PairDeviceUiState.ReadyToConfirm -> {
                        Text(
                            "\"${s.deviceName}\" entered the code.",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            "Confirm that this is your child's device to finish pairing.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    is PairDeviceUiState.Confirming -> {
                        CircularProgressIndicator(modifier = Modifier.padding(16.dp))
                        Text("Confirming…", style = MaterialTheme.typography.bodyMedium)
                    }

                    is PairDeviceUiState.Paired -> {
                        Text(
                            "Paired with ${s.deviceName}!",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    is PairDeviceUiState.Error -> {
                        InlineErrorBanner(s.message)
                    }
                }
            }
        },
        confirmButton = {
            when (state) {
                is PairDeviceUiState.ReadyToConfirm -> {
                    Button(onClick = { viewModel.confirm() }) { Text("Confirm") }
                }
                is PairDeviceUiState.Paired -> {
                    Button(onClick = onDismiss) { Text("Done") }
                }
                is PairDeviceUiState.Error -> {
                    Button(onClick = { viewModel.start(childId, childName) }) { Text("Try again") }
                }
                else -> {}
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(if (state is PairDeviceUiState.Paired) "Close" else "Cancel") }
        }
    )
}

@Composable
private fun AddChildDialog(
    errorMessage: String?,
    onDismiss: () -> Unit,
    onConfirm: (name: String, age: Int) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var ageText by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add a child") },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Name") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = ageText,
                    onValueChange = { ageText = it.filter { c -> c.isDigit() } },
                    label = { Text("Age") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                errorMessage?.let { InlineErrorBanner(it) }
            }
        },
        confirmButton = {
            Button(onClick = { onConfirm(name, ageText.toIntOrNull() ?: -1) }) {
                Text("Add")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
