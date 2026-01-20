package com.example.invictus_shubham.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.invictus_shubham.data.local.entity.WalletEntity
import com.example.invictus_shubham.data.local.entity.WalletTransactionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WalletDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWallet(wallet: WalletEntity)

    @Update
    suspend fun updateWallet(wallet: WalletEntity)

    @Query("SELECT * FROM wallets WHERE userId = :userId LIMIT 1")
    suspend fun getWallet(userId: String): WalletEntity?

    @Query("SELECT * FROM wallets WHERE userId = :userId LIMIT 1")
    fun walletFlow(userId: String): Flow<WalletEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: WalletTransactionEntity)

    @Query("SELECT * FROM wallet_transactions WHERE userId = :userId ORDER BY createdAt DESC")
    fun transactions(userId: String): Flow<List<WalletTransactionEntity>>

    @Query("SELECT COALESCE(SUM(amountCents), 0) FROM wallet_transactions WHERE userId = :userId AND type = :type AND createdAt BETWEEN :start AND :end")
    suspend fun sumByTypeInRange(userId: String, type: String, start: Long, end: Long): Long

    @Query("SELECT COALESCE(SUM(amountCents), 0) FROM wallet_transactions WHERE userId = :userId")
    suspend fun sumAll(userId: String): Long

    @Query("SELECT * FROM wallets")
    fun getWalletsForBackup(): List<WalletEntity>

    @Query("SELECT * FROM wallet_transactions")
    fun getTransactionsForBackup(): List<WalletTransactionEntity>
}
