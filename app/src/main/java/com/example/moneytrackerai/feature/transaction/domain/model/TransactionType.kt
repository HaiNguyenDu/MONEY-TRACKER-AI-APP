package com.example.moneytrackerai.feature.transaction.domain.model

enum class TransactionType(val key: String) {
    Income("income"),
    Expense("expense"),
    Transfer("transfer");

    companion object {
        fun fromKey(key: String?): TransactionType {
            return when (key?.trim()?.lowercase()) {
                "income" -> Income
                "expense" -> Expense
                "transfer" -> Transfer
                else -> Expense
            }
        }
    }
}
