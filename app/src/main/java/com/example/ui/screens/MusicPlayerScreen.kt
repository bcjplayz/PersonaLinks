package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import com.example.ui.theme.PersonaIcons
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.model.MusicPlaybackUiState
import com.example.model.OfflineOstRecord
import com.example.model.OstAlbumSummary
import com.example.model.OstDownloadState
import com.example.model.OstLibrarySection
import com.example.model.OstPlaylist
import com.example.model.OstRepeatMode
import com.example.model.OstSectionKey
import com.example.model.OstSectionLoadState
import com.example.model.OstSourceType
import com.example.model.OstTrack
import com.example.model.OstVersionTier
import com.example.model.PersonaThemeMode
import com.example.ui.components.AddToPlaylistDialog
import com.example.ui.components.BackgroundAudioStatusBar
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.components.CreateOrRenamePlaylistDialog
import com.example.ui.components.MusicLibrarySectionBar
import com.example.ui.components.OfflineLibrarySummaryCard
import com.example.ui.components.P3RListBackdrop
import com.example.ui.components.PersonaSectionHeader
import com.example.ui.components.PlaylistDetailHeaderCard
import com.example.ui.components.PlaylistSummaryCard
import com.example.ui.theme.AntonFontFamily
import com.example.ui.theme.CosmeticaFontFamily
import com.example.ui.theme.LibreFranklinFontFamily
import com.example.ui.theme.LocalIsMidnightChannel
import com.example.ui.theme.LocalPersonaPalette
import com.example.ui.theme.P3Accent
import com.example.ui.theme.P4Accent
import com.example.ui.theme.P4Ink
import com.example.ui.theme.P5Accent
import com.example.ui.theme.PlusJakartaFontFamily
import com.example.ui.theme.SeverDangerRed

