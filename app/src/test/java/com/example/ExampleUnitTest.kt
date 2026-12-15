package com.example

import com.example.data.CalendarCountdownHelper
import com.example.data.CustomCalendarDeadline
import com.example.model.DayPeriod
import com.example.model.LunarClockHelper
import com.example.model.PersonaThemeMode
import org.junit.Assert.*
import org.junit.Test
import java.util.Calendar

/**
 * Unit tests for local JVM verification.
 */
class ExampleUnitTest {
  @Test
  fun addition_isCorrect() {
    assertEquals(4, 2 + 2)
  }

  @Test
  fun dayPeriods_coverAllSevenBlocks_andRespectCustomAfterSchool() {
    val defaultAfterSchool = 13 * 60 // 1:00 PM
    assertEquals(DayPeriod.DARK_HOUR, LunarClockHelper.periodFor(0, 0, defaultAfterSchool))
    assertEquals(DayPeriod.DARK_HOUR, LunarClockHelper.periodFor(0, 59, defaultAfterSchool))
    assertEquals(DayPeriod.EARLY_MORNING, LunarClockHelper.periodFor(1, 0, defaultAfterSchool))
    assertEquals(DayPeriod.EARLY_MORNING, LunarClockHelper.periodFor(8, 59, defaultAfterSchool))
    assertEquals(DayPeriod.MORNING, LunarClockHelper.periodFor(9, 0, defaultAfterSchool))
    assertEquals(DayPeriod.MORNING, LunarClockHelper.periodFor(11, 59, defaultAfterSchool))
    assertEquals(DayPeriod.LUNCH_TIME, LunarClockHelper.periodFor(12, 0, defaultAfterSchool))
    assertEquals(DayPeriod.LUNCH_TIME, LunarClockHelper.periodFor(12, 59, defaultAfterSchool))
    assertEquals(DayPeriod.AFTER_SCHOOL, LunarClockHelper.periodFor(13, 0, defaultAfterSchool))
    assertEquals(DayPeriod.AFTER_SCHOOL, LunarClockHelper.periodFor(16, 59, defaultAfterSchool))
    assertEquals(DayPeriod.EVENING, LunarClockHelper.periodFor(17, 0, defaultAfterSchool))
    assertEquals(DayPeriod.EVENING, LunarClockHelper.periodFor(20, 59, defaultAfterSchool))
    assertEquals(DayPeriod.LATE_NIGHT, LunarClockHelper.periodFor(21, 0, defaultAfterSchool))
    assertEquals(DayPeriod.LATE_NIGHT, LunarClockHelper.periodFor(23, 59, defaultAfterSchool))

    // Custom After School = 3:15 PM (15:15)
    val customAfterSchool = 15 * 60 + 15
    assertEquals(DayPeriod.LUNCH_TIME, LunarClockHelper.periodFor(15, 14, customAfterSchool))
    assertEquals(DayPeriod.AFTER_SCHOOL, LunarClockHelper.periodFor(15, 15, customAfterSchool))
    assertEquals(DayPeriod.EVENING, LunarClockHelper.periodFor(17, 0, customAfterSchool))
    assertEquals("3:15 PM", LunarClockHelper.formatMinutesAsClock(customAfterSchool))
  }

  @Test
  fun midnightPeriodTitle_usesDarkHourForP3_andMidnightChannelForP4AndP5() {
    assertEquals("Dark Hour", DayPeriod.DARK_HOUR.titleFor(PersonaThemeMode.P3))
    assertEquals("Midnight Channel", DayPeriod.DARK_HOUR.titleFor(PersonaThemeMode.P4))
    assertEquals("Midnight Channel", DayPeriod.DARK_HOUR.titleFor(PersonaThemeMode.P5))
    assertEquals("Midnight Strike", DayPeriod.DARK_HOUR.scheduleNoteFor(PersonaThemeMode.P3, "Custom Start"))
    assertEquals("Midnight Hour", DayPeriod.DARK_HOUR.scheduleNoteFor(PersonaThemeMode.P5, "Custom Start"))
  }

