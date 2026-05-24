package com.example.moneytrackerai.feature.ai_chat.domain.model

enum class AiChatMessageType {
    Text,
    Clarification,
    TransactionDraft,
    TransactionDraftLocation,
    ReportSummary,
    BillScan,
    BillScanDraft,
    Loading,
    Error,
}
