package com.example.invictus_shubham.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.invictus_shubham.data.local.entity.MessageEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MessageDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(message: MessageEntity)

    @Query("SELECT * FROM messages WHERE (senderId = :userId AND receiverId = :otherUserId) OR (senderId = :otherUserId AND receiverId = :userId) ORDER BY timestamp ASC")
    fun getConversation(userId: String, otherUserId: String): Flow<List<MessageEntity>>

    @Query("UPDATE messages SET isRead = 1 WHERE receiverId = :userId AND senderId = :otherUserId")
    suspend fun markRead(userId: String, otherUserId: String)
}
