package com.reelora.tv.presentation.player

import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.activity.compose.BackHandler
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Audiotrack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Forward10
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Replay10
import androidx.compose.material.icons.rounded.Subtitles
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.reelora.tv.core.common.Formatters
import com.reelora.tv.core.designsystem.ErrorStateView
import com.reelora.tv.core.designsystem.GenreChip
import com.reelora.tv.core.designsystem.MediaTypeBadge
import com.reelora.tv.core.designsystem.PrimaryActionButton
import com.reelora.tv.core.designsystem.ReeloraColors
import com.reelora.tv.core.designsystem.ReeloraDimens
import com.reelora.tv.core.designsystem.ReeloraFocusableSurface
import com.reelora.tv.core.designsystem.ReeloraShapes
import com.reelora.tv.core.designsystem.ReeloraTypography
import com.reelora.tv.core.designsystem.SecondaryActionButton
import com.reelora.tv.core.player.PlaybackSnapshot
import com.reelora.tv.core.player.ReeloraPlayerController
import com.reelora.tv.domain.model.MediaType
import kotlinx.coroutines.delay

@Composable
fun PlayerRoute(
    onBack: () -> Unit,
    viewModel: PlayerViewModel = hiltViewModel()
) {
    val metaState by viewModel.metaState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val controller = remember(context) { ReeloraPlayerController(context) }
    val playbackSnapshot by controller.snapshot.collectAsStateWithLifecycle()
    val currentPersistCallback by rememberUpdatedState(viewModel::persistProgress)

    // Load media once profile & saved resume position are resolved
    LaunchedEffect(metaState.isReadyToLoad) {
        if (metaState.isReadyToLoad) {
            controller.loadMedia(
                url = metaState.args.streamUrl,
                resumePositionMs = metaState.initialResumePositionMs,
                preferCaptions = metaState.preferCaptions,
                playWhenReady = true
            )
        }
    }

    // Periodic UI progress ticker & room persistence every 4 seconds
    LaunchedEffect(playbackSnapshot.isPlaying) {
        var tickCount = 0
        while (playbackSnapshot.isPlaying) {
            controller.syncProgressSnapshot()
            tickCount++
            if (tickCount % 8 == 0) {
                val snap = controller.snapshot.value
                currentPersistCallback(snap.currentPositionMs, snap.durationMs, snap.isEnded)
            }
            delay(500L)
        }
    }

    // Save immediately when playback ends
    LaunchedEffect(playbackSnapshot.isEnded) {
        if (playbackSnapshot.isEnded) {
            currentPersistCallback(
                playbackSnapshot.durationMs,
                playbackSnapshot.durationMs,
                true
            )
        }
    }

    // Lifecycle awareness (pause on background, release on dispose)
    DisposableEffect(lifecycleOwner, controller) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE || event == Lifecycle.Event.ON_STOP) {
                controller.pause()
                val snap = controller.snapshot.value
                currentPersistCallback(snap.currentPositionMs, snap.durationMs, snap.isEnded)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            val snap = controller.snapshot.value
            currentPersistCallback(snap.currentPositionMs, snap.durationMs, snap.isEnded)
            controller.release()
        }
    }

    val exitPlayer: () -> Unit = {
        controller.pause()
        val snap = controller.snapshot.value
        currentPersistCallback(snap.currentPositionMs, snap.durationMs, snap.isEnded)
        onBack()
    }

    PlayerScreen(
        args = metaState.args,
        snapshot = playbackSnapshot,
        controller = controller,
        onBack = exitPlayer
    )
}

