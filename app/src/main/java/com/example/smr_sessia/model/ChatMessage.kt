package com.example.smr_sessia.model

/**
 * Модель сообщения в чате
 */
data class ChatMessage(
    val text: String,
    val isUser: Boolean, // true - сообщение от пользователя, false - от AI
    val timestamp: Long = System.currentTimeMillis()
)

