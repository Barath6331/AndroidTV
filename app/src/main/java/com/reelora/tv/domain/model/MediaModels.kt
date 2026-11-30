package com.reelora.tv.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class MediaType(val apiValue: String, val displayLabel: String) {
    MOVIE("movie", "Movie"),
    TV("tv", "TV Series");

    companion object {
        fun fromApiValue(value: String?): MediaType? = when (value?.lowercase()) {
            "movie" -> MOVIE
            "tv" -> TV
            else -> null
        }
    }
}

@Serializable
data class Genre(
    val id: Int,
    val name: String
)

data class MediaItem(
    val id: Int,
    val mediaType: MediaType,
    val title: String,
    val overview: String,
    val posterPath: String?,
    val backdropPath: String?,
    val voteAverage: Double,
    val releaseDate: String?,
    val genreIds: List<Int> = emptyList(),
    val genres: List<Genre> = emptyList(),
    val originalLanguage: String? = null
)

data class PagedResult<T>(
    val page: Int,
    val totalPages: Int,
    val items: List<T>
) {
    val hasMore: Boolean get() = page < totalPages
}
