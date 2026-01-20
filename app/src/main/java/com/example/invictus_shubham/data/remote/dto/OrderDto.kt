package com.example.invictus_shubham.data.remote.dto

data class OrderDto(
    val id: String,
    val bookId: String,
    val buyerId: String,
    val sellerId: String,
    val status: String,
    val createdAt: Long,
    val updatedAt: Long
)
