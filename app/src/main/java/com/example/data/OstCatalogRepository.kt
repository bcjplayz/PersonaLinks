package com.example.data

import android.util.Log
import com.example.model.OstAlbumSummary
import com.example.model.OstSectionKey
import com.example.model.OstSourceType
import com.example.model.OstTrack
import com.example.model.OstVersionTier
import com.example.model.PersonaThemeMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.util.UUID
import java.util.concurrent.TimeUnit

data class ItunesSongDto(
  val trackId: Long? = null,
  val trackName: String? = null,
  val artistName: String? = null,
  val collectionName: String? = null,
  val artworkUrl100: String? = null,
  val previewUrl: String? = null,
  val trackViewUrl: String? = null,
  val trackTimeMillis: Long? = null,
  val trackNumber: Int? = null
)

data class KhinsiderSectionLoadOutcome(
  val activeAlbum: OstAlbumSummary,
  val albumVariants: List<OstAlbumSummary>,
  val tracks: List<OstTrack>
)

class OstCatalogRepository(
  private val appPreferences: AppPreferences
) {
  private val okHttpClient: OkHttpClient by lazy {
    OkHttpClient.Builder()
      .connectTimeout(14, TimeUnit.SECONDS)
      .readTimeout(20, TimeUnit.SECONDS)
      .followRedirects(true)
      .followSslRedirects(true)
      .build()
  }

  private val khinsiderClient: KhinsiderClient by lazy {
    KhinsiderClient(okHttpClient)
  }

  private val streamCacheMutex = Mutex()
  private val inMemoryStreamCache: MutableMap<String, String> by lazy {
    OstCatalogParsing.parseStringMapJson(appPreferences.khinsiderResolvedStreamsJson).toMutableMap()
  }

  private fun fetchItunesSongs(term: String, limit: Int): List<ItunesSongDto> {
    val url = "https://itunes.apple.com/search".toHttpUrl().newBuilder()
      .addQueryParameter("term", term)
      .addQueryParameter("media", "music")
      .addQueryParameter("entity", "song")
      .addQueryParameter("limit", limit.toString())
      .addQueryParameter("country", "US")
      .build()

    val request = Request.Builder()
      .url(url)
      .get()
      .build()

    okHttpClient.newCall(request).execute().use { response ->
      if (!response.isSuccessful) {
        throw IOException("HTTP ${response.code} from iTunes catalog")
      }
      val body = response.body?.string().orEmpty()
      if (body.isBlank()) return emptyList()
      return OstCatalogParsing.parseItunesSearchJson(body)
    }
  }

  fun loadCachedCatalog(): Map<String, List<OstTrack>> {
    return OstCatalogParsing.parseCatalogCacheJson(appPreferences.ostCatalogCacheJson)
  }

  fun loadSelectedKhinsiderAlbums(): Map<String, OstAlbumSummary> {
    return OstCatalogParsing.parseSelectedAlbumsJson(appPreferences.khinsiderSelectedAlbumsJson)
  }

  fun saveSelectedKhinsiderAlbum(sectionKey: String, album: OstAlbumSummary) {
    val current = loadSelectedKhinsiderAlbums().toMutableMap()
    current[sectionKey] = album
    appPreferences.khinsiderSelectedAlbumsJson = OstCatalogParsing.serializeSelectedAlbumsJson(current)
  }

  fun loadCustomTracks(): List<OstTrack> {
    return OstCatalogParsing.parseTracksJsonArray(appPreferences.customOstTracksJson)
  }

  fun saveCustomTracks(tracks: List<OstTrack>) {
    appPreferences.customOstTracksJson = OstCatalogParsing.serializeTracksToJsonArray(tracks).toString()
  }

  fun createCustomTrack(
    title: String,
    artist: String,
    game: PersonaThemeMode,
    version: OstVersionTier,
    streamUrl: String
  ): OstTrack {
    return OstTrack(
      id = "custom_${UUID.randomUUID()}",
      title = title.trim().ifBlank { "Custom Track" },
      artist = artist.trim().ifBlank { "My Library" },
      albumTitle = "${version.shortLabelFor(game)} (Custom)",
      game = game,
      version = version,
      streamUrl = streamUrl.trim(),
      artworkUrl = null,
      durationMs = 0L,
      trackNumber = 0,
      isPreview = false,
      isCustom = true,
      externalTrackUrl = null,
      sourceType = OstSourceType.CUSTOM,
      trackPageUrl = null
    )
  }

  suspend fun fetchKhinsiderSection(
    section: OstSectionKey,
    preferredAlbum: OstAlbumSummary? = null
  ): Result<KhinsiderSectionLoadOutcome> = withContext(Dispatchers.IO) {
    try {
      val cachedStreams = streamCacheMutex.withLock { inMemoryStreamCache.toMap() }
      val savedAlbum = preferredAlbum ?: loadSelectedKhinsiderAlbums()[section.storageKey]

      val discoveredCandidates = linkedMapOf<String, OstAlbumSummary>()
      for (query in KhinsiderHtmlParser.sectionSearchQueries(section.game, section.version)) {
        val found = runCatching { khinsiderClient.searchAlbums(query) }.getOrDefault(emptyList())
        found.forEach { album ->
          discoveredCandidates.putIfAbsent(album.slug, album)
        }
        if (discoveredCandidates.size >= 8) break
      }

      // Add curated fallback album slugs if search returned sparse results
      KhinsiderHtmlParser.curatedFallbackSlugs(section.game, section.version).forEach { slug ->
        discoveredCandidates.putIfAbsent(
          slug,
          OstAlbumSummary(
            slug = slug,
            title = section.version.shortLabelFor(section.game),
            albumUrl = "${KhinsiderClient.BASE_URL}/game-soundtracks/album/$slug"
          )
        )
      }

      val rankedVariants = KhinsiderHtmlParser.rankAlbumsForSection(
        discoveredCandidates.values.toList(),
        section.game,
        section.version
      )

      val orderedAttempts = buildList {
        if (savedAlbum != null) add(savedAlbum)
        rankedVariants.forEach { variant ->
          if (none { it.slug == variant.slug || it.albumUrl == variant.albumUrl }) {
            add(variant)
          }
        }
      }.take(4)

      var lastError: Throwable? = null
      for (candidate in orderedAttempts) {
        val result = runCatching {
          khinsiderClient.fetchAlbumTracks(
            album = candidate,
            game = section.game,
            version = section.version,
            resolvedStreamCache = cachedStreams
          )
        }
        val parsed = result.getOrNull()
        if (parsed != null && parsed.tracks.isNotEmpty()) {
          saveSelectedKhinsiderAlbum(section.storageKey, parsed.album)
          saveSectionTracksToCache(section, parsed.tracks)
          val variantsWithActive = buildList {
            add(parsed.album)
            rankedVariants.forEach { v ->
              if (none { it.slug == v.slug }) add(v)
            }
          }
          return@withContext Result.success(
            KhinsiderSectionLoadOutcome(
              activeAlbum = parsed.album,
              albumVariants = variantsWithActive,
              tracks = parsed.tracks
            )
          )
        }
        result.exceptionOrNull()?.let { lastError = it }
      }

      Result.failure(lastError ?: IOException("No KHInsider soundtrack tracks found for ${section.version.shortLabelFor(section.game)}."))
    } catch (e: Exception) {
      Log.w(TAG, "KHInsider fetch failed for ${section.storageKey}: ${e.message}")
      Result.failure(e)
    }
  }

  suspend fun fetchKhinsiderAlbumForSection(
    album: OstAlbumSummary,
    section: OstSectionKey
  ): Result<KhinsiderSectionLoadOutcome> = withContext(Dispatchers.IO) {
    try {
      val cachedStreams = streamCacheMutex.withLock { inMemoryStreamCache.toMap() }
      val fetched = khinsiderClient.fetchAlbumTracks(
        album = album,
        game = section.game,
        version = section.version,
        resolvedStreamCache = cachedStreams
      )
      if (fetched.tracks.isEmpty()) {
        return@withContext Result.failure(IOException("Album contained no playable audio tracks."))
      }
      saveSelectedKhinsiderAlbum(section.storageKey, fetched.album)
      saveSectionTracksToCache(section, fetched.tracks)
      Result.success(
        KhinsiderSectionLoadOutcome(
          activeAlbum = fetched.album,
          albumVariants = listOf(fetched.album),
          tracks = fetched.tracks
        )
      )
    } catch (e: Exception) {
      Log.w(TAG, "Failed loading KHInsider album ${album.albumUrl}: ${e.message}")
      Result.failure(e)
    }
  }

  suspend fun searchKhinsiderAlbums(query: String): Result<List<OstAlbumSummary>> = withContext(Dispatchers.IO) {
    val clean = query.trim()
    if (clean.isBlank()) return@withContext Result.success(emptyList())
    try {
      val searchQuery = if (clean.contains("persona", ignoreCase = true)) {
        clean
      } else {
        "Persona $clean"
      }
      val albums = khinsiderClient.searchAlbums(searchQuery)
      Result.success(albums)
    } catch (e: Exception) {
      Log.w(TAG, "KHInsider album search failed for '$clean': ${e.message}")
      Result.failure(e)
    }
  }

  suspend fun resolveKhinsiderTrackStream(
    track: OstTrack,
    forceRefresh: Boolean = false
  ): Result<OstTrack> = withContext(Dispatchers.IO) {
    if (track.sourceType != OstSourceType.KHINSIDER || track.trackPageUrl.isNullOrBlank()) {
      return@withContext Result.success(track)
    }
    val pageUrl = track.trackPageUrl
    if (!forceRefresh && track.streamUrl.isNotBlank()) {
      return@withContext Result.success(track)
    }
    if (!forceRefresh) {
      val cached = streamCacheMutex.withLock { inMemoryStreamCache[pageUrl] }
      if (!cached.isNullOrBlank()) {
        return@withContext Result.success(track.copy(streamUrl = cached))
      }
    }
    try {
      val directUrl = khinsiderClient.resolveDirectAudioUrl(pageUrl)
      streamCacheMutex.withLock {
        inMemoryStreamCache[pageUrl] = directUrl
        if (inMemoryStreamCache.size > MAX_STREAM_CACHE_ENTRIES) {
          val keysToDrop = inMemoryStreamCache.keys.take(inMemoryStreamCache.size - MAX_STREAM_CACHE_ENTRIES)
          keysToDrop.forEach { inMemoryStreamCache.remove(it) }
        }
        appPreferences.khinsiderResolvedStreamsJson = OstCatalogParsing.serializeStringMapJson(inMemoryStreamCache)
      }
      Result.success(track.copy(streamUrl = directUrl))
    } catch (e: Exception) {
      Log.w(TAG, "Failed resolving KHInsider audio for '${track.title}': ${e.message}")
      Result.failure(e)
    }
  }

  suspend fun fetchSectionTracks(
    section: OstSectionKey
  ): Result<List<OstTrack>> = withContext(Dispatchers.IO) {
    try {
      val terms = OstCatalogParsing.searchTermsFor(section.game, section.version)
      val collected = linkedMapOf<String, OstTrack>()
      for (term in terms) {
        val results = fetchItunesSongs(term = term, limit = 60)
        val mapped = results.mapNotNull { dto ->
          OstCatalogParsing.mapDtoToTrack(dto, section.game, section.version)
        }
        mapped.forEach { track ->
          collected.putIfAbsent(track.id, track)
        }
        if (collected.size >= 30) break
      }

      val strict = collected.values
        .filter { OstCatalogParsing.matchesSection(it.albumTitle, it.title, it.artist, section.game, section.version) }
        .sortedWith(compareBy<OstTrack>({ it.trackNumber.takeIf { n -> n > 0 } ?: 999 }, { it.title.lowercase() }))

      val finalTracks = if (strict.isNotEmpty()) {
        strict
      } else {
        collected.values
          .filter { OstCatalogParsing.matchesGameLoose(it.albumTitle, it.title, it.artist, section.game) }
          .sortedBy { it.title.lowercase() }
      }

      if (finalTracks.isNotEmpty()) {
        saveSectionTracksToCache(section, finalTracks)
      }
      Result.success(finalTracks)
    } catch (e: Exception) {
      Log.w(TAG, "OST iTunes fallback fetch failed for ${section.storageKey}: ${e.message}")
      Result.failure(e)
    }
  }

  suspend fun searchRemoteTracks(
    query: String,
    section: OstSectionKey
  ): Result<List<OstTrack>> = withContext(Dispatchers.IO) {
    val cleanQuery = query.trim()
    if (cleanQuery.isBlank()) return@withContext Result.success(emptyList())
    try {
      val gamePrefix = when (section.game) {
        PersonaThemeMode.P5 -> if (section.version == OstVersionTier.REMAKE) "Persona 5 Royal" else "Persona 5"
        PersonaThemeMode.P4 -> if (section.version == OstVersionTier.REMAKE) "Persona 4 Golden" else "Persona 4"
        PersonaThemeMode.P3 -> if (section.version == OstVersionTier.REMAKE) "Persona 3 Reload" else "Persona 3"
      }
      val results = fetchItunesSongs(term = "$gamePrefix $cleanQuery", limit = 30)
      val tracks = results.mapNotNull { dto ->
        OstCatalogParsing.mapDtoToTrack(dto, section.game, section.version)
      }.filter {
        OstCatalogParsing.matchesGameLoose(it.albumTitle, it.title, it.artist, section.game)
      }
      Result.success(tracks)
    } catch (e: Exception) {
      Log.w(TAG, "OST remote search failed: ${e.message}")
      Result.failure(e)
    }
  }

  private fun saveSectionTracksToCache(section: OstSectionKey, tracks: List<OstTrack>) {
    val cache = loadCachedCatalog().toMutableMap()
    cache[section.storageKey] = tracks
    appPreferences.ostCatalogCacheJson = OstCatalogParsing.serializeCatalogCacheJson(cache)
  }

  private companion object {
    const val TAG = "OstCatalogRepo"
    const val MAX_STREAM_CACHE_ENTRIES = 350
  }
}

