package com.reelora.tv.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.reelora.tv.core.common.UiResult
import com.reelora.tv.domain.model.Genre
import com.reelora.tv.domain.model.MediaItem
import com.reelora.tv.domain.model.MediaType
import com.reelora.tv.domain.model.UserProfile
import com.reelora.tv.domain.model.WatchProgress
import com.reelora.tv.domain.model.WatchlistItem
import com.reelora.tv.domain.repository.MediaRepository
import com.reelora.tv.domain.repository.ProfileRepository
import com.reelora.tv.domain.repository.UserLibraryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class HomeSectionKey {
    TRENDING_TODAY,
    TRENDING_WEEK,
    LATEST_MOVIES,
    POPULAR_MOVIES,
    POPULAR_TV,
    ONGOING_TV,
    AIRING_TODAY,
    UPCOMING_MOVIES,
    TOP_RATED_MOVIES,
    TOP_RATED_TV,
    RECOMMENDED_MOVIES,
    RECOMMENDED_TV
}

data class HomeFeedState(
    val isTmdbConfigured: Boolean = true,
    val selectedHeroIndex: Int = 0,
    val genreLookup: Map<Int, Genre> = emptyMap(),
    val browseGenres: List<Genre> = emptyList(),
    val trendingToday: UiResult<List<MediaItem>> = UiResult.Loading,
    val trendingWeek: UiResult<List<MediaItem>> = UiResult.Loading,
    val latestMovies: UiResult<List<MediaItem>> = UiResult.Loading,
    val popularMovies: UiResult<List<MediaItem>> = UiResult.Loading,
    val popularTvShows: UiResult<List<MediaItem>> = UiResult.Loading,
    val ongoingTvShows: UiResult<List<MediaItem>> = UiResult.Loading,
    val airingTodayTvShows: UiResult<List<MediaItem>> = UiResult.Loading,
    val upcomingMovies: UiResult<List<MediaItem>> = UiResult.Loading,
    val topRatedMovies: UiResult<List<MediaItem>> = UiResult.Loading,
    val topRatedTvShows: UiResult<List<MediaItem>> = UiResult.Loading,
    val recommendedMovies: UiResult<List<MediaItem>> = UiResult.Loading,
    val recommendedTvShows: UiResult<List<MediaItem>> = UiResult.Loading
) {
    val heroItems: List<MediaItem>
        get() = (trendingToday as? UiResult.Success)?.data?.take(5)
            ?: (popularMovies as? UiResult.Success)?.data?.take(5)
            ?: emptyList()
}

