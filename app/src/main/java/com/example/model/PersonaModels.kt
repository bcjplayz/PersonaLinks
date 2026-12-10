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
  STATS("Stats"),
  SYSTEM("System")
}

enum class BondSortOption(val label: String) {
  RECENT("Recent"),
  RANK_DESC("Rank High"),
  RANK_ASC("Rank Low"),
  ARCANA("Arcana")
}

enum class DayPeriod(val title: String) {
  EARLY_MORNING("EARLY MORNING"),
  MORNING("MORNING"),
  AFTERNOON("AFTERNOON"),
  EVENING("EVENING"),
  NIGHT("NIGHT")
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
  val pointsPerRank: Int,
  val titles: List<String>
)

object SocialStatsCatalog {
  val p3Stats = listOf(
    StatDefinition("Courage", 6, 4, listOf("Timid", "Ordinary", "Determined", "Tough", "Fearless", "Badass")),
    StatDefinition("Charm", 6, 4, listOf("Plain", "Unpolished", "Confident", "Smooth", "Popular", "Charismatic")),
    StatDefinition("Academics", 6, 4, listOf("Slacker", "Average", "Above Average", "Smart", "Intelligent", "Genius"))
  )

  val p4Stats = listOf(
    StatDefinition("Courage", 5, 3, listOf("Average", "Reliable", "Brave", "Daring", "Heroic")),
    StatDefinition("Diligence", 5, 3, listOf("Callow", "Persistent", "Strong", "Thorough", "Rock Solid")),
    StatDefinition("Understanding", 5, 3, listOf("Basic", "Kindly", "Generous", "Motherly", "Saintly")),
    StatDefinition("Expression", 5, 3, listOf("Rough", "Eloquent", "Persuasive", "Touching", "Enthralling")),
    StatDefinition("Knowledge", 5, 3, listOf("Aware", "Informed", "Expert", "Professor", "Sage"))
  )

  val p5Stats = listOf(
    StatDefinition("Knowledge", 5, 3, listOf("Oblivious", "Broad", "Scholarly", "Encyclopedic", "Erudite")),
    StatDefinition("Guts", 5, 3, listOf("Milquetoast", "Bold", "Staunch", "Dauntless", "Lionhearted")),
    StatDefinition("Proficiency", 5, 3, listOf("Bumbling", "Decent", "Skilled", "Masterful", "Transcendent")),
    StatDefinition("Kindness", 5, 3, listOf("Inoffensive", "Considerate", "Empathetic", "Affectionate", "Angelic")),
    StatDefinition("Charm", 5, 3, listOf("Existent", "Interesting", "Memorable", "Stunning", "Debonair"))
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

sealed interface UiState<out T> {
  data object Loading : UiState<Nothing>
  data class Success<T>(val data: T) : UiState<T>
  data class Error(val message: String) : UiState<Nothing>
}

data class MoonPhaseInfo(
  val name: String,
  val phaseIndex: Int, // 0..7
  val emoji: String
)

object LunarClockHelper {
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
    jd /= 29.5305882
    val bInt = jd.toInt()
    jd -= bInt
    var phase = kotlin.math.round(jd * 8.0).toInt()
    if (phase >= 8 || phase < 0) phase = 0

    return when (phase) {
      0 -> MoonPhaseInfo("New Moon", 0, "🌑")
      1 -> MoonPhaseInfo("Waxing Crescent", 1, "🌒")
      2 -> MoonPhaseInfo("First Quarter", 2, "🌓")
      3 -> MoonPhaseInfo("Waxing Gibbous", 3, "🌔")
      4 -> MoonPhaseInfo("Full Moon", 4, "🌕")
      5 -> MoonPhaseInfo("Waning Gibbous", 5, "🌖")
      6 -> MoonPhaseInfo("Third Quarter", 6, "🌗")
      else -> MoonPhaseInfo("Waning Crescent", 7, "🌘")
    }
  }

  fun currentPeriodAndClock(date: Date = Date()): Triple<DayPeriod, String, String> {
    val cal = Calendar.getInstance().apply { time = date }
    val month = cal.get(Calendar.MONTH) + 1
    val day = cal.get(Calendar.DAY_OF_MONTH)
    val dow = when (cal.get(Calendar.DAY_OF_WEEK)) {
      Calendar.SUNDAY -> "SUN"
      Calendar.MONDAY -> "MON"
      Calendar.TUESDAY -> "TUE"
      Calendar.WEDNESDAY -> "WED"
      Calendar.THURSDAY -> "THU"
      Calendar.FRIDAY -> "FRI"
      else -> "SAT"
    }
    val hour24 = cal.get(Calendar.HOUR_OF_DAY)
    val minute = cal.get(Calendar.MINUTE)
    val period = when (hour24) {
      in 5..7 -> DayPeriod.EARLY_MORNING
      in 8..11 -> DayPeriod.MORNING
      in 12..16 -> DayPeriod.AFTERNOON
      in 17..20 -> DayPeriod.EVENING
      else -> DayPeriod.NIGHT
    }
    val ampm = if (hour24 >= 12) "PM" else "AM"
    val h12 = if (hour24 % 12 == 0) 12 else hour24 % 12
    val minStr = minute.toString().padStart(2, '0')
    val dateStr = "$month/$day $dow"
    val clockStr = "$h12:$minStr $ampm"
    return Triple(period, dateStr, clockStr)
  }
}