  @Test
  fun calendarCountdowns_calculateDaysUntilChristmas_andMilestones() {
    val dec12 = CalendarCountdownHelper.dateFor(2026, Calendar.DECEMBER, 12)
    assertEquals(13, CalendarCountdownHelper.daysBetweenLocalDates(dec12, 2026, Calendar.DECEMBER, 25))
    assertEquals(0, CalendarCountdownHelper.daysBetweenLocalDates(dec12, 2026, Calendar.DECEMBER, 12))
    assertEquals(20, CalendarCountdownHelper.daysBetweenLocalDates(dec12, 2027, Calendar.JANUARY, 1))

    val milestones = CalendarCountdownHelper.upcomingAnnualMilestones(dec12)
    val christmas = milestones.first { it.title == "Christmas" }
    assertEquals(13, christmas.daysUntil)
    assertEquals("Christmas", milestones.first().title)

    // After Christmas (Dec 27), next Christmas is 363 days away (next year)
    val dec27 = CalendarCountdownHelper.dateFor(2026, Calendar.DECEMBER, 27)
    val afterXmasMilestones = CalendarCountdownHelper.upcomingAnnualMilestones(dec27)
    val nextChristmas = afterXmasMilestones.first { it.title == "Christmas" }
    assertEquals(363, nextChristmas.daysUntil)
  }

  @Test
  fun rankUpPreviewFlag_andVelvetFortuneDefaults_areValid() {
    val liveCelebration = com.example.viewmodel.RankUpCelebration(
      linkId = "abc",
      newRank = 10,
      arcana = "Lovers",
      role = "Confidant",
      name = "Ann"
    )
    assertFalse(liveCelebration.isPreviewOnly)

    val previewCelebration = com.example.viewmodel.RankUpCelebration(
      linkId = "preview",
      newRank = 9,
      arcana = "Fool",
      role = "Velvet Visitor",
      name = "Protagonist",
      isPreviewOnly = true
    )
    assertTrue(previewCelebration.isPreviewOnly)

    val midnightDate = Calendar.getInstance().apply {
      set(2026, Calendar.DECEMBER, 12, 0, 15, 0)
    }.time
    val (period, _, _) = LunarClockHelper.currentPeriodAndClock(midnightDate, 13 * 60)
    assertEquals(DayPeriod.DARK_HOUR, period)
    assertEquals("Dark Hour", period.titleFor(PersonaThemeMode.P3))
    assertEquals("Midnight Channel", period.titleFor(PersonaThemeMode.P5))
  }

  @Test
  fun p4WeatherResolution_respectsOverrideAndMidnightFog() {
    val daytime = Calendar.getInstance().apply {
      set(2026, Calendar.DECEMBER, 15, 15, 15, 0)
    }.time
    assertEquals(
      com.example.model.P4WeatherCondition.MIDNIGHT_FOG,
      com.example.model.P4WeatherCondition.resolveFor(
        com.example.model.P4WeatherCondition.AUTO,
        DayPeriod.DARK_HOUR,
        daytime
      )
    )
    assertEquals(
      com.example.model.P4WeatherCondition.RAINY,
      com.example.model.P4WeatherCondition.resolveFor(
        com.example.model.P4WeatherCondition.RAINY,
        DayPeriod.DARK_HOUR,
        daytime
      )
    )
    val autoDay = com.example.model.P4WeatherCondition.resolveFor(
      com.example.model.P4WeatherCondition.AUTO,
      DayPeriod.AFTER_SCHOOL,
      daytime
    )
    assertNotEquals(com.example.model.P4WeatherCondition.AUTO, autoDay)
    assertNotEquals(com.example.model.P4WeatherCondition.MIDNIGHT_FOG, autoDay)
    assertEquals(
      com.example.model.P4WeatherCondition.CLOUDY,
      com.example.model.P4WeatherCondition.fromKey("cloudy")
    )
    assertEquals(
      com.example.model.P4WeatherCondition.AUTO,
      com.example.model.P4WeatherCondition.fromKey("unknown")
    )
  }

