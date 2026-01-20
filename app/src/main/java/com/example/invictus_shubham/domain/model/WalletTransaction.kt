package com.example.invictus_shubham.domain.model

data class WalletTransaction(
    val id: String,
    val userId: String,
    val orderId: String?,
    val type: TransactionType,
    val amountCents: Long,
    val balanceAfterCents: Long,
    val createdAt: Long,
    val reference: String?
)
