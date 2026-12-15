package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.UpcomingCalendarReminder
import com.example.model.DayPeriod
import com.example.model.LunarClockHelper
import com.example.model.MoonPhaseInfo
import com.example.model.P4WeatherCondition
import com.example.model.PersonaThemeMode
import com.example.ui.theme.AntonFontFamily
import com.example.ui.theme.ArsenalFontFamily
import com.example.ui.theme.CosmeticaFontFamily
import com.example.ui.theme.LibreFranklinFontFamily
import com.example.ui.theme.LocalIsDarkHour
import com.example.ui.theme.LocalPersonaPalette
import com.example.ui.theme.P4RainbowColors
import com.example.ui.theme.P5Accent
import com.example.ui.theme.PlusJakartaFontFamily
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun PersonaHeaderBar(
  currentDate: Date,
  afterSchoolStartMinutes: Int,
  upcomingReminder: UpcomingCalendarReminder? = null,
  p4WeatherOverride: P4WeatherCondition = P4WeatherCondition.AUTO,
  onDateTimeClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val palette = LocalPersonaPalette.current
  val isDarkHour = LocalIsDarkHour.current

  val moon = remember(currentDate) { LunarClockHelper.getMoonPhase(currentDate) }
  val (period, dateStr, clockStr) = remember(currentDate, afterSchoolStartMinutes) {
    LunarClockHelper.currentPeriodAndClock(currentDate, afterSchoolStartMinutes)
  }
  val isWeekend = remember(currentDate) { LunarClockHelper.isWeekend(currentDate) }
  val parts = dateStr.split(" ")
  val calStr = parts.getOrElse(0) { "--/--" }
  val dayStr = parts.getOrElse(1) { "---" }

  if (palette.mode == PersonaThemeMode.P3) {
    P3ReloadHeaderBar(
      calStr = calStr,
      dayStr = dayStr,
      clockStr = clockStr,
      period = period,
      moon = moon,
      isDarkHour = isDarkHour || period == DayPeriod.DARK_HOUR,
      isWeekend = isWeekend,
      onDateTimeClick = onDateTimeClick,
      modifier = modifier
    )
    return
  }

  if (palette.mode == PersonaThemeMode.P4) {
    P4GoldenHeaderBar(
      currentDate = currentDate,
      calStr = calStr,
      dayStr = dayStr,
      clockStr = clockStr,
      period = period,
      p4WeatherOverride = p4WeatherOverride,
      upcomingReminder = upcomingReminder,
      onDateTimeClick = onDateTimeClick,
      modifier = modifier
    )
    return
  }

  if (palette.mode == PersonaThemeMode.P5) {
    P5RoyalHeaderBar(
      currentDate = currentDate,
      clockStr = clockStr,
      period = period,
      moon = moon,
      upcomingReminder = upcomingReminder,
      onDateTimeClick = onDateTimeClick,
      modifier = modifier
    )
    return
  }

  Column(modifier = modifier.fillMaxWidth()) {
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .background(palette.headerBrush)
        .statusBarsPadding()
    ) {
      Column(modifier = Modifier.fillMaxWidth()) {
        if (palette.mode == PersonaThemeMode.P4) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .height(8.dp)
          ) {
            P4RainbowColors.forEach { stripColor ->
              Box(
                modifier = Modifier
                  .weight(1f)
                  .height(8.dp)
                  .background(stripColor)
              )
            }
          }
        }

        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 10.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = if (palette.mode == PersonaThemeMode.P5) "CONFIDANT" else "S.Link",
            style = MaterialTheme.typography.headlineMedium.copy(
              fontFamily = AntonFontFamily,
              fontSize = 24.sp,
              color = palette.headerText
            )
          )

          Column(
            horizontalAlignment = Alignment.End,
            modifier = Modifier
              .clip(RoundedCornerShape(4.dp))
              .clickable(
                role = Role.Button,
                onClickLabel = "Open Persona Calendar",
                onClick = onDateTimeClick
              )
              .minimumInteractiveComponentSize()
              .padding(horizontal = 6.dp, vertical = 2.dp)
              .testTag("header_datetime_trigger")
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Text(text = moon.emoji, fontSize = 15.sp)
              Spacer(modifier = Modifier.width(5.dp))
              Text(
                text = calStr,
                style = MaterialTheme.typography.titleMedium.copy(
                  fontFamily = AntonFontFamily,
                  fontSize = 18.sp,
                  color = palette.headerText
                )
              )
              Spacer(modifier = Modifier.width(5.dp))
              Box(
                modifier = Modifier
                  .clip(RoundedCornerShape(2.dp))
                  .background(palette.dayBadgeBg)
                  .padding(horizontal = 6.dp, vertical = 2.dp)
              ) {
                Text(
                  text = dayStr.uppercase(),
                  style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = AntonFontFamily,
                    fontSize = 11.sp,
                    color = palette.dayBadgeText
                  )
                )
              }
            }
            Text(
              text = "${period.titleFor(palette.mode).uppercase()} // $clockStr",
              style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                color = palette.periodText
              )
            )
          }
        }
      }
    }
    HorizontalDivider(thickness = 2.dp, color = palette.borderColor)
  }
}

