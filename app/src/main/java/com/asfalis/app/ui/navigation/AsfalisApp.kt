package com.asfalis.app.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.asfalis.app.domain.model.AuthState
import com.asfalis.app.ui.screens.assistant.AiAssistantScreen
import com.asfalis.app.ui.screens.auth.AuthGateViewModel
import com.asfalis.app.ui.screens.auth.EmailVerificationScreen
import com.asfalis.app.ui.screens.controls.ControlsScreen
import com.asfalis.app.ui.screens.home.HomeScreen
import com.asfalis.app.ui.screens.location.LocationScreen
import com.asfalis.app.ui.screens.settings.SettingsScreen

@Composable
fun AsfalisApp(
    authGateViewModel: AuthGateViewModel = hiltViewModel()
) {
    val authState by authGateViewModel.authState.collectAsState()

    when (val state = authState) {
        is AuthState.SignedOut -> AuthNavGraph()
        is AuthState.NeedsEmailVerification -> EmailVerificationScreen(user = state.user)
        is AuthState.SignedIn -> MainScaffold()
    }
}

@Composable
private fun MainScaffold() {
    val navController = rememberNavController()

    Scaffold(
        bottomBar = { AsfalisBottomBar(navController) }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = AsfalisDestination.HOME.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(AsfalisDestination.HOME.route) { HomeScreen() }
            composable(AsfalisDestination.CONTROLS.route) { ControlsScreen() }
            composable(AsfalisDestination.ASSISTANT.route) { AiAssistantScreen() }
            composable(AsfalisDestination.LOCATION.route) { LocationScreen() }
            composable(AsfalisDestination.SETTINGS.route) { SettingsScreen() }
        }
    }
}

@Composable
private fun AsfalisBottomBar(navController: androidx.navigation.NavHostController) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    NavigationBar {
        AsfalisDestination.entries.forEach { destination ->
            val selected = currentRoute == destination.route
            val onClick = {
                if (currentRoute != destination.route) {
                    navController.navigate(destination.route) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
                Unit
            }

            if (destination == AsfalisDestination.ASSISTANT) {
                NavigationBarItem(
                    selected = selected,
                    onClick = onClick,
                    icon = {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .background(
                                    brush = Brush.linearGradient(
                                        listOf(
                                            MaterialTheme.colorScheme.primary,
                                            MaterialTheme.colorScheme.secondary
                                        )
                                    ),
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = destination.icon,
                                contentDescription = stringResource(destination.labelRes),
                                tint = Color.White,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    },
                    label = null,
                    alwaysShowLabel = false,
                    colors = NavigationBarItemDefaults.colors(indicatorColor = Color.Transparent)
                )
            } else {
                NavigationBarItem(
                    selected = selected,
                    onClick = onClick,
                    icon = {
                        Icon(
                            imageVector = destination.icon,
                            contentDescription = stringResource(destination.labelRes)
                        )
                    },
                    label = { Text(stringResource(destination.labelRes)) }
                )
            }
        }
    }
}
