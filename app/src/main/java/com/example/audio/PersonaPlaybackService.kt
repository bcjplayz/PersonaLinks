package com.example.audio

import android.app.PendingIntent
import android.content.Intent
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.ForwardingPlayer
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import com.example.MainActivity
import com.example.data.KhinsiderClient

object PersonaPlaybackBridge {
  @Volatile
  var backgroundAudioEnabled: Boolean = true

  @Volatile
  var onRemoteSkipNext: (() -> Unit)? = null

  @Volatile
  var onRemoteSkipPrevious: (() -> Unit)? = null
}

@OptIn(UnstableApi::class)
class PersonaPlaybackService : MediaSessionService() {
  private var mediaSession: MediaSession? = null
  private var exoPlayer: ExoPlayer? = null

  override fun onCreate() {
    super.onCreate()

    val httpDataSourceFactory = DefaultHttpDataSource.Factory()
      .setUserAgent(KhinsiderClient.BROWSER_USER_AGENT)
      .setAllowCrossProtocolRedirects(true)
      .setConnectTimeoutMs(15_000)
      .setReadTimeoutMs(25_000)
      .setDefaultRequestProperties(
        mapOf("Referer" to "${KhinsiderClient.BASE_URL}/")
      )

    val dataSourceFactory = DefaultDataSource.Factory(this, httpDataSourceFactory)
    val attrs = AudioAttributes.Builder()
      .setUsage(C.USAGE_MEDIA)
      .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
      .build()

    val basePlayer = ExoPlayer.Builder(this)
      .setMediaSourceFactory(DefaultMediaSourceFactory(dataSourceFactory))
      .setAudioAttributes(attrs, true)
      .setHandleAudioBecomingNoisy(true)
      .setWakeMode(C.WAKE_MODE_NETWORK)
      .build()
    exoPlayer = basePlayer

    val sessionPlayer = object : ForwardingPlayer(basePlayer) {
      override fun getAvailableCommands(): Player.Commands {
        return super.getAvailableCommands().buildUpon()
          .add(Player.COMMAND_SEEK_TO_NEXT)
          .add(Player.COMMAND_SEEK_TO_NEXT_MEDIA_ITEM)
          .add(Player.COMMAND_SEEK_TO_PREVIOUS)
          .add(Player.COMMAND_SEEK_TO_PREVIOUS_MEDIA_ITEM)
          .build()
      }

      override fun isCommandAvailable(command: Int): Boolean {
        return when (command) {
          Player.COMMAND_SEEK_TO_NEXT,
          Player.COMMAND_SEEK_TO_NEXT_MEDIA_ITEM -> PersonaPlaybackBridge.onRemoteSkipNext != null || super.isCommandAvailable(command)
          Player.COMMAND_SEEK_TO_PREVIOUS,
          Player.COMMAND_SEEK_TO_PREVIOUS_MEDIA_ITEM -> PersonaPlaybackBridge.onRemoteSkipPrevious != null || super.isCommandAvailable(command)
          else -> super.isCommandAvailable(command)
        }
      }

      override fun seekToNext() {
        val handler = PersonaPlaybackBridge.onRemoteSkipNext
        if (handler != null) handler.invoke() else super.seekToNext()
      }

      override fun seekToNextMediaItem() {
        val handler = PersonaPlaybackBridge.onRemoteSkipNext
        if (handler != null) handler.invoke() else super.seekToNextMediaItem()
      }

      override fun seekToPrevious() {
        val handler = PersonaPlaybackBridge.onRemoteSkipPrevious
        if (handler != null) handler.invoke() else super.seekToPrevious()
      }

      override fun seekToPreviousMediaItem() {
        val handler = PersonaPlaybackBridge.onRemoteSkipPrevious
        if (handler != null) handler.invoke() else super.seekToPreviousMediaItem()
      }
    }

    val launchIntent = Intent(this, MainActivity::class.java).apply {
      flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
    }
    val sessionActivityPendingIntent = PendingIntent.getActivity(
      this,
      0,
      launchIntent,
      PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
    )

    mediaSession = MediaSession.Builder(this, sessionPlayer)
      .setSessionActivity(sessionActivityPendingIntent)
      .build()
  }

  override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? = mediaSession

  override fun onTaskRemoved(rootIntent: Intent?) {
    val player = mediaSession?.player
    val active = player != null && (player.playWhenReady || player.isPlaying)
    if (!active || !PersonaPlaybackBridge.backgroundAudioEnabled) {
      pauseAllPlayersAndStopSelf()
    }
  }

  override fun onDestroy() {
    mediaSession?.run {
      exoPlayer?.release()
      exoPlayer = null
      release()
      mediaSession = null
    }
    super.onDestroy()
  }
}
