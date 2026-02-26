package com.example.groupchat.models

/**
 * GroupMember data model
 * Represents a member's relationship with a group
 */
data class GroupMember(
    val userId: String = "",
    val groupId: String = "",
    val joinedAt: Long = System.currentTimeMillis(),
    val role: MemberRole = MemberRole.MEMBER
) {
    // No-argument constructor for Firebase
    constructor() : this("", "", 0L, MemberRole.MEMBER)
    
    fun toMap(): Map<String, Any> {
        return mapOf(
            "userId" to userId,
            "groupId" to groupId,
            "joinedAt" to joinedAt,
            "role" to role.name
        )
    }
}

enum class MemberRole {
    CREATOR,
    ADMIN,
    MEMBER
}
