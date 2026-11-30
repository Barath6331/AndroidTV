package com.reelora.tv.core.player

import android.content.Context
import androidx.annotation.OptIn
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.TrackGroup
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.common.Tracks
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.Locale

data class MediaTrackOption(
    val groupIndex: Int,
    val trackIndex: Int,
    val label: String,
    val language: String?,
    val isSelected: Boolean,
    internal val trackGroup: TrackGroup
)

data class PlaybackSnapshot(
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = true,
    val isEnded: Boolean = false,
    val isInitialized: Boolean = false,
    val currentPositionMs: Long = 0L,
    val durationMs: Long = 0L,
    val errorMessage: String? = null,
    val audioTracks: List<MediaTrackOption> = emptyList(),
    val subtitleTracks: List<MediaTrackOption> = emptyList(),
    val captionsDisabled: Boolean = true
)

/**
 * Lifecycle-aware wrapper around Media3 [ExoPlayer] that exposes immutable playback state,
 * track inspection/selection, and safe resource cleanup.
 */
@OptIn(UnstableApi::class)
class ReeloraPlayerController(context: Context) {

    val exoPlayer: ExoPlayer = ExoPlayer.Builder(context.applicationContext).build()

    private val _snapshot = MutableStateFlow(PlaybackSnapshot())
    val snapshot: StateFlow<PlaybackSnapshot> = _snapshot.asStateFlow()

    private var lastLoadedUrl: String? = null
    private var initialSeekPositionMs: Long = 0L
    private var hasAppliedInitialSeek: Boolean = false

    private val listener = object : Player.Listener {
        override fun onPlaybackStateChanged(playbackState: Int) {
            when (playbackState) {
                Player.STATE_BUFFERING -> {
                    _snapshot.update {
                        it.copy(isBuffering = true, isEnded = false)
                    }
                }
                Player.STATE_READY -> {
                    if (!hasAppliedInitialSeek && initialSeekPositionMs > 0L) {
                        val duration = exoPlayer.duration.coerceAtLeast(0L)
                        if (duration == 0L || initialSeekPositionMs < duration - 1000L) {
                            exoPlayer.seekTo(initialSeekPositionMs)
                        }
                        hasAppliedInitialSeek = true
                    }
                    syncProgressSnapshot()
                    _snapshot.update {
                        it.copy(
                            isBuffering = false,
                            isEnded = false,
                            isInitialized = true,
                            errorMessage = null
                        )
                    }
                }
                Player.STATE_ENDED -> {
                    syncProgressSnapshot()
                    _snapshot.update {
                        it.copy(
                            isPlaying = false,
                            isBuffering = false,
                            isEnded = true
                        )
                    }
                }
                Player.STATE_IDLE -> {
                    _snapshot.update { it.copy(isBuffering = false) }
                }
            }
        }

        override fun onIsPlayingChanged(isPlaying: Boolean) {
            _snapshot.update { it.copy(isPlaying = isPlaying) }
        }

        override fun onTracksChanged(tracks: Tracks) {
            extractTracks(tracks)
        }

        override fun onPlayerError(error: PlaybackException) {
            _snapshot.update {
                it.copy(
                    isPlaying = false,
                    isBuffering = false,
                    errorMessage = "Playback error (${error.errorCodeName}): ${error.localizedMessage ?: "Unable to play media stream."}"
                )
            }
        }
    }

    init {
        exoPlayer.addListener(listener)
    }

    fun loadMedia(
        url: String,
        resumePositionMs: Long = 0L,
        preferCaptions: Boolean = false,
        playWhenReady: Boolean = true
    ) {
        if (lastLoadedUrl == url && _snapshot.value.isInitialized && _snapshot.value.errorMessage == null) {
            return
        }
        lastLoadedUrl = url
        initialSeekPositionMs = resumePositionMs.coerceAtLeast(0L)
        hasAppliedInitialSeek = false

        exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters
            .buildUpon()
            .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, !preferCaptions)
            .build()