object OstCatalogParsing {
  fun parseItunesSearchJson(rawJson: String): List<ItunesSongDto> {
    return try {
      val root = JSONObject(rawJson)
      val arr = root.optJSONArray("results") ?: return emptyList()
      buildList {
        for (i in 0 until arr.length()) {
          val obj = arr.optJSONObject(i) ?: continue
          add(
            ItunesSongDto(
              trackId = if (obj.has("trackId") && !obj.isNull("trackId")) obj.optLong("trackId") else null,
              trackName = obj.optString("trackName", "").takeIf { it.isNotBlank() },
              artistName = obj.optString("artistName", "").takeIf { it.isNotBlank() },
              collectionName = obj.optString("collectionName", "").takeIf { it.isNotBlank() },
              artworkUrl100 = obj.optString("artworkUrl100", "").takeIf { it.isNotBlank() },
              previewUrl = obj.optString("previewUrl", "").takeIf { it.isNotBlank() },
              trackViewUrl = obj.optString("trackViewUrl", "").takeIf { it.isNotBlank() },
              trackTimeMillis = if (obj.has("trackTimeMillis") && !obj.isNull("trackTimeMillis")) {
                obj.optLong("trackTimeMillis")
              } else null,
              trackNumber = if (obj.has("trackNumber") && !obj.isNull("trackNumber")) {
                obj.optInt("trackNumber")
              } else null
            )
          )
        }
      }
    } catch (_: Exception) {
      emptyList()
    }
  }

  fun searchTermsFor(game: PersonaThemeMode, version: OstVersionTier): List<String> = when (game) {
    PersonaThemeMode.P5 -> when (version) {
      OstVersionTier.ORIGINAL -> listOf("Persona 5 Original Soundtrack", "Atlus Sound Team Persona 5")
      OstVersionTier.REMAKE -> listOf("Persona 5 Royal Original Soundtrack", "Persona 5 Royal Atlus")
    }
    PersonaThemeMode.P4 -> when (version) {
      OstVersionTier.ORIGINAL -> listOf("Persona 4 Original Soundtrack", "Atlus Sound Team Persona 4")
      OstVersionTier.REMAKE -> listOf("Persona 4 Golden Original Soundtrack", "Persona 4 Golden Atlus")
    }
    PersonaThemeMode.P3 -> when (version) {
      OstVersionTier.ORIGINAL -> listOf("Persona 3 Original Soundtrack", "Persona 3 FES Original Soundtrack")
      OstVersionTier.REMAKE -> listOf("Persona 3 Reload Original Soundtrack", "Azumi Takahashi Persona 3 Reload")
    }
  }

  fun upgradeArtworkUrl(raw: String?): String? {
    if (raw.isNullOrBlank()) return null
    return raw.replace("100x100bb", "300x300bb")
  }

  fun mapDtoToTrack(
    dto: ItunesSongDto,
    game: PersonaThemeMode,
    version: OstVersionTier
  ): OstTrack? {
    val stream = dto.previewUrl?.trim().orEmpty()
    val title = dto.trackName?.trim().orEmpty()
    if (stream.isEmpty() || title.isEmpty()) return null
    val idVal = dto.trackId?.toString() ?: "${game.key}_${version.key}_${title.hashCode()}"
    return OstTrack(
      id = "${game.key}_${version.key}_$idVal",
      title = title,
      artist = dto.artistName?.trim().orEmpty().ifBlank { "Atlus Sound Team" },
      albumTitle = dto.collectionName?.trim().orEmpty().ifBlank { version.shortLabelFor(game) },
      game = game,
      version = version,
      streamUrl = stream,
      artworkUrl = upgradeArtworkUrl(dto.artworkUrl100),
      durationMs = (dto.trackTimeMillis ?: 30_000L).coerceAtLeast(1000L),
      trackNumber = dto.trackNumber ?: 0,
      isPreview = true,
      isCustom = false,
      externalTrackUrl = dto.trackViewUrl?.trim()?.takeIf { it.isNotEmpty() },
      sourceType = OstSourceType.ITUNES_PREVIEW,
      trackPageUrl = null
    )
  }

  fun matchesGameLoose(
    albumTitle: String,
    trackTitle: String,
    artist: String,
    game: PersonaThemeMode
  ): Boolean {
    val blob = "$albumTitle $trackTitle $artist".lowercase()
    val hasPersonaBrand = blob.contains("persona") ||
      blob.contains("atlus") ||
      blob.contains("meguro") ||
      blob.contains("takahashi") ||
      blob.contains("lotus juice") ||
      blob.contains("kawamura") ||
      blob.contains("hirata") ||
      blob.contains("lyn")
    if (!hasPersonaBrand) return false
    return when (game) {
      PersonaThemeMode.P5 -> blob.contains("persona 5") || blob.contains("p5")
      PersonaThemeMode.P4 -> blob.contains("persona 4") || blob.contains("p4")
      PersonaThemeMode.P3 -> blob.contains("persona 3") || blob.contains("p3") || blob.contains("episode aigis")
    }
  }

  fun matchesSection(
    albumTitle: String,
    trackTitle: String,
    artist: String,
    game: PersonaThemeMode,
    version: OstVersionTier
  ): Boolean {
    if (!matchesGameLoose(albumTitle, trackTitle, artist, game)) return false
    val titleBlob = "$albumTitle $trackTitle".lowercase()
    val isSpinoff = titleBlob.contains("dancing") ||
      titleBlob.contains("strikers") ||
      titleBlob.contains("tactica") ||
      titleBlob.contains("arena") ||
      titleBlob.contains("persona q")
    if (isSpinoff) return false

    return when (game) {
      PersonaThemeMode.P5 -> when (version) {
        OstVersionTier.ORIGINAL -> !titleBlob.contains("royal")
        OstVersionTier.REMAKE -> titleBlob.contains("royal")
      }
      PersonaThemeMode.P4 -> when (version) {
        OstVersionTier.ORIGINAL -> !titleBlob.contains("golden") && !titleBlob.contains("animation")
        OstVersionTier.REMAKE -> titleBlob.contains("golden")
      }
      PersonaThemeMode.P3 -> when (version) {
        OstVersionTier.ORIGINAL -> !titleBlob.contains("reload")
        OstVersionTier.REMAKE -> titleBlob.contains("reload") || titleBlob.contains("episode aigis")
      }
    }
  }

  fun serializeTracksToJsonArray(tracks: List<OstTrack>): JSONArray {
    val arr = JSONArray()
    tracks.forEach { t ->
      val obj = JSONObject()
      obj.put("id", t.id)
      obj.put("title", t.title)
      obj.put("artist", t.artist)
      obj.put("albumTitle", t.albumTitle)
      obj.put("game", t.game.key)
      obj.put("version", t.version.key)
      obj.put("streamUrl", t.streamUrl)
      obj.put("artworkUrl", t.artworkUrl ?: "")
      obj.put("durationMs", t.durationMs)
      obj.put("trackNumber", t.trackNumber)
      obj.put("isPreview", t.isPreview)
      obj.put("isCustom", t.isCustom)
      obj.put("externalTrackUrl", t.externalTrackUrl ?: "")
      obj.put("sourceType", t.sourceType.key)
      obj.put("trackPageUrl", t.trackPageUrl ?: "")
      arr.put(obj)
    }
    return arr
  }

  fun parseTracksJsonArray(rawJson: String): List<OstTrack> {
    return try {
      val arr = JSONArray(rawJson)
      buildList {
        for (i in 0 until arr.length()) {
          val obj = arr.optJSONObject(i) ?: continue
          val id = obj.optString("id", "").trim()
          val title = obj.optString("title", "").trim()
          val streamUrl = obj.optString("streamUrl", "").trim()
          val trackPageUrl = obj.optString("trackPageUrl", "").trim().takeIf { it.isNotEmpty() }
          if (id.isEmpty() || title.isEmpty() || (streamUrl.isEmpty() && trackPageUrl == null)) continue
          val isCustom = obj.optBoolean("isCustom", false)
          val sourceTypeRaw = obj.optString("sourceType", "")
          val sourceType = if (sourceTypeRaw.isNotBlank()) {
            OstSourceType.fromKey(sourceTypeRaw)
          } else if (isCustom) {
            OstSourceType.CUSTOM
          } else {
            OstSourceType.ITUNES_PREVIEW
          }
          add(
            OstTrack(
              id = id,
              title = title,
              artist = obj.optString("artist", "Atlus Sound Team"),
              albumTitle = obj.optString("albumTitle", "Persona OST"),
              game = PersonaThemeMode.fromKey(obj.optString("game", "p3")),
              version = OstVersionTier.fromKey(obj.optString("version", "original")),
              streamUrl = streamUrl,
              artworkUrl = obj.optString("artworkUrl", "").takeIf { it.isNotBlank() },
              durationMs = obj.optLong("durationMs", 30_000L),
              trackNumber = obj.optInt("trackNumber", 0),
              isPreview = obj.optBoolean("isPreview", true),
              isCustom = isCustom,
              externalTrackUrl = obj.optString("externalTrackUrl", "").takeIf { it.isNotBlank() },
              sourceType = sourceType,
              trackPageUrl = trackPageUrl
            )
          )
        }
      }
    } catch (_: Exception) {
      emptyList()
    }
  }

  fun serializeCatalogCacheJson(cache: Map<String, List<OstTrack>>): String {
    val root = JSONObject()
    cache.forEach { (key, list) ->
      root.put(key, serializeTracksToJsonArray(list))
    }
    return root.toString()
  }

  fun parseCatalogCacheJson(rawJson: String): Map<String, List<OstTrack>> {
    return try {
      val root = JSONObject(rawJson)
      val out = mutableMapOf<String, List<OstTrack>>()
      val keys = root.keys()
      while (keys.hasNext()) {
        val key = keys.next()
        val arr = root.optJSONArray(key) ?: continue
        out[key] = parseTracksJsonArray(arr.toString())
      }
      out
    } catch (_: Exception) {
      emptyMap()
    }
  }

  fun serializeSelectedAlbumsJson(albums: Map<String, OstAlbumSummary>): String {
    val root = JSONObject()
    albums.forEach { (key, album) ->
      val obj = JSONObject()
      obj.put("slug", album.slug)
      obj.put("title", album.title)
      obj.put("albumUrl", album.albumUrl)
      obj.put("artworkUrl", album.artworkUrl ?: "")
      obj.put("subtitle", album.subtitle)
      root.put(key, obj)
    }
    return root.toString()
  }

  fun parseSelectedAlbumsJson(rawJson: String): Map<String, OstAlbumSummary> {
    return try {
      val root = JSONObject(rawJson)
      val out = mutableMapOf<String, OstAlbumSummary>()
      val keys = root.keys()
      while (keys.hasNext()) {
        val key = keys.next()
        val obj = root.optJSONObject(key) ?: continue
        val slug = obj.optString("slug", "").trim()
        val title = obj.optString("title", "").trim()
        val url = obj.optString("albumUrl", "").trim()
        if (slug.isEmpty() || title.isEmpty() || url.isEmpty()) continue
        out[key] = OstAlbumSummary(
          slug = slug,
          title = title,
          albumUrl = url,
          artworkUrl = obj.optString("artworkUrl", "").takeIf { it.isNotBlank() },
          subtitle = obj.optString("subtitle", "")
        )
      }
      out
    } catch (_: Exception) {
      emptyMap()
    }
  }

  fun serializeStringMapJson(map: Map<String, String>): String {
    val root = JSONObject()
    map.forEach { (k, v) -> root.put(k, v) }
    return root.toString()
  }

  fun parseStringMapJson(rawJson: String): Map<String, String> {
    return try {
      val root = JSONObject(rawJson)
      val out = linkedMapOf<String, String>()
      val keys = root.keys()
      while (keys.hasNext()) {
        val key = keys.next()
        val value = root.optString(key, "")
        if (key.isNotBlank() && value.isNotBlank()) {
          out[key] = value
        }
      }
      out
    } catch (_: Exception) {
      emptyMap()
    }
  }
}
