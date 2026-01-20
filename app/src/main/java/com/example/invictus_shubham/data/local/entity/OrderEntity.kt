package com.example.invictus_shubham.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "orders",
    indices = [
        Index(value = ["buyerId"]),
        Index(value = ["sellerId"]),
        Index(value = ["status"]),
        Index(value = ["updatedAt"])
    ]
)
data class OrderEntity(
    @PrimaryKey val id: String,
    val bookId: String,
    val buyerId: String,
    val sellerId: String,
    val status: String,
    val createdAt: Long,
    val updatedAt: Long,
    val bookTitle: String?,
    val bookAuthor: String?,
    val bookImageUrl: String?,
    val bookCondition: String?,
    val bookBranch: String?,
    val bookSemester: String?,
    val bookCourse: String?,
    @ColumnInfo(defaultValue = "0") val unitPriceCents: Long,
    @ColumnInfo(defaultValue = "1") val quantity: Int,
    @ColumnInfo(defaultValue = "0") val totalPriceCents: Long,
    @ColumnInfo(defaultValue = "PENDING") val paymentStatus: String,
    val paymentMethod: String?,
    val lastError: String?
)