@Composable
fun MusicPlayerScreen(
  selectedGame: PersonaThemeMode,
  selectedVersion: OstVersionTier,
  searchQuery: String,
  showCustomTracksOnly: Boolean,
  librarySection: OstLibrarySection = OstLibrarySection.ALL_OST,
  selectedPlaylistId: String? = null,
  backgroundAudioEnabled: Boolean = true,
  catalogBySection: Map<String, List<OstTrack>>,
  loadStateBySection: Map<String, OstSectionLoadState>,
  activeAlbumBySection: Map<String, OstAlbumSummary>,
  albumVariantsBySection: Map<String, List<OstAlbumSummary>>,
  khinsiderSearchResults: List<OstAlbumSummary>,
  isSearchingKhinsider: Boolean,
  remoteSearchResults: List<OstTrack>,
  isRemoteSearching: Boolean,
  customTracks: List<OstTrack>,
  downloadStates: Map<String, OstDownloadState> = emptyMap(),
  offlineRecords: List<OfflineOstRecord> = emptyList(),
  playlists: List<OstPlaylist> = emptyList(),
  playbackState: MusicPlaybackUiState,
  onSelectGame: (PersonaThemeMode) -> Unit,
  onSelectVersion: (OstVersionTier) -> Unit,
  onSelectLibrarySection: (OstLibrarySection) -> Unit = {},
  onToggleBackgroundAudio: (Boolean) -> Unit = {},
  onSearchQueryChange: (String) -> Unit,
  onRemoteSearch: (String) -> Unit,
  onSearchKhinsiderAlbums: (String) -> Unit,
  onSelectKhinsiderAlbum: (OstAlbumSummary) -> Unit,
  onRetryKhinsider: () -> Unit,
  onUseItunesFallback: () -> Unit,
  onToggleCustomOnly: () -> Unit,
  onRefreshSection: () -> Unit,
  onPlayTrack: (OstTrack, List<OstTrack>) -> Unit,
  onTogglePlayPause: () -> Unit,
  onSkipNext: () -> Unit,
  onSkipPrevious: () -> Unit,
  onSeekTo: (Long) -> Unit,
  onToggleShuffle: () -> Unit,
  onCycleRepeat: () -> Unit,
  onStopPlayback: () -> Unit,
  onDownloadTrack: (OstTrack) -> Unit = {},
  onDownloadBatch: (List<OstTrack>) -> Unit = {},
  onDeleteOfflineTrack: (String) -> Unit = {},
  onOpenPlaylist: (String) -> Unit = {},
  onClosePlaylist: () -> Unit = {},
  onCreatePlaylist: (String, OstTrack?) -> Unit = { _, _ -> },
  onRenamePlaylist: (String, String) -> Unit = { _, _ -> },
  onDeletePlaylist: (String) -> Unit = {},
  onAddTrackToPlaylist: (String, OstTrack) -> Unit = { _, _ -> },
  onRemoveTrackFromPlaylist: (String, String) -> Unit = { _, _ -> },
  onPlayPlaylist: (OstPlaylist, Boolean) -> Unit = { _, _ -> },
  onAddCustomLocalTrack: (Uri, String, String, PersonaThemeMode, OstVersionTier, String?) -> Unit,
  onAddCustomStreamUrlTrack: (String, String, String, PersonaThemeMode, OstVersionTier) -> Unit,
  onDeleteCustomTrack: (String) -> Unit,
  modifier: Modifier = Modifier
) {
  val palette = LocalPersonaPalette.current
  val isMidnightChannel = LocalIsMidnightChannel.current
  val context = LocalContext.current
  val uriHandler = LocalUriHandler.current

  var addCustomDialogVisible by remember { mutableStateOf(false) }
  var albumBrowserDialogVisible by remember { mutableStateOf(false) }
  var playlistPickerTargetTrack by remember { mutableStateOf<OstTrack?>(null) }
  var createPlaylistDialogVisible by remember { mutableStateOf(false) }
  var renamingPlaylist by remember { mutableStateOf<OstPlaylist?>(null) }
  var confirmDeletePlaylist by remember { mutableStateOf<OstPlaylist?>(null) }
  var confirmDeleteOfflineTrack by remember { mutableStateOf<OstTrack?>(null) }
  var confirmSaveAllTracks by remember { mutableStateOf<List<OstTrack>?>(null) }

  val sectionKey = remember(selectedGame, selectedVersion) {
    OstSectionKey(selectedGame, selectedVersion)
  }
  val apiTracksForSection = catalogBySection[sectionKey.storageKey].orEmpty()
  val customForSection = remember(customTracks, selectedGame, selectedVersion) {
    customTracks.filter { it.game == selectedGame && it.version == selectedVersion }
  }
  val loadState = loadStateBySection[sectionKey.storageKey] ?: OstSectionLoadState.Idle
  val activeAlbum = activeAlbumBySection[sectionKey.storageKey]
  val albumVariants = albumVariantsBySection[sectionKey.storageKey].orEmpty()
  val activeSectionSource = when {
    loadState is OstSectionLoadState.Ready -> loadState.sourceType
    apiTracksForSection.any { it.sourceType == OstSourceType.KHINSIDER } -> OstSourceType.KHINSIDER
    else -> OstSourceType.ITUNES_PREVIEW
  }

  val baseSectionTracks = remember(customForSection, apiTracksForSection, showCustomTracksOnly) {
    if (showCustomTracksOnly) {
      customForSection
    } else {
      customForSection + apiTracksForSection
    }
  }

  val filteredTracks = remember(baseSectionTracks, remoteSearchResults, searchQuery, showCustomTracksOnly) {
    val q = searchQuery.trim().lowercase()
    val localMatches = if (q.isEmpty()) {
      baseSectionTracks
    } else {
      baseSectionTracks.filter {
        it.title.lowercase().contains(q) ||
          it.artist.lowercase().contains(q) ||
          it.albumTitle.lowercase().contains(q)
      }
    }
    if (showCustomTracksOnly || q.isEmpty() || remoteSearchResults.isEmpty()) {
      localMatches
    } else {
      val seenIds = localMatches.map { it.id }.toSet()
      localMatches + remoteSearchResults.filterNot { it.id in seenIds }
    }
  }

  val surfaceBg = when {
    palette.mode == PersonaThemeMode.P3 -> Color(0xD803103D)
    palette.mode == PersonaThemeMode.P4 && isMidnightChannel -> Color(0xE6141414)
    else -> palette.cardBackground
  }
  val surfaceBorder = when {
    palette.mode == PersonaThemeMode.P4 && isMidnightChannel -> P4Accent
    else -> palette.borderColor
  }
  val surfaceText = when {
    palette.mode == PersonaThemeMode.P4 && isMidnightChannel -> Color.White
    else -> palette.textMain
  }
  val surfaceMuted = when {
    palette.mode == PersonaThemeMode.P4 && isMidnightChannel -> Color(0xFFD0D0D0)
    else -> palette.textMuted
  }
  val displayFont = when (palette.mode) {
    PersonaThemeMode.P3 -> CosmeticaFontFamily
    PersonaThemeMode.P5 -> LibreFranklinFontFamily
    PersonaThemeMode.P4 -> AntonFontFamily
  }

  P3RListBackdrop(modifier = modifier) {
    Box(
      modifier = Modifier.fillMaxSize(),
      contentAlignment = Alignment.TopCenter
    ) {
      LazyColumn(
        modifier = Modifier
          .fillMaxSize()
          .widthIn(max = 640.dp),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        item {
          PersonaSectionHeader(
            title = "Sound",
            subtitle = "Persona OST Jukebox"
          )
        }

        // Background Audio Mode toggle
        item {
          BackgroundAudioStatusBar(
            enabled = backgroundAudioEnabled,
            surfaceBg = surfaceBg,
            surfaceBorder = surfaceBorder,
            surfaceText = surfaceText,
            surfaceMuted = surfaceMuted,
            onToggle = onToggleBackgroundAudio
          )
        }

        // Library Section Tabs: ALL OST | PLAYLISTS | OFFLINE | MY TRACKS
        item {
          MusicLibrarySectionBar(
            selectedSection = librarySection,
            playlistCount = playlists.size,
            offlineCount = offlineRecords.size,
            customCount = customTracks.size,
            surfaceBg = surfaceBg,
            surfaceBorder = surfaceBorder,
            surfaceText = surfaceText,
            onSelectSection = onSelectLibrarySection
          )
        }

        // Game & Edition Switcher (when browsing OST catalog or custom tracks)
        if (librarySection == OstLibrarySection.ALL_OST || librarySection == OstLibrarySection.MY_TRACKS) {
          item {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(6.dp))
                .background(surfaceBg)
                .border(1.5.dp, surfaceBorder, RoundedCornerShape(6.dp))
                .padding(10.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
              ) {
                listOf(PersonaThemeMode.P5, PersonaThemeMode.P4, PersonaThemeMode.P3).forEach { game ->
                  val isSelected = selectedGame == game
                  val gameColor = gameAccentColor(game)
                  val gameOnColor = if (game == PersonaThemeMode.P4 || game == PersonaThemeMode.P3) Color.Black else Color.White
                  val bg = if (isSelected) gameColor else Color.Transparent
                  val fg = if (isSelected) gameOnColor else surfaceText
                  val border = if (isSelected) gameColor else surfaceBorder.copy(alpha = 0.45f)

                  Box(
                    modifier = Modifier
                      .weight(1f)
                      .heightIn(min = 48.dp)
                      .clip(RoundedCornerShape(4.dp))
                      .background(bg)
                      .border(1.5.dp, border, RoundedCornerShape(4.dp))
                      .clickable(role = Role.Tab) { onSelectGame(game) }
                      .minimumInteractiveComponentSize()
                      .testTag("music_game_${game.key}"),
                    contentAlignment = Alignment.Center
                  ) {
                    Text(
                      text = when (game) {
                        PersonaThemeMode.P5 -> "PERSONA 5"
                        PersonaThemeMode.P4 -> "PERSONA 4"
                        PersonaThemeMode.P3 -> "PERSONA 3"
                      },
                      style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = displayFont,
                        fontWeight = if (palette.mode == PersonaThemeMode.P4) FontWeight.Normal else FontWeight.Black,
                        fontSize = 13.sp,
                        color = fg
                      ),
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis
                    )
                  }
                }
              }

              // Subsection Switcher: OG OST vs Remake / Enhanced OST
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
              ) {
                OstVersionTier.entries.forEach { tier ->
                  val isSelected = selectedVersion == tier
                  val keyForCount = OstSectionKey(selectedGame, tier).storageKey
                  val count = (catalogBySection[keyForCount]?.size ?: 0) +
                    customTracks.count { it.game == selectedGame && it.version == tier }
                  val activeBg = gameAccentColor(selectedGame).copy(alpha = 0.22f)
                  val activeBorder = gameAccentColor(selectedGame)

                  Row(
                    modifier = Modifier
                      .weight(1f)
                      .heightIn(min = 48.dp)
                      .clip(RoundedCornerShape(4.dp))
                      .background(if (isSelected) activeBg else Color.Transparent)
                      .border(
                        width = if (isSelected) 2.dp else 1.dp,
                        color = if (isSelected) activeBorder else surfaceBorder.copy(alpha = 0.4f),
                        shape = RoundedCornerShape(4.dp)
                      )
                      .clickable(role = Role.Tab) { onSelectVersion(tier) }
                      .minimumInteractiveComponentSize()
                      .padding(horizontal = 8.dp, vertical = 6.dp)
                      .testTag("music_version_${tier.key}"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                  ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                      Text(
                        text = tier.shortLabelFor(selectedGame).uppercase(),
                        style = MaterialTheme.typography.labelMedium.copy(
                          fontFamily = PlusJakartaFontFamily,
                          fontWeight = FontWeight.ExtraBold,
                          fontSize = 12.sp,
                          color = surfaceText
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                      )
                      Text(
                        text = if (tier == OstVersionTier.ORIGINAL) {
                          if (count > 0) "Original OST • $count" else "Original OST"
                        } else {
                          if (count > 0) "Remake OST • $count" else "Remake OST"
                        },
                        style = MaterialTheme.typography.bodySmall.copy(
                          fontSize = 10.sp,
                          color = surfaceMuted
                        ),
                        maxLines = 1
                      )
                    }
                  }
                }
              }
            }
          }
        }

        // Now Playing Deck
        item {
          val currentDownloadState = playbackState.currentTrack?.let { downloadStates[it.id] }
            ?: OstDownloadState.NotDownloaded
          NowPlayingDeckCard(
            playbackState = playbackState,
            currentDownloadState = currentDownloadState,
            surfaceBg = surfaceBg,
            surfaceBorder = surfaceBorder,
            surfaceText = surfaceText,
            surfaceMuted = surfaceMuted,
            onTogglePlayPause = onTogglePlayPause,
            onSkipNext = onSkipNext,
            onSkipPrevious = onSkipPrevious,
            onSeekTo = onSeekTo,
            onToggleShuffle = onToggleShuffle,
            onCycleRepeat = onCycleRepeat,
            onStopPlayback = onStopPlayback,
            onAddToPlaylist = { track -> playlistPickerTargetTrack = track },
            onDownloadTrack = { track ->
              val st = downloadStates[track.id]
              if (st is OstDownloadState.Downloaded) {
                confirmDeleteOfflineTrack = track
              } else {
                onDownloadTrack(track)
              }
            },
            onOpenExternalUrl = { url ->
              try {
                uriHandler.openUri(url)
              } catch (_: Exception) {
              }
            }
          )
        }

        when (librarySection) {
          OstLibrarySection.PLAYLISTS -> {
            val activePlaylist = selectedPlaylistId?.let { id -> playlists.firstOrNull { it.id == id } }
            if (activePlaylist != null) {
              item {
                PlaylistDetailHeaderCard(
                  playlist = activePlaylist,
                  surfaceBg = surfaceBg,
                  surfaceBorder = surfaceBorder,
                  surfaceText = surfaceText,
                  surfaceMuted = surfaceMuted,
                  onBack = onClosePlaylist,
                  onPlayAll = { onPlayPlaylist(activePlaylist, false) },
                  onShufflePlay = { onPlayPlaylist(activePlaylist, true) },
                  onDownloadAll = {
                    if (activePlaylist.tracks.isNotEmpty()) {
                      confirmSaveAllTracks = activePlaylist.tracks
                    }
                  },
                  onRename = { renamingPlaylist = activePlaylist },
                  onDelete = { confirmDeletePlaylist = activePlaylist }
                )
              }
              if (activePlaylist.tracks.isEmpty()) {
                item {
                  Column(
                    modifier = Modifier
                      .fillMaxWidth()
                      .clip(RoundedCornerShape(6.dp))
                      .background(surfaceBg)
                      .border(1.dp, surfaceBorder.copy(alpha = 0.45f), RoundedCornerShape(6.dp))
                      .padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                  ) {
                    Text(
                      text = "This playlist has no tracks yet. Browse ALL OST and tap the + Playlist button on any song to add it here.",
                      color = surfaceMuted,
                      style = MaterialTheme.typography.bodyMedium,
                      textAlign = TextAlign.Center
                    )
                    Button(
                      onClick = { onSelectLibrarySection(OstLibrarySection.ALL_OST) },
                      colors = ButtonDefaults.buttonColors(
                        containerColor = palette.accentMain,
                        contentColor = palette.onAccent
                      )
                    ) {
                      Text("BROWSE OST TRACKS", fontWeight = FontWeight.Black)
                    }
                  }
                }
              } else {
                itemsIndexed(
                  items = activePlaylist.tracks,
                  key = { index, item -> "pl_${activePlaylist.id}_${index}_${item.id}" }
                ) { index, track ->
                  val isCurrent = playbackState.currentTrack?.id == track.id
                  val isResolving = playbackState.resolvingTrackId == track.id
                  val dlState = downloadStates[track.id] ?: OstDownloadState.NotDownloaded
                  OstTrackRowCard(
                    index = index + 1,
                    track = track,
                    isCurrent = isCurrent,
                    isPlaying = isCurrent && playbackState.isPlaying,
                    isResolving = isResolving,
                    downloadState = dlState,
                    surfaceBg = surfaceBg,
                    surfaceBorder = surfaceBorder,
                    surfaceText = surfaceText,
                    surfaceMuted = surfaceMuted,
                    onClick = {
                      if (isCurrent) onTogglePlayPause() else onPlayTrack(track, activePlaylist.tracks)
                    },
                    onAddToPlaylist = { playlistPickerTargetTrack = track },
                    onDownloadClick = {
                      if (dlState is OstDownloadState.Downloaded) {
                        confirmDeleteOfflineTrack = track
                      } else {
                        onDownloadTrack(track)
                      }
                    },
                    onRemoveTrack = { onRemoveTrackFromPlaylist(activePlaylist.id, track.id) },
                    removeContentDescription = "Remove from playlist"
                  )
                }
              }
            } else {
              item {
                Button(
                  onClick = { createPlaylistDialogVisible = true },
                  colors = ButtonDefaults.buttonColors(
                    containerColor = palette.accentMain,
                    contentColor = palette.onAccent
                  ),
                  modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 50.dp)
                    .testTag("music_create_playlist_btn")
                ) {
                  Icon(imageVector = PersonaIcons.PlaylistAdd, contentDescription = null)
                  Spacer(modifier = Modifier.width(6.dp))
                  Text("CREATE PLAYLIST", fontWeight = FontWeight.Black)
                }
              }

              if (playlists.isEmpty()) {
                item {
                  Column(
                    modifier = Modifier
                      .fillMaxWidth()
                      .clip(RoundedCornerShape(6.dp))
                      .background(surfaceBg)
                      .border(1.dp, surfaceBorder.copy(alpha = 0.45f), RoundedCornerShape(6.dp))
                      .padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                  ) {
                    Text(
                      text = "No custom playlists yet. Create a playlist above or tap the + Playlist button on any OST track.",
                      color = surfaceMuted,
                      style = MaterialTheme.typography.bodyMedium,
                      textAlign = TextAlign.Center
                    )
                  }
                }
              } else {
                itemsIndexed(
                  items = playlists,
                  key = { _, item -> item.id }
                ) { _, pl ->
                  PlaylistSummaryCard(
                    playlist = pl,
                    surfaceBg = surfaceBg,
                    surfaceBorder = surfaceBorder,
                    surfaceText = surfaceText,
                    surfaceMuted = surfaceMuted,
                    onOpen = { onOpenPlaylist(pl.id) },
                    onPlay = { onPlayPlaylist(pl, false) },
                    onShufflePlay = { onPlayPlaylist(pl, true) },
                    onRename = { renamingPlaylist = pl },
                    onDelete = { confirmDeletePlaylist = pl }
                  )
                }
              }
            }
          }

          OstLibrarySection.OFFLINE -> {
            val offlineTracks = offlineRecords.map { it.track }
            item {
              OfflineLibrarySummaryCard(
                records = offlineRecords,
                surfaceBg = surfaceBg,
                surfaceBorder = surfaceBorder,
                surfaceText = surfaceText,
                surfaceMuted = surfaceMuted,
                onPlayAll = {
                  offlineTracks.firstOrNull()?.let { first ->
                    onPlayTrack(first, offlineTracks)
                  }
                },
                onShufflePlay = {
                  if (offlineTracks.isNotEmpty()) {
                    if (!playbackState.shuffleEnabled) onToggleShuffle()
                    onPlayTrack(offlineTracks.random(), offlineTracks)
                  }
                }
              )
            }
            if (offlineTracks.isEmpty()) {
              item {
                Box(
                  modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(6.dp))
                    .background(surfaceBg)
                    .border(1.dp, surfaceBorder.copy(alpha = 0.45f), RoundedCornerShape(6.dp))
                    .padding(22.dp),
                  contentAlignment = Alignment.Center
                ) {
                  Text(
                    text = "No offline MP3s downloaded yet. Open ALL OST and tap the Download button on any track.",
                    color = surfaceMuted,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center
                  )
                }
              }
            } else {
              itemsIndexed(
                items = offlineTracks,
                key = { index, item -> "off_${index}_${item.id}" }
              ) { index, track ->
                val isCurrent = playbackState.currentTrack?.id == track.id
                val dlState = downloadStates[track.id] ?: OstDownloadState.NotDownloaded
                OstTrackRowCard(
                  index = index + 1,
                  track = track,
                  isCurrent = isCurrent,
                  isPlaying = isCurrent && playbackState.isPlaying,
                  isResolving = false,
                  downloadState = dlState,
                  surfaceBg = surfaceBg,
                  surfaceBorder = surfaceBorder,
                  surfaceText = surfaceText,
                  surfaceMuted = surfaceMuted,
                  onClick = {
                    if (isCurrent) onTogglePlayPause() else onPlayTrack(track, offlineTracks)
                  },
                  onAddToPlaylist = { playlistPickerTargetTrack = track },
                  onDownloadClick = { confirmDeleteOfflineTrack = track },
                  onRemoveTrack = { confirmDeleteOfflineTrack = track },
                  removeContentDescription = "Delete offline MP3"
                )
              }
            }
          }

          OstLibrarySection.ALL_OST,
          OstLibrarySection.MY_TRACKS -> {
            // Search & Action Controls
            item {
              Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = {
                      Text(
                        text = "Filter tracks or search KHInsider...",
                        color = palette.textMuted,
                        maxLines = 1
                      )
                    },
                    leadingIcon = {
                      Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search OST",
                        tint = palette.accentMain
                      )
                    },
                    trailingIcon = {
                      if (searchQuery.isNotBlank()) {
                        IconButton(onClick = { onSearchQueryChange("") }) {
                          Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Clear search",
                            tint = palette.textMuted
                          )
                        }
                      }
                    },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                      focusedContainerColor = palette.inputBg,
                      unfocusedContainerColor = palette.inputBg,
                      focusedTextColor = palette.inputText,
                      unfocusedTextColor = palette.inputText,
                      focusedBorderColor = palette.accentMain,
                      unfocusedBorderColor = palette.borderColor
                    ),
                    modifier = Modifier
                      .weight(1f)
                      .testTag("music_search_input")
                  )

                  if (searchQuery.isNotBlank()) {
                    Button(
                      onClick = {
                        onSearchKhinsiderAlbums(searchQuery)
                        albumBrowserDialogVisible = true
                      },
                      enabled = !isSearchingKhinsider,
                      colors = ButtonDefaults.buttonColors(
                        containerColor = palette.accentMain,
                        contentColor = palette.onAccent
                      ),
                      modifier = Modifier
                        .heightIn(min = 52.dp)
                        .testTag("music_remote_search_btn")
                    ) {
                      if (isSearchingKhinsider || isRemoteSearching) {
                        CircularProgressIndicator(
                          modifier = Modifier.size(18.dp),
                          strokeWidth = 2.dp,
                          color = palette.onAccent
                        )
                      } else {
                        Text("ALBUMS", fontWeight = FontWeight.Black)
                      }
                    }
                  }
                }

                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  // Add Local Audio / Stream URL button
                  Row(
                    modifier = Modifier
                      .weight(1f)
                      .heightIn(min = 48.dp)
                      .clip(RoundedCornerShape(4.dp))
                      .background(surfaceBg)
                      .border(1.5.dp, palette.accentMain, RoundedCornerShape(4.dp))
                      .clickable(role = Role.Button) { addCustomDialogVisible = true }
                      .minimumInteractiveComponentSize()
                      .padding(horizontal = 10.dp)
                      .testTag("music_add_custom_btn"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                  ) {
                    Icon(
                      imageVector = Icons.Default.Add,
                      contentDescription = null,
                      tint = palette.accentMain,
                      modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                      text = "ADD AUDIO / URL",
                      style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.sp,
                        color = surfaceText
                      ),
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis
                    )
                  }

                  // Refresh API Catalog button
                  Box(
                    modifier = Modifier
                      .size(48.dp)
                      .clip(RoundedCornerShape(4.dp))
                      .background(surfaceBg)
                      .border(1.5.dp, surfaceBorder.copy(alpha = 0.6f), RoundedCornerShape(4.dp))
                      .clickable(role = Role.Button) { onRefreshSection() }
                      .minimumInteractiveComponentSize()
                      .testTag("music_refresh_btn"),
                    contentAlignment = Alignment.Center
                  ) {
                    if (loadState is OstSectionLoadState.Loading) {
                      CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = palette.accentMain
                      )
                    } else {
                      Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Refresh OST catalog",
                        tint = palette.accentMain
                      )
                    }
                  }
                }
              }
            }

            // KHInsider Active Album & Source Switcher Banner
            item {
              Column(
                modifier = Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(6.dp))
                  .background(surfaceBg)
                  .border(1.dp, surfaceBorder.copy(alpha = 0.65f), RoundedCornerShape(6.dp))
                  .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Column(
                    modifier = Modifier
                      .weight(1f)
                      .padding(end = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                  ) {
                    Row(
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                      val sourceAccent = gameAccentColor(selectedGame)
                      Box(
                        modifier = Modifier
                          .clip(RoundedCornerShape(3.dp))
                          .background(
                            if (activeSectionSource == OstSourceType.KHINSIDER) {
                              sourceAccent.copy(alpha = 0.24f)
                            } else {
                              surfaceMuted.copy(alpha = 0.2f)
                            }
                          )
                          .border(
                            1.dp,
                            if (activeSectionSource == OstSourceType.KHINSIDER) sourceAccent else surfaceMuted,
                            RoundedCornerShape(3.dp)
                          )
                          .padding(horizontal = 5.dp, vertical = 1.dp)
                      ) {
                        Text(
                          text = if (activeSectionSource == OstSourceType.KHINSIDER) {
                            "KHINSIDER • FULL MP3"
                          } else {
                            "30S PREVIEW FALLBACK"
                          },
                          style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Black,
                            color = surfaceText
                          )
                        )
                      }
                      if (loadState is OstSectionLoadState.Ready && loadState.fromCache) {
                        Text(
                          text = "CACHED",
                          style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = surfaceMuted
                          )
                        )
                      }
                    }
                    Text(
                      text = when {
                        showCustomTracksOnly -> "Custom Local & URL Tracks (${customForSection.size})"
                        activeSectionSource == OstSourceType.KHINSIDER && activeAlbum != null -> activeAlbum.title
                        activeSectionSource == OstSourceType.ITUNES_PREVIEW -> "${selectedVersion.shortLabelFor(selectedGame)} (iTunes 30s Fallback)"
                        else -> "${selectedVersion.shortLabelFor(selectedGame)} Full OST"
                      },
                      style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.5.sp,
                        color = surfaceText
                      ),
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis
                    )
                    val subNote = when {
                      showCustomTracksOnly -> "Saved locally for ${selectedVersion.shortLabelFor(selectedGame)}."
                      loadState is OstSectionLoadState.Ready && !loadState.fallbackNote.isNullOrBlank() -> loadState.fallbackNote
                      activeSectionSource == OstSourceType.KHINSIDER -> "Tap any track to stream, Download for offline MP3s, or + Playlist."
                      else -> "30s preview fallback active. Tap Albums to switch or retry KHInsider."
                    }
                    Text(
                      text = subNote,
                      style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 10.5.sp,
                        color = surfaceMuted
                      ),
                      maxLines = 2,
                      overflow = TextOverflow.Ellipsis
                    )
                  }

                  OutlinedButton(
                    onClick = { albumBrowserDialogVisible = true },
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier
                      .heightIn(min = 48.dp)
                      .testTag("music_khinsider_albums_btn")
                  ) {
                    Text(
                      text = "ALBUMS",
                      fontWeight = FontWeight.Black,
                      fontSize = 11.sp,
                      color = palette.accentMain
                    )
                  }
                }
              }
            }

            // Tracklist states
            when {
              filteredTracks.isEmpty() && loadState is OstSectionLoadState.Loading && !showCustomTracksOnly -> {
                item {
                  Box(
                    modifier = Modifier
                      .fillMaxWidth()
                      .clip(RoundedCornerShape(6.dp))
                      .background(surfaceBg)
                      .border(1.dp, surfaceBorder.copy(alpha = 0.45f), RoundedCornerShape(6.dp))
                      .padding(28.dp),
                    contentAlignment = Alignment.Center
                  ) {
                    Column(
                      horizontalAlignment = Alignment.CenterHorizontally,
                      verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                      CircularProgressIndicator(color = palette.accentMain)
                      Text(
                        text = "Scanning KHInsider for ${selectedVersion.shortLabelFor(selectedGame)}...",
                        color = surfaceText,
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center
                      )
                    }
                  }
                }
              }
              filteredTracks.isEmpty() && loadState is OstSectionLoadState.Error && !showCustomTracksOnly -> {
                item {
                  Column(
                    modifier = Modifier
                      .fillMaxWidth()
                      .clip(RoundedCornerShape(6.dp))
                      .background(surfaceBg)
                      .border(1.5.dp, SeverDangerRed.copy(alpha = 0.7f), RoundedCornerShape(6.dp))
                      .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                  ) {
                    Text(
                      text = loadState.message,
                      color = surfaceText,
                      style = MaterialTheme.typography.bodyMedium,
                      textAlign = TextAlign.Center
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                      Button(
                        onClick = onRetryKhinsider,
                        colors = ButtonDefaults.buttonColors(
                          containerColor = palette.accentMain,
                          contentColor = palette.onAccent
                        ),
                        modifier = Modifier.testTag("music_retry_btn")
                      ) {
                        Text("RETRY KHINSIDER", fontWeight = FontWeight.Bold)
                      }
                      OutlinedButton(onClick = onUseItunesFallback) {
                        Text("30S FALLBACK", color = surfaceText)
                      }
                    }
                  }
                }
              }
              filteredTracks.isEmpty() -> {
                item {
                  Column(
                    modifier = Modifier
                      .fillMaxWidth()
                      .clip(RoundedCornerShape(6.dp))
                      .background(surfaceBg)
                      .border(1.dp, surfaceBorder.copy(alpha = 0.45f), RoundedCornerShape(6.dp))
                      .padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                  ) {
                    Text(
                      text = when {
                        showCustomTracksOnly -> "No custom tracks added for ${selectedVersion.shortLabelFor(selectedGame)} yet."
                        searchQuery.isNotBlank() -> "No tracks matching \"$searchQuery\" in this album."
                        else -> "No tracks loaded yet."
                      },
                      color = surfaceMuted,
                      style = MaterialTheme.typography.bodyMedium,
                      textAlign = TextAlign.Center
                    )
                    if (searchQuery.isNotBlank() && !showCustomTracksOnly) {
                      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                          onClick = {
                            onSearchKhinsiderAlbums(searchQuery)
                            albumBrowserDialogVisible = true
                          },
                          colors = ButtonDefaults.buttonColors(
                            containerColor = palette.accentMain,
                            contentColor = palette.onAccent
                          )
                        ) {
                          Text("SEARCH KHINSIDER", fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(onClick = { onRemoteSearch(searchQuery) }) {
                          Text("30S PREVIEW API", color = surfaceText)
                        }
                      }
                    }
                  }
                }
              }
              else -> {
                itemsIndexed(
                  items = filteredTracks,
                  key = { index, item -> "${index}_${item.id}" }
                ) { index, track ->
                  val isCurrent = playbackState.currentTrack?.id == track.id
                  val isResolving = playbackState.resolvingTrackId == track.id
                  val dlState = downloadStates[track.id] ?: OstDownloadState.NotDownloaded
                  OstTrackRowCard(
                    index = index + 1,
                    track = track,
                    isCurrent = isCurrent,
                    isPlaying = isCurrent && playbackState.isPlaying,
                    isResolving = isResolving,
                    downloadState = dlState,
                    surfaceBg = surfaceBg,
                    surfaceBorder = surfaceBorder,
                    surfaceText = surfaceText,
                    surfaceMuted = surfaceMuted,
                    onClick = {
                      if (isCurrent) {
                        onTogglePlayPause()
                      } else {
                        onPlayTrack(track, filteredTracks)
                      }
                    },
                    onAddToPlaylist = { playlistPickerTargetTrack = track },
                    onDownloadClick = {
                      if (dlState is OstDownloadState.Downloaded) {
                        confirmDeleteOfflineTrack = track
                      } else {
                        onDownloadTrack(track)
                      }
                    },
                    onRemoveTrack = if (track.isCustom) {
                      { onDeleteCustomTrack(track.id) }
                    } else null,
                    removeContentDescription = "Delete custom track"
                  )
                }

                item {
                  val pendingCount = remember(filteredTracks, downloadStates) {
                    filteredTracks.count { downloadStates[it.id] !is OstDownloadState.Downloaded }
                  }
                  OutlinedButton(
                    onClick = { confirmSaveAllTracks = filteredTracks },
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    modifier = Modifier
                      .fillMaxWidth()
                      .padding(top = 4.dp)
                      .heightIn(min = 50.dp)
                      .testTag("music_download_section_btn")
                  ) {
                    Icon(
                      imageVector = PersonaIcons.Download,
                      contentDescription = null,
                      tint = palette.accentMain,
                      modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                      text = if (pendingCount > 0) {
                        "SAVE ALL FOR OFFLINE ($pendingCount TRACKS)"
                      } else {
                        "ALL ${filteredTracks.size} TRACKS SAVED OFFLINE"
                      },
                      fontWeight = FontWeight.Black,
                      fontSize = 12.sp,
                      color = surfaceText
                    )
                  }
                }
              }
            }
          }
        }

        item { Spacer(modifier = Modifier.height(8.dp)) }
      }
    }
  }

  if (albumBrowserDialogVisible) {
    KhinsiderAlbumBrowserDialog(
      game = selectedGame,
      version = selectedVersion,
      activeAlbum = activeAlbum,
      variants = albumVariants,
      searchResults = khinsiderSearchResults,
      isSearching = isSearchingKhinsider,
      initialQuery = searchQuery.ifBlank { selectedVersion.shortLabelFor(selectedGame) },
      activeSource = activeSectionSource,
      onSearchAlbums = onSearchKhinsiderAlbums,
      onSelectAlbum = { album ->
        albumBrowserDialogVisible = false
        onSelectKhinsiderAlbum(album)
      },
      onSwitchToItunesFallback = {
        albumBrowserDialogVisible = false
        onUseItunesFallback()
      },
      onRetryKhinsider = {
        albumBrowserDialogVisible = false
        onRetryKhinsider()
      },
      onDismiss = { albumBrowserDialogVisible = false }
    )
  }

  if (addCustomDialogVisible) {
    AddCustomOstTrackDialog(
      defaultGame = selectedGame,
      defaultVersion = selectedVersion,
      onDismiss = { addCustomDialogVisible = false },
      onPickLocalAudio = { uri, title, artist, game, version ->
        try {
          context.contentResolver.takePersistableUriPermission(
            uri,
            Intent.FLAG_GRANT_READ_URI_PERMISSION
          )
        } catch (_: Exception) {
        }
        val displayName = resolveUriDisplayName(context, uri)
        addCustomDialogVisible = false
        onAddCustomLocalTrack(uri, title, artist, game, version, displayName)
      },
      onSubmitStreamUrl = { title, artist, url, game, version ->
        addCustomDialogVisible = false
        onAddCustomStreamUrlTrack(title, artist, url, game, version)
      }
    )
  }

  playlistPickerTargetTrack?.let { targetTrack ->
    AddToPlaylistDialog(
      track = targetTrack,
      playlists = playlists,
      onAddToExisting = { playlistId ->
        onAddTrackToPlaylist(playlistId, targetTrack)
      },
      onCreateAndAdd = { newName ->
        onCreatePlaylist(newName, targetTrack)
        playlistPickerTargetTrack = null
      },
      onDismiss = { playlistPickerTargetTrack = null }
    )
  }

  if (createPlaylistDialogVisible) {
    CreateOrRenamePlaylistDialog(
      title = "CREATE PLAYLIST",
      confirmLabel = "CREATE",
      onConfirm = { name ->
        createPlaylistDialogVisible = false
        onCreatePlaylist(name, null)
      },
      onDismiss = { createPlaylistDialogVisible = false }
    )
  }

  renamingPlaylist?.let { targetPl ->
    CreateOrRenamePlaylistDialog(
      title = "RENAME PLAYLIST",
      confirmLabel = "SAVE",
      initialName = targetPl.name,
      onConfirm = { newName ->
        renamingPlaylist = null
        onRenamePlaylist(targetPl.id, newName)
      },
      onDismiss = { renamingPlaylist = null }
    )
  }

  confirmDeletePlaylist?.let { targetPl ->
    ConfirmActionDialog(
      title = "DELETE PLAYLIST",
      message = "Delete \"${targetPl.name}\" (${targetPl.tracks.size} track(s))? Downloaded MP3s will stay in your Offline library.",
      confirmLabel = "DELETE",
      isDestructive = true,
      onDismiss = { confirmDeletePlaylist = null },
      onConfirm = {
        confirmDeletePlaylist = null
        onDeletePlaylist(targetPl.id)
      }
    )
  }

  confirmDeleteOfflineTrack?.let { targetTrack ->
    ConfirmActionDialog(
      title = "REMOVE OFFLINE MP3",
      message = "Remove the offline saved copy of \"${targetTrack.title}\" from device storage?",
      confirmLabel = "REMOVE",
      isDestructive = true,
      onDismiss = { confirmDeleteOfflineTrack = null },
      onConfirm = {
        confirmDeleteOfflineTrack = null
        onDeleteOfflineTrack(targetTrack.id)
      }
    )
  }

  confirmSaveAllTracks?.let { targetTracks ->
    val pendingCount = targetTracks.count { downloadStates[it.id] !is OstDownloadState.Downloaded }
    ConfirmActionDialog(
      title = "SAVE ALL FOR OFFLINE",
      message = if (pendingCount > 0) {
        "Download $pendingCount MP3 track(s) from this list to your device and Downloads/SLink OST? This may take a moment and use network data."
      } else {
        "All ${targetTracks.size} track(s) in this list are already saved for offline playback."
      },
      confirmLabel = if (pendingCount > 0) "DOWNLOAD ALL" else "OK",
      isDestructive = false,
      onDismiss = { confirmSaveAllTracks = null },
      onConfirm = {
        confirmSaveAllTracks = null
        if (pendingCount > 0) {
          onDownloadBatch(targetTracks)
        }
      }
    )
  }
}