        _snapshot.update {
            it.copy(
                isBuffering = true,
                isEnded = false,
                errorMessage = null,
                captionsDisabled = !preferCaptions
            )
        }
        exoPlayer.setMediaItem(MediaItem.fromUri(url))
        exoPlayer.playWhenReady = playWhenReady
        exoPlayer.prepare()
    }

    fun retry() {
        val url = lastLoadedUrl ?: return
        val resumeAt = exoPlayer.currentPosition.coerceAtLeast(initialSeekPositionMs)
        lastLoadedUrl = null
        loadMedia(
            url = url,
            resumePositionMs = resumeAt,
            preferCaptions = !_snapshot.value.captionsDisabled,
            playWhenReady = true
        )
    }

    fun togglePlayPause() {
        if (_snapshot.value.isEnded) {
            replayFromStart()
            return
        }
        if (exoPlayer.isPlaying) {
            exoPlayer.pause()
        } else {
            exoPlayer.play()
        }
        syncProgressSnapshot()
    }

    fun pause() {
        if (exoPlayer.isPlaying) {
            exoPlayer.pause()
        }
        syncProgressSnapshot()
    }

    fun replayFromStart() {
        exoPlayer.seekTo(0L)
        exoPlayer.playWhenReady = true
        exoPlayer.play()
        _snapshot.update { it.copy(isEnded = false, currentPositionMs = 0L) }
    }

    fun seekBy(deltaMs: Long) {
        val duration = exoPlayer.duration.coerceAtLeast(0L)
        val current = exoPlayer.currentPosition.coerceAtLeast(0L)
        val target = if (duration > 0L) {
            (current + deltaMs).coerceIn(0L, duration)
        } else {
            (current + deltaMs).coerceAtLeast(0L)
        }
        exoPlayer.seekTo(target)
        _snapshot.update { it.copy(currentPositionMs = target, isEnded = false) }
    }

    fun seekToFraction(fraction: Float) {
        val duration = exoPlayer.duration
        if (duration <= 0L) return
        val target = (duration * fraction.coerceIn(0f, 1f)).toLong()
        exoPlayer.seekTo(target)
        _snapshot.update { it.copy(currentPositionMs = target, isEnded = false) }
    }

    fun selectAudioTrack(option: MediaTrackOption) {
        val params = exoPlayer.trackSelectionParameters.buildUpon()
            .setOverrideForType(TrackSelectionOverride(option.trackGroup, option.trackIndex))
            .build()
        exoPlayer.trackSelectionParameters = params
        extractTracks(exoPlayer.currentTracks)
    }

    fun selectSubtitleTrack(option: MediaTrackOption?) {
        val builder = exoPlayer.trackSelectionParameters.buildUpon()
        if (option == null) {
            builder.setTrackTypeDisabled(C.TRACK_TYPE_TEXT, true)
            _snapshot.update { it.copy(captionsDisabled = true) }
        } else {
            builder.setTrackTypeDisabled(C.TRACK_TYPE_TEXT, false)
            builder.setOverrideForType(TrackSelectionOverride(option.trackGroup, option.trackIndex))
            _snapshot.update { it.copy(captionsDisabled = false) }
        }
        exoPlayer.trackSelectionParameters = builder.build()
        extractTracks(exoPlayer.currentTracks)
    }

    fun syncProgressSnapshot() {
        val position = exoPlayer.currentPosition.coerceAtLeast(0L)
        val duration = exoPlayer.duration.takeIf { it != C.TIME_UNSET && it > 0L } ?: 0L
        _snapshot.update {
            it.copy(
                currentPositionMs = position,
                durationMs = duration,
                isPlaying = exoPlayer.isPlaying
            )
        }
    }

    fun release() {
        exoPlayer.removeListener(listener)
        exoPlayer.release()
    }

    private fun extractTracks(tracks: Tracks) {
        val audioList = mutableListOf<MediaTrackOption>()
        val textList = mutableListOf<MediaTrackOption>()

        tracks.groups.forEachIndexed { groupIdx, group ->
            for (trackIdx in 0 until group.length) {
                val format = group.getTrackFormat(trackIdx)
                val lang = format.language?.takeIf { it.isNotBlank() && it != C.LANGUAGE_UNDETERMINED }
                val langDisplay = lang?.let { Locale.forLanguageTag(it).displayLanguage }
                    ?.takeIf { it.isNotBlank() }
                val baseLabel = format.label?.takeIf { it.isNotBlank() }
                    ?: langDisplay
                    ?: "Track ${trackIdx + 1}"

                when (group.type) {
                    C.TRACK_TYPE_AUDIO -> {
                        val channelSuffix = if (format.channelCount > 0) " (${format.channelCount}ch)" else ""
                        audioList.add(
                            MediaTrackOption(
                                groupIndex = groupIdx,
                                trackIndex = trackIdx,
                                label = "$baseLabel$channelSuffix",
                                language = lang,
                                isSelected = group.isTrackSelected(trackIdx),
                                trackGroup = group.mediaTrackGroup
                            )
                        )
                    }
                    C.TRACK_TYPE_TEXT -> {
                        textList.add(
                            MediaTrackOption(
                                groupIndex = groupIdx,
                                trackIndex = trackIdx,
                                label = baseLabel,
                                language = lang,
                                isSelected = group.isTrackSelected(trackIdx),
                                trackGroup = group.mediaTrackGroup
                            )
                        )
                    }
                }
            }
        }

        _snapshot.update {
            it.copy(
                audioTracks = audioList,
                subtitleTracks = textList,
                captionsDisabled = exoPlayer.trackSelectionParameters.disabledTrackTypes.contains(C.TRACK_TYPE_TEXT)
            )
        }
    }
}
