package com.example.audio

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import com.example.data.KhinsiderClient
import com.example.model.MusicPlaybackUiState
import com.example.model.OstRepeatMode
import com.example.model.OstSourceType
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

@OptIn(UnstableApi::class)
class PersonaMusicPlayer(
  context: Context,
  private val trackStreamResolver: (suspend (track: OstTrack, forceRefresh: Boolean) -> Result<OstTrack>)? = null
) {
  var onTrackResolvedListener: ((OstTrack) -> Unit)? = null
  private val appContext = context.applicationContext
  private val mainScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

  private val _playbackState = MutableStateFlow(MusicPlaybackUiState())
  val playbackState: StateFlow<MusicPlaybackUiState> = _playbackState.asStateFlow()

  private var exoPlayer: ExoPlayer? = null
  private var tickerJob: Job? = null
  private var resolveJob: Job? = null
  private var prefetchJob: Job? = null
  private var isReleased = false

  private var ceremonyActive = false
  private var resumeAfterCeremony = false
  private var backgroundActive = false
  private var resumeAfterBackground = false
  private var retriedFreshResolveForTrackId: String? = null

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
        scheduleNextTrackPrefetch()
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
              resolvingTrackId = null,
              durationMs = resolvedDuration,
              positionMs = player.currentPosition.coerceAtLeast(0L),
              errorMessage = null
            )
          }
          scheduleNextTrackPrefetch()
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
      val current = _playbackState.value.currentTrack
      val queue = _playbackState.value.queue
      if (current != null &&
        current.sourceType == OstSourceType.KHINSIDER &&
        !current.trackPageUrl.isNullOrBlank() &&
        retriedFreshResolveForTrackId != current.id &&
        trackStreamResolver != null
      ) {
        retriedFreshResolveForTrackId = current.id
        Log.w(TAG, "Playback error on KHInsider URL, retrying fresh resolve for ${current.title}")
        loadAndPlayTrackOnMain(current.copy(streamUrl = ""), queue, forceRefresh = true)
        return
      }

      Log.w(TAG, "ExoPlayer playback error: ${error.errorCodeName}", error)
      stopPositionTicker()
      _playbackState.update {
        it.copy(
          isPlaying = false,
          isBuffering = false,
          resolvingTrackId = null,
          errorMessage = error.localizedMessage ?: "Unable to stream this track right now."
        )
      }
    }
  }

  private fun getOrCreatePlayer(): ExoPlayer {
    val existing = exoPlayer
    if (existing != null) return existing

    val httpDataSourceFactory = DefaultHttpDataSource.Factory()
      .setUserAgent(KhinsiderClient.BROWSER_USER_AGENT)
      .setAllowCrossProtocolRedirects(true)
      .setConnectTimeoutMs(15_000)
      .setReadTimeoutMs(20_000)
      .setDefaultRequestProperties(
        mapOf("Referer" to "${KhinsiderClient.BASE_URL}/")
      )

    val dataSourceFactory = DefaultDataSource.Factory(appContext, httpDataSourceFactory)

    val attrs = AudioAttributes.Builder()
      .setUsage(C.USAGE_MEDIA)
      .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
      .build()

    return ExoPlayer.Builder(appContext)
      .setMediaSourceFactory(DefaultMediaSourceFactory(dataSourceFactory))
      .setAudioAttributes(attrs, true)
      .build()
      .apply {
        addListener(playerListener)
        exoPlayer = this
      }
  }

  fun playTrack(track: OstTrack, queue: List<OstTrack>) {
    if (isReleased) return
    retriedFreshResolveForTrackId = null
    val normalizedQueue = if (queue.any { it.id == track.id }) queue else listOf(track) + queue
    mainScope.launch {
      if (isReleased) return@launch
      loadAndPlayTrackOnMain(track, normalizedQueue, forceRefresh = false)
    }
  }

  private fun loadAndPlayTrackOnMain(
    track: OstTrack,
    queue: List<OstTrack>,
    forceRefresh: Boolean
  ) {
    resolveJob?.cancel()
    val player = getOrCreatePlayer()
    val shouldStartImmediately = !ceremonyActive && !backgroundActive
    if (ceremonyActive) resumeAfterCeremony = true
    if (backgroundActive) resumeAfterBackground = true

    val needsResolve = (forceRefresh || track.streamUrl.isBlank()) &&
      track.sourceType == OstSourceType.KHINSIDER &&
      !track.trackPageUrl.isNullOrBlank() &&
      trackStreamResolver != null

    _playbackState.update {
      it.copy(
        currentTrack = track,
        queue = queue,
        isPlaying = false,
        isBuffering = true,
        resolvingTrackId = if (needsResolve) track.id else null,
        positionMs = 0L,
        durationMs = track.durationMs.coerceAtLeast(0L),
        pausedByCeremony = ceremonyActive,
        errorMessage = null
      )
    }

    if (needsResolve) {
      resolveJob = mainScope.launch {
        val resolvedResult = trackStreamResolver!!.invoke(track, forceRefresh)
        if (isReleased) return@launch
        val activeTrack = _playbackState.value.currentTrack ?: return@launch
        if (activeTrack.id != track.id) return@launch

        resolvedResult
          .onSuccess { resolvedTrack ->
            onTrackResolvedListener?.invoke(resolvedTrack)
            val updatedQueue = _playbackState.value.queue.map { q ->
              if (q.id == resolvedTrack.id) resolvedTrack else q
            }
            _playbackState.update {
              it.copy(
                currentTrack = resolvedTrack,
                queue = updatedQueue,
                resolvingTrackId = null
              )
            }
            startMediaItemOnPlayer(player, resolvedTrack, !ceremonyActive && !backgroundActive)
          }
          .onFailure { err ->
            _playbackState.update {
              it.copy(
                isPlaying = false,
                isBuffering = false,
                resolvingTrackId = null,
                errorMessage = err.localizedMessage ?: "Unable to resolve KHInsider MP3 stream."
              )
            }
          }
      }
      return
    }

    startMediaItemOnPlayer(player, track, shouldStartImmediately)
  }

  private fun startMediaItemOnPlayer(
    player: ExoPlayer,
    track: OstTrack,
    shouldStartImmediately: Boolean
  ) {
    if (track.streamUrl.isBlank()) {
      _playbackState.update {
        it.copy(
          isPlaying = false,
          isBuffering = false,
          resolvingTrackId = null,
          errorMessage = "Audio stream URL unavailable for ${track.title}"
        )
      }
      return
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
          resolvingTrackId = null,
          errorMessage = e.localizedMessage ?: "Unable to open audio source"
        )
      }
    }
  }

  private fun scheduleNextTrackPrefetch() {
    val resolver = trackStreamResolver ?: return
    val state = _playbackState.value
    val current = state.currentTrack ?: return
    val queue = state.queue
    if (queue.size <= 1 || state.shuffleEnabled) return
    val idx = queue.indexOfFirst { it.id == current.id }
    val nextIdx = if (idx < 0 || idx >= queue.lastIndex) 0 else idx + 1
    val nextTrack = queue[nextIdx]
    if (!nextTrack.requiresLazyResolution) return

    prefetchJob?.cancel()
    prefetchJob = mainScope.launch {
      delay(1200L)
      if (isReleased) return@launch
      resolver.invoke(nextTrack, false).onSuccess { resolvedNext ->
        onTrackResolvedListener?.invoke(resolvedNext)
        _playbackState.update { st ->
          st.copy(
            queue = st.queue.map { q -> if (q.id == resolvedNext.id) resolvedNext else q }
          )
        }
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

      if (player.playbackState == Player.STATE_IDLE && (state.errorMessage != null || current.streamUrl.isBlank())) {
        loadAndPlayTrackOnMain(current, state.queue, forceRefresh = current.sourceType == OstSourceType.KHINSIDER)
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

      retriedFreshResolveForTrackId = null
      val nextTrack = pickNextTrack(queue, current, state.shuffleEnabled)
      loadAndPlayTrackOnMain(nextTrack, queue, forceRefresh = false)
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
      retriedFreshResolveForTrackId = null
      val currentIdx = queue.indexOfFirst { it.id == current.id }
      val prevIdx = if (currentIdx <= 0) queue.lastIndex else currentIdx - 1
      loadAndPlayTrackOnMain(queue[prevIdx], queue, forceRefresh = false)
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
      resolveJob?.cancel()
      prefetchJob?.cancel()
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
            pausedByCeremony = wasPlaying || (it.currentTrack != null && resumeAfterCeremony),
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
        loadAndPlayTrackOnMain(nextTrack, queue, forceRefresh = false)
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
            loadAndPlayTrackOnMain(nextTrack, queue, forceRefresh = false)
          } else {
            stopPositionTicker()
            player.seekTo(0L)
            player.playWhenReady = false
            _playbackState.update { it.copy(isPlaying = false, positionMs = 0L) }
          }
        } else if (currentIdx in 0 until queue.lastIndex) {
          loadAndPlayTrackOnMain(queue[currentIdx + 1], queue, forceRefresh = false)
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
    resolveJob?.cancel()
    prefetchJob?.cancel()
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
