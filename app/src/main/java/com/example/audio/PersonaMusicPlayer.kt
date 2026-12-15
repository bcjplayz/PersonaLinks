package com.example.audio

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.example.model.MusicPlaybackUiState
import com.example.model.OstRepeatMode
import com.example.model.OstTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.random.Random

class PersonaMusicPlayer(context: Context) {
  private val appContext = context.applicationContext
  private val mainScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

  private val _playbackState = MutableStateFlow(MusicPlaybackUiState())
  val playbackState: StateFlow<MusicPlaybackUiState> = _playbackState.asStateFlow()

  private var exoPlayer: ExoPlayer? = null
  private var tickerJob: Job? = null
  private var isReleased = false

  private var ceremonyActive = false
  private var resumeAfterCeremony = false
  private var backgroundActive = false
  private var resumeAfterBackground = false

  private val playerListener = object : Player.Listener {
    override fun onIsPlayingChanged(isPlaying: Boolean) {
      _playbackState.update { state ->
        state.copy(
          isPlaying = isPlaying,
          isBuffering = if (isPlaying) false else state.isBuffering
        )
      }
      if (isPlaying) {
        startPositionTicker()
      } else {
        stopPositionTicker()
      }
    }

    override fun onPlaybackStateChanged(playbackStateCode: Int) {
      val player = exoPlayer ?: return
      when (playbackStateCode) {
        Player.STATE_BUFFERING -> {
          _playbackState.update { it.copy(isBuffering = true) }
        }
        Player.STATE_READY -> {
          val resolvedDuration = player.duration.takeIf { it > 0L && it != C.TIME_UNSET }
            ?: _playbackState.value.currentTrack?.durationMs
            ?: 0L
          _playbackState.update {
            it.copy(
              isBuffering = false,
              durationMs = resolvedDuration,
              positionMs = player.currentPosition.coerceAtLeast(0L),
              errorMessage = null
            )
          }
        }
        Player.STATE_ENDED -> {
          handleTrackEnded()
        }
        Player.STATE_IDLE -> {
          _playbackState.update { it.copy(isBuffering = false, isPlaying = false) }
        }
      }
    }

    override fun onPlayerError(error: PlaybackException) {
      Log.w(TAG, "ExoPlayer playback error: ${error.errorCodeName}", error)
      stopPositionTicker()
      _playbackState.update {
        it.copy(
          isPlaying = false,
          isBuffering = false,
          errorMessage = error.localizedMessage ?: "Unable to stream this track right now."
        )
      }
    }
  }

  private fun getOrCreatePlayer(): ExoPlayer {
    val existing = exoPlayer
    if (existing != null) return existing
    val attrs = AudioAttributes.Builder()
      .setUsage(C.USAGE_MEDIA)
      .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
      .build()
    return ExoPlayer.Builder(appContext)
      .setAudioAttributes(attrs, true)
      .build()
      .apply {
        addListener(playerListener)
        exoPlayer = this
      }
  }

  fun playTrack(track: OstTrack, queue: List<OstTrack>) {
    if (isReleased) return
    val normalizedQueue = if (queue.any { it.id == track.id }) queue else listOf(track) + queue
    mainScope.launch {
      if (isReleased) return@launch
      loadAndPlayTrackOnMain(track, normalizedQueue)
    }
  }

  private fun loadAndPlayTrackOnMain(track: OstTrack, queue: List<OstTrack>) {
    val player = getOrCreatePlayer()
    val shouldStartImmediately = !ceremonyActive && !backgroundActive
    if (ceremonyActive) resumeAfterCeremony = true
    if (backgroundActive) resumeAfterBackground = true

    _playbackState.update {
      it.copy(
        currentTrack = track,
        queue = queue,
        isPlaying = false,
        isBuffering = true,
        positionMs = 0L,
        durationMs = track.durationMs.coerceAtLeast(0L),
        pausedByCeremony = ceremonyActive,
        errorMessage = null
      )
    }

    try {
      val mediaItem = MediaItem.fromUri(Uri.parse(track.streamUrl))
      player.setMediaItem(mediaItem)
      player.prepare()
      player.playWhenReady = shouldStartImmediately
      if (shouldStartImmediately) {
        player.play()
      }
    } catch (e: Exception) {
      Log.w(TAG, "Failed preparing MediaItem for ${track.title}", e)
      _playbackState.update {
        it.copy(
          isPlaying = false,
          isBuffering = false,
          errorMessage = e.localizedMessage ?: "Unable to open audio source"
        )
      }
    }
  }

