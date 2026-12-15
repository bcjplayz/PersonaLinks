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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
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
import com.example.model.P4WeatherCondition
import com.example.model.PersonaThemeMode
import com.example.ui.theme.AntonFontFamily
import com.example.ui.theme.P4Ink
import com.example.ui.theme.P4RainbowColors
import com.example.ui.theme.PlusJakartaFontFamily
import java.util.Date
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun P4WeatherGlyph(
  weather: P4WeatherCondition,
  modifier: Modifier = Modifier
) {
  Canvas(modifier = modifier) {
    val w = size.width
    val h = size.height
    if (w <= 1f || h <= 1f) return@Canvas
    val cx = w * 0.5f
    val cy = h * 0.5f
    val minD = size.minDimension

    when (weather) {
      P4WeatherCondition.SUNNY, P4WeatherCondition.AUTO -> {
        val coreR = minD * 0.23f
        val rayInner = minD * 0.30f
        val rayOuter = minD * 0.44f
        for (i in 0 until 8) {
          val rad = (i * 45f) * PI.toFloat() / 180f
          drawLine(
            color = Color(0xFFFF7A00),
            start = Offset(cx + cos(rad) * rayInner, cy + sin(rad) * rayInner),
            end = Offset(cx + cos(rad) * rayOuter, cy + sin(rad) * rayOuter),
            strokeWidth = (minD * 0.09f).coerceAtLeast(1.8f),
            cap = StrokeCap.Round
          )
        }
        drawCircle(color = Color(0xFFFFD600), radius = coreR, center = Offset(cx, cy))
        drawCircle(
          color = P4Ink,
          radius = coreR,
          center = Offset(cx, cy),
          style = Stroke(width = (minD * 0.065f).coerceAtLeast(1.3f))
        )
      }

      P4WeatherCondition.CLOUDY -> {
        // Warm sun peeking behind cloud
        drawCircle(
          color = Color(0xFFFFB703),
          radius = minD * 0.17f,
          center = Offset(w * 0.68f, h * 0.32f)
        )
        drawCircle(
          color = P4Ink,
          radius = minD * 0.17f,
          center = Offset(w * 0.68f, h * 0.32f),
          style = Stroke(width = (minD * 0.05f).coerceAtLeast(1.1f))
        )
        // Layered cloud body
        val baseTop = h * 0.46f
        val baseH = h * 0.34f
        drawRoundRect(
          color = Color(0xFFFDFBF2),
          topLeft = Offset(w * 0.14f, baseTop),
          size = Size(w * 0.70f, baseH),
          cornerRadius = CornerRadius(baseH * 0.5f, baseH * 0.5f)
        )
        drawCircle(color = Color(0xFFFDFBF2), radius = minD * 0.19f, center = Offset(w * 0.40f, h * 0.46f))
        drawCircle(color = Color(0xFFFDFBF2), radius = minD * 0.15f, center = Offset(w * 0.60f, h * 0.50f))
        drawRoundRect(
          color = P4Ink,
          topLeft = Offset(w * 0.14f, baseTop),
          size = Size(w * 0.70f, baseH),
          cornerRadius = CornerRadius(baseH * 0.5f, baseH * 0.5f),
          style = Stroke(width = (minD * 0.055f).coerceAtLeast(1.2f))
        )
      }

      P4WeatherCondition.RAINY -> {
        val baseTop = h * 0.24f
        val baseH = h * 0.32f
        drawRoundRect(
          color = Color(0xFF94A3B8),
          topLeft = Offset(w * 0.16f, baseTop),
          size = Size(w * 0.68f, baseH),
          cornerRadius = CornerRadius(baseH * 0.5f, baseH * 0.5f)
        )
        drawCircle(color = Color(0xFF94A3B8), radius = minD * 0.17f, center = Offset(w * 0.40f, h * 0.28f))
        drawCircle(color = Color(0xFF94A3B8), radius = minD * 0.14f, center = Offset(w * 0.60f, h * 0.31f))
        drawRoundRect(
          color = P4Ink,
          topLeft = Offset(w * 0.16f, baseTop),
          size = Size(w * 0.68f, baseH),
          cornerRadius = CornerRadius(baseH * 0.5f, baseH * 0.5f),
          style = Stroke(width = (minD * 0.055f).coerceAtLeast(1.2f))
        )
        // Diagonal raindrops
        val dropXs = listOf(0.28f, 0.50f, 0.72f)
        dropXs.forEach { fx ->
          drawLine(
            color = Color(0xFF0284C7),
            start = Offset(w * fx, h * 0.64f),
            end = Offset(w * (fx - 0.08f), h * 0.86f),
            strokeWidth = (minD * 0.075f).coerceAtLeast(1.6f),
            cap = StrokeCap.Round
          )
        }
      }

      P4WeatherCondition.MIDNIGHT_FOG -> {
        // CRT screen bezel + yellow Midnight Channel fog rings
        drawRoundRect(
          color = Color(0xFF18181B),
          topLeft = Offset(w * 0.10f, h * 0.14f),
          size = Size(w * 0.80f, h * 0.72f),
          cornerRadius = CornerRadius(minD * 0.18f, minD * 0.18f)
        )
        drawRoundRect(
          color = Color(0xFFFFE600),
          topLeft = Offset(w * 0.10f, h * 0.14f),
          size = Size(w * 0.80f, h * 0.72f),
          cornerRadius = CornerRadius(minD * 0.18f, minD * 0.18f),
          style = Stroke(width = (minD * 0.065f).coerceAtLeast(1.3f))
        )
        drawLine(
          color = Color(0xFFFFE600).copy(alpha = 0.90f),
          start = Offset(w * 0.24f, h * 0.40f),
          end = Offset(w * 0.74f, h * 0.40f),
          strokeWidth = (minD * 0.07f).coerceAtLeast(1.4f),
          cap = StrokeCap.Round
        )
        drawLine(
          color = Color(0xFFFF9900).copy(alpha = 0.85f),
          start = Offset(w * 0.30f, h * 0.58f),
          end = Offset(w * 0.66f, h * 0.58f),
          strokeWidth = (minD * 0.07f).coerceAtLeast(1.4f),
          cap = StrokeCap.Round
        )
      }
    }
  }
}

