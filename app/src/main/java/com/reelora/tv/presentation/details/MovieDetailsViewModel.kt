package com.reelora.tv.presentation.details

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.reelora.tv.core.common.UiResult
import com.reelora.tv.domain.model.MediaType
import com.reelora.tv.domain.model.MovieDetails
import com.reelora.tv.domain.model.WatchProgress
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

data class MovieDetailsUiState(
    val movieId: Int = 0,
    val detailsResult: UiResult<MovieDetails> = UiResult.Loading,
    val isInWatchlist: Boolean = false,
    val savedProgress: WatchProgress? = null,
    val activeProfileId: Long? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class MovieDetailsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val mediaRepository: MediaRepository,
    private val profileRepository: ProfileRepository,
    private val userLibraryRepository: UserLibraryRepository
) : ViewModel() {

    private val movieId: Int = checkNotNull(savedStateHandle.get<Int>("movieId"))
    private val detailsState = MutableStateFlow<UiResult<MovieDetails>>(UiResult.Loading)
    private val progressState = MutableStateFlow<WatchProgress?>(null)

    private val isInWatchlistFlow = profileRepository.activeProfileId.flatMapLatest { profileId ->
        if (profileId == null) flowOf(false)
        else userLibraryRepository.observeIsInWatchlist(profileId, movieId, MediaType.MOVIE)
    }

    val uiState: StateFlow<MovieDetailsUiState> = combine(
        detailsState,
        isInWatchlistFlow,
        progressState,
        profileRepository.activeProfileId
    ) { details, inWatchlist, progress, profileId ->
        MovieDetailsUiState(
            movieId = movieId,
            detailsResult = details,
            isInWatchlist = inWatchlist,
            savedProgress = progress,
            activeProfileId = profileId
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MovieDetailsUiState(movieId = movieId)
    )

    init {
        loadDetails()
        refreshSavedProgress()
    }

    fun loadDetails() {
        viewModelScope.launch {
            detailsState.value = UiResult.Loading
            val res = mediaRepository.getMovieDetails(movieId)
            detailsState.value = res
            if (res is UiResult.Success) {
                val profileId = profileRepository.activeProfileId.firstOrNull()
                if (profileId != null) {
                    userLibraryRepository.recordRecentView(profileId, res.data.toMediaItem())
                }
            }
        }
    }

    fun refreshSavedProgress() {
        viewModelScope.launch {
            val profileId = profileRepository.activeProfileId.firstOrNull() ?: return@launch
            val saved = userLibraryRepository.getWatchProgress(
                profileId = profileId,
                contentId = movieId,
                mediaType = MediaType.MOVIE
            )
            progressState.update { saved?.takeIf { !it.isCompleted && it.positionMs > 0L } }
        }
    }

    fun toggleWatchlist() {
        val details = (detailsState.value as? UiResult.Success)?.data ?: return
        viewModelScope.launch {
            val profileId = profileRepository.activeProfileId.firstOrNull() ?: return@launch
            userLibraryRepository.toggleWatchlist(profileId, details.toMediaItem())
        }
    }
}
