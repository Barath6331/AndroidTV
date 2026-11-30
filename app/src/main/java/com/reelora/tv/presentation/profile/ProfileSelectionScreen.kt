package com.reelora.tv.presentation.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.reelora.tv.core.designsystem.GenreChip
import com.reelora.tv.core.designsystem.PrimaryActionButton
import com.reelora.tv.core.designsystem.ProfileAvatarIcon
import com.reelora.tv.core.designsystem.ProfileAvatars
import com.reelora.tv.core.designsystem.ReeloraColors
import com.reelora.tv.core.designsystem.ReeloraDimens
import com.reelora.tv.core.designsystem.ReeloraFocusableSurface
import com.reelora.tv.core.designsystem.ReeloraShapes
import com.reelora.tv.core.designsystem.ReeloraTypography
import com.reelora.tv.core.designsystem.ReeloraWordmark
import com.reelora.tv.core.designsystem.SecondaryActionButton
import com.reelora.tv.domain.model.UserProfile
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ProfileSelectionRoute(
    onProfileSelected: () -> Unit,
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                ProfileNavigationEvent.NavigateToHome -> onProfileSelected()
            }
        }
    }

    ProfileSelectionScreen(
        uiState = uiState,
        onSelectProfile = viewModel::selectProfile,
        onToggleManageMode = viewModel::toggleManageMode,
        onOpenCreateProfile = viewModel::openCreateProfile,
        onOpenEditProfile = viewModel::openEditProfile,
        onRequestDeleteProfile = viewModel::requestDeleteProfile,
        onConfirmDeleteProfile = viewModel::confirmDeleteProfile,
        onCancelDeleteProfile = viewModel::cancelDeleteProfile,
        onEditorNameChanged = viewModel::onEditorNameChanged,
        onEditorAvatarSelected = viewModel::onEditorAvatarSelected,
        onEditorPreferCaptionsChanged = viewModel::onEditorPreferCaptionsChanged,
        onEditorAutoplayNextChanged = viewModel::onEditorAutoplayNextChanged,
        onSaveEditorProfile = viewModel::saveEditorProfile,
        onCloseEditor = viewModel::closeEditor
    )
}

