package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.OfflineOstRecord
import com.example.model.OstLibrarySection
import com.example.model.OstPlaylist
import com.example.model.OstTrack
import com.example.ui.theme.LocalPersonaPalette
import com.example.ui.theme.PersonaIcons
import com.example.ui.theme.SeverDangerRed
import java.util.Locale

@Composable
fun BackgroundAudioStatusBar(
  enabled: Boolean,
  surfaceBg: Color,
  surfaceBorder: Color,
  surfaceText: Color,
  surfaceMuted: Color,
  onToggle: (Boolean) -> Unit
) {
  val palette = LocalPersonaPalette.current
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(6.dp))
      .background(surfaceBg)
      .border(1.2.dp, if (enabled) palette.accentMain.copy(alpha = 0.8f) else surfaceBorder.copy(alpha = 0.45f), RoundedCornerShape(6.dp))
      .clickable(role = Role.Switch) { onToggle(!enabled) }
      .padding(horizontal = 10.dp, vertical = 6.dp)
      .testTag("music_background_audio_bar"),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(8.dp)
  ) {
    Icon(
      imageVector = PersonaIcons.Headphones,
      contentDescription = null,
      tint = if (enabled) palette.accentMain else surfaceMuted,
      modifier = Modifier.size(20.dp)
    )
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = if (enabled) "BACKGROUND AUDIO: ON" else "BACKGROUND AUDIO: OFF",
        style = MaterialTheme.typography.labelMedium.copy(
          fontWeight = FontWeight.Black,
          fontSize = 11.5.sp,
          color = surfaceText
        ),
        maxLines = 1
      )
      Text(
        text = if (enabled) {
          "Keeps playing with lock-screen & notification controls."
        } else {
          "Pauses automatically when you leave the app."
        },
        style = MaterialTheme.typography.bodySmall.copy(
          fontSize = 10.5.sp,
          color = surfaceMuted
        ),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
    }
    Switch(
      checked = enabled,
      onCheckedChange = onToggle,
      colors = SwitchDefaults.colors(
        checkedThumbColor = palette.onAccent,
        checkedTrackColor = palette.accentMain,
        uncheckedThumbColor = surfaceMuted,
        uncheckedTrackColor = surfaceBorder.copy(alpha = 0.25f)
      ),
      modifier = Modifier.testTag("music_background_audio_toggle")
    )
  }
}

@Composable
fun MusicLibrarySectionBar(
  selectedSection: OstLibrarySection,
  playlistCount: Int,
  offlineCount: Int,
  customCount: Int,
  surfaceBg: Color,
  surfaceBorder: Color,
  surfaceText: Color,
  onSelectSection: (OstLibrarySection) -> Unit
) {
  val palette = LocalPersonaPalette.current
  LazyRow(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(6.dp)
  ) {
    items(OstLibrarySection.entries) { section ->
      val selected = selectedSection == section
      val badgeCount = when (section) {
        OstLibrarySection.ALL_OST -> null
        OstLibrarySection.PLAYLISTS -> playlistCount
        OstLibrarySection.OFFLINE -> offlineCount
        OstLibrarySection.MY_TRACKS -> customCount
      }
      val label = if (badgeCount != null) "${section.label} ($badgeCount)" else section.label
      val icon = when (section) {
        OstLibrarySection.ALL_OST -> PersonaIcons.MusicNote
        OstLibrarySection.PLAYLISTS -> PersonaIcons.QueueMusic
        OstLibrarySection.OFFLINE -> PersonaIcons.DownloadDone
        OstLibrarySection.MY_TRACKS -> PersonaIcons.LibraryMusic
      }
      Row(
        modifier = Modifier
          .heightIn(min = 48.dp)
          .clip(RoundedCornerShape(5.dp))
          .background(if (selected) palette.accentMain else surfaceBg)
          .border(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) palette.accentMain else surfaceBorder.copy(alpha = 0.55f),
            shape = RoundedCornerShape(5.dp)
          )
          .clickable(role = Role.Tab) { onSelectSection(section) }
          .minimumInteractiveComponentSize()
          .padding(horizontal = 11.dp, vertical = 8.dp)
          .testTag("music_library_section_${section.name.lowercase()}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = if (selected) palette.onAccent else palette.accentMain,
          modifier = Modifier.size(16.dp)
        )
        Text(
          text = label,
          style = MaterialTheme.typography.labelMedium.copy(
            fontWeight = FontWeight.Black,
            fontSize = 11.5.sp,
            color = if (selected) palette.onAccent else surfaceText
          ),
          maxLines = 1
        )
      }
    }
  }
}

