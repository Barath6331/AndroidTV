package com.reelora.tv.domain.repository

import com.reelora.tv.domain.model.MediaItem
import com.reelora.tv.domain.model.MediaType
import com.reelora.tv.domain.model.RecentActivity
import com.reelora.tv.domain.model.WatchProgress
import com.reelora.tv.domain.model.WatchlistItem
import kotlinx.coroutines.flow.Flow

interface UserLibraryRepository {
    fun observeWatchlist(profileId: Long): Flow<List<WatchlistItem>>
    fun observeIsInWatchlist(profileId: Long, contentId: Int, mediaType: MediaType): Flow<Boolean>
    suspend fun addToWatchlist(profileId: Long, item: MediaItem)
    suspend fun removeFromWatchlist(profileId: Long, contentId: Int, mediaType: MediaType)
    suspend fun toggleWatchlist(profileId: Long, item: MediaItem): Boolean

    fun observeContinueWatching(profileId: Long): Flow<List<WatchProgress>>
    suspend fun getWatchProgress(
        profileId: Long,
        contentId: Int,
        mediaType: MediaType,
        seasonNumber: Int? = null,
        episodeNumber: Int? = null
    ): WatchProgress?

    suspend fun saveWatchProgress(progress: WatchProgress)
    suspend fun clearWatchProgress(profileId: Long, contentId: Int, mediaType: MediaType)

    fun observeRecentActivity(profileId: Long, limit: Int = 20): Flow<List<RecentActivity>>
    suspend fun recordRecentView(profileId: Long, item: MediaItem)
}
