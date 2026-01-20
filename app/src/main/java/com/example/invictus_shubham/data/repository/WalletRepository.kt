package com.example.invictus_shubham.data.repository

import android.util.Log
import com.example.invictus_shubham.data.local.dao.WalletDao
import com.example.invictus_shubham.data.mapper.toDomain
import com.example.invictus_shubham.data.mapper.toEntity
import com.example.invictus_shubham.data.notification.BalanceNotifier
import com.example.invictus_shubham.domain.model.TransactionType
import com.example.invictus_shubham.domain.model.Wallet
import com.example.invictus_shubham.domain.model.WalletTransaction
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.util.Calendar
import java.util.UUID

class WalletRepository(
    private val walletDao: WalletDao,
    private val balanceNotifier: BalanceNotifier
) {
    fun wallet(userId: String): Flow<Wallet> =
        walletDao.walletFlow(userId).map { it ?: Wallet(userId, 0, 0).toEntity() }.map { it.toDomain() }

    fun transactions(userId: String): Flow<List<WalletTransaction>> =
        walletDao.transactions(userId).map { list -> list.map { it.toDomain() } }

    suspend fun recharge(userId: String, amountCents: Long, reference: String?): Result<Wallet> {
        return withContext(Dispatchers.IO) {
            if (amountCents <= 0) {
                return@withContext Result.failure(IllegalArgumentException("INVALID_AMOUNT"))
            }
            val limitExceeded = exceedsDailyLimit(userId, TransactionType.RECHARGE, amountCents, DAILY_RECHARGE_LIMIT)
            if (limitExceeded) {
                return@withContext Result.failure(IllegalStateException("RECHARGE_LIMIT_EXCEEDED"))
            }
            val wallet = walletDao.getWallet(userId) ?: Wallet(userId, 0, System.currentTimeMillis()).toEntity()
            val newBalance = wallet.balanceCents + amountCents
            val updated = wallet.copy(balanceCents = newBalance, updatedAt = System.currentTimeMillis())
            val transaction = WalletTransaction(
                id = UUID.randomUUID().toString(),
                userId = userId,
                orderId = null,
                type = TransactionType.RECHARGE,
                amountCents = amountCents,
                balanceAfterCents = newBalance,
                createdAt = System.currentTimeMillis(),
                reference = reference
            )
            walletDao.upsertWallet(updated)
            walletDao.insertTransaction(transaction.toEntity())
            balanceNotifier.notifyBalanceChanged(userId, amountCents, newBalance)
            Log.i("WalletRepository", "recharge $userId amount=$amountCents balance=$newBalance")
            Result.success(updated.toDomain())
        }
    }

    suspend fun withdraw(userId: String, amountCents: Long, reference: String?): Result<Wallet> {
        return withContext(Dispatchers.IO) {
            if (amountCents <= 0) {
                return@withContext Result.failure(IllegalArgumentException("INVALID_AMOUNT"))
            }
            val limitExceeded = exceedsDailyLimit(userId, TransactionType.WITHDRAW, amountCents, DAILY_WITHDRAW_LIMIT)
            if (limitExceeded) {
                return@withContext Result.failure(IllegalStateException("WITHDRAW_LIMIT_EXCEEDED"))
            }
            val wallet = walletDao.getWallet(userId) ?: Wallet(userId, 0, System.currentTimeMillis()).toEntity()
            if (wallet.balanceCents < amountCents) {
                return@withContext Result.failure(IllegalStateException("INSUFFICIENT_BALANCE"))
            }
            val newBalance = wallet.balanceCents - amountCents
            val updated = wallet.copy(balanceCents = newBalance, updatedAt = System.currentTimeMillis())
            val transaction = WalletTransaction(
                id = UUID.randomUUID().toString(),
                userId = userId,
                orderId = null,
                type = TransactionType.WITHDRAW,
                amountCents = -amountCents,
                balanceAfterCents = newBalance,
                createdAt = System.currentTimeMillis(),
                reference = reference
            )
            walletDao.upsertWallet(updated)
            walletDao.insertTransaction(transaction.toEntity())
            balanceNotifier.notifyBalanceChanged(userId, -amountCents, newBalance)
            Log.i("WalletRepository", "withdraw $userId amount=$amountCents balance=$newBalance")
            Result.success(updated.toDomain())
        }
    }

    suspend fun pay(userId: String, orderId: String, amountCents: Long): Result<Wallet> {
        return withContext(Dispatchers.IO) {
            val wallet = walletDao.getWallet(userId) ?: Wallet(userId, 0, System.currentTimeMillis()).toEntity()
            if (amountCents <= 0) {
                return@withContext Result.failure(IllegalArgumentException("INVALID_AMOUNT"))
            }
            if (wallet.balanceCents < amountCents) {
                return@withContext Result.failure(IllegalStateException("INSUFFICIENT_BALANCE"))
            }
            val newBalance = wallet.balanceCents - amountCents
            val updated = wallet.copy(balanceCents = newBalance, updatedAt = System.currentTimeMillis())
            val transaction = WalletTransaction(
                id = UUID.randomUUID().toString(),
                userId = userId,
                orderId = orderId,
                type = TransactionType.PAYMENT,
                amountCents = -amountCents,
                balanceAfterCents = newBalance,
                createdAt = System.currentTimeMillis(),
                reference = "ORDER_PAY"
            )
            walletDao.upsertWallet(updated)
            walletDao.insertTransaction(transaction.toEntity())
            balanceNotifier.notifyBalanceChanged(userId, -amountCents, newBalance)
            Log.i("WalletRepository", "pay $userId order=$orderId amount=$amountCents balance=$newBalance")
            Result.success(updated.toDomain())
        }
    }

    suspend fun refund(userId: String, orderId: String, amountCents: Long): Result<Wallet> {
        return withContext(Dispatchers.IO) {
            if (amountCents <= 0) {
                return@withContext Result.failure(IllegalArgumentException("INVALID_AMOUNT"))
            }
            val wallet = walletDao.getWallet(userId) ?: Wallet(userId, 0, System.currentTimeMillis()).toEntity()
            val newBalance = wallet.balanceCents + amountCents
            val updated = wallet.copy(balanceCents = newBalance, updatedAt = System.currentTimeMillis())
            val transaction = WalletTransaction(
                id = UUID.randomUUID().toString(),
                userId = userId,
                orderId = orderId,
                type = TransactionType.REFUND,
                amountCents = amountCents,
                balanceAfterCents = newBalance,
                createdAt = System.currentTimeMillis(),
                reference = "ORDER_REFUND"
            )
            walletDao.upsertWallet(updated)
            walletDao.insertTransaction(transaction.toEntity())
            balanceNotifier.notifyBalanceChanged(userId, amountCents, newBalance)
            Log.i("WalletRepository", "refund $userId order=$orderId amount=$amountCents balance=$newBalance")
            Result.success(updated.toDomain())
        }
    }

    suspend fun reconcileLedger(userId: String): Result<Boolean> {
        return withContext(Dispatchers.IO) {
            val wallet = walletDao.getWallet(userId) ?: Wallet(userId, 0, 0).toEntity()
            val sum = walletDao.sumAll(userId)
            val ok = wallet.balanceCents == sum
            Log.i("WalletRepository", "reconcile $userId balance=${wallet.balanceCents} sum=$sum ok=$ok")
            Result.success(ok)
        }
    }

    private suspend fun exceedsDailyLimit(userId: String, type: TransactionType, amount: Long, limit: Long): Boolean {
        val range = todayRange()
        val sum = walletDao.sumByTypeInRange(userId, type.name, range.first, range.second)
        return sum + amount > limit
    }

    private fun todayRange(): Pair<Long, Long> {
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        val start = cal.timeInMillis
        cal.add(Calendar.DAY_OF_YEAR, 1)
        val end = cal.timeInMillis - 1
        return start to end
    }

    companion object {
        private const val DAILY_RECHARGE_LIMIT = 500_000L
        private const val DAILY_WITHDRAW_LIMIT = 200_000L
    }
}