@OptIn(UnstableApi::class)
@Composable
fun PlayerScreen(
    args: PlayerLaunchArgs,
    snapshot: PlaybackSnapshot,
    controller: ReeloraPlayerController,
    onBack: () -> Unit
) {
    var controlsVisible by remember { mutableStateOf(true) }
    var showTracksModal by remember { mutableStateOf(false) }
    var lastInteractionMs by remember { mutableLongStateOf(System.currentTimeMillis()) }

    val playPauseFocusRequester = remember { FocusRequester() }

    val bumpControls: () -> Unit = {
        controlsVisible = true
        lastInteractionMs = System.currentTimeMillis()
    }

    // Auto-hide controls after 5 seconds when playing
    LaunchedEffect(controlsVisible, snapshot.isPlaying, showTracksModal, lastInteractionMs) {
        if (controlsVisible && snapshot.isPlaying && !showTracksModal && snapshot.errorMessage == null && !snapshot.isEnded) {
            delay(5000L)
            if (System.currentTimeMillis() - lastInteractionMs >= 4900L) {
                controlsVisible = false
            }
        }
    }

    LaunchedEffect(controlsVisible, showTracksModal) {
        if (controlsVisible && !showTracksModal && snapshot.errorMessage == null) {
            runCatching { playPauseFocusRequester.requestFocus() }
        }
    }

    BackHandler {
        if (showTracksModal) {
            showTracksModal = false
            bumpControls()
        } else {
            onBack()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .onPreviewKeyEvent { keyEvent ->
                if (keyEvent.type == KeyEventType.KeyDown) {
                    when (keyEvent.key) {
                        Key.MediaPlayPause, Key.Spacebar -> {
                            controller.togglePlayPause()
                            bumpControls()
                            true
                        }
                        Key.MediaFastForward -> {
                            controller.seekBy(10_000L)
                            bumpControls()
                            true
                        }
                        Key.MediaRewind -> {
                            controller.seekBy(-10_000L)
                            bumpControls()
                            true
                        }
                        Key.DirectionCenter, Key.Enter, Key.DirectionUp, Key.DirectionDown,
                        Key.DirectionLeft, Key.DirectionRight -> {
                            if (!controlsVisible) {
                                bumpControls()
                                true
                            } else {
                                lastInteractionMs = System.currentTimeMillis()
                                false
                            }
                        }
                        else -> false
                    }
                } else {
                    false
                }
            }
            .testTag("player_screen")
    ) {
        // Native Media3 PlayerView surface
        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply {
                    player = controller.exoPlayer
                    useController = false
                    resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                    keepScreenOn = true
                    layoutParams = FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                }
            },
            update = { view ->
                if (view.player !== controller.exoPlayer) {
                    view.player = controller.exoPlayer
                }
            },
            modifier = Modifier
                .fillMaxSize()
                .testTag("media3_player_view")
        )

        // Buffering indicator
        if (snapshot.isBuffering && snapshot.errorMessage == null) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = ReeloraColors.AccentCyan)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Buffering stream...",
                        style = ReeloraTypography.labelLarge.copy(color = ReeloraColors.TextPrimary)
                    )
                }
            }
        }

        // Playback Error Overlay
        snapshot.errorMessage?.let { errorMsg ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ReeloraColors.ScrimDark),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    ErrorStateView(
                        message = errorMsg,
                        onRetry = controller::retry,
                        requestRetryFocus = true
                    )
                    SecondaryActionButton(
                        text = "Exit Player",
                        icon = Icons.AutoMirrored.Rounded.ArrowBack,
                        onClick = onBack
                    )
                }
            }
        }

        // Player Controls HUD
        AnimatedVisibility(
            visible = controlsVisible && snapshot.errorMessage == null,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.78f),
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.88f)
                            )
                        )
                    )
                    .padding(
                        horizontal = ReeloraDimens.OverscanHorizontal,
                        vertical = ReeloraDimens.OverscanVertical
                    )
            ) {
                // Top Info Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopStart),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        SecondaryActionButton(
                            text = "Back",
                            icon = Icons.AutoMirrored.Rounded.ArrowBack,
                            onClick = onBack,
                            modifier = Modifier.testTag("player_back_button")
                        )
                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                MediaTypeBadge(
                                    label = if (args.mediaType == MediaType.TV && args.seasonNumber != null && args.episodeNumber != null) {
                                        "S${args.seasonNumber} E${args.episodeNumber}"
                                    } else {
                                        args.mediaType.displayLabel
                                    }
                                )
                                Text(
                                    text = "SAMPLE MP4 STREAM",
                                    style = ReeloraTypography.labelSmall.copy(color = ReeloraColors.RatingGold)
                                )
                            }
                            Text(
                                text = if (!args.episodeTitle.isNullOrBlank()) {
                                    "${args.title} — ${args.episodeTitle}"
                                } else {
                                    args.title
                                },
                                style = ReeloraTypography.headlineMedium
                            )
                        }
                    }

                    SecondaryActionButton(
                        text = "Audio & Subtitles",
                        icon = Icons.Rounded.Subtitles,
                        onClick = {
                            showTracksModal = true
                            bumpControls()
                        },
                        modifier = Modifier.testTag("player_tracks_button")
                    )
                }

                // Bottom Playback Controls & Seek Bar
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomStart)
                ) {
                    val progressFraction = if (snapshot.durationMs > 0L) {
                        (snapshot.currentPositionMs.toFloat() / snapshot.durationMs.toFloat()).coerceIn(0f, 1f)
                    } else {
                        0f
                    }

                    // Interactive D-pad Seek Bar (Left/Right seeks -10s/+10s)
                    ReeloraFocusableSurface(
                        onClick = {
                            controller.togglePlayPause()
                            bumpControls()
                        },
                        shape = ReeloraShapes.Small,
                        containerColor = Color.Transparent,
                        focusedContainerColor = ReeloraColors.SurfaceCard.copy(alpha = 0.45f),
                        borderColor = Color.Transparent,
                        focusedBorderColor = ReeloraColors.AccentCyan,
                        focusedScale = 1.01f,
                        modifier = Modifier
                            .fillMaxWidth()
                            .onPreviewKeyEvent { keyEvent ->
                                if (keyEvent.type == KeyEventType.KeyDown) {
                                    when (keyEvent.key) {
                                        Key.DirectionLeft -> {
                                            controller.seekBy(-5_000L)
                                            bumpControls()
                                            true
                                        }
                                        Key.DirectionRight -> {
                                            controller.seekBy(5_000L)
                                            bumpControls()
                                            true
                                        }
                                        else -> false
                                    }
                                } else {
                                    false
                                }
                            }
                            .testTag("player_seek_bar")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(Color.White.copy(alpha = 0.25f))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(progressFraction.coerceAtLeast(0.01f))
                                        .fillMaxHeight()
                                        .background(
                                            Brush.horizontalGradient(
                                                colors = listOf(ReeloraColors.AccentViolet, ReeloraColors.AccentCyan)
                                            )
                                        )
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = Formatters.formatPlaybackTime(snapshot.currentPositionMs),
                            style = ReeloraTypography.labelLarge.copy(color = ReeloraColors.TextPrimary)
                        )
                        Text(
                            text = if (snapshot.isEnded) "Playback Complete" else "Source: samplelib.com/mp4/sample-30s.mp4",
                            style = ReeloraTypography.labelSmall.copy(color = ReeloraColors.TextMuted)
                        )
                        Text(
                            text = Formatters.formatPlaybackTime(snapshot.durationMs),
                            style = ReeloraTypography.labelLarge.copy(color = ReeloraColors.TextSecondary)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SecondaryActionButton(
                            text = "-10s",
                            icon = Icons.Rounded.Replay10,
                            onClick = {
                                controller.seekBy(-10_000L)
                                bumpControls()
                            },
                            modifier = Modifier.testTag("player_rewind_button")
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        PrimaryActionButton(
                            text = when {
                                snapshot.isEnded -> "Replay"
                                snapshot.isPlaying -> "Pause"
                                else -> "Play"
                            },
                            icon = when {
                                snapshot.isEnded -> Icons.Rounded.Replay
                                snapshot.isPlaying -> Icons.Rounded.Pause
                                else -> Icons.Rounded.PlayArrow
                            },
                            onClick = {
                                controller.togglePlayPause()
                                bumpControls()
                            },
                            modifier = Modifier
                                .focusRequester(playPauseFocusRequester)
                                .testTag("player_play_pause_button")
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        SecondaryActionButton(
                            text = "+10s",
                            icon = Icons.Rounded.Forward10,
                            onClick = {
                                controller.seekBy(10_000L)
                                bumpControls()
                            },
                            modifier = Modifier.testTag("player_forward_button")
                        )
                    }
                }
            }
        }

        // Audio & Subtitle Track Selection Modal
        if (showTracksModal) {
            TrackSelectionModal(
                snapshot = snapshot,
                onSelectAudio = {
                    controller.selectAudioTrack(it)
                    bumpControls()
                },
                onSelectSubtitle = {
                    controller.selectSubtitleTrack(it)
                    bumpControls()
                },
                onDismiss = {
                    showTracksModal = false
                    bumpControls()
                }
            )
        }
    }
}

