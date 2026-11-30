package com.reelora.tv.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.reelora.tv.BuildConfig
import com.reelora.tv.domain.model.UserProfile
import com.reelora.tv.domain.repository.MediaRepository
import com.reelora.tv.domain.repository.ProfileRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val activeProfile: UserProfile? = null,
    val appVersion: String = "${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
    val themeModeLabel: String = "Dark Mode Enforced (Obsidian Cinema)",
    val isTmdbConfigured: Boolean = false,
    val showClearDataDialog: Boolean = false,
    val statusMessage: String? = null
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val profileRepository: ProfileRepository,
    mediaRepository: MediaRepository
) : ViewModel() {

    private val dialogState = MutableStateFlow(false)
    private val messageState = MutableStateFlow<String?>(null)
    private val tmdbConfigured = mediaRepository.isTmdbConfigured()

    val uiState: StateFlow<SettingsUiState> = combine(
        profileRepository.activeProfile,
        dialogState,
        messageState
    ) { profile, showDialog, message ->
        SettingsUiState(
            activeProfile = profile,
            isTmdbConfigured = tmdbConfigured,
            showClearDataDialog = showDialog,
            statusMessage = message
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SettingsUiState(isTmdbConfigured = tmdbConfigured)
    )

    fun requestClearProfileData() {
        dialogState.value = true
    }

    fun dismissClearProfileData() {
        dialogState.value = false
    }

    fun confirmClearProfileData() {
        val profile = uiState.value.activeProfile ?: return
        viewModelScope.launch {
            profileRepository.clearProfileData(profile.id)
            dialogState.value = false
            messageState.update { "Cleared watchlist, continue watching, and recent activity for ${profile.name}." }
        }
    }
}
