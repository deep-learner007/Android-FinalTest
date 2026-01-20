package com.example.invictus_shubham.domain.model

data class ChatSession(
    val id: String,
    val userId: String,
    val otherUserId: String,
    val otherUserName: String,
    val lastMessage: String,
    val lastMessageTime: Long,
    val unreadCount: Int
)
