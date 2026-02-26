package com.example.groupchat.repository

import com.example.groupchat.models.Message
import com.example.groupchat.models.MessageType
import com.example.groupchat.utils.GroupIdGenerator
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.Query
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

/**
 * Repository for message-related operations
 * Handles real-time messaging with Firebase Realtime Database
 * GET /groups/{groupId}/messages and POST /groups/{groupId}/messages equivalent
 */
class MessageRepository {
    
    private val database = FirebaseDatabase.getInstance()
    private val messagesRef = database.getReference("messages")
    private val groupRepository = GroupRepository()
    
    /**
     * Send a message to a group
     * POST /groups/{groupId}/messages equivalent
     */
    suspend fun sendMessage(
        groupId: String,
        senderId: String,
        senderName: String,
        content: String,
        type: MessageType = MessageType.TEXT
    ): Result<Message> {
        return try {
            val messageId = GroupIdGenerator.generateMessageId()
            val timestamp = System.currentTimeMillis()
            
            val message = Message(
                messageId = messageId,
                groupId = groupId,
                senderId = senderId,
                senderName = senderName,
                content = content,
                timestamp = timestamp,
                type = type
            )
            
            // Save message
            messagesRef.child(groupId).child(messageId).setValue(message.toMap()).await()
            
            // Update group's last message
            groupRepository.updateLastMessage(
                groupId = groupId,
                lastMessage = if (type == MessageType.TEXT) content else "[${type.name}]",
                timestamp = timestamp
            )
            
            Result.success(message)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Get messages for a group in real-time
     * GET /groups/{groupId}/messages equivalent
     * Returns a Flow that emits new messages as they arrive
     */
    fun getGroupMessages(groupId: String, limit: Int = 100): Flow<List<Message>> = callbackFlow {
        val query: Query = messagesRef.child(groupId)
            .orderByChild("timestamp")
            .limitToLast(limit)
        
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val messages = mutableListOf<Message>()
                for (messageSnapshot in snapshot.children) {
                    messageSnapshot.getValue(Message::class.java)?.let {
                        messages.add(it)
                    }
                }
                // Sort by timestamp ascending (oldest first)
                messages.sortBy { it.timestamp }
                trySend(messages)
            }
            
            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }
        
        query.addValueEventListener(listener)
        
        awaitClose {
            query.removeEventListener(listener)
        }
    }
    
    /**
     * Load previous messages (pagination support)
     */
    suspend fun loadPreviousMessages(
        groupId: String,
        beforeTimestamp: Long,
        limit: Int = 50
    ): List<Message> {
        return try {
            val snapshot = messagesRef.child(groupId)
                .orderByChild("timestamp")
                .endBefore(beforeTimestamp.toDouble())
                .limitToLast(limit)
                .get()
                .await()
            
            val messages = mutableListOf<Message>()
            for (messageSnapshot in snapshot.children) {
                messageSnapshot.getValue(Message::class.java)?.let {
                    messages.add(it)
                }
            }
            messages.sortBy { it.timestamp }
            messages
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    /**
     * Delete a message
     */
    suspend fun deleteMessage(groupId: String, messageId: String): Result<Unit> {
        return try {
            messagesRef.child(groupId).child(messageId).removeValue().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Get message count for a group
     */
    suspend fun getMessageCount(groupId: String): Long {
        return try {
            val snapshot = messagesRef.child(groupId).get().await()
            snapshot.childrenCount
        } catch (e: Exception) {
            0L
        }
    }
}
