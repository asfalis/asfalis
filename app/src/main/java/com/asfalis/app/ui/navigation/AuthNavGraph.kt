package com.asfalis.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.asfalis.app.ui.screens.auth.ForgotPasswordScreen
import com.asfalis.app.ui.screens.auth.LoginScreen
import com.asfalis.app.ui.screens.auth.RegisterScreen
import com.asfalis.app.ui.screens.auth.WelcomeScreen
import com.asfalis.app.ui.screens.pairing.ChildPairingScreen
import com.asfalis.app.ui.screens.pairing.UsageAccessScreen

@Composable
fun AuthNavGraph() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = AuthDestination.WELCOME.route) {
        composable(AuthDestination.WELCOME.route) {
            WelcomeScreen(
                onGetStarted = { navController.navigate(AuthDestination.REGISTER.route) },
                onLogin = { navController.navigate(AuthDestination.LOGIN.route) },
                onPairChildDevice = { navController.navigate(AuthDestination.CHILD_PAIRING.route) }
            )
        }
        composable(AuthDestination.CHILD_PAIRING.route) {
            ChildPairingScreen(
                onPaired = { navController.navigate(AuthDestination.USAGE_ACCESS_SETUP.route) },
                onCancel = { navController.popBackStack() }
            )
        }
        composable(AuthDestination.USAGE_ACCESS_SETUP.route) {
            UsageAccessScreen(
                onDone = { navController.popBackStack(AuthDestination.WELCOME.route, inclusive = false) }
            )
        }
        composable(AuthDestination.LOGIN.route) {
            LoginScreen(
                onNavigateToRegister = { navController.navigate(AuthDestination.REGISTER.route) },
                onNavigateToForgotPassword = { navController.navigate(AuthDestination.FORGOT_PASSWORD.route) }
            )
        }
        composable(AuthDestination.REGISTER.route) {
            RegisterScreen(onNavigateBackToLogin = { navController.popBackStack() })
        }
        composable(AuthDestination.FORGOT_PASSWORD.route) {
            ForgotPasswordScreen(onNavigateBackToLogin = { navController.popBackStack() })
        }
    }
}
