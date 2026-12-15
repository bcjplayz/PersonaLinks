package com.example.data

import com.example.model.OstAlbumSummary
import com.example.model.OstSourceType
import com.example.model.OstTrack
import com.example.model.OstVersionTier
import com.example.model.PersonaThemeMode
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException
import java.net.URLDecoder
import java.util.Locale

data class KhinsiderAlbumFetchResult(
  val album: OstAlbumSummary,
  val tracks: List<OstTrack>
)

class KhinsiderClient(
  private val okHttpClient: OkHttpClient
) {
  fun searchAlbums(query: String): List<OstAlbumSummary> {
    val cleanQuery = query.trim()
    if (cleanQuery.isEmpty()) return emptyList()
    val url = "$BASE_URL/search".toHttpUrl().newBuilder()
      .addQueryParameter("search", cleanQuery)
      .build()

    val (finalUrl, html) = fetchHtmlWithUrl(url.toString())
    if (KhinsiderHtmlParser.looksLikeChallengePage(html)) {
      throw IOException("KHInsider is rate-limiting or requesting browser verification right now.")
    }
    if (KhinsiderHtmlParser.isAlbumPageUrl(finalUrl) && KhinsiderHtmlParser.containsSonglistMarkup(html)) {
      val slug = KhinsiderHtmlParser.extractAlbumSlug(finalUrl)
      val title = KhinsiderHtmlParser.extractAlbumTitle(html) ?: cleanQuery
      val cover = KhinsiderHtmlParser.extractAlbumCoverUrl(html)
      return listOf(
        OstAlbumSummary(
          slug = slug,
          title = title,
          albumUrl = finalUrl,
          artworkUrl = cover,
          subtitle = "Direct Album Match"
        )
      )
    }
    return KhinsiderHtmlParser.parseSearchResultsHtml(html)
  }

  fun fetchAlbumTracks(
    album: OstAlbumSummary,
    game: PersonaThemeMode,
    version: OstVersionTier,
    resolvedStreamCache: Map<String, String> = emptyMap()
  ): KhinsiderAlbumFetchResult {
    val normalizedUrl = KhinsiderHtmlParser.normalizeUrl(album.albumUrl)
    val (finalUrl, html) = fetchHtmlWithUrl(normalizedUrl)
    if (KhinsiderHtmlParser.looksLikeChallengePage(html)) {
      throw IOException("KHInsider is rate-limiting or requesting browser verification right now.")
    }
    val parsed = KhinsiderHtmlParser.parseAlbumPageHtml(
      html = html,
      albumUrl = finalUrl,
      fallbackTitle = album.title,
      fallbackArtwork = album.artworkUrl,
      game = game,
      version = version,
      resolvedStreamCache = resolvedStreamCache
    )
    return parsed
  }

  fun resolveDirectAudioUrl(trackPageUrl: String): String {
    val normalized = KhinsiderHtmlParser.normalizeUrl(trackPageUrl)
    val (_, html) = fetchHtmlWithUrl(normalized, referer = BASE_URL)
    if (KhinsiderHtmlParser.looksLikeChallengePage(html)) {
      throw IOException("KHInsider temporarily blocked track resolution. Try again shortly.")
    }
    return KhinsiderHtmlParser.parseDirectAudioUrl(html)
      ?: throw IOException("No playable MP3 audio link found on track page.")
  }

  private fun fetchHtmlWithUrl(url: String, referer: String = "$BASE_URL/"): Pair<String, String> {
    val request = Request.Builder()
      .url(url)
      .header("User-Agent", BROWSER_USER_AGENT)
      .header("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8")
      .header("Accept-Language", "en-US,en;q=0.9")
      .header("Referer", referer)
      .get()
      .build()

    okHttpClient.newCall(request).execute().use { response ->
      if (!response.isSuccessful) {
        throw IOException("KHInsider HTTP ${response.code}")
      }
      val resolvedUrl = response.request.url.toString()
      val body = response.body?.string().orEmpty()
      if (body.isBlank()) {
        throw IOException("Empty response from KHInsider")
      }
      return resolvedUrl to body
    }
  }

  companion object {
    const val BASE_URL = "https://downloads.khinsider.com"
    const val BROWSER_USER_AGENT =
      "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36"
  }
}

