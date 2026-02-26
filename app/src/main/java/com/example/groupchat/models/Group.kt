package com.example.groupchat.models

/**
 * Group data model
 * Represents a chat group with unique ID
 */
data class Group(
    val groupId: String = "",
    val groupName: String = "",
    val creatorUserId: String = "",
    val memberUserIds: List<String> = emptyList(),
    val createdAt: Long = System.currentTimeMillis(),
    val lastMessageTime: Long = System.currentTimeMillis(),
    val lastMessage: String = ""
) {
    // No-argument constructor for Firebase
    constructor() : this("", "", "", emptyList(), 0L, 0L, "")
    
    fun toMap(): Map<String, Any> {
        return mapOf(
            "groupId" to groupId,
            "groupName" to groupName,
            "creatorUserId" to creatorUserId,
            "memberUserIds" to memberUserIds,
            "createdAt" to createdAt,
            "lastMessageTime" to lastMessageTime,
            "lastMessage" to lastMessage
        )
    }
}