@Composable
fun ProfileSelectionScreen(
    uiState: ProfileSelectionUiState,
    onSelectProfile: (UserProfile) -> Unit,
    onToggleManageMode: () -> Unit,
    onOpenCreateProfile: () -> Unit,
    onOpenEditProfile: (UserProfile) -> Unit,
    onRequestDeleteProfile: (UserProfile) -> Unit,
    onConfirmDeleteProfile: () -> Unit,
    onCancelDeleteProfile: () -> Unit,
    onEditorNameChanged: (String) -> Unit,
    onEditorAvatarSelected: (String) -> Unit,
    onEditorPreferCaptionsChanged: (Boolean) -> Unit,
    onEditorAutoplayNextChanged: (Boolean) -> Unit,
    onSaveEditorProfile: () -> Unit,
    onCloseEditor: () -> Unit
) {
    val firstFocusRequester = remember { FocusRequester() }

    LaunchedEffect(uiState.isLoading, uiState.profiles.size, uiState.editor.isVisible, uiState.pendingDeleteProfile) {
        if (!uiState.isLoading && !uiState.editor.isVisible && uiState.pendingDeleteProfile == null) {
            kotlinx.coroutines.delay(50L)
            runCatching { firstFocusRequester.requestFocus() }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF151230),
                        ReeloraColors.BackgroundDeep
                    )
                )
            )
            .padding(
                horizontal = ReeloraDimens.OverscanHorizontal,
                vertical = ReeloraDimens.OverscanVertical
            )
            .testTag("profile_selection_screen")
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar with REELORA logo + Manage Profiles toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                ReeloraWordmark(emblemSize = 40.dp, fontSize = 24.sp)
                if (uiState.profiles.isNotEmpty()) {
                    SecondaryActionButton(
                        text = if (uiState.isManageMode) "Done Managing" else "Manage Profiles",
                        icon = if (uiState.isManageMode) Icons.Rounded.Check else Icons.Rounded.Settings,
                        isActive = uiState.isManageMode,
                        onClick = onToggleManageMode,
                        modifier = Modifier.testTag("manage_profiles_button")
                    )
                }
            }

            Spacer(modifier = Modifier.weight(0.6f))

            Text(
                text = when {
                    uiState.profiles.isEmpty() -> "Welcome to REELORA"
                    uiState.isManageMode -> "Manage Profiles"
                    else -> "Who's Watching?"
                },
                style = ReeloraTypography.displayMedium,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = when {
                    uiState.profiles.isEmpty() ->
                        "Create a local viewing profile to personalize your watchlist and playback progress."
                    uiState.isManageMode ->
                        "Select a profile to edit its details or remove it from this device."
                    else ->
                        "Select a profile (${uiState.profiles.size}/${uiState.maxProfiles} local profiles)"
                },
                style = ReeloraTypography.bodyLarge,
                color = ReeloraColors.TextSecondary,
                textAlign = TextAlign.Center
            )

            uiState.errorMessage?.let { msg ->
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = msg,
                    style = ReeloraTypography.bodyMedium.copy(color = ReeloraColors.ErrorRose)
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            if (uiState.isLoading) {
                CircularProgressIndicator(color = ReeloraColors.AccentVioletBright)
            } else {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp)
                ) {
                    itemsIndexed(
                        items = uiState.profiles,
                        key = { _, profile -> profile.id }
                    ) { index, profile ->
                        ProfileCardItem(
                            profile = profile,
                            isManageMode = uiState.isManageMode,
                            onSelect = { onSelectProfile(profile) },
                            onEdit = { onOpenEditProfile(profile) },
                            onDelete = { onRequestDeleteProfile(profile) },
                            modifier = if (index == 0) {
                                Modifier.focusRequester(firstFocusRequester)
                            } else {
                                Modifier
                            }
                        )
                    }

                    if (uiState.canCreateMore) {
                        item(key = "add_profile_card") {
                            AddProfileCard(
                                onClick = onOpenCreateProfile,
                                modifier = if (uiState.profiles.isEmpty()) {
                                    Modifier.focusRequester(firstFocusRequester)
                                } else {
                                    Modifier
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Text(
                text = "Use D-pad arrows to navigate • Press OK / Center to select",
                style = ReeloraTypography.labelMedium.copy(color = ReeloraColors.TextMuted)
            )
        }

        if (uiState.editor.isVisible) {
            ProfileEditorOverlay(
                state = uiState.editor,
                onNameChanged = onEditorNameChanged,
                onAvatarSelected = onEditorAvatarSelected,
                onPreferCaptionsChanged = onEditorPreferCaptionsChanged,
                onAutoplayNextChanged = onEditorAutoplayNextChanged,
                onSave = onSaveEditorProfile,
                onDismiss = onCloseEditor
            )
        }

        uiState.pendingDeleteProfile?.let { profileToDelete ->
            DeleteProfileConfirmOverlay(
                profile = profileToDelete,
                onConfirm = onConfirmDeleteProfile,
                onDismiss = onCancelDeleteProfile
            )
        }
    }
}

@Composable
private fun ProfileCardItem(
    profile: UserProfile,
    isManageMode: Boolean,
    onSelect: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dateLabel = remember(profile.createdAt) {
        SimpleDateFormat("MMM d, yyyy", Locale.US).format(Date(profile.createdAt))
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(184.dp)
    ) {
        ReeloraFocusableSurface(
            onClick = if (isManageMode) onEdit else onSelect,
            modifier = modifier
                .fillMaxWidth()
                .testTag("profile_card_${profile.id}"),
            shape = ReeloraShapes.Large,
            containerColor = ReeloraColors.SurfaceCard,
            focusedContainerColor = ReeloraColors.SurfaceCardFocused
        ) { isFocused ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(contentAlignment = Alignment.BottomEnd) {
                    ProfileAvatarIcon(
                        avatarId = profile.avatarId,
                        size = 94.dp,
                        isFocused = isFocused
                    )
                    if (isManageMode) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .background(ReeloraColors.AccentViolet, CircleShape)
                                .border(2.dp, ReeloraColors.BackgroundDeep, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = "Edit profile",
                                tint = ReeloraColors.TextPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = profile.name,
                    style = ReeloraTypography.titleLarge.copy(
                        color = if (isFocused) ReeloraColors.TextPrimary else ReeloraColors.TextPrimary,
                        fontWeight = FontWeight.Bold
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Since $dateLabel",
                    style = ReeloraTypography.labelSmall.copy(color = ReeloraColors.TextMuted),
                    maxLines = 1
                )
            }
        }

        if (isManageMode) {
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SecondaryActionButton(
                    text = "Edit",
                    icon = Icons.Rounded.Edit,
                    onClick = onEdit,
                    modifier = Modifier.testTag("edit_profile_${profile.id}")
                )
                SecondaryActionButton(
                    text = "Delete",
                    icon = Icons.Rounded.DeleteOutline,
                    onClick = onDelete,
                    modifier = Modifier.testTag("delete_profile_${profile.id}")
                )
            }
        }
    }
}

@Composable
private fun AddProfileCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    ReeloraFocusableSurface(
        onClick = onClick,
        modifier = modifier
            .width(184.dp)
            .testTag("add_profile_button"),
        shape = ReeloraShapes.Large,
        containerColor = ReeloraColors.BackgroundElevated,
        focusedContainerColor = ReeloraColors.SurfaceCardFocused,
        borderColor = ReeloraColors.BorderSubtle
    ) { isFocused ->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(94.dp)
                    .background(
                        if (isFocused) ReeloraColors.AccentViolet.copy(alpha = 0.25f) else ReeloraColors.SurfaceCard,
                        CircleShape
                    )
                    .border(
                        width = 2.dp,
                        color = if (isFocused) ReeloraColors.AccentCyan else ReeloraColors.BorderSubtle,
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "Create Profile",
                    tint = if (isFocused) ReeloraColors.AccentCyan else ReeloraColors.AccentVioletBright,
                    modifier = Modifier.size(40.dp)
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "Add Profile",
                style = ReeloraTypography.titleLarge.copy(
                    color = ReeloraColors.TextPrimary,
                    fontWeight = FontWeight.Bold
                ),
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Local account",
                style = ReeloraTypography.labelSmall.copy(color = ReeloraColors.TextMuted),
                maxLines = 1
            )
        }
    }
}

