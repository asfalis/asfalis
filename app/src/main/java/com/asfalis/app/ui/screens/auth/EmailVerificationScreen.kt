package com.asfalis.app.ui.screens.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MarkEmailRead
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.asfalis.app.domain.model.User
import com.asfalis.app.ui.components.InlineErrorBanner
import com.asfalis.app.ui.components.InlineInfoBanner
import com.asfalis.app.ui.components.PrimaryLoadingButton

@Composable
fun EmailVerificationScreen(
    user: User,
    viewModel: EmailVerificationViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Filled.MarkEmailRead,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        Text(
            text = "Verify your email",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = "We've sent a verification link to ${user.email}. " +
                "Open it, then come back and tap the button below.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        uiState.errorMessage?.let { InlineErrorBanner(it) }
        uiState.infoMessage?.let { InlineInfoBanner(it) }

        Spacer(modifier = Modifier.height(24.dp))

        PrimaryLoadingButton(
            text = "I've verified my email",
            isLoading = uiState.isLoading,
            onClick = { viewModel.markAsVerified() }
        )

        Spacer(modifier = Modifier.height(8.dp))

        TextButton(onClick = { viewModel.resendEmail() }) {
            Text("Resend verification email")
        }

        TextButton(onClick = { viewModel.logout() }) {
            Text("Log out")
        }
    }
}
