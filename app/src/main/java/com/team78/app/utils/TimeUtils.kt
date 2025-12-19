package com.team78.app.utils

import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.Date

object TimeUtils {
    fun getRelativeTime(timestamp: String): String {
        return try {
            // Supabase returns timestamps like "2023-10-27T10:00:00+00:00" or similar ISO 8601
            val instant = Instant.parse(timestamp)
            val now = Instant.now()
            
            val diffInSeconds = ChronoUnit.SECONDS.between(instant, now)
            val diffInMinutes = ChronoUnit.MINUTES.between(instant, now)
            val diffInHours = ChronoUnit.HOURS.between(instant, now)
            val diffInDays = ChronoUnit.DAYS.between(instant, now)
            
            when {
                diffInSeconds < 60 -> "Just now"
                diffInMinutes < 60 -> "${diffInMinutes}m ago"
                diffInHours < 24 -> "${diffInHours}h ago"
                diffInDays < 7 -> "${diffInDays}d ago"
                else -> "${diffInDays}d ago" // or format date
            }
        } catch (e: Exception) {
            "Recently"
        }
    }
}
