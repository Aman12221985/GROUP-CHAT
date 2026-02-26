package com.example.groupchat.utils

import java.security.SecureRandom
import kotlin.math.abs

/**
 * Utility class for generating secure, collision-free unique group IDs
 * Generates human-readable and shareable group codes
 */
object GroupIdGenerator {
    
    private const val CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789" // Excludes ambiguous characters
    private const val CODE_LENGTH = 8
    private val secureRandom = SecureRandom()
    
    /**
     * Generates a unique, human-readable group ID
     * Format: XXXX-XXXX (8 characters with hyphen for readability)
     * Example: A3K7-M9P2
     */
    fun generateGroupId(): String {
        val code = StringBuilder()
        repeat(CODE_LENGTH) {
            code.append(CHARS[secureRandom.nextInt(CHARS.length)])
        }
        // Add hyphen in middle for readability
        return code.toString().chunked(4).joinToString("-")
    }
    
    /**
     * Generates a unique message ID using timestamp and random component
     */
    fun generateMessageId(): String {
        val timestamp = System.currentTimeMillis()
        val random = abs(secureRandom.nextInt())
        return "msg_${timestamp}_${random}"
    }
    
    /**
     * Validates group ID format
     * Returns true if the format is valid (XXXX-XXXX)
     */
    fun isValidGroupIdFormat(groupId: String): Boolean {
        if (groupId.isBlank()) return false
        
        // Remove hyphen for validation
        val cleanId = groupId.replace("-", "")
        
        // Check length
        if (cleanId.length != CODE_LENGTH) return false
        
        // Check all characters are valid
        return cleanId.all { it in CHARS }
    }
    
    /**
     * Normalizes group ID by removing spaces and converting to uppercase
     */
    fun normalizeGroupId(groupId: String): String {
        return groupId.trim()
            .replace(" ", "")
            .uppercase()
            .let { 
                // Add hyphen if not present
                if (it.length == CODE_LENGTH && !it.contains("-")) {
                    it.chunked(4).joinToString("-")
                } else {
                    it
                }
            }
    }
}