@Composable
fun PlaylistSummaryCard(
  playlist: OstPlaylist,
  surfaceBg: Color,
  surfaceBorder: Color,
  surfaceText: Color,
  surfaceMuted: Color,
  onOpen: () -> Unit,
  onPlay: () -> Unit,
  onShufflePlay: () -> Unit,
  onRename: () -> Unit,
  onDelete: () -> Unit
) {
  val palette = LocalPersonaPalette.current
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(6.dp))
      .background(surfaceBg)
      .border(1.5.dp, surfaceBorder.copy(alpha = 0.65f), RoundedCornerShape(6.dp))
      .clickable(role = Role.Button, onClick = onOpen)
      .padding(12.dp)
      .testTag("music_playlist_card_${playlist.id}"),
    verticalArrangement = Arrangement.spacedBy(8.dp)
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      Box(
        modifier = Modifier
          .size(44.dp)
          .clip(RoundedCornerShape(6.dp))
          .background(palette.accentMain.copy(alpha = 0.18f))
          .border(1.dp, palette.accentMain, RoundedCornerShape(6.dp)),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          imageVector = PersonaIcons.QueueMusic,
          contentDescription = null,
          tint = palette.accentMain,
          modifier = Modifier.size(22.dp)
        )
      }
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = playlist.name,
          style = MaterialTheme.typography.titleMedium.copy(
            fontWeight = FontWeight.ExtraBold,
            fontSize = 15.sp,
            color = surfaceText
          ),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
        val totalMs = playlist.tracks.sumOf { it.durationMs.coerceAtLeast(0L) }
        val durationNote = if (totalMs > 0L) {
          val totalMin = (totalMs / 60_000L).coerceAtLeast(1L)
          " • ~${totalMin}m"
        } else ""
        Text(
          text = "${playlist.tracks.size} track(s)$durationNote",
          style = MaterialTheme.typography.bodySmall.copy(
            fontSize = 11.5.sp,
            color = surfaceMuted
          ),
          maxLines = 1
        )
      }
      IconButton(
        onClick = onRename,
        modifier = Modifier
          .minimumInteractiveComponentSize()
          .testTag("music_playlist_rename_${playlist.id}")
      ) {
        Icon(
          imageVector = PersonaIcons.Edit,
          contentDescription = "Rename playlist",
          tint = surfaceMuted,
          modifier = Modifier.size(19.dp)
        )
      }
      IconButton(
        onClick = onDelete,
        modifier = Modifier
          .minimumInteractiveComponentSize()
          .testTag("music_playlist_delete_${playlist.id}")
      ) {
        Icon(
          imageVector = PersonaIcons.DeleteOutline,
          contentDescription = "Delete playlist",
          tint = SeverDangerRed,
          modifier = Modifier.size(20.dp)
        )
      }
    }

    if (playlist.tracks.isNotEmpty()) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        Button(
          onClick = onPlay,
          colors = ButtonDefaults.buttonColors(
            containerColor = palette.accentMain,
            contentColor = palette.onAccent
          ),
          contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
          modifier = Modifier
            .weight(1f)
            .heightIn(min = 48.dp)
            .testTag("music_playlist_play_${playlist.id}")
        ) {
          Icon(imageVector = Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text("PLAY", fontWeight = FontWeight.Black, fontSize = 12.sp)
        }
        OutlinedButton(
          onClick = onShufflePlay,
          contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
          modifier = Modifier
            .weight(1f)
            .heightIn(min = 48.dp)
            .testTag("music_playlist_shuffle_${playlist.id}")
        ) {
          Icon(imageVector = PersonaIcons.Shuffle, contentDescription = null, tint = palette.accentMain, modifier = Modifier.size(17.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text("SHUFFLE", fontWeight = FontWeight.Black, fontSize = 12.sp, color = surfaceText)
        }
      }
    }
  }
}