@Composable
private fun TrackSelectionModal(
    snapshot: PlaybackSnapshot,
    onSelectAudio: (com.reelora.tv.core.player.MediaTrackOption) -> Unit,
    onSelectSubtitle: (com.reelora.tv.core.player.MediaTrackOption?) -> Unit,
    onDismiss: () -> Unit
) {
    val closeFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) { runCatching { closeFocus.requestFocus() } }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ReeloraColors.ScrimDark)
            .testTag("player_tracks_modal"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.56f)
                .background(ReeloraColors.BackgroundElevated, ReeloraShapes.Large)
                .border(1.5.dp, ReeloraColors.AccentViolet.copy(alpha = 0.7f), ReeloraShapes.Large)
                .padding(28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Audio & Subtitles",
                    style = ReeloraTypography.headlineMedium
                )
                SecondaryActionButton(
                    text = "Done",
                    icon = Icons.Rounded.Close,
                    onClick = onDismiss,
                    modifier = Modifier.focusRequester(closeFocus)
                )
            }

            // Audio Tracks
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                androidx.compose.material3.Icon(
                    imageVector = Icons.Rounded.Audiotrack,
                    contentDescription = null,
                    tint = ReeloraColors.AccentCyan,
                    modifier = Modifier.size(20.dp)
                )
                Text(text = "Audio Tracks", style = ReeloraTypography.titleLarge)
            }
            if (snapshot.audioTracks.isEmpty()) {
                Text(
                    text = "No selectable audio tracks detected in this media stream.",
                    style = ReeloraTypography.bodyMedium.copy(color = ReeloraColors.TextMuted)
                )
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    snapshot.audioTracks.forEach { track ->
                        GenreChip(
                            name = track.label,
                            selected = track.isSelected,
                            onClick = { onSelectAudio(track) }
                        )
                    }
                }
                if (snapshot.audioTracks.size == 1) {
                    Text(
                        text = "Only one audio track is embedded in this stream.",
                        style = ReeloraTypography.labelSmall.copy(color = ReeloraColors.TextMuted)
                    )
                }
            }

            // Subtitle Tracks
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                androidx.compose.material3.Icon(
                    imageVector = Icons.Rounded.Subtitles,
                    contentDescription = null,
                    tint = ReeloraColors.AccentVioletBright,
                    modifier = Modifier.size(20.dp)
                )
                Text(text = "Subtitles / Closed Captions", style = ReeloraTypography.titleLarge)
            }
            if (snapshot.subtitleTracks.isEmpty()) {
                Text(
                    text = "No subtitle tracks are available in this sample MP4 stream.",
                    style = ReeloraTypography.bodyMedium.copy(color = ReeloraColors.TextMuted)
                )
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    GenreChip(
                        name = "Off",
                        selected = snapshot.captionsDisabled,
                        onClick = { onSelectSubtitle(null) }
                    )
                    snapshot.subtitleTracks.forEach { sub ->
                        GenreChip(
                            name = sub.label,
                            selected = !snapshot.captionsDisabled && sub.isSelected,
                            onClick = { onSelectSubtitle(sub) }
                        )
                    }
                }
            }
        }
    }
}
