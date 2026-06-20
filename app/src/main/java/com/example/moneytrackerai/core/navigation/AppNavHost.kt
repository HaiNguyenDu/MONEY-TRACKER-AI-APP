package com.example.moneytrackerai.core.navigation

import android.net.Uri
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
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
import com.example.moneytrackerai.core.common.result.AppError
import com.example.moneytrackerai.feature.ai_chat.presentation.AiChatRoute
import com.example.moneytrackerai.feature.budget_report.presentation.add.AddBudgetRoute
import com.example.moneytrackerai.feature.budget_report.presentation.detail.BudgetDetailRoute
import com.example.moneytrackerai.feature.auth.presentation.signin.SignInRoute
import com.example.moneytrackerai.feature.auth.presentation.signup.SignUpRoute
import com.example.moneytrackerai.feature.budget_report.presentation.BudgetRoute
import com.example.moneytrackerai.feature.home.presentation.HomeRoute
import com.example.moneytrackerai.feature.profile.presentation.ProfileRoute
import com.example.moneytrackerai.feature.report.presentation.full.FullReportRoute
import com.example.moneytrackerai.feature.settings.presentation.language.LanguageSelectionRoute
import com.example.moneytrackerai.feature.splash.presentation.SplashRoute
import com.example.moneytrackerai.feature.transaction.presentation.TransactionsRoute
import com.example.moneytrackerai.feature.transaction.presentation.add.AddTransactionRoute
import com.example.moneytrackerai.feature.transaction.presentation.detail.TransactionDetailRoute
import com.example.moneytrackerai.feature.wallet.presentation.WalletDetailRoute
import com.example.moneytrackerai.feature.wallet.presentation.WalletListRoute
import com.example.moneytrackerai.feature.wallet.presentation.add_edit.AddEditWalletRoute
import com.example.moneytrackerai.feature.wallet.presentation.add_edit.WalletFormMode
import com.example.moneytrackerai.feature.wallet.presentation.add.AddWalletRoute
import com.example.moneytrackerai.shared.component.image.ImageSourcePickerHost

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
                onLanguageSelectionRequired = {
                    navController.navigate(AppRoute.LanguageSelection.route) {
                        popUpTo(AppRoute.Splash.route) {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                },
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
        composable(AppRoute.LanguageSelection.route) {
            LanguageSelectionRoute(
                onContinueToApp = {
                    navController.navigate(AppRoute.Splash.route) {
                        popUpTo(AppRoute.LanguageSelection.route) {
                            inclusive = true
                        }
                        launchSingleTop = true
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
            var showImageSourcePicker by rememberSaveable { mutableStateOf(false) }
            HomeRoute(
                onNavigateToNotifications = {
                    // Notifications screen will be wired when that feature exists.
                },
                onNavigateToWallets = {
                    navController.navigate(AppRoute.WalletList.route) {
                        launchSingleTop = true
                    }
                },
                onNavigateToAddTransaction = {
                    navController.navigate(AppRoute.AddTransaction.createRoute()) {
                        launchSingleTop = true
                    }
                },
                onNavigateToScanBill = {
                    showImageSourcePicker = true
                },
                onNavigateToAiChat = {
                    navController.navigate(AppRoute.AiChat.createRoute()) {
                        launchSingleTop = true
                    }
                },
                onNavigateToReports = {
                    navController.navigate(AppRoute.FullReport.route) {
                        launchSingleTop = true
                    }
                },
                onNavigateToTransactionDetail = {
                    navController.navigate(AppRoute.TransactionDetail.createRoute(it))
                },
                onNavigateToMap = {
                    // Map route is not implemented yet.
                },
            )
            ImageSourcePickerHost(
                visible = showImageSourcePicker,
                onDismiss = { showImageSourcePicker = false },
                onImageSelected = { uri ->
                    navController.navigate(AppRoute.AiChat.createRoute(pendingImageUri = uri.toString())) {
                        launchSingleTop = true
                    }
                },
                onError = { pickerError ->
                    onShowNotification(
                        AppNotification(
                            type = AppNotificationType.Error,
                            title = errorTitle,
                            message = context.getString(pickerError.messageResId),
                        )
                    )
                },
            )
        }
        composable(
            route = AppRoute.WalletList.route,
            enterTransition = {
                fadeIn(animationSpec = tween(260)) +
                    slideIntoContainer(
                        AnimatedContentTransitionScope.SlideDirection.Left,
                        animationSpec = tween(300),
                    )
            },
            exitTransition = {
                fadeOut(animationSpec = tween(180))
            },
            popEnterTransition = {
                fadeIn(animationSpec = tween(220))
            },
            popExitTransition = {
                fadeOut(animationSpec = tween(180)) +
                    slideOutOfContainer(
                        AnimatedContentTransitionScope.SlideDirection.Right,
                        animationSpec = tween(240),
                    )
            },
        ) {
            WalletListRoute(
                onBackClick = {
                    navController.popBackStack()
                },
                onNavigateToAddWallet = {
                    navController.navigate(AppRoute.AddWallet.createRoute(setupRequired = false))
                },
                onNavigateToWalletDetail = { walletId ->
                    navController.navigate(AppRoute.WalletDetail.createRoute(walletId))
                },
            )
        }
        composable(
            route = AppRoute.WalletDetail.route,
            arguments = listOf(
                navArgument(AppRoute.WalletDetail.WalletIdArg) {
                    type = NavType.StringType
                }
            ),
            enterTransition = {
                fadeIn(animationSpec = tween(260)) +
                    slideIntoContainer(
                        AnimatedContentTransitionScope.SlideDirection.Left,
                        animationSpec = tween(300),
                    )
            },
            popExitTransition = {
                fadeOut(animationSpec = tween(180)) +
                    slideOutOfContainer(
                        AnimatedContentTransitionScope.SlideDirection.Right,
                        animationSpec = tween(240),
                    )
            },
        ) { backStackEntry ->
            WalletDetailRoute(
                walletId = backStackEntry.arguments
                    ?.getString(AppRoute.WalletDetail.WalletIdArg)
                    .orEmpty(),
                onBackClick = {
                    navController.popBackStack()
                },
                onNavigateToEditWallet = { walletId ->
                    navController.navigate(AppRoute.EditWallet.createRoute(walletId))
                },
                onNavigateToAddIncome = { walletId ->
                    navController.navigate(AppRoute.AddTransaction.createRoute(type = "income", walletId = walletId))
                },
                onNavigateToAddExpense = { walletId ->
                    navController.navigate(AppRoute.AddTransaction.createRoute(type = "expense", walletId = walletId))
                },
                onNavigateToTransfer = { walletId ->
                    navController.navigate(AppRoute.AddTransaction.createRoute(type = "transfer", walletId = walletId))
                },
                onNavigateToWalletReport = {
                    navController.navigate(AppRoute.FullReport.route) {
                        launchSingleTop = true
                    }
                },
                onNavigateToTransactionDetail = {
                    navController.navigate(AppRoute.TransactionDetail.createRoute(it))
                },
                onNavigateToAllWalletTransactions = { walletId ->
                    navController.navigate(AppRoute.Transactions.createRoute(walletId = walletId)) {
                        launchSingleTop = true
                    }
                },
                onNavigateToAiChat = {
                    navController.navigate(AppRoute.AiChat.createRoute()) {
                        launchSingleTop = true
                    }
                },
                onShowNotification = onShowNotification,
            )
        }
        composable(
            route = AppRoute.EditWallet.route,
            arguments = listOf(
                navArgument(AppRoute.EditWallet.WalletIdArg) {
                    type = NavType.StringType
                }
            ),
            enterTransition = {
                fadeIn(animationSpec = tween(260)) +
                    slideIntoContainer(
                        AnimatedContentTransitionScope.SlideDirection.Left,
                        animationSpec = tween(300),
                    )
            },
            popExitTransition = {
                fadeOut(animationSpec = tween(180)) +
                    slideOutOfContainer(
                        AnimatedContentTransitionScope.SlideDirection.Right,
                        animationSpec = tween(240),
                    )
            },
        ) { backStackEntry ->
            AddEditWalletRoute(
                walletId = backStackEntry.arguments
                    ?.getString(AppRoute.EditWallet.WalletIdArg)
                    .orEmpty(),
                mode = WalletFormMode.Edit,
                onBackClick = {
                    navController.popBackStack()
                },
                onWalletSaved = {
                    navController.popBackStack()
                },
                onWalletDeleted = {
                    navController.popBackStack(AppRoute.WalletList.route, inclusive = false)
                },
                onShowNotification = onShowNotification,
            )
        }
        composable(AppRoute.Wallet.route) {
            MainPlaceholder(
                title = stringResource(R.string.wallet_title),
                description = stringResource(R.string.wallet_skeleton),
            )
        }
        composable(
            route = AppRoute.Transactions.route,
            arguments = listOf(
                navArgument(AppRoute.Transactions.WalletIdArg) {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            ),
        ) {
            TransactionsRoute(
                onNavigateToAddTransaction = {
                    navController.navigate(AppRoute.AddTransaction.createRoute())
                },
                onNavigateToTransactionDetail = {
                    navController.navigate(AppRoute.TransactionDetail.createRoute(it))
                },
                onOpenFilterSheet = {
                    // Transaction filter sheet will be wired when wallet/category pickers are ready.
                },
                onOpenWalletFilter = {
                    // Wallet filter sheet will be wired when filter UI is implemented.
                },
                onOpenCategoryFilter = {
                    // Category filter sheet will be wired when filter UI is implemented.
                },
                onOpenDatePicker = {
                    // Date filter picker will be wired when reusable date filters are ready.
                },
                onOpenPeriodPicker = {
                    // Compact previous/next month selector is active; full period picker can be wired later.
                },
                onNavigateToAiChat = {
                    navController.navigate(AppRoute.AiChat.createRoute()) {
                        launchSingleTop = true
                    }
                },
                onShowError = { error ->
                    onShowNotification(
                        AppNotification(
                            type = AppNotificationType.Error,
                            title = errorTitle,
                            message = error.toDisplayMessage(context),
                        )
                    )
                },
            )
        }
        composable(
            route = AppRoute.AddTransaction.route,
            arguments = listOf(
                navArgument(AppRoute.AddTransaction.TypeArg) {
                    type = NavType.StringType
                    defaultValue = "expense"
                },
                navArgument(AppRoute.AddTransaction.WalletIdArg) {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            ),
            enterTransition = {
                fadeIn(animationSpec = tween(260)) +
                    slideIntoContainer(
                        AnimatedContentTransitionScope.SlideDirection.Up,
                        animationSpec = tween(300),
                    )
            },
            popExitTransition = {
                fadeOut(animationSpec = tween(180)) +
                    slideOutOfContainer(
                        AnimatedContentTransitionScope.SlideDirection.Down,
                        animationSpec = tween(240),
                    )
            },
        ) {
            var showImageSourcePicker by rememberSaveable { mutableStateOf(false) }
            val transactionSavedMessage = stringResource(id = R.string.notification_transaction_created)
            AddTransactionRoute(
                onBackClick = {
                    navController.popBackStack()
                },
                onTransactionSaved = {
                    navController.popBackStack()
                },
                onOpenCurrencyPicker = {
                    // Currency picker can be upgraded when multi-currency selection is implemented.
                },
                onOpenAttachmentOptions = {
                    showImageSourcePicker = true
                },
                onOpenLocationPicker = {
                    // Location picker will be wired when location/place feature is implemented.
                },
                onShowSuccess = {
                    onShowNotification(
                        AppNotification(
                            type = AppNotificationType.Success,
                            title = successTitle,
                            message = transactionSavedMessage,
                        )
                    )
                },
                onShowError = { error ->
                    onShowNotification(
                        AppNotification(
                            type = AppNotificationType.Error,
                            title = errorTitle,
                            message = error.toDisplayMessage(context),
                        )
                    )
                },
            )
            ImageSourcePickerHost(
                visible = showImageSourcePicker,
                onDismiss = { showImageSourcePicker = false },
                onImageSelected = { uri ->
                    navController.navigate(AppRoute.AiChat.createRoute(pendingImageUri = uri.toString())) {
                        launchSingleTop = true
                    }
                },
                onError = { pickerError ->
                    onShowNotification(
                        AppNotification(
                            type = AppNotificationType.Error,
                            title = errorTitle,
                            message = context.getString(pickerError.messageResId),
                        )
                    )
                },
            )
        }
        composable(
            route = AppRoute.TransactionDetail.route,
            arguments = listOf(
                navArgument(AppRoute.TransactionDetail.TransactionIdArg) {
                    type = NavType.StringType
                }
            ),
            enterTransition = {
                fadeIn(animationSpec = tween(260)) +
                    slideIntoContainer(
                        AnimatedContentTransitionScope.SlideDirection.Left,
                        animationSpec = tween(300),
                    )
            },
            popExitTransition = {
                fadeOut(animationSpec = tween(180)) +
                    slideOutOfContainer(
                        AnimatedContentTransitionScope.SlideDirection.Right,
                        animationSpec = tween(240),
                    )
            },
        ) {
            TransactionDetailRoute(
                onBackClick = {
                    navController.popBackStack()
                },
                onEditClick = {
                    navController.navigate(AppRoute.EditTransaction.createRoute(it))
                },
                onAskAiClick = {
                    navController.navigate(AppRoute.AiChat.createRoute()) {
                        launchSingleTop = true
                    }
                },
                onDeleted = {
                    navController.popBackStack()
                },
                onShowNotification = onShowNotification,
            )
        }
        composable(
            route = AppRoute.EditTransaction.route,
            arguments = listOf(
                navArgument(AppRoute.EditTransaction.TransactionIdArg) {
                    type = NavType.StringType
                }
            ),
            enterTransition = {
                fadeIn(animationSpec = tween(260)) +
                    slideIntoContainer(
                        AnimatedContentTransitionScope.SlideDirection.Left,
                        animationSpec = tween(300),
                    )
            },
            popExitTransition = {
                fadeOut(animationSpec = tween(180)) +
                    slideOutOfContainer(
                        AnimatedContentTransitionScope.SlideDirection.Right,
                        animationSpec = tween(240),
                    )
            },
        ) {
            var showImageSourcePicker by rememberSaveable { mutableStateOf(false) }
            val transactionUpdatedMessage = stringResource(id = R.string.notification_transaction_updated)
            AddTransactionRoute(
                onBackClick = {
                    navController.popBackStack()
                },
                onTransactionSaved = {
                    navController.popBackStack()
                },
                onNavigateToTransactionDetail = { transactionId ->
                    navController.navigate(AppRoute.TransactionDetail.createRoute(transactionId)) {
                        popUpTo(AppRoute.TransactionDetail.route) {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                },
                onOpenCurrencyPicker = {
                    // Currency picker can be upgraded when multi-currency selection is implemented.
                },
                onOpenAttachmentOptions = {
                    showImageSourcePicker = true
                },
                onOpenLocationPicker = {
                    // Location picker will be wired when location/place feature is implemented.
                },
                onShowSuccess = {
                    onShowNotification(
                        AppNotification(
                            type = AppNotificationType.Success,
                            title = successTitle,
                            message = transactionUpdatedMessage,
                        )
                    )
                },
                onShowError = { error ->
                    onShowNotification(
                        AppNotification(
                            type = AppNotificationType.Error,
                            title = errorTitle,
                            message = error.toDisplayMessage(context),
                        )
                    )
                },
            )
            ImageSourcePickerHost(
                visible = showImageSourcePicker,
                onDismiss = { showImageSourcePicker = false },
                onImageSelected = { uri ->
                    navController.navigate(AppRoute.AiChat.createRoute(pendingImageUri = uri.toString())) {
                        launchSingleTop = true
                    }
                },
                onError = { pickerError ->
                    onShowNotification(
                        AppNotification(
                            type = AppNotificationType.Error,
                            title = errorTitle,
                            message = context.getString(pickerError.messageResId),
                        )
                    )
                },
            )
        }
        composable(AppRoute.Budget.route) {
            BudgetRoute(
                onNavigateToAddBudget = {
                    navController.navigate(AppRoute.AddBudget.route)
                },
                onNavigateToBudgetDetail = {
                    navController.navigate(AppRoute.BudgetDetail.createRoute(it))
                },
                onNavigateToNotifications = {
                    // Notifications screen will be wired when that feature exists.
                },
                onOpenPeriodPicker = {
                    // The compact previous/next month selector is active; full period picker can be wired later.
                },
            )
        }
        composable(
            route = AppRoute.FullReport.route,
            enterTransition = {
                fadeIn(animationSpec = tween(260)) +
                    slideIntoContainer(
                        AnimatedContentTransitionScope.SlideDirection.Left,
                        animationSpec = tween(300),
                    )
            },
            popExitTransition = {
                fadeOut(animationSpec = tween(180)) +
                    slideOutOfContainer(
                        AnimatedContentTransitionScope.SlideDirection.Right,
                        animationSpec = tween(240),
                    )
            },
        ) {
            FullReportRoute(
                onBackClick = {
                    navController.popBackStack()
                },
                onAskAiClick = {
                    navController.navigate(AppRoute.AiChat.createRoute()) {
                        launchSingleTop = true
                    }
                },
                onAddTransactionClick = {
                    navController.navigate(AppRoute.AddTransaction.createRoute()) {
                        launchSingleTop = true
                    }
                },
                onShowNotification = onShowNotification,
            )
        }
        composable(
            route = AppRoute.AddBudget.route,
            enterTransition = {
                fadeIn(animationSpec = tween(260)) +
                    slideIntoContainer(
                        AnimatedContentTransitionScope.SlideDirection.Up,
                        animationSpec = tween(300),
                    )
            },
            popExitTransition = {
                fadeOut(animationSpec = tween(180)) +
                    slideOutOfContainer(
                        AnimatedContentTransitionScope.SlideDirection.Down,
                        animationSpec = tween(240),
                    )
            },
        ) {
            AddBudgetRoute(
                onBackClick = {
                    navController.popBackStack()
                },
                onBudgetSaved = {
                    navController.navigate(AppRoute.Budget.route) {
                        popUpTo(AppRoute.Budget.route) {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                },
                onShowNotification = onShowNotification,
            )
        }
        composable(
            route = AppRoute.BudgetDetail.route,
            arguments = listOf(
                navArgument(AppRoute.BudgetDetail.BudgetIdArg) {
                    type = NavType.StringType
                }
            ),
            enterTransition = {
                fadeIn(animationSpec = tween(260)) +
                    slideIntoContainer(
                        AnimatedContentTransitionScope.SlideDirection.Left,
                        animationSpec = tween(300),
                    )
            },
            popExitTransition = {
                fadeOut(animationSpec = tween(180)) +
                    slideOutOfContainer(
                        AnimatedContentTransitionScope.SlideDirection.Right,
                        animationSpec = tween(240),
                    )
            },
        ) {
            BudgetDetailRoute(
                onBackClick = {
                    navController.popBackStack()
                },
                onEditClick = { budgetId ->
                    navController.navigate(AppRoute.EditBudget.createRoute(budgetId))
                },
                onAddTransactionClick = {
                    navController.navigate(AppRoute.AddTransaction.createRoute())
                },
                onSeeAllTransactionsClick = {
                    navController.navigate(AppRoute.Transactions.createRoute()) {
                        launchSingleTop = true
                    }
                },
                onAskAiClick = {
                    navController.navigate(AppRoute.AiChat.createRoute()) {
                        launchSingleTop = true
                    }
                },
                onDeleted = {
                    navController.popBackStack()
                },
                onShowNotification = onShowNotification,
            )
        }
        composable(
            route = AppRoute.EditBudget.route,
            arguments = listOf(
                navArgument(AppRoute.EditBudget.BudgetIdArg) {
                    type = NavType.StringType
                }
            ),
            enterTransition = {
                fadeIn(animationSpec = tween(260)) +
                    slideIntoContainer(
                        AnimatedContentTransitionScope.SlideDirection.Left,
                        animationSpec = tween(300),
                    )
            },
            popExitTransition = {
                fadeOut(animationSpec = tween(180)) +
                    slideOutOfContainer(
                        AnimatedContentTransitionScope.SlideDirection.Right,
                        animationSpec = tween(240),
                    )
            },
        ) {
            AddBudgetRoute(
                onBackClick = {
                    navController.popBackStack()
                },
                onBudgetSaved = { budgetId ->
                    navController.navigate(AppRoute.BudgetDetail.createRoute(budgetId)) {
                        popUpTo(AppRoute.BudgetDetail.route) {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                },
                onShowNotification = onShowNotification,
            )
        }
        composable(AppRoute.Profile.route) {
            ProfileRoute(
                onNavigateToWallets = {
                    navController.navigate(AppRoute.WalletList.route) {
                        launchSingleTop = true
                    }
                },
                onNavigateToAuth = {
                    navController.navigate(AppRoute.SignIn.route) {
                        popUpTo(navController.graph.id) {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                },
                onLanguageApplied = {
                    navController.navigate(AppRoute.Splash.route) {
                        popUpTo(navController.graph.id) {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                },
                onShowNotification = onShowNotification,
            )
        }
        composable(
            route = AppRoute.AiChat.route,
            arguments = listOf(
                navArgument(AppRoute.AiChat.PendingImageUriArg) {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            ),
            enterTransition = {
                fadeIn(animationSpec = tween(260)) +
                    slideIntoContainer(
                        AnimatedContentTransitionScope.SlideDirection.Up,
                        animationSpec = tween(300),
                    )
            },
            popExitTransition = {
                fadeOut(animationSpec = tween(180)) +
                    slideOutOfContainer(
                        AnimatedContentTransitionScope.SlideDirection.Down,
                        animationSpec = tween(240),
                    )
            },
        ) { backStackEntry ->
            var showImageSourcePicker by rememberSaveable { mutableStateOf(false) }
            val pendingImageUri = backStackEntry.arguments
                ?.getString(AppRoute.AiChat.PendingImageUriArg)
                ?.let(Uri::decode)
            val editedTransactionDraftResult by backStackEntry.savedStateHandle
                .getStateFlow(AiTransactionDraftEditedResultKey, "")
                .collectAsStateWithLifecycle()
            val editedBudgetDraftResult by backStackEntry.savedStateHandle
                .getStateFlow(AiBudgetDraftEditedResultKey, "")
                .collectAsStateWithLifecycle()
            AiChatRoute(
                pendingImageUri = pendingImageUri,
                editedTransactionDraftResult = editedTransactionDraftResult,
                editedBudgetDraftResult = editedBudgetDraftResult,
                onBackClick = {
                    if (!navController.popBackStack()) {
                        navController.navigate(AppRoute.Home.route) {
                            launchSingleTop = true
                        }
                    }
                },
                onOpenImagePicker = {
                    showImageSourcePicker = true
                },
                onNavigateToTransactionDetail = { transactionId ->
                    navController.navigate(AppRoute.TransactionDetail.createRoute(transactionId)) {
                        launchSingleTop = true
                    }
                },
                onNavigateToBudgetDetail = { budgetId ->
                    navController.navigate(AppRoute.BudgetDetail.createRoute(budgetId)) {
                        launchSingleTop = true
                    }
                },
                onNavigateToTransactionDraftEdit = { draftId ->
                    navController.navigate(AppRoute.AiTransactionDraftEdit.createRoute(draftId))
                },
                onNavigateToBudgetDraftEdit = { draftId ->
                    navController.navigate(AppRoute.AiBudgetDraftEdit.createRoute(draftId))
                },
                onTransactionDraftEditResultConsumed = {
                    backStackEntry.savedStateHandle[AiTransactionDraftEditedResultKey] = ""
                },
                onBudgetDraftEditResultConsumed = {
                    backStackEntry.savedStateHandle[AiBudgetDraftEditedResultKey] = ""
                },
                onShowNotification = onShowNotification,
            )
            ImageSourcePickerHost(
                visible = showImageSourcePicker,
                onDismiss = { showImageSourcePicker = false },
                onImageSelected = { uri ->
                    navController.navigate(AppRoute.AiChat.createRoute(pendingImageUri = uri.toString())) {
                        launchSingleTop = true
                    }
                },
                onError = { pickerError ->
                    onShowNotification(
                        AppNotification(
                            type = AppNotificationType.Error,
                            title = errorTitle,
                            message = context.getString(pickerError.messageResId),
                        )
                    )
                },
            )
        }
        composable(
            route = AppRoute.AiTransactionDraftEdit.route,
            arguments = listOf(
                navArgument(AppRoute.AiTransactionDraftEdit.DraftIdArg) {
                    type = NavType.StringType
                }
            ),
            enterTransition = {
                fadeIn(animationSpec = tween(260)) +
                    slideIntoContainer(
                        AnimatedContentTransitionScope.SlideDirection.Left,
                        animationSpec = tween(300),
                    )
            },
            popExitTransition = {
                fadeOut(animationSpec = tween(180)) +
                    slideOutOfContainer(
                        AnimatedContentTransitionScope.SlideDirection.Right,
                        animationSpec = tween(240),
                    )
            },
        ) { backStackEntry ->
            val draftId = backStackEntry.arguments
                ?.getString(AppRoute.AiTransactionDraftEdit.DraftIdArg)
                .orEmpty()
            var showImageSourcePicker by rememberSaveable { mutableStateOf(false) }
            val transactionUpdatedMessage = stringResource(id = R.string.notification_transaction_updated)
            AddTransactionRoute(
                onBackClick = {
                    navController.popBackStack()
                },
                onTransactionSaved = {
                    navController.previousBackStackEntry
                        ?.savedStateHandle
                        ?.set(
                            AiTransactionDraftEditedResultKey,
                            draftId.toDraftEditResultValue(),
                        )
                    navController.popBackStack()
                },
                onNavigateToTransactionDetail = { transactionId ->
                    navController.navigate(AppRoute.TransactionDetail.createRoute(transactionId))
                },
                onOpenCurrencyPicker = {
                    // Currency picker can be upgraded when multi-currency selection is implemented.
                },
                onOpenAttachmentOptions = {
                    showImageSourcePicker = true
                },
                onOpenLocationPicker = {
                    // Location search is handled inside Add/Edit Transaction.
                },
                onShowSuccess = {
                    onShowNotification(
                        AppNotification(
                            type = AppNotificationType.Success,
                            title = successTitle,
                            message = transactionUpdatedMessage,
                        )
                    )
                },
                onShowError = { error ->
                    onShowNotification(
                        AppNotification(
                            type = AppNotificationType.Error,
                            title = errorTitle,
                            message = error.toDisplayMessage(context),
                        )
                    )
                },
            )
            ImageSourcePickerHost(
                visible = showImageSourcePicker,
                onDismiss = { showImageSourcePicker = false },
                onImageSelected = { uri ->
                    navController.navigate(AppRoute.AiChat.createRoute(pendingImageUri = uri.toString())) {
                        launchSingleTop = true
                    }
                },
                onError = { pickerError ->
                    onShowNotification(
                        AppNotification(
                            type = AppNotificationType.Error,
                            title = errorTitle,
                            message = context.getString(pickerError.messageResId),
                        )
                    )
                },
            )
        }
        composable(
            route = AppRoute.AiBudgetDraftEdit.route,
            arguments = listOf(
                navArgument(AppRoute.AiBudgetDraftEdit.DraftIdArg) {
                    type = NavType.StringType
                }
            ),
            enterTransition = {
                fadeIn(animationSpec = tween(260)) +
                    slideIntoContainer(
                        AnimatedContentTransitionScope.SlideDirection.Left,
                        animationSpec = tween(300),
                    )
            },
            popExitTransition = {
                fadeOut(animationSpec = tween(180)) +
                    slideOutOfContainer(
                        AnimatedContentTransitionScope.SlideDirection.Right,
                        animationSpec = tween(240),
                    )
            },
        ) { backStackEntry ->
            val draftId = backStackEntry.arguments
                ?.getString(AppRoute.AiBudgetDraftEdit.DraftIdArg)
                .orEmpty()
            AddBudgetRoute(
                onBackClick = {
                    navController.popBackStack()
                },
                onBudgetSaved = {
                    navController.previousBackStackEntry
                        ?.savedStateHandle
                        ?.set(
                            AiBudgetDraftEditedResultKey,
                            draftId.toDraftEditResultValue(),
                        )
                    navController.popBackStack()
                },
                onShowNotification = onShowNotification,
            )
        }
    }
}

private fun AppError.toDisplayMessage(context: android.content.Context): String {
    return when (this) {
        AppError.Network -> context.getString(R.string.error_network)
        AppError.Timeout -> context.getString(R.string.error_timeout)
        is AppError.Unauthorized -> message.cleanOrNull()
            ?: context.getString(R.string.error_unauthorized)
        is AppError.Forbidden -> message.cleanOrNull()
            ?: context.getString(R.string.error_forbidden)
        is AppError.NotFound -> message.cleanOrNull()
            ?: context.getString(R.string.error_not_found)
        is AppError.Validation -> details.toDisplayMessage()
            ?: message.cleanOrNull()
            ?: context.getString(R.string.error_validation)
        is AppError.Server -> message.cleanOrNull()
            ?: context.getString(R.string.error_server)
        is AppError.Unknown -> message.cleanOrNull()
            ?: context.getString(R.string.error_unknown)
    }
}

private fun List<String>.toDisplayMessage(): String? {
    return mapNotNull { it.cleanOrNull() }
        .takeIf { it.isNotEmpty() }
        ?.joinToString(separator = "\n")
}

private fun String?.cleanOrNull(): String? {
    return this?.trim()?.takeIf { it.isNotEmpty() }
}

private fun String.toDraftEditResultValue(): String {
    return "${trim()}:${
        System.currentTimeMillis()
    }"
}

private const val AiTransactionDraftEditedResultKey = "ai_transaction_draft_edited_result"
private const val AiBudgetDraftEditedResultKey = "ai_budget_draft_edited_result"

@Composable
private fun MainPlaceholder(
    title: String,
    description: String,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
        )
        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}
