package com.example.moneytrackerai.feature.ai_chat.domain.model

enum class AiIntent {
    GeneralChat,
    ScanBill,
    CreateTransactionFromText,
    CreateBudgetFromText,
    FinancialReportQuestion,
    Clarification,
    Unknown;

    companion object {
        fun fromRaw(value: String?): AiIntent {
            return when (value?.trim()?.lowercase()) {
                "general_chat", "chat", "general" -> GeneralChat
                "scan_bill", "bill_scan", "ai_bill_scan" -> ScanBill
                "create_transaction_from_text", "transaction_draft", "create_transaction" -> {
                    CreateTransactionFromText
                }
                "create_budget_from_text", "budget_draft", "create_budget" -> CreateBudgetFromText
                "financial_report_question", "report_summary", "report", "financial_report" -> {
                    FinancialReportQuestion
                }
                "clarification", "need_clarification" -> Clarification
                else -> Unknown
            }
        }
    }
}
