package com.example.itinera.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.itinera.presentation.screens.AppShellScreen
import com.example.itinera.presentation.screens.AuthScreen
import com.example.itinera.presentation.screens.DestinationDetailScreen
import com.example.itinera.presentation.screens.ItineraryResultScreen
import com.example.itinera.presentation.screens.JourneyWelcomeScreen
import com.example.itinera.presentation.screens.PlannerPreferencesScreen
import com.example.itinera.presentation.screens.RegistrationScreen
import com.example.itinera.presentation.screens.SplashScreen
import com.example.itinera.presentation.viewmodel.PlannerViewModel
import com.example.itinera.presentation.viewmodel.ThemeViewModel

sealed class Screen(val route: String) {
    data object Splash : Screen("splash")
    data object Auth : Screen("auth")
    data object Registration : Screen("registration")
    data object JourneyWelcome : Screen("journey_welcome")
    data object App : Screen("app")
    data object PlannerPreferences : Screen("planner_preferences")
    data object ItineraryResult : Screen("itinerary_result")
    data object Notifications : Screen("notifications")
    data object Destination : Screen("destination/{destinationId}") {
        fun createRoute(destinationId: String) = "destination/$destinationId"
    }
}

@Composable
fun AppNavigation(themeViewModel: ThemeViewModel) {
    val navController = rememberNavController()
    val plannerViewModel: PlannerViewModel = viewModel()
    val uiState by themeViewModel.uiState.collectAsState()

    fun redirectToAuth() {
        navController.navigate(Screen.Auth.route) {
            popUpTo(0) { inclusive = true }
            launchSingleTop = true
        }
    }

    NavHost(navController = navController, startDestination = Screen.Splash.route) {
        composable(Screen.Splash.route) {
            SplashScreen(
                destination = themeViewModel.destinationTheme,
                onFinished = {
                    val nextRoute = if (uiState.isAuthenticated) Screen.App.route else Screen.Auth.route
                    navController.navigate(nextRoute) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Auth.route) {
            if (uiState.isAuthenticated) {
                RedirectEffect {
                    navController.navigate(Screen.App.route) {
                        popUpTo(0) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            } else {
                AuthScreen(
                    themeViewModel = themeViewModel,
                    onAuthenticated = {
                        navController.navigate(Screen.JourneyWelcome.route) {
                            popUpTo(Screen.Auth.route) { inclusive = true }
                        }
                    },
                    onNavigateToRegistration = {
                        navController.navigate(Screen.Registration.route)
                    }
                )
            }
        }

        composable(Screen.Registration.route) {
            if (uiState.isAuthenticated) {
                RedirectEffect {
                    navController.navigate(Screen.App.route) {
                        popUpTo(0) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            } else {
                RegistrationScreen(
                    themeViewModel = themeViewModel,
                    onAuthenticated = {
                        navController.navigate(Screen.JourneyWelcome.route) {
                            popUpTo(Screen.Registration.route) { inclusive = true }
                        }
                    },
                    onNavigateToSignIn = {
                        navController.navigate(Screen.Auth.route) {
                            popUpTo(Screen.Registration.route) { inclusive = true }
                        }
                    }
                )
            }
        }

        composable(Screen.JourneyWelcome.route) {
            ProtectedRoute(
                authResolved = uiState.authResolved,
                isAuthenticated = uiState.isAuthenticated,
                onUnauthenticated = ::redirectToAuth
            ) {
                JourneyWelcomeScreen(
                    onFinished = {
                        navController.navigate(Screen.App.route) {
                            popUpTo(Screen.JourneyWelcome.route) { inclusive = true }
                        }
                    }
                )
            }
        }

        composable(Screen.App.route) {
            ProtectedRoute(
                authResolved = uiState.authResolved,
                isAuthenticated = uiState.isAuthenticated,
                onUnauthenticated = ::redirectToAuth
            ) {
                AppShellScreen(
                    themeViewModel = themeViewModel,
                    plannerViewModel = plannerViewModel,
                    onOpenDestination = { id -> navController.navigate(Screen.Destination.createRoute(id)) },
                    onLaunchPlanner = {
                        plannerViewModel.resetWizard()
                        navController.navigate(Screen.PlannerPreferences.route)
                    },
                    onLaunchItineraryResult = {
                        navController.navigate(Screen.ItineraryResult.route)
                    },
                    onLogout = {
                        themeViewModel.logout()
                        redirectToAuth()
                    },
                    onOpenNotifications = {
                        navController.navigate(Screen.Notifications.route)
                    }
                )
            }
        }

        composable(Screen.PlannerPreferences.route) {
            ProtectedRoute(
                authResolved = uiState.authResolved,
                isAuthenticated = uiState.isAuthenticated,
                onUnauthenticated = ::redirectToAuth
            ) {
                PlannerPreferencesScreen(
                    viewModel = plannerViewModel,
                    onGenerateComplete = {
                        navController.navigate(Screen.ItineraryResult.route)
                    }
                )
            }
        }

        composable(Screen.Notifications.route) {
            ProtectedRoute(
                authResolved = uiState.authResolved,
                isAuthenticated = uiState.isAuthenticated,
                onUnauthenticated = ::redirectToAuth
            ) {
                com.example.itinera.presentation.screens.NotificationScreen(
                    onBack = { navController.popBackStack() }
                )
            }
        }

        composable(Screen.ItineraryResult.route) {
            ProtectedRoute(
                authResolved = uiState.authResolved,
                isAuthenticated = uiState.isAuthenticated,
                onUnauthenticated = ::redirectToAuth
            ) {
                ItineraryResultScreen(
                    viewModel = plannerViewModel,
                    onBack = { navController.popBackStack() }
                )
            }
        }

        composable(
            route = Screen.Destination.route,
            arguments = listOf(navArgument("destinationId") { type = NavType.StringType })
        ) { backStackEntry ->
            ProtectedRoute(
                authResolved = uiState.authResolved,
                isAuthenticated = uiState.isAuthenticated,
                onUnauthenticated = ::redirectToAuth
            ) {
                DestinationDetailScreen(
                    themeViewModel = themeViewModel,
                    destinationId = backStackEntry.arguments?.getString("destinationId").orEmpty(),
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}

@Composable
private fun ProtectedRoute(
    authResolved: Boolean,
    isAuthenticated: Boolean,
    onUnauthenticated: () -> Unit,
    content: @Composable () -> Unit
) {
    when {
        !authResolved -> AuthLoadingState()
        isAuthenticated -> content()
        else -> RedirectEffect(onRedirect = onUnauthenticated)
    }
}

@Composable
private fun RedirectEffect(onRedirect: () -> Unit) {
    LaunchedEffect(Unit) {
        onRedirect()
    }
    AuthLoadingState()
}

@Composable
private fun AuthLoadingState() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator()
    }
}
