package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.MediaPlayer
import android.net.Uri
import android.util.Log
import com.example.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

class PersonaSoundEngine(context: Context) {
  private val appContext = context.applicationContext
  private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
  private val customAudioFile = File(appContext.filesDir, "contract_bond_audio")
  private val lock = Any()

  @Volatile private var preparedPlayer: MediaPlayer? = null
  @Volatile private var isPrepared: Boolean = false

  init {
    preloadContractPlayer()
  }

  fun hasCustomContractAudio(): Boolean = customAudioFile.exists() && customAudioFile.length() > 0L

  fun saveCustomContractAudio(uri: Uri): Boolean {
    return try {
      appContext.contentResolver.openInputStream(uri)?.use { input ->
        customAudioFile.outputStream().use { output ->
          input.copyTo(output)
        }
      }
      val saved = hasCustomContractAudio()
      if (saved) {
        preloadContractPlayer()
      }
      saved
    } catch (e: Exception) {
      Log.e("PersonaSoundEngine", "Failed saving custom audio", e)
      false
    }
  }

  fun clearCustomContractAudio() {
    if (customAudioFile.exists()) {
      customAudioFile.delete()
    }
    preloadContractPlayer()
  }

  fun playContractAwakening() {
    synchronized(lock) {
      val player = preparedPlayer
      if (player != null && isPrepared) {
        try {
          if (player.isPlaying) {
            player.pause()
          }
          player.seekTo(0)
          player.start()
          return
        } catch (e: Exception) {
          Log.w("PersonaSoundEngine", "Preloaded playback failed, recreating", e)
        }
      }
    }
    // Fallback: create, prepare, and play immediately on IO thread, then preload next
    scope.launch {
      try {
        releasePlayerLocked()
        val mp = buildMediaPlayer()
        mp.prepare()
        synchronized(lock) {
          preparedPlayer = mp
          isPrepared = true
          mp.start()
        }
      } catch (e: Exception) {
        Log.w("PersonaSoundEngine", "Bundled audio playback failed, using synth chord", e)
        playVelvetRoomChord()
      }
    }
  }

  fun stopContractAudio() {
    synchronized(lock) {
      val player = preparedPlayer ?: return
      try {
        if (player.isPlaying) {
          player.pause()
        }
        if (isPrepared) {
          player.seekTo(0)
        }
      } catch (_: Exception) {
      }
    }
  }

  private fun preloadContractPlayer() {
    scope.launch {
      try {
        releasePlayerLocked()
        val mp = buildMediaPlayer()
        mp.setOnPreparedListener { readyPlayer ->
          synchronized(lock) {
            if (preparedPlayer === readyPlayer) {
              isPrepared = true
            }
          }
        }
        mp.setOnCompletionListener { completed ->
          synchronized(lock) {
            if (preparedPlayer === completed && isPrepared) {
              try {
                completed.seekTo(0)
              } catch (_: Exception) {
              }
            }
          }
        }
        synchronized(lock) {
          preparedPlayer = mp
          isPrepared = false
        }
        mp.prepareAsync()
      } catch (e: Exception) {
        Log.w("PersonaSoundEngine", "Failed preloading contract audio", e)
      }
    }
  }

  private fun buildMediaPlayer(): MediaPlayer {
    val attrs = AudioAttributes.Builder()
      .setUsage(AudioAttributes.USAGE_MEDIA)
      .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
      .build()

    return if (hasCustomContractAudio()) {
      MediaPlayer().apply {
        setAudioAttributes(attrs)
        setDataSource(customAudioFile.absolutePath)
      }
    } else {
      MediaPlayer().apply {
        setAudioAttributes(attrs)
        appContext.resources.openRawResourceFd(R.raw.bond).use { afd ->
          setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
        }
      }
    }
  }

  private fun releasePlayerLocked() {
    synchronized(lock) {
      isPrepared = false
      try {
        preparedPlayer?.let { mp ->
          if (mp.isPlaying) mp.stop()
          mp.release()
        }
      } catch (_: Exception) {
      } finally {
        preparedPlayer = null
      }
    }
  }

  fun playStatUpChime() {
    scope.launch {
      playTonePcm(587.33, 220, 0.24f)
      delay(70)
      playTonePcm(880.0, 280, 0.22f)
    }
  }

  fun playSlashTransition() {
    scope.launch {
      playSweepPcm(startFreq = 640.0, endFreq = 210.0, durationMs = 260, volume = 0.22f)
    }
  }

  fun playRankUpFanfare() {
    scope.launch {
      val notes = listOf(392.0, 493.88, 587.33, 783.99)
      for ((idx, freq) in notes.withIndex()) {
        playTonePcm(freq, if (idx == notes.lastIndex) 550 else 160, 0.22f)
        delay(85)
      }
    }
  }

  private fun playVelvetRoomChord() {
    scope.launch {
      val chord = listOf(220.0, 261.63, 329.63, 440.0, 523.25)
      chord.forEach { freq ->
        launch { playTonePcm(freq, 1800, 0.14f) }
        delay(115)
      }
    }
  }

  private fun playTonePcm(freqHz: Double, durationMs: Int, volume: Float) {
    val sampleRate = 22050
    val numSamples = (sampleRate * durationMs) / 1000
    if (numSamples <= 0) return
    val pcm = ShortArray(numSamples)
    for (i in 0 until numSamples) {
      val t = i.toDouble() / sampleRate
      val attack = (i / (sampleRate * 0.015)).coerceAtMost(1.0)
      val decay = exp(-3.5 * i.toDouble() / numSamples)
      val sample = sin(2.0 * PI * freqHz * t) * attack * decay * volume
      pcm[i] = (sample * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
    }
    writePcmTrack(sampleRate, pcm, durationMs)
  }

  private fun playSweepPcm(startFreq: Double, endFreq: Double, durationMs: Int, volume: Float) {
    val sampleRate = 22050
    val numSamples = (sampleRate * durationMs) / 1000
    if (numSamples <= 0) return
    val pcm = ShortArray(numSamples)
    var phase = 0.0
    for (i in 0 until numSamples) {
      val progress = i.toDouble() / numSamples
      val freq = startFreq + (endFreq - startFreq) * progress
      phase += 2.0 * PI * freq / sampleRate
      val env = sin(PI * progress)
      val sample = sin(phase) * env * volume
      pcm[i] = (sample * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
    }
    writePcmTrack(sampleRate, pcm, durationMs)
  }

  private fun writePcmTrack(sampleRate: Int, pcm: ShortArray, durationMs: Int) {
    var track: AudioTrack? = null
    try {
      val bufferSize = pcm.size * 2
      track = AudioTrack.Builder()
        .setAudioAttributes(
          AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        )
        .setAudioFormat(
          AudioFormat.Builder()
            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
            .setSampleRate(sampleRate)
            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
            .build()
        )
        .setBufferSizeInBytes(bufferSize)
        .setTransferMode(AudioTrack.MODE_STATIC)
        .build()

      track.write(pcm, 0, pcm.size)
      track.play()
      Thread.sleep(durationMs.toLong() + 40L)
    } catch (e: Exception) {
      Log.w("PersonaSoundEngine", "AudioTrack playback skipped: ${e.message}")
    } finally {
      try {
        track?.stop()
        track?.release()
      } catch (_: Exception) {
      }
    }
  }
}