  @Test
  fun ostCatalogParsing_distinguishesOriginalVsRemake_andExcludesSpinoffs() {
    assertEquals("Persona 5 OG", com.example.model.OstVersionTier.ORIGINAL.shortLabelFor(PersonaThemeMode.P5))
    assertEquals("Persona 5 Royal", com.example.model.OstVersionTier.REMAKE.shortLabelFor(PersonaThemeMode.P5))
    assertEquals("Persona 4 OG", com.example.model.OstVersionTier.ORIGINAL.shortLabelFor(PersonaThemeMode.P4))
    assertEquals("Persona 4 Golden", com.example.model.OstVersionTier.REMAKE.shortLabelFor(PersonaThemeMode.P4))
    assertEquals("Persona 3 OG", com.example.model.OstVersionTier.ORIGINAL.shortLabelFor(PersonaThemeMode.P3))
    assertEquals("Persona 3 Reload", com.example.model.OstVersionTier.REMAKE.shortLabelFor(PersonaThemeMode.P3))

    assertTrue(
      com.example.data.OstCatalogParsing.matchesSection(
        albumTitle = "Persona 5 Original Soundtrack",
        trackTitle = "Wake Up, Get Up, Get Out There",
        artist = "Atlus Sound Team",
        game = PersonaThemeMode.P5,
        version = com.example.model.OstVersionTier.ORIGINAL
      )
    )
    assertFalse(
      com.example.data.OstCatalogParsing.matchesSection(
        albumTitle = "Persona 5 Royal Original Soundtrack",
        trackTitle = "Colors Flying High",
        artist = "Atlus Sound Team",
        game = PersonaThemeMode.P5,
        version = com.example.model.OstVersionTier.ORIGINAL
      )
    )
    assertTrue(
      com.example.data.OstCatalogParsing.matchesSection(
        albumTitle = "Persona 5 Royal Original Soundtrack",
        trackTitle = "Colors Flying High",
        artist = "Atlus Sound Team",
        game = PersonaThemeMode.P5,
        version = com.example.model.OstVersionTier.REMAKE
      )
    )
    assertFalse(
      com.example.data.OstCatalogParsing.matchesSection(
        albumTitle = "Persona 5: Dancing in Starlight",
        trackTitle = "Groovy",
        artist = "Atlus Sound Team",
        game = PersonaThemeMode.P5,
        version = com.example.model.OstVersionTier.ORIGINAL
      )
    )
    assertTrue(
      com.example.data.OstCatalogParsing.matchesSection(
        albumTitle = "Persona 3 Reload Original Soundtrack",
        trackTitle = "It's Going Down Now",
        artist = "Azumi Takahashi & Lotus Juice",
        game = PersonaThemeMode.P3,
        version = com.example.model.OstVersionTier.REMAKE
      )
    )
    assertTrue(
      com.example.data.OstCatalogParsing.matchesSection(
        albumTitle = "Persona 4 Golden Original Soundtrack",
        trackTitle = "Shadow World",
        artist = "Atlus Sound Team",
        game = PersonaThemeMode.P4,
        version = com.example.model.OstVersionTier.REMAKE
      )
    )
  }

  @Test
  fun ostRepeatMode_andArtworkAndDtoMapping_workCorrectly() {
    assertEquals(com.example.model.OstRepeatMode.ALL, com.example.model.OstRepeatMode.OFF.next())
    assertEquals(com.example.model.OstRepeatMode.ONE, com.example.model.OstRepeatMode.ALL.next())
    assertEquals(com.example.model.OstRepeatMode.OFF, com.example.model.OstRepeatMode.ONE.next())

    assertEquals(
      "https://is1-ssl.mzstatic.com/image/thumb/Music/300x300bb.jpg",
      com.example.data.OstCatalogParsing.upgradeArtworkUrl(
        "https://is1-ssl.mzstatic.com/image/thumb/Music/100x100bb.jpg"
      )
    )

    val dto = com.example.data.ItunesSongDto(
      trackId = 123L,
      trackName = "I Believe",
      artistName = "Lyn",
      collectionName = "Persona 5 Royal Original Soundtrack",
      artworkUrl100 = "https://is1-ssl.mzstatic.com/image/thumb/Music/100x100bb.jpg",
      previewUrl = "https://audio-ssl.itunes.apple.com/sample.m4a",
      trackViewUrl = "https://music.apple.com/track/123",
      trackTimeMillis = 270_000L,
      trackNumber = 12
    )
    val mapped = com.example.data.OstCatalogParsing.mapDtoToTrack(
      dto = dto,
      game = PersonaThemeMode.P5,
      version = com.example.model.OstVersionTier.REMAKE
    )
    assertNotNull(mapped)
    assertEquals("I Believe", mapped?.title)
    assertEquals("https://is1-ssl.mzstatic.com/image/thumb/Music/300x300bb.jpg", mapped?.artworkUrl)
    assertEquals(PersonaThemeMode.P5, mapped?.game)
    assertEquals(com.example.model.OstVersionTier.REMAKE, mapped?.version)
  }
}
