package com.example.calmpulse.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.calmpulse.ui.views.CalmDownScreenVM
import com.example.calmpulse.ui.views.HomeScreen
import com.example.calmpulse.ui.views.LocationSelectScreenVm
import com.example.calmpulse.ui.views.PrivacyInfoScreen
import com.example.calmpulse.ui.views.SettingsScreenRoute
import com.example.calmpulse.viewmodel.CalmPulseViewModel

/** Routes of the app: the main screen and the quiet mode screen (no bottom navigation, see ADR-003). */
object Routes {
    const val HOME = "home"
    const val CALM_DOWN = "calm_down"

    const val SELECT_LOCATION = "select location"
    const val SETTINGS = "settings"
    const val PRIVACY_INFO = "privacy_info"
}

@Composable
fun CalmPulseNavHost(
    viewModel: CalmPulseViewModel,
    navController: NavHostController = rememberNavController(),
) {
    NavHost(navController = navController, startDestination = Routes.HOME) {
        composable(Routes.HOME) {
            HomeScreen(
                viewModel = viewModel,
                // launchSingleTop: a double tap must not stack two quiet mode screens.
                onCalmMeDown = {
                    navController.navigate(Routes.CALM_DOWN) { launchSingleTop = true }
                },

                onFeelUnwellHere = {
                    navController.navigate(Routes.SELECT_LOCATION) {launchSingleTop = true}
                },

                onOpenSettings = {
                    navController.navigate(Routes.SETTINGS) { launchSingleTop = true }
                }
            )
        }
        composable(Routes.CALM_DOWN) {
            // Pop *to Home* instead of "pop one screen": repeated taps then do nothing once we are on Home,
            // so the back stack can never become empty (which left a blank window).
            CalmDownScreenVM(
                viewModel = viewModel,
                onBack = {
                    viewModel.stopBreathing() // do not keep counting in the background after leaving the screen
                    viewModel.stopSoothing()
                    viewModel.nextCalmingMessage() // a different text on the next visit
                    navController.popBackStack(Routes.HOME, inclusive = false)
                }
            )
        }

        composable(Routes.SELECT_LOCATION) {
            LocationSelectScreenVm(
                viewModel = viewModel,
                onBack = {
                    navController.popBackStack(Routes.HOME, inclusive = false)
                }
            )
        }

        composable(Routes.SETTINGS) {
            SettingsScreenRoute(
                onOpenPrivacy = { navController.navigate(Routes.PRIVACY_INFO) { launchSingleTop = true } },
                onBack = { navController.popBackStack(Routes.HOME, inclusive = false) }
            )
        }

        composable(Routes.PRIVACY_INFO) {
            // Back goes to Settings (where the user came from); repeated taps do nothing once there.
            PrivacyInfoScreen(onBack = { navController.popBackStack(Routes.SETTINGS, inclusive = false) })
        }
    }
}
