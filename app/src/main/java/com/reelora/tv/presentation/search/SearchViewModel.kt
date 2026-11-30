package com.reelora.tv.presentation.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.reelora.tv.core.common.UiResult
import com.reelora.tv.domain.model.MediaItem
import com.reelora.tv.domain.repository.MediaRepository
import com.reelora.tv.domain.repository.ProfileRepository
import com.reelora.tv.domain.repository.UserLibraryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class SearchFilterTab(val label: String) {
    ALL("All"),
    MOVIES("Movies"),
    TV_SHOWS("TV Shows")
}

data class SearchUiState(
    val query: String = "",
    val selectedTab: SearchFilterTab = SearchFilterTab.ALL,
    val results: UiResult<List<MediaItem>> = UiResult.Empty,
    val hasSearched: Boolean = false,
    val watchlistKeys: Set<String> = emptySet(),
    val isTmdbConfigured: Boolean = true
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class SearchViewModel @Inject constructor(
    private val mediaRepository: MediaRepository,
    profileRepository: ProfileRepository,
    userLibraryRepository: UserLibraryRepository
) : ViewModel() {

    private val internalState = MutableStateFlow(
        SearchUiState(isTmdbConfigured = mediaRepository.isTmdbConfigured())
    )
    private var searchJob: Job? = null

    private val watchlistKeysFlow = profileRepository.activeProfileId.flatMapLatest { profileId ->
        if (profileId == null) flowOf(emptySet())
        else userLibraryRepository.observeWatchlist(profileId).map { list ->
            list.map { "${it.mediaType.apiValue}:${it.contentId}" }.toSet()
        }
    }

    val uiState: StateFlow<SearchUiState> = combine(
        internalState,
        watchlistKeysFlow
    ) { state, keys ->
        state.copy(watchlistKeys = keys)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SearchUiState(isTmdbConfigured = mediaRepository.isTmdbConfigured())
    )

    fun onQueryChanged(newQuery: String) {
        internalState.update { it.copy(query = newQuery) }
        val trimmed = newQuery.trim()
        searchJob?.cancel()
        if (trimmed.isEmpty()) {
            internalState.update { it.copy(results = UiResult.Empty, hasSearched = false) }
            return
        }
        searchJob = viewModelScope.launch {
            delay(400L)
            executeSearch(trimmed, internalState.value.selectedTab)
        }
    }

    fun submitSearch() {
        val trimmed = internalState.value.query.trim()
        if (trimmed.isEmpty()) return
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            executeSearch(trimmed, internalState.value.selectedTab)
        }
    }

    fun selectTab(tab: SearchFilterTab) {
        if (internalState.value.selectedTab == tab) return
        internalState.update { it.copy(selectedTab = tab) }
        val trimmed = internalState.value.query.trim()
        if (trimmed.isNotEmpty()) {
            searchJob?.cancel()
            searchJob = viewModelScope.launch {
                executeSearch(trimmed, tab)
            }
        }
    }

    fun clearSearch() {
        searchJob?.cancel()
        internalState.update {
            it.copy(
                query = "",
                results = UiResult.Empty,
                hasSearched = false
            )
        }
    }

    fun retry() {
        submitSearch()
    }

    private suspend fun executeSearch(query: String, tab: SearchFilterTab) {
        internalState.update {
            it.copy(
                results = UiResult.Loading,
                hasSearched = true,
                isTmdbConfigured = mediaRepository.isTmdbConfigured()
            )
        }
        val response = when (tab) {
            SearchFilterTab.ALL -> mediaRepository.searchMulti(query)
            SearchFilterTab.MOVIES -> mediaRepository.searchMovies(query)
            SearchFilterTab.TV_SHOWS -> mediaRepository.searchTvShows(query)
        }
        val mapped: UiResult<List<MediaItem>> = when (response) {
            is UiResult.Success -> {
                if (response.data.items.isEmpty()) UiResult.Empty
                else UiResult.Success(response.data.items)
            }
            is UiResult.Error -> UiResult.Error(response.error)
            UiResult.Empty -> UiResult.Empty
            UiResult.Loading -> UiResult.Loading
        }
        internalState.update { it.copy(results = mapped) }
    }
}
