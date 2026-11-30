package com.reelora.tv.presentation.discovery

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.reelora.tv.core.common.AppError
import com.reelora.tv.core.common.UiResult
import com.reelora.tv.domain.model.DiscoverCategory
import com.reelora.tv.domain.model.DiscoverSortOption
import com.reelora.tv.domain.model.Genre
import com.reelora.tv.domain.model.MediaItem
import com.reelora.tv.domain.model.MediaType
import com.reelora.tv.domain.repository.MediaRepository
import com.reelora.tv.domain.repository.ProfileRepository
import com.reelora.tv.domain.repository.UserLibraryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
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

data class DiscoveryUiState(
    val mediaType: MediaType = MediaType.MOVIE,
    val selectedCategory: DiscoverCategory = DiscoverCategory.POPULAR,
    val selectedGenreId: Int? = null,
    val selectedSort: DiscoverSortOption = DiscoverSortOption.POPULARITY_DESC,
    val genres: List<Genre> = emptyList(),
    val itemsResult: UiResult<List<MediaItem>> = UiResult.Loading,
    val currentPage: Int = 1,
    val totalPages: Int = 1,
    val isLoadingMore: Boolean = false,
    val loadMoreError: String? = null,
    val watchlistKeys: Set<String> = emptySet(),
    val isTmdbConfigured: Boolean = true
) {
    val hasMorePages: Boolean get() = currentPage < totalPages
}

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class DiscoveryViewModel @Inject constructor(
    private val mediaRepository: MediaRepository,
    profileRepository: ProfileRepository,
    userLibraryRepository: UserLibraryRepository
) : ViewModel() {

    private val internalState = MutableStateFlow(
        DiscoveryUiState(isTmdbConfigured = mediaRepository.isTmdbConfigured())
    )

    private val watchlistKeysFlow = profileRepository.activeProfileId.flatMapLatest { profileId ->
        if (profileId == null) flowOf(emptySet())
        else userLibraryRepository.observeWatchlist(profileId).let { flow ->
            flow.combine(flowOf(Unit)) { items, _ ->
                items.map { "${it.mediaType.apiValue}:${it.contentId}" }.toSet()
            }
        }
    }

    val uiState: StateFlow<DiscoveryUiState> = combine(
        internalState,
        watchlistKeysFlow
    ) { state, watchlistKeys ->
        state.copy(watchlistKeys = watchlistKeys)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DiscoveryUiState(isTmdbConfigured = mediaRepository.isTmdbConfigured())
    )

    private var initializedType: MediaType? = null

    fun initialize(mediaType: MediaType, initialGenreId: Int? = null) {
        if (initializedType == mediaType && initialGenreId == null && internalState.value.genres.isNotEmpty()) {
            return
        }
        initializedType = mediaType
        internalState.update {
            DiscoveryUiState(
                mediaType = mediaType,
                selectedGenreId = initialGenreId,
                isTmdbConfigured = mediaRepository.isTmdbConfigured()
            )
        }
        loadGenres(mediaType)
        loadFirstPage()
    }

    fun selectCategory(category: DiscoverCategory) {
        if (internalState.value.selectedCategory == category) return
        internalState.update { it.copy(selectedCategory = category) }
        loadFirstPage()
    }

    fun selectGenre(genreId: Int?) {
        if (internalState.value.selectedGenreId == genreId) return
        internalState.update { it.copy(selectedGenreId = genreId) }
        loadFirstPage()
    }

    fun selectSort(sortOption: DiscoverSortOption) {
        if (internalState.value.selectedSort == sortOption) return
        internalState.update { it.copy(selectedSort = sortOption) }
        loadFirstPage()
    }

    fun retry() {
        if (internalState.value.genres.isEmpty()) {
            loadGenres(internalState.value.mediaType)
        }
        loadFirstPage()
    }

    fun loadNextPage() {
        val state = internalState.value
        if (state.isLoadingMore || !state.hasMorePages) return
        val existingItems = (state.itemsResult as? UiResult.Success)?.data ?: return

        viewModelScope.launch {
            internalState.update { it.copy(isLoadingMore = true, loadMoreError = null) }
            val nextPage = state.currentPage + 1
            when (val res = fetchPage(state.mediaType, state.selectedCategory, state.selectedGenreId, state.selectedSort, nextPage)) {
                is UiResult.Success -> {
                    val merged = (existingItems + res.data.items).distinctBy { "${it.mediaType.apiValue}:${it.id}" }
                    internalState.update {
                        it.copy(
                            itemsResult = UiResult.Success(merged),
                            currentPage = res.data.page,
                            totalPages = res.data.totalPages,
                            isLoadingMore = false
                        )
                    }
                }
                is UiResult.Error -> {
                    internalState.update {
                        it.copy(isLoadingMore = false, loadMoreError = res.error.userMessage)
                    }
                }
                UiResult.Empty -> {
                    internalState.update {
                        it.copy(isLoadingMore = false, totalPages = state.currentPage)
                    }
                }
                UiResult.Loading -> Unit
            }
        }
    }

    private fun loadGenres(mediaType: MediaType) {
        viewModelScope.launch {
            val result = when (mediaType) {
                MediaType.MOVIE -> mediaRepository.getMovieGenres()
                MediaType.TV -> mediaRepository.getTvGenres()
            }
            if (result is UiResult.Success) {
                internalState.update { it.copy(genres = result.data) }
            }
        }
    }

    private fun loadFirstPage() {
        val state = internalState.value
        viewModelScope.launch {
            internalState.update {
                it.copy(
                    itemsResult = UiResult.Loading,
                    currentPage = 1,
                    totalPages = 1,
                    loadMoreError = null,
                    isTmdbConfigured = mediaRepository.isTmdbConfigured()
                )
            }
            when (val res = fetchPage(state.mediaType, state.selectedCategory, state.selectedGenreId, state.selectedSort, 1)) {
                is UiResult.Success -> {
                    internalState.update {
                        it.copy(
                            itemsResult = if (res.data.items.isEmpty()) UiResult.Empty else UiResult.Success(res.data.items),
                            currentPage = res.data.page,
                            totalPages = res.data.totalPages
                        )
                    }
                }
                is UiResult.Error -> internalState.update { it.copy(itemsResult = UiResult.Error(res.error)) }
                UiResult.Empty -> internalState.update { it.copy(itemsResult = UiResult.Empty) }
                UiResult.Loading -> Unit
            }
        }
    }

    private suspend fun fetchPage(
        mediaType: MediaType,
        category: DiscoverCategory,
        genreId: Int?,
        sortOption: DiscoverSortOption,
        page: Int
    ) = when (mediaType) {
        MediaType.MOVIE -> mediaRepository.discoverMovies(category, genreId, sortOption, page)
        MediaType.TV -> mediaRepository.discoverTvShows(category, genreId, sortOption, page)
    }
}