@Composable
fun P4GoldenHeaderBar(
  currentDate: Date,
  calStr: String,
  dayStr: String,
  clockStr: String,
  period: DayPeriod,
  p4WeatherOverride: P4WeatherCondition,
  upcomingReminder: UpcomingCalendarReminder?,
  onDateTimeClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val isMidnightChannel = period == DayPeriod.DARK_HOUR
  val resolvedWeather = remember(p4WeatherOverride, period, currentDate) {
    P4WeatherCondition.resolveFor(p4WeatherOverride, period, currentDate)
  }

  val infinite = rememberInfiniteTransition(label = "p4g_header_anim")
  val flowerSpin by infinite.animateFloat(
    initialValue = 0f,
    targetValue = 360f,
    animationSpec = infiniteRepeatable(
      animation = tween(22000, easing = LinearEasing),
      repeatMode = RepeatMode.Restart
    ),
    label = "p4g_flower_spin"
  )

  val dividerColor = if (isMidnightChannel) Color(0xFFFFE600) else P4Ink
  val topSafeColor = if (isMidnightChannel) Color(0xFF141317) else Color(0xFFFFE600)
  val cardBg = if (isMidnightChannel) Color(0xFF1D1B14) else Color(0xFFFFFBF0)
  val cardBorder = if (isMidnightChannel) Color(0xFFFFE600) else P4Ink
  val dateTextColor = if (isMidnightChannel) Color(0xFFFFEA38) else P4Ink
  val dayPillBg = if (isMidnightChannel) Color(0xFFFFE600) else P4Ink
  val dayPillText = if (isMidnightChannel) P4Ink else Color(0xFFFFEA38)
  val periodLabelColor = if (isMidnightChannel) Color(0xFFFFE600) else P4Ink
  val subLabelColor = if (isMidnightChannel) Color(0xFFD6C98F) else Color(0xFF9A4400)

  val nextDeadlineLine = remember(upcomingReminder, resolvedWeather) {
    if (upcomingReminder != null && upcomingReminder.daysUntil <= 14) {
      val countTag = when (upcomingReminder.daysUntil) {
        0 -> "TODAY"
        1 -> "1d"
        else -> "${upcomingReminder.daysUntil}d"
      }
      "${upcomingReminder.title} · $countTag"
    } else {
      resolvedWeather.forecastHeadline
    }
  }

  Column(modifier = modifier.fillMaxWidth()) {
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .background(topSafeColor)
        .statusBarsPadding()
    ) {
      Column(modifier = Modifier.fillMaxWidth()) {
        // Signature Persona 4 Golden broadcast rainbow test strip
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .height(6.dp)
        ) {
          P4RainbowColors.forEach { stripColor ->
            Box(
              modifier = Modifier
                .weight(1f)
                .height(6.dp)
                .background(if (isMidnightChannel) stripColor.copy(alpha = 0.80f) else stripColor)
            )
          }
        }

        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(70.dp)
            .testTag("p4_golden_header")
        ) {
          Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            if (w <= 1f || h <= 1f) return@Canvas

            if (isMidnightChannel) {
              drawRect(
                brush = Brush.horizontalGradient(
                  colors = listOf(Color(0xFF141317), Color(0xFF241F0D), Color(0xFF161519))
                )
              )
              var scanY = 6.dp.toPx()
              while (scanY < h) {
                drawLine(
                  color = Color(0xFFFFE600).copy(alpha = 0.10f),
                  start = Offset(0f, scanY),
                  end = Offset(w, scanY),
                  strokeWidth = 1.dp.toPx()
                )
                scanY += 6.dp.toPx()
              }
            } else {
              drawRect(
                brush = Brush.horizontalGradient(
                  colors = listOf(Color(0xFFFFF438), Color(0xFFFFDE00), Color(0xFFF6B800))
                )
              )
              val sheen = Path().apply {
                moveTo(w * 0.34f, 0f)
                lineTo(w * 0.62f, 0f)
                lineTo(w * 0.46f, h)
                lineTo(w * 0.18f, h)
                close()
              }
              drawPath(sheen, color = Color.White.copy(alpha = 0.20f))
            }

            drawP4FlowerIcon(
              center = Offset(w * 0.45f, h * 0.85f),
              petalRadius = 24.dp.toPx(),
              rotationDeg = flowerSpin,
              alpha = if (isMidnightChannel) 0.25f else 0.48f
            )
          }

          Row(
            modifier = Modifier
              .fillMaxSize()
              .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            // Left: Angled Date & Weekday Corner Card + Inaba Brand Tag
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              Box(modifier = Modifier.padding(bottom = 2.dp, end = 2.dp)) {
                Box(
                  modifier = Modifier
                    .matchParentSize()
                    .offset(x = 3.dp, y = 3.dp)
                    .graphicsLayer { rotationZ = -1.5f }
                    .clip(RoundedCornerShape(5.dp))
                    .background(if (isMidnightChannel) Color(0xFFFF9900) else P4Ink)
                )
                Row(
                  modifier = Modifier
                    .graphicsLayer { rotationZ = -1.5f }
                    .clip(RoundedCornerShape(5.dp))
                    .background(cardBg)
                    .border(2.dp, cardBorder, RoundedCornerShape(5.dp))
                    .padding(horizontal = 9.dp, vertical = 4.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                  Text(
                    text = calStr,
                    style = TextStyle(
                      fontFamily = AntonFontFamily,
                      fontStyle = FontStyle.Italic,
                      fontSize = 21.sp,
                      lineHeight = 22.sp,
                      color = dateTextColor
                    )
                  )
                  Box(
                    modifier = Modifier
                      .clip(RoundedCornerShape(3.dp))
                      .background(dayPillBg)
                      .padding(horizontal = 5.dp, vertical = 2.dp)
                  ) {
                    Text(
                      text = dayStr.uppercase(),
                      style = TextStyle(
                        fontFamily = AntonFontFamily,
                        fontSize = 11.sp,
                        letterSpacing = 0.5.sp,
                        color = dayPillText
                      )
                    )
                  }
                }
              }

              Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(
                  text = "S.Link",
                  style = TextStyle(
                    fontFamily = AntonFontFamily,
                    fontStyle = FontStyle.Italic,
                    fontSize = 18.sp,
                    lineHeight = 19.sp,
                    color = if (isMidnightChannel) Color(0xFFFFEA38) else P4Ink
                  )
                )
                Text(
                  text = if (isMidnightChannel) "MIDNIGHT CH." else "INABA TV",
                  style = TextStyle(
                    fontFamily = PlusJakartaFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 9.sp,
                    letterSpacing = 0.8.sp,
                    color = if (isMidnightChannel) Color(0xFFFF9900) else Color(0xFF7A3800)
                  )
                )
              }
            }

            // Right: Tappable TV Forecast & Time-Slot Bezel Pill
            Row(
              modifier = Modifier
                .widthIn(max = 205.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(cardBg)
                .border(2.dp, cardBorder, RoundedCornerShape(8.dp))
                .clickable(
                  role = Role.Button,
                  onClickLabel = "Open Persona 4 Calendar",
                  onClick = onDateTimeClick
                )
                .minimumInteractiveComponentSize()
                .padding(horizontal = 9.dp, vertical = 5.dp)
                .testTag("header_datetime_trigger"),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
              P4WeatherGlyph(
                weather = resolvedWeather,
                modifier = Modifier.size(26.dp)
              )
              Column(horizontalAlignment = Alignment.End) {
                Text(
                  text = "${period.titleFor(PersonaThemeMode.P4).uppercase()} · $clockStr",
                  style = TextStyle(
                    fontFamily = PlusJakartaFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 10.5.sp,
                    letterSpacing = 0.2.sp,
                    color = periodLabelColor
                  ),
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis
                )
                Text(
                  text = nextDeadlineLine.uppercase(),
                  style = TextStyle(
                    fontFamily = PlusJakartaFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 9.5.sp,
                    letterSpacing = 0.3.sp,
                    color = subLabelColor
                  ),
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis
                )
              }
            }
          }
        }
      }
    }
    HorizontalDivider(thickness = 2.dp, color = dividerColor)
  }
}