object KhinsiderHtmlParser {
  private val TAG_REGEX = Regex("<[^>]+>")
  private val WHITESPACE_REGEX = Regex("\\s+")
  private val ROW_REGEX = Regex("<tr\\b[^>]*>([\\s\\S]*?)</tr>", RegexOption.IGNORE_CASE)
  private val CELL_REGEX = Regex("<t[dh]\\b[^>]*>([\\s\\S]*?)</t[dh]>", RegexOption.IGNORE_CASE)
  private val ANCHOR_REGEX = Regex(
    "<a\\b[^>]*href\\s*=\\s*[\"']([^\"']+)[\"'][^>]*>([\\s\\S]*?)</a>",
    RegexOption.IGNORE_CASE
  )
  private val IMG_REGEX = Regex(
    "<img\\b[^>]*src\\s*=\\s*[\"']([^\"']+)[\"'][^>]*>",
    RegexOption.IGNORE_CASE
  )
  private val AUDIO_TAG_REGEX = Regex(
    "<audio\\b[^>]*src\\s*=\\s*[\"']([^\"']+)[\"'][^>]*>",
    RegexOption.IGNORE_CASE
  )
  private val SOURCE_TAG_REGEX = Regex(
    "<source\\b[^>]*src\\s*=\\s*[\"']([^\"']+)[\"'][^>]*>",
    RegexOption.IGNORE_CASE
  )
  private val DURATION_REGEX = Regex("^(\\d{1,2}):(\\d{2})$")
  private val TRACK_NUM_REGEX = Regex("^(\\d{1,3})\\.?$")
  private val TITLE_TAG_REGEX = Regex("<title\\b[^>]*>([\\s\\S]*?)</title>", RegexOption.IGNORE_CASE)
  private val H2_TAG_REGEX = Regex("<h2\\b[^>]*>([\\s\\S]*?)</h2>", RegexOption.IGNORE_CASE)
  private val SONGLIST_TABLE_REGEX = Regex(
    "<table\\b[^>]*id\\s*=\\s*[\"']songlist[\"'][^>]*>([\\s\\S]*?)</table>",
    RegexOption.IGNORE_CASE
  )
  private val ALBUM_ART_DIV_REGEX = Regex(
    "<div\\b[^>]*class\\s*=\\s*[\"'][^\"']*albumImage[^\"']*[\"'][^>]*>([\\s\\S]*?)</div>",
    RegexOption.IGNORE_CASE
  )

  fun sectionSearchQueries(game: PersonaThemeMode, version: OstVersionTier): List<String> = when (game) {
    PersonaThemeMode.P5 -> when (version) {
      OstVersionTier.ORIGINAL -> listOf("Persona 5 Original Soundtrack", "Persona 5")
      OstVersionTier.REMAKE -> listOf("Persona 5 Royal", "Persona 5 The Royal Original Soundtrack")
    }
    PersonaThemeMode.P4 -> when (version) {
      OstVersionTier.ORIGINAL -> listOf("Persona 4 Original Soundtrack", "Persona 4")
      OstVersionTier.REMAKE -> listOf("Persona 4 Golden", "Persona4 The GOLDEN")
    }
    PersonaThemeMode.P3 -> when (version) {
      OstVersionTier.ORIGINAL -> listOf("Persona 3 Original Soundtrack", "Persona 3 FES")
      OstVersionTier.REMAKE -> listOf("Persona 3 Reload", "Persona 3 Reload Original Soundtrack")
    }
  }

