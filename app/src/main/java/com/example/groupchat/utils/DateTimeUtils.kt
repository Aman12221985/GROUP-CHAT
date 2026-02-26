package com.example.groupchat.utils

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

/**
 * Utility for formatting dates and times
 */
object DateTimeUtils {
    
    private val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
    private val dateFormat = SimpleDateFormat("MMM dd", Locale.getDefault())
    private val fullDateFormat = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault())
    
    /**
     * Formats timestamp to readable time
     * Returns "HH:mm" for today, "MMM dd" for this year, "MMM dd, yyyy" for older
     */
    fun formatMessageTime(timestamp: Long): String {
        val now = System.currentTimeMillis()
        val diff = now - timestamp
        
        return when {
            diff < TimeUnit.HOURS.toMillis(24) -> {
                timeFormat.format(Date(timestamp))
            }
            diff < TimeUnit.DAYS.toMillis(365) -> {
                dateFormat.format(Date(timestamp))
            }
            else -> {
                fullDateFormat.format(Date(timestamp))
            }
        }
    }
    
    /**
     * Formats timestamp to relative time (e.g., "Just now", "5 min ago")
     */
    fun formatRelativeTime(timestamp: Long): String {
        val now = System.currentTimeMillis()
        val diff = now - timestamp
        
        return when {
            diff < TimeUnit.MINUTES.toMillis(1) -> "Just now"
            diff < TimeUnit.HOURS.toMillis(1) -> {
                val minutes = TimeUnit.MILLISECONDS.toMinutes(diff)
                "$minutes min ago"
            }
            diff < TimeUnit.DAYS.toMillis(1) -> {
                val hours = TimeUnit.MILLISECONDS.toHours(diff)
                "$hours hour${if (hours > 1) "s" else ""} ago"
            }
            diff < TimeUnit.DAYS.toMillis(7) -> {
                val days = TimeUnit.MILLISECONDS.toDays(diff)
                "$days day${if (days > 1) "s" else ""} ago"
            }
            else -> {
                dateFormat.format(Date(timestamp))
            }
        }
    }
}
