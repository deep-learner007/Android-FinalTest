package com.example.invictus_shubham.data.repository

import com.example.invictus_shubham.data.local.dao.ChatSessionDao
import com.example.invictus_shubham.data.local.dao.MessageDao
import com.example.invictus_shubham.data.local.dao.UserDao
import com.example.invictus_shubham.data.mapper.toDomain
import com.example.invictus_shubham.data.mapper.toEntity
import com.example.invictus_shubham.domain.model.ChatSession
import com.example.invictus_shubham.domain.model.Message
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.util.UUID

class ChatRepository(
    private val messageDao: MessageDao,
    private val chatSessionDao: ChatSessionDao,
    private val userDao: UserDao
) {
    fun getSessions(userId: String): Flow<List<ChatSession>> =
        chatSessionDao.getSessions(userId).map { list -> list.map { it.toDomain() } }

    fun getConversation(userId: String, otherUserId: String): Flow<List<Message>> =
        messageDao.getConversation(userId, otherUserId).map { list -> list.map { it.toDomain() } }

    suspend fun sendMessage(senderId: String, receiverId: String, content: String): Result<Message> {
        return withContext(Dispatchers.IO) {
            val message = Message(
                id = UUID.randomUUID().toString(),
                senderId = senderId,
                receiverId = receiverId,
                content = content,
                timestamp = System.currentTimeMillis(),
                isRead = false
            )
            messageDao.insert(message.toEntity())
            val otherUserName = userDao.getById(receiverId)?.name ?: "未知用户"
            val sessionId = "${senderId}_$receiverId"
            val otherSessionId = "${receiverId}_$senderId"
            chatSessionDao.upsert(
                ChatSession(
                    id = sessionId,
                    userId = senderId,
                    otherUserId = receiverId,
                    otherUserName = otherUserName,
                    lastMessage = content,
                    lastMessageTime = message.timestamp,
                    unreadCount = 0
                ).toEntity()
            )
            val senderName = userDao.getById(senderId)?.name ?: "未知用户"
            chatSessionDao.upsert(
                ChatSession(
                    id = otherSessionId,
                    userId = receiverId,
                    otherUserId = senderId,
                    otherUserName = senderName,
                    lastMessage = content,
                    lastMessageTime = message.timestamp,
                    unreadCount = 1
                ).toEntity()
            )
            Result.success(message)
        }
    }

    suspend fun markRead(userId: String, otherUserId: String) {
        withContext(Dispatchers.IO) { messageDao.markRead(userId, otherUserId) }
    }
}
