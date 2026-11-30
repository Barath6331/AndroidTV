package com.reelora.tv.presentation.player

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.reelora.tv.BuildConfig
import com.reelora.tv.domain.model.MediaType
import com.reelora.tv.domain.model.WatchProgress
import com.reelora.tv.domain.repository.ProfileRepository
import com.reelora.tv.domain.repository.UserLibraryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PlayerLaunchArgs(
    val contentId: Int,
    val mediaType: MediaType,
    val title: String,
    val posterPath: String?,
    val backdropPath: String?,
    val seasonNumber: Int?,
    val episodeNumber: Int?,
    val episodeTitle: String?,
    val streamUrl: String = BuildConfig.DEFAULT_SAMPLE_VIDEO_URL
)

data class PlayerUiMetaState(
    val args: PlayerLaunchArgs,
    val activeProfileId: Long? = null,
    val initialResumePositionMs: Long = 0L,
    val preferCaptions: Boolean = false,
    val isReadyToLoad: Boolean = false
)

@HiltViewModel
class PlayerViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val profileRepository: ProfileRepository,
    private val userLibraryRepository: UserLibraryRepository
) : ViewModel() {

    private val args = PlayerLaunchArgs(
        contentId = checkNotNull(savedStateHandle.get<Int>("contentId")),
        mediaType = MediaType.fromApiValue(savedStateHandle.get<String>("mediaType")) ?: MediaType.MOVIE,
        title = savedStateHandle.get<String>("title").orEmpty().ifBlank { "REELORA Sample Stream" },
        posterPath = savedStateHandle.get<String>("posterPath")?.takeIf { it.isNotBlank() },
        backdropPath = savedStateHandle.get<String>("backdropPath")?.takeIf { it.isNotBlank() },
        seasonNumber = savedStateHandle.get<Int>("season")?.takeIf { it >= 0 },
        episodeNumber = savedStateHandle.get<Int>("episode")?.takeIf { it > 0 },
        episodeTitle = savedStateHandle.get<String>("episodeTitle")?.takeIf { it.isNotBlank() }
    )

    private val _metaState = MutableStateFlow(PlayerUiMetaState(args = args))
    val metaState: StateFlow<PlayerUiMetaState> = _metaState.asStateFlow()

    init {
        loadSavedResumeState()
    }

    private fun loadSavedResumeState() {
        viewModelScope.launch {
            val profile = profileRepository.activeProfile.firstOrNull()
            val profileId = profile?.id
            val saved = if (profileId != null) {
                userLibraryRepository.getWatchProgress(
                    profileId = profileId,
                    contentId = args.contentId,
                    mediaType = args.mediaType,
                    seasonNumber = args.seasonNumber,
                    episodeNumber = args.episodeNumber
                )
            } else {
                null
            }
            val resumeMs = if (saved != null && !saved.isCompleted && saved.positionMs > 0L) {
                saved.positionMs
            } else {
                0L
            }
            _metaState.update {
                it.copy(
                    activeProfileId = profileId,
                    initialResumePositionMs = resumeMs,
                    preferCaptions = profile?.preferCaptions ?: false,
                    isReadyToLoad = true
                )
            }
        }
    }

    fun persistProgress(positionMs: Long, durationMs: Long, isEnded: Boolean) {
        val profileId = _metaState.value.activeProfileId ?: return
        if (durationMs <= 0L && !isEnded) return

        viewModelScope.launch {
            userLibraryRepository.saveWatchProgress(
                WatchProgress(
                    profileId = profileId,
                    contentId = args.contentId,
                    mediaType = args.mediaType,
                    title = args.title,
                    posterPath = args.posterPath,
                    backdropPath = args.backdropPath,
                    seasonNumber = args.seasonNumber,
                    episodeNumber = args.episodeNumber,
                    episodeTitle = args.episodeTitle,
                    positionMs = if (isEnded) durationMs else positionMs,
                    durationMs = durationMs,
                    isCompleted = isEnded,
                    lastWatchedAt = System.currentTimeMillis()
                )
            )
        }
    }
}
