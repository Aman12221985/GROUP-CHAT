package com.example.groupchat.models

/**
 * Message data model
 * Represents a chat message in a group
 */
data class Message(
    val messageId: String = "",
    val groupId: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val content: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val type: MessageType = MessageType.TEXT
) {
    // No-argument constructor for Firebase
    constructor() : this("", "", "", "", "", 0L, MessageType.TEXT)
    
    fun toMap(): Map<String, Any> {
        return mapOf(
            "messageId" to messageId,
            "groupId" to groupId,
            "senderId" to senderId,
            "senderName" to senderName,
            "content" to content,
            "timestamp" to timestamp,
            "type" to type.name
        )
    }
}

enum class MessageType {
    TEXT,
    IMAGE,
    SYSTEM
}
