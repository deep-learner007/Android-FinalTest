package com.example.invictus_shubham.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "wallets")
data class WalletEntity(
    @PrimaryKey val userId: String,
    val balanceCents: Long,
    val updatedAt: Long
)
