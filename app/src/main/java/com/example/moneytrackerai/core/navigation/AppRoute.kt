package com.example.moneytrackerai.core.navigation

import android.net.Uri

sealed interface AppRoute : NavigationDestination {
    data object Splash : AppRoute {
        override val route: String = "splash"
    }

    data object LanguageSelection : AppRoute {
        override val route: String = "language_selection"
    }

    data object Login : AppRoute {
        override val route: String = "login"
    }

    data object SignIn : AppRoute {
        override val route: String = "signin"
    }

    data object SignUp : AppRoute {
        override val route: String = "signup"
    }

    data object Home : AppRoute {
        override val route: String = "home"
    }

    data object Wallet : AppRoute {
        override val route: String = "wallet"
    }

    data object WalletList : AppRoute {
        override val route: String = "wallet_list"
    }

    data object WalletDetail : AppRoute {
        const val WalletIdArg = "walletId"
        const val BaseRoute = "wallet_detail"
        override val route: String = "$BaseRoute/{$WalletIdArg}"

        fun createRoute(walletId: String): String {
            return "$BaseRoute/${Uri.encode(walletId)}"
        }
    }

    data object EditWallet : AppRoute {
        const val WalletIdArg = "walletId"
        const val BaseRoute = "edit_wallet"
        override val route: String = "$BaseRoute/{$WalletIdArg}"

        fun createRoute(walletId: String): String {
            return "$BaseRoute/${Uri.encode(walletId)}"
        }
    }

    data object Transactions : AppRoute {
        const val WalletIdArg = "walletId"
        const val BaseRoute = "transactions"
        override val route: String = "$BaseRoute?$WalletIdArg={$WalletIdArg}"

        fun createRoute(walletId: String? = null): String {
            return if (walletId.isNullOrBlank()) {
                BaseRoute
            } else {
                "$BaseRoute?$WalletIdArg=${Uri.encode(walletId)}"
            }
        }
    }

    data object AddTransaction : AppRoute {
        const val TypeArg = "type"
        const val WalletIdArg = "walletId"
        const val BaseRoute = "add_transaction"
        override val route: String = "$BaseRoute?$TypeArg={$TypeArg}&$WalletIdArg={$WalletIdArg}"

        fun createRoute(type: String? = null, walletId: String? = null): String {
            val params = buildList {
                if (!type.isNullOrBlank()) add("$TypeArg=${Uri.encode(type)}")
                if (!walletId.isNullOrBlank()) add("$WalletIdArg=${Uri.encode(walletId)}")
            }
            return if (params.isEmpty()) BaseRoute else "$BaseRoute?${params.joinToString("&")}"
        }
    }

    data object TransactionDetail : AppRoute {
        const val TransactionIdArg = "transactionId"
        const val BaseRoute = "transaction_detail"
        override val route: String = "$BaseRoute/{$TransactionIdArg}"

        fun createRoute(transactionId: String): String {
            return "$BaseRoute/${Uri.encode(transactionId)}"
        }
    }

    data object EditTransaction : AppRoute {
        const val TransactionIdArg = "transactionId"
        const val BaseRoute = "edit_transaction"
        override val route: String = "$BaseRoute/{$TransactionIdArg}"

        fun createRoute(transactionId: String): String {
            return "$BaseRoute/${Uri.encode(transactionId)}"
        }
    }

    data object Budget : AppRoute {
        override val route: String = "budget"
    }

    data object FullReport : AppRoute {
        override val route: String = "full_report"
    }

    data object AddBudget : AppRoute {
        override val route: String = "add_budget"
    }

    data object BudgetDetail : AppRoute {
        const val BudgetIdArg = "budgetId"
        const val BaseRoute = "budget_detail"
        override val route: String = "$BaseRoute/{$BudgetIdArg}"

        fun createRoute(budgetId: String): String {
            return "$BaseRoute/${Uri.encode(budgetId)}"
        }
    }

    data object EditBudget : AppRoute {
        const val BudgetIdArg = "budgetId"
        const val BaseRoute = "edit_budget"
        override val route: String = "$BaseRoute/{$BudgetIdArg}"

        fun createRoute(budgetId: String): String {
            return "$BaseRoute/${Uri.encode(budgetId)}"
        }
    }

    data object Profile : AppRoute {
        override val route: String = "profile"
    }

    data object AiChat : AppRoute {
        const val PendingImageUriArg = "pendingImageUri"
        const val BaseRoute = "ai_chat"
        override val route: String = "$BaseRoute?$PendingImageUriArg={$PendingImageUriArg}"

        fun createRoute(pendingImageUri: String? = null): String {
            return if (pendingImageUri.isNullOrBlank()) {
                BaseRoute
            } else {
                "$BaseRoute?$PendingImageUriArg=${Uri.encode(pendingImageUri)}"
            }
        }
    }

    data object AiTransactionDraftEdit : AppRoute {
        const val DraftIdArg = "draftId"
        const val BaseRoute = "ai_transaction_draft_edit"
        override val route: String = "$BaseRoute/{$DraftIdArg}"

        fun createRoute(draftId: String): String {
            return "$BaseRoute/${Uri.encode(draftId)}"
        }
    }

    data object AiBudgetDraftEdit : AppRoute {
        const val DraftIdArg = "draftId"
        const val BaseRoute = "ai_budget_draft_edit"
        override val route: String = "$BaseRoute/{$DraftIdArg}"

        fun createRoute(draftId: String): String {
            return "$BaseRoute/${Uri.encode(draftId)}"
        }
    }

    data object AddWallet : AppRoute {
        const val SetupRequiredArg = "setupRequired"
        const val BaseRoute = "add_wallet"
        override val route: String = "$BaseRoute?$SetupRequiredArg={$SetupRequiredArg}"

        fun createRoute(setupRequired: Boolean = false): String {
            return "$BaseRoute?$SetupRequiredArg=$setupRequired"
        }
    }
}