  fun curatedFallbackSlugs(game: PersonaThemeMode, version: OstVersionTier): List<String> = when (game) {
    PersonaThemeMode.P5 -> when (version) {
      OstVersionTier.ORIGINAL -> listOf("persona-5-original-soundtrack", "persona-5")
      OstVersionTier.REMAKE -> listOf("persona-5-royal-original-soundtrack", "persona-5-royal-the-complete-soundtrack")
    }
    PersonaThemeMode.P4 -> when (version) {
      OstVersionTier.ORIGINAL -> listOf("persona-4-original-soundtrack")
      OstVersionTier.REMAKE -> listOf("persona-4-golden-official-soundtrack", "persona4-the-golden-original-soundtrack")
    }
    PersonaThemeMode.P3 -> when (version) {
      OstVersionTier.ORIGINAL -> listOf("persona-3-original-soundtrack", "persona-3-fes-original-soundtrack")
      OstVersionTier.REMAKE -> listOf("persona-3-reload-original-soundtrack")
    }
  }

  fun looksLikeChallengePage(html: String): Boolean {
    val lower = html.lowercase(Locale.US)
    return (lower.contains("just a moment...") && lower.contains("cloudflare")) ||
      lower.contains("cf-browser-verification") ||
      lower.contains("enable javascript and cookies to continue")
  }

  fun isAlbumPageUrl(url: String): Boolean =
    url.lowercase(Locale.US).contains("/game-soundtracks/album/")

  fun containsSonglistMarkup(html: String): Boolean =
    html.contains("id=\"songlist\"", ignoreCase = true) ||
      html.contains("id='songlist'", ignoreCase = true)

  fun normalizeUrl(rawUrl: String): String {
    val trimmed = rawUrl.trim()
    return when {
      trimmed.startsWith("https://", ignoreCase = true) ||
        trimmed.startsWith("http://", ignoreCase = true) -> trimmed
      trimmed.startsWith("//") -> "https:$trimmed"
      trimmed.startsWith("/") -> "${KhinsiderClient.BASE_URL}$trimmed"
      else -> "${KhinsiderClient.BASE_URL}/$trimmed"
    }
  }

  fun extractAlbumSlug(albumUrl: String): String {
    val marker = "/game-soundtracks/album/"
    val idx = albumUrl.indexOf(marker, ignoreCase = true)
    if (idx < 0) return albumUrl.hashCode().toString()
    return albumUrl.substring(idx + marker.length)
      .substringBefore('/')
      .substringBefore('?')
      .substringBefore('#')
      .trim()
      .ifBlank { albumUrl.hashCode().toString() }
  }

  fun parseSearchResultsHtml(html: String): List<OstAlbumSummary> {
    val seen = linkedMapOf<String, OstAlbumSummary>()
    for (rowMatch in ROW_REGEX.findAll(html)) {
      val rowHtml = rowMatch.groupValues[1]
      val anchors = ANCHOR_REGEX.findAll(rowHtml).toList()
      val albumAnchor = anchors.firstOrNull { match ->
        val href = match.groupValues[1]
        isAlbumLinkWithoutSongFile(href)
      } ?: continue

      val href = albumAnchor.groupValues[1]
      val albumUrl = normalizeUrl(href)
      val slug = extractAlbumSlug(albumUrl)
      val candidateTitle = anchors
        .filter { isAlbumLinkWithoutSongFile(it.groupValues[1]) }
        .map { cleanText(it.groupValues[2]) }
        .firstOrNull { it.isNotBlank() }
        ?: slug.replace('-', ' ')

      val artUrl = IMG_REGEX.find(rowHtml)?.groupValues?.get(1)
        ?.takeIf { !it.contains("icon", ignoreCase = true) && !it.contains("logo", ignoreCase = true) }
        ?.let(::normalizeUrl)

      val cells = CELL_REGEX.findAll(rowHtml)
        .map { cleanText(it.groupValues[1]) }
        .filter { it.isNotBlank() && it != candidateTitle }
        .take(3)
        .toList()
      val subtitle = cells.joinToString(" • ")

      seen.putIfAbsent(
        slug,
        OstAlbumSummary(
          slug = slug,
          title = candidateTitle,
          albumUrl = albumUrl,
          artworkUrl = artUrl,
          subtitle = subtitle
        )
      )
    }

    // Fallback scan for direct anchor lists if KHInsider uses non-table cards
    if (seen.isEmpty()) {
      for (match in ANCHOR_REGEX.findAll(html)) {
        val href = match.groupValues[1]
        if (!isAlbumLinkWithoutSongFile(href)) continue
        val albumUrl = normalizeUrl(href)
        val slug = extractAlbumSlug(albumUrl)
        val title = cleanText(match.groupValues[2])
        if (title.isBlank() || title.equals("album", ignoreCase = true)) continue
        seen.putIfAbsent(
          slug,
          OstAlbumSummary(
            slug = slug,
            title = title,
            albumUrl = albumUrl
          )
        )
      }
    }
    return seen.values.toList()
  }

