package com.example.invictus_shubham.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "wallet_transactions",
    indices = [
        Index(value = ["userId"]),
        Index(value = ["createdAt"]),
        Index(value = ["orderId"])
    ]
)
data class WalletTransactionEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val orderId: String?,
    val type: String,
    val amountCents: Long,
    val balanceAfterCents: Long,
    val createdAt: Long,
    val reference: String?
)