@Composable
private fun P5RoyalHeaderBar(
  currentDate: Date,
  clockStr: String,
  period: DayPeriod,
  moon: MoonPhaseInfo,
  upcomingReminder: UpcomingCalendarReminder?,
  onDateTimeClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val cal = remember(currentDate) { Calendar.getInstance().apply { time = currentDate } }
  val monthNum = (cal.get(Calendar.MONTH) + 1).toString()
  val dayNum = cal.get(Calendar.DAY_OF_MONTH).toString()
  val weekdayFull = remember(currentDate) {
    SimpleDateFormat("EEEE", Locale.US).format(currentDate).uppercase()
  }

  val paperCardShape = remember {
    GenericShape { size, _ ->
      moveTo(size.width * 0.03f, size.height * 0.06f)
      lineTo(size.width * 0.96f, 0f)
      lineTo(size.width, size.height * 0.88f)
      lineTo(0f, size.height)
      close()
    }
  }
  val deadlineBoxShape = remember {
    GenericShape { size, _ ->
      moveTo(size.width * 0.08f, 0f)
      lineTo(size.width, size.height * 0.07f)
      lineTo(size.width * 0.90f, size.height)
      lineTo(0f, size.height * 0.92f)
      close()
    }
  }
  val missionRibbonShape = remember {
    GenericShape { size, _ ->
      moveTo(0f, size.height * 0.14f)
      lineTo(size.width, 0f)
      lineTo(size.width * 0.97f, size.height)
      lineTo(size.width * 0.02f, size.height * 0.90f)
      close()
    }
  }

  Column(modifier = modifier.fillMaxWidth()) {
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .clipToBounds()
        .background(Color(0xFF0A0A0D))
        .statusBarsPadding()
    ) {
      // Crimson & stark black diagonal halftone comic background strip positioned cleanly between left/right HUD
      Canvas(modifier = Modifier.matchParentSize()) {
        val w = size.width
        val h = size.height
        if (w <= 1f || h <= 1f) return@Canvas
        val redWedge = Path().apply {
          moveTo(w * 0.48f, 0f)
          lineTo(w, 0f)
          lineTo(w, h)
          lineTo(w * 0.38f, h)
          close()
        }
        drawPath(redWedge, color = Color(0xFFB3000E))

        val dividerStripe = Path().apply {
          moveTo(w * 0.48f, 0f)
          lineTo(w * 0.515f, 0f)
          lineTo(w * 0.415f, h)
          lineTo(w * 0.38f, h)
          close()
        }
        drawPath(dividerStripe, color = Color.White.copy(alpha = 0.90f))
      }

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .clickable(
            role = Role.Button,
            onClickLabel = "Open Calendar and Upcoming Deadlines",
            onClick = onDateTimeClick
          )
          .minimumInteractiveComponentSize()
          .padding(horizontal = 10.dp, vertical = 7.dp)
          .testTag("header_datetime_trigger"),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        // Left: Image 2 P5 Day Tracker Widget (Month / Day + slanted WEEKDAY + Period)
        Box(
          modifier = Modifier
            .weight(0.41f)
            .graphicsLayer { rotationZ = -2f }
            .padding(end = 6.dp)
            .testTag("p5_day_tracker_hud")
        ) {
          Column(horizontalAlignment = Alignment.Start) {
            Box(
              modifier = Modifier
                .shadow(4.dp, paperCardShape)
                .clip(paperCardShape)
                .background(Color.White)
                .border(2.dp, Color.Black, paperCardShape)
                .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
              ) {
                Text(
                  text = monthNum,
                  style = TextStyle(
                    fontFamily = LibreFranklinFontFamily,
                    fontWeight = FontWeight.Black,
                    fontStyle = FontStyle.Italic,
                    fontSize = 20.sp,
                    lineHeight = 20.sp,
                    color = Color.Black
                  )
                )
                Text(
                  text = "/",
                  style = TextStyle(
                    fontFamily = LibreFranklinFontFamily,
                    fontWeight = FontWeight.Black,
                    fontStyle = FontStyle.Italic,
                    fontSize = 21.sp,
                    lineHeight = 21.sp,
                    color = P5Accent
                  )
                )
                Text(
                  text = dayNum,
                  style = TextStyle(
                    fontFamily = LibreFranklinFontFamily,
                    fontWeight = FontWeight.Black,
                    fontStyle = FontStyle.Italic,
                    fontSize = 23.sp,
                    lineHeight = 23.sp,
                    color = Color.Black
                  )
                )
                Spacer(modifier = Modifier.width(3.dp))
                Text(text = moon.emoji, fontSize = 12.sp)
              }
            }

            // Jagged slanted BLACK weekday banner overlapping bottom edge
            Box(
              modifier = Modifier
                .offset(x = 6.dp, y = (-4).dp)
                .graphicsLayer { rotationZ = -2.5f }
                .background(Color.Black)
                .border(1.5.dp, Color.White)
                .padding(horizontal = 7.dp, vertical = 1.dp)
            ) {
              Text(
                text = weekdayFull,
                style = TextStyle(
                  fontFamily = LibreFranklinFontFamily,
                  fontWeight = FontWeight.Black,
                  fontStyle = FontStyle.Italic,
                  fontSize = 10.5.sp,
                  letterSpacing = 0.6.sp,
                  color = Color.White
                ),
                maxLines = 1
              )
            }

            // Period & live clock beneath weekday cutout (uses Midnight Channel in P5)
            Text(
              text = "${period.titleFor(PersonaThemeMode.P5)} · $clockStr",
              style = TextStyle(
                fontFamily = LibreFranklinFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 10.5.sp,
                color = Color.White,
                shadow = Shadow(
                  color = Color.Black,
                  offset = Offset(2f, 2f),
                  blurRadius = 2f
                )
              ),
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.padding(start = 2.dp)
            )
          }
        }

        // Right: Image 2 "Days until <Event>: <Count>" + Slanted Red Mission Strip
        val rawTitle = (upcomingReminder?.title ?: "Christmas").trimEnd().removeSuffix(":").trimEnd()
        val displayTitle = if (rawTitle.contains(":")) rawTitle else "$rawTitle:"
        val daysCountText = when (val d = upcomingReminder?.daysUntil) {
          null -> "—"
          0 -> "0"
          else -> "$d"
        }
        val missionSubtext = when {
          upcomingReminder == null -> "TAP TO SYNC CALENDAR"
          upcomingReminder.daysUntil == 0 -> "TODAY · ${upcomingReminder.dateLabel.uppercase()}"
          upcomingReminder.daysUntil == 1 -> "TOMORROW · ${upcomingReminder.dateLabel.uppercase()}"
          else -> upcomingReminder.subtitle.uppercase()
        }

        Column(
          horizontalAlignment = Alignment.End,
          modifier = Modifier
            .weight(0.59f)
            .padding(start = 14.dp)
            .testTag("p5_days_until_hud")
        ) {
          Text(
            text = "Days until",
            style = TextStyle(
              fontFamily = LibreFranklinFontFamily,
              fontWeight = FontWeight.Black,
              fontStyle = FontStyle.Italic,
              fontSize = 11.sp,
              letterSpacing = 0.4.sp,
              color = Color(0xFFFFD8DB),
              shadow = Shadow(color = Color.Black, offset = Offset(2f, 2f), blurRadius = 2f)
            )
          )

          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
          ) {
            Text(
              text = displayTitle,
              style = TextStyle(
                fontFamily = LibreFranklinFontFamily,
                fontWeight = FontWeight.Black,
                fontStyle = FontStyle.Italic,
                fontSize = 15.5.sp,
                lineHeight = 17.sp,
                color = Color.White,
                shadow = Shadow(color = Color.Black, offset = Offset(3f, 3f), blurRadius = 2f)
              ),
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(1f, fill = false)
            )

            Box(
              modifier = Modifier
                .graphicsLayer { rotationZ = -4f }
                .clip(deadlineBoxShape)
                .background(Color(0xFFFF1A24))
                .border(1.8.dp, Color.Black, deadlineBoxShape)
                .padding(horizontal = 8.dp, vertical = 1.dp),
              contentAlignment = Alignment.Center
            ) {
              Text(
                text = daysCountText,
                style = TextStyle(
                  fontFamily = LibreFranklinFontFamily,
                  fontWeight = FontWeight.Black,
                  fontStyle = FontStyle.Italic,
                  fontSize = 19.sp,
                  lineHeight = 19.sp,
                  color = Color.Black
                )
              )
            }
          }

          Spacer(modifier = Modifier.height(2.dp))

          Box(
            modifier = Modifier
              .clip(missionRibbonShape)
              .background(Color.Black)
              .border(1.2.dp, Color(0xFFFF1A24), missionRibbonShape)
              .padding(horizontal = 9.dp, vertical = 2.dp)
          ) {
            Text(
              text = missionSubtext,
              style = TextStyle(
                fontFamily = ArsenalFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
                letterSpacing = 0.3.sp,
                color = Color.White
              ),
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
          }
        }
      }
    }
    HorizontalDivider(thickness = 2.dp, color = Color.White)
  }
}

