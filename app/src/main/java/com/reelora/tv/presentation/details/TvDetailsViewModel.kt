package com.reelora.tv.presentation.details

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.reelora.tv.core.common.UiResult
import com.reelora.tv.domain.model.Episode
import com.reelora.tv.domain.model.MediaType
import com.reelora.tv.domain.model.TvShowDetails
import com.reelora.tv.domain.repository.MediaRepository
import com.reelora.tv.domain.repository.ProfileRepository
import com.reelora.tv.domain.repository.UserLibraryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class TvDetailsUiState(
    val tvId: Int = 0,
    val detailsResult: UiResult<TvShowDetails> = UiResult.Loading,
    val selectedSeasonNumber: Int = 1,
    val episodesResult: UiResult<List<Episode>> = UiResult.Loading,
    val selectedEpisodeForSheet: Episode? = null,
    val isInWatchlist: Boolean = false
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class TvDetailsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val mediaRepository: MediaRepository,
    private val profileRepository: ProfileRepository,
    private val userLibraryRepository: UserLibraryRepository
) : ViewModel() {

    private val tvId: Int = checkNotNull(savedStateHandle.get<Int>("tvId"))
    private val detailsState = MutableStateFlow<UiResult<TvShowDetails>>(UiResult.Loading)
    private val selectedSeasonState = MutableStateFlow(1)
    private val episodesState = MutableStateFlow<UiResult<List<Episode>>>(UiResult.Loading)
    private val episodeSheetState = MutableStateFlow<Episode?>(null)

    private val isInWatchlistFlow = profileRepository.activeProfileId.flatMapLatest { profileId ->
        if (profileId == null) flowOf(false)
        else userLibraryRepository.observeIsInWatchlist(profileId, tvId, MediaType.TV)
    }

    val uiState: StateFlow<TvDetailsUiState> = combine(
        detailsState,
        selectedSeasonState,
        episodesState,
        episodeSheetState,
        isInWatchlistFlow
    ) { details, seasonNum, episodes, sheetEpisode, inWatchlist ->
        TvDetailsUiState(
            tvId = tvId,
            detailsResult = details,
            selectedSeasonNumber = seasonNum,
            episodesResult = episodes,
            selectedEpisodeForSheet = sheetEpisode,
            isInWatchlist = inWatchlist
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TvDetailsUiState(tvId = tvId)
    )

    init {
        loadDetails()
    }

    fun loadDetails() {
        viewModelScope.launch {
            detailsState.value = UiResult.Loading
            val result = mediaRepository.getTvShowDetails(tvId)
            detailsState.value = result
            if (result is UiResult.Success) {
                val show = result.data
                val profileId = profileRepository.activeProfileId.firstOrNull()
                if (profileId != null) {
                    userLibraryRepository.recordRecentView(profileId, show.toMediaItem())
                }
                val defaultSeason = show.seasons
                    .firstOrNull { it.seasonNumber > 0 }?.seasonNumber
                    ?: show.seasons.firstOrNull()?.seasonNumber
                    ?: 1
                selectSeason(defaultSeason)
            }
        }
    }

    fun selectSeason(seasonNumber: Int) {
        selectedSeasonState.value = seasonNumber
        viewModelScope.launch {
            episodesState.value = UiResult.Loading
            episodesState.value = mediaRepository.getTvSeasonEpisodes(tvId, seasonNumber)
        }
    }

    fun openEpisodeDetails(episode: Episode) {
        episodeSheetState.update { episode }
    }

    fun dismissEpisodeDetails() {
        episodeSheetState.update { null }
    }

    fun toggleWatchlist() {
        val show = (detailsState.value as? UiResult.Success)?.data ?: return
        viewModelScope.launch {
            val profileId = profileRepository.activeProfileId.firstOrNull() ?: return@launch
            userLibraryRepository.toggleWatchlist(profileId, show.toMediaItem())
        }
    }
}
