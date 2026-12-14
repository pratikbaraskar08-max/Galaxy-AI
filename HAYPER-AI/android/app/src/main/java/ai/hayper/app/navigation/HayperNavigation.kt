package ai.hayper.app.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import ai.hayper.app.ui.screens.DashboardScreen
import ai.hayper.app.ui.screens.FeatureScreen
import ai.hayper.app.ui.screens.SignInScreen

private object Routes {
    const val SignIn = "sign-in"
    const val Dashboard = "dashboard"
    const val Feature = "feature/{featureId}"
    const val FeatureArgument = "featureId"
}

@Composable
fun HayperNavigation() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Routes.SignIn
    ) {
        composable(Routes.SignIn) {
            SignInScreen(
                onPreviewDashboard = {
                    navController.navigate(Routes.Dashboard) {
                        popUpTo(Routes.SignIn) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(Routes.Dashboard) {
            DashboardScreen(
                onOpenFeature = { featureId ->
                    navController.navigate("feature/$featureId")
                },
                onSignOut = {
                    navController.navigate(Routes.SignIn) {
                        popUpTo(Routes.Dashboard) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(
            route = Routes.Feature,
            arguments = listOf(navArgument(Routes.FeatureArgument) {
                type = NavType.StringType
            })
        ) { entry ->
            FeatureScreen(
                featureId = entry.arguments?.getString(Routes.FeatureArgument).orEmpty(),
                onBack = { navController.popBackStack() }
            )
        }
    }
}
