package com.reelora.tv.domain.model

data class UserProfile(
    val id: Long,
    val name: String,
    val avatarId: String,
    val createdAt: Long,
    val preferCaptions: Boolean = false,
    val autoplayNext: Boolean = true
)

data class WatchlistItem(
    val profileId: Long,
    val contentId: Int,
    val mediaType: MediaType,
    val title: String,
    val posterPath: String?,
    val backdropPath: String?,
    val voteAverage: Double,
    val releaseDate: String?,
    val addedAt: Long
) {
    fun toMediaItem(): MediaItem = MediaItem(
        id = contentId,
        mediaType = mediaType,
        title = title,
        overview = "",
        posterPath = posterPath,
        backdropPath = backdropPath,
        voteAverage = voteAverage,
        releaseDate = releaseDate
    )
}

data class WatchProgress(
    val profileId: Long,
    val contentId: Int,
    val mediaType: MediaType,
    val title: String,
    val posterPath: String?,
    val backdropPath: String?,
    val seasonNumber: Int? = null,
    val episodeNumber: Int? = null,
    val episodeTitle: String? = null,
    val positionMs: Long,
    val durationMs: Long,
    val isCompleted: Boolean,
    val lastWatchedAt: Long
) {
    val progressFraction: Float
        get() = if (durationMs > 0L) (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f) else 0f
}

data class RecentActivity(
    val id: Long,
    val profileId: Long,
    val contentId: Int,
    val mediaType: MediaType,
    val title: String,
    val posterPath: String?,
    val backdropPath: String?,
    val viewedAt: Long
)

enum class DiscoverCategory(val label: String) {
    POPULAR("Popular"),
    TRENDING("Trending"),
    TOP_RATED("Top Rated"),
    LATEST("Latest")
}

enum class DiscoverSortOption(val label: String, val movieApiValue: String, val tvApiValue: String) {
    POPULARITY_DESC("Most Popular", "popularity.desc", "popularity.desc"),
    RATING_DESC("Highest Rated", "vote_average.desc", "vote_average.desc"),
    RELEASE_DATE_DESC("Newest First", "primary_release_date.desc", "first_air_date.desc"),
    TITLE_ASC("Title A–Z", "title.asc", "name.asc")
}