  fun togglePlayPause() {
    if (isReleased) return
    mainScope.launch {
      if (isReleased) return@launch
      val state = _playbackState.value
      val current = state.currentTrack ?: return@launch
      val player = getOrCreatePlayer()

      if (ceremonyActive) {
        resumeAfterCeremony = !resumeAfterCeremony
        _playbackState.update { it.copy(pausedByCeremony = true, isPlaying = false) }
        return@launch
      }

      if (player.playbackState == Player.STATE_IDLE && state.errorMessage != null) {
        loadAndPlayTrackOnMain(current, state.queue)
        return@launch
      }

      if (player.playbackState == Player.STATE_ENDED) {
        player.seekTo(0L)
        player.playWhenReady = true
        player.play()
        return@launch
      }

      if (player.isPlaying || player.playWhenReady) {
        resumeAfterCeremony = false
        resumeAfterBackground = false
        player.playWhenReady = false
        player.pause()
        _playbackState.update { it.copy(isPlaying = false) }
      } else {
        player.playWhenReady = true
        player.play()
      }
    }
  }

  fun skipNext() {
    if (isReleased) return
    mainScope.launch {
      if (isReleased) return@launch
      val state = _playbackState.value
      val queue = state.queue
      val current = state.currentTrack ?: return@launch
      if (queue.isEmpty()) return@launch

      val nextTrack = pickNextTrack(queue, current, state.shuffleEnabled)
      loadAndPlayTrackOnMain(nextTrack, queue)
    }
  }

  fun skipPrevious() {
    if (isReleased) return
    mainScope.launch {
      if (isReleased) return@launch
      val state = _playbackState.value
      val queue = state.queue
      val current = state.currentTrack ?: return@launch
      val player = exoPlayer
      val currentPos = player?.currentPosition ?: state.positionMs
      if (currentPos > 3000L && player != null) {
        player.seekTo(0L)
        _playbackState.update { it.copy(positionMs = 0L) }
        return@launch
      }
      if (queue.isEmpty()) return@launch
      val currentIdx = queue.indexOfFirst { it.id == current.id }
      val prevIdx = if (currentIdx <= 0) queue.lastIndex else currentIdx - 1
      loadAndPlayTrackOnMain(queue[prevIdx], queue)
    }
  }

  fun seekTo(positionMs: Long) {
    if (isReleased) return
    mainScope.launch {
      if (isReleased) return@launch
      val player = exoPlayer ?: return@launch
      val maxDur = player.duration.takeIf { it > 0L && it != C.TIME_UNSET }
        ?: _playbackState.value.durationMs
        ?: 0L
      val clamped = if (maxDur > 0L) positionMs.coerceIn(0L, maxDur) else positionMs.coerceAtLeast(0L)
      player.seekTo(clamped)
      _playbackState.update { it.copy(positionMs = clamped) }
    }
  }

  fun toggleShuffle() {
    _playbackState.update { it.copy(shuffleEnabled = !it.shuffleEnabled) }
  }

  fun cycleRepeatMode() {
    _playbackState.update { it.copy(repeatMode = it.repeatMode.next()) }
  }

  fun stopPlayback() {
    if (isReleased) return
    mainScope.launch {
      stopPositionTicker()
      resumeAfterCeremony = false
      resumeAfterBackground = false
      exoPlayer?.let { player ->
        try {
          player.playWhenReady = false
          player.stop()
          player.clearMediaItems()
        } catch (_: Exception) {
        }
      }
      _playbackState.update { state ->
        MusicPlaybackUiState(
          shuffleEnabled = state.shuffleEnabled,
          repeatMode = state.repeatMode
        )
      }
    }
  }

  fun setCeremonyPaused(paused: Boolean) {
    if (isReleased) return
    mainScope.launch {
      if (isReleased || ceremonyActive == paused) return@launch
      ceremonyActive = paused
      val player = exoPlayer
      if (paused) {
        val wasPlaying = player != null && (player.isPlaying || player.playWhenReady)
        resumeAfterCeremony = wasPlaying || resumeAfterBackground
        if (wasPlaying) {
          player?.playWhenReady = false
          player?.pause()
        }
        _playbackState.update {
          it.copy(
            pausedByCeremony = wasPlaying || it.currentTrack != null && resumeAfterCeremony,
            isPlaying = false
          )
        }
      } else {
        _playbackState.update { it.copy(pausedByCeremony = false) }
        if (resumeAfterCeremony && !backgroundActive && _playbackState.value.currentTrack != null) {
          resumeAfterCeremony = false
          player?.let {
            it.playWhenReady = true
            it.play()
          }
        } else {
          resumeAfterCeremony = false
        }
      }
    }
  }

