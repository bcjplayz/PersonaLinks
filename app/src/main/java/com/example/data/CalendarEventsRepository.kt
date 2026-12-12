package com.example.data

import android.Manifest
import android.content.ContentUris
import android.content.Context
import android.content.pm.PackageManager
import android.provider.CalendarContract
import androidx.core.content.ContextCompat
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.UUID

enum class CalendarEventSource(val label: String) {
  DEVICE_CALENDAR("Device Calendar"),
  CUSTOM_REMINDER("Custom Target"),
  ANNUAL_MILESTONE("Calendar Holiday")
}

data class CustomCalendarDeadline(
  val id: String,
  val title: String,
  val year: Int,
  val monthZeroBased: Int,
  val day: Int,
  val note: String = ""
)

data class UpcomingCalendarReminder(
  val id: String,
  val title: String,
  val daysUntil: Int,
  val targetDate: Date,
  val dateLabel: String,
  val subtitle: String,
  val source: CalendarEventSource
)

data class CalendarReminderSnapshot(
  val hasCalendarPermission: Boolean,
  val primaryReminder: UpcomingCalendarReminder?,
  val allReminders: List<UpcomingCalendarReminder>
)

object CalendarCountdownHelper {
  private val shortDateFmt = SimpleDateFormat("MMM d", Locale.US)

  fun daysBetweenLocalDates(
    fromDate: Date,
    targetYear: Int,
    targetMonthZeroBased: Int,
    targetDay: Int
  ): Int {
    val startCal = Calendar.getInstance().apply {
      time = fromDate
      set(Calendar.HOUR_OF_DAY, 0)
      set(Calendar.MINUTE, 0)
      set(Calendar.SECOND, 0)
      set(Calendar.MILLISECOND, 0)
    }
    val endCal = Calendar.getInstance().apply {
      set(Calendar.YEAR, targetYear)
      set(Calendar.MONTH, targetMonthZeroBased)
      set(Calendar.DAY_OF_MONTH, targetDay)
      set(Calendar.HOUR_OF_DAY, 0)
      set(Calendar.MINUTE, 0)
      set(Calendar.SECOND, 0)
      set(Calendar.MILLISECOND, 0)
    }
    val diffMillis = endCal.timeInMillis - startCal.timeInMillis
    return kotlin.math.round(diffMillis / 86_400_000.0).toInt()
  }

  fun dateFor(year: Int, monthZeroBased: Int, day: Int): Date {
    return Calendar.getInstance().apply {
      set(Calendar.YEAR, year)
      set(Calendar.MONTH, monthZeroBased)
      set(Calendar.DAY_OF_MONTH, day)
      set(Calendar.HOUR_OF_DAY, 12)
      set(Calendar.MINUTE, 0)
      set(Calendar.SECOND, 0)
      set(Calendar.MILLISECOND, 0)
    }.time
  }

  fun formatShortDate(date: Date): String = synchronized(shortDateFmt) {
    shortDateFmt.format(date)
  }

  fun upcomingAnnualMilestones(now: Date = Date()): List<UpcomingCalendarReminder> {
    val cal = Calendar.getInstance().apply { time = now }
    val currentYear = cal.get(Calendar.YEAR)

    val holidays = listOf(
      Triple("Christmas", Calendar.DECEMBER, 25),
      Triple("New Year's Eve", Calendar.DECEMBER, 31),
      Triple("New Year's Day", Calendar.JANUARY, 1),
      Triple("Valentine's Day", Calendar.FEBRUARY, 14),
      Triple("Halloween", Calendar.OCTOBER, 31)
    )

    return holidays.map { (name, month, day) ->
      var days = daysBetweenLocalDates(now, currentYear, month, day)
      var targetYear = currentYear
      if (days < 0) {
        targetYear = currentYear + 1
        days = daysBetweenLocalDates(now, targetYear, month, day)
      }
      val targetDate = dateFor(targetYear, month, day)
      val dateText = formatShortDate(targetDate)
      UpcomingCalendarReminder(
        id = "holiday_${name.lowercase().replace(Regex("[^a-z0-9]+"), "_")}",
        title = name,
        daysUntil = days,
        targetDate = targetDate,
        dateLabel = dateText,
        subtitle = "$dateText · Annual Holiday",
        source = CalendarEventSource.ANNUAL_MILESTONE
      )
    }.sortedBy { it.daysUntil }
  }

