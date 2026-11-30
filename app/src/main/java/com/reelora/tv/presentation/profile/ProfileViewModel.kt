package com.reelora.tv.presentation.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.reelora.tv.core.designsystem.ProfileAvatars
import com.reelora.tv.data.repository.implementation.ProfileRepositoryImpl
import com.reelora.tv.domain.model.UserProfile
import com.reelora.tv.domain.repository.ProfileRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProfileEditorState(
    val isVisible: Boolean = false,
    val editingProfileId: Long? = null,
    val name: String = "",
    val selectedAvatarId: String = ProfileAvatars.presets.first().id,
    val preferCaptions: Boolean = false,
    val autoplayNext: Boolean = true,
    val validationError: String? = null,
    val isSaving: Boolean = false
)

data class ProfileSelectionUiState(
    val profiles: List<UserProfile> = emptyList(),
    val isLoading: Boolean = true,
    val isManageMode: Boolean = false,
    val maxProfiles: Int = ProfileRepositoryImpl.MAX_PROFILES,
    val editor: ProfileEditorState = ProfileEditorState(),
    val pendingDeleteProfile: UserProfile? = null,
    val errorMessage: String? = null
) {
    val canCreateMore: Boolean get() = profiles.size < maxProfiles
}

sealed interface ProfileNavigationEvent {
    data object NavigateToHome : ProfileNavigationEvent
}

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val profileRepository: ProfileRepository
) : ViewModel() {

    private val internalState = MutableStateFlow(ProfileSelectionUiState())
    private val _events = MutableSharedFlow<ProfileNavigationEvent>()
    val events: SharedFlow<ProfileNavigationEvent> = _events.asSharedFlow()

    val uiState: StateFlow<ProfileSelectionUiState> = combine(
        profileRepository.profiles,
        internalState
    ) { profiles, state ->
        state.copy(
            profiles = profiles,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ProfileSelectionUiState()
    )

    fun selectProfile(profile: UserProfile) {
        viewModelScope.launch {
            profileRepository.selectActiveProfile(profile.id)
            _events.emit(ProfileNavigationEvent.NavigateToHome)
        }
    }

    fun toggleManageMode() {
        internalState.update { it.copy(isManageMode = !it.isManageMode, errorMessage = null) }
    }

    fun openCreateProfile() {
        if (uiState.value.profiles.size >= ProfileRepositoryImpl.MAX_PROFILES) {
            internalState.update {
                it.copy(errorMessage = "Maximum of ${ProfileRepositoryImpl.MAX_PROFILES} profiles allowed.")
            }
            return
        }
        val nextAvatar = ProfileAvatars.presets[uiState.value.profiles.size % ProfileAvatars.presets.size]
        internalState.update {
            it.copy(
                errorMessage = null,
                editor = ProfileEditorState(
                    isVisible = true,
                    editingProfileId = null,
                    name = "",
                    selectedAvatarId = nextAvatar.id,
                    preferCaptions = false,
                    autoplayNext = true
                )
            )
        }
    }

    fun openEditProfile(profile: UserProfile) {
        internalState.update {
            it.copy(
                errorMessage = null,
                editor = ProfileEditorState(
                    isVisible = true,
                    editingProfileId = profile.id,
                    name = profile.name,
                    selectedAvatarId = profile.avatarId,
                    preferCaptions = profile.preferCaptions,
                    autoplayNext = profile.autoplayNext
                )
            )
        }
    }

    fun closeEditor() {
        internalState.update { it.copy(editor = ProfileEditorState()) }
    }

    fun onEditorNameChanged(name: String) {
        internalState.update {
            it.copy(
                editor = it.editor.copy(
                    name = name.take(ProfileRepositoryImpl.MAX_PROFILE_NAME_LENGTH),
                    validationError = null
                )
            )
        }
    }

    fun onEditorAvatarSelected(avatarId: String) {
        internalState.update {
            it.copy(editor = it.editor.copy(selectedAvatarId = avatarId))
        }
    }

    fun onEditorPreferCaptionsChanged(enabled: Boolean) {
        internalState.update {
            it.copy(editor = it.editor.copy(preferCaptions = enabled))
        }
    }

    fun onEditorAutoplayNextChanged(enabled: Boolean) {
        internalState.update {
            it.copy(editor = it.editor.copy(autoplayNext = enabled))
        }
    }

    fun saveEditorProfile() {
        val editor = internalState.value.editor
        val trimmed = editor.name.trim()
        if (trimmed.isEmpty()) {
            internalState.update {
                it.copy(editor = editor.copy(validationError = "Please enter a profile name."))
            }
            return
        }

        viewModelScope.launch {
            internalState.update { it.copy(editor = it.editor.copy(isSaving = true)) }
            val result = if (editor.editingProfileId == null) {
                profileRepository.createProfile(
                    name = trimmed,
                    avatarId = editor.selectedAvatarId,
                    preferCaptions = editor.preferCaptions,
                    autoplayNext = editor.autoplayNext
                )
            } else {
                profileRepository.updateProfile(
                    profileId = editor.editingProfileId,
                    name = trimmed,
                    avatarId = editor.selectedAvatarId,
                    preferCaptions = editor.preferCaptions,
                    autoplayNext = editor.autoplayNext
                )
            }
            result.fold(
                onSuccess = {
                    internalState.update {
                        it.copy(editor = ProfileEditorState(), isManageMode = false)
                    }
                },
                onFailure = { throwable ->
                    internalState.update {
                        it.copy(
                            editor = it.editor.copy(
                                isSaving = false,
                                validationError = throwable.message ?: "Unable to save profile."
                            )
                        )
                    }
                }
            )
        }
    }

    fun requestDeleteProfile(profile: UserProfile) {
        internalState.update { it.copy(pendingDeleteProfile = profile) }
    }

    fun cancelDeleteProfile() {
        internalState.update { it.copy(pendingDeleteProfile = null) }
    }

    fun confirmDeleteProfile() {
        val target = internalState.value.pendingDeleteProfile ?: return
        viewModelScope.launch {
            profileRepository.deleteProfile(target.id).fold(
                onSuccess = {
                    internalState.update {
                        it.copy(
                            pendingDeleteProfile = null,
                            isManageMode = false
                        )
                    }
                },
                onFailure = { error ->
                    internalState.update {
                        it.copy(
                            pendingDeleteProfile = null,
                            errorMessage = error.message ?: "Failed to delete profile."
                        )
                    }
                }
            )
        }
    }
}
