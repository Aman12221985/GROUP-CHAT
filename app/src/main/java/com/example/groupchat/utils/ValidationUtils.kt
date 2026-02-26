package com.example.groupchat.utils

/**
 * Validation utility for input validation
 */
object ValidationUtils {
    
    /**
     * Validates group name
     */
    fun isValidGroupName(name: String): Pair<Boolean, String> {
        return when {
            name.isBlank() -> false to "Group name cannot be empty"
            name.length < 3 -> false to "Group name must be at least 3 characters"
            name.length > 50 -> false to "Group name must be less than 50 characters"
            else -> true to ""
        }
    }
    
    /**
     * Validates message content
     */
    fun isValidMessage(content: String): Pair<Boolean, String> {
        return when {
            content.isBlank() -> false to "Message cannot be empty"
            content.length > 5000 -> false to "Message is too long"
            else -> true to ""
        }
    }
    
    /**
     * Validates display name
     */
    fun isValidDisplayName(name: String): Pair<Boolean, String> {
        return when {
            name.isBlank() -> false to "Display name cannot be empty"
            name.length < 2 -> false to "Display name must be at least 2 characters"
            name.length > 30 -> false to "Display name must be less than 30 characters"
            else -> true to ""
        }
    }
}
