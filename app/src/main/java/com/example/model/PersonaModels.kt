package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import java.util.Calendar
import java.util.Date

enum class PersonaThemeMode(val key: String, val displayName: String, val subtitle: String) {
  P3("p3", "Persona 3 Reload", "Cyan Aquatic (Default)"),
  P4("p4", "Persona 4 Golden", "Inaba Sun"),
  P5("p5", "Persona 5 Royal", "Phantom Red");

  companion object {
    fun fromKey(raw: String?): PersonaThemeMode =
      entries.firstOrNull { it.key.equals(raw, ignoreCase = true) } ?: P3
  }
}

enum class MainTab(val label: String) {
  STATUS("Home"),
  BONDS("Bonds"),
  ARCANA("Arcana"),
  STATS("Stats"),
  MUSIC("Music"),
  SYSTEM("System")
}

enum class BondSortOption(val label: String) {
  RECENT("Recent"),
  RANK_DESC("Rank High"),
  RANK_ASC("Rank Low"),
  ARCANA("Arcana")
}

enum class DayPeriod(val title: String) {
  EARLY_MORNING("Early Morning"),
  MORNING("Morning"),
  LUNCH_TIME("Lunch Time"),
  AFTER_SCHOOL("After School"),
  EVENING("Evening"),
  LATE_NIGHT("Late Night"),
  DARK_HOUR("Dark Hour");

  fun titleFor(mode: PersonaThemeMode): String = when {
    this == DARK_HOUR && mode != PersonaThemeMode.P3 -> "Midnight Channel"
    else -> title
  }

  fun scheduleNoteFor(mode: PersonaThemeMode, customAfterSchoolNote: String): String = when (this) {
    DARK_HOUR -> if (mode == PersonaThemeMode.P3) "Midnight Strike" else "Midnight Hour"
    EARLY_MORNING -> "Before Class"
    MORNING -> "Morning Block"
    LUNCH_TIME -> "Midday Break"
    AFTER_SCHOOL -> customAfterSchoolNote
    EVENING -> "Evening / Social"
    LATE_NIGHT -> "Night Studies"
  }
}

data class ArcanaDefinition(
  val name: String,
  val roman: String,
  val p3Col: Int,
  val p3Row: Int,
  val p5Col: Int,
  val p5Row: Int
)

val ARCANAS: List<ArcanaDefinition> = listOf(
  ArcanaDefinition("Fool", "0", 1, 0, 0, 0),
  ArcanaDefinition("Magician", "I", 2, 0, 1, 0),
  ArcanaDefinition("Priestess", "II", 3, 0, 2, 0),
  ArcanaDefinition("Empress", "III", 4, 0, 3, 0),
  ArcanaDefinition("Emperor", "IV", 0, 1, 4, 0),
  ArcanaDefinition("Hierophant", "V", 1, 1, 5, 0),
  ArcanaDefinition("Lovers", "VI", 2, 1, 6, 0),
  ArcanaDefinition("Chariot", "VII", 3, 1, 0, 1),
  ArcanaDefinition("Justice", "VIII", 4, 1, 1, 1),
  ArcanaDefinition("Hermit", "IX", 0, 2, 2, 1),
  ArcanaDefinition("Fortune", "X", 1, 2, 3, 1),
  ArcanaDefinition("Strength", "XI", 2, 2, 4, 1),
  ArcanaDefinition("Hanged Man", "XII", 3, 2, 5, 1),
  ArcanaDefinition("Death", "XIII", 4, 2, 6, 1),
  ArcanaDefinition("Temperance", "XIV", 0, 3, 0, 2),
  ArcanaDefinition("Devil", "XV", 1, 3, 1, 2),
  ArcanaDefinition("Tower", "XVI", 2, 3, 2, 2),
  ArcanaDefinition("Star", "XVII", 3, 3, 3, 2),
  ArcanaDefinition("Moon", "XVIII", 4, 3, 4, 2),
  ArcanaDefinition("Sun", "XIX", 0, 4, 5, 2),
  ArcanaDefinition("Judgement", "XX", 1, 4, 6, 2),
  ArcanaDefinition("Aeon", "XX", 2, 4, 6, 2),
  ArcanaDefinition("World", "XXI", 4, 4, 6, 2),
  ArcanaDefinition("Faith", "—", 2, 1, 6, 0),
  ArcanaDefinition("Councillor", "—", 1, 1, 5, 0)
)

