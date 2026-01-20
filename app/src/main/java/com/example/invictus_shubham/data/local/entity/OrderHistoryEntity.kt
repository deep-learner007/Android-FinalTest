package com.example.invictus_shubham.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "order_history",
    indices = [
        Index(value = ["orderId"]),
        Index(value = ["changedAt"])
    ]
)
data class OrderHistoryEntity(
    @PrimaryKey val id: String,
    val orderId: String,
    val fromStatus: String,
    val toStatus: String,
    val note: String?,
    val changedAt: Long
)