@Composable
private fun P3ReloadHeaderBar(
  calStr: String,
  dayStr: String,
  clockStr: String,
  period: DayPeriod,
  moon: MoonPhaseInfo,
  isDarkHour: Boolean,
  isWeekend: Boolean,
  onDateTimeClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val infinite = rememberInfiniteTransition(label = "p3r_header_wave")
  val wavePhase by infinite.animateFloat(
    initialValue = 0f,
    targetValue = (2.0 * PI).toFloat(),
    animationSpec = infiniteRepeatable(
      animation = tween(5500, easing = LinearEasing),
      repeatMode = RepeatMode.Restart
    ),
    label = "wave_phase"
  )

  val watermark = when {
    isDarkHour -> "DARK HOUR"
    isWeekend -> "WEEKEND"
    else -> "WEEKDAY"
  }

  val topStatusBg = if (isDarkHour) Color(0xFF041407) else Color(0xFF041028)
  val dividerColor = if (isDarkHour) Color(0xFF39FF66) else Color(0xFF2FE8FF)
  val periodTextColor = if (isDarkHour) Color(0xFF56FF7A) else Color(0xFF7BEBFF)
  val limitColor = if (isDarkHour) Color(0xFFD4FF3B) else Color(0xFFFFEA38)

  Column(modifier = modifier.fillMaxWidth()) {
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .background(topStatusBg)
        .statusBarsPadding()
    ) {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(66.dp)
          .clickable(
            role = Role.Button,
            onClickLabel = "Open Persona 3 Reload Calendar",
            onClick = onDateTimeClick
          )
          .minimumInteractiveComponentSize()
          .testTag("header_datetime_trigger")
      ) {
        // Animated flowing P3R wave ribbon backdrop + watermark (Matches Image 1 & Image 2)
        Canvas(modifier = Modifier.fillMaxSize()) {
          val w = size.width
          val h = size.height
          if (w <= 1f || h <= 1f) return@Canvas

          drawRect(
            brush = Brush.horizontalGradient(
              colors = if (isDarkHour) {
                listOf(Color(0xFF06260B), Color(0xFF0A4D18), Color(0xFF04220A))
              } else {
                listOf(Color(0xFF051C4C), Color(0xFF0047B8), Color(0xFF007CE0))
              }
            )
          )

          // Flowing sine ribbon 1
          val wave1 = Path().apply {
            moveTo(0f, h * 0.42f)
            val steps = 28
            for (i in 0..steps) {
              val t = i.toFloat() / steps
              val x = w * t
              val y = h * 0.34f + sin(t * 4.2f + wavePhase) * h * 0.14f
              lineTo(x, y)
            }
            lineTo(w, h)
            lineTo(0f, h)
            close()
          }
          drawPath(
            path = wave1,
            brush = Brush.horizontalGradient(
              colors = if (isDarkHour) {
                listOf(
                  Color(0x6600C836),
                  Color(0xAA00E645),
                  Color(0x55008A22)
                )
              } else {
                listOf(
                  Color(0x660080FF),
                  Color(0xAA00B8FF),
                  Color(0x660044C8)
                )
              }
            )
          )

          // Flowing sine ribbon 2 (offset counter-phase)
          val wave2 = Path().apply {
            moveTo(0f, h * 0.65f)
            val steps = 28
            for (i in 0..steps) {
              val t = i.toFloat() / steps
              val x = w * t
              val y = h * 0.56f + cos(t * 3.6f - wavePhase * 0.85f) * h * 0.15f
              lineTo(x, y)
            }
            lineTo(w, h)
            lineTo(0f, h)
            close()
          }
          drawPath(
            path = wave2,
            color = if (isDarkHour) {
              Color(0x5518FF4A)
            } else {
              Color(0x5522EAFF)
            }
          )
        }

        // Giant faint "WEEKDAY" / "DARK HOUR" background watermark
        Text(
          text = watermark,
          style = TextStyle(
            fontFamily = CosmeticaFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 42.sp,
            letterSpacing = 1.8.sp,
            color = if (isDarkHour) {
              Color(0xFF002609).copy(alpha = 0.55f)
            } else {
              Color(0xFF00144A).copy(alpha = 0.42f)
            }
          ),
          maxLines = 1,
          softWrap = false,
          modifier = Modifier
            .align(Alignment.CenterEnd)
            .padding(end = 10.dp)
        )

        // Foreground HUD Content
        Row(
          modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          // Left: S.Link emblem + live clock pill
          Column(
            verticalArrangement = Arrangement.Center
          ) {
            Text(
              text = "S.Link",
              style = TextStyle(
                fontFamily = CosmeticaFontFamily,
                fontWeight = FontWeight.Bold,
                fontStyle = FontStyle.Italic,
                fontSize = 24.sp,
                color = Color.White,
                shadow = Shadow(
                  color = Color(0xBB000A24),
                  offset = Offset(3f, 3f),
                  blurRadius = 3f
                )
              )
            )
            Text(
              text = clockStr,
              style = TextStyle(
                fontFamily = CosmeticaFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                letterSpacing = 0.5.sp,
                color = periodTextColor
              )
            )
          }

          // Right: Date + Inverted Black Triangle Day + Period + LIMIT + Real Vector Moon
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            Column(
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.Center
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
              ) {
                Text(
                  text = calStr,
                  style = TextStyle(
                    fontFamily = CosmeticaFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 23.sp,
                    lineHeight = 24.sp,
                    color = Color.White,
                    shadow = Shadow(
                      color = Color.Black.copy(alpha = 0.65f),
                      offset = Offset(2f, 2f),
                      blurRadius = 3f
                    )
                  )
                )
                // Inverted black triangle ▼ containing Day (Mon/Tue/Wed...)
                Box(
                  modifier = Modifier
                    .size(width = 36.dp, height = 25.dp)
                    .padding(top = 2.dp),
                  contentAlignment = Alignment.TopCenter
                ) {
                  Canvas(modifier = Modifier.fillMaxSize()) {
                    if (size.width <= 1f || size.height <= 1f) return@Canvas
                    val tri = Path().apply {
                      moveTo(0f, 0f)
                      lineTo(size.width, 0f)
                      lineTo(size.width * 0.5f, size.height)
                      close()
                    }
                    drawPath(tri, color = Color(0xFF0A0D18))
                  }
                  Text(
                    text = dayStr,
                    style = TextStyle(
                      fontFamily = CosmeticaFontFamily,
                      fontWeight = FontWeight.Bold,
                      fontSize = 11.5.sp,
                      color = Color.White
                    ),
                    maxLines = 1,
                    modifier = Modifier.padding(top = 1.dp)
                  )
                }
              }

              Text(
                text = period.titleFor(PersonaThemeMode.P3),
                style = TextStyle(
                  fontFamily = CosmeticaFontFamily,
                  fontWeight = FontWeight.Bold,
                  fontSize = 14.sp,
                  lineHeight = 15.sp,
                  color = periodTextColor,
                  shadow = Shadow(
                    color = Color(0xE6000D26),
                    offset = Offset(2f, 2f),
                    blurRadius = 2f
                  )
                ),
                maxLines = 1
              )
            }

            // LIMIT + Days to Full Moon + Real Canvas Moon Graphic
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
              Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.Center
              ) {
                Text(
                  text = if (moon.daysUntilFullMoon == 0) "FULL" else "LIMIT",
                  style = TextStyle(
                    fontFamily = CosmeticaFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 9.sp,
                    letterSpacing = 1.1.sp,
                    color = limitColor
                  )
                )
                Text(
                  text = if (moon.daysUntilFullMoon == 0) "MOON" else "${moon.daysUntilFullMoon}",
                  style = TextStyle(
                    fontFamily = CosmeticaFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (moon.daysUntilFullMoon == 0) 13.5.sp else 20.sp,
                    lineHeight = 20.sp,
                    color = limitColor,
                    shadow = Shadow(
                      color = Color.Black.copy(alpha = 0.7f),
                      offset = Offset(2f, 2f),
                      blurRadius = 2f
                    )
                  )
                )
              }

              P3RMoonPhaseBadge(
                cycleFraction = moon.cycleFraction,
                isDarkHour = isDarkHour,
                modifier = Modifier
                  .size(34.dp)
                  .graphicsLayer { shadowElevation = 6f }
              )
            }
          }
        }
      }
    }
    HorizontalDivider(thickness = 2.dp, color = dividerColor)
  }
}