@Composable
fun PlaylistDetailHeaderCard(
  playlist: OstPlaylist,
  surfaceBg: Color,
  surfaceBorder: Color,
  surfaceText: Color,
  surfaceMuted: Color,
  onBack: () -> Unit,
  onPlayAll: () -> Unit,
  onShufflePlay: () -> Unit,
  onDownloadAll: () -> Unit,
  onRename: () -> Unit,
  onDelete: () -> Unit
) {
  val palette = LocalPersonaPalette.current
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(6.dp))
      .background(surfaceBg)
      .border(1.5.dp, palette.accentMain, RoundedCornerShape(6.dp))
      .padding(10.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp)
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
      IconButton(
        onClick = onBack,
        modifier = Modifier
          .minimumInteractiveComponentSize()
          .testTag("playlist_back_btn")
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Filled.ArrowBack,
          contentDescription = "Back to playlists",
          tint = palette.accentMain
        )
      }
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = playlist.name,
          style = MaterialTheme.typography.titleMedium.copy(
            fontWeight = FontWeight.Black,
            fontSize = 16.sp,
            color = surfaceText
          ),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
        Text(
          text = "${playlist.tracks.size} track(s) in playlist",
          style = MaterialTheme.typography.bodySmall.copy(
            fontSize = 11.5.sp,
            color = surfaceMuted
          )
        )
      }
      IconButton(
        onClick = onRename,
        modifier = Modifier.minimumInteractiveComponentSize()
      ) {
        Icon(
          imageVector = PersonaIcons.Edit,
          contentDescription = "Rename playlist",
          tint = surfaceMuted
        )
      }
      IconButton(
        onClick = onDelete,
        modifier = Modifier.minimumInteractiveComponentSize()
      ) {
        Icon(
          imageVector = PersonaIcons.DeleteOutline,
          contentDescription = "Delete playlist",
          tint = SeverDangerRed
        )
      }
    }

    if (playlist.tracks.isNotEmpty()) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
      ) {
        Button(
          onClick = onPlayAll,
          colors = ButtonDefaults.buttonColors(
            containerColor = palette.accentMain,
            contentColor = palette.onAccent
          ),
          contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
          modifier = Modifier
            .weight(1f)
            .heightIn(min = 48.dp)
            .testTag("playlist_play_all_btn")
        ) {
          Icon(imageVector = Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(3.dp))
          Text("PLAY", fontWeight = FontWeight.Black, fontSize = 11.sp)
        }
        OutlinedButton(
          onClick = onShufflePlay,
          contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
          modifier = Modifier
            .weight(1f)
            .heightIn(min = 48.dp)
            .testTag("playlist_shuffle_btn")
        ) {
          Icon(imageVector = PersonaIcons.Shuffle, contentDescription = null, tint = palette.accentMain, modifier = Modifier.size(15.dp))
          Spacer(modifier = Modifier.width(3.dp))
          Text("SHUFFLE", fontWeight = FontWeight.Black, fontSize = 11.sp, color = surfaceText)
        }
        OutlinedButton(
          onClick = onDownloadAll,
          contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
          modifier = Modifier
            .weight(1f)
            .heightIn(min = 48.dp)
            .testTag("playlist_download_all_btn")
        ) {
          Icon(imageVector = PersonaIcons.Download, contentDescription = null, tint = palette.accentMain, modifier = Modifier.size(15.dp))
          Spacer(modifier = Modifier.width(3.dp))
          Text("OFFLINE", fontWeight = FontWeight.Black, fontSize = 11.sp, color = surfaceText)
        }
      }
    }
  }
}