  private fun isAlbumLinkWithoutSongFile(href: String): Boolean {
    val lower = href.lowercase(Locale.US)
    if (!lower.contains("/game-soundtracks/album/")) return false
    val tail = lower.substringAfter("/game-soundtracks/album/").trimEnd('/')
    // Album URL has single segment (the album slug); track sub-page URL has slug/song.mp3
    return tail.isNotEmpty() && !tail.contains('/')
  }

  fun rankAlbumsForSection(
    albums: List<OstAlbumSummary>,
    game: PersonaThemeMode,
    version: OstVersionTier
  ): List<OstAlbumSummary> {
    if (albums.isEmpty()) return emptyList()
    return albums.sortedByDescending { album ->
      scoreAlbumForSection(album, game, version)
    }
  }

  fun scoreAlbumForSection(
    album: OstAlbumSummary,
    game: PersonaThemeMode,
    version: OstVersionTier
  ): Int {
    val text = "${album.title} ${album.slug} ${album.subtitle}".lowercase(Locale.US)
    var score = 0

    // Base Persona relevance
    val hasGameMatch = when (game) {
      PersonaThemeMode.P5 -> text.contains("persona 5") || text.contains("persona-5") || text.contains("persona5")
      PersonaThemeMode.P4 -> text.contains("persona 4") || text.contains("persona-4") || text.contains("persona4")
      PersonaThemeMode.P3 -> text.contains("persona 3") || text.contains("persona-3") || text.contains("persona3")
    }
    if (hasGameMatch) score += 200 else score -= 300

    // Spin-off & arrangement penalties unless explicitly requested
    val spinoffs = listOf("dancing", "strikers", "scramble", "tactica", "arena", "ultimax", "persona q", "concert", "live", "drama", "reincarnation", "tribute", "anthology", "piano", "jazz", "vinyl")
    spinoffs.forEach { bad ->
      if (text.contains(bad)) score -= 180
    }

    if (text.contains("original soundtrack") || text.contains("official soundtrack") || text.contains("complete soundtrack")) {
      score += 120
    }
    if (text.contains("gamerip")) {
      score -= 35
    }

    when (game) {
      PersonaThemeMode.P5 -> when (version) {
        OstVersionTier.ORIGINAL -> {
          if (text.contains("royal") || text.contains("flush")) score -= 220 else score += 80
        }
        OstVersionTier.REMAKE -> {
          if (text.contains("royal")) score += 220 else score -= 200
        }
      }
      PersonaThemeMode.P4 -> when (version) {
        OstVersionTier.ORIGINAL -> {
          if (text.contains("golden") || text.contains("animation")) score -= 220 else score += 80
        }
        OstVersionTier.REMAKE -> {
          if (text.contains("golden")) score += 220 else score -= 200
        }
      }
      PersonaThemeMode.P3 -> when (version) {
        OstVersionTier.ORIGINAL -> {
          if (text.contains("reload") || text.contains("aigis") || text.contains("movie")) score -= 220 else score += 80
          if (text.contains("fes")) score += 20
        }
        OstVersionTier.REMAKE -> {
          if (text.contains("reload")) score += 220 else if (text.contains("aigis")) score += 140 else score -= 200
        }
      }
    }

    return score
  }

  fun extractAlbumTitle(html: String): String? {
    H2_TAG_REGEX.find(html)?.groupValues?.get(1)?.let { h2 ->
      val clean = cleanText(h2)
      if (clean.isNotBlank() &&
        !clean.equals("search", ignoreCase = true) &&
        !clean.contains("khinsider", ignoreCase = true)
      ) {
        return clean
      }
    }
    TITLE_TAG_REGEX.find(html)?.groupValues?.get(1)?.let { titleRaw ->
      val clean = cleanText(titleRaw)
        .replace(Regex("\\s*-\\s*Download.*$", RegexOption.IGNORE_CASE), "")
        .replace(Regex("\\s*MP3.*KHInsider.*$", RegexOption.IGNORE_CASE), "")
        .trim()
      if (clean.isNotBlank()) return clean
    }
    return null
  }

