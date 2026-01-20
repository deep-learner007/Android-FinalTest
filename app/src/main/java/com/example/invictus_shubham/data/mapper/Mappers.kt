package com.example.invictus_shubham.data.mapper

import com.example.invictus_shubham.data.local.entity.BookEntity
import com.example.invictus_shubham.data.local.entity.ChatSessionEntity
import com.example.invictus_shubham.data.local.entity.MessageEntity
import com.example.invictus_shubham.data.local.entity.OrderEntity
import com.example.invictus_shubham.data.local.entity.OrderHistoryEntity
import com.example.invictus_shubham.data.local.entity.UserEntity
import com.example.invictus_shubham.data.local.entity.WalletEntity
import com.example.invictus_shubham.data.local.entity.WalletTransactionEntity
import com.example.invictus_shubham.domain.model.Book
import com.example.invictus_shubham.domain.model.ChatSession
import com.example.invictus_shubham.domain.model.Message
import com.example.invictus_shubham.domain.model.Order
import com.example.invictus_shubham.domain.model.OrderHistory
import com.example.invictus_shubham.domain.model.OrderStatus
import com.example.invictus_shubham.domain.model.TransactionType
import com.example.invictus_shubham.domain.model.Wallet
import com.example.invictus_shubham.domain.model.WalletTransaction
import com.example.invictus_shubham.domain.model.User

fun UserEntity.toDomain() = User(
    id = id,
    name = name,
    email = email,
    phone = phone
)

fun BookEntity.toDomain() = Book(
    id = id,
    title = title,
    author = author,
    bookType = bookType,
    branch = branch,
    semester = semester,
    course = course,
    condition = condition,
    price = price,
    sellerId = sellerId,
    sellerName = sellerName,
    seller = seller,
    phone = phone,
    imageUrl = imageUrl,
    userEmail = userEmail,
    publishDate = publishDate,
    description = description,
    isSold = isSold
)

fun MessageEntity.toDomain() = Message(
    id = id,
    senderId = senderId,
    receiverId = receiverId,
    content = content,
    timestamp = timestamp,
    isRead = isRead
)

fun ChatSessionEntity.toDomain() = ChatSession(
    id = id,
    userId = userId,
    otherUserId = otherUserId,
    otherUserName = otherUserName,
    lastMessage = lastMessage,
    lastMessageTime = lastMessageTime,
    unreadCount = unreadCount
)

fun OrderEntity.toDomain() = Order(
    id = id,
    bookId = bookId,
    buyerId = buyerId,
    sellerId = sellerId,
    status = mapOrderStatus(status),
    createdAt = createdAt,
    updatedAt = updatedAt,
    bookTitle = bookTitle,
    bookAuthor = bookAuthor,
    bookImageUrl = bookImageUrl,
    bookCondition = bookCondition,
    bookBranch = bookBranch,
    bookSemester = bookSemester,
    bookCourse = bookCourse,
    unitPriceCents = unitPriceCents,
    quantity = quantity,
    totalPriceCents = totalPriceCents,
    paymentStatus = paymentStatus,
    paymentMethod = paymentMethod,
    lastError = lastError
)

fun Book.toEntity() = BookEntity(
    id = id,
    title = title,
    author = author,
    bookType = bookType,
    branch = branch,
    semester = semester,
    course = course,
    condition = condition,
    price = price,
    sellerId = sellerId,
    sellerName = sellerName,
    seller = seller,
    phone = phone,
    imageUrl = imageUrl,
    userEmail = userEmail,
    publishDate = publishDate,
    description = description,
    isSold = isSold
)

fun Message.toEntity() = MessageEntity(
    id = id,
    senderId = senderId,
    receiverId = receiverId,
    content = content,
    timestamp = timestamp,
    isRead = isRead
)

fun ChatSession.toEntity() = ChatSessionEntity(
    id = id,
    userId = userId,
    otherUserId = otherUserId,
    otherUserName = otherUserName,
    lastMessage = lastMessage,
    lastMessageTime = lastMessageTime,
    unreadCount = unreadCount
)

fun Order.toEntity() = OrderEntity(
    id = id,
    bookId = bookId,
    buyerId = buyerId,
    sellerId = sellerId,
    status = status.name,
    createdAt = createdAt,
    updatedAt = updatedAt,
    bookTitle = bookTitle,
    bookAuthor = bookAuthor,
    bookImageUrl = bookImageUrl,
    bookCondition = bookCondition,
    bookBranch = bookBranch,
    bookSemester = bookSemester,
    bookCourse = bookCourse,
    unitPriceCents = unitPriceCents,
    quantity = quantity,
    totalPriceCents = totalPriceCents,
    paymentStatus = paymentStatus,
    paymentMethod = paymentMethod,
    lastError = lastError
)

fun WalletEntity.toDomain() = Wallet(
    userId = userId,
    balanceCents = balanceCents,
    updatedAt = updatedAt
)

fun Wallet.toEntity() = WalletEntity(
    userId = userId,
    balanceCents = balanceCents,
    updatedAt = updatedAt
)

fun WalletTransactionEntity.toDomain() = WalletTransaction(
    id = id,
    userId = userId,
    orderId = orderId,
    type = runCatching { TransactionType.valueOf(type) }.getOrDefault(TransactionType.PAYMENT),
    amountCents = amountCents,
    balanceAfterCents = balanceAfterCents,
    createdAt = createdAt,
    reference = reference
)

fun WalletTransaction.toEntity() = WalletTransactionEntity(
    id = id,
    userId = userId,
    orderId = orderId,
    type = type.name,
    amountCents = amountCents,
    balanceAfterCents = balanceAfterCents,
    createdAt = createdAt,
    reference = reference
)

fun OrderHistoryEntity.toDomain() = OrderHistory(
    id = id,
    orderId = orderId,
    fromStatus = mapOrderStatus(fromStatus),
    toStatus = mapOrderStatus(toStatus),
    note = note,
    changedAt = changedAt
)

fun OrderHistory.toEntity() = OrderHistoryEntity(
    id = id,
    orderId = orderId,
    fromStatus = fromStatus.name,
    toStatus = toStatus.name,
    note = note,
    changedAt = changedAt
)

private fun mapOrderStatus(raw: String): OrderStatus {
    return when (raw) {
        "CREATED" -> OrderStatus.PENDING_PAYMENT
        "CONFIRMED" -> OrderStatus.PAID
        "SHIPPED" -> OrderStatus.SHIPPING
        else -> runCatching { OrderStatus.valueOf(raw) }.getOrDefault(OrderStatus.PENDING_PAYMENT)
    }
}
