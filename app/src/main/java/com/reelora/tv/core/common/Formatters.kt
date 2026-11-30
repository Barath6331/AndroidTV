package com.reelora.tv.core.common

import java.util.Locale

object Formatters {
    fun formatYear(dateString: String?): String? {
        if (dateString.isNullOrBlank()) return null
        return dateString.trim().take(4).takeIf { it.length == 4 && it.all(Char::isDigit) }
    }

    fun formatRating(rating: Double?): String? {
        if (rating == null || rating <= 0.0) return null
        return String.format(Locale.US, "%.1f", rating)
    }

    fun formatRuntimeMinutes(minutes: Int?): String? {
        if (minutes == null || minutes <= 0) return null
        val hours = minutes / 60
        val mins = minutes % 60
        return when {
            hours > 0 && mins > 0 -> "${hours}h ${mins}m"
            hours > 0 -> "${hours}h"
            else -> "${mins}m"
        }
    }

    fun formatRemainingDuration(positionMs: Long, durationMs: Long): String? {
        if (durationMs <= 0L) return null
        val remainingMs = (durationMs - positionMs).coerceAtLeast(0L)
        val totalSeconds = remainingMs / 1000L
        val minutes = totalSeconds / 60L
        val seconds = totalSeconds % 60L
        return when {
            minutes >= 60 -> {
                val hours = minutes / 60L
                val remMinutes = minutes % 60L
                "${hours}h ${remMinutes}m left"
            }
            minutes > 0 -> "${minutes}m left"
            else -> "${seconds}s left"
        }
    }

    fun formatPlaybackTime(ms: Long): String {
        val safeMs = ms.coerceAtLeast(0L)
        val totalSeconds = safeMs / 1000L
        val hours = totalSeconds / 3600L
        val minutes = (totalSeconds % 3600L) / 60L
        val seconds = totalSeconds % 60L
        return if (hours > 0L) {
            String.format(Locale.US, "%d:%02d:%02d", hours, minutes, seconds)
        } else {
            String.format(Locale.US, "%02d:%02d", minutes, seconds)
        }
    }
}
