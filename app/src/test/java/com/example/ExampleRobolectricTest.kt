package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("S.Link", appName)
  }

  @Test
  fun `all 62 bundled audio assets exist in sfx directory`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val files = context.assets.list("sfx")?.toSet() ?: emptySet()
    assertEquals(62, files.size)
    listOf(
      "bgm.mp3", "maxbgm.mp3", "rank1.mp3", "rankbetter.mp3", "rankbig.mp3",
      "card.mp3", "star.mp3", "rk.mp3", "streak.mp3", "press.mp3",
      "menuopen2.mp3", "menuclose.mp3", "switch.mp3", "back1.mp3", "home.mp3",
      "new_0.mp3", "new_21.mp3", "max_1.mp3", "max_r2.mp3", "max_21.mp3"
    ).forEach { expected ->
      assertEquals("Missing $expected", true, files.contains(expected))
    }
  }

  @Test
  fun `voice resolution maps distinct arcanas and rank 10 vs new bond`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val engine = com.example.audio.PersonaSoundEngine(context)
    assertEquals("sfx/new_0.mp3", engine.resolveVoiceAsset("Fool", isMaxRank = false, useRomanceVariant = false))
    assertEquals("sfx/new_1.mp3", engine.resolveVoiceAsset("Magician", isMaxRank = false, useRomanceVariant = false))
    assertEquals("sfx/new_18.mp3", engine.resolveVoiceAsset("Moon", isMaxRank = false, useRomanceVariant = false))
    assertEquals("sfx/max_1.mp3", engine.resolveVoiceAsset("Magician", isMaxRank = true, useRomanceVariant = false))
    assertEquals("sfx/max_6.mp3", engine.resolveVoiceAsset("Lovers", isMaxRank = true, useRomanceVariant = false))
    assertEquals("sfx/max_r6.mp3", engine.resolveVoiceAsset("Lovers", isMaxRank = true, useRomanceVariant = true))
    assertEquals("sfx/max_18.mp3", engine.resolveVoiceAsset("Moon", isMaxRank = true, useRomanceVariant = false))
    assertEquals("sfx/max_21.mp3", engine.resolveVoiceAsset("Aeon", isMaxRank = true, useRomanceVariant = false))
    assertEquals(null, engine.resolveVoiceAsset("Fool", isMaxRank = true, useRomanceVariant = false))
    assertEquals(null, engine.resolveVoiceAsset("Judgement", isMaxRank = true, useRomanceVariant = false))
    engine.releaseAll()
  }

  @Test
  fun `ost catalog cache serialization round trips cleanly`() {
    val track = com.example.model.OstTrack(
      id = "p5_remake_123",
      title = "I Believe",
      artist = "Lyn",
      albumTitle = "Persona 5 Royal Original Soundtrack",
      game = com.example.model.PersonaThemeMode.P5,
      version = com.example.model.OstVersionTier.REMAKE,
      streamUrl = "https://audio-ssl.itunes.apple.com/sample.m4a",
      artworkUrl = "https://example.com/art300.jpg",
      durationMs = 30_000L,
      trackNumber = 12,
      isPreview = true,
      isCustom = false,
      externalTrackUrl = "https://music.apple.com/track/123"
    )
    val key = com.example.model.OstSectionKey(
      com.example.model.PersonaThemeMode.P5,
      com.example.model.OstVersionTier.REMAKE
    ).storageKey
    val json = com.example.data.OstCatalogParsing.serializeCatalogCacheJson(mapOf(key to listOf(track)))
    val restored = com.example.data.OstCatalogParsing.parseCatalogCacheJson(json)
    assertEquals(1, restored[key]?.size)
    assertEquals("I Believe", restored[key]?.firstOrNull()?.title)
    assertEquals(com.example.model.PersonaThemeMode.P5, restored[key]?.firstOrNull()?.game)
    assertEquals(com.example.model.OstVersionTier.REMAKE, restored[key]?.firstOrNull()?.version)
  }

  @Test
  fun `ost itunes search json parser extracts valid tracks`() {
    val sampleJson = """
      {
        "resultCount": 1,
        "results": [
          {
            "trackId": 987654,
            "trackName": "Life Will Change",
            "artistName": "Lyn",
            "collectionName": "Persona 5 Original Soundtrack",
            "artworkUrl100": "https://example.com/100x100bb.jpg",
            "previewUrl": "https://example.com/preview.m4a",
            "trackViewUrl": "https://music.apple.com/track/987654",
            "trackTimeMillis": 261000,
            "trackNumber": 4
          }
        ]
      }
    """.trimIndent()
    val parsed = com.example.data.OstCatalogParsing.parseItunesSearchJson(sampleJson)
    assertEquals(1, parsed.size)
    assertEquals("Life Will Change", parsed.first().trackName)
    assertEquals(987654L, parsed.first().trackId)
    assertEquals(4, parsed.first().trackNumber)
  }

  @Test
  fun `khinsider search html parser and album ranker pick exact remake and og editions`() {
    val html = """
      <table class="albumList">
        <tr>
          <td><img src="https://vgmsite.com/album_art/p5.jpg"></td>
          <td><a href="/game-soundtracks/album/persona-5-original-soundtrack">PERSONA5 ORIGINAL SOUNDTRACK</a></td>
          <td>PS4</td>
          <td>2017</td>
        </tr>
        <tr>
          <td><img src="https://vgmsite.com/album_art/p5r.jpg"></td>
          <td><a href="/game-soundtracks/album/persona-5-royal-original-soundtrack">Persona 5 Royal Original Soundtrack</a></td>
          <td>Switch</td>
          <td>2022</td>
        </tr>
      </table>
    """.trimIndent()
    val albums = com.example.data.KhinsiderHtmlParser.parseSearchResultsHtml(html)
    assertEquals(2, albums.size)

    val ogTop = com.example.data.KhinsiderHtmlParser.rankAlbumsForSection(
      albums,
      com.example.model.PersonaThemeMode.P5,
      com.example.model.OstVersionTier.ORIGINAL
    ).first()
    assertEquals("persona-5-original-soundtrack", ogTop.slug)

    val remakeTop = com.example.data.KhinsiderHtmlParser.rankAlbumsForSection(
      albums,
      com.example.model.PersonaThemeMode.P5,
      com.example.model.OstVersionTier.REMAKE
    ).first()
    assertEquals("persona-5-royal-original-soundtrack", remakeTop.slug)
  }

  @Test
  fun `khinsider album songlist and track audio page extract tracks and mp3 url`() {
    val albumHtml = """
      <h2>Persona 4 Golden Official Soundtrack</h2>
      <div class="albumImage"><img src="https://vgmsite.com/album_art/p4g.jpg"></div>
      <table id="songlist">
        <tr id="songlist_header"><th>Song Name</th><th>Length</th></tr>
        <tr>
          <td>1.</td>
          <td><a href="/game-soundtracks/album/persona-4-golden/01.%20Shadow%20World.mp3">Shadow World</a></td>
          <td><a href="/game-soundtracks/album/persona-4-golden/01.%20Shadow%20World.mp3">4:41</a></td>
        </tr>
        <tr>
          <td>2.</td>
          <td><a href="/game-soundtracks/album/persona-4-golden/02.%20Time%20To%20Make%20History.mp3">Time To Make History</a></td>
          <td><a href="/game-soundtracks/album/persona-4-golden/02.%20Time%20To%20Make%20History.mp3">2:32</a></td>
        </tr>
        <tr id="songlist_footer"><td></td></tr>
      </table>
    """.trimIndent()

    val parsed = com.example.data.KhinsiderHtmlParser.parseAlbumPageHtml(
      html = albumHtml,
      albumUrl = "https://downloads.khinsider.com/game-soundtracks/album/persona-4-golden",
      fallbackTitle = "Persona 4 Golden",
      fallbackArtwork = null,
      game = com.example.model.PersonaThemeMode.P4,
      version = com.example.model.OstVersionTier.REMAKE
    )
    assertEquals(2, parsed.tracks.size)
    assertEquals("Shadow World", parsed.tracks[0].title)
    assertEquals(281_000L, parsed.tracks[0].durationMs)
    assertEquals(com.example.model.OstSourceType.KHINSIDER, parsed.tracks[0].sourceType)
    assertEquals(true, parsed.tracks[0].requiresLazyResolution)

    val trackSubPageHtml = """
      <html><body>
        <audio id="audio" controls src="https://vgmsite.com/soundtracks/persona-4-golden/01.%20Shadow%20World.mp3"></audio>
      </body></html>
    """.trimIndent()
    val directMp3 = com.example.data.KhinsiderHtmlParser.parseDirectAudioUrl(trackSubPageHtml)
    assertEquals("https://vgmsite.com/soundtracks/persona-4-golden/01.%20Shadow%20World.mp3", directMp3)

    // Verify lazy KHInsider tracks round-trip cleanly through catalog JSON even before streamUrl is resolved
    val key = com.example.model.OstSectionKey(
      com.example.model.PersonaThemeMode.P4,
      com.example.model.OstVersionTier.REMAKE
    ).storageKey
    val json = com.example.data.OstCatalogParsing.serializeCatalogCacheJson(mapOf(key to parsed.tracks))
    val restored = com.example.data.OstCatalogParsing.parseCatalogCacheJson(json)
    assertEquals(2, restored[key]?.size)
    assertEquals(com.example.model.OstSourceType.KHINSIDER, restored[key]?.firstOrNull()?.sourceType)
    assertEquals(true, restored[key]?.firstOrNull()?.requiresLazyResolution)
  }
}