data class StatDefinition(
  val name: String,
  val maxRank: Int,
  val rankPointThresholds: List<Int>,
  val titles: List<String>
) {
  fun pointsNeededForRank(rank: Int): Int {
    if (rankPointThresholds.size < 2) return 1
    val idx = (rank - 1).coerceIn(0, rankPointThresholds.size - 2)
    return (rankPointThresholds[idx + 1] - rankPointThresholds[idx]).coerceAtLeast(1)
  }

  val maxTotalPoints: Int
    get() = rankPointThresholds.lastOrNull() ?: 0

  fun totalPointsAt(rank: Int, stepPoints: Int): Int {
    val clampedRank = rank.coerceIn(1, maxRank)
    if (clampedRank >= maxRank) return maxTotalPoints
    val base = rankPointThresholds.getOrElse(clampedRank - 1) { 0 }
    val stepLimit = pointsNeededForRank(clampedRank)
    return (base + stepPoints.coerceIn(0, stepLimit)).coerceAtMost(maxTotalPoints)
  }

  fun totalPointsNeededForNextRank(rank: Int): Int {
    val clampedRank = rank.coerceIn(1, maxRank)
    return if (clampedRank >= maxRank) {
      maxTotalPoints
    } else {
      rankPointThresholds.getOrElse(clampedRank) { maxTotalPoints }
    }
  }
}

object SocialStatsCatalog {
  // Exact Persona 3 Reload total points needed by rank:
  // Courage: 15 -> 30 -> 45 -> 60 -> 80
  // Charm:   15 -> 30 -> 45 -> 70 -> 100
  // Academics: 20 -> 55 -> 100 -> 155 -> 230
  val p3Stats = listOf(
    StatDefinition(
      name = "Courage",
      maxRank = 6,
      rankPointThresholds = listOf(0, 15, 30, 45, 60, 80),
      titles = listOf("Timid", "Ordinary", "Determined", "Tough", "Fearless", "Badass")
    ),
    StatDefinition(
      name = "Charm",
      maxRank = 6,
      rankPointThresholds = listOf(0, 15, 30, 45, 70, 100),
      titles = listOf("Plain", "Unpolished", "Confident", "Smooth", "Popular", "Charismatic")
    ),
    StatDefinition(
      name = "Academics",
      maxRank = 6,
      rankPointThresholds = listOf(0, 20, 55, 100, 155, 230),
      titles = listOf("Slacker", "Average", "Above Average", "Smart", "Intelligent", "Genius")
    )
  )

  val p4Stats = listOf(
    StatDefinition("Courage", 5, listOf(0, 15, 40, 80, 140), listOf("Average", "Reliable", "Brave", "Daring", "Heroic")),
    StatDefinition("Diligence", 5, listOf(0, 15, 40, 80, 130), listOf("Callow", "Persistent", "Strong", "Thorough", "Rock Solid")),
    StatDefinition("Understanding", 5, listOf(0, 15, 40, 80, 140), listOf("Basic", "Kindly", "Generous", "Motherly", "Saintly")),
    StatDefinition("Expression", 5, listOf(0, 15, 35, 70, 120), listOf("Rough", "Eloquent", "Persuasive", "Touching", "Enthralling")),
    StatDefinition("Knowledge", 5, listOf(0, 20, 60, 120, 200), listOf("Aware", "Informed", "Expert", "Professor", "Sage"))
  )

  val p5Stats = listOf(
    StatDefinition("Knowledge", 5, listOf(0, 20, 60, 120, 200), listOf("Oblivious", "Broad", "Scholarly", "Encyclopedic", "Erudite")),
    StatDefinition("Guts", 5, listOf(0, 15, 40, 80, 130), listOf("Milquetoast", "Bold", "Staunch", "Dauntless", "Lionhearted")),
    StatDefinition("Proficiency", 5, listOf(0, 15, 40, 80, 130), listOf("Bumbling", "Decent", "Skilled", "Masterful", "Transcendent")),
    StatDefinition("Kindness", 5, listOf(0, 15, 40, 80, 135), listOf("Inoffensive", "Considerate", "Empathetic", "Affectionate", "Angelic")),
    StatDefinition("Charm", 5, listOf(0, 15, 40, 80, 135), listOf("Existent", "Interesting", "Memorable", "Stunning", "Debonair"))
  )

  fun definitionsFor(theme: PersonaThemeMode): List<StatDefinition> = when (theme) {
    PersonaThemeMode.P3 -> p3Stats
    PersonaThemeMode.P4 -> p4Stats
    PersonaThemeMode.P5 -> p5Stats
  }

  fun allDefinitions(): List<Pair<PersonaThemeMode, StatDefinition>> = buildList {
    p3Stats.forEach { add(PersonaThemeMode.P3 to it) }
    p4Stats.forEach { add(PersonaThemeMode.P4 to it) }
    p5Stats.forEach { add(PersonaThemeMode.P5 to it) }
  }
}

