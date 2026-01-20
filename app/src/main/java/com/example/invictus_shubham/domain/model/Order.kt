package com.example.invictus_shubham.domain.model

data class Order(
    val id: String,
    val bookId: String,
    val buyerId: String,
    val sellerId: String,
    val status: OrderStatus,
    val createdAt: Long,
    val updatedAt: Long,
    val bookTitle: String?,
    val bookAuthor: String?,
    val bookImageUrl: String?,
    val bookCondition: String?,
    val bookBranch: String?,
    val bookSemester: String?,
    val bookCourse: String?,
    val unitPriceCents: Long,
    val quantity: Int,
    val totalPriceCents: Long,
    val paymentStatus: String,
    val paymentMethod: String?,
    val lastError: String?
)
