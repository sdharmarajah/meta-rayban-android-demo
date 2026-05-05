package com.meta.wearable.dat.externalsampleapps.cameraaccess.ui


import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.meta.wearable.dat.core.types.Permission
import com.meta.wearable.dat.core.types.PermissionStatus
import com.meta.wearable.dat.externalsampleapps.cameraaccess.ui.sessions.SessionDetailScreen
import com.meta.wearable.dat.externalsampleapps.cameraaccess.ui.sessions.SessionsListScreen
import com.meta.wearable.dat.externalsampleapps.cameraaccess.wearables.WearablesViewModel

@Composable
fun RayBanNavGraph(
    viewModel: WearablesViewModel,
    onRequestWearablesPermission: suspend (Permission) -> PermissionStatus,
    modifier: Modifier = Modifier,
    navController: androidx.navigation.NavHostController,
) {

    NavHost(
        navController = navController,
        startDestination = BottomNavItemLocal.Home.route,
        modifier = modifier
    ) {

        composable(BottomNavItemLocal.Sessions.route) {
            SessionsListScreen(navController = navController)
        }

        composable(BottomNavItemLocal.Home.route) {
            CameraAccessScaffold(
                viewModel = viewModel,
                onRequestWearablesPermission = onRequestWearablesPermission
            )
        }

        composable(BottomNavItemLocal.Settings.route) {
            ConfigScreen(navController = navController)
        }

        composable(
            "session_detail/{sessionId}",
            arguments = listOf(navArgument("sessionId") { type = NavType.StringType })
        ) { backStackEntry ->
            val sessionId = backStackEntry.arguments?.getString("sessionId") ?: return@composable
            SessionDetailScreen(
                navController = navController,
                sessionId = sessionId
            )
        }
    }
}