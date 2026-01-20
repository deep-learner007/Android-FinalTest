package com.example.invictus_shubham.data.repository

import android.util.Log
import com.example.invictus_shubham.data.local.dao.BookDao
import com.example.invictus_shubham.data.local.dao.OrderDao
import com.example.invictus_shubham.data.local.dao.OrderHistoryDao
import com.example.invictus_shubham.data.local.dao.UserDao
import com.example.invictus_shubham.data.mapper.toDomain
import com.example.invictus_shubham.data.mapper.toEntity
import com.example.invictus_shubham.data.notification.OrderStatusNotifier
import com.example.invictus_shubham.domain.model.Order
import com.example.invictus_shubham.domain.model.OrderHistory
import com.example.invictus_shubham.domain.model.OrderStatus
import com.example.invictus_shubham.util.PriceUtils
import com.example.invictus_shubham.domain.model.OrderStatus.PAID
import com.example.invictus_shubham.domain.model.OrderStatus.PENDING_PAYMENT
import com.example.invictus_shubham.domain.model.OrderStatus.SHIPPING
import com.example.invictus_shubham.domain.model.OrderStatus.COMPLETED
import com.example.invictus_shubham.domain.model.OrderStatus.CANCELED
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.util.UUID

class OrderRepository(
    private val orderDao: OrderDao,
    private val orderHistoryDao: OrderHistoryDao,
    private val bookDao: BookDao,
    private val userDao: UserDao,
    private val walletRepository: WalletRepository,
    private val orderStatusNotifier: OrderStatusNotifier
) {
    fun getOrdersForUser(userId: String): Flow<List<Order>> =
        orderDao.getOrdersForUser(userId).map { list -> list.map { it.toDomain() } }

    fun getOrdersForUserByStatus(userId: String, status: OrderStatus): Flow<List<Order>> =
        orderDao.getOrdersForUserByStatus(userId, status.name).map { list -> list.map { it.toDomain() } }

    fun searchOrders(userId: String, keyword: String): Flow<List<Order>> =
        orderDao.searchOrders(userId, "%$keyword%").map { list -> list.map { it.toDomain() } }

    fun history(orderId: String): Flow<List<OrderHistory>> =
        orderHistoryDao.historyForOrder(orderId).map { list -> list.map { it.toDomain() } }

    suspend fun getOrder(orderId: String): Order? = withContext(Dispatchers.IO) {
        orderDao.getById(orderId)?.toDomain()
    }

    suspend fun createOrder(
        bookId: String,
        buyerId: String,
        sellerId: String,
        quantity: Int,
        expectedPriceCents: Long?
    ): Result<Order> {
        return withContext(Dispatchers.IO) {
            val buyer = userDao.getByEmail(buyerId)
            val seller = userDao.getByEmail(sellerId)
            if (buyer == null || seller == null) {
                return@withContext Result.failure(IllegalStateException("USER_NOT_FOUND"))
            }
            if (buyerId == sellerId) {
                return@withContext Result.failure(IllegalStateException("BUYER_SELLER_SAME"))
            }
            val book = bookDao.getById(bookId) ?: return@withContext Result.failure(IllegalStateException("BOOK_NOT_FOUND"))
            if (book.isSold) {
                return@withContext Result.failure(IllegalStateException("BOOK_SOLD_OUT"))
            }
            if (book.sellerId != null && book.sellerId != sellerId) {
                return@withContext Result.failure(IllegalStateException("SELLER_MISMATCH"))
            }
            val unitPrice = PriceUtils.parsePriceCents(book.price)
            if (unitPrice <= 0) {
                return@withContext Result.failure(IllegalStateException("INVALID_PRICE"))
            }
            if (expectedPriceCents != null && expectedPriceCents > 0 && expectedPriceCents != unitPrice) {
                return@withContext Result.failure(IllegalStateException("PRICE_MISMATCH"))
            }
            if (quantity <= 0) {
                return@withContext Result.failure(IllegalArgumentException("INVALID_QUANTITY"))
            }
            val now = System.currentTimeMillis()
            val total = unitPrice * quantity
            val order = Order(
                id = UUID.randomUUID().toString(),
                bookId = bookId,
                buyerId = buyerId,
                sellerId = sellerId,
                status = PENDING_PAYMENT,
                createdAt = now,
                updatedAt = now,
                bookTitle = book.title,
                bookAuthor = book.author,
                bookImageUrl = book.imageUrl,
                bookCondition = book.condition,
                bookBranch = book.branch,
                bookSemester = book.semester,
                bookCourse = book.course,
                unitPriceCents = unitPrice,
                quantity = quantity,
                totalPriceCents = total,
                paymentStatus = "PENDING",
                paymentMethod = null,
                lastError = null
            )
            orderDao.insert(order.toEntity())
            insertHistory(order.id, "NONE", PENDING_PAYMENT.name, "订单创建")
            orderStatusNotifier.notifyStatusChanged(order.id, buyerId, PENDING_PAYMENT)
            Log.i("OrderRepository", "createOrder id=${order.id} buyer=$buyerId seller=$sellerId total=$total")
            Result.success(order)
        }
    }

    suspend fun updateStatus(orderId: String, status: OrderStatus): Result<Order> {
        return withContext(Dispatchers.IO) {
            val existing = orderDao.getById(orderId) ?: return@withContext Result.failure(IllegalStateException("ORDER_NOT_FOUND"))
            val current = runCatching { OrderStatus.valueOf(existing.status) }.getOrDefault(PENDING_PAYMENT)
            if (!isValidTransition(current, status)) {
                return@withContext Result.failure(IllegalStateException("INVALID_STATUS_TRANSITION"))
            }
            val updated = existing.copy(status = status.name, updatedAt = System.currentTimeMillis())
            orderDao.update(updated)
            insertHistory(existing.id, current.name, status.name, "状态更新")
            orderStatusNotifier.notifyStatusChanged(existing.id, existing.buyerId, status)
            orderStatusNotifier.notifyStatusChanged(existing.id, existing.sellerId, status)
            Log.i("OrderRepository", "updateStatus id=$orderId from=${current.name} to=${status.name}")
            Result.success(updated.toDomain())
        }
    }

    suspend fun payOrder(orderId: String, buyerId: String, paymentMethod: String): Result<Order> {
        return withContext(Dispatchers.IO) {
            val existing = orderDao.getById(orderId) ?: return@withContext Result.failure(IllegalStateException("ORDER_NOT_FOUND"))
            val current = runCatching { OrderStatus.valueOf(existing.status) }.getOrDefault(PENDING_PAYMENT)
            if (current != PENDING_PAYMENT) {
                return@withContext Result.failure(IllegalStateException("ORDER_NOT_PAYABLE"))
            }
            if (existing.buyerId != buyerId) {
                return@withContext Result.failure(IllegalStateException("BUYER_MISMATCH"))
            }
            val payResult = walletRepository.pay(buyerId, orderId, existing.totalPriceCents)
            if (payResult.isFailure) {
                val failed = existing.copy(lastError = payResult.exceptionOrNull()?.message, updatedAt = System.currentTimeMillis())
                orderDao.update(failed)
                insertHistory(existing.id, current.name, current.name, "支付失败")
                return@withContext Result.failure(IllegalStateException(payResult.exceptionOrNull()?.message ?: "PAYMENT_FAILED"))
            }
            val updated = existing.copy(
                status = PAID.name,
                paymentStatus = "PAID",
                paymentMethod = paymentMethod,
                updatedAt = System.currentTimeMillis(),
                lastError = null
            )
            orderDao.update(updated)
            orderStatusNotifier.notifyStatusChanged(existing.id, existing.buyerId, PAID)
            orderStatusNotifier.notifyStatusChanged(existing.id, existing.sellerId, PAID)
            val book = bookDao.getById(existing.bookId)
            if (book != null && !book.isSold) {
                bookDao.update(book.copy(isSold = true))
            }
            insertHistory(existing.id, current.name, PAID.name, "支付成功")
            Log.i("OrderRepository", "payOrder id=$orderId buyer=$buyerId total=${existing.totalPriceCents}")
            Result.success(updated.toDomain())
        }
    }

    suspend fun cancelOrder(orderId: String, userId: String): Result<Order> {
        return withContext(Dispatchers.IO) {
            val existing = orderDao.getById(orderId) ?: return@withContext Result.failure(IllegalStateException("ORDER_NOT_FOUND"))
            if (existing.buyerId != userId && existing.sellerId != userId) {
                return@withContext Result.failure(IllegalStateException("USER_NOT_ALLOWED"))
            }
            val current = runCatching { OrderStatus.valueOf(existing.status) }.getOrDefault(PENDING_PAYMENT)
            if (current == COMPLETED || current == CANCELED) {
                return@withContext Result.failure(IllegalStateException("ORDER_NOT_CANCELABLE"))
            }
            val updated = existing.copy(status = CANCELED.name, updatedAt = System.currentTimeMillis())
            orderDao.update(updated)
            if (current == PAID) {
                walletRepository.refund(existing.buyerId, orderId, existing.totalPriceCents)
            }
            insertHistory(existing.id, current.name, CANCELED.name, "订单取消")
            orderStatusNotifier.notifyStatusChanged(existing.id, existing.buyerId, CANCELED)
            orderStatusNotifier.notifyStatusChanged(existing.id, existing.sellerId, CANCELED)
            Log.i("OrderRepository", "cancelOrder id=$orderId user=$userId")
            Result.success(updated.toDomain())
        }
    }

    suspend fun verifyOrderConsistency(orderId: String): Result<Boolean> {
        return withContext(Dispatchers.IO) {
            val existing = orderDao.getById(orderId) ?: return@withContext Result.failure(IllegalStateException("ORDER_NOT_FOUND"))
            val book = bookDao.getById(existing.bookId) ?: return@withContext Result.success(false)
            val price = PriceUtils.parsePriceCents(book.price)
            val ok = existing.unitPriceCents == price && existing.bookTitle == book.title
            Log.i("OrderRepository", "verifyOrderConsistency id=$orderId ok=$ok")
            Result.success(ok)
        }
    }

    private suspend fun insertHistory(orderId: String, from: String, to: String, note: String) {
        orderHistoryDao.insert(
            com.example.invictus_shubham.domain.model.OrderHistory(
                id = UUID.randomUUID().toString(),
                orderId = orderId,
                fromStatus = runCatching { OrderStatus.valueOf(from) }.getOrDefault(PENDING_PAYMENT),
                toStatus = runCatching { OrderStatus.valueOf(to) }.getOrDefault(PENDING_PAYMENT),
                note = note,
                changedAt = System.currentTimeMillis()
            ).toEntity()
        )
    }

    private fun isValidTransition(current: OrderStatus, target: OrderStatus): Boolean {
        return when (current) {
            PENDING_PAYMENT -> target == PAID || target == CANCELED
            PAID -> target == SHIPPING || target == CANCELED
            SHIPPING -> target == COMPLETED
            COMPLETED -> false
            CANCELED -> false
        }
    }
}
