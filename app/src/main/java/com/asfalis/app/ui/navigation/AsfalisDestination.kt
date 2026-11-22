package com.asfalis.app.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.vector.ImageVector
import com.asfalis.app.R

enum class AsfalisDestination(
    val route: String,
    val labelRes: Int,
    val icon: ImageVector
) {
    HOME("home", R.string.nav_home, Icons.Filled.Home),
    CONTROLS("controls", R.string.nav_controls, Icons.Filled.Apps),
    ASSISTANT("assistant", R.string.nav_assistant, Icons.Filled.Psychology),
    LOCATION("location", R.string.nav_location, Icons.Filled.LocationOn),
    SETTINGS("settings", R.string.nav_settings, Icons.Filled.Settings)
}