  fun extractAlbumCoverUrl(html: String): String? {
    ALBUM_ART_DIV_REGEX.find(html)?.groupValues?.get(1)?.let { block ->
      val img = IMG_REGEX.find(block)?.groupValues?.get(1)
      if (!img.isNullOrBlank()) return normalizeUrl(img)
    }
    for (match in IMG_REGEX.findAll(html)) {
      val src = match.groupValues[1]
      val lower = src.lowercase(Locale.US)
      if ((lower.contains("vgmsite.com") || lower.contains("album") || lower.contains("cover")) &&
        !lower.contains("logo") &&
        !lower.contains("favicon")
      ) {
        return normalizeUrl(src)
      }
    }
    return null
  }

  fun parseAlbumPageHtml(
    html: String,
    albumUrl: String,
    fallbackTitle: String,
    fallbackArtwork: String?,
    game: PersonaThemeMode,
    version: OstVersionTier,
    resolvedStreamCache: Map<String, String> = emptyMap()
  ): KhinsiderAlbumFetchResult {
    val slug = extractAlbumSlug(albumUrl)
    val albumTitle = extractAlbumTitle(html) ?: fallbackTitle
    val artworkUrl = extractAlbumCoverUrl(html) ?: fallbackArtwork

    val songlistHtml = SONGLIST_TABLE_REGEX.find(html)?.groupValues?.get(1) ?: html
    val tracks = mutableListOf<OstTrack>()
    val seenTrackPages = mutableSetOf<String>()
    var sequentialIndex = 0

    for (rowMatch in ROW_REGEX.findAll(songlistHtml)) {
      val fullRow = rowMatch.value
      val lowerRow = fullRow.lowercase(Locale.US)
      if (lowerRow.contains("songlist_header") || lowerRow.contains("songlist_footer")) continue

      val rowContent = rowMatch.groupValues[1]
      val anchors = ANCHOR_REGEX.findAll(rowContent).toList()
      val trackAnchors = anchors.filter { match ->
        val href = match.groupValues[1].lowercase(Locale.US)
        href.contains("/game-soundtracks/album/") &&
          (href.endsWith(".mp3") || href.endsWith(".flac") || href.endsWith(".m4a") ||
            href.endsWith(".ogg") || href.endsWith(".wav") ||
            href.substringAfter("/game-soundtracks/album/").contains('/'))
      }
      if (trackAnchors.isEmpty()) continue

      val trackPageUrl = normalizeUrl(trackAnchors.first().groupValues[1])
      if (!seenTrackPages.add(trackPageUrl)) continue
      sequentialIndex += 1

      val rawCells = CELL_REGEX.findAll(rowContent).map { cleanText(it.groupValues[1]) }.toList()

      val durationMs = trackAnchors
        .map { cleanText(it.groupValues[2]) }
        .plus(rawCells)
        .firstNotNullOfOrNull { parseDurationToMs(it) }
        ?: 0L

      val parsedTrackNum = rawCells
        .firstNotNullOfOrNull { cell ->
          TRACK_NUM_REGEX.find(cell)?.groupValues?.get(1)?.toIntOrNull()
        }
        ?: sequentialIndex

      val rawTitle = trackAnchors
        .map { cleanText(it.groupValues[2]) }
        .firstOrNull { text ->
          text.isNotBlank() &&
            !DURATION_REGEX.matches(text) &&
            !text.equals("download", ignoreCase = true) &&
            !text.equals("play", ignoreCase = true)
        }
        ?: deriveTitleFromTrackUrl(trackPageUrl)

      val cleanTitle = cleanTrackTitle(rawTitle)
      val cachedStream = resolvedStreamCache[trackPageUrl].orEmpty()

      tracks.add(
        OstTrack(
          id = "kh_${game.key}_${version.key}_${trackPageUrl.hashCode().toUInt()}",
          title = cleanTitle,
          artist = "Atlus Sound Team",
          albumTitle = albumTitle,
          game = game,
          version = version,
          streamUrl = cachedStream,
          artworkUrl = artworkUrl,
          durationMs = durationMs,
          trackNumber = parsedTrackNum,
          isPreview = false,
          isCustom = false,
          externalTrackUrl = trackPageUrl,
          sourceType = OstSourceType.KHINSIDER,
          trackPageUrl = trackPageUrl
        )
      )
    }

    val summary = OstAlbumSummary(
      slug = slug,
      title = albumTitle,
      albumUrl = albumUrl,
      artworkUrl = artworkUrl,
      subtitle = if (tracks.isNotEmpty()) "${tracks.size} full tracks" else ""
    )
    return KhinsiderAlbumFetchResult(album = summary, tracks = tracks)
  }