@Composable
fun OfflineLibrarySummaryCard(
  records: List<OfflineOstRecord>,
  surfaceBg: Color,
  surfaceBorder: Color,
  surfaceText: Color,
  surfaceMuted: Color,
  onPlayAll: () -> Unit,
  onShufflePlay: () -> Unit
) {
  val palette = LocalPersonaPalette.current
  val totalBytes = remember(records) { records.sumOf { it.sizeBytes } }
  val totalMbLabel = remember(totalBytes) {
    String.format(Locale.US, "%.1f MB", totalBytes / (1024.0 * 1024.0))
  }

  Column(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(6.dp))
      .background(surfaceBg)
      .border(1.5.dp, surfaceBorder.copy(alpha = 0.7f), RoundedCornerShape(6.dp))
      .padding(12.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp)
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      Icon(
        imageVector = PersonaIcons.DownloadDone,
        contentDescription = null,
        tint = palette.accentMain,
        modifier = Modifier.size(24.dp)
      )
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = "OFFLINE MP3 LIBRARY (${records.size})",
          style = MaterialTheme.typography.titleSmall.copy(
            fontWeight = FontWeight.Black,
            fontSize = 13.5.sp,
            color = surfaceText
          )
        )
        Text(
          text = if (records.isEmpty()) {
            "Tap the download icon on any OST track to save MP3s for offline listening."
          } else {
            "$totalMbLabel stored on device (also copied to Downloads/SLink OST)."
          },
          style = MaterialTheme.typography.bodySmall.copy(
            fontSize = 11.sp,
            color = surfaceMuted
          )
        )
      }
    }

    if (records.isNotEmpty()) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        Button(
          onClick = onPlayAll,
          colors = ButtonDefaults.buttonColors(
            containerColor = palette.accentMain,
            contentColor = palette.onAccent
          ),
          modifier = Modifier
            .weight(1f)
            .heightIn(min = 48.dp)
            .testTag("offline_play_all_btn")
        ) {
          Icon(imageVector = Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text("PLAY OFFLINE", fontWeight = FontWeight.Black, fontSize = 12.sp)
        }
        OutlinedButton(
          onClick = onShufflePlay,
          modifier = Modifier
            .weight(1f)
            .heightIn(min = 48.dp)
            .testTag("offline_shuffle_btn")
        ) {
          Icon(imageVector = PersonaIcons.Shuffle, contentDescription = null, tint = palette.accentMain, modifier = Modifier.size(17.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text("SHUFFLE", fontWeight = FontWeight.Black, fontSize = 12.sp, color = surfaceText)
        }
      }
    }
  }
}

@Composable
fun AddToPlaylistDialog(
  track: OstTrack,
  playlists: List<OstPlaylist>,
  onAddToExisting: (String) -> Unit,
  onCreateAndAdd: (String) -> Unit,
  onDismiss: () -> Unit
) {
  val palette = LocalPersonaPalette.current
  var newPlaylistName by remember { mutableStateOf("") }

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = palette.dialogueBg,
    titleContentColor = palette.dialogueText,
    textContentColor = palette.dialogueText,
    title = {
      Text(
        text = "ADD TO PLAYLIST",
        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black)
      )
    },
    text = {
      Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        Text(
          text = track.title,
          style = MaterialTheme.typography.labelLarge.copy(
            fontWeight = FontWeight.ExtraBold,
            color = palette.accentMain
          ),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          OutlinedTextField(
            value = newPlaylistName,
            onValueChange = { newPlaylistName = it },
            label = { Text("New playlist name") },
            singleLine = true,
            modifier = Modifier
              .weight(1f)
              .testTag("add_to_playlist_new_name_input")
          )
          Button(
            onClick = {
              val clean = newPlaylistName.trim()
              if (clean.isNotEmpty()) {
                onCreateAndAdd(clean)
              }
            },
            enabled = newPlaylistName.isNotBlank(),
            colors = ButtonDefaults.buttonColors(
              containerColor = palette.accentMain,
              contentColor = palette.onAccent
            ),
            modifier = Modifier
              .heightIn(min = 48.dp)
              .testTag("add_to_playlist_create_btn")
          ) {
            Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(3.dp))
            Text("NEW", fontWeight = FontWeight.Black, fontSize = 11.sp)
          }
        }

        HorizontalDivider()

        if (playlists.isEmpty()) {
          Text(
            text = "No playlists yet. Enter a name above and tap NEW to create one with this song.",
            style = MaterialTheme.typography.bodySmall,
            color = palette.textMuted
          )
        } else {
          LazyColumn(
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(max = 240.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            items(playlists, key = { it.id }) { pl ->
              val alreadyIn = pl.tracks.any { it.id == track.id }
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .heightIn(min = 48.dp)
                  .clip(RoundedCornerShape(6.dp))
                  .background(
                    if (alreadyIn) palette.accentMain.copy(alpha = 0.14f) else Color.Transparent
                  )
                  .border(
                    width = 1.dp,
                    color = if (alreadyIn) palette.accentMain else palette.dialogueBorder.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(6.dp)
                  )
                  .clickable(enabled = !alreadyIn, role = Role.Button) {
                    onAddToExisting(pl.id)
                  }
                  .padding(horizontal = 10.dp, vertical = 8.dp)
                  .testTag("add_to_playlist_option_${pl.id}"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
              ) {
                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                  Text(
                    text = pl.name,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                  )
                  Text(
                    text = "${pl.tracks.size} track(s)",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                    color = palette.textMuted
                  )
                }
                if (alreadyIn) {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                  ) {
                    Icon(
                      imageVector = Icons.Default.Check,
                      contentDescription = "Already in playlist",
                      tint = palette.accentMain,
                      modifier = Modifier.size(16.dp)
                    )
                    Text(
                      text = "ADDED",
                      style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Black,
                        color = palette.accentMain
                      )
                    )
                  }
                } else {
                  Text(
                    text = "+ ADD",
                    style = MaterialTheme.typography.labelMedium.copy(
                      fontWeight = FontWeight.Black,
                      color = palette.accentMain
                    )
                  )
                }
              }
            }
          }
        }
      }
    },
    confirmButton = {
      TextButton(onClick = onDismiss) {
        Text("DONE")
      }
    }
  )
}

@Composable
fun CreateOrRenamePlaylistDialog(
  title: String,
  confirmLabel: String,
  initialName: String = "",
  onConfirm: (String) -> Unit,
  onDismiss: () -> Unit
) {
  val palette = LocalPersonaPalette.current
  var name by remember(initialName) { mutableStateOf(initialName) }

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = palette.dialogueBg,
    titleContentColor = palette.dialogueText,
    textContentColor = palette.dialogueText,
    title = {
      Text(
        text = title,
        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black)
      )
    },
    text = {
      OutlinedTextField(
        value = name,
        onValueChange = { name = it },
        label = { Text("Playlist Name") },
        singleLine = true,
        modifier = Modifier
          .fillMaxWidth()
          .testTag("playlist_name_input")
      )
    },
    confirmButton = {
      Button(
        onClick = { onConfirm(name.trim()) },
        enabled = name.isNotBlank(),
        colors = ButtonDefaults.buttonColors(
          containerColor = palette.accentMain,
          contentColor = palette.onAccent
        ),
        modifier = Modifier.testTag("playlist_name_confirm_btn")
      ) {
        Text(confirmLabel, fontWeight = FontWeight.Black)
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text("CANCEL")
      }
    }
  )
}
