package com.example.invictus_shubham.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.invictus_shubham.data.local.entity.OrderEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface OrderDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(order: OrderEntity)

    @Update
    suspend fun update(order: OrderEntity)

    @Query("SELECT * FROM orders WHERE buyerId = :userId OR sellerId = :userId ORDER BY updatedAt DESC")
    fun getOrdersForUser(userId: String): Flow<List<OrderEntity>>

    @Query("SELECT * FROM orders WHERE (buyerId = :userId OR sellerId = :userId) AND status = :status ORDER BY updatedAt DESC")
    fun getOrdersForUserByStatus(userId: String, status: String): Flow<List<OrderEntity>>

    @Query("SELECT * FROM orders WHERE (buyerId = :userId OR sellerId = :userId) AND (id LIKE :keyword OR bookTitle LIKE :keyword OR bookAuthor LIKE :keyword) ORDER BY updatedAt DESC")
    fun searchOrders(userId: String, keyword: String): Flow<List<OrderEntity>>

    @Query("SELECT * FROM orders WHERE id = :orderId LIMIT 1")
    suspend fun getById(orderId: String): OrderEntity?

    @Query("SELECT * FROM orders")
    fun getOrdersForBackup(): List<OrderEntity>
}
