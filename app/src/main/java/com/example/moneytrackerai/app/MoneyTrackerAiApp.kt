package com.example.moneytrackerai.app

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.moneytrackerai.R
import com.example.moneytrackerai.core.common.notification.AppNotificationViewModel
import com.example.moneytrackerai.core.designsystem.MtTheme
import com.example.moneytrackerai.core.locale.AppLocaleManager
import com.example.moneytrackerai.core.navigation.AppNavHost
import com.example.moneytrackerai.core.navigation.AppRoute
import com.example.moneytrackerai.shared.component.AppNotificationHost
import com.example.moneytrackerai.shared.component.CoinyBottomNavigationBar

@Composable
fun MoneyTrackerAiApp(
    notificationViewModel: AppNotificationViewModel = hiltViewModel(),
    appSettingsViewModel: AppSettingsViewModel = hiltViewModel(),
    appLocationViewModel: AppLocationViewModel = hiltViewModel(),
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val appSettings by appSettingsViewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var locationPermissionRequested by rememberSaveable { mutableStateOf(false) }
    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) { permissions ->
        appLocationViewModel.onPermissionResult(
            granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true,
        )
    }

    LaunchedEffect(context, appSettings.language) {
        AppLocaleManager.applyLanguage(context, appSettings.language)
    }

    LaunchedEffect(currentRoute) {
        if (currentRoute.shouldShowBottomBar()) {
            val hasLocationPermission =
                ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
                    PackageManager.PERMISSION_GRANTED ||
                    ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) ==
                    PackageManager.PERMISSION_GRANTED
            if (hasLocationPermission) {
                appLocationViewModel.refreshPermissionState()
            } else if (!locationPermissionRequested) {
                locationPermissionRequested = true
                locationPermissionLauncher.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION,
                    )
                )
            }
        }
    }

    MtTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                AppNavHost(
                    navController = navController,
                    onShowNotification = notificationViewModel::show,
                )
                AnimatedVisibility(
                    visible = currentRoute.shouldShowBottomBar(),
                    enter = fadeIn() + slideInVertically(initialOffsetY = { it / 2 }),
                    exit = fadeOut() + slideOutVertically(targetOffsetY = { it / 2 }),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(horizontal = 24.dp)
                        .padding(bottom = 12.dp),
                ) {
                    CoinyBottomNavigationBar(
                        selectedRoute = currentRoute,
                        onHomeClick = { navController.navigateBottomTab(AppRoute.Home.route) },
                        onWalletClick = { navController.navigateBottomTab(AppRoute.Transactions.createRoute()) },
                        onTransactionsClick = { navController.navigateBottomTab(AppRoute.Budget.route) },
                        onProfileClick = { navController.navigateBottomTab(AppRoute.Profile.route) },
                        onAiChatClick = {
                            navController.navigate(AppRoute.AiChat.createRoute()) {
                                launchSingleTop = true
                            }
                        },
                        homeContentDescription = stringResource(R.string.nav_home),
                        walletContentDescription = stringResource(R.string.nav_transactions),
                        transactionsContentDescription = stringResource(R.string.nav_budget),
                        profileContentDescription = stringResource(R.string.nav_profile),
                        aiChatContentDescription = stringResource(R.string.nav_ai_chat),
                    )
                }
                AppNotificationHost(
                    notifications = notificationViewModel.notifications,
                    modifier = Modifier.align(Alignment.TopCenter),
                )
            }
        }
    }
}

private fun String?.shouldShowBottomBar(): Boolean {
    return this in MainBottomRoutes
}

private fun NavHostController.navigateBottomTab(route: String) {
    navigate(route) {
        popUpTo(AppRoute.Home.route) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}

private val MainBottomRoutes = setOf(
    AppRoute.Home.route,
    AppRoute.Transactions.route,
    AppRoute.Budget.route,
    AppRoute.Profile.route,
)
