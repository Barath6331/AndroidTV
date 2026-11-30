package com.reelora.tv.data.mapper

import com.reelora.tv.data.local.entity.ProfileEntity
import com.reelora.tv.data.local.entity.RecentActivityEntity
import com.reelora.tv.data.local.entity.WatchProgressEntity
import com.reelora.tv.data.local.entity.WatchlistEntity
import com.reelora.tv.domain.model.MediaType
import com.reelora.tv.domain.model.RecentActivity
import com.reelora.tv.domain.model.UserProfile
import com.reelora.tv.domain.model.WatchProgress
import com.reelora.tv.domain.model.WatchlistItem

fun ProfileEntity.toDomain(): UserProfile = UserProfile(
    id = id,
    name = name,
    avatarId = avatarId,
    createdAt = createdAt,
    preferCaptions = preferCaptions,
    autoplayNext = autoplayNext
)

fun WatchlistEntity.toDomain(): WatchlistItem = WatchlistItem(
    profileId = profileId,
    contentId = contentId,
    mediaType = MediaType.fromApiValue(mediaType) ?: MediaType.MOVIE,
    title = title,
    posterPath = posterPath,
    backdropPath = backdropPath,
    voteAverage = voteAverage,
    releaseDate = releaseDate,
    addedAt = addedAt
)

fun WatchProgressEntity.toDomain(): WatchProgress = WatchProgress(
    profileId = profileId,
    contentId = contentId,
    mediaType = MediaType.fromApiValue(mediaType) ?: MediaType.MOVIE,
    title = title,
    posterPath = posterPath,
    backdropPath = backdropPath,
    seasonNumber = seasonNumber,
    episodeNumber = episodeNumber,
    episodeTitle = episodeTitle,
    positionMs = positionMs,
    durationMs = durationMs,
    isCompleted = isCompleted,
    lastWatchedAt = lastWatchedAt
)

fun WatchProgress.toEntity(): WatchProgressEntity = WatchProgressEntity(
    profileId = profileId,
    contentKey = buildProgressContentKey(
        contentId = contentId,
        mediaType = mediaType,
        seasonNumber = seasonNumber,
        episodeNumber = episodeNumber
    ),
    contentId = contentId,
    mediaType = mediaType.apiValue,
    title = title,
    posterPath = posterPath,
    backdropPath = backdropPath,
    seasonNumber = seasonNumber,
    episodeNumber = episodeNumber,
    episodeTitle = episodeTitle,
    positionMs = positionMs,
    durationMs = durationMs,
    isCompleted = isCompleted,
    lastWatchedAt = lastWatchedAt
)

fun RecentActivityEntity.toDomain(): RecentActivity = RecentActivity(
    id = id,
    profileId = profileId,
    contentId = contentId,
    mediaType = MediaType.fromApiValue(mediaType) ?: MediaType.MOVIE,
    title = title,
    posterPath = posterPath,
    backdropPath = backdropPath,
    viewedAt = viewedAt
)

fun buildProgressContentKey(
    contentId: Int,
    mediaType: MediaType,
    seasonNumber: Int? = null,
    episodeNumber: Int? = null
): String = when {
    mediaType == MediaType.TV && seasonNumber != null && episodeNumber != null ->
        "${mediaType.apiValue}:$contentId:s${seasonNumber}:e$episodeNumber"
    else -> "${mediaType.apiValue}:$contentId"
}
