package com.reelora.tv.domain.repository

import com.reelora.tv.core.common.UiResult
import com.reelora.tv.domain.model.DiscoverCategory
import com.reelora.tv.domain.model.DiscoverSortOption
import com.reelora.tv.domain.model.Episode
import com.reelora.tv.domain.model.Genre
import com.reelora.tv.domain.model.MediaItem
import com.reelora.tv.domain.model.MovieDetails
import com.reelora.tv.domain.model.PagedResult
import com.reelora.tv.domain.model.TvShowDetails

interface MediaRepository {
    fun isTmdbConfigured(): Boolean

    suspend fun getTrendingDay(page: Int = 1): UiResult<PagedResult<MediaItem>>
    suspend fun getTrendingWeek(page: Int = 1): UiResult<PagedResult<MediaItem>>

    suspend fun getPopularMovies(page: Int = 1): UiResult<PagedResult<MediaItem>>
    suspend fun getNowPlayingMovies(page: Int = 1): UiResult<PagedResult<MediaItem>>
    suspend fun getUpcomingMovies(page: Int = 1): UiResult<PagedResult<MediaItem>>
    suspend fun getTopRatedMovies(page: Int = 1): UiResult<PagedResult<MediaItem>>

    suspend fun getPopularTvShows(page: Int = 1): UiResult<PagedResult<MediaItem>>
    suspend fun getAiringTodayTvShows(page: Int = 1): UiResult<PagedResult<MediaItem>>
    suspend fun getOnTheAirTvShows(page: Int = 1): UiResult<PagedResult<MediaItem>>
    suspend fun getTopRatedTvShows(page: Int = 1): UiResult<PagedResult<MediaItem>>

    suspend fun getMovieGenres(): UiResult<List<Genre>>
    suspend fun getTvGenres(): UiResult<List<Genre>>

    suspend fun discoverMovies(
        category: DiscoverCategory,
        genreId: Int?,
        sortOption: DiscoverSortOption,
        page: Int
    ): UiResult<PagedResult<MediaItem>>

    suspend fun discoverTvShows(
        category: DiscoverCategory,
        genreId: Int?,
        sortOption: DiscoverSortOption,
        page: Int
    ): UiResult<PagedResult<MediaItem>>

    suspend fun searchMulti(query: String, page: Int = 1): UiResult<PagedResult<MediaItem>>
    suspend fun searchMovies(query: String, page: Int = 1): UiResult<PagedResult<MediaItem>>
    suspend fun searchTvShows(query: String, page: Int = 1): UiResult<PagedResult<MediaItem>>

    suspend fun getMovieDetails(movieId: Int): UiResult<MovieDetails>
    suspend fun getTvShowDetails(tvId: Int): UiResult<TvShowDetails>
    suspend fun getTvSeasonEpisodes(tvId: Int, seasonNumber: Int): UiResult<List<Episode>>
}