data class HomeUiState(
    val activeProfile: UserProfile? = null,
    val feed: HomeFeedState = HomeFeedState(),
    val continueWatching: List<WatchProgress> = emptyList(),
    val myList: List<WatchlistItem> = emptyList(),
    val watchlistKeys: Set<String> = emptySet()
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val mediaRepository: MediaRepository,
    private val profileRepository: ProfileRepository,
    private val userLibraryRepository: UserLibraryRepository
) : ViewModel() {

    private val feedState = MutableStateFlow(
        HomeFeedState(isTmdbConfigured = mediaRepository.isTmdbConfigured())
    )

    private val continueWatchingFlow = profileRepository.activeProfileId.flatMapLatest { profileId ->
        if (profileId == null) flowOf(emptyList())
        else userLibraryRepository.observeContinueWatching(profileId)
    }

    private val myListFlow = profileRepository.activeProfileId.flatMapLatest { profileId ->
        if (profileId == null) flowOf(emptyList())
        else userLibraryRepository.observeWatchlist(profileId)
    }

    val uiState: StateFlow<HomeUiState> = combine(
        profileRepository.activeProfile,
        feedState,
        continueWatchingFlow,
        myListFlow
    ) { profile, feed, continueWatching, myList ->
        HomeUiState(
            activeProfile = profile,
            feed = feed,
            continueWatching = continueWatching,
            myList = myList,
            watchlistKeys = myList.map { "${it.mediaType.apiValue}:${it.contentId}" }.toSet()
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState(
            feed = HomeFeedState(isTmdbConfigured = mediaRepository.isTmdbConfigured())
        )
    )

    init {
        loadAllSections()
    }

    fun selectHeroIndex(index: Int) {
        val count = feedState.value.heroItems.size
        if (count > 0) {
            feedState.update { it.copy(selectedHeroIndex = index.coerceIn(0, count - 1)) }
        }
    }

    fun toggleWatchlist(item: MediaItem) {
        val profileId = uiState.value.activeProfile?.id ?: return
        viewModelScope.launch {
            userLibraryRepository.toggleWatchlist(profileId, item)
        }
    }

    fun loadAllSections() {
        val configured = mediaRepository.isTmdbConfigured()
        feedState.update { it.copy(isTmdbConfigured = configured) }
        viewModelScope.launch {
            coroutineScope {
                val movieGenresJob = async { mediaRepository.getMovieGenres() }
                val tvGenresJob = async { mediaRepository.getTvGenres() }
                val trendingDayJob = async { mediaRepository.getTrendingDay() }
                val trendingWeekJob = async { mediaRepository.getTrendingWeek() }
                val latestMoviesJob = async { mediaRepository.getNowPlayingMovies() }
                val popularMoviesJob = async { mediaRepository.getPopularMovies() }
                val popularTvJob = async { mediaRepository.getPopularTvShows() }
                val ongoingTvJob = async { mediaRepository.getOnTheAirTvShows() }
                val airingTodayJob = async { mediaRepository.getAiringTodayTvShows() }
                val upcomingMoviesJob = async { mediaRepository.getUpcomingMovies() }
                val topRatedMoviesJob = async { mediaRepository.getTopRatedMovies() }
                val topRatedTvJob = async { mediaRepository.getTopRatedTvShows() }

                val movieGenres = (movieGenresJob.await() as? UiResult.Success)?.data.orEmpty()
                val tvGenres = (tvGenresJob.await() as? UiResult.Success)?.data.orEmpty()
                val combinedGenres = (movieGenres + tvGenres).distinctBy { it.id }

                val trendingDay = trendingDayJob.await().mapItems()
                val trendingWeek = trendingWeekJob.await().mapItems()
                val latestMovies = latestMoviesJob.await().mapItems()
                val popularMovies = popularMoviesJob.await().mapItems()
                val popularTv = popularTvJob.await().mapItems()
                val ongoingTv = ongoingTvJob.await().mapItems()
                val airingToday = airingTodayJob.await().mapItems()
                val upcomingMovies = upcomingMoviesJob.await().mapItems()
                val topRatedMovies = topRatedMoviesJob.await().mapItems()
                val topRatedTv = topRatedTvJob.await().mapItems()

                feedState.update {
                    it.copy(
                        genreLookup = combinedGenres.associateBy { g -> g.id },
                        browseGenres = movieGenres.ifEmpty { combinedGenres },
                        trendingToday = trendingDay,
                        trendingWeek = trendingWeek,
                        latestMovies = latestMovies,
                        popularMovies = popularMovies,
                        popularTvShows = popularTv,
                        ongoingTvShows = ongoingTv,
                        airingTodayTvShows = airingToday,
                        upcomingMovies = upcomingMovies,
                        topRatedMovies = topRatedMovies,
                        topRatedTvShows = topRatedTv
                    )
                }

                // Derive personalized recommendations from top popular/trending seed IDs
                val movieSeed = (popularMovies as? UiResult.Success)?.data?.firstOrNull()?.id
                val tvSeed = (popularTv as? UiResult.Success)?.data?.firstOrNull()?.id

                val recMoviesDeferred = async {
                    if (movieSeed != null) {
                        mediaRepository.getMovieDetails(movieSeed).let { res ->
                            when (res) {
                                is UiResult.Success -> if (res.data.recommendations.isEmpty()) UiResult.Empty else UiResult.Success(res.data.recommendations)
                                is UiResult.Error -> UiResult.Error(res.error)
                                UiResult.Empty -> UiResult.Empty
                                UiResult.Loading -> UiResult.Loading
                            }
                        }
                    } else {
                        trendingWeek.filterType(MediaType.MOVIE)
                    }
                }

                val recTvDeferred = async {
                    if (tvSeed != null) {
                        mediaRepository.getTvShowDetails(tvSeed).let { res ->
                            when (res) {
                                is UiResult.Success -> if (res.data.recommendations.isEmpty()) UiResult.Empty else UiResult.Success(res.data.recommendations)
                                is UiResult.Error -> UiResult.Error(res.error)
                                UiResult.Empty -> UiResult.Empty
                                UiResult.Loading -> UiResult.Loading
                            }
                        }
                    } else {
                        trendingWeek.filterType(MediaType.TV)
                    }
                }

                feedState.update {
                    it.copy(
                        recommendedMovies = recMoviesDeferred.await(),
                        recommendedTvShows = recTvDeferred.await()
                    )
                }
            }
        }
    }

    fun retrySection(section: HomeSectionKey) {
        viewModelScope.launch {
            when (section) {
                HomeSectionKey.TRENDING_TODAY -> {
                    feedState.update { it.copy(trendingToday = UiResult.Loading) }
                    feedState.update { it.copy(trendingToday = mediaRepository.getTrendingDay().mapItems()) }
                }
                HomeSectionKey.TRENDING_WEEK -> {
                    feedState.update { it.copy(trendingWeek = UiResult.Loading) }
                    feedState.update { it.copy(trendingWeek = mediaRepository.getTrendingWeek().mapItems()) }
                }
                HomeSectionKey.LATEST_MOVIES -> {
                    feedState.update { it.copy(latestMovies = UiResult.Loading) }
                    feedState.update { it.copy(latestMovies = mediaRepository.getNowPlayingMovies().mapItems()) }
                }
                HomeSectionKey.POPULAR_MOVIES -> {
                    feedState.update { it.copy(popularMovies = UiResult.Loading) }
                    feedState.update { it.copy(popularMovies = mediaRepository.getPopularMovies().mapItems()) }
                }
                HomeSectionKey.POPULAR_TV -> {
                    feedState.update { it.copy(popularTvShows = UiResult.Loading) }
                    feedState.update { it.copy(popularTvShows = mediaRepository.getPopularTvShows().mapItems()) }
                }
                HomeSectionKey.ONGOING_TV -> {
                    feedState.update { it.copy(ongoingTvShows = UiResult.Loading) }
                    feedState.update { it.copy(ongoingTvShows = mediaRepository.getOnTheAirTvShows().mapItems()) }
                }
                HomeSectionKey.AIRING_TODAY -> {
                    feedState.update { it.copy(airingTodayTvShows = UiResult.Loading) }
                    feedState.update { it.copy(airingTodayTvShows = mediaRepository.getAiringTodayTvShows().mapItems()) }
                }
                HomeSectionKey.UPCOMING_MOVIES -> {
                    feedState.update { it.copy(upcomingMovies = UiResult.Loading) }
                    feedState.update { it.copy(upcomingMovies = mediaRepository.getUpcomingMovies().mapItems()) }
                }
                HomeSectionKey.TOP_RATED_MOVIES -> {
                    feedState.update { it.copy(topRatedMovies = UiResult.Loading) }
                    feedState.update { it.copy(topRatedMovies = mediaRepository.getTopRatedMovies().mapItems()) }
                }
                HomeSectionKey.TOP_RATED_TV -> {
                    feedState.update { it.copy(topRatedTvShows = UiResult.Loading) }
                    feedState.update { it.copy(topRatedTvShows = mediaRepository.getTopRatedTvShows().mapItems()) }
                }
                HomeSectionKey.RECOMMENDED_MOVIES,
                HomeSectionKey.RECOMMENDED_TV -> loadAllSections()
            }
        }
    }

    private fun UiResult<com.reelora.tv.domain.model.PagedResult<MediaItem>>.mapItems(): UiResult<List<MediaItem>> =
        when (this) {
            is UiResult.Success -> if (data.items.isEmpty()) UiResult.Empty else UiResult.Success(data.items)
            is UiResult.Error -> UiResult.Error(error)
            UiResult.Empty -> UiResult.Empty
            UiResult.Loading -> UiResult.Loading
        }

    private fun UiResult<List<MediaItem>>.filterType(type: MediaType): UiResult<List<MediaItem>> =
        when (this) {
            is UiResult.Success -> {
                val filtered = data.filter { it.mediaType == type }
                if (filtered.isEmpty()) UiResult.Empty else UiResult.Success(filtered)
            }
            is UiResult.Error -> UiResult.Error(error)
            UiResult.Empty -> UiResult.Empty
            UiResult.Loading -> UiResult.Loading
        }
}
