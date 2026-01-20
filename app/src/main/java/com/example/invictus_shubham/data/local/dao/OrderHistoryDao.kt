package com.example.invictus_shubham.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.invictus_shubham.data.local.entity.OrderHistoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface OrderHistoryDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(history: OrderHistoryEntity)

    @Query("SELECT * FROM order_history WHERE orderId = :orderId ORDER BY changedAt DESC")
    fun historyForOrder(orderId: String): Flow<List<OrderHistoryEntity>>

    @Query("SELECT * FROM order_history")
    fun getAllForBackup(): List<OrderHistoryEntity>
}