  fun parseCustomDeadlines(rawJson: String): List<CustomCalendarDeadline> {
    return try {
      val arr = JSONArray(rawJson)
      buildList {
        for (i in 0 until arr.length()) {
          val obj = arr.optJSONObject(i) ?: continue
          val id = obj.optString("id").ifBlank { continue }
          val title = obj.optString("title").trim().ifBlank { continue }
          val year = obj.optInt("year", 2026)
          val month = obj.optInt("month", 0).coerceIn(0, 11)
          val day = obj.optInt("day", 1).coerceIn(1, 31)
          val note = obj.optString("note", "").trim()
          add(CustomCalendarDeadline(id, title, year, month, day, note))
        }
      }
    } catch (_: Exception) {
      emptyList()
    }
  }

  fun serializeCustomDeadlines(list: List<CustomCalendarDeadline>): String {
    val arr = JSONArray()
    list.forEach { item ->
      arr.put(
        JSONObject().apply {
          put("id", item.id)
          put("title", item.title)
          put("year", item.year)
          put("month", item.monthZeroBased)
          put("day", item.day)
          put("note", item.note)
        }
      )
    }
    return arr.toString()
  }
}

class CalendarEventsRepository(private val context: Context) {

  fun hasCalendarPermission(): Boolean {
    return ContextCompat.checkSelfPermission(
      context,
      Manifest.permission.READ_CALENDAR
    ) == PackageManager.PERMISSION_GRANTED
  }

  fun loadSnapshot(
    customDeadlines: List<CustomCalendarDeadline>,
    now: Date = Date()
  ): CalendarReminderSnapshot {
    val hasPerm = hasCalendarPermission()
    val deviceEvents = if (hasPerm) queryDeviceCalendarEvents(now) else emptyList()

    val customItems = customDeadlines.mapNotNull { custom ->
      val days = CalendarCountdownHelper.daysBetweenLocalDates(
        now,
        custom.year,
        custom.monthZeroBased,
        custom.day
      )
      if (days < 0) {
        null
      } else {
        val targetDate = CalendarCountdownHelper.dateFor(custom.year, custom.monthZeroBased, custom.day)
        val dateText = CalendarCountdownHelper.formatShortDate(targetDate)
        UpcomingCalendarReminder(
          id = "custom_${custom.id}",
          title = custom.title,
          daysUntil = days,
          targetDate = targetDate,
          dateLabel = dateText,
          subtitle = if (custom.note.isNotBlank()) "$dateText · ${custom.note}" else "$dateText · Custom Target",
          source = CalendarEventSource.CUSTOM_REMINDER
        )
      }
    }

    val annuals = CalendarCountdownHelper.upcomingAnnualMilestones(now)

    val merged = buildList {
      addAll(deviceEvents)
      addAll(customItems)
      val existingKeys = map { "${it.title.lowercase()}_${it.daysUntil}" }.toSet()
      annuals.forEach { holiday ->
        val key = "${holiday.title.lowercase()}_${holiday.daysUntil}"
        if (!existingKeys.contains(key)) {
          add(holiday)
        }
      }
    }.sortedWith(
      compareBy<UpcomingCalendarReminder> { it.daysUntil }
        .thenBy {
          when (it.source) {
            CalendarEventSource.CUSTOM_REMINDER -> 0
            CalendarEventSource.DEVICE_CALENDAR -> 1
            CalendarEventSource.ANNUAL_MILESTONE -> 2
          }
        }
    )

    return CalendarReminderSnapshot(
      hasCalendarPermission = hasPerm,
      primaryReminder = merged.firstOrNull(),
      allReminders = merged.take(12)
    )
  }

  fun createCustomDeadline(
    title: String,
    year: Int,
    monthZeroBased: Int,
    day: Int,
    note: String
  ): CustomCalendarDeadline {
    return CustomCalendarDeadline(
      id = UUID.randomUUID().toString(),
      title = title.trim(),
      year = year,
      monthZeroBased = monthZeroBased,
      day = day,
      note = note.trim()
    )
  }

