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

enum class OstSourceType(val key: String) {
  KHINSIDER("khinsider"),
  ITUNES_PREVIEW("itunes_preview"),
  CUSTOM("custom");

  companion object {
    fun fromKey(raw: String?): OstSourceType =
      entries.firstOrNull { it.key.equals(raw, ignoreCase = true) } ?: ITUNES_PREVIEW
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

data class OstAlbumSummary(
  val slug: String,
  val title: String,
  val albumUrl: String,
  val artworkUrl: String? = null,
  val subtitle: String = ""
)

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
  val externalTrackUrl: String? = null,
  val sourceType: OstSourceType = if (isCustom) OstSourceType.CUSTOM else OstSourceType.ITUNES_PREVIEW,
  val trackPageUrl: String? = null
) {
  val requiresLazyResolution: Boolean
    get() = sourceType == OstSourceType.KHINSIDER && streamUrl.isBlank() && !trackPageUrl.isNullOrBlank()
}

data class OstSectionKey(
  val game: PersonaThemeMode,
  val version: OstVersionTier
) {
  val storageKey: String get() = "${game.key}_${version.key}"
}

sealed interface OstSectionLoadState {
  data object Idle : OstSectionLoadState
  data object Loading : OstSectionLoadState
  data class Ready(
    val fromCache: Boolean = false,
    val sourceType: OstSourceType = OstSourceType.KHINSIDER,
    val fallbackNote: String? = null
  ) : OstSectionLoadState
  data class Error(val message: String) : OstSectionLoadState
}

data class MusicPlaybackUiState(
  val currentTrack: OstTrack? = null,
  val queue: List<OstTrack> = emptyList(),
  val isPlaying: Boolean = false,
  val isBuffering: Boolean = false,
  val resolvingTrackId: String? = null,
  val positionMs: Long = 0L,
  val durationMs: Long = 0L,
  val shuffleEnabled: Boolean = false,
  val repeatMode: OstRepeatMode = OstRepeatMode.ALL,
  val pausedByCeremony: Boolean = false,
  val errorMessage: String? = null
)

enum class OstLibrarySection(val label: String) {
  ALL_OST("ALL OST"),
  PLAYLISTS("PLAYLISTS"),
  OFFLINE("OFFLINE"),
  MY_TRACKS("MY TRACKS")
}

sealed interface OstDownloadState {
  data object NotDownloaded : OstDownloadState
  data class Downloading(val progressPercent: Int) : OstDownloadState
  data class Downloaded(
    val localFileUri: String,
    val sizeBytes: Long,
    val exportedToDownloads: Boolean = false
  ) : OstDownloadState
  data class Failed(val message: String) : OstDownloadState
}

data class OfflineOstRecord(
  val track: OstTrack,
  val localFilePath: String,
  val sizeBytes: Long,
  val exportedToDownloads: Boolean = false,
  val downloadedAtMs: Long = 0L
)

data class OstPlaylist(
  val id: String,
  val name: String,
  val createdAtMs: Long,
  val tracks: List<OstTrack>
)