@Composable
private fun NowPlayingDeckCard(
  playbackState: MusicPlaybackUiState,
  currentDownloadState: OstDownloadState,
  surfaceBg: Color,
  surfaceBorder: Color,
  surfaceText: Color,
  surfaceMuted: Color,
  onTogglePlayPause: () -> Unit,
  onSkipNext: () -> Unit,
  onSkipPrevious: () -> Unit,
  onSeekTo: (Long) -> Unit,
  onToggleShuffle: () -> Unit,
  onCycleRepeat: () -> Unit,
  onStopPlayback: () -> Unit,
  onAddToPlaylist: (OstTrack) -> Unit,
  onDownloadTrack: (OstTrack) -> Unit,
  onOpenExternalUrl: (String) -> Unit
) {
  val palette = LocalPersonaPalette.current
  val current = playbackState.currentTrack

  if (current == null) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(6.dp))
        .background(surfaceBg)
        .border(1.5.dp, surfaceBorder.copy(alpha = 0.7f), RoundedCornerShape(6.dp))
        .padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      Box(
        modifier = Modifier
          .size(48.dp)
          .clip(RoundedCornerShape(6.dp))
          .background(palette.accentMain.copy(alpha = 0.18f))
          .border(1.dp, palette.accentMain, RoundedCornerShape(6.dp)),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          imageVector = PersonaIcons.MusicNote,
          contentDescription = null,
          tint = palette.accentMain,
          modifier = Modifier.size(26.dp)
        )
      }
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = "NOW PLAYING DECK",
          style = MaterialTheme.typography.titleMedium.copy(
            fontWeight = FontWeight.Black,
            color = surfaceText
          )
        )
        Text(
          text = "Tap any track below to stream OST previews or your imported audio.",
          style = MaterialTheme.typography.bodySmall.copy(color = surfaceMuted),
          maxLines = 2
        )
      }
    }
    return
  }

  val gameAccent = gameAccentColor(current.game)
  val totalMs = playbackState.durationMs.coerceAtLeast(current.durationMs).coerceAtLeast(1000L)
  var isDragging by remember(current.id) { mutableStateOf(false) }
  var dragPos by remember(current.id) { mutableFloatStateOf(0f) }
  val sliderPos = (if (isDragging) dragPos else playbackState.positionMs.coerceIn(0L, totalMs).toFloat())
    .coerceIn(0f, totalMs.toFloat())

  Column(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(8.dp))
      .background(surfaceBg)
      .border(2.dp, gameAccent, RoundedCornerShape(8.dp))
      .padding(12.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp)
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      // Album Artwork
      Box(
        modifier = Modifier
          .size(68.dp)
          .clip(RoundedCornerShape(6.dp))
          .background(gameAccent.copy(alpha = 0.2f))
          .border(1.5.dp, gameAccent, RoundedCornerShape(6.dp)),
        contentAlignment = Alignment.Center
      ) {
        if (!current.artworkUrl.isNullOrBlank()) {
          AsyncImage(
            model = current.artworkUrl,
            contentDescription = "${current.albumTitle} cover art",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
          )
        } else {
          Icon(
            imageVector = if (current.isCustom) PersonaIcons.AudioFile else PersonaIcons.MusicNote,
            contentDescription = null,
            tint = gameAccent,
            modifier = Modifier.size(32.dp)
          )
        }
      }

      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(3.dp)
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          val badgeText = when {
            playbackState.resolvingTrackId == current.id -> "RESOLVING MP3..."
            current.sourceType == OstSourceType.KHINSIDER -> "KHINSIDER FULL"
            current.isCustom -> "CUSTOM AUDIO"
            current.isPreview -> "30S PREVIEW"
            else -> "FULL STREAM"
          }
          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(3.dp))
              .background(gameAccent.copy(alpha = 0.22f))
              .border(1.dp, gameAccent, RoundedCornerShape(3.dp))
              .padding(horizontal = 6.dp, vertical = 2.dp)
          ) {
            Text(
              text = "${current.version.shortLabelFor(current.game).uppercase()} • $badgeText",
              style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 9.5.sp,
                fontWeight = FontWeight.Black,
                color = surfaceText
              ),
              maxLines = 1
            )
          }

          if (playbackState.pausedByCeremony) {
            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(3.dp))
                .background(P4Accent.copy(alpha = 0.26f))
                .border(1.dp, P4Accent, RoundedCornerShape(3.dp))
                .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
              Text(
                text = "SCENE PAUSED",
                style = MaterialTheme.typography.labelSmall.copy(
                  fontSize = 9.5.sp,
                  fontWeight = FontWeight.Black,
                  color = surfaceText
                ),
                maxLines = 1
              )
            }
          }
        }

        Text(
          text = current.title,
          style = MaterialTheme.typography.titleMedium.copy(
            fontWeight = FontWeight.ExtraBold,
            fontSize = 16.sp,
            color = surfaceText
          ),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )

        Text(
          text = "${current.artist} • ${current.albumTitle}",
          style = MaterialTheme.typography.bodySmall.copy(
            fontSize = 12.sp,
            color = surfaceMuted
          ),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
      }

      Row(
        verticalAlignment = Alignment.CenterVertically
      ) {
        IconButton(
          onClick = { onAddToPlaylist(current) },
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag("now_playing_add_to_playlist_btn")
        ) {
          Icon(
            imageVector = PersonaIcons.PlaylistAdd,
            contentDescription = "Add current song to playlist",
            tint = gameAccent
          )
        }
        IconButton(
          onClick = { onDownloadTrack(current) },
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag("now_playing_download_btn")
        ) {
          when (currentDownloadState) {
            is OstDownloadState.Downloading -> {
              CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                strokeWidth = 2.dp,
                color = gameAccent
              )
            }
            is OstDownloadState.Downloaded -> {
              Icon(
                imageVector = PersonaIcons.DownloadDone,
                contentDescription = "Downloaded for offline playback",
                tint = gameAccent
              )
            }
            else -> {
              Icon(
                imageVector = PersonaIcons.Download,
                contentDescription = "Download MP3 for offline",
                tint = surfaceText
              )
            }
          }
        }
        IconButton(
          onClick = onStopPlayback,
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag("music_stop_btn")
        ) {
          Icon(
            imageVector = Icons.Default.Close,
            contentDescription = "Stop music playback",
            tint = surfaceMuted
          )
        }
      }
    }

    if (playbackState.errorMessage != null) {
      Text(
        text = playbackState.errorMessage,
        style = MaterialTheme.typography.bodySmall.copy(
          color = SeverDangerRed,
          fontWeight = FontWeight.Bold
        ),
        maxLines = 2
      )
    }

    // Seekbar + mm:ss labels
    Column(modifier = Modifier.fillMaxWidth()) {
      Slider(
        value = sliderPos,
        onValueChange = { value ->
          isDragging = true
          dragPos = value
        },
        onValueChangeFinished = {
          isDragging = false
          onSeekTo(dragPos.toLong())
        },
        valueRange = 0f..totalMs.toFloat(),
        colors = SliderDefaults.colors(
          thumbColor = gameAccent,
          activeTrackColor = gameAccent,
          inactiveTrackColor = surfaceMuted.copy(alpha = 0.3f)
        ),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("music_seek_slider")
      )
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = formatDurationMs(sliderPos.toLong()),
          style = MaterialTheme.typography.labelSmall.copy(
            color = surfaceMuted,
            fontWeight = FontWeight.Bold
          )
        )
        if (!current.externalTrackUrl.isNullOrBlank()) {
          Row(
            modifier = Modifier
              .clip(RoundedCornerShape(3.dp))
              .clickable(role = Role.Button) { onOpenExternalUrl(current.externalTrackUrl) }
              .padding(horizontal = 6.dp, vertical = 2.dp)
              .testTag("music_open_external_btn"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
          ) {
            Icon(
              imageVector = PersonaIcons.OpenInNew,
              contentDescription = "Open full track externally",
              tint = gameAccent,
              modifier = Modifier.size(13.dp)
            )
            Text(
              text = "FULL SONG LINK",
              style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold,
                color = gameAccent
              )
            )
          }
        }
        Text(
          text = formatDurationMs(totalMs),
          style = MaterialTheme.typography.labelSmall.copy(
            color = surfaceMuted,
            fontWeight = FontWeight.Bold
          )
        )
      }
    }

    // Transport Controls Row: Shuffle | Prev | Play/Pause | Next | Repeat
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceEvenly,
      verticalAlignment = Alignment.CenterVertically
    ) {
      IconButton(
        onClick = onToggleShuffle,
        modifier = Modifier
          .minimumInteractiveComponentSize()
          .testTag("music_shuffle_btn")
      ) {
        Icon(
          imageVector = PersonaIcons.Shuffle,
          contentDescription = if (playbackState.shuffleEnabled) "Shuffle on" else "Shuffle off",
          tint = if (playbackState.shuffleEnabled) gameAccent else surfaceMuted
        )
      }

      IconButton(
        onClick = onSkipPrevious,
        modifier = Modifier
          .minimumInteractiveComponentSize()
          .testTag("music_prev_btn")
      ) {
        Icon(
          imageVector = PersonaIcons.SkipPrevious,
          contentDescription = "Previous track",
          tint = surfaceText,
          modifier = Modifier.size(28.dp)
        )
      }

      val playButtonBg = gameAccent
      val playButtonFg = if (current.game == PersonaThemeMode.P5) Color.White else Color.Black
      Box(
        modifier = Modifier
          .size(54.dp)
          .clip(CircleShape)
          .background(playButtonBg)
          .border(2.dp, surfaceBorder, CircleShape)
          .clickable(role = Role.Button, onClick = onTogglePlayPause)
          .minimumInteractiveComponentSize()
          .testTag("music_play_pause_btn"),
        contentAlignment = Alignment.Center
      ) {
        if (playbackState.isBuffering) {
          CircularProgressIndicator(
            modifier = Modifier.size(22.dp),
            strokeWidth = 2.5.dp,
            color = playButtonFg
          )
        } else {
          Icon(
            imageVector = if (playbackState.isPlaying) PersonaIcons.Pause else Icons.Default.PlayArrow,
            contentDescription = if (playbackState.isPlaying) "Pause" else "Play",
            tint = playButtonFg,
            modifier = Modifier.size(30.dp)
          )
        }
      }

      IconButton(
        onClick = onSkipNext,
        modifier = Modifier
          .minimumInteractiveComponentSize()
          .testTag("music_next_btn")
      ) {
        Icon(
          imageVector = PersonaIcons.SkipNext,
          contentDescription = "Next track",
          tint = surfaceText,
          modifier = Modifier.size(28.dp)
        )
      }

      IconButton(
        onClick = onCycleRepeat,
        modifier = Modifier
          .minimumInteractiveComponentSize()
          .testTag("music_repeat_btn")
      ) {
        val repeatIcon = if (playbackState.repeatMode == OstRepeatMode.ONE) {
          PersonaIcons.RepeatOne
        } else {
          PersonaIcons.Repeat
        }
        val repeatTint = if (playbackState.repeatMode == OstRepeatMode.OFF) {
          surfaceMuted
        } else {
          gameAccent
        }
        Icon(
          imageVector = repeatIcon,
          contentDescription = "Loop mode: ${playbackState.repeatMode.name}",
          tint = repeatTint
        )
      }
    }
  }
}

