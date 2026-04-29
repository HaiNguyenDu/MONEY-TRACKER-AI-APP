package com.example.moneytrackerai.core.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.moneytrackerai.R
import com.example.moneytrackerai.core.common.auth.AuthSessionExpiredViewModel
import com.example.moneytrackerai.core.common.notification.AppNotification
import com.example.moneytrackerai.core.common.notification.AppNotificationType
import com.example.moneytrackerai.feature.auth.presentation.signin.SignInRoute
import com.example.moneytrackerai.feature.auth.presentation.signup.SignUpRoute
import com.example.moneytrackerai.feature.splash.presentation.SplashRoute
import com.example.moneytrackerai.feature.wallet.presentation.add.AddWalletRoute

@Composable
fun AppNavHost(
    navController: NavHostController = rememberNavController(),
    startDestination: String = AppRoute.Splash.route,
    onShowNotification: (AppNotification) -> Unit = {},
    authSessionExpiredViewModel: AuthSessionExpiredViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val loginSuccessMessage = stringResource(id = R.string.notification_login_success)
    val sessionExpiredMessage = stringResource(id = R.string.auth_session_expired)
    val successTitle = stringResource(id = R.string.notification_success_title)
    val errorTitle = stringResource(id = R.string.notification_error_title)
    val infoTitle = stringResource(id = R.string.notification_info_title)

    LaunchedEffect(navController, authSessionExpiredViewModel) {
        authSessionExpiredViewModel.events.collect {
            onShowNotification(
                AppNotification(
                    type = AppNotificationType.Error,
                    title = errorTitle,
                    message = sessionExpiredMessage,
                )
            )
            navController.navigate(AppRoute.SignIn.route) {
                popUpTo(navController.graph.id) {
                    inclusive = true
                }
                launchSingleTop = true
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = startDestination,
    ) {
        composable(AppRoute.Splash.route) {
            SplashRoute(
                onAuthenticated = {
                    navController.navigate(AppRoute.Home.route) {
                        popUpTo(AppRoute.Splash.route) {
                            inclusive = true
                        }
                    }
                },
                onFirstWalletRequired = {
                    navController.navigate(AppRoute.AddWallet.createRoute(setupRequired = true)) {
                        popUpTo(AppRoute.Splash.route) {
                            inclusive = true
                        }
                    }
                },
                onUnauthenticated = {
                    navController.navigate(AppRoute.SignIn.route) {
                        popUpTo(AppRoute.Splash.route) {
                            inclusive = true
                        }
                    }
                },
            )
        }
        composable(AppRoute.Login.route) {
            SignInRoute(
                onNavigateToSignUp = {
                    navController.navigate(AppRoute.SignUp.route)
                },
                onForgotPassword = {
                    // Password recovery flow will be added with backend auth integration.
                },
                onShowInfoMessage = { message ->
                    onShowNotification(
                        AppNotification(
                            type = AppNotificationType.Info,
                            title = infoTitle,
                            message = context.getString(message.stringResId),
                        )
                    )
                },
                onAuthSuccess = {
                    onShowNotification(
                        AppNotification(
                            type = AppNotificationType.Success,
                            title = successTitle,
                            message = loginSuccessMessage,
                        )
                    )
                    navController.navigate(AppRoute.Home.route) {
                        popUpTo(AppRoute.SignIn.route) {
                            inclusive = true
                        }
                    }
                },
                onFirstWalletRequired = {
                    onShowNotification(
                        AppNotification(
                            type = AppNotificationType.Success,
                            title = successTitle,
                            message = loginSuccessMessage,
                        )
                    )
                    navController.navigate(AppRoute.AddWallet.createRoute(setupRequired = true)) {
                        popUpTo(AppRoute.SignIn.route) {
                            inclusive = true
                        }
                    }
                },
            )
        }
        composable(AppRoute.SignIn.route) {
            SignInRoute(
                onNavigateToSignUp = {
                    navController.navigate(AppRoute.SignUp.route)
                },
                onForgotPassword = {
                    // Password recovery flow will be added with backend auth integration.
                },
                onShowInfoMessage = { message ->
                    onShowNotification(
                        AppNotification(
                            type = AppNotificationType.Info,
                            title = infoTitle,
                            message = context.getString(message.stringResId),
                        )
                    )
                },
                onAuthSuccess = {
                    onShowNotification(
                        AppNotification(
                            type = AppNotificationType.Success,
                            title = successTitle,
                            message = loginSuccessMessage,
                        )
                    )
                    navController.navigate(AppRoute.Home.route) {
                        popUpTo(AppRoute.SignIn.route) {
                            inclusive = true
                        }
                    }
                },
                onFirstWalletRequired = {
                    onShowNotification(
                        AppNotification(
                            type = AppNotificationType.Success,
                            title = successTitle,
                            message = loginSuccessMessage,
                        )
                    )
                    navController.navigate(AppRoute.AddWallet.createRoute(setupRequired = true)) {
                        popUpTo(AppRoute.SignIn.route) {
                            inclusive = true
                        }
                    }
                },
            )
        }
        composable(AppRoute.SignUp.route) {
            SignUpRoute(
                onNavigateToSignIn = {
                    navController.popBackStack()
                },
                onShowInfoMessage = { message ->
                    onShowNotification(
                        AppNotification(
                            type = AppNotificationType.Info,
                            title = infoTitle,
                            message = context.getString(message.stringResId),
                        )
                    )
                },
                onAuthSuccess = {
                    navController.navigate(AppRoute.Home.route) {
                        popUpTo(AppRoute.SignIn.route) {
                            inclusive = true
                        }
                    }
                },
                onFirstWalletRequired = {
                    navController.navigate(AppRoute.AddWallet.createRoute(setupRequired = true)) {
                        popUpTo(AppRoute.SignIn.route) {
                            inclusive = true
                        }
                    }
                },
            )
        }
        composable(
            route = AppRoute.AddWallet.route,
            arguments = listOf(
                navArgument(AppRoute.AddWallet.SetupRequiredArg) {
                    type = NavType.StringType
                    defaultValue = "false"
                }
            ),
        ) {
            AddWalletRoute(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateToMain = {
                    navController.navigate(AppRoute.Home.route) {
                        popUpTo(AppRoute.AddWallet.route) {
                            inclusive = true
                        }
                    }
                },
                onShowNotification = onShowNotification,
            )
        }
        composable(AppRoute.Home.route) {
            HomePlaceholder()
        }
    }
}

@Composable
private fun HomePlaceholder() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = stringResource(R.string.home_title),
            style = MaterialTheme.typography.headlineMedium,
        )
        Text(
            text = stringResource(R.string.dashboard_skeleton),
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}
