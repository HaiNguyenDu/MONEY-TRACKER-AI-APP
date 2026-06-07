package com.example.moneytrackerai.feature.ai_chat.presentation

import java.math.BigDecimal
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.Normalizer
import java.util.Locale

internal data class BudgetDraftSpendingPreview(
    val spentAmount: BigDecimal,
    val currencyCode: String,
)

internal fun AiBudgetDraftUiModel.withSpending(
    preview: BudgetDraftSpendingPreview,
): AiBudgetDraftUiModel {
    val budgetAmount = amount.toBigDecimalOrNullSafe() ?: BigDecimal.ZERO
    val safeSpent = preview.spentAmount.max(BigDecimal.ZERO)
    val remaining = budgetAmount.subtract(safeSpent).max(BigDecimal.ZERO)
    val progressPercent = if (budgetAmount > BigDecimal.ZERO) {
        safeSpent
            .multiply(BigDecimal("100"))
            .divide(budgetAmount, 4, RoundingMode.HALF_UP)
            .toDouble()
    } else {
        0.0
    }
    val displayCurrency = preview.currencyCode.ifBlank { currencyCode }
    return copy(
        spentAmount = safeSpent.toPlainString(),
        remainingAmount = remaining.toPlainString(),
        spentAmountText = formatMoney(
            amount = safeSpent,
            currencyCode = displayCurrency,
            type = "budget",
        ),
        remainingAmountText = formatMoney(
            amount = remaining,
            currencyCode = displayCurrency,
            type = "budget",
        ),
        progressPercent = progressPercent.coerceAtLeast(0.0),
        progressText = "${DecimalFormat("#,##0.#").format(progressPercent.coerceAtLeast(0.0))}%",
        currencyCode = displayCurrency,
    )
}

internal fun AiBudgetDraftUiModel.spendingLookupKey(): String? {
    val start = startDate?.takeIf { it.isNotBlank() } ?: return null
    val end = endDate?.takeIf { it.isNotBlank() } ?: return null
    return listOf(
        categoryId.orEmpty(),
        (categoryDisplayName?.takeIf { it.isNotBlank() } ?: categoryName).orEmpty().normalizedCategoryName(),
        start,
        end,
        currencyCode,
    ).joinToString("|")
}

internal fun String?.normalizedCategoryName(): String {
    val value = this?.trim()?.lowercase(Locale.ROOT).orEmpty()
    return Normalizer.normalize(value, Normalizer.Form.NFD)
        .replace("\\p{Mn}+".toRegex(), "")
        .filter { it.isLetterOrDigit() }
}