@Composable
private fun OstTrackRowCard(
  index: Int,
  track: OstTrack,
  isCurrent: Boolean,
  isPlaying: Boolean,
  isResolving: Boolean,
  downloadState: OstDownloadState,
  surfaceBg: Color,
  surfaceBorder: Color,
  surfaceText: Color,
  surfaceMuted: Color,
  onClick: () -> Unit,
  onAddToPlaylist: () -> Unit,
  onDownloadClick: () -> Unit,
  onRemoveTrack: (() -> Unit)?,
  removeContentDescription: String = "Delete track"
) {
  val accent = gameAccentColor(track.game)
  val borderColor = if (isCurrent) accent else surfaceBorder.copy(alpha = 0.45f)
  val cardBg = if (isCurrent) accent.copy(alpha = 0.14f) else surfaceBg

  Row(
    modifier = Modifier
      .fillMaxWidth()
      .heightIn(min = 66.dp)
      .clip(RoundedCornerShape(6.dp))
      .background(cardBg)
      .border(if (isCurrent) 2.dp else 1.dp, borderColor, RoundedCornerShape(6.dp))
      .clickable(role = Role.Button, onClick = onClick)
      .minimumInteractiveComponentSize()
      .padding(start = 10.dp, end = 4.dp, top = 8.dp, bottom = 8.dp)
      .testTag("music_track_row_${track.id}"),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(8.dp)
  ) {
    // Track index / playing / resolving indicator
    Box(
      modifier = Modifier.width(24.dp),
      contentAlignment = Alignment.Center
    ) {
      when {
        isResolving -> {
          CircularProgressIndicator(
            modifier = Modifier.size(18.dp),
            strokeWidth = 2.dp,
            color = accent
          )
        }
        isCurrent -> {
          Icon(
            imageVector = if (isPlaying) PersonaIcons.GraphicEq else PersonaIcons.VolumeUp,
            contentDescription = "Active track",
            tint = accent,
            modifier = Modifier.size(20.dp)
          )
        }
        else -> {
          Text(
            text = (track.trackNumber.takeIf { it > 0 } ?: index).toString().padStart(2, '0'),
            style = MaterialTheme.typography.labelMedium.copy(
              fontWeight = FontWeight.Bold,
              fontSize = 11.5.sp,
              color = surfaceMuted
            )
          )
        }
      }
    }

    // Small artwork
    Box(
      modifier = Modifier
        .size(42.dp)
        .clip(RoundedCornerShape(4.dp))
        .background(accent.copy(alpha = 0.18f))
        .border(1.dp, accent.copy(alpha = 0.6f), RoundedCornerShape(4.dp)),
      contentAlignment = Alignment.Center
    ) {
      if (!track.artworkUrl.isNullOrBlank()) {
        AsyncImage(
          model = track.artworkUrl,
          contentDescription = track.albumTitle,
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize()
        )
      } else {
        Icon(
          imageVector = if (track.isCustom) PersonaIcons.AudioFile else PersonaIcons.MusicNote,
          contentDescription = null,
          tint = accent,
          modifier = Modifier.size(20.dp)
        )
      }
    }

    Column(
      modifier = Modifier.weight(1f),
      verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
      Text(
        text = track.title,
        style = MaterialTheme.typography.titleSmall.copy(
          fontWeight = if (isCurrent) FontWeight.Black else FontWeight.Bold,
          fontSize = 13.5.sp,
          color = if (isCurrent) accent else surfaceText
        ),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
      ) {
        Text(
          text = when {
            isResolving -> "Fetching full MP3 stream..."
            downloadState is OstDownloadState.Downloading -> "Downloading ${downloadState.progressPercent}%..."
            else -> "${track.artist} • ${if (track.durationMs > 0L) formatDurationMs(track.durationMs) else "MP3"}"
          },
          style = MaterialTheme.typography.bodySmall.copy(
            fontSize = 11.sp,
            color = if (isResolving || downloadState is OstDownloadState.Downloading) accent else surfaceMuted
          ),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f, fill = false)
        )
        if (downloadState is OstDownloadState.Downloaded) {
          Text(
            text = "OFFLINE",
            style = MaterialTheme.typography.labelSmall.copy(
              fontSize = 8.5.sp,
              fontWeight = FontWeight.Black,
              color = accent
            ),
            modifier = Modifier
              .clip(RoundedCornerShape(3.dp))
              .background(accent.copy(alpha = 0.18f))
              .padding(horizontal = 4.dp, vertical = 1.dp)
          )
        }
      }
    }

    IconButton(
      onClick = onAddToPlaylist,
      modifier = Modifier
        .minimumInteractiveComponentSize()
        .testTag("music_add_to_playlist_${track.id}")
    ) {
      Icon(
        imageVector = PersonaIcons.PlaylistAdd,
        contentDescription = "Add ${track.title} to playlist",
        tint = accent,
        modifier = Modifier.size(20.dp)
      )
    }

    IconButton(
      onClick = onDownloadClick,
      modifier = Modifier
        .minimumInteractiveComponentSize()
        .testTag("music_download_${track.id}")
    ) {
      when (downloadState) {
        is OstDownloadState.Downloading -> {
          CircularProgressIndicator(
            modifier = Modifier.size(18.dp),
            strokeWidth = 2.dp,
            color = accent
          )
        }
        is OstDownloadState.Downloaded -> {
          Icon(
            imageVector = PersonaIcons.DownloadDone,
            contentDescription = "Saved offline",
            tint = accent,
            modifier = Modifier.size(20.dp)
          )
        }
        else -> {
          Icon(
            imageVector = PersonaIcons.Download,
            contentDescription = "Download MP3 to device",
            tint = surfaceMuted,
            modifier = Modifier.size(20.dp)
          )
        }
      }
    }

    if (onRemoveTrack != null) {
      IconButton(
        onClick = onRemoveTrack,
        modifier = Modifier
          .minimumInteractiveComponentSize()
          .testTag("music_remove_track_${track.id}")
      ) {
        Icon(
          imageVector = PersonaIcons.DeleteOutline,
          contentDescription = removeContentDescription,
          tint = SeverDangerRed,
          modifier = Modifier.size(19.dp)
        )
      }
    }
  }
}

