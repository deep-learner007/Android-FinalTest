package com.example.invictus_shubham.domain.model

data class OrderHistory(
    val id: String,
    val orderId: String,
    val fromStatus: OrderStatus,
    val toStatus: OrderStatus,
    val note: String?,
    val changedAt: Long
)
