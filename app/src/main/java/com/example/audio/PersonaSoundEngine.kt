package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool
import android.net.Uri
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.File
import java.util.concurrent.ConcurrentHashMap

enum class SfxId(val assetPath: String, val volume: Float = 0.85f) {
  PRESS("sfx/press.mp3", 0.78f),
  BACK("sfx/back1.mp3", 0.78f),
  HOME("sfx/home.mp3", 0.78f),
  SWITCH("sfx/switch.mp3", 0.75f),
  MENU_OPEN("sfx/menuopen2.mp3", 0.80f),
  MENU_CLOSE("sfx/menuclose.mp3", 0.78f),
  CARD("sfx/card.mp3", 0.88f),
  STAR("sfx/star.mp3", 0.85f),
  RK("sfx/rk.mp3", 0.85f),
  STREAK("sfx/streak.mp3", 0.88f),
  RANK_1("sfx/rank1.mp3", 0.92f),
  RANK_BETTER("sfx/rankbetter.mp3", 0.92f),
  RANK_BIG("sfx/rankbig.mp3", 0.96f)
}

enum class BgmMode(val assetPath: String, val defaultVolume: Float) {
  RANK_UP_NORMAL("sfx/bgm.mp3", 0.60f),
  RANK_UP_MAX("sfx/maxbgm.mp3", 0.64f),
  CEREMONY_NEW("sfx/bgm.mp3", 0.36f),
  CEREMONY_MAX("sfx/maxbgm.mp3", 0.38f)
}

class PersonaSoundEngine(context: Context) {
  private val appContext = context.applicationContext
  private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
  private val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
  private val customAudioFile = File(appContext.filesDir, "contract_bond_audio")

  private val voiceLock = Any()
  private val bgmLock = Any()

  private val soundPool: SoundPool
  private val soundIds = ConcurrentHashMap<SfxId, Int>()
  private val loadedSampleIds = ConcurrentHashMap.newKeySet<Int>()

  @Volatile private var voicePlayer: MediaPlayer? = null
  @Volatile private var voicePrepared: Boolean = false
  @Volatile private var currentVoiceAsset: String? = null

  @Volatile private var bgmPlayer: MediaPlayer? = null
  @Volatile private var currentBgmMode: BgmMode? = null
  @Volatile private var isRankUpActive: Boolean = false
  @Volatile private var isCeremonyActive: Boolean = false
  @Volatile private var isAppInForeground: Boolean = true
  @Volatile private var isReleased: Boolean = false

  @Volatile var sfxEnabled: Boolean = prefs.getBoolean(KEY_SFX_ENABLED, true)
    private set
  @Volatile var bgmEnabled: Boolean = prefs.getBoolean(KEY_BGM_ENABLED, true)
    private set
  @Volatile var romanceRouteEnabled: Boolean = prefs.getBoolean(KEY_ROMANCE_ROUTE, false)
    private set
  @Volatile private var customAudioActive: Boolean = prefs.getBoolean(KEY_CUSTOM_AUDIO_ACTIVE, false)

  private var rankUpJob: Job? = null
  private var reverseJob: Job? = null
  private var statUpJob: Job? = null
  private var voiceJob: Job? = null
  private var bgmJob: Job? = null

  init {
    val sfxAttrs = AudioAttributes.Builder()
      .setUsage(AudioAttributes.USAGE_GAME)
      .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
      .build()

    soundPool = SoundPool.Builder()
      .setMaxStreams(8)
      .setAudioAttributes(sfxAttrs)
      .build()
      .apply {
        setOnLoadCompleteListener { _, sampleId, status ->
          if (status == 0) {
            loadedSampleIds.add(sampleId)
          }
        }
      }

    preloadAllSfx()
    preloadDefaultVoice()
  }

  private fun preloadAllSfx() {
    scope.launch {
      SfxId.entries.forEach { sfx ->
        try {
          appContext.assets.openFd(sfx.assetPath).use { afd ->
            val id = soundPool.load(afd, 1)
            soundIds[sfx] = id
          }
        } catch (e: Exception) {
          Log.w(TAG, "Failed preloading SFX ${sfx.assetPath}: ${e.message}")
        }
      }
    }
  }

  private fun preloadDefaultVoice() {
    if (isReleased) return
    scope.launch {
      if (isReleased) return@launch
      try {
        val defaultSource = if (hasCustomContractAudio()) null else "sfx/new_0.mp3"
        val mp = buildVoicePlayer(defaultSource).apply {
          setOnErrorListener { failedMp, _, _ ->
            synchronized(voiceLock) {
              if (voicePlayer === failedMp) {
                releaseVoiceLocked()
              } else {
                safeReleasePlayer(failedMp)
              }
            }
            true
          }
          setOnPreparedListener { ready ->
            synchronized(voiceLock) {
              if (!isReleased && voicePlayer === ready) {
                voicePrepared = true
              }
            }
          }
        }
        synchronized(voiceLock) {
          if (isReleased) {
            safeReleasePlayer(mp)
            return@launch
          }
          releaseVoiceLocked()
          voicePlayer = mp
          currentVoiceAsset = defaultSource ?: CUSTOM_SENTINEL
          voicePrepared = false
          mp.prepareAsync()
        }
      } catch (e: Exception) {
        Log.w(TAG, "Failed preloading default voice", e)
      }
    }
  }

  fun setSfxEnabled(enabled: Boolean) {
    sfxEnabled = enabled
    prefs.edit().putBoolean(KEY_SFX_ENABLED, enabled).apply()
    if (!enabled) {
      rankUpJob?.cancel()
      reverseJob?.cancel()
      statUpJob?.cancel()
    }
  }

  fun setBgmEnabled(enabled: Boolean) {
    bgmEnabled = enabled
    prefs.edit().putBoolean(KEY_BGM_ENABLED, enabled).apply()
    if (!enabled) {
      stopBgmImmediately()
    }
  }

  fun setRomanceRouteEnabled(enabled: Boolean) {
    romanceRouteEnabled = enabled
    prefs.edit().putBoolean(KEY_ROMANCE_ROUTE, enabled).apply()
  }

  fun setAppForeground(foreground: Boolean) {
    isAppInForeground = foreground
    if (!foreground) {
      pauseBgmLocked()
      pauseVoiceLocked()
    } else if (isCeremonyActive || isRankUpActive) {
      synchronized(bgmLock) {
        try {
          if (bgmEnabled) {
            bgmPlayer?.let { if (!it.isPlaying) it.start() }
          }
        } catch (_: Exception) {
        }
      }
    } else {
      stopBgmImmediately()
    }
  }

  fun hasCustomContractAudio(): Boolean =
    customAudioActive && customAudioFile.exists() && customAudioFile.length() > 0L

  fun saveCustomContractAudio(uri: Uri): Boolean {
    return try {
      appContext.contentResolver.openInputStream(uri)?.use { input ->
        customAudioFile.outputStream().use { output ->
          input.copyTo(output)
        }
      }
      val saved = customAudioFile.exists() && customAudioFile.length() > 0L
      customAudioActive = saved
      prefs.edit().putBoolean(KEY_CUSTOM_AUDIO_ACTIVE, saved).apply()
      if (saved) {
        preloadDefaultVoice()
      }
      saved
    } catch (e: Exception) {
      Log.e(TAG, "Failed saving custom audio", e)
      false
    }
  }

  fun clearCustomContractAudio() {
    customAudioActive = false
    prefs.edit().putBoolean(KEY_CUSTOM_AUDIO_ACTIVE, false).apply()
    if (customAudioFile.exists()) {
      customAudioFile.delete()
    }
    preloadDefaultVoice()
  }

  fun playSfx(sfx: SfxId, volumeScale: Float = 1f) {
    if (!sfxEnabled || isReleased) return
    val id = soundIds[sfx] ?: return
    if (!loadedSampleIds.contains(id)) return
    val vol = (sfx.volume * volumeScale).coerceIn(0f, 1f)
    try {
      soundPool.play(id, vol, vol, 1, 0, 1.0f)
    } catch (_: Exception) {
    }
  }

  fun playUiPress() = playSfx(SfxId.PRESS)
  fun playUiBack() = playSfx(SfxId.BACK)
  fun playUiHome() = playSfx(SfxId.HOME)
  fun playUiSwitch() = playSfx(SfxId.SWITCH)
  fun playMenuOpen() = playSfx(SfxId.MENU_OPEN)
  fun playMenuClose() = playSfx(SfxId.MENU_CLOSE)
  fun playSlashTransition() = playSfx(SfxId.STREAK)

  fun playStatTrain(leveledUp: Boolean, isNowMax: Boolean) {
    if (!sfxEnabled) return
    playSfx(SfxId.STAR)
    if (leveledUp) {
      statUpJob?.cancel()
      statUpJob = scope.launch {
        delay(120L)
        if (isNowMax) {
          playSfx(SfxId.RANK_BIG)
        } else {
          playSfx(SfxId.RANK_BETTER)
        }
      }
    }
  }

  fun startRankUp(newRank: Int) {
    isCeremonyActive = false
    isRankUpActive = true
    if (bgmEnabled && isAppInForeground) {
      val bgmMode = if (newRank >= 10) BgmMode.RANK_UP_MAX else BgmMode.RANK_UP_NORMAL
      switchBgmTo(bgmMode, bgmMode.defaultVolume)
    }

    if (!sfxEnabled) return
    rankUpJob?.cancel()
    rankUpJob = scope.launch {
      playSfx(SfxId.CARD)
      delay(130L)
      playSfx(SfxId.RK)
      delay(150L)
      playSfx(SfxId.STAR)
      val fanfare = when {
        newRank <= 1 -> SfxId.RANK_1
        newRank >= 10 -> SfxId.RANK_BIG
        else -> SfxId.RANK_BETTER
      }
      playSfx(fanfare)
    }
  }

  fun stopRankUp(enteringMaxCeremony: Boolean = false) {
    rankUpJob?.cancel()
    isRankUpActive = false
    if (!enteringMaxCeremony) {
      stopBgmImmediately()
    }
  }

  fun startReverseBond() {
    if (!sfxEnabled) return
    reverseJob?.cancel()
    reverseJob = scope.launch {
      playSfx(SfxId.STREAK)
      delay(140L)
      playSfx(SfxId.CARD)
      delay(180L)
      playSfx(SfxId.BACK)
    }
  }

  fun stopReverseBond() {
    reverseJob?.cancel()
  }

  fun startSeverBond() {
    if (!sfxEnabled) return
    reverseJob?.cancel()
    reverseJob = scope.launch {
      playSfx(SfxId.CARD, 0.9f)
      delay(460L)
      playSfx(SfxId.STREAK, 1.0f)
      delay(90L)
      playSfx(SfxId.BACK, 0.95f)
    }
  }

  fun stopSeverBond() {
    reverseJob?.cancel()
  }

  fun playReconcileBond() {
    if (!sfxEnabled) return
    reverseJob?.cancel()
    reverseJob = scope.launch {
      playSfx(SfxId.CARD)
      delay(120L)
      playSfx(SfxId.STAR)
    }
  }

  fun playContractAwakening(
    arcana: String = "Fool",
    isMaxRank: Boolean = false,
    useRomanceVariant: Boolean = romanceRouteEnabled
  ) {
    isRankUpActive = false
    isCeremonyActive = true
    rankUpJob?.cancel()
    voiceJob?.cancel()

    val assetPath = resolveVoiceAsset(arcana, isMaxRank, useRomanceVariant)
    val targetKey = if (!isMaxRank && hasCustomContractAudio()) CUSTOM_SENTINEL else assetPath

    val targetBgm = if (isMaxRank) BgmMode.CEREMONY_MAX else BgmMode.CEREMONY_NEW
    val bgmVol = if (assetPath == null) 0.60f else targetBgm.defaultVolume
    if (bgmEnabled && isAppInForeground) {
      switchBgmTo(targetBgm, volume = bgmVol)
    }

    if (targetKey == null) {
      // Fool & Judgement have no separate Rank-10 voice clip; play Rank-10 chord over maxbgm
      synchronized(voiceLock) {
        releaseVoiceLocked()
      }
      playSfx(SfxId.RANK_BIG)
      return
    }

    synchronized(voiceLock) {
      val existing = voicePlayer
      if (existing != null && voicePrepared && currentVoiceAsset == targetKey) {
        try {
          if (existing.isPlaying) existing.pause()
          existing.seekTo(0)
          existing.setVolume(1.0f, 1.0f)
          existing.start()
          return
        } catch (e: Exception) {
          Log.w(TAG, "Reusing prepared voice failed for $targetKey", e)
        }
      }
      // Always tear down previous voice immediately so an old clip can never linger or play instead
      releaseVoiceLocked()
    }

    voiceJob = scope.launch {
      if (isReleased) return@launch
      var createdMp: MediaPlayer? = null
      try {
        val mp = buildVoicePlayer(if (targetKey == CUSTOM_SENTINEL) null else targetKey).apply {
          setOnErrorListener { failedMp, _, _ ->
            synchronized(voiceLock) {
              if (voicePlayer === failedMp) {
                releaseVoiceLocked()
              } else {
                safeReleasePlayer(failedMp)
              }
            }
            true
          }
          setOnCompletionListener {
            restoreCeremonyBgmVolume()
          }
        }
        createdMp = mp
        mp.prepare()
        mp.setVolume(1.0f, 1.0f)
        synchronized(voiceLock) {
          if (isReleased || !isActive || !isCeremonyActive) {
            safeReleasePlayer(mp)
            return@launch
          }
          releaseVoiceLocked()
          voicePlayer = mp
          currentVoiceAsset = targetKey
          voicePrepared = true
          mp.start()
        }
      } catch (e: Exception) {
        createdMp?.let { safeReleasePlayer(it) }
        Log.w(TAG, "Voice playback failed for $arcana ($targetKey)", e)
      }
    }
  }

  fun stopContractAudio() {
    voiceJob?.cancel()
    isCeremonyActive = false
    isRankUpActive = false
    synchronized(voiceLock) {
      val player = voicePlayer
      if (player != null) {
        try {
          if (player.isPlaying) player.pause()
          if (voicePrepared) player.seekTo(0)
        } catch (_: Exception) {
        }
      }
    }
    stopBgmImmediately()
  }

  private fun stopBgmImmediately() {
    bgmJob?.cancel()
    synchronized(bgmLock) {
      releaseBgmLocked()
    }
  }

  internal fun resolveVoiceAsset(
    arcana: String,
    isMaxRank: Boolean,
    useRomanceVariant: Boolean
  ): String? {
    val idx = arcanaNameToIndex(arcana)
    return if (!isMaxRank) {
      if (idx in 0..21) "sfx/new_${idx}.mp3" else "sfx/new_0.mp3"
    } else {
      when {
        idx == null -> null
        useRomanceVariant && idx in ROMANCE_MAX_INDICES -> "sfx/max_r${idx}.mp3"
        idx == 0 || idx == 20 -> null
        idx in 1..21 -> "sfx/max_${idx}.mp3"
        else -> null
      }
    }
  }

  private fun arcanaNameToIndex(raw: String): Int? {
    return when (raw.trim().lowercase()) {
      "fool" -> 0
      "magician" -> 1
      "priestess", "high priestess" -> 2
      "empress" -> 3
      "emperor" -> 4
      "hierophant" -> 5
      "lovers" -> 6
      "chariot" -> 7
      "justice" -> 8
      "hermit" -> 9
      "fortune" -> 10
      "strength" -> 11
      "hanged man", "hanged" -> 12
      "death" -> 13
      "temperance" -> 14
      "devil" -> 15
      "tower" -> 16
      "star" -> 17
      "moon" -> 18
      "sun" -> 19
      "judgement", "judgment" -> 20
      "aeon" -> 21
      else -> null
    }
  }

  private fun restoreCeremonyBgmVolume() {
    if (!isCeremonyActive || !bgmEnabled || !isAppInForeground) return
    synchronized(bgmLock) {
      try {
        bgmPlayer?.setVolume(0.58f, 0.58f)
      } catch (_: Exception) {
      }
    }
  }

  private fun switchBgmTo(mode: BgmMode, volume: Float) {
    if (isReleased) return
    bgmJob?.cancel()
    bgmJob = scope.launch {
      if (isReleased) return@launch
      synchronized(bgmLock) {
        if (isReleased || !isActive || !isAppInForeground || !bgmEnabled || (!isRankUpActive && !isCeremonyActive)) {
          releaseBgmLocked()
          return@launch
        }
        val existing = bgmPlayer
        if (existing != null && currentBgmMode?.assetPath == mode.assetPath) {
          try {
            existing.setVolume(volume, volume)
            currentBgmMode = mode
            if (!existing.isPlaying) {
              existing.start()
            }
            return@launch
          } catch (_: Exception) {
            releaseBgmLocked()
          }
        } else {
          releaseBgmLocked()
        }

        var createdMp: MediaPlayer? = null
        try {
          val mp = MediaPlayer().apply {
            setAudioAttributes(
              AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                .build()
            )
            setOnErrorListener { failedMp, _, _ ->
              synchronized(bgmLock) {
                if (bgmPlayer === failedMp) {
                  releaseBgmLocked()
                } else {
                  safeReleasePlayer(failedMp)
                }
              }
              true
            }
            appContext.assets.openFd(mode.assetPath).use { afd ->
              setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
            }
            isLooping = true
            prepare()
            setVolume(volume, volume)
            start()
          }
          createdMp = mp
          if (isReleased || !isActive || (!isRankUpActive && !isCeremonyActive)) {
            safeReleasePlayer(mp)
          } else {
            bgmPlayer = mp
            currentBgmMode = mode
          }
        } catch (e: Exception) {
          createdMp?.let { safeReleasePlayer(it) }
          Log.w(TAG, "Failed starting BGM ${mode.assetPath}: ${e.message}")
        }
      }
    }
  }

  private fun pauseBgmLocked() {
    synchronized(bgmLock) {
      try {
        bgmPlayer?.let { if (it.isPlaying) it.pause() }
      } catch (_: Exception) {
      }
    }
  }

  private fun pauseVoiceLocked() {
    synchronized(voiceLock) {
      try {
        voicePlayer?.let { if (it.isPlaying) it.pause() }
      } catch (_: Exception) {
      }
    }
  }

  private fun buildVoicePlayer(assetPath: String?): MediaPlayer {
    val attrs = AudioAttributes.Builder()
      .setUsage(AudioAttributes.USAGE_MEDIA)
      .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
      .build()

    return MediaPlayer().apply {
      setAudioAttributes(attrs)
      if (assetPath == null && hasCustomContractAudio()) {
        setDataSource(customAudioFile.absolutePath)
      } else {
        val resolved = assetPath ?: "sfx/new_0.mp3"
        appContext.assets.openFd(resolved).use { afd ->
          setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
        }
      }
    }
  }

  private fun safeReleasePlayer(mp: MediaPlayer) {
    try {
      if (mp.isPlaying) mp.stop()
    } catch (_: Exception) {
    }
    try {
      mp.release()
    } catch (_: Exception) {
    }
  }

  private fun releaseVoiceLocked() {
    voicePrepared = false
    currentVoiceAsset = null
    try {
      voicePlayer?.let { safeReleasePlayer(it) }
    } finally {
      voicePlayer = null
    }
  }

  private fun releaseBgmLocked() {
    currentBgmMode = null
    try {
      bgmPlayer?.let { safeReleasePlayer(it) }
    } finally {
      bgmPlayer = null
    }
  }

  fun releaseAll() {
    isReleased = true
    rankUpJob?.cancel()
    reverseJob?.cancel()
    statUpJob?.cancel()
    voiceJob?.cancel()
    bgmJob?.cancel()
    scope.cancel()
    isRankUpActive = false
    isCeremonyActive = false
    synchronized(voiceLock) { releaseVoiceLocked() }
    synchronized(bgmLock) { releaseBgmLocked() }
    try {
      soundPool.release()
    } catch (_: Exception) {
    }
  }

  private companion object {
    const val TAG = "PersonaSoundEngine"
    const val PREFS_NAME = "slink_audio_prefs"
    const val KEY_SFX_ENABLED = "sfx_enabled"
    const val KEY_BGM_ENABLED = "bgm_enabled"
    const val KEY_ROMANCE_ROUTE = "romance_route_enabled"
    const val KEY_CUSTOM_AUDIO_ACTIVE = "custom_audio_active"
    const val CUSTOM_SENTINEL = "__CUSTOM_AUDIO__"
    val ROMANCE_MAX_INDICES = setOf(2, 3, 6, 8, 11)
  }
}
