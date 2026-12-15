package com.example.model

enum class OstVersionTier(val key: String) {
  ORIGINAL("original"),
  REMAKE("remake");

  fun shortLabelFor(game: PersonaThemeMode): String = when (this) {
    ORIGINAL -> when (game) {
      PersonaThemeMode.P5 -> "Persona 5 OG"
      PersonaThemeMode.P4 -> "Persona 4 OG"
      PersonaThemeMode.P3 -> "Persona 3 OG"
    }
    REMAKE -> when (game) {
      PersonaThemeMode.P5 -> "Persona 5 Royal"
      PersonaThemeMode.P4 -> "Persona 4 Golden"
      PersonaThemeMode.P3 -> "Persona 3 Reload"
    }
  }

  companion object {
    fun fromKey(raw: String?): OstVersionTier =
      entries.firstOrNull { it.key.equals(raw, ignoreCase = true) } ?: ORIGINAL
  }
}

enum class OstRepeatMode {
  OFF,
  ALL,
  ONE;

  fun next(): OstRepeatMode = when (this) {
    OFF -> ALL
    ALL -> ONE
    ONE -> OFF
  }
}

data class OstTrack(
  val id: String,
  val title: String,
  val artist: String,
  val albumTitle: String,
  val game: PersonaThemeMode,
  val version: OstVersionTier,
  val streamUrl: String,
  val artworkUrl: String? = null,
  val durationMs: Long = 30_000L,
  val trackNumber: Int = 0,
  val isPreview: Boolean = true,
  val isCustom: Boolean = false,
  val externalTrackUrl: String? = null
)

data class OstSectionKey(
  val game: PersonaThemeMode,
  val version: OstVersionTier
) {
  val storageKey: String get() = "${game.key}_${version.key}"
}

sealed interface OstSectionLoadState {
  data object Idle : OstSectionLoadState
  data object Loading : OstSectionLoadState
  data class Ready(val fromCache: Boolean = false) : OstSectionLoadState
  data class Error(val message: String) : OstSectionLoadState
}

data class MusicPlaybackUiState(
  val currentTrack: OstTrack? = null,
  val queue: List<OstTrack> = emptyList(),
  val isPlaying: Boolean = false,
  val isBuffering: Boolean = false,
  val positionMs: Long = 0L,
  val durationMs: Long = 0L,
  val shuffleEnabled: Boolean = false,
  val repeatMode: OstRepeatMode = OstRepeatMode.ALL,
  val pausedByCeremony: Boolean = false,
  val errorMessage: String? = null
)
