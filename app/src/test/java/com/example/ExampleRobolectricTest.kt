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

  @Test
  fun `ost library parsing infers extensions sanitizes filenames and round trips offline records and playlists`() {
    assertEquals("m4a", com.example.data.OstLibraryParsing.inferAudioExtension("https://example.com/track.M4A?token=1"))
    assertEquals("ogg", com.example.data.OstLibraryParsing.inferAudioExtension("https://example.com/track.ogg#frag"))
    assertEquals("mp3", com.example.data.OstLibraryParsing.inferAudioExtension("https://example.com/audio"))

    val safeName = com.example.data.OstLibraryParsing.buildSafeFileName("kh_p5:1", "Beneath the Mask (Rain)!", "mp3")
    assertEquals(true, safeName.endsWith(".mp3"))
    assertEquals(false, safeName.contains(" "))
    assertEquals(false, safeName.contains(":"))

    val publicName = com.example.data.OstLibraryParsing.buildPublicDisplayFileName("Reach Out: Truth/Mix?", "mp3")
    assertEquals("Reach Out_ Truth_Mix_.mp3", publicName)

    val track = com.example.model.OstTrack(
      id = "kh_p3r_01",
      title = "It's Going Down Now",
      artist = "Azumi Takahashi",
      albumTitle = "Persona 3 Reload OST",
      game = com.example.model.PersonaThemeMode.P3,
      version = com.example.model.OstVersionTier.REMAKE,
      streamUrl = "file:///data/user/0/app/files/ost_offline/kh_p3r_01.mp3",
      durationMs = 186_000L,
      trackNumber = 1,
      isPreview = false,
      sourceType = com.example.model.OstSourceType.KHINSIDER
    )

    val offlineRecord = com.example.model.OfflineOstRecord(
      track = track,
      localFilePath = "/data/user/0/app/files/ost_offline/kh_p3r_01.mp3",
      sizeBytes = 4_200_000L,
      exportedToDownloads = true,
      downloadedAtMs = 1_700_000_000_000L
    )
    val offlineJson = com.example.data.OstLibraryParsing.serializeOfflineRecordsJson(listOf(offlineRecord))
    val restoredRecords = com.example.data.OstLibraryParsing.parseOfflineRecordsJson(offlineJson)
    assertEquals(1, restoredRecords.size)
    assertEquals("It's Going Down Now", restoredRecords.first().track.title)
    assertEquals(4_200_000L, restoredRecords.first().sizeBytes)
    assertEquals(true, restoredRecords.first().exportedToDownloads)

    val playlist = com.example.model.OstPlaylist(
      id = "pl_velvet_1",
      name = "Tartarus Bosses",
      createdAtMs = 1_700_000_123_000L,
      tracks = listOf(track)
    )
    val playlistJson = com.example.data.OstLibraryParsing.serializePlaylistsJson(listOf(playlist))
    val restoredPlaylists = com.example.data.OstLibraryParsing.parsePlaylistsJson(playlistJson)
    assertEquals(1, restoredPlaylists.size)
    assertEquals("Tartarus Bosses", restoredPlaylists.first().name)
    assertEquals(1, restoredPlaylists.first().tracks.size)
    assertEquals("kh_p3r_01", restoredPlaylists.first().tracks.first().id)
  }

  @Test
  fun `ost library manager handles custom playlist crud and background audio preference persists`() {
    kotlinx.coroutines.runBlocking {
      val context = ApplicationProvider.getApplicationContext<Context>()
      val prefs = com.example.data.AppPreferences(context)
      assertEquals(true, prefs.backgroundAudioEnabled)
      prefs.backgroundAudioEnabled = false
      assertEquals(false, prefs.backgroundAudioEnabled)
      prefs.backgroundAudioEnabled = true

      val repo = com.example.data.OstCatalogRepository(prefs)
      val manager = com.example.data.OstLibraryManager(context, prefs, repo)

      val track1 = com.example.model.OstTrack(
        id = "track_1",
        title = "Last Surprise",
        artist = "Lyn",
        albumTitle = "Persona 5 OST",
        game = com.example.model.PersonaThemeMode.P5,
        version = com.example.model.OstVersionTier.ORIGINAL,
        streamUrl = "https://example.com/last_surprise.mp3",
        durationMs = 230_000L,
        isPreview = false,
        sourceType = com.example.model.OstSourceType.KHINSIDER
      )
      val track2 = track1.copy(id = "track_2", title = "Take Over")

      val created = manager.createPlaylist("Palace Stealth", initialTrack = track1)
      assertEquals("Palace Stealth", created.name)
      assertEquals(1, manager.playlists.value.first { it.id == created.id }.tracks.size)

      // Duplicate add should be ignored
      val dupAdded = manager.addTrackToPlaylist(created.id, track1)
      assertEquals(false, dupAdded)
      assertEquals(1, manager.playlists.value.first { it.id == created.id }.tracks.size)

      // Distinct track add should succeed
      val addedSecond = manager.addTrackToPlaylist(created.id, track2)
      assertEquals(true, addedSecond)
      assertEquals(2, manager.playlists.value.first { it.id == created.id }.tracks.size)

      // Rename
      assertEquals(true, manager.renamePlaylist(created.id, "Mementos Drive"))
      assertEquals("Mementos Drive", manager.playlists.value.first { it.id == created.id }.name)

      // Remove one track
      assertEquals(true, manager.removeTrackFromPlaylist(created.id, track1.id))
      assertEquals(listOf("track_2"), manager.playlists.value.first { it.id == created.id }.tracks.map { it.id })

      // Verify persistence across new manager instance
      val reloadedManager = com.example.data.OstLibraryManager(context, prefs, repo)
      assertEquals("Mementos Drive", reloadedManager.playlists.value.first { it.id == created.id }.name)
      assertEquals(1, reloadedManager.playlists.value.first { it.id == created.id }.tracks.size)

      // Delete playlist
      assertEquals(true, reloadedManager.deletePlaylist(created.id))
      assertEquals(null, reloadedManager.playlists.value.firstOrNull { it.id == created.id })
    }
  }
}

