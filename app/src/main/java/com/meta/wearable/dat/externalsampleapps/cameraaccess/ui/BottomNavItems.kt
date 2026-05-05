
package com.meta.wearable.dat.externalsampleapps.cameraaccess.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.vector.ImageVector


enum class BottomNavItemLocal(
    val route: String,
    val title: String,
    val icon: ImageVector,
) {
    Home(
        route = "home",
        title = "Home",
        icon = Icons.Default.Home
    ),

    Sessions(
        route = "sessions",
        title = "Sessions",
        icon = Icons.Default.History
    ),

    Settings(
        route = "config",
        title = "Config",
        icon = Icons.Default.Settings
    )
}