package com.example.data

import android.util.Log
import com.example.model.OstSectionKey
import com.example.model.OstTrack
import com.example.model.OstVersionTier
import com.example.model.PersonaThemeMode
import com.squareup.moshi.Json
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import org.json.JSONArray
import org.json.JSONObject
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import java.util.UUID
import java.util.concurrent.TimeUnit

data class ItunesSearchResponse(
  @Json(name = "resultCount") val resultCount: Int = 0,
  @Json(name = "results") val results: List<ItunesSongDto> = emptyList()
)

data class ItunesSongDto(
  @Json(name = "trackId") val trackId: Long? = null,
  @Json(name = "trackName") val trackName: String? = null,
  @Json(name = "artistName") val artistName: String? = null,
  @Json(name = "collectionName") val collectionName: String? = null,
  @Json(name = "artworkUrl100") val artworkUrl100: String? = null,
  @Json(name = "previewUrl") val previewUrl: String? = null,
  @Json(name = "trackViewUrl") val trackViewUrl: String? = null,
  @Json(name = "trackTimeMillis") val trackTimeMillis: Long? = null,
  @Json(name = "trackNumber") val trackNumber: Int? = null
)

interface ItunesMusicApi {
  @GET("search")
  suspend fun searchSongs(
    @Query("term") term: String,
    @Query("media") media: String = "music",
    @Query("entity") entity: String = "song",
    @Query("limit") limit: Int = 60,
    @Query("country") country: String = "US"
  ): ItunesSearchResponse
}

class OstCatalogRepository(
  private val appPreferences: AppPreferences
) {
  private val okHttpClient: OkHttpClient by lazy {
    OkHttpClient.Builder()
      .connectTimeout(12, TimeUnit.SECONDS)
      .readTimeout(15, TimeUnit.SECONDS)
      .build()
  }

  private val moshi: Moshi by lazy {
    Moshi.Builder()
      .addLast(KotlinJsonAdapterFactory())
      .build()
  }

  private val api: ItunesMusicApi by lazy {
    Retrofit.Builder()
      .baseUrl("https://itunes.apple.com/")
      .client(okHttpClient)
      .addConverterFactory(MoshiConverterFactory.create(moshi))
      .build()
      .create(ItunesMusicApi::class.java)
  }

  fun loadCachedCatalog(): Map<String, List<OstTrack>> {
    return OstCatalogParsing.parseCatalogCacheJson(appPreferences.ostCatalogCacheJson)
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
      externalTrackUrl = null
    )
  }

  suspend fun fetchSectionTracks(
    section: OstSectionKey
  ): Result<List<OstTrack>> = withContext(Dispatchers.IO) {
    try {
      val terms = OstCatalogParsing.searchTermsFor(section.game, section.version)
      val collected = linkedMapOf<String, OstTrack>()
      for (term in terms) {
        val response = api.searchSongs(term = term, limit = 60)
        val mapped = response.results.mapNotNull { dto ->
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
        val cache = loadCachedCatalog().toMutableMap()
        cache[section.storageKey] = finalTracks
        appPreferences.ostCatalogCacheJson = OstCatalogParsing.serializeCatalogCacheJson(cache)
      }
      Result.success(finalTracks)
    } catch (e: Exception) {
      Log.w(TAG, "OST catalog fetch failed for ${section.storageKey}: ${e.message}")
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
      val response = api.searchSongs(term = "$gamePrefix $cleanQuery", limit = 30)
      val tracks = response.results.mapNotNull { dto ->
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

  private companion object {
    const val TAG = "OstCatalogRepo"
  }
}

object OstCatalogParsing {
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
      externalTrackUrl = dto.trackViewUrl?.trim()?.takeIf { it.isNotEmpty() }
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
          if (id.isEmpty() || title.isEmpty() || streamUrl.isEmpty()) continue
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
              isCustom = obj.optBoolean("isCustom", false),
              externalTrackUrl = obj.optString("externalTrackUrl", "").takeIf { it.isNotBlank() }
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
}
