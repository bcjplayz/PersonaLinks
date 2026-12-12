package com.example

import com.example.model.DayPeriod
import com.example.model.LunarClockHelper
import org.junit.Assert.*
import org.junit.Test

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
}
