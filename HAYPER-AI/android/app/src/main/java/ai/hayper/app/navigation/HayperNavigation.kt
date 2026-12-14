package ai.hayper.app.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import android.net.Uri
import ai.hayper.app.data.AuthFlowEvents
import ai.hayper.app.data.HayperSupabase
import ai.hayper.app.ui.screens.DashboardScreen
import ai.hayper.app.ui.screens.FeatureScreen
import ai.hayper.app.ui.screens.PasswordRecoveryScreen
import ai.hayper.app.ui.screens.SignInScreen
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.Google
import io.github.jan.supabase.auth.providers.builtin.Email
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

private object Routes {
    const val SignIn = "sign-in"
    const val Dashboard = "dashboard"
    const val PasswordRecovery = "password-recovery"
    const val Feature = "feature/{featureId}?prompt={prompt}"
    const val FeatureArgument = "featureId"
}

@Composable
fun HayperNavigation() {
    val context = LocalContext.current.applicationContext
    val supabase = remember(context) { HayperSupabase.client(context) }
    val navController = rememberNavController()
    val scope = rememberCoroutineScope()
    val authStatus by supabase.auth.sessionStatus.collectAsState()
    val recoveryPending by AuthFlowEvents.passwordRecoveryPending.collectAsState()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    var authReady by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var feedback by remember { mutableStateOf<String?>(null) }
    var isError by remember { mutableStateOf(false) }

    fun showError(error: Exception) {
        feedback = when {
            error.message?.contains("Invalid login credentials", ignoreCase = true) == true ->
                "Email or password is incorrect."
            error.message?.contains("already registered", ignoreCase = true) == true ->
                "This email is already registered. Please sign in."
            error.message?.contains("weak_password", ignoreCase = true) == true ->
                "Choose a stronger password."
            else -> "Authentication failed. Check your connection and account details, then try again."
        }
        isError = true
    }

    LaunchedEffect(supabase) {
        try {
            supabase.auth.awaitInitialization()
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            feedback = "Could not restore your sign-in session. Please check your connection and sign in again."
            isError = true
        } finally {
            authReady = true
        }
    }

    LaunchedEffect(authReady, authStatus, currentRoute, recoveryPending) {
        if (!authReady) return@LaunchedEffect
        val authenticated = supabase.auth.currentSessionOrNull() != null
        when {
            authenticated && recoveryPending && currentRoute != Routes.PasswordRecovery -> {
                navController.navigate(Routes.PasswordRecovery) {
                    popUpTo(navController.graph.id) { inclusive = true }
                    launchSingleTop = true
                }
            }
            authenticated && !recoveryPending &&
                (currentRoute == Routes.SignIn || currentRoute == Routes.PasswordRecovery) -> {
                navController.navigate(Routes.Dashboard) {
                    popUpTo(navController.graph.id) { inclusive = true }
                    launchSingleTop = true
                }
            }
            !authenticated && currentRoute != null && currentRoute != Routes.SignIn -> {
                navController.navigate(Routes.SignIn) {
                    popUpTo(navController.graph.id) { inclusive = true }
                    launchSingleTop = true
                }
            }
        }
    }

    NavHost(navController = navController, startDestination = Routes.SignIn) {
        composable(Routes.SignIn) {
            SignInScreen(
                isLoading = isLoading || !authReady,
                feedback = feedback,
                isError = isError,
                onSignIn = { email, password ->
                    scope.launch {
                        isLoading = true
                        feedback = null
                        try {
                            supabase.auth.signInWith(Email) {
                                this.email = email
                                this.password = password
                            }
                            if (supabase.auth.currentSessionOrNull() == null) {
                                feedback = "Please verify your email, then sign in."
                                isError = false
                            }
                        } catch (error: CancellationException) {
                            throw error
                        } catch (error: Exception) {
                            showError(error)
                        } finally {
                            isLoading = false
                        }
                    }
                },
                onSignUp = { email, password ->
                    scope.launch {
                        isLoading = true
                        feedback = null
                        try {
                            supabase.auth.signUpWith(Email, redirectUrl = HayperSupabase.REDIRECT_URL) {
                                this.email = email
                                this.password = password
                            }
                            if (supabase.auth.currentSessionOrNull() == null) {
                                feedback = "Account request received. Check your email to verify the account before signing in."
                                isError = false
                            }
                        } catch (error: CancellationException) {
                            throw error
                        } catch (error: Exception) {
                            showError(error)
                        } finally {
                            isLoading = false
                        }
                    }
                },
                onGoogleSignIn = {
                    scope.launch {
                        isLoading = true
                        feedback = null
                        try {
                            supabase.auth.signInWith(Google)
                        } catch (error: CancellationException) {
                            throw error
                        } catch (error: Exception) {
                            showError(error)
                        } finally {
                            isLoading = false
                        }
                    }
                },
                onForgotPassword = { email ->
                    scope.launch {
                        isLoading = true
                        feedback = null
                        try {
                            supabase.auth.resetPasswordForEmail(
                                email,
                                redirectUrl = HayperSupabase.PASSWORD_RECOVERY_REDIRECT_URL
                            )
                            feedback = "If this email is registered, a password reset link has been sent."
                            isError = false
                        } catch (error: CancellationException) {
                            throw error
                        } catch (error: Exception) {
                            showError(error)
                        } finally {
                            isLoading = false
                        }
                    }
                }
            )
        }

        composable(Routes.PasswordRecovery) {
            PasswordRecoveryScreen(
                isLoading = isLoading,
                feedback = feedback,
                isError = isError,
                onUpdatePassword = { newPassword ->
                    scope.launch {
                        isLoading = true
                        feedback = null
                        try {
                            supabase.auth.updateUser { password = newPassword }
                            AuthFlowEvents.clearPasswordRecovery(context)
                            feedback = "Password updated successfully."
                            isError = false
                        } catch (error: CancellationException) {
                            throw error
                        } catch (error: Exception) {
                            showError(error)
                        } finally {
                            isLoading = false
                        }
                    }
                }
            )
        }

        composable(Routes.Dashboard) {
            if (supabase.auth.currentSessionOrNull() != null && !recoveryPending) {
                DashboardScreen(
                    onOpenFeature = { featureId, prompt -> navController.navigate("feature/$featureId?prompt=${Uri.encode(prompt)}") },
                    onSignOut = {
                        scope.launch {
                            try {
                                supabase.auth.signOut()
                            } catch (error: CancellationException) {
                                throw error
                            } catch (error: Exception) {
                                showError(error)
                            }
                        }
                    }
                )
            } else {
                Box(Modifier.fillMaxSize())
            }
        }

        composable(
            route = Routes.Feature,
            arguments = listOf(navArgument(Routes.FeatureArgument) {
                type = NavType.StringType
            }, navArgument("prompt") {
                type = NavType.StringType
                nullable = true
                defaultValue = ""
            })
        ) { entry ->
            if (supabase.auth.currentSessionOrNull() != null && !recoveryPending) {
                FeatureScreen(
                    featureId = entry.arguments?.getString(Routes.FeatureArgument).orEmpty(),
                    initialPrompt = entry.arguments?.getString("prompt").orEmpty(),
                    getAccessToken = { supabase.auth.currentSessionOrNull()?.accessToken },
                    onBack = { navController.popBackStack() }
                )
            } else {
                Box(Modifier.fillMaxSize())
            }
        }
    }
}
