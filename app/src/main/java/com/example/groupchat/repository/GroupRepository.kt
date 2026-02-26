package com.example.groupchat.repository

import com.example.groupchat.models.Group
import com.example.groupchat.models.GroupMember
import com.example.groupchat.models.MemberRole
import com.example.groupchat.utils.GroupIdGenerator
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

/**
 * Repository for group-related operations
 * Handles group creation, joining, and management
 */
class GroupRepository {
    
    private val database = FirebaseDatabase.getInstance()
    private val groupsRef = database.getReference("groups")
    private val groupMembersRef = database.getReference("groupMembers")
    private val userGroupsRef = database.getReference("userGroups")
    
    /**
     * Create a new group with unique ID
     * POST /groups/create equivalent
     */
    suspend fun createGroup(groupName: String, creatorUserId: String): Result<Group> {
        return try {
            // Generate unique group ID
            var groupId = GroupIdGenerator.generateGroupId()
            
            // Ensure uniqueness (extremely unlikely to collide with secure random)
            var exists = checkGroupExists(groupId)
            var attempts = 0
            while (exists && attempts < 5) {
                groupId = GroupIdGenerator.generateGroupId()
                exists = checkGroupExists(groupId)
                attempts++
            }
            
            if (exists) {
                return Result.failure(Exception("Failed to generate unique group ID"))
            }
            
            // Create group
            val group = Group(
                groupId = groupId,
                groupName = groupName,
                creatorUserId = creatorUserId,
                memberUserIds = listOf(creatorUserId),
                createdAt = System.currentTimeMillis()
            )
            
            // Save group
            groupsRef.child(groupId).setValue(group.toMap()).await()
            
            // Add creator as member
            val member = GroupMember(
                userId = creatorUserId,
                groupId = groupId,
                joinedAt = System.currentTimeMillis(),
                role = MemberRole.CREATOR
            )
            groupMembersRef.child(groupId).child(creatorUserId).setValue(member.toMap()).await()
            
            // Add to user's groups list
            userGroupsRef.child(creatorUserId).child(groupId).setValue(true).await()
            
            Result.success(group)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Join an existing group using group ID
     * POST /groups/join equivalent
     */
    suspend fun joinGroup(groupId: String, userId: String): Result<Group> {
        return try {
            // Validate group ID format
            val normalizedId = GroupIdGenerator.normalizeGroupId(groupId)
            if (!GroupIdGenerator.isValidGroupIdFormat(normalizedId)) {
                return Result.failure(Exception("Invalid group ID format"))
            }
            
            // Check if group exists
            val groupSnapshot = groupsRef.child(normalizedId).get().await()
            if (!groupSnapshot.exists()) {
                return Result.failure(Exception("Group not found. Please check the Group ID."))
            }
            
            val group = groupSnapshot.getValue(Group::class.java)
                ?: return Result.failure(Exception("Failed to load group data"))
            
            // Check if user is already a member
            val isMember = group.memberUserIds.contains(userId)
            if (isMember) {
                return Result.failure(Exception("You are already a member of this group"))
            }
            
            // Add user to group members list
            val updatedMembers = group.memberUserIds + userId
            groupsRef.child(normalizedId).child("memberUserIds").setValue(updatedMembers).await()
            
            // Add member record
            val member = GroupMember(
                userId = userId,
                groupId = normalizedId,
                joinedAt = System.currentTimeMillis(),
                role = MemberRole.MEMBER
            )
            groupMembersRef.child(normalizedId).child(userId).setValue(member.toMap()).await()
            
            // Add to user's groups list
            userGroupsRef.child(userId).child(normalizedId).setValue(true).await()
            
            Result.success(group.copy(memberUserIds = updatedMembers))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Get all groups for a user
     */
    fun getUserGroups(userId: String): Flow<List<Group>> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val groups = mutableListOf<Group>()
                for (groupSnapshot in snapshot.children) {
                    groupSnapshot.getValue(Group::class.java)?.let {
                        groups.add(it)
                    }
                }
                // Sort by last message time
                groups.sortByDescending { it.lastMessageTime }
                trySend(groups)
            }
            
            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }
        
        // Get user's group IDs first, then fetch group details
        val userGroupsListener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val groupIds = snapshot.children.mapNotNull { it.key }
                
                if (groupIds.isEmpty()) {
                    trySend(emptyList())
                    return
                }
                
                // Fetch all groups
                val groupsListener = object : ValueEventListener {
                    override fun onDataChange(groupsSnapshot: DataSnapshot) {
                        val groups = groupIds.mapNotNull { groupId ->
                            groupsSnapshot.child(groupId).getValue(Group::class.java)
                        }
                        groups.sortedByDescending { it.lastMessageTime }
                        trySend(groups)
                    }
                    
                    override fun onCancelled(error: DatabaseError) {
                        close(error.toException())
                    }
                }
                
                groupsRef.addValueEventListener(groupsListener)
            }
            
            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }
        
        userGroupsRef.child(userId).addValueEventListener(userGroupsListener)
        
        awaitClose {
            userGroupsRef.child(userId).removeEventListener(userGroupsListener)
        }
    }
    
    /**
     * Get group by ID
     */
    suspend fun getGroupById(groupId: String): Group? {
        return try {
            val snapshot = groupsRef.child(groupId).get().await()
            snapshot.getValue(Group::class.java)
        } catch (e: Exception) {
            null
        }
    }
    
    /**
     * Get group members count
     */
    suspend fun getGroupMemberCount(groupId: String): Int {
        return try {
            val snapshot = groupMembersRef.child(groupId).get().await()
            snapshot.childrenCount.toInt()
        } catch (e: Exception) {
            0
        }
    }
    
    /**
     * Check if group exists
     */
    private suspend fun checkGroupExists(groupId: String): Boolean {
        return try {
            val snapshot = groupsRef.child(groupId).get().await()
            snapshot.exists()
        } catch (e: Exception) {
            false
        }
    }
    
    /**
     * Update last message info
     */
    suspend fun updateLastMessage(groupId: String, lastMessage: String, timestamp: Long) {
        try {
            val updates = mapOf(
                "lastMessage" to lastMessage,
                "lastMessageTime" to timestamp
            )
            groupsRef.child(groupId).updateChildren(updates).await()
        } catch (e: Exception) {
            // Ignore error
        }
    }
}
