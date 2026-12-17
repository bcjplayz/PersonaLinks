package com.example.data

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import com.example.model.OfflineOstRecord
import com.example.model.OstDownloadState
import com.example.model.OstPlaylist
import com.example.model.OstSourceType
import com.example.model.OstTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

class OstLibraryManager(
  context: Context,
  private val appPreferences: AppPreferences,
  private val ostCatalogRepository: OstCatalogRepository
) {
  private val appContext = context.applicationContext
  private val ioScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
  private val downloadMutex = Mutex()
  private val playlistMutex = Mutex()

  private val offlineDir: File by lazy {
    File(appContext.filesDir, OFFLINE_DIR_NAME).apply {
      if (!exists()) mkdirs()
    }
  }

  private val downloadClient: OkHttpClient by lazy {
    OkHttpClient.Builder()
      .connectTimeout(16, TimeUnit.SECONDS)
      .readTimeout(45, TimeUnit.SECONDS)
      .followRedirects(true)
      .followSslRedirects(true)
      .build()
  }

  private val offlineUriIndex = ConcurrentHashMap<String, String>()

  private val _offlineRecords = MutableStateFlow<List<OfflineOstRecord>>(emptyList())
  val offlineRecords: StateFlow<List<OfflineOstRecord>> = _offlineRecords.asStateFlow()

  private val _downloadStates = MutableStateFlow<Map<String, OstDownloadState>>(emptyMap())
  val downloadStates: StateFlow<Map<String, OstDownloadState>> = _downloadStates.asStateFlow()

  private val _playlists = MutableStateFlow<List<OstPlaylist>>(emptyList())
  val playlists: StateFlow<List<OstPlaylist>> = _playlists.asStateFlow()

  init {
    val initialRecords = OstLibraryParsing.parseOfflineRecordsJson(appPreferences.offlineOstRecordsJson)
      .filter { record ->
        val f = File(record.localFilePath)
        f.exists() && f.length() > 0L
      }
    if (initialRecords.size != OstLibraryParsing.parseOfflineRecordsJson(appPreferences.offlineOstRecordsJson).size) {
      appPreferences.offlineOstRecordsJson = OstLibraryParsing.serializeOfflineRecordsJson(initialRecords)
    }
    _offlineRecords.value = initialRecords
    val initialStates = mutableMapOf<String, OstDownloadState>()
    initialRecords.forEach { rec ->
      val uriStr = Uri.fromFile(File(rec.localFilePath)).toString()
      offlineUriIndex[rec.track.id] = uriStr
      initialStates[rec.track.id] = OstDownloadState.Downloaded(
        localFileUri = uriStr,
        sizeBytes = rec.sizeBytes,
        exportedToDownloads = rec.exportedToDownloads
      )
    }
    _downloadStates.value = initialStates
    _playlists.value = OstLibraryParsing.parsePlaylistsJson(appPreferences.customPlaylistsJson)
  }

  fun offlineUriForTrack(trackId: String): String? {
    val cachedUri = offlineUriIndex[trackId] ?: return null
    val path = Uri.parse(cachedUri).path ?: return null
    val file = File(path)
    return if (file.exists() && file.length() > 0L) cachedUri else null
  }

  suspend fun downloadTrack(track: OstTrack): Result<OfflineOstRecord> = withContext(Dispatchers.IO) {
    val existingUri = offlineUriForTrack(track.id)
    if (existingUri != null) {
      val existing = _offlineRecords.value.firstOrNull { it.track.id == track.id }
      if (existing != null) return@withContext Result.success(existing)
    }

    val currentState = _downloadStates.value[track.id]
    if (currentState is OstDownloadState.Downloading) {
      return@withContext Result.failure(IOException("Download already in progress."))
    }

    _downloadStates.update { it + (track.id to OstDownloadState.Downloading(0)) }

    try {
      var resolvedTrack = track
      if (resolvedTrack.streamUrl.isBlank() && resolvedTrack.sourceType == OstSourceType.KHINSIDER) {
        resolvedTrack = ostCatalogRepository.resolveKhinsiderTrackStream(resolvedTrack, forceRefresh = false)
          .getOrThrow()
      }

      if (resolvedTrack.streamUrl.isBlank()) {
        throw IOException("No downloadable audio URL found for ${track.title}.")
      }

      val (destFile, sizeBytes) = try {
        downloadAudioToOfflineFile(resolvedTrack)
      } catch (e: IOException) {
        if (resolvedTrack.sourceType == OstSourceType.KHINSIDER && !resolvedTrack.trackPageUrl.isNullOrBlank()) {
          val refreshed = ostCatalogRepository.resolveKhinsiderTrackStream(
            resolvedTrack.copy(streamUrl = ""),
            forceRefresh = true
          ).getOrThrow()
          resolvedTrack = refreshed
          downloadAudioToOfflineFile(refreshed)
        } else {
          throw e
        }
      }

      val localUriStr = Uri.fromFile(destFile).toString()
      val exported = exportCopyToPublicDownloads(destFile, resolvedTrack)

      val savedTrack = resolvedTrack.copy(
        streamUrl = localUriStr,
        isPreview = false
      )
      val record = OfflineOstRecord(
        track = savedTrack,
        localFilePath = destFile.absolutePath,
        sizeBytes = sizeBytes,
        exportedToDownloads = exported,
        downloadedAtMs = System.currentTimeMillis()
      )

      downloadMutex.withLock {
        offlineUriIndex[track.id] = localUriStr
        val updated = listOf(record) + _offlineRecords.value.filterNot { it.track.id == track.id }
        _offlineRecords.value = updated
        appPreferences.offlineOstRecordsJson = OstLibraryParsing.serializeOfflineRecordsJson(updated)
        _downloadStates.update {
          it + (track.id to OstDownloadState.Downloaded(
            localFileUri = localUriStr,
            sizeBytes = sizeBytes,
            exportedToDownloads = exported
          ))
        }
      }

      Result.success(record)
    } catch (e: Exception) {
      Log.w(TAG, "Offline download failed for '${track.title}': ${e.message}")
      _downloadStates.update {
        it + (track.id to OstDownloadState.Failed(e.localizedMessage ?: "Download failed"))
      }
      Result.failure(e)
    }
  }

  fun downloadTracksSequentially(
    tracks: List<OstTrack>,
    onTrackFinished: (track: OstTrack, result: Result<OfflineOstRecord>) -> Unit = { _, _ -> },
    onAllFinished: (successCount: Int, totalAttempted: Int) -> Unit = { _, _ -> }
  ) {
    val candidates = tracks.filter { offlineUriForTrack(it.id) == null }
    if (candidates.isEmpty()) {
      onAllFinished(0, 0)
      return
    }
    ioScope.launch {
      var successes = 0
      candidates.forEach { track ->
        val res = downloadTrack(track)
        if (res.isSuccess) successes += 1
        onTrackFinished(track, res)
      }
      onAllFinished(successes, candidates.size)
    }
  }

  suspend fun deleteOfflineTrack(trackId: String): Boolean = withContext(Dispatchers.IO) {
    downloadMutex.withLock {
      val existing = _offlineRecords.value.firstOrNull { it.track.id == trackId }
      if (existing != null) {
        runCatching { File(existing.localFilePath).delete() }
      }
      offlineUriIndex.remove(trackId)
      val updated = _offlineRecords.value.filterNot { it.track.id == trackId }
      _offlineRecords.value = updated
      appPreferences.offlineOstRecordsJson = OstLibraryParsing.serializeOfflineRecordsJson(updated)
      _downloadStates.update { it - trackId }
      existing != null
    }
  }

  suspend fun createPlaylist(
    name: String,
    initialTrack: OstTrack? = null
  ): OstPlaylist = withContext(Dispatchers.IO) {
    playlistMutex.withLock {
      val cleanName = name.trim().ifBlank { "Persona Mix ${_playlists.value.size + 1}" }
      val playlist = OstPlaylist(
        id = "pl_${UUID.randomUUID()}",
        name = cleanName,
        createdAtMs = System.currentTimeMillis(),
        tracks = if (initialTrack != null) listOf(initialTrack) else emptyList()
      )
      val updated = listOf(playlist) + _playlists.value
      _playlists.value = updated
      appPreferences.customPlaylistsJson = OstLibraryParsing.serializePlaylistsJson(updated)
      playlist
    }
  }

  suspend fun renamePlaylist(playlistId: String, newName: String): Boolean = withContext(Dispatchers.IO) {
    val cleanName = newName.trim()
    if (cleanName.isEmpty()) return@withContext false
    playlistMutex.withLock {
      var changed = false
      val updated = _playlists.value.map { pl ->
        if (pl.id == playlistId) {
          changed = true
          pl.copy(name = cleanName)
        } else {
          pl
        }
      }
      if (changed) {
        _playlists.value = updated
        appPreferences.customPlaylistsJson = OstLibraryParsing.serializePlaylistsJson(updated)
      }
      changed
    }
  }

  suspend fun deletePlaylist(playlistId: String): Boolean = withContext(Dispatchers.IO) {
    playlistMutex.withLock {
      val updated = _playlists.value.filterNot { it.id == playlistId }
      val changed = updated.size != _playlists.value.size
      if (changed) {
        _playlists.value = updated
        appPreferences.customPlaylistsJson = OstLibraryParsing.serializePlaylistsJson(updated)
      }
      changed
    }
  }

  suspend fun addTrackToPlaylist(playlistId: String, track: OstTrack): Boolean = withContext(Dispatchers.IO) {
    playlistMutex.withLock {
      var added = false
      val updated = _playlists.value.map { pl ->
        if (pl.id != playlistId) {
          pl
        } else if (pl.tracks.any { it.id == track.id }) {
          pl
        } else {
          added = true
          pl.copy(tracks = pl.tracks + track)
        }
      }
      if (added) {
        _playlists.value = updated
        appPreferences.customPlaylistsJson = OstLibraryParsing.serializePlaylistsJson(updated)
      }
      added
    }
  }

  suspend fun removeTrackFromPlaylist(playlistId: String, trackId: String): Boolean = withContext(Dispatchers.IO) {
    playlistMutex.withLock {
      var removed = false
      val updated = _playlists.value.map { pl ->
        if (pl.id != playlistId) {
          pl
        } else {
          val filtered = pl.tracks.filterNot { it.id == trackId }
          if (filtered.size != pl.tracks.size) {
            removed = true
            pl.copy(tracks = filtered)
          } else {
            pl
          }
        }
      }
      if (removed) {
        _playlists.value = updated
        appPreferences.customPlaylistsJson = OstLibraryParsing.serializePlaylistsJson(updated)
      }
      removed
    }
  }

  private fun downloadAudioToOfflineFile(track: OstTrack): Pair<File, Long> {
    val uriString = track.streamUrl.trim()
    val ext = OstLibraryParsing.inferAudioExtension(uriString)
    val safeName = OstLibraryParsing.buildSafeFileName(track.id, track.title, ext)
    val destFile = File(offlineDir, safeName)
    val tempFile = File(offlineDir, "$safeName.tmp")
    if (tempFile.exists()) tempFile.delete()

    if (uriString.startsWith("content://", ignoreCase = true) || uriString.startsWith("file://", ignoreCase = true)) {
      val uri = Uri.parse(uriString)
      val input = appContext.contentResolver.openInputStream(uri)
        ?: throw IOException("Unable to read local audio file.")
      input.use { stream ->
        FileOutputStream(tempFile).use { out ->
          val buffer = ByteArray(16 * 1024)
          while (true) {
            val read = stream.read(buffer)
            if (read <= 0) break
            out.write(buffer, 0, read)
          }
          out.flush()
        }
      }
      _downloadStates.update { it + (track.id to OstDownloadState.Downloading(100)) }
    } else {
      val requestBuilder = Request.Builder()
        .url(uriString)
        .header("User-Agent", KhinsiderClient.BROWSER_USER_AGENT)
        .get()
      if (track.sourceType == OstSourceType.KHINSIDER || uriString.contains("vgmsite", ignoreCase = true) || uriString.contains("khinsider", ignoreCase = true)) {
        requestBuilder.header("Referer", "${KhinsiderClient.BASE_URL}/")
      }
      downloadClient.newCall(requestBuilder.build()).execute().use { response ->
        if (!response.isSuccessful) {
          throw IOException("HTTP ${response.code} downloading ${track.title}")
        }
        val body = response.body ?: throw IOException("Empty audio response body")
        val contentLength = body.contentLength()
        var totalRead = 0L
        var lastPct = -1

        body.byteStream().use { input ->
          FileOutputStream(tempFile).use { output ->
            val buffer = ByteArray(16 * 1024)
            while (true) {
              val bytes = input.read(buffer)
              if (bytes <= 0) break
              output.write(buffer, 0, bytes)
              totalRead += bytes
              val pct = if (contentLength > 0L) {
                ((totalRead * 100L) / contentLength).toInt().coerceIn(0, 99)
              } else {
                ((totalRead / 50_000L).toInt() * 5).coerceIn(5, 95)
              }
              if (pct != lastPct) {
                lastPct = pct
                _downloadStates.update { it + (track.id to OstDownloadState.Downloading(pct)) }
              }
            }
            output.flush()
          }
        }
      }
    }

    val writtenBytes = tempFile.length()
    if (writtenBytes <= 0L) {
      tempFile.delete()
      throw IOException("Downloaded file was empty.")
    }
    if (destFile.exists()) destFile.delete()
    if (!tempFile.renameTo(destFile)) {
      tempFile.copyTo(destFile, overwrite = true)
      tempFile.delete()
    }
    return destFile to writtenBytes
  }

  private fun exportCopyToPublicDownloads(sourceFile: File, track: OstTrack): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return false
    return runCatching {
      val ext = sourceFile.extension.lowercase().ifBlank { "mp3" }
      val mimeType = if (ext == "m4a") "audio/mp4" else "audio/mpeg"
      val publicName = OstLibraryParsing.buildPublicDisplayFileName(track.title, ext)
      val values = ContentValues().apply {
        put(MediaStore.Downloads.DISPLAY_NAME, publicName)
        put(MediaStore.Downloads.MIME_TYPE, mimeType)
        put(MediaStore.Downloads.RELATIVE_PATH, "${Environment.DIRECTORY_DOWNLOADS}/SLink OST")
        put(MediaStore.Downloads.IS_PENDING, 1)
      }
      val resolver = appContext.contentResolver
      val itemUri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values) ?: return false
      resolver.openOutputStream(itemUri)?.use { out ->
        sourceFile.inputStream().use { input ->
          input.copyTo(out)
        }
      }
      val readyValues = ContentValues().apply {
        put(MediaStore.Downloads.IS_PENDING, 0)
      }
      resolver.update(itemUri, readyValues, null, null)
      true
    }.getOrDefault(false)
  }

  private companion object {
    const val TAG = "OstLibraryManager"
    const val OFFLINE_DIR_NAME = "ost_offline"
  }
}

