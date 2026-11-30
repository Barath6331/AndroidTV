package com.reelora.tv.data.repository.implementation

import com.reelora.tv.core.common.IoDispatcher
import com.reelora.tv.core.common.UiResult
import com.reelora.tv.core.network.TmdbApiKeyProvider
import com.reelora.tv.core.network.safeTmdbCall
import com.reelora.tv.data.mapper.toDomain
import com.reelora.tv.data.mapper.toDomainPaged
import com.reelora.tv.data.remote.api.TmdbApiService
import com.reelora.tv.domain.model.DiscoverCategory
import com.reelora.tv.domain.model.DiscoverSortOption
import com.reelora.tv.domain.model.Episode
import com.reelora.tv.domain.model.Genre
import com.reelora.tv.domain.model.MediaItem
import com.reelora.tv.domain.model.MediaType
import com.reelora.tv.domain.model.MovieDetails
import com.reelora.tv.domain.model.PagedResult
import com.reelora.tv.domain.model.TvShowDetails
import com.reelora.tv.domain.repository.MediaRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MediaRepositoryImpl @Inject constructor(
    private val api: TmdbApiService,
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher,
    private val apiKeyProvider: TmdbApiKeyProvider
) : MediaRepository {

    override fun isTmdbConfigured(): Boolean = apiKeyProvider.getApiKey().isNotBlank()

    override suspend fun getTrendingDay(page: Int): UiResult<PagedResult<MediaItem>> =
        fetchPaged { api.getTrendingAllDay(page = page).toDomainPaged() }

    override suspend fun getTrendingWeek(page: Int): UiResult<PagedResult<MediaItem>> =
        fetchPaged { api.getTrendingAllWeek(page = page).toDomainPaged() }

    override suspend fun getPopularMovies(page: Int): UiResult<PagedResult<MediaItem>> =
        fetchPaged { api.getPopularMovies(page = page).toDomainPaged(MediaType.MOVIE) }

    override suspend fun getNowPlayingMovies(page: Int): UiResult<PagedResult<MediaItem>> =
        fetchPaged { api.getNowPlayingMovies(page = page).toDomainPaged(MediaType.MOVIE) }

    override suspend fun getUpcomingMovies(page: Int): UiResult<PagedResult<MediaItem>> =
        fetchPaged { api.getUpcomingMovies(page = page).toDomainPaged(MediaType.MOVIE) }

    override suspend fun getTopRatedMovies(page: Int): UiResult<PagedResult<MediaItem>> =
        fetchPaged { api.getTopRatedMovies(page = page).toDomainPaged(MediaType.MOVIE) }

    override suspend fun getPopularTvShows(page: Int): UiResult<PagedResult<MediaItem>> =
        fetchPaged { api.getPopularTvShows(page = page).toDomainPaged(MediaType.TV) }

    override suspend fun getAiringTodayTvShows(page: Int): UiResult<PagedResult<MediaItem>> =
        fetchPaged { api.getAiringTodayTvShows(page = page).toDomainPaged(MediaType.TV) }

    override suspend fun getOnTheAirTvShows(page: Int): UiResult<PagedResult<MediaItem>> =
        fetchPaged { api.getOnTheAirTvShows(page = page).toDomainPaged(MediaType.TV) }

    override suspend fun getTopRatedTvShows(page: Int): UiResult<PagedResult<MediaItem>> =
        fetchPaged { api.getTopRatedTvShows(page = page).toDomainPaged(MediaType.TV) }

    override suspend fun getMovieGenres(): UiResult<List<Genre>> = withContext(ioDispatcher) {
        val result = safeTmdbCall(isTmdbConfigured()) {
            api.getMovieGenres().genres.mapNotNull { it.toDomain() }
        }
        if (result is UiResult.Success && result.data.isEmpty()) UiResult.Empty else result
    }

    override suspend fun getTvGenres(): UiResult<List<Genre>> = withContext(ioDispatcher) {
        val result = safeTmdbCall(isTmdbConfigured()) {
            api.getTvGenres().genres.mapNotNull { it.toDomain() }
        }
        if (result is UiResult.Success && result.data.isEmpty()) UiResult.Empty else result
    }

    override suspend fun discoverMovies(
        category: DiscoverCategory,
        genreId: Int?,
        sortOption: DiscoverSortOption,
        page: Int
    ): UiResult<PagedResult<MediaItem>> = fetchPaged {
        if (genreId == null && sortOption == DiscoverSortOption.POPULARITY_DESC) {
            when (category) {
                DiscoverCategory.POPULAR -> api.getPopularMovies(page).toDomainPaged(MediaType.MOVIE)
                DiscoverCategory.TRENDING -> api.getTrendingMoviesWeek(page).toDomainPaged(MediaType.MOVIE)
                DiscoverCategory.TOP_RATED -> api.getTopRatedMovies(page).toDomainPaged(MediaType.MOVIE)
                DiscoverCategory.LATEST -> api.getNowPlayingMovies(page).toDomainPaged(MediaType.MOVIE)
            }
        } else {
            val minVotes = if (sortOption == DiscoverSortOption.RATING_DESC || category == DiscoverCategory.TOP_RATED) {
                200
            } else {
                null
            }
            val effectiveSort = when {
                sortOption != DiscoverSortOption.POPULARITY_DESC -> sortOption.movieApiValue
                category == DiscoverCategory.TOP_RATED -> DiscoverSortOption.RATING_DESC.movieApiValue
                category == DiscoverCategory.LATEST -> DiscoverSortOption.RELEASE_DATE_DESC.movieApiValue
                else -> DiscoverSortOption.POPULARITY_DESC.movieApiValue
            }
            api.discoverMovies(
                page = page,
                sortBy = effectiveSort,
                withGenres = genreId?.toString(),
                minVoteCount = minVotes
            ).toDomainPaged(MediaType.MOVIE)
        }
    }

    override suspend fun discoverTvShows(
        category: DiscoverCategory,
        genreId: Int?,
        sortOption: DiscoverSortOption,
        page: Int
    ): UiResult<PagedResult<MediaItem>> = fetchPaged {
        if (genreId == null && sortOption == DiscoverSortOption.POPULARITY_DESC) {
            when (category) {
                DiscoverCategory.POPULAR -> api.getPopularTvShows(page).toDomainPaged(MediaType.TV)
                DiscoverCategory.TRENDING -> api.getTrendingTvWeek(page).toDomainPaged(MediaType.TV)
                DiscoverCategory.TOP_RATED -> api.getTopRatedTvShows(page).toDomainPaged(MediaType.TV)
                DiscoverCategory.LATEST -> api.getOnTheAirTvShows(page).toDomainPaged(MediaType.TV)
            }
        } else {
            val minVotes = if (sortOption == DiscoverSortOption.RATING_DESC || category == DiscoverCategory.TOP_RATED) {
                100
            } else {
                null
            }
            val effectiveSort = when {
                sortOption != DiscoverSortOption.POPULARITY_DESC -> sortOption.tvApiValue
                category == DiscoverCategory.TOP_RATED -> DiscoverSortOption.RATING_DESC.tvApiValue
                category == DiscoverCategory.LATEST -> DiscoverSortOption.RELEASE_DATE_DESC.tvApiValue
                else -> DiscoverSortOption.POPULARITY_DESC.tvApiValue
            }
            api.discoverTvShows(
                page = page,
                sortBy = effectiveSort,
                withGenres = genreId?.toString(),
                minVoteCount = minVotes
            ).toDomainPaged(MediaType.TV)
        }
    }

    override suspend fun searchMulti(query: String, page: Int): UiResult<PagedResult<MediaItem>> {
        val clean = query.trim()
        if (clean.isEmpty()) return UiResult.Empty
        return fetchPaged { api.searchMulti(query = clean, page = page).toDomainPaged() }
    }

    override suspend fun searchMovies(query: String, page: Int): UiResult<PagedResult<MediaItem>> {
        val clean = query.trim()
        if (clean.isEmpty()) return UiResult.Empty
        return fetchPaged { api.searchMovies(query = clean, page = page).toDomainPaged(MediaType.MOVIE) }
    }

    override suspend fun searchTvShows(query: String, page: Int): UiResult<PagedResult<MediaItem>> {
        val clean = query.trim()
        if (clean.isEmpty()) return UiResult.Empty
        return fetchPaged { api.searchTvShows(query = clean, page = page).toDomainPaged(MediaType.TV) }
    }

    override suspend fun getMovieDetails(movieId: Int): UiResult<MovieDetails> =
        withContext(ioDispatcher) {
            safeTmdbCall(isTmdbConfigured()) {
                coroutineScope {
                    val detailsDeferred = async { api.getMovieDetails(movieId) }
                    val creditsDeferred = async { runCatching { api.getMovieCredits(movieId) }.getOrNull() }
                    val recsDeferred = async {
                        runCatching {
                            api.getMovieRecommendations(movieId).toDomainPaged(MediaType.MOVIE).items
                        }.getOrDefault(emptyList())
                    }
                    detailsDeferred.await().toDomain(
                        credits = creditsDeferred.await(),
                        recommendations = recsDeferred.await()
                    )
                }
            }
        }

    override suspend fun getTvShowDetails(tvId: Int): UiResult<TvShowDetails> =
        withContext(ioDispatcher) {
            safeTmdbCall(isTmdbConfigured()) {
                coroutineScope {
                    val detailsDeferred = async { api.getTvDetails(tvId) }
                    val creditsDeferred = async { runCatching { api.getTvCredits(tvId) }.getOrNull() }
                    val recsDeferred = async {
                        runCatching {
                            api.getTvRecommendations(tvId).toDomainPaged(MediaType.TV).items
                        }.getOrDefault(emptyList())
                    }
                    detailsDeferred.await().toDomain(
                        credits = creditsDeferred.await(),
                        recommendations = recsDeferred.await()
                    )
                }
            }
        }

    override suspend fun getTvSeasonEpisodes(tvId: Int, seasonNumber: Int): UiResult<List<Episode>> =
        withContext(ioDispatcher) {
            val result = safeTmdbCall(isTmdbConfigured()) {
                api.getTvSeasonDetails(tvId = tvId, seasonNumber = seasonNumber)
                    .episodes
                    .map { it.toDomain() }
                    .sortedBy { it.episodeNumber }
            }
            if (result is UiResult.Success && result.data.isEmpty()) UiResult.Empty else result
        }

    private suspend inline fun fetchPaged(
        crossinline block: suspend () -> PagedResult<MediaItem>
    ): UiResult<PagedResult<MediaItem>> = withContext(ioDispatcher) {
        val result = safeTmdbCall(isTmdbConfigured()) { block() }
        if (result is UiResult.Success && result.data.items.isEmpty()) UiResult.Empty else result
    }
}
