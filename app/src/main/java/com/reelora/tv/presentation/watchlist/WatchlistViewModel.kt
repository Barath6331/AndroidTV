package com.reelora.tv.presentation.watchlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.reelora.tv.domain.model.MediaType
import com.reelora.tv.domain.model.UserProfile
import com.reelora.tv.domain.model.WatchlistItem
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
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class WatchlistFilter(val label: String) {
    ALL("All"),
    MOVIES("Movies"),
    TV_SHOWS("TV Shows")
}

data class WatchlistUiState(
    val activeProfile: UserProfile? = null,
    val selectedFilter: WatchlistFilter = WatchlistFilter.ALL,
    val allItems: List<WatchlistItem> = emptyList(),
    val filteredItems: List<WatchlistItem> = emptyList()
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class WatchlistViewModel @Inject constructor(
    profileRepository: ProfileRepository,
    private val userLibraryRepository: UserLibraryRepository
) : ViewModel() {

    private val filterState = MutableStateFlow(WatchlistFilter.ALL)

    private val watchlistFlow = profileRepository.activeProfileId.flatMapLatest { profileId ->
        if (profileId == null) flowOf(emptyList())
        else userLibraryRepository.observeWatchlist(profileId)
    }

    val uiState: StateFlow<WatchlistUiState> = combine(
        profileRepository.activeProfile,
        watchlistFlow,
        filterState
    ) { profile, items, filter ->
        val filtered = when (filter) {
            WatchlistFilter.ALL -> items
            WatchlistFilter.MOVIES -> items.filter { it.mediaType == MediaType.MOVIE }
            WatchlistFilter.TV_SHOWS -> items.filter { it.mediaType == MediaType.TV }
        }
        WatchlistUiState(
            activeProfile = profile,
            selectedFilter = filter,
            allItems = items,
            filteredItems = filtered
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = WatchlistUiState()
    )

    fun selectFilter(filter: WatchlistFilter) {
        filterState.value = filter
    }

    fun removeFromWatchlist(item: WatchlistItem) {
        val profileId = uiState.value.activeProfile?.id ?: return
        viewModelScope.launch {
            userLibraryRepository.removeFromWatchlist(
                profileId = profileId,
                contentId = item.contentId,
                mediaType = item.mediaType
            )
        }
    }
}