object OstLibraryParsing {
  fun inferAudioExtension(urlOrUri: String): String {
    val clean = urlOrUri.substringBefore('?').substringBefore('#').lowercase()
    return when {
      clean.endsWith(".m4a") -> "m4a"
      clean.endsWith(".ogg") -> "ogg"
      clean.endsWith(".wav") -> "wav"
      else -> "mp3"
    }
  }

  fun buildSafeFileName(trackId: String, title: String, extension: String): String {
    val cleanId = trackId.replace(Regex("[^A-Za-z0-9_-]"), "_").take(36)
    val cleanTitle = title.replace(Regex("[^A-Za-z0-9_-]"), "_")
      .replace(Regex("_+"), "_")
      .trim('_')
      .take(40)
      .ifBlank { "track" }
    val cleanExt = extension.lowercase().replace(Regex("[^a-z0-9]"), "").ifBlank { "mp3" }
    return "${cleanId}_${cleanTitle}.$cleanExt"
  }

  fun buildPublicDisplayFileName(title: String, extension: String): String {
    val cleanTitle = title.replace(Regex("[\\\\/:*?\"<>|]"), "_").trim().ifBlank { "Persona OST" }
    val cleanExt = extension.lowercase().ifBlank { "mp3" }
    return "$cleanTitle.$cleanExt"
  }

  fun serializeOfflineRecordsJson(records: List<OfflineOstRecord>): String {
    val arr = JSONArray()
    records.forEach { rec ->
      val obj = JSONObject()
      val tracksArr = OstCatalogParsing.serializeTracksToJsonArray(listOf(rec.track))
      if (tracksArr.length() > 0) {
        obj.put("track", tracksArr.getJSONObject(0))
      }
      obj.put("localFilePath", rec.localFilePath)
      obj.put("sizeBytes", rec.sizeBytes)
      obj.put("exportedToDownloads", rec.exportedToDownloads)
      obj.put("downloadedAtMs", rec.downloadedAtMs)
      arr.put(obj)
    }
    return arr.toString()
  }

  fun parseOfflineRecordsJson(rawJson: String): List<OfflineOstRecord> {
    return try {
      val arr = JSONArray(rawJson)
      buildList {
        for (i in 0 until arr.length()) {
          val obj = arr.optJSONObject(i) ?: continue
          val trackObj = obj.optJSONObject("track") ?: continue
          val parsedTracks = OstCatalogParsing.parseTracksJsonArray(JSONArray().put(trackObj).toString())
          val track = parsedTracks.firstOrNull() ?: continue
          val path = obj.optString("localFilePath", "").trim()
          if (path.isEmpty()) continue
          add(
            OfflineOstRecord(
              track = track,
              localFilePath = path,
              sizeBytes = obj.optLong("sizeBytes", 0L),
              exportedToDownloads = obj.optBoolean("exportedToDownloads", false),
              downloadedAtMs = obj.optLong("downloadedAtMs", 0L)
            )
          )
        }
      }
    } catch (_: Exception) {
      emptyList()
    }
  }

  fun serializePlaylistsJson(playlists: List<OstPlaylist>): String {
    val arr = JSONArray()
    playlists.forEach { pl ->
      val obj = JSONObject()
      obj.put("id", pl.id)
      obj.put("name", pl.name)
      obj.put("createdAtMs", pl.createdAtMs)
      obj.put("tracks", OstCatalogParsing.serializeTracksToJsonArray(pl.tracks))
      arr.put(obj)
    }
    return arr.toString()
  }

  fun parsePlaylistsJson(rawJson: String): List<OstPlaylist> {
    return try {
      val arr = JSONArray(rawJson)
      buildList {
        for (i in 0 until arr.length()) {
          val obj = arr.optJSONObject(i) ?: continue
          val id = obj.optString("id", "").trim()
          val name = obj.optString("name", "").trim()
          if (id.isEmpty() || name.isEmpty()) continue
          val tracksJson = obj.optJSONArray("tracks")?.toString() ?: "[]"
          val tracks = OstCatalogParsing.parseTracksJsonArray(tracksJson)
          add(
            OstPlaylist(
              id = id,
              name = name,
              createdAtMs = obj.optLong("createdAtMs", 0L),
              tracks = tracks
            )
          )
        }
      }
    } catch (_: Exception) {
      emptyList()
    }
  }
}