@Composable
fun P3RMoonPhaseBadge(
  cycleFraction: Float,
  isDarkHour: Boolean = false,
  modifier: Modifier = Modifier
) {
  Canvas(modifier = modifier) {
    if (size.width <= 1f || size.height <= 1f) return@Canvas
    drawP3RMoonGraphic(
      center = Offset(size.width / 2f, size.height / 2f),
      radius = (size.minDimension * 0.45f).coerceAtLeast(1f),
      cycleFraction = cycleFraction,
      isDarkHour = isDarkHour
    )
  }
}

internal fun DrawScope.drawP3RMoonGraphic(
  center: Offset,
  radius: Float,
  cycleFraction: Float,
  isDarkHour: Boolean
) {
  val moonYellow = Color(0xFFFFEB33)
  val moonDark = Color(0xFF141826)
  val rimColor = if (isDarkHour) Color(0xFF9BFF38) else moonYellow

  // Dark base disc
  drawCircle(color = moonDark, radius = radius, center = center)

  // Lit phase approximated smoothly from synodic cycleFraction (0 = New, 0.5 = Full, 1 = New)
  val frac = cycleFraction.coerceIn(0f, 1f)
  val illumination = (1f - cos(frac * 2f * PI.toFloat())) * 0.5f // 0..1

  if (illumination > 0.96f) {
    drawCircle(color = moonYellow, radius = radius * 0.94f, center = center)
  } else if (illumination > 0.04f) {
    val waxing = frac < 0.5f
    val steps = 28
    val path = Path()
    for (i in 0..steps) {
      val t = -1f + 2f * (i.toFloat() / steps)
      val y = center.y + t * radius * 0.94f
      val halfW = kotlin.math.sqrt((1f - t * t).coerceAtLeast(0f)) * radius * 0.94f
      val edgeX = if (waxing) center.x + halfW else center.x - halfW
      if (i == 0) path.moveTo(edgeX, y) else path.lineTo(edgeX, y)
    }
    val innerCurveFactor = 1f - 2f * illumination // +1 = thin crescent, 0 = half, -1 = nearly full
    for (i in steps downTo 0) {
      val t = -1f + 2f * (i.toFloat() / steps)
      val y = center.y + t * radius * 0.94f
      val halfW = kotlin.math.sqrt((1f - t * t).coerceAtLeast(0f)) * radius * 0.94f
      val innerX = if (waxing) {
        center.x + halfW * innerCurveFactor
      } else {
        center.x - halfW * innerCurveFactor
      }
      path.lineTo(innerX, y)
    }
    path.close()
    drawPath(path = path, color = moonYellow)
  }

  // Crisp outer ring matching Image 1 & 2
  drawCircle(
    color = rimColor,
    radius = radius,
    center = center,
    style = Stroke(width = (radius * 0.14f).coerceAtLeast(1.5f))
  )
}
