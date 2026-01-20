package com.example.invictus_shubham.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "books")
data class BookEntity(
    @PrimaryKey val id: String,
    val title: String,
    val author: String,
    val bookType: String?,
    val branch: String?,
    val semester: String?,
    val course: String?,
    val condition: String?,
    val price: String?,
    val sellerId: String?,
    val sellerName: String?,
    val seller: String?,
    val phone: String?,
    val imageUrl: String?,
    val userEmail: String?,
    val publishDate: String?,
    val description: String?,
    val isSold: Boolean
)
