package com.example.moneytrackerai.core.di

import com.example.moneytrackerai.feature.auth.data.repository.AuthRepositoryImpl
import com.example.moneytrackerai.feature.auth.domain.repository.AuthRepository
import com.example.moneytrackerai.feature.ai_chat.data.repository.AiChatRepositoryImpl
import com.example.moneytrackerai.feature.ai_chat.domain.repository.AiChatRepository
import com.example.moneytrackerai.feature.budget_report.data.repository.BudgetRepositoryImpl
import com.example.moneytrackerai.feature.budget_report.domain.repository.BudgetRepository
import com.example.moneytrackerai.feature.category.data.repository.CategoryRepositoryImpl
import com.example.moneytrackerai.feature.category.domain.repository.CategoryRepository
import com.example.moneytrackerai.feature.location.data.repository.PlacesRepositoryImpl
import com.example.moneytrackerai.feature.location.domain.repository.PlacesRepository
import com.example.moneytrackerai.feature.report.data.repository.ReportsRepositoryImpl
import com.example.moneytrackerai.feature.report.domain.repository.ReportsRepository
import com.example.moneytrackerai.feature.transaction.data.repository.TransactionRepositoryImpl
import com.example.moneytrackerai.feature.transaction.domain.repository.TransactionRepository
import com.example.moneytrackerai.feature.upload.data.repository.UploadRepositoryImpl
import com.example.moneytrackerai.feature.upload.domain.repository.UploadRepository
import com.example.moneytrackerai.feature.profile.data.repository.ProfileRepositoryImpl
import com.example.moneytrackerai.feature.profile.domain.repository.ProfileRepository
import com.example.moneytrackerai.feature.settings.data.repository.AppSettingsRepositoryImpl
import com.example.moneytrackerai.feature.settings.domain.repository.AppSettingsRepository
import com.example.moneytrackerai.feature.wallet.data.repository.WalletRepositoryImpl
import com.example.moneytrackerai.feature.wallet.domain.repository.WalletRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindAuthRepository(
        authRepositoryImpl: AuthRepositoryImpl,
    ): AuthRepository

    @Binds
    @Singleton
    abstract fun bindAiChatRepository(
        aiChatRepositoryImpl: AiChatRepositoryImpl,
    ): AiChatRepository

    @Binds
    @Singleton
    abstract fun bindUploadRepository(
        uploadRepositoryImpl: UploadRepositoryImpl,
    ): UploadRepository

    @Binds
    @Singleton
    abstract fun bindWalletRepository(
        walletRepositoryImpl: WalletRepositoryImpl,
    ): WalletRepository

    @Binds
    @Singleton
    abstract fun bindBudgetRepository(
        budgetRepositoryImpl: BudgetRepositoryImpl,
    ): BudgetRepository

    @Binds
    @Singleton
    abstract fun bindCategoryRepository(
        categoryRepositoryImpl: CategoryRepositoryImpl,
    ): CategoryRepository

    @Binds
    @Singleton
    abstract fun bindReportsRepository(
        reportsRepositoryImpl: ReportsRepositoryImpl,
    ): ReportsRepository

    @Binds
    @Singleton
    abstract fun bindTransactionRepository(
        transactionRepositoryImpl: TransactionRepositoryImpl,
    ): TransactionRepository

    @Binds
    @Singleton
    abstract fun bindPlacesRepository(
        placesRepositoryImpl: PlacesRepositoryImpl,
    ): PlacesRepository

    @Binds
    @Singleton
    abstract fun bindProfileRepository(
        profileRepositoryImpl: ProfileRepositoryImpl,
    ): ProfileRepository

    @Binds
    @Singleton
    abstract fun bindAppSettingsRepository(
        appSettingsRepositoryImpl: AppSettingsRepositoryImpl,
    ): AppSettingsRepository
}