@Keep
@IgnoreExtraProperties
data class UserSettings(
  @DocumentId val id: String = "",
  val userId: String = "",
  val theme: String = "p3",
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SocialLink(
  @DocumentId val id: String = "",
  val userId: String = "",
  val name: String = "",
  val role: String = "",
  val arcana: String = "Fool",
  val rank: Long = 1L,
  val description: String = "",
  val latestEventNote: String = "",
  val reversed: Boolean = false,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null
) {
  val rankInt: Int get() = rank.toInt().coerceIn(1, 10)
}

@Keep
@IgnoreExtraProperties
data class SocialStat(
  @DocumentId val id: String = "",
  val userId: String = "",
  val themeKey: String = "p3",
  val statName: String = "",
  val rank: Long = 1L,
  val points: Long = 0L,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null
) {
  val rankInt: Int get() = rank.toInt().coerceAtLeast(1)
  val pointsInt: Int get() = points.toInt().coerceAtLeast(0)
}

@Keep
@IgnoreExtraProperties
data class StatTask(
  @DocumentId val id: String = "",
  val userId: String = "",
  val themeKey: String = "p3",
  val title: String = "",
  val statNames: List<String> = emptyList(),
  val pointsPerCompletion: Long = 1L,
  val repeatable: Boolean = true,
  val completionCount: Long = 0L,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null
) {
  val pointsInt: Int get() = pointsPerCompletion.toInt().coerceIn(1, 3)
  val completionCountInt: Int get() = completionCount.toInt().coerceAtLeast(0)
}

data class StatPulseEffect(
  val token: Long,
  val statNames: Set<String>,
  val pointsAdded: Int,
  val leveledUp: Boolean
)

sealed interface UiState<out T> {
  data object Loading : UiState<Nothing>
  data class Success<T>(val data: T) : UiState<T>
  data class Error(val message: String) : UiState<Nothing>
}

data class MoonPhaseInfo(
  val name: String,
  val phaseIndex: Int, // 0..7
  val emoji: String,
  val cycleFraction: Float, // 0f = New Moon, 0.5f = Full Moon
  val daysUntilFullMoon: Int
)

object LunarClockHelper {
  private const val SYNODIC_MONTH = 29.5305882

  fun getMoonPhase(date: Date = Date()): MoonPhaseInfo {
    val cal = Calendar.getInstance().apply { time = date }
    var year = cal.get(Calendar.YEAR)
    var month = cal.get(Calendar.MONTH) + 1
    val day = cal.get(Calendar.DAY_OF_MONTH)
    if (month < 3) {
      year--
      month += 12
    }
    val c = 365.25 * year
    val e = 30.6 * month
    var jd = c + e + day - 694039.09
    jd /= SYNODIC_MONTH
    val bInt = kotlin.math.floor(jd).toInt()
    val frac = (jd - bInt).coerceIn(0.0, 0.999999)
    var phase = kotlin.math.round(frac * 8.0).toInt()
    if (phase >= 8 || phase < 0) phase = 0

    val distToFull = ((0.5 - frac) + 1.0) % 1.0
    val daysToFull = if (phase == 4) {
      0
    } else {
      kotlin.math.ceil(distToFull * SYNODIC_MONTH).toInt().coerceIn(1, 29)
    }

    return when (phase) {
      0 -> MoonPhaseInfo("New Moon", 0, "🌑", frac.toFloat(), daysToFull)
      1 -> MoonPhaseInfo("Waxing Crescent", 1, "🌒", frac.toFloat(), daysToFull)
      2 -> MoonPhaseInfo("First Quarter", 2, "🌓", frac.toFloat(), daysToFull)
      3 -> MoonPhaseInfo("Waxing Gibbous", 3, "🌔", frac.toFloat(), daysToFull)
      4 -> MoonPhaseInfo("Full Moon", 4, "🌕", frac.toFloat(), 0)
      5 -> MoonPhaseInfo("Waning Gibbous", 5, "🌖", frac.toFloat(), daysToFull)
      6 -> MoonPhaseInfo("Third Quarter", 6, "🌗", frac.toFloat(), daysToFull)
      else -> MoonPhaseInfo("Waning Crescent", 7, "🌘", frac.toFloat(), daysToFull)
    }
  }

  fun periodFor(
    hour24: Int,
    minute: Int,
    afterSchoolStartMinutes: Int = 13 * 60
  ): DayPeriod {
    val totalMinutes = hour24.coerceIn(0, 23) * 60 + minute.coerceIn(0, 59)
    val clampedAfterSchool = afterSchoolStartMinutes.coerceIn(13 * 60, 16 * 60 + 45)
    return when {
      totalMinutes < 60 -> DayPeriod.DARK_HOUR             // 12:00 AM - 12:59 AM
      totalMinutes < 9 * 60 -> DayPeriod.EARLY_MORNING     // 1:00 AM - 8:59 AM
      totalMinutes < 12 * 60 -> DayPeriod.MORNING          // 9:00 AM - 11:59 AM
      totalMinutes < clampedAfterSchool -> DayPeriod.LUNCH_TIME // 12:00 PM - (After School - 1m)
      totalMinutes < 17 * 60 -> DayPeriod.AFTER_SCHOOL     // After School - 4:59 PM
      totalMinutes < 21 * 60 -> DayPeriod.EVENING          // 5:00 PM - 8:59 PM
      else -> DayPeriod.LATE_NIGHT                         // 9:00 PM - 11:59 PM
    }
  }

  fun currentPeriodAndClock(
    date: Date = Date(),
    afterSchoolStartMinutes: Int = 13 * 60
  ): Triple<DayPeriod, String, String> {
    val cal = Calendar.getInstance().apply { time = date }
    val month = cal.get(Calendar.MONTH) + 1
    val day = cal.get(Calendar.DAY_OF_MONTH)
    val dow = when (cal.get(Calendar.DAY_OF_WEEK)) {
      Calendar.SUNDAY -> "Sun"
      Calendar.MONDAY -> "Mon"
      Calendar.TUESDAY -> "Tue"
      Calendar.WEDNESDAY -> "Wed"
      Calendar.THURSDAY -> "Thu"
      Calendar.FRIDAY -> "Fri"
      else -> "Sat"
    }
    val hour24 = cal.get(Calendar.HOUR_OF_DAY)
    val minute = cal.get(Calendar.MINUTE)
    val period = periodFor(hour24, minute, afterSchoolStartMinutes)
    val ampm = if (hour24 >= 12) "PM" else "AM"
    val h12 = if (hour24 % 12 == 0) 12 else hour24 % 12
    val minStr = minute.toString().padStart(2, '0')
    val dateStr = "$month/$day $dow"
    val clockStr = "$h12:$minStr $ampm"
    return Triple(period, dateStr, clockStr)
  }

  fun dateKeyFor(date: Date = Date()): String {
    val cal = Calendar.getInstance().apply { time = date }
    val y = cal.get(Calendar.YEAR)
    val m = (cal.get(Calendar.MONTH) + 1).toString().padStart(2, '0')
    val d = cal.get(Calendar.DAY_OF_MONTH).toString().padStart(2, '0')
    return "$y-$m-$d"
  }

  fun formatMinutesAsClock(totalMinutes: Int): String {
    val clamped = totalMinutes.coerceIn(0, 23 * 60 + 59)
    val hour24 = clamped / 60
    val minute = clamped % 60
    val ampm = if (hour24 >= 12) "PM" else "AM"
    val h12 = if (hour24 % 12 == 0) 12 else hour24 % 12
    return "$h12:${minute.toString().padStart(2, '0')} $ampm"
  }

  fun isWeekend(date: Date = Date()): Boolean {
    val dow = Calendar.getInstance().apply { time = date }.get(Calendar.DAY_OF_WEEK)
    return dow == Calendar.SATURDAY || dow == Calendar.SUNDAY
  }
}

enum class P4WeatherCondition(
  val key: String,
  val chipLabel: String,
  val forecastHeadline: String
) {
  AUTO("auto", "Auto", "LIVE FORECAST"),
  SUNNY("sunny", "Sunny", "SUNNY / CLEAR"),
  CLOUDY("cloudy", "Cloudy", "OVERCAST SKY"),
  RAINY("rainy", "Rainy", "INABA RAIN"),
  MIDNIGHT_FOG("foggy", "Foggy", "MIDNIGHT FOG");

  companion object {
    fun fromKey(raw: String?): P4WeatherCondition =
      entries.firstOrNull { it.key.equals(raw, ignoreCase = true) } ?: AUTO

    fun resolveFor(
      override: P4WeatherCondition,
      period: DayPeriod,
      date: Date = Date()
    ): P4WeatherCondition {
      if (override != AUTO) return override
      if (period == DayPeriod.DARK_HOUR) return MIDNIGHT_FOG
      val cal = Calendar.getInstance().apply { time = date }
      val seed = (cal.get(Calendar.YEAR) * 367 + cal.get(Calendar.DAY_OF_YEAR)) % 7
      return when (seed) {
        2, 5 -> CLOUDY
        4 -> RAINY
        else -> SUNNY
      }
    }
  }
}

data class MidnightTvBlurb(
  val channelTag: String,
  val showTitle: String,
  val forecastLine: String,
  val moodNote: String
)

