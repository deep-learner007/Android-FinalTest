package com.example.invictus_shubham.data.backup

import android.content.Context
import com.example.invictus_shubham.data.local.AppDatabase
import com.example.invictus_shubham.data.local.entity.OrderEntity
import com.example.invictus_shubham.data.local.entity.OrderHistoryEntity
import com.example.invictus_shubham.data.local.entity.WalletEntity
import com.example.invictus_shubham.data.local.entity.WalletTransactionEntity
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

class DataBackupManager(private val gson: Gson = Gson()) {
    suspend fun backup(context: Context, db: AppDatabase): File = withContext(Dispatchers.IO) {
        val payload = BackupPayload(
            orders = db.orderDao().getOrdersForBackup(),
            orderHistory = db.orderHistoryDao().getAllForBackup(),
            wallets = db.walletDao().getWalletsForBackup(),
            walletTransactions = db.walletDao().getTransactionsForBackup()
        )
        val file = File(context.filesDir, "backup.json")
        file.writeText(gson.toJson(payload))
        file
    }

    suspend fun restore(context: Context, db: AppDatabase): Boolean = withContext(Dispatchers.IO) {
        val file = File(context.filesDir, "backup.json")
        if (!file.exists()) return@withContext false
        val payload = gson.fromJson(file.readText(), BackupPayload::class.java)
        payload.orders.forEach { db.orderDao().insert(it) }
        payload.orderHistory.forEach { db.orderHistoryDao().insert(it) }
        payload.wallets.forEach { db.walletDao().upsertWallet(it) }
        payload.walletTransactions.forEach { db.walletDao().insertTransaction(it) }
        true
    }
}

data class BackupPayload(
    val orders: List<OrderEntity>,
    val orderHistory: List<OrderHistoryEntity>,
    val wallets: List<WalletEntity>,
    val walletTransactions: List<WalletTransactionEntity>
)
