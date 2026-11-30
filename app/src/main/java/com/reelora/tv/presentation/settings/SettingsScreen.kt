package com.reelora.tv.presentation.settings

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PersonOutline
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.reelora.tv.R
import com.reelora.tv.core.designsystem.PrimaryActionButton
import com.reelora.tv.core.designsystem.ProfileAvatarIcon
import com.reelora.tv.core.designsystem.ReeloraColors
import com.reelora.tv.core.designsystem.ReeloraDimens
import com.reelora.tv.core.designsystem.ReeloraShapes
import com.reelora.tv.core.designsystem.ReeloraTypography
import com.reelora.tv.core.designsystem.ReeloraWordmark
import com.reelora.tv.core.designsystem.SecondaryActionButton
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SettingsRoute(
    onSwitchProfile: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    SettingsScreen(
        uiState = uiState,
        onSwitchProfile = onSwitchProfile,
        onRequestClearData = viewModel::requestClearProfileData,
        onConfirmClearData = viewModel::confirmClearProfileData,
        onDismissClearData = viewModel::dismissClearProfileData
    )
}

@Composable
fun SettingsScreen(
    uiState: SettingsUiState,
    onSwitchProfile: () -> Unit,
    onRequestClearData: () -> Unit,
    onConfirmClearData: () -> Unit,
    onDismissClearData: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("settings_screen")
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 32.dp,
                end = ReeloraDimens.OverscanHorizontal,
                top = ReeloraDimens.OverscanVertical,
                bottom = 36.dp
            ),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            item(key = "settings_header") {
                Text(text = "Settings", style = ReeloraTypography.displayMedium)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Profile preferences, application information, and TMDB attribution",
                    style = ReeloraTypography.bodyMedium.copy(color = ReeloraColors.TextSecondary)
                )
            }

            uiState.statusMessage?.let { msg ->
                item(key = "status_msg") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(ReeloraColors.SuccessEmerald.copy(alpha = 0.14f), ReeloraShapes.Medium)
                            .border(1.dp, ReeloraColors.SuccessEmerald.copy(alpha = 0.5f), ReeloraShapes.Medium)
                            .padding(16.dp)
                    ) {
                        Text(
                            text = msg,
                            style = ReeloraTypography.bodyMedium.copy(color = ReeloraColors.TextPrimary)
                        )
                    }
                }
            }

            // Current Profile Card
            item(key = "profile_section") {
                SettingsSectionCard(title = "Current Profile") {
                    val profile = uiState.activeProfile
                    if (profile != null) {
                        val createdDate = remember(profile.createdAt) {
                            SimpleDateFormat("MMM d, yyyy", Locale.US).format(Date(profile.createdAt))
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                ProfileAvatarIcon(avatarId = profile.avatarId, size = 64.dp, isFocused = true)
                                Spacer(modifier = Modifier.width(16.dp))
                                Column {
                                    Text(
                                        text = profile.name,
                                        style = ReeloraTypography.headlineMedium
                                    )
                                    Text(
                                        text = "Profile #${profile.id} • Created $createdDate",
                                        style = ReeloraTypography.bodyMedium.copy(color = ReeloraColors.TextSecondary)
                                    )
                                    Text(
                                        text = "Captions: ${if (profile.preferCaptions) "Preferred" else "Default"} • Autoplay Next: ${if (profile.autoplayNext) "On" else "Off"}",
                                        style = ReeloraTypography.labelMedium.copy(color = ReeloraColors.AccentCyan)
                                    )
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                SecondaryActionButton(
                                    text = "Switch Profile",
                                    icon = Icons.Rounded.SwapHoriz,
                                    onClick = onSwitchProfile,
                                    modifier = Modifier.testTag("settings_switch_profile_button")
                                )
                                SecondaryActionButton(
                                    text = "Clear Profile Data",
                                    icon = Icons.Rounded.DeleteSweep,
                                    onClick = onRequestClearData,
                                    modifier = Modifier.testTag("settings_clear_data_button")
                                )
                            }
                        }
                    } else {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.PersonOutline,
                                contentDescription = null,
                                tint = ReeloraColors.TextMuted
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "No active profile selected.",
                                style = ReeloraTypography.bodyLarge
                            )
                        }
                    }
                }
            }

            // App & Theme Info
            item(key = "app_info_section") {
                SettingsSectionCard(title = "Application Information") {
                    InfoKeyValueRow("Application", "REELORA Android TV")
                    InfoKeyValueRow("Version", uiState.appVersion)
                    InfoKeyValueRow("Theme", uiState.themeModeLabel)
                    InfoKeyValueRow(
                        "TMDB API Status",
                        if (uiState.isTmdbConfigured) "Configured via BuildConfig" else "Missing TMDB_API_KEY in local.properties"
                    )
                    InfoKeyValueRow("Video Engine", "AndroidX Media3 ExoPlayer")
                }
            }

            // About & TMDB Attribution
            item(key = "about_section") {
                SettingsSectionCard(title = "About REELORA & Attribution") {
                    ReeloraWordmark(emblemSize = 36.dp, fontSize = 20.sp)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "REELORA is a native Android TV discovery and streaming experience crafted with Jetpack Compose for TV, Clean Architecture, Room persistence, and Media3 ExoPlayer.",
                        style = ReeloraTypography.bodyMedium.copy(color = ReeloraColors.TextSecondary)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(ReeloraColors.SurfaceCard, ReeloraShapes.Small)
                            .border(1.dp, ReeloraColors.BorderSubtle, ReeloraShapes.Small)
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = null,
                            tint = ReeloraColors.AccentCyan
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = stringResource(R.string.tmdb_attribution),
                            style = ReeloraTypography.bodyMedium.copy(
                                color = ReeloraColors.TextPrimary,
                                fontWeight = FontWeight.Medium
                            )
                        )
                    }
                }
            }
        }

        if (uiState.showClearDataDialog && uiState.activeProfile != null) {
            val cancelFocus = remember { FocusRequester() }
            LaunchedEffect(Unit) { runCatching { cancelFocus.requestFocus() } }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ReeloraColors.ScrimDark),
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
                    Text(
                        text = "Clear data for ${uiState.activeProfile.name}?",
                        style = ReeloraTypography.headlineMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Your profile remains active, while saved watchlist items, continue watching progress, and viewing history are cleared.",
                        style = ReeloraTypography.bodyMedium.copy(color = ReeloraColors.TextSecondary)
                    )
                    Spacer(modifier = Modifier.height(22.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        SecondaryActionButton(
                            text = "Cancel",
                            onClick = onDismissClearData,
                            modifier = Modifier.focusRequester(cancelFocus)
                        )
                        PrimaryActionButton(
                            text = "Clear Data",
                            icon = Icons.Rounded.DeleteSweep,
                            onClick = onConfirmClearData,
                            modifier = Modifier.testTag("confirm_clear_data_button")
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsSectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(ReeloraColors.BackgroundElevated, ReeloraShapes.Large)
            .border(1.dp, ReeloraColors.BorderSubtle, ReeloraShapes.Large)
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = title,
            style = ReeloraTypography.titleLarge.copy(
                color = ReeloraColors.AccentVioletBright,
                fontWeight = FontWeight.Bold
            )
        )
        content()
    }
}

@Composable
private fun InfoKeyValueRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = ReeloraTypography.bodyLarge.copy(color = ReeloraColors.TextSecondary)
        )
        Text(
            text = value,
            style = ReeloraTypography.bodyLarge.copy(
                color = ReeloraColors.TextPrimary,
                fontWeight = FontWeight.Medium
            )
        )
    }
}
