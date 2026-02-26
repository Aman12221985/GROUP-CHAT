package com.example.groupchat.repository

import com.example.groupchat.models.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

/**
 * Repository for user-related operations
 * Handles user authentication and profile management
 */
class UserRepository {
    
    private val auth = FirebaseAuth.getInstance()
    private val database = FirebaseDatabase.getInstance()
    private val usersRef = database.getReference("users")
    
    /**
     * Get current user ID
     */
    fun getCurrentUserId(): String? = auth.currentUser?.uid
    
    /**
     * Get current user
     */
    suspend fun getCurrentUser(): User? {
        val userId = getCurrentUserId() ?: return null
        return getUserById(userId)
    }
    
    /**
     * Get user by ID
     */
    suspend fun getUserById(userId: String): User? {
        return try {
            val snapshot = usersRef.child(userId).get().await()
            snapshot.getValue(User::class.java)
        } catch (e: Exception) {
            null
        }
    }
    
    /**
     * Create or update user profile
     */
    suspend fun createOrUpdateUser(user: User): Result<Unit> {
        return try {
            usersRef.child(user.userId).setValue(user.toMap()).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Sign in anonymously and create user profile
     */
    suspend fun signInAnonymously(displayName: String): Result<User> {
        return try {
            val authResult = auth.signInAnonymously().await()
            val userId = authResult.user?.uid ?: throw Exception("Failed to get user ID")
            
            val user = User(
                userId = userId,
                displayName = displayName,
                email = "",
                photoUrl = ""
            )
            
            createOrUpdateUser(user)
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Update user display name
     */
    suspend fun updateDisplayName(userId: String, displayName: String): Result<Unit> {
        return try {
            usersRef.child(userId).child("displayName").setValue(displayName).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Check if user is authenticated
     */
    fun isUserAuthenticated(): Boolean = auth.currentUser != null
}