@Composable
private fun KhinsiderAlbumBrowserDialog(
  game: PersonaThemeMode,
  version: OstVersionTier,
  activeAlbum: OstAlbumSummary?,
  variants: List<OstAlbumSummary>,
  searchResults: List<OstAlbumSummary>,
  isSearching: Boolean,
  initialQuery: String,
  activeSource: OstSourceType,
  onSearchAlbums: (String) -> Unit,
  onSelectAlbum: (OstAlbumSummary) -> Unit,
  onSwitchToItunesFallback: () -> Unit,
  onRetryKhinsider: () -> Unit,
  onDismiss: () -> Unit
) {
  val palette = LocalPersonaPalette.current
  var query by remember(initialQuery) { mutableStateOf(initialQuery) }
  val displayedAlbums = remember(searchResults, variants) {
    if (searchResults.isNotEmpty()) searchResults else variants
  }

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = palette.dialogueBg,
    titleContentColor = palette.dialogueText,
    textContentColor = palette.dialogueText,
    title = {
      Text(
        text = "KHINSIDER OST ALBUMS",
        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black)
      )
    },
    text = {
      Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        Text(
          text = "Browse or search KHInsider soundtracks for ${version.shortLabelFor(game)}, or switch to 30s iTunes previews.",
          style = MaterialTheme.typography.bodySmall
        )

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text("Search KHInsider") },
            singleLine = true,
            modifier = Modifier
              .weight(1f)
              .testTag("khinsider_album_search_input")
          )
          Button(
            onClick = { onSearchAlbums(query) },
            enabled = query.isNotBlank() && !isSearching,
            colors = ButtonDefaults.buttonColors(
              containerColor = palette.accentMain,
              contentColor = palette.onAccent
            ),
            modifier = Modifier
              .heightIn(min = 48.dp)
              .testTag("khinsider_album_search_btn")
          ) {
            if (isSearching) {
              CircularProgressIndicator(
                modifier = Modifier.size(16.dp),
                strokeWidth = 2.dp,
                color = palette.onAccent
              )
            } else {
              Text("GO", fontWeight = FontWeight.Black)
            }
          }
        }

        if (displayedAlbums.isEmpty()) {
          Text(
            text = "No KHInsider albums loaded yet. Tap GO to search downloads.khinsider.com.",
            style = MaterialTheme.typography.bodySmall,
            color = palette.textMuted
          )
        } else {
          LazyColumn(
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(max = 260.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            itemsIndexed(displayedAlbums, key = { _, item -> item.slug }) { _, album ->
              val isCurrent = activeAlbum?.slug == album.slug && activeSource == OstSourceType.KHINSIDER
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(6.dp))
                  .background(
                    if (isCurrent) palette.accentMain.copy(alpha = 0.16f) else Color.Transparent
                  )
                  .border(
                    width = if (isCurrent) 2.dp else 1.dp,
                    color = if (isCurrent) palette.accentMain else palette.dialogueBorder.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(6.dp)
                  )
                  .clickable(role = Role.Button) { onSelectAlbum(album) }
                  .padding(horizontal = 10.dp, vertical = 8.dp)
                  .testTag("khinsider_album_option_${album.slug}"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
              ) {
                Box(
                  modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(palette.accentMain.copy(alpha = 0.16f)),
                  contentAlignment = Alignment.Center
                ) {
                  if (!album.artworkUrl.isNullOrBlank()) {
                    AsyncImage(
                      model = album.artworkUrl,
                      contentDescription = album.title,
                      contentScale = ContentScale.Crop,
                      modifier = Modifier.fillMaxSize()
                    )
                  } else {
                    Icon(
                      imageVector = PersonaIcons.LibraryMusic,
                      contentDescription = null,
                      tint = palette.accentMain,
                      modifier = Modifier.size(20.dp)
                    )
                  }
                }
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = album.title,
                    style = MaterialTheme.typography.labelLarge.copy(
                      fontWeight = if (isCurrent) FontWeight.Black else FontWeight.Bold
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                  )
                  if (album.subtitle.isNotBlank()) {
                    Text(
                      text = album.subtitle,
                      style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                      color = palette.textMuted,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis
                    )
                  }
                }
              }
            }
          }
        }

        HorizontalDivider()

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          OutlinedButton(
            onClick = onRetryKhinsider,
            modifier = Modifier.weight(1f)
          ) {
            Text("AUTO-MATCH OST", fontSize = 11.sp, fontWeight = FontWeight.Bold)
          }
          OutlinedButton(
            onClick = onSwitchToItunesFallback,
            modifier = Modifier.weight(1f)
          ) {
            Text("30S PREVIEW API", fontSize = 11.sp, fontWeight = FontWeight.Bold)
          }
        }
      }
    },
    confirmButton = {
      TextButton(onClick = onDismiss) {
        Text("CLOSE")
      }
    }
  )
}