  fun setAppForeground(foreground: Boolean) {
    if (isReleased) return
    mainScope.launch {
      if (isReleased) return@launch
      backgroundActive = !foreground
      val player = exoPlayer
      if (!foreground) {
        val wasPlaying = player != null && (player.isPlaying || player.playWhenReady)
        if (wasPlaying) {
          resumeAfterBackground = true
          player?.playWhenReady = false
          player?.pause()
          _playbackState.update { it.copy(isPlaying = false) }
        }
      } else {
        if (resumeAfterBackground && !ceremonyActive && _playbackState.value.currentTrack != null) {
          resumeAfterBackground = false
          player?.let {
            it.playWhenReady = true
            it.play()
          }
        } else if (!ceremonyActive) {
          resumeAfterBackground = false
        }
      }
    }
  }

  private fun handleTrackEnded() {
    val state = _playbackState.value
    val current = state.currentTrack ?: return
    val queue = state.queue
    val player = exoPlayer ?: return

    when (state.repeatMode) {
      OstRepeatMode.ONE -> {
        player.seekTo(0L)
        val canPlay = !ceremonyActive && !backgroundActive
        player.playWhenReady = canPlay
        if (canPlay) player.play()
      }
      OstRepeatMode.ALL -> {
        if (queue.isEmpty()) return
        val nextTrack = pickNextTrack(queue, current, state.shuffleEnabled)
        loadAndPlayTrackOnMain(nextTrack, queue)
      }
      OstRepeatMode.OFF -> {
        if (queue.isEmpty()) {
          stopPositionTicker()
          player.seekTo(0L)
          player.playWhenReady = false
          _playbackState.update { it.copy(isPlaying = false, positionMs = 0L) }
          return
        }
        val currentIdx = queue.indexOfFirst { it.id == current.id }
        if (state.shuffleEnabled) {
          if (queue.size > 1) {
            val nextTrack = pickNextTrack(queue, current, shuffle = true)
            loadAndPlayTrackOnMain(nextTrack, queue)
          } else {
            stopPositionTicker()
            player.seekTo(0L)
            player.playWhenReady = false
            _playbackState.update { it.copy(isPlaying = false, positionMs = 0L) }
          }
        } else if (currentIdx in 0 until queue.lastIndex) {
          loadAndPlayTrackOnMain(queue[currentIdx + 1], queue)
        } else {
          stopPositionTicker()
          player.seekTo(0L)
          player.playWhenReady = false
          _playbackState.update { it.copy(isPlaying = false, positionMs = 0L) }
        }
      }
    }
  }

  private fun pickNextTrack(queue: List<OstTrack>, current: OstTrack, shuffle: Boolean): OstTrack {
    if (queue.size == 1) return queue.first()
    if (shuffle) {
      val candidates = queue.filter { it.id != current.id }
      if (candidates.isNotEmpty()) {
        return candidates[Random.nextInt(candidates.size)]
      }
    }
    val idx = queue.indexOfFirst { it.id == current.id }
    val nextIdx = if (idx < 0 || idx >= queue.lastIndex) 0 else idx + 1
    return queue[nextIdx]
  }

  private fun startPositionTicker() {
    if (tickerJob?.isActive == true) return
    tickerJob = mainScope.launch {
      while (isActive && !isReleased) {
        val player = exoPlayer
        if (player != null && player.isPlaying) {
          val dur = player.duration.takeIf { it > 0L && it != C.TIME_UNSET }
            ?: _playbackState.value.durationMs
          _playbackState.update {
            it.copy(
              positionMs = player.currentPosition.coerceAtLeast(0L),
              durationMs = dur
            )
          }
        }
        delay(350L)
      }
    }
  }

  private fun stopPositionTicker() {
    tickerJob?.cancel()
    tickerJob = null
  }

  fun release() {
    if (isReleased) return
    isReleased = true
    stopPositionTicker()
    try {
      exoPlayer?.removeListener(playerListener)
      exoPlayer?.release()
    } catch (_: Exception) {
    } finally {
      exoPlayer = null
    }
    mainScope.cancel()
  }

  private companion object {
    const val TAG = "PersonaMusicPlayer"
  }
}