  private fun queryDeviceCalendarEvents(now: Date): List<UpcomingCalendarReminder> {
    val results = mutableListOf<UpcomingCalendarReminder>()
    val seenKeys = HashSet<String>()

    val startCal = Calendar.getInstance().apply {
      time = now
      add(Calendar.DAY_OF_MONTH, -1)
      set(Calendar.HOUR_OF_DAY, 0)
      set(Calendar.MINUTE, 0)
      set(Calendar.SECOND, 0)
      set(Calendar.MILLISECOND, 0)
    }
    val endCal = Calendar.getInstance().apply {
      time = now
      add(Calendar.DAY_OF_MONTH, 365)
      set(Calendar.HOUR_OF_DAY, 23)
      set(Calendar.MINUTE, 59)
      set(Calendar.SECOND, 59)
    }

    val builder = CalendarContract.Instances.CONTENT_URI.buildUpon()
    ContentUris.appendId(builder, startCal.timeInMillis)
    ContentUris.appendId(builder, endCal.timeInMillis)

    val projection = arrayOf(
      CalendarContract.Instances.EVENT_ID,
      CalendarContract.Instances.TITLE,
      CalendarContract.Instances.BEGIN,
      CalendarContract.Instances.ALL_DAY,
      CalendarContract.Instances.EVENT_LOCATION,
      CalendarContract.Instances.CALENDAR_DISPLAY_NAME
    )

    val timeFmt = SimpleDateFormat("h:mm a", Locale.US)

    try {
      context.contentResolver.query(
        builder.build(),
        projection,
        null,
        null,
        "${CalendarContract.Instances.BEGIN} ASC"
      )?.use { cursor ->
        val idxEventId = cursor.getColumnIndex(CalendarContract.Instances.EVENT_ID)
        val idxTitle = cursor.getColumnIndex(CalendarContract.Instances.TITLE)
        val idxBegin = cursor.getColumnIndex(CalendarContract.Instances.BEGIN)
        val idxAllDay = cursor.getColumnIndex(CalendarContract.Instances.ALL_DAY)
        val idxLoc = cursor.getColumnIndex(CalendarContract.Instances.EVENT_LOCATION)
        val idxCalName = cursor.getColumnIndex(CalendarContract.Instances.CALENDAR_DISPLAY_NAME)

        while (cursor.moveToNext()) {
          val rawTitle = if (idxTitle >= 0) cursor.getString(idxTitle)?.trim() else null
          if (rawTitle.isNullOrBlank()) continue
          val beginMillis = if (idxBegin >= 0) cursor.getLong(idxBegin) else 0L
          if (beginMillis <= 0L) continue
          val isAllDay = idxAllDay >= 0 && cursor.getInt(idxAllDay) == 1
          val eventId = if (idxEventId >= 0) cursor.getLong(idxEventId) else beginMillis

          val tz = if (isAllDay) TimeZone.getTimeZone("UTC") else TimeZone.getDefault()
          val evCal = Calendar.getInstance(tz).apply { timeInMillis = beginMillis }
          val evYear = evCal.get(Calendar.YEAR)
          val evMonth = evCal.get(Calendar.MONTH)
          val evDay = evCal.get(Calendar.DAY_OF_MONTH)

          val daysUntil = CalendarCountdownHelper.daysBetweenLocalDates(now, evYear, evMonth, evDay)
          if (daysUntil < 0) continue

          val dedupeKey = "${rawTitle.lowercase()}_$daysUntil"
          if (!seenKeys.add(dedupeKey)) continue

          val targetDate = CalendarCountdownHelper.dateFor(evYear, evMonth, evDay)
          val dateText = CalendarCountdownHelper.formatShortDate(targetDate)
          val loc = if (idxLoc >= 0) cursor.getString(idxLoc)?.trim().orEmpty() else ""
          val calName = if (idxCalName >= 0) cursor.getString(idxCalName)?.trim().orEmpty() else ""
          val timeText = if (isAllDay) "All day" else timeFmt.format(Date(beginMillis))
          val detailPart = when {
            loc.isNotBlank() -> loc
            calName.isNotBlank() -> calName
            else -> timeText
          }

          results.add(
            UpcomingCalendarReminder(
              id = "dev_${eventId}_$beginMillis",
              title = rawTitle,
              daysUntil = daysUntil,
              targetDate = targetDate,
              dateLabel = dateText,
              subtitle = "$dateText · $detailPart",
              source = CalendarEventSource.DEVICE_CALENDAR
            )
          )
          if (results.size >= 24) break
        }
      }
    } catch (_: SecurityException) {
      return emptyList()
    } catch (_: Exception) {
      return emptyList()
    }

    return results
  }
}