@Composable
private fun ProfileEditorOverlay(
    state: ProfileEditorState,
    onNameChanged: (String) -> Unit,
    onAvatarSelected: (String) -> Unit,
    onPreferCaptionsChanged: (Boolean) -> Unit,
    onAutoplayNextChanged: (Boolean) -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit
) {
    val quickFillFocusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(50L)
        runCatching { quickFillFocusRequester.requestFocus() }
    }

    val quickNames = remember { listOf("Cinema Fan", "Family", "Alex", "Guest") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ReeloraColors.ScrimDark)
            .testTag("profile_editor_dialog"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.68f)
                .verticalScroll(rememberScrollState())
                .background(ReeloraColors.BackgroundElevated, ReeloraShapes.Large)
                .border(1.5.dp, ReeloraColors.AccentViolet.copy(alpha = 0.6f), ReeloraShapes.Large)
                .padding(32.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (state.editingProfileId == null) "Create Local Profile" else "Edit Profile",
                    style = ReeloraTypography.headlineLarge
                )
                SecondaryActionButton(
                    text = "Cancel",
                    icon = Icons.Rounded.Close,
                    onClick = onDismiss
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ProfileAvatarIcon(
                    avatarId = state.selectedAvatarId,
                    size = 86.dp,
                    isFocused = true
                )
                Spacer(modifier = Modifier.width(20.dp))
                Column(modifier = Modifier.weight(1f)) {
                    OutlinedTextField(
                        value = state.name,
                        onValueChange = onNameChanged,
                        label = { Text("Profile Name") },
                        placeholder = { Text("Enter name (e.g. Cinema Fan)") },
                        singleLine = true,
                        isError = state.validationError != null,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { onSave() }),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ReeloraColors.AccentCyan,
                            unfocusedBorderColor = ReeloraColors.BorderSubtle,
                            focusedTextColor = ReeloraColors.TextPrimary,
                            unfocusedTextColor = ReeloraColors.TextPrimary,
                            focusedLabelColor = ReeloraColors.AccentCyan,
                            unfocusedLabelColor = ReeloraColors.TextSecondary,
                            cursorColor = ReeloraColors.AccentCyan
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_name_input")
                    )
                    state.validationError?.let { err ->
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = err,
                            style = ReeloraTypography.labelMedium.copy(color = ReeloraColors.ErrorRose)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Quick D-pad name chips for fast TV remote entry
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Quick fill:",
                    style = ReeloraTypography.labelMedium.copy(color = ReeloraColors.TextMuted)
                )
                quickNames.forEachIndexed { idx, suggestion ->
                    GenreChip(
                        name = suggestion,
                        selected = state.name == suggestion,
                        onClick = { onNameChanged(suggestion) },
                        modifier = if (idx == 0) Modifier.focusRequester(quickFillFocusRequester) else Modifier
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))
            Text(
                text = "Choose Avatar",
                style = ReeloraTypography.titleMedium
            )
            Spacer(modifier = Modifier.height(10.dp))

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                contentPadding = PaddingValues(vertical = 4.dp)
            ) {
                items(ProfileAvatars.presets, key = { it.id }) { preset ->
                    val isSelected = preset.id == state.selectedAvatarId
                    ReeloraFocusableSurface(
                        onClick = { onAvatarSelected(preset.id) },
                        shape = ReeloraShapes.Medium,
                        containerColor = if (isSelected) ReeloraColors.SurfaceCardFocused else ReeloraColors.SurfaceCard,
                        borderColor = if (isSelected) ReeloraColors.AccentCyan else ReeloraColors.BorderSubtle,
                        focusedBorderColor = ReeloraColors.AccentVioletBright,
                        modifier = Modifier.testTag("avatar_option_${preset.id}")
                    ) { isFocused ->
                        Column(
                            modifier = Modifier.padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            ProfileAvatarIcon(
                                avatarId = preset.id,
                                size = 54.dp,
                                isFocused = isFocused || isSelected
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = preset.label,
                                style = ReeloraTypography.labelSmall.copy(
                                    color = if (isSelected) ReeloraColors.AccentCyan else ReeloraColors.TextSecondary
                                )
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SecondaryActionButton(
                    text = if (state.preferCaptions) "Captions: On" else "Captions: Off",
                    isActive = state.preferCaptions,
                    onClick = { onPreferCaptionsChanged(!state.preferCaptions) }
                )
                SecondaryActionButton(
                    text = if (state.autoplayNext) "Autoplay Next: On" else "Autoplay Next: Off",
                    isActive = state.autoplayNext,
                    onClick = { onAutoplayNextChanged(!state.autoplayNext) }
                )
                Spacer(modifier = Modifier.weight(1f))
                PrimaryActionButton(
                    text = if (state.isSaving) "Saving..." else "Save Profile",
                    icon = Icons.Rounded.Check,
                    enabled = !state.isSaving,
                    onClick = onSave,
                    modifier = Modifier.testTag("save_profile_button")
                )
            }
        }
    }
}

@Composable
private fun DeleteProfileConfirmOverlay(
    profile: UserProfile,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val cancelFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        runCatching { cancelFocus.requestFocus() }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ReeloraColors.ScrimDark)
            .testTag("delete_profile_dialog"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.48f)
                .background(ReeloraColors.BackgroundElevated, ReeloraShapes.Large)
                .border(1.5.dp, ReeloraColors.ErrorRose.copy(alpha = 0.6f), ReeloraShapes.Large)
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ProfileAvatarIcon(avatarId = profile.avatarId, size = 72.dp)
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "Delete \"${profile.name}\"?",
                style = ReeloraTypography.headlineMedium,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "This permanently removes this profile's watchlist, continue watching history, and playback progress.",
                style = ReeloraTypography.bodyMedium,
                color = ReeloraColors.TextSecondary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(22.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                SecondaryActionButton(
                    text = "Keep Profile",
                    onClick = onDismiss,
                    modifier = Modifier.focusRequester(cancelFocus)
                )
                PrimaryActionButton(
                    text = "Delete Profile",
                    icon = Icons.Rounded.DeleteOutline,
                    onClick = onConfirm,
                    modifier = Modifier.testTag("confirm_delete_profile_button")
                )
            }
        }
    }
}