@Composable
private fun AddCustomOstTrackDialog(
  defaultGame: PersonaThemeMode,
  defaultVersion: OstVersionTier,
  onDismiss: () -> Unit,
  onPickLocalAudio: (Uri, String, String, PersonaThemeMode, OstVersionTier) -> Unit,
  onSubmitStreamUrl: (String, String, String, PersonaThemeMode, OstVersionTier) -> Unit
) {
  val palette = LocalPersonaPalette.current
  var title by remember { mutableStateOf("") }
  var artist by remember { mutableStateOf("Atlus Sound Team") }
  var streamUrl by remember { mutableStateOf("") }
  var chosenGame by remember { mutableStateOf(defaultGame) }
  var chosenVersion by remember { mutableStateOf(defaultVersion) }

  val audioFilePicker = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.OpenDocument()
  ) { uri ->
    if (uri != null) {
      onPickLocalAudio(uri, title, artist, chosenGame, chosenVersion)
    }
  }

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = palette.dialogueBg,
    titleContentColor = palette.dialogueText,
    textContentColor = palette.dialogueText,
    title = {
      Text(
        text = "ADD FULL OST TRACK",
        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black)
      )
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
          text = "Assign a local audio file from your phone or paste a direct MP3/M4A stream URL into any OST section.",
          style = MaterialTheme.typography.bodySmall
        )

        OutlinedTextField(
          value = title,
          onValueChange = { title = it },
          label = { Text("Track Title (optional for local files)") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("custom_ost_title_input")
        )

        OutlinedTextField(
          value = artist,
          onValueChange = { artist = it },
          label = { Text("Artist") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("custom_ost_artist_input")
        )

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          listOf(PersonaThemeMode.P5, PersonaThemeMode.P4, PersonaThemeMode.P3).forEach { game ->
            val selected = chosenGame == game
            Box(
              modifier = Modifier
                .weight(1f)
                .heightIn(min = 40.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(if (selected) gameAccentColor(game) else Color.Transparent)
                .border(1.dp, palette.dialogueBorder, RoundedCornerShape(4.dp))
                .clickable { chosenGame = game },
              contentAlignment = Alignment.Center
            ) {
              Text(
                text = game.key.uppercase(),
                fontWeight = FontWeight.Black,
                fontSize = 12.sp,
                color = if (selected && game != PersonaThemeMode.P5) Color.Black else if (selected) Color.White else palette.dialogueText
              )
            }
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          OstVersionTier.entries.forEach { tier ->
            val selected = chosenVersion == tier
            Box(
              modifier = Modifier
                .weight(1f)
                .heightIn(min = 40.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(if (selected) palette.accentMain else Color.Transparent)
                .border(1.dp, palette.dialogueBorder, RoundedCornerShape(4.dp))
                .clickable { chosenVersion = tier },
              contentAlignment = Alignment.Center
            ) {
              Text(
                text = tier.shortLabelFor(chosenGame),
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                color = if (selected) palette.onAccent else palette.dialogueText,
                maxLines = 1
              )
            }
          }
        }

        Button(
          onClick = { audioFilePicker.launch(arrayOf("audio/*")) },
          colors = ButtonDefaults.buttonColors(
            containerColor = palette.accentMain,
            contentColor = palette.onAccent
          ),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("custom_ost_pick_file_btn")
        ) {
          Icon(imageVector = PersonaIcons.AudioFile, contentDescription = null)
          Spacer(modifier = Modifier.width(6.dp))
          Text("PICK AUDIO FILE FROM DEVICE", fontWeight = FontWeight.Bold)
        }

        HorizontalDivider()

        OutlinedTextField(
          value = streamUrl,
          onValueChange = { streamUrl = it },
          label = { Text("Or Paste Direct Audio URL (https://...)") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("custom_ost_url_input")
        )
      }
    },
    confirmButton = {
      Button(
        onClick = {
          onSubmitStreamUrl(
            title.ifBlank { "Custom OST Track" },
            artist,
            streamUrl,
            chosenGame,
            chosenVersion
          )
        },
        enabled = streamUrl.isNotBlank(),
        modifier = Modifier.testTag("custom_ost_save_url_btn")
      ) {
        Text("ADD URL")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text("CANCEL")
      }
    }
  )
}

internal fun gameAccentColor(game: PersonaThemeMode): Color = when (game) {
  PersonaThemeMode.P5 -> P5Accent
  PersonaThemeMode.P4 -> P4Accent
  PersonaThemeMode.P3 -> P3Accent
}

internal fun formatDurationMs(ms: Long): String {
  val totalSec = (ms / 1000L).coerceAtLeast(0L)
  val min = totalSec / 60L
  val sec = totalSec % 60L
  return "$min:${sec.toString().padStart(2, '0')}"
}

private fun resolveUriDisplayName(context: android.content.Context, uri: Uri): String? {
  return try {
    context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
      if (cursor.moveToFirst()) {
        val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
        if (idx >= 0) cursor.getString(idx) else null
      } else null
    }
  } catch (_: Exception) {
    null
  }
}