  fun parseDirectAudioUrl(html: String): String? {
    val candidates = mutableListOf<String>()

    AUDIO_TAG_REGEX.findAll(html).forEach { match ->
      candidates.add(normalizeUrl(unescapeHtml(match.groupValues[1])))
    }
    SOURCE_TAG_REGEX.findAll(html).forEach { match ->
      candidates.add(normalizeUrl(unescapeHtml(match.groupValues[1])))
    }
    ANCHOR_REGEX.findAll(html).forEach { match ->
      val href = unescapeHtml(match.groupValues[1]).trim()
      val lower = href.lowercase(Locale.US)
      if ((lower.contains(".mp3") || lower.contains(".m4a") || lower.contains(".ogg") ||
          lower.contains(".aac") || lower.contains(".wav")) &&
        !lower.contains("/game-soundtracks/album/")
      ) {
        candidates.add(normalizeUrl(href))
      }
    }

    if (candidates.isEmpty()) return null
    return candidates.firstOrNull { it.lowercase(Locale.US).contains(".mp3") }
      ?: candidates.firstOrNull { it.lowercase(Locale.US).contains(".m4a") }
      ?: candidates.firstOrNull { it.lowercase(Locale.US).contains(".ogg") }
      ?: candidates.firstOrNull()
  }

  fun parseDurationToMs(text: String): Long? {
    val match = DURATION_REGEX.find(text.trim()) ?: return null
    val minutes = match.groupValues[1].toLongOrNull() ?: return null
    val seconds = match.groupValues[2].toLongOrNull() ?: return null
    return ((minutes * 60L) + seconds) * 1000L
  }

  fun cleanTrackTitle(raw: String): String {
    var s = raw.trim()
    s = s.replace(Regex("\\.(mp3|flac|m4a|ogg|wav)$", RegexOption.IGNORE_CASE), "")
    s = s.replace(Regex("^\\d{1,3}[.\\-\\s]+"), "")
    return s.trim().ifBlank { raw.trim() }
  }

  private fun deriveTitleFromTrackUrl(url: String): String {
    val last = url.substringAfterLast('/').substringBefore('?')
    return try {
      cleanTrackTitle(URLDecoder.decode(last, "UTF-8").replace('+', ' '))
    } catch (_: Exception) {
      cleanTrackTitle(last)
    }
  }

  fun cleanText(fragment: String): String {
    val stripped = TAG_REGEX.replace(fragment, " ")
    return unescapeHtml(stripped).replace(WHITESPACE_REGEX, " ").trim()
  }

  fun unescapeHtml(input: String): String {
    var result = input
      .replace("&amp;", "&")
      .replace("&quot;", "\"")
      .replace("&#039;", "'")
      .replace("&#39;", "'")
      .replace("&apos;", "'")
      .replace("&lt;", "<")
      .replace("&gt;", ">")
      .replace("&nbsp;", " ")
      .replace("&ndash;", "-")
      .replace("&mdash;", "—")
    result = Regex("&#(\\d+);").replace(result) { m ->
      val code = m.groupValues[1].toIntOrNull()
      if (code != null && code in 32..0x10FFFF) String(Character.toChars(code)) else m.value
    }
    return result
  }
}
