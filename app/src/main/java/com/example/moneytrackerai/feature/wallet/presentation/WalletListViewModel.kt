package com.example.moneytrackerai.feature.wallet.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moneytrackerai.core.common.result.AppResult
import com.example.moneytrackerai.feature.wallet.domain.model.Wallet
import com.example.moneytrackerai.feature.wallet.domain.model.WalletIcon
import com.example.moneytrackerai.feature.wallet.domain.usecase.GetWalletsUseCase
import com.example.moneytrackerai.feature.wallet.presentation.component.drawableRes
import dagger.hilt.android.lifecycle.HiltViewModel
import java.math.BigDecimal
import java.math.RoundingMode
import java.text.NumberFormat
import java.util.Locale
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class WalletListViewModel @Inject constructor(
    private val getWalletsUseCase: GetWalletsUseCase,
) : ViewModel() {
    private val _uiState = MutableStateFlow(WalletListUiState())
    val uiState = _uiState.asStateFlow()

    private val _effect = Channel<WalletListUiEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    init {
        loadWallets()
    }

    fun onEvent(event: WalletListUiEvent) {
        when (event) {
            WalletListUiEvent.OnBackClick -> sendEffect(WalletListUiEffect.NavigateBack)
            WalletListUiEvent.OnAddWalletClick -> sendEffect(WalletListUiEffect.NavigateToAddWallet)
            is WalletListUiEvent.OnWalletClick -> {
                sendEffect(WalletListUiEffect.NavigateToWalletDetail(event.walletId))
            }
            WalletListUiEvent.OnRetryClick -> loadWallets()
        }
    }

    private fun loadWallets() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            when (val result = getWalletsUseCase(page = 1, limit = 100)) {
                is AppResult.Success -> {
                    val wallets = result.data
                    val visibleTotal = wallets
                        .filterNot { it.isExcludedFromReport }
                        .fold(BigDecimal.ZERO) { total, wallet -> total + wallet.balance }
                    val displayCurrency = wallets.firstOrNull()?.currencyCode ?: "USD"
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            wallets = wallets.map { wallet -> wallet.toUiModel() },
                            totalVisibleBalance = visibleTotal.formatMoney(displayCurrency),
                            hiddenWalletCount = wallets.count { wallet -> wallet.isExcludedFromReport },
                            error = null,
                        )
                    }
                }
                is AppResult.Error -> {
                    _uiState.update {
                        it.copy(isLoading = false, error = result.error)
                    }
                }
            }
        }
    }

    private fun sendEffect(effect: WalletListUiEffect) {
        viewModelScope.launch {
            _effect.send(effect)
        }
    }

    private fun Wallet.toUiModel(): WalletUiModel {
        val icon = WalletIcon.fromKey(this.icon)
        return WalletUiModel(
            id = id,
            name = name,
            balance = balance.formatMoney(currencyCode),
            currencyCode = currencyCode,
            maskedValue = description
                ?.takeIf { it.trim().isNotEmpty() }
                ?: maskedSuffix(id),
            isDefault = isDefault,
            isExcluded = isExcludedFromReport,
            iconKey = this.icon,
            colorKey = color,
            iconRes = icon.drawableRes(),
        )
    }

    private fun BigDecimal.formatMoney(currencyCode: String): String {
        val normalizedCode = currencyCode.uppercase(Locale.US)
        val isVND = normalizedCode == "VND"
        val fractionDigits = if (isVND) 0 else 2
        val formatter = NumberFormat.getNumberInstance(Locale.US).apply {
            minimumFractionDigits = fractionDigits
            maximumFractionDigits = fractionDigits
        }
        val amount = setScale(2, RoundingMode.HALF_UP)
        return when (normalizedCode) {
            "USD" -> "$${formatter.format(amount)}"
            "EUR" -> "€${formatter.format(amount)}"
            "VND" -> "${formatter.format(amount)} VND"
            else -> "${formatter.format(amount)} $normalizedCode"
        }
    }

    private fun maskedSuffix(value: String): String? {
        val suffix = value.filter { it.isLetterOrDigit() }.takeLast(4)
        return suffix.takeIf { it.isNotEmpty() }?.let { "**** $it" }
    }
}
