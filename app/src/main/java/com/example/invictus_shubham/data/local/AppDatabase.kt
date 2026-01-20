package com.example.invictus_shubham.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.invictus_shubham.data.local.dao.BookDao
import com.example.invictus_shubham.data.local.dao.ChatSessionDao
import com.example.invictus_shubham.data.local.dao.MessageDao
import com.example.invictus_shubham.data.local.dao.OrderDao
import com.example.invictus_shubham.data.local.dao.OrderHistoryDao
import com.example.invictus_shubham.data.local.dao.UserDao
import com.example.invictus_shubham.data.local.dao.WalletDao
import com.example.invictus_shubham.data.local.entity.BookEntity
import com.example.invictus_shubham.data.local.entity.ChatSessionEntity
import com.example.invictus_shubham.data.local.entity.MessageEntity
import com.example.invictus_shubham.data.local.entity.OrderEntity
import com.example.invictus_shubham.data.local.entity.OrderHistoryEntity
import com.example.invictus_shubham.data.local.entity.UserEntity
import com.example.invictus_shubham.data.local.entity.WalletEntity
import com.example.invictus_shubham.data.local.entity.WalletTransactionEntity

@Database(
    entities = [
        UserEntity::class,
        BookEntity::class,
        MessageEntity::class,
        ChatSessionEntity::class,
        OrderEntity::class,
        OrderHistoryEntity::class,
        WalletEntity::class,
        WalletTransactionEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun bookDao(): BookDao
    abstract fun messageDao(): MessageDao
    abstract fun chatSessionDao(): ChatSessionDao
    abstract fun orderDao(): OrderDao
    abstract fun orderHistoryDao(): OrderHistoryDao
    abstract fun walletDao(): WalletDao
}
