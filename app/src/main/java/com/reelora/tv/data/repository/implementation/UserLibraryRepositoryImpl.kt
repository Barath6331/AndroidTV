package com.reelora.tv.data.repository.implementation

import com.reelora.tv.core.common.IoDispatcher
import com.reelora.tv.data.local.dao.RecentActivityDao
import com.reelora.tv.data.local.dao.WatchProgressDao
import com.reelora.tv.data.local.dao.WatchlistDao
import com.reelora.tv.data.local.entity.RecentActivityEntity
import com.reelora.tv.data.local.entity.WatchlistEntity
import com.reelora.tv.data.mapper.buildProgressContentKey
import com.reelora.tv.data.mapper.toDomain
import com.reelora.tv.data.mapper.toEntity
import com.reelora.tv.domain.model.MediaItem
import com.reelora.tv.domain.model.MediaType
import com.reelora.tv.domain.model.RecentActivity
import com.reelora.tv.domain.model.WatchProgress
import com.reelora.tv.domain.model.WatchlistItem
import com.reelora.tv.domain.repository.UserLibraryRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserLibraryRepositoryImpl @Inject constructor(
    private val watchlistDao: WatchlistDao,
    private val watchProgressDao: WatchProgressDao,
    private val recentActivityDao: RecentActivityDao,
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : UserLibraryRepository {

    override fun observeWatchlist(profileId: Long): Flow<List<WatchlistItem>> =
        watchlistDao.observeWatchlist(profileId).map { list -> list.map { it.toDomain() } }

    override fun observeIsInWatchlist(
        profileId: Long,
        contentId: Int,
        mediaType: MediaType
    ): Flow<Boolean> =
        watchlistDao.observeIsInWatchlist(profileId, contentId, mediaType.apiValue)

    override suspend fun addToWatchlist(profileId: Long, item: MediaItem) {
        withContext(ioDispatcher) {
            watchlistDao.insertWatchlistItem(
                WatchlistEntity(
                    profileId = profileId,
                    contentId = item.id,
                    mediaType = item.mediaType.apiValue,
                    title = item.title,
                    posterPath = item.posterPath,
                    backdropPath = item.backdropPath,
                    voteAverage = item.voteAverage,
                    releaseDate = item.releaseDate,
                    addedAt = System.currentTimeMillis()
                )
            )
        }
    }

    override suspend fun removeFromWatchlist(
        profileId: Long,
        contentId: Int,
        mediaType: MediaType
    ) {
        withContext(ioDispatcher) {
            watchlistDao.deleteWatchlistItem(profileId, contentId, mediaType.apiValue)
        }
    }

    override suspend fun toggleWatchlist(profileId: Long, item: MediaItem): Boolean =
        withContext(ioDispatcher) {
            val existing = watchlistDao.getWatchlistItem(profileId, item.id, item.mediaType.apiValue)
            if (existing != null) {
                watchlistDao.deleteWatchlistItem(profileId, item.id, item.mediaType.apiValue)
                false
            } else {
                addToWatchlist(profileId, item)
                true
            }
        }

    override fun observeContinueWatching(profileId: Long): Flow<List<WatchProgress>> =
        watchProgressDao.observeContinueWatching(profileId).map { list -> list.map { it.toDomain() } }

    override suspend fun getWatchProgress(
        profileId: Long,
        contentId: Int,
        mediaType: MediaType,
        seasonNumber: Int?,
        episodeNumber: Int?
    ): WatchProgress? = withContext(ioDispatcher) {
        val key = buildProgressContentKey(
            contentId = contentId,
            mediaType = mediaType,
            seasonNumber = seasonNumber,
            episodeNumber = episodeNumber
        )
        watchProgressDao.getProgress(profileId, key)?.toDomain()
    }

    override suspend fun saveWatchProgress(progress: WatchProgress) {
        withContext(ioDispatcher) {
            val completed = progress.durationMs > 0L &&
                progress.positionMs >= (progress.durationMs * 0.95).toLong()
            val normalized = progress.copy(
                isCompleted = progress.isCompleted || completed,
                positionMs = if (progress.isCompleted || completed) 0L else progress.positionMs
            )
            watchProgressDao.upsertProgress(normalized.toEntity())
        }
    }

    override suspend fun clearWatchProgress(
        profileId: Long,
        contentId: Int,
        mediaType: MediaType
    ) {
        withContext(ioDispatcher) {
            watchProgressDao.deleteProgressForContent(profileId, contentId, mediaType.apiValue)
        }
    }

    override fun observeRecentActivity(profileId: Long, limit: Int): Flow<List<RecentActivity>> =
        recentActivityDao.observeRecentActivity(profileId, limit).map { list -> list.map { it.toDomain() } }

    override suspend fun recordRecentView(profileId: Long, item: MediaItem) {
        withContext(ioDispatcher) {
            recentActivityDao.upsertRecentActivity(
                RecentActivityEntity(
                    profileId = profileId,
                    contentId = item.id,
                    mediaType = item.mediaType.apiValue,
                    title = item.title,
                    posterPath = item.posterPath,
                    backdropPath = item.backdropPath,
                    viewedAt = System.currentTimeMillis()
                )
            )
        }
    }
}
