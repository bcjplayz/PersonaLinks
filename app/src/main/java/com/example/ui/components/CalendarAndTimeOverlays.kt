package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.CalendarEventSource
import com.example.data.CalendarReminderSnapshot
import com.example.model.DayPeriod
import com.example.model.LunarClockHelper
import com.example.model.P4WeatherCondition
import com.example.model.PersonaThemeMode
import com.example.ui.theme.AntonFontFamily
import com.example.ui.theme.CosmeticaFontFamily
import com.example.ui.theme.LibreFranklinFontFamily
import com.example.ui.theme.LocalIsDarkHour
import com.example.ui.theme.LocalPersonaPalette
import com.example.ui.theme.PlusJakartaFontFamily
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private data class FloatingClockSpec(
  val xFraction: Float,
  val yFraction: Float,
  val tiltDeg: Float,
  val scale: Float,
  val preStrikeText: String,
  val strikeText: String,
  val driftXDir: Float,
  val driftYDir: Float,
  val baseAlpha: Float
)

private val FLOATING_DARK_HOUR_CLOCKS = listOf(
  FloatingClockSpec(0.18f, 0.44f, -11f, 0.72f, "11:59", "00:00", -1f, 0.4f, 0.50f),
  FloatingClockSpec(0.68f, 0.46f, -7f, 1.04f, "11:59", "12:00", 0.9f, -0.5f, 0.88f),
  FloatingClockSpec(0.37f, 0.56f, 6f, 0.78f, "23:59", "00:00", -0.8f, 0.9f, 0.68f),
  FloatingClockSpec(0.67f, 0.64f, 12f, 1.15f, "11:59.56", "00:00.00", 1.1f, 0.8f, 0.95f),
  FloatingClockSpec(0.79f, 0.19f, -28f, 0.66f, "11:59.58", "00:00.00", 1.2f, -1.1f, 0.36f),
  FloatingClockSpec(0.27f, 0.52f, -14f, 0.58f, "11:59.59", "00:00.00", -1.1f, -0.4f, 0.44f),
  FloatingClockSpec(0.19f, 0.27f, 15f, 0.62f, "23:59.59", "00:00.00", -0.9f, -1.0f, 0.40f)
)

@Composable
fun DarkHourTransitionOverlay(
  visible: Boolean,
  themeMode: PersonaThemeMode = LocalPersonaPalette.current.mode,
  onDismiss: () -> Unit
) {
  if (!visible) return
  if (themeMode != PersonaThemeMode.P3) {
    MidnightChannelTransitionOverlay(
      visible = visible,
      onDismiss = onDismiss
    )
    return
  }

  BackHandler(enabled = true) { onDismiss() }

  val timeline = remember { Animatable(0f) }
  LaunchedEffect(visible) {
    timeline.snapTo(0f)
    timeline.animateTo(
      targetValue = 1f,
      animationSpec = tween(durationMillis = 3350, easing = LinearEasing)
    )
  }

  val p = timeline.value
  val textMeasurer = rememberTextMeasurer()

  // Pre-measure cardinal Roman numerals & floating clock layouts outside Canvas.onDraw
  // so frame animation causes zero glyph layout allocations.
  val cardinalRomanLayouts = remember(textMeasurer) {
    mapOf(
      0 to "XII",
      3 to "III",
      6 to "VI",
      9 to "IX"
    ).mapValues { (_, numeral) ->
      textMeasurer.measure(
        text = numeral,
        style = TextStyle(
          fontFamily = CosmeticaFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 13.sp,
          color = Color.White
        ),
        maxLines = 1
      )
    }
  }

  val floatingClockLayouts = remember(textMeasurer) {
    val map = mutableMapOf<Pair<Int, String>, TextLayoutResult>()
    FLOATING_DARK_HOUR_CLOCKS.forEachIndexed { idx, spec ->
      val style = TextStyle(
        fontFamily = CosmeticaFontFamily,
        fontWeight = FontWeight.Bold,
        fontStyle = FontStyle.Italic,
        fontSize = (24f * spec.scale).sp,
        letterSpacing = 1.6.sp,
        color = Color.White
      )
      val texts = buildList {
        add(spec.preStrikeText)
        add(spec.strikeText)
        if (spec.preStrikeText.contains(".56")) {
          add("11:59.57")
          add("11:59.58")
          add("11:59.59")
        }
      }.distinct()
      texts.forEach { label ->
        map[idx to label] = textMeasurer.measure(text = label, style = style, maxLines = 1)
      }
    }
    map
  }

  val globalAlpha = when {
    p < 0.06f -> (p / 0.06f)
    p > 0.88f -> ((1f - p) / 0.12f).coerceIn(0f, 1f)
    else -> 1f
  }
  val strikeProgress = ((p - 0.42f) / 0.24f).coerceIn(0f, 1f)
  val afterStrike = p >= 0.42f
  val greenWashAlpha = ((p - 0.38f) / 0.30f).coerceIn(0f, 1f) * 0.72f
  val flashAlpha = if (p in 0.41f..0.52f) {
    (1f - ((p - 0.41f) / 0.11f)).coerceIn(0f, 1f) * 0.58f
  } else {
    0f
  }
  val bannerAlpha = when {
    p < 0.54f -> 0f
    p < 0.68f -> (p - 0.54f) / 0.14f
    p > 0.86f -> ((1f - p) / 0.14f).coerceIn(0f, 1f)
    else -> 1f
  }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .alpha(globalAlpha)
      .clickable(
        interactionSource = remember { MutableInteractionSource() },
        indication = null
      ) {
        if (p > 0.25f) onDismiss()
      }
      .testTag("dark_hour_strike_overlay"),
    contentAlignment = Alignment.Center
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val w = size.width
      val h = size.height
      if (w <= 1f || h <= 1f) return@Canvas
      val center = Offset(w * 0.5f, h * 0.46f)
      val clockRadius = size.minDimension * 0.22f

      // Deep midnight darkening + eerie Dark Hour emerald wash
      drawRect(color = Color(0xFF020704).copy(alpha = 0.86f))
      if (greenWashAlpha > 0f) {
        drawRect(
          brush = Brush.radialGradient(
            colors = listOf(
              Color(0xFF1DFF5E).copy(alpha = greenWashAlpha * 0.65f),
              Color(0xFF0A6121).copy(alpha = greenWashAlpha * 0.85f),
              Color(0xFF021608).copy(alpha = greenWashAlpha)
            ),
            center = center,
            radius = (size.maxDimension * 0.75f).coerceAtLeast(1f)
          )
        )
      }

      // Expanding emerald shockwave rings upon 00:00 strike
      if (strikeProgress > 0f) {
        val waveRadius = clockRadius + strikeProgress * size.maxDimension * 0.72f
        drawCircle(
          color = Color(0xFF56FF7A).copy(alpha = (1f - strikeProgress) * 0.78f),
          radius = waveRadius,
          center = center,
          style = Stroke(width = (10f * (1f - strikeProgress * 0.7f)).coerceAtLeast(1f).dp.toPx())
        )
        drawCircle(
          color = Color.White.copy(alpha = (1f - strikeProgress) * 0.5f),
          radius = waveRadius * 0.76f,
          center = center,
          style = Stroke(width = 2.dp.toPx())
        )
      }

      // Central translucent Roman-numeral analog clock face
      val dialAlpha = (1f - strikeProgress * 0.82f).coerceIn(0.08f, 0.92f)
      val dialScale = 1f + strikeProgress * 0.22f
      val rDial = clockRadius * dialScale
      val ringColor = if (afterStrike) Color(0xFFA8FFBE) else Color.White

      drawCircle(
        color = ringColor.copy(alpha = dialAlpha * 0.58f),
        radius = rDial,
        center = center,
        style = Stroke(width = 3.5.dp.toPx())
      )
      drawCircle(
        color = ringColor.copy(alpha = dialAlpha * 0.30f),
        radius = rDial * 0.80f,
        center = center,
        style = Stroke(width = 1.5.dp.toPx())
      )

      // 12 hour ticks + cardinal Roman numerals (XII, III, VI, IX)
      for (i in 0 until 12) {
        val angleRad = (-90f + i * 30f) * PI.toFloat() / 180f
        val shatterOffset = if (strikeProgress > 0f) {
          Offset(
            x = cos(angleRad) * strikeProgress * 46.dp.toPx(),
            y = sin(angleRad) * strikeProgress * 46.dp.toPx()
          )
        } else {
          Offset.Zero
        }
        val tickStart = Offset(
          x = center.x + shatterOffset.x + cos(angleRad) * (rDial * 0.82f),
          y = center.y + shatterOffset.y + sin(angleRad) * (rDial * 0.82f)
        )
        val tickEnd = Offset(
          x = center.x + shatterOffset.x + cos(angleRad) * (rDial * 0.96f),
          y = center.y + shatterOffset.y + sin(angleRad) * (rDial * 0.96f)
        )
        drawLine(
          color = ringColor.copy(alpha = dialAlpha * 0.65f),
          start = tickStart,
          end = tickEnd,
          strokeWidth = if (i % 3 == 0) 2.5.dp.toPx() else 1.2.dp.toPx()
        )

        val labelLayout = cardinalRomanLayouts[i]
        if (labelLayout != null) {
          val numDist = rDial * 0.68f
          drawText(
            textLayoutResult = labelLayout,
            color = ringColor.copy(alpha = dialAlpha * 0.78f),
            topLeft = Offset(
              x = center.x + shatterOffset.x + cos(angleRad) * numDist - labelLayout.size.width / 2f,
              y = center.y + shatterOffset.y + sin(angleRad) * numDist - labelLayout.size.height / 2f
            )
          )
        }
      }

      // Sweeping clock hands converging directly onto 12 (XII) at strike time (p = 0.42)
      val approach = (p / 0.42f).coerceIn(0f, 1f)
      val minuteDeg = -28f * (1f - approach) - 90f
      val hourDeg = -6f * (1f - approach) - 90f
      val secDeg = (-50f + 50f * approach) - 90f

      val hourRad = hourDeg * PI.toFloat() / 180f
      val minRad = minuteDeg * PI.toFloat() / 180f
      val secRad = secDeg * PI.toFloat() / 180f

      drawLine(
        color = Color.White.copy(alpha = dialAlpha * 0.88f),
        start = center,
        end = Offset(center.x + cos(hourRad) * rDial * 0.48f, center.y + sin(hourRad) * rDial * 0.48f),
        strokeWidth = 4.dp.toPx(),
        cap = StrokeCap.Round
      )
      drawLine(
        color = Color.White.copy(alpha = dialAlpha * 0.92f),
        start = center,
        end = Offset(center.x + cos(minRad) * rDial * 0.72f, center.y + sin(minRad) * rDial * 0.72f),
        strokeWidth = 2.6.dp.toPx(),
        cap = StrokeCap.Round
      )
      drawLine(
        color = Color(0xFF56FF7A).copy(alpha = dialAlpha),
        start = center,
        end = Offset(center.x + cos(secRad) * rDial * 0.80f, center.y + sin(secRad) * rDial * 0.80f),
        strokeWidth = 1.5.dp.toPx(),
        cap = StrokeCap.Round
      )

      // Scattered tilted floating digital clocks
      FLOATING_DARK_HOUR_CLOCKS.forEachIndexed { idx, spec ->
        val appearStart = idx * 0.032f
        val localIn = ((p - appearStart) / 0.14f).coerceIn(0f, 1f)
        val localOut = (1f - strikeProgress * 1.15f).coerceIn(0f, 1f)
        val clockAlpha = spec.baseAlpha * localIn * localOut
        if (clockAlpha > 0.02f) {
          val liveText = if (afterStrike) {
            spec.strikeText
          } else if (spec.preStrikeText.contains(".56") && p > 0.22f) {
            val sec = 56 + ((p - 0.22f) / 0.20f * 4f).toInt().coerceIn(0, 3)
            "11:59.$sec"
          } else {
            spec.preStrikeText
          }

          val layout = floatingClockLayouts[idx to liveText] ?: return@forEachIndexed
          val cx = w * spec.xFraction + spec.driftXDir * strikeProgress * 64.dp.toPx()
          val cy = h * spec.yFraction + spec.driftYDir * strikeProgress * 56.dp.toPx()
          val color = if (afterStrike) Color(0xFF9EFFB4) else Color.White

          rotate(degrees = spec.tiltDeg + spec.driftXDir * strikeProgress * 16f, pivot = Offset(cx, cy)) {
            drawText(
              textLayoutResult = layout,
              color = color.copy(alpha = clockAlpha),
              shadow = Shadow(
                color = if (afterStrike) Color(0xFF00FF44).copy(alpha = clockAlpha * 0.65f) else Color.White.copy(alpha = clockAlpha * 0.35f),
                offset = Offset.Zero,
                blurRadius = 10f
              ),
              topLeft = Offset(cx - layout.size.width / 2f, cy - layout.size.height / 2f)
            )
          }
        }
      }

      // Midnight flash burst
      if (flashAlpha > 0f) {
        drawRect(color = Color(0xFFD8FFE2).copy(alpha = flashAlpha))
      }
    }

    // Dark Hour emerald title banner after midnight strike
    if (bannerAlpha > 0.01f) {
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
          .alpha(bannerAlpha)
          .padding(horizontal = 24.dp)
      ) {
        Text(
          text = "00:00:00",
          style = TextStyle(
            fontFamily = CosmeticaFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            letterSpacing = 4.sp,
            color = Color(0xFFB5FFCA)
          )
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
          text = "DARK HOUR",
          style = TextStyle(
            fontFamily = CosmeticaFontFamily,
            fontWeight = FontWeight.Black,
            fontStyle = FontStyle.Italic,
            fontSize = 48.sp,
            letterSpacing = 2.sp,
            color = Color(0xFF56FF7A),
            shadow = Shadow(
              color = Color(0xE602240B),
              offset = Offset(6f, 6f),
              blurRadius = 8f
            )
          ),
          textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = "THE HIDDEN HOUR BETWEEN DAYS",
          style = TextStyle(
            fontFamily = CosmeticaFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            letterSpacing = 2.2.sp,
            color = Color.White.copy(alpha = 0.85f)
          ),
          textAlign = TextAlign.Center
        )
      }
    }
  }
}

private data class DayRailEntry(
  val offsetDays: Int,
  val dowInt: Int,
  val isTargetToday: Boolean,
  val isDayFullMoon: Boolean,
  val numLayout: TextLayoutResult,
  val dowLayout: TextLayoutResult
)

@Composable
fun DayTransitionOverlay(
  date: Date?,
  themeMode: PersonaThemeMode = LocalPersonaPalette.current.mode,
  p4Weather: P4WeatherCondition = P4WeatherCondition.SUNNY,
  onDismiss: () -> Unit
) {
  if (date == null) return
  if (themeMode == PersonaThemeMode.P4) {
    P4DayTransitionContent(
      date = date,
      weather = p4Weather,
      onDismiss = onDismiss
    )
    return
  }

  BackHandler(enabled = true) { onDismiss() }

  val targetDateKey = remember(date.time) { LunarClockHelper.dateKeyFor(date) }
  val timeline = remember(targetDateKey) { Animatable(0f) }
  LaunchedEffect(targetDateKey) {
    timeline.snapTo(0f)
    timeline.animateTo(
      targetValue = 1f,
      animationSpec = tween(durationMillis = 3250, easing = LinearEasing)
    )
  }

  val p = timeline.value
  val slideEase = remember { CubicBezierEasing(0.16f, 1f, 0.3f, 1f) }
  val railSlide = slideEase.transform(((p - 0.08f) / 0.36f).coerceIn(0f, 1f))
  val ringPulse = ((p - 0.36f) / 0.45f).coerceIn(0f, 1f)
  val overallAlpha = when {
    p < 0.08f -> p / 0.08f
    p > 0.86f -> ((1f - p) / 0.14f).coerceIn(0f, 1f)
    else -> 1f
  }

  val textMeasurer = rememberTextMeasurer()

  val targetMoon = remember(targetDateKey) {
    val targetCal = Calendar.getInstance().apply {
      time = date
      set(Calendar.HOUR_OF_DAY, 12)
      set(Calendar.MINUTE, 0)
      set(Calendar.SECOND, 0)
      set(Calendar.MILLISECOND, 0)
    }
    LunarClockHelper.getMoonPhase(targetCal.time)
  }
  val isTargetFullMoon = targetMoon.daysUntilFullMoon == 0

  val precomputedHud = remember(targetDateKey, textMeasurer) {
    val targetCal = Calendar.getInstance().apply {
      time = date
      set(Calendar.HOUR_OF_DAY, 12)
      set(Calendar.MINUTE, 0)
      set(Calendar.SECOND, 0)
      set(Calendar.MILLISECOND, 0)
    }
    val yearText = targetCal.get(Calendar.YEAR).toString()
    val monthNumText = (targetCal.get(Calendar.MONTH) + 1).toString()
    val monthNameText = SimpleDateFormat("MMMM", Locale.US).format(targetCal.time)

    val moonHudTop = textMeasurer.measure(
      text = if (isTargetFullMoon) "FULL" else "LIMIT",
      style = TextStyle(
        fontFamily = CosmeticaFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 10.sp,
        letterSpacing = 1.4.sp,
        color = Color(0xFFFFEA38)
      ),
      maxLines = 1
    )
    val moonHudBottom = textMeasurer.measure(
      text = if (isTargetFullMoon) "MOON" else "${targetMoon.daysUntilFullMoon}",
      style = TextStyle(
        fontFamily = CosmeticaFontFamily,
        fontWeight = FontWeight.Black,
        fontSize = if (isTargetFullMoon) 15.sp else 23.sp,
        color = Color(0xFFFFEA38)
      ),
      maxLines = 1
    )
    val yearLayout = textMeasurer.measure(
      text = yearText,
      style = TextStyle(
        fontFamily = CosmeticaFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        color = Color.White
      ),
      maxLines = 1
    )
    val monthNameLayout = textMeasurer.measure(
      text = monthNameText,
      style = TextStyle(
        fontFamily = CosmeticaFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 15.sp,
        color = Color.White.copy(alpha = 0.94f)
      ),
      maxLines = 1
    )
    val monthBigLayout = textMeasurer.measure(
      text = monthNumText,
      style = TextStyle(
        fontFamily = CosmeticaFontFamily,
        fontWeight = FontWeight.Black,
        fontSize = 72.sp,
        color = Color.White
      ),
      maxLines = 1
    )
    val fullTagLayout = textMeasurer.measure(
      text = "FULL MOON",
      style = TextStyle(
        fontFamily = CosmeticaFontFamily,
        fontWeight = FontWeight.Black,
        fontSize = 8.5.sp,
        letterSpacing = 0.8.sp,
        color = Color(0xFFFFEA38)
      ),
      maxLines = 1
    )
    val hintLayout = textMeasurer.measure(
      text = "TAP TO CONTINUE",
      style = TextStyle(
        fontFamily = CosmeticaFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 10.sp,
        letterSpacing = 1.6.sp,
        color = Color.White.copy(alpha = 0.45f)
      ),
      maxLines = 1
    )

    val railDays = (-3..4).map { offsetDays ->
      val dayCal = (targetCal.clone() as Calendar).apply {
        add(Calendar.DAY_OF_MONTH, offsetDays)
      }
      val dayNum = dayCal.get(Calendar.DAY_OF_MONTH).toString()
      val dowInt = dayCal.get(Calendar.DAY_OF_WEEK)
      val dowLabel = when (dowInt) {
        Calendar.SUNDAY -> "SUN"
        Calendar.MONDAY -> "MON"
        Calendar.TUESDAY -> "TUE"
        Calendar.WEDNESDAY -> "WED"
        Calendar.THURSDAY -> "THU"
        Calendar.FRIDAY -> "FRI"
        else -> "SAT"
      }
      val isTargetToday = offsetDays == 0
      val dayMoon = LunarClockHelper.getMoonPhase(dayCal.time)
      val isDayFullMoon = dayMoon.daysUntilFullMoon == 0
      val numLayout = textMeasurer.measure(
        text = dayNum,
        style = TextStyle(
          fontFamily = CosmeticaFontFamily,
          fontWeight = FontWeight.Black,
          fontSize = if (isTargetToday) 32.sp else 29.sp,
          color = if (isDayFullMoon) Color(0xFFFFEA38) else Color.White
        ),
        maxLines = 1
      )
      val dowLayout = textMeasurer.measure(
        text = dowLabel,
        style = TextStyle(
          fontFamily = CosmeticaFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 13.sp,
          letterSpacing = 0.8.sp,
          color = if (isDayFullMoon) Color(0xFFFFF39C) else Color.White
        ),
        maxLines = 1
      )
      DayRailEntry(
        offsetDays = offsetDays,
        dowInt = dowInt,
        isTargetToday = isTargetToday,
        isDayFullMoon = isDayFullMoon,
        numLayout = numLayout,
        dowLayout = dowLayout
      )
    }

    listOf(moonHudTop, moonHudBottom, yearLayout, monthNameLayout, monthBigLayout, fullTagLayout, hintLayout) to railDays
  }

  val layouts = precomputedHud.first
  val railDays = precomputedHud.second
  val moonHudTop = layouts[0]
  val moonHudBottom = layouts[1]
  val yearLayout = layouts[2]
  val monthNameLayout = layouts[3]
  val monthBigLayout = layouts[4]
  val fullTagLayout = layouts[5]
  val hintLayout = layouts[6]

  Box(
    modifier = Modifier
      .fillMaxSize()
      .alpha(overallAlpha)
      .clickable(
        interactionSource = remember { MutableInteractionSource() },
        indication = null
      ) {
        if (p > 0.18f) onDismiss()
      }
      .testTag("day_transition_overlay")
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val w = size.width
      val h = size.height
      if (w <= 1f || h <= 1f) return@Canvas

      // 1. Deep navy Persona 3 Reload background (#0F1726)
      drawRect(color = Color(0xFF0F1726))

      // 2. Bold diagonal royal-blue band sloping downward left -> right (#0047A8)
      val bandPath = Path().apply {
        moveTo(0f, h * 0.21f)
        lineTo(w, h * 0.56f)
        lineTo(w, h * 0.77f)
        lineTo(0f, h * 0.42f)
        close()
      }
      drawPath(
        path = bandPath,
        brush = Brush.horizontalGradient(
          colors = listOf(Color(0xFF00409E), Color(0xFF004DBB), Color(0xFF003B94))
        )
      )

      // Top-right P3R Lunar telemetry badge
      val hudMoonCenter = Offset(w - 38.dp.toPx(), 64.dp.toPx())
      if (isTargetFullMoon) {
        val glowR = 56.dp.toPx().coerceAtLeast(1f)
        drawCircle(
          brush = Brush.radialGradient(
            colors = listOf(Color(0x66FFEA38), Color.Transparent),
            center = hudMoonCenter,
            radius = glowR
          ),
          radius = glowR,
          center = hudMoonCenter
        )
      }
      drawP3RMoonGraphic(
        center = hudMoonCenter,
        radius = 20.dp.toPx(),
        cycleFraction = targetMoon.cycleFraction,
        isDarkHour = false
      )
      drawText(
        textLayoutResult = moonHudTop,
        topLeft = Offset(hudMoonCenter.x - 28.dp.toPx() - moonHudTop.size.width, hudMoonCenter.y - 17.dp.toPx())
      )
      drawText(
        textLayoutResult = moonHudBottom,
        topLeft = Offset(hudMoonCenter.x - 28.dp.toPx() - moonHudBottom.size.width, hudMoonCenter.y - 5.dp.toPx())
      )

      // 3. Year, Month Name & Giant Month Numeral on the left inside the blue band
      val bandLeftCenterY = h * 0.315f
      drawText(
        textLayoutResult = yearLayout,
        topLeft = Offset(w * 0.08f, bandLeftCenterY - 22.dp.toPx())
      )
      drawText(
        textLayoutResult = monthNameLayout,
        topLeft = Offset(w * 0.08f, bandLeftCenterY + 2.dp.toPx())
      )
      drawText(
        textLayoutResult = monthBigLayout,
        topLeft = Offset(w * 0.25f, bandLeftCenterY - monthBigLayout.size.height * 0.52f)
      )

      // 4. Concentric cyan/blue target rings around today's focal node
      val targetFocus = Offset(w * 0.56f, h * 0.50f)
      val ringAlpha = (0.38f + 0.38f * railSlide)
      drawCircle(
        color = Color(0xFF42A8FF).copy(alpha = ringAlpha * 0.28f),
        radius = 44.dp.toPx(),
        center = targetFocus
      )
      drawCircle(
        color = Color(0xFF2CD4FF).copy(alpha = ringAlpha * 0.45f),
        radius = 30.dp.toPx(),
        center = targetFocus
      )
      drawCircle(
        color = Color(0xFF47CEFF).copy(alpha = ringAlpha * 0.72f),
        radius = (58.dp.toPx() + ringPulse * 26.dp.toPx()),
        center = targetFocus,
        style = Stroke(width = 6.dp.toPx())
      )
      if (ringPulse > 0.05f) {
        drawCircle(
          color = Color(0xFF7BEBFF).copy(alpha = (1f - ringPulse) * 0.65f),
          radius = (68.dp.toPx() + ringPulse * 54.dp.toPx()),
          center = targetFocus,
          style = Stroke(width = 2.5.dp.toPx())
        )
      }

      // 5. Crisp diagonal white rail line
      val railP1 = Offset(w * 0.14f, h * 0.88f)
      val railP2 = Offset(w * 1.04f, h * 0.14f)
      drawLine(
        color = Color.White,
        start = railP1,
        end = railP2,
        strokeWidth = 2.6.dp.toPx()
      )

      val dx = railP2.x - railP1.x
      val dy = railP2.y - railP1.y
      val len = kotlin.math.sqrt(dx * dx + dy * dy).coerceAtLeast(1f)
      val ux = dx / len
      val uy = dy / len
      val nx = -uy
      val ny = ux

      val railAnchor = Offset(w * 0.60f, h * 0.505f)
      val spacing = (size.minDimension * 0.25f)
      val animatedShift = (1f - railSlide) * 1.0f

      railDays.forEach { entry ->
        val posAlong = (entry.offsetDays + animatedShift) * spacing
        val basePos = Offset(railAnchor.x + ux * posAlong, railAnchor.y + uy * posAlong)
        val labelPos = Offset(basePos.x - nx * 28.dp.toPx(), basePos.y - ny * 28.dp.toPx())
        val spherePos = Offset(basePos.x + nx * 28.dp.toPx(), basePos.y + ny * 28.dp.toPx())

        if (labelPos.x in -120f..(w + 120f) && labelPos.y in -120f..(h + 120f)) {
          val totalW = entry.numLayout.size.width + 6.dp.toPx() + entry.dowLayout.size.width
          val startX = labelPos.x - totalW * 0.5f
          val numTopY = labelPos.y - entry.numLayout.size.height * 0.5f
          val dowLeft = startX + entry.numLayout.size.width + 6.dp.toPx()
          val dowTopY = labelPos.y - entry.dowLayout.size.height * 0.35f

          drawText(textLayoutResult = entry.numLayout, topLeft = Offset(startX, numTopY))
          drawText(textLayoutResult = entry.dowLayout, topLeft = Offset(dowLeft, dowTopY))

          if (entry.dowInt == Calendar.SATURDAY || entry.dowInt == Calendar.SUNDAY) {
            val barColor = if (entry.dowInt == Calendar.SATURDAY) Color(0xFF33D6FF) else Color(0xFFE63B3B)
            drawRect(
              color = barColor,
              topLeft = Offset(dowLeft, dowTopY + entry.dowLayout.size.height + 1.5.dp.toPx()),
              size = Size(entry.dowLayout.size.width.toFloat(), 3.dp.toPx())
            )
          }

          if (entry.isDayFullMoon) {
            drawText(
              textLayoutResult = fullTagLayout,
              topLeft = Offset(startX, numTopY - fullTagLayout.size.height - 1.dp.toPx())
            )
          }

          val sphereR = if (entry.isDayFullMoon) 15.5.dp.toPx() else 14.dp.toPx()
          drawCircle(
            color = Color.Black.copy(alpha = 0.35f),
            radius = sphereR,
            center = Offset(spherePos.x - 2.dp.toPx(), spherePos.y + 3.dp.toPx())
          )
          when {
            entry.isDayFullMoon -> {
              val fullGlowR = (sphereR * 2.2f).coerceAtLeast(1f)
              drawCircle(
                brush = Brush.radialGradient(
                  colors = listOf(Color(0x99FFEA38), Color.Transparent),
                  center = spherePos,
                  radius = fullGlowR
                ),
                radius = fullGlowR,
                center = spherePos
              )
              drawP3RMoonGraphic(
                center = spherePos,
                radius = sphereR,
                cycleFraction = 0.5f,
                isDarkHour = false
              )
              if (entry.isTargetToday) {
                drawCircle(
                  color = Color(0xFF47CEFF),
                  radius = sphereR + 3.5.dp.toPx(),
                  center = spherePos,
                  style = Stroke(width = 2.4.dp.toPx())
                )
              }
            }
            entry.isTargetToday -> {
              drawCircle(
                color = Color(0xFF47CEFF),
                radius = sphereR * 0.86f,
                center = spherePos
              )
              drawCircle(
                color = Color.White,
                radius = sphereR * 0.52f,
                center = spherePos
              )
              drawCircle(
                color = Color.White,
                radius = sphereR + 2.dp.toPx(),
                center = spherePos,
                style = Stroke(width = 2.6.dp.toPx())
              )
            }
            else -> {
              drawCircle(
                color = Color.White.copy(alpha = if (entry.offsetDays < 0) 0.78f else 1f),
                radius = sphereR,
                center = spherePos
              )
            }
          }
        }
      }

      // 6. Subtle tap hint in bottom-right
      drawText(
        textLayoutResult = hintLayout,
        topLeft = Offset(w - hintLayout.size.width - 18.dp.toPx(), h - 36.dp.toPx())
      )
    }
  }
}

private data class CalendarDayCellData(
  val dayNum: Int,
  val date: Date,
  val key: String,
  val isFullMoon: Boolean
)

@Composable
fun PersonaCalendarDialog(
  currentDate: Date,
  afterSchoolStartMinutes: Int,
  calendarSnapshot: CalendarReminderSnapshot,
  onRequestCalendarPermission: () -> Unit,
  onRefreshCalendar: () -> Unit,
  onAddCustomDeadline: (title: String, year: Int, monthZeroBased: Int, day: Int, note: String) -> Unit,
  onRemoveCustomDeadline: (reminderId: String) -> Unit,
  onDismiss: () -> Unit
) {
  val palette = LocalPersonaPalette.current
  val isDarkHour = LocalIsDarkHour.current
  val isP3 = palette.mode == PersonaThemeMode.P3
  val isP5 = palette.mode == PersonaThemeMode.P5

  val displayFont = when {
    isP3 -> CosmeticaFontFamily
    isP5 -> LibreFranklinFontFamily
    else -> AntonFontFamily
  }

  val todayKey = remember(currentDate.time) { LunarClockHelper.dateKeyFor(currentDate) }
  val todayCal = remember(todayKey) {
    Calendar.getInstance().apply { time = currentDate }
  }
  var displayedMonthOffset by remember { mutableIntStateOf(0) }
  var selectedInspectMillis by rememberSaveable { mutableLongStateOf(currentDate.time) }
  val selectedInspectDate = remember(selectedInspectMillis) { Date(selectedInspectMillis) }
  var newTargetTitle by remember { mutableStateOf("") }

  val displayedMonthCal = remember(todayKey, displayedMonthOffset) {
    (todayCal.clone() as Calendar).apply {
      set(Calendar.DAY_OF_MONTH, 1)
      add(Calendar.MONTH, displayedMonthOffset)
    }
  }
  val monthTitle = remember(displayedMonthCal.timeInMillis) {
    SimpleDateFormat("MMMM yyyy", Locale.US).format(displayedMonthCal.time).uppercase()
  }
  val daysInMonth = remember(displayedMonthCal.timeInMillis) {
    displayedMonthCal.getActualMaximum(Calendar.DAY_OF_MONTH)
  }
  val firstDayOffset = remember(displayedMonthCal.timeInMillis) {
    displayedMonthCal.get(Calendar.DAY_OF_WEEK) - Calendar.SUNDAY
  }
  val monthCells = remember(displayedMonthCal.timeInMillis, daysInMonth) {
    (1..daysInMonth).map { dayNum ->
      val cellCal = (displayedMonthCal.clone() as Calendar).apply {
        set(Calendar.DAY_OF_MONTH, dayNum)
        set(Calendar.HOUR_OF_DAY, 12)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
      }
      val cellDate = cellCal.time
      val cellMoon = LunarClockHelper.getMoonPhase(cellDate)
      CalendarDayCellData(
        dayNum = dayNum,
        date = cellDate,
        key = LunarClockHelper.dateKeyFor(cellDate),
        isFullMoon = cellMoon.daysUntilFullMoon == 0
      )
    }
  }

  val (currentPeriod, _, clockStr) = remember(currentDate.time, afterSchoolStartMinutes) {
    LunarClockHelper.currentPeriodAndClock(currentDate, afterSchoolStartMinutes)
  }
  val inspectedMoon = remember(selectedInspectMillis) {
    LunarClockHelper.getMoonPhase(selectedInspectDate)
  }
  val inspectedTitle = remember(selectedInspectMillis) {
    SimpleDateFormat("EEE, MMM d, yyyy", Locale.US).format(selectedInspectDate)
  }
  val selectedKey = remember(selectedInspectMillis) {
    LunarClockHelper.dateKeyFor(selectedInspectDate)
  }
  val afterSchoolLabel = remember(afterSchoolStartMinutes) {
    LunarClockHelper.formatMinutesAsClock(afterSchoolStartMinutes)
  }
  val lunchEndLabel = remember(afterSchoolStartMinutes) {
    LunarClockHelper.formatMinutesAsClock(afterSchoolStartMinutes - 1)
  }

  val p3DialogAccent = if (isP3 && isDarkHour) {
    Color(0xFF56FF7A)
  } else {
    palette.accentMain
  }
  val cardBg = when (palette.mode) {
    PersonaThemeMode.P4 -> Color(0xFFFFFCE0)
    PersonaThemeMode.P5 -> Color(0xFF0A0A0E)
    PersonaThemeMode.P3 -> Color(0xFF04132C)
  }
  val cardText = if (palette.mode == PersonaThemeMode.P4) palette.textMain else Color.White
  val cardMuted = when (palette.mode) {
    PersonaThemeMode.P4 -> palette.textMuted
    PersonaThemeMode.P5 -> Color(0xFFD2AEB3)
    PersonaThemeMode.P3 -> Color(0xFF9AC2EC)
  }

  val scrollState = rememberScrollState()

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false)
  ) {
    BoxWithConstraints(
      modifier = Modifier
        .fillMaxSize()
        .background(Color.Black.copy(alpha = 0.72f))
        .clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = null,
          onClick = onDismiss
        )
        .padding(horizontal = 14.dp, vertical = 20.dp),
      contentAlignment = Alignment.Center
    ) {
      val maxCardHeight = (maxHeight * 0.88f).coerceAtLeast(280.dp)
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .widthIn(max = 520.dp)
          .heightIn(max = maxCardHeight)
          .clip(RoundedCornerShape(6.dp))
          .background(cardBg)
          .border(2.dp, p3DialogAccent, RoundedCornerShape(6.dp))
          .clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null
          ) {}
          .padding(14.dp)
          .testTag("calendar_modal_root")
      ) {
        // Header row
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
          ) {
            P3RMoonPhaseBadge(
              cycleFraction = inspectedMoon.cycleFraction,
              isDarkHour = isDarkHour,
              modifier = Modifier.size(30.dp)
            )
            Column {
              Text(
                text = "CALENDAR & LUNAR SCHEDULE",
                style = TextStyle(
                  fontFamily = displayFont,
                  fontWeight = FontWeight.Black,
                  fontStyle = if (isP3 || isP5) FontStyle.Normal else FontStyle.Italic,
                  fontSize = 18.sp,
                  letterSpacing = 0.6.sp,
                  color = cardText
                )
              )
              Text(
                text = "$inspectedTitle · ${inspectedMoon.name.uppercase()} (${if (inspectedMoon.daysUntilFullMoon == 0) "FULL MOON" else "LIMIT ${inspectedMoon.daysUntilFullMoon}d"})",
                style = MaterialTheme.typography.labelSmall.copy(
                  color = p3DialogAccent,
                  fontWeight = FontWeight.Bold,
                  fontSize = 10.5.sp
                )
              )
            }
          }

          IconButton(
            onClick = onDismiss,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("calendar_close_btn")
          ) {
            Icon(
              imageVector = Icons.Default.Close,
              contentDescription = "Close calendar",
              tint = cardText
            )
          }
        }

        Spacer(modifier = Modifier.height(8.dp))
        HorizontalDivider(color = p3DialogAccent.copy(alpha = 0.35f))
        Spacer(modifier = Modifier.height(8.dp))

        Column(
          modifier = Modifier
            .fillMaxWidth()
            .weight(1f, fill = false)
            .verticalScroll(scrollState)
        ) {
        // Month switcher
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          IconButton(
            onClick = { displayedMonthOffset -= 1 },
            modifier = Modifier.minimumInteractiveComponentSize().testTag("calendar_prev_month")
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
              contentDescription = "Previous month",
              tint = cardText
            )
          }

          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            Text(
              text = monthTitle,
              style = TextStyle(
                fontFamily = displayFont,
                fontWeight = FontWeight.Black,
                fontSize = 17.sp,
                letterSpacing = 0.7.sp,
                color = cardText
              )
            )
            if (displayedMonthOffset != 0 || selectedKey != todayKey) {
              Row(
                modifier = Modifier
                  .clip(RoundedCornerShape(4.dp))
                  .background(p3DialogAccent.copy(alpha = 0.18f))
                  .clickable(role = Role.Button) {
                    displayedMonthOffset = 0
                    selectedInspectMillis = currentDate.time
                  }
                  .padding(horizontal = 6.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
              ) {
                Icon(
                  imageVector = Icons.Default.Today,
                  contentDescription = "Jump to today",
                  tint = p3DialogAccent,
                  modifier = Modifier.size(13.dp)
                )
                Text(
                  text = "TODAY",
                  style = TextStyle(
                    fontFamily = if (isP3) CosmeticaFontFamily else PlusJakartaFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 9.5.sp,
                    color = p3DialogAccent
                  )
                )
              }
            }
          }

          IconButton(
            onClick = { displayedMonthOffset += 1 },
            modifier = Modifier.minimumInteractiveComponentSize().testTag("calendar_next_month")
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
              contentDescription = "Next month",
              tint = cardText
            )
          }
        }

        // Weekday headers
        val weekdayLabels = listOf("SUN", "MON", "TUE", "WED", "THU", "FRI", "SAT")
        Row(
          modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          weekdayLabels.forEachIndexed { idx, label ->
            val labelColor = when (idx) {
              0 -> Color(0xFFFF5A5F)
              6 -> Color(0xFF4AD9FF)
              else -> cardMuted
            }
            Text(
              text = label,
              style = TextStyle(
                fontFamily = if (isP3) CosmeticaFontFamily else PlusJakartaFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 10.sp,
                color = labelColor
              ),
              textAlign = TextAlign.Center,
              modifier = Modifier.weight(1f)
            )
          }
        }

        // Calendar grid (up to 6 rows of 7 cells)
        val totalSlots = firstDayOffset + daysInMonth
        val rowCount = (totalSlots + 6) / 7
        val fullMoonGold = Color(0xFFFFEA38)

        for (rowIdx in 0 until rowCount) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            for (colIdx in 0 until 7) {
              val cellIndex = rowIdx * 7 + colIdx
              val dayNum = cellIndex - firstDayOffset + 1
              val cellData = monthCells.getOrNull(dayNum - 1)
              if (cellData == null) {
                Spacer(modifier = Modifier.weight(1f).height(48.dp))
              } else {
                val isToday = cellData.key == todayKey
                val isSelected = cellData.key == selectedKey
                val isFullMoon = cellData.isFullMoon

                val cellBg = when {
                  isSelected && isFullMoon -> fullMoonGold.copy(alpha = 0.34f)
                  isFullMoon -> fullMoonGold.copy(alpha = if (palette.mode == PersonaThemeMode.P4) 0.38f else 0.20f)
                  isSelected -> p3DialogAccent.copy(alpha = 0.24f)
                  isToday -> p3DialogAccent.copy(alpha = 0.14f)
                  else -> Color.Transparent
                }
                val cellBorderColor = when {
                  isSelected -> p3DialogAccent
                  isFullMoon -> fullMoonGold
                  isToday -> p3DialogAccent.copy(alpha = 0.72f)
                  else -> Color.Transparent
                }
                val cellBorderWidth = when {
                  isSelected -> 2.dp
                  isFullMoon || isToday -> 1.4.dp
                  else -> 0.dp
                }

                Box(
                  modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .padding(2.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(cellBg)
                    .then(
                      if (cellBorderWidth > 0.dp) {
                        Modifier.border(
                          width = cellBorderWidth,
                          color = cellBorderColor,
                          shape = RoundedCornerShape(4.dp)
                        )
                      } else {
                        Modifier
                      }
                    )
                    .clickable(role = Role.Button) {
                      selectedInspectMillis = cellData.date.time
                    }
                    .testTag("calendar_day_${cellData.dayNum}"),
                  contentAlignment = Alignment.Center
                ) {
                  if (isToday) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                      if (size.width <= 1f || size.height <= 1f) return@Canvas
                      drawCircle(
                        color = p3DialogAccent.copy(alpha = 0.38f),
                        radius = (size.minDimension * 0.43f).coerceAtLeast(1f),
                        style = Stroke(width = 1.3.dp.toPx())
                      )
                    }
                  }
                  Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                  ) {
                    Text(
                      text = "${cellData.dayNum}",
                      style = TextStyle(
                        fontFamily = if (isP3) CosmeticaFontFamily else PlusJakartaFontFamily,
                        fontWeight = if (isToday || isSelected || isFullMoon) FontWeight.Black else FontWeight.SemiBold,
                        fontSize = 13.sp,
                        lineHeight = 14.sp,
                        color = when {
                          isFullMoon && palette.mode != PersonaThemeMode.P4 -> Color(0xFFFFF494)
                          isSelected || isToday -> if (palette.mode == PersonaThemeMode.P4) palette.textMain else Color.White
                          colIdx == 0 -> Color(0xFFFF7A7E)
                          colIdx == 6 -> Color(0xFF6FE4FF)
                          else -> cardText
                        }
                      )
                    )
                    if (isFullMoon) {
                      Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                      ) {
                        P3RMoonPhaseBadge(
                          cycleFraction = 0.5f,
                          isDarkHour = isDarkHour,
                          modifier = Modifier.size(11.dp)
                        )
                        Text(
                          text = "FULL",
                          style = TextStyle(
                            fontFamily = if (isP3) CosmeticaFontFamily else PlusJakartaFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 7.5.sp,
                            color = if (palette.mode == PersonaThemeMode.P4) Color(0xFF7A4B00) else fullMoonGold
                          )
                        )
                      }
                    }
                  }
                }
              }
            }
          }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Selected Date Lunar Phase & Full Moon Telemetry Strip
        val isInspectedFullMoon = inspectedMoon.daysUntilFullMoon == 0
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(4.dp))
            .background(
              if (isInspectedFullMoon) fullMoonGold.copy(alpha = 0.16f) else p3DialogAccent.copy(alpha = 0.10f)
            )
            .border(
              1.2.dp,
              if (isInspectedFullMoon) fullMoonGold else p3DialogAccent.copy(alpha = 0.4f),
              RoundedCornerShape(4.dp)
            )
            .padding(horizontal = 10.dp, vertical = 7.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
          ) {
            P3RMoonPhaseBadge(
              cycleFraction = inspectedMoon.cycleFraction,
              isDarkHour = isDarkHour,
              modifier = Modifier.size(22.dp)
            )
            Column {
              Text(
                text = inspectedTitle.uppercase(),
                style = TextStyle(
                  fontFamily = if (isP3) CosmeticaFontFamily else PlusJakartaFontFamily,
                  fontWeight = FontWeight.ExtraBold,
                  fontSize = 11.5.sp,
                  color = cardText
                )
              )
              Text(
                text = if (isInspectedFullMoon) "FULL MOON OPERATION WINDOW" else "${inspectedMoon.name} · Next Full Moon in ${inspectedMoon.daysUntilFullMoon}d",
                style = TextStyle(
                  fontFamily = if (isP3) CosmeticaFontFamily else PlusJakartaFontFamily,
                  fontWeight = FontWeight.Bold,
                  fontSize = 10.sp,
                  color = if (isInspectedFullMoon && palette.mode != PersonaThemeMode.P4) fullMoonGold else cardMuted
                )
              )
            }
          }

          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(3.dp))
              .background(if (isInspectedFullMoon) fullMoonGold else p3DialogAccent.copy(alpha = 0.20f))
              .padding(horizontal = 7.dp, vertical = 3.dp)
          ) {
            Text(
              text = if (isInspectedFullMoon) "FULL MOON" else "LIMIT ${inspectedMoon.daysUntilFullMoon}d",
              style = TextStyle(
                fontFamily = displayFont,
                fontWeight = FontWeight.Black,
                fontSize = 11.sp,
                color = if (isInspectedFullMoon) Color.Black else p3DialogAccent
              )
            )
          }
        }

        Spacer(modifier = Modifier.height(10.dp))
        HorizontalDivider(color = p3DialogAccent.copy(alpha = 0.28f))
        Spacer(modifier = Modifier.height(8.dp))

        // Upcoming Countdowns ("Days Until") & Device Calendar Sync
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
          ) {
            Icon(
              imageVector = Icons.Default.Event,
              contentDescription = null,
              tint = p3DialogAccent,
              modifier = Modifier.size(16.dp)
            )
            Text(
              text = "UPCOMING COUNTDOWNS",
              style = TextStyle(
                fontFamily = displayFont,
                fontWeight = FontWeight.Black,
                fontSize = 14.sp,
                letterSpacing = 0.6.sp,
                color = p3DialogAccent
              )
            )
          }

          Row(
            modifier = Modifier
              .clip(RoundedCornerShape(4.dp))
              .background(p3DialogAccent.copy(alpha = 0.18f))
              .border(1.dp, p3DialogAccent.copy(alpha = 0.7f), RoundedCornerShape(4.dp))
              .clickable(role = Role.Button) {
                if (calendarSnapshot.hasCalendarPermission) {
                  onRefreshCalendar()
                } else {
                  onRequestCalendarPermission()
                }
              }
              .minimumInteractiveComponentSize()
              .padding(horizontal = 8.dp, vertical = 4.dp)
              .testTag("calendar_sync_btn"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
          ) {
            Icon(
              imageVector = Icons.Default.Refresh,
              contentDescription = null,
              tint = p3DialogAccent,
              modifier = Modifier.size(13.dp)
            )
            Text(
              text = if (calendarSnapshot.hasCalendarPermission) "REFRESH" else "SYNC DEVICE",
              style = TextStyle(
                fontFamily = PlusJakartaFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 10.sp,
                color = p3DialogAccent
              )
            )
          }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Pin custom countdown target on the selected date
        val selCal = remember(selectedInspectDate) {
          Calendar.getInstance().apply { time = selectedInspectDate }
        }
        val selectedShort = remember(selectedInspectDate) {
          SimpleDateFormat("MMM d", Locale.US).format(selectedInspectDate)
        }
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          OutlinedTextField(
            value = newTargetTitle,
            onValueChange = { newTargetTitle = it },
            placeholder = {
              Text(
                text = "Pin target on $selectedShort (e.g. Finals)",
                fontSize = 11.sp,
                color = cardMuted
              )
            },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
              focusedTextColor = cardText,
              unfocusedTextColor = cardText,
              focusedBorderColor = p3DialogAccent,
              unfocusedBorderColor = p3DialogAccent.copy(alpha = 0.45f),
              cursorColor = p3DialogAccent
            ),
            textStyle = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
            modifier = Modifier.weight(1f)
          )
          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(4.dp))
              .background(p3DialogAccent)
              .clickable(role = Role.Button) {
                val trimmed = newTargetTitle.trim()
                if (trimmed.isNotEmpty()) {
                  onAddCustomDeadline(
                    trimmed,
                    selCal.get(Calendar.YEAR),
                    selCal.get(Calendar.MONTH),
                    selCal.get(Calendar.DAY_OF_MONTH),
                    ""
                  )
                  newTargetTitle = ""
                }
              }
              .minimumInteractiveComponentSize()
              .padding(horizontal = 10.dp, vertical = 10.dp)
              .testTag("calendar_pin_target_btn"),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = Icons.Default.Add,
              contentDescription = "Pin countdown target",
              tint = palette.onAccent,
              modifier = Modifier.size(18.dp)
            )
          }
        }

        Spacer(modifier = Modifier.height(6.dp))

        calendarSnapshot.allReminders.take(5).forEach { rem ->
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(vertical = 2.dp)
              .clip(RoundedCornerShape(4.dp))
              .background(p3DialogAccent.copy(alpha = 0.08f))
              .padding(horizontal = 8.dp, vertical = 5.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "Days until ${rem.title}",
                style = TextStyle(
                  fontFamily = PlusJakartaFontFamily,
                  fontWeight = FontWeight.ExtraBold,
                  fontSize = 12.sp,
                  color = cardText
                ),
                maxLines = 1
              )
              Text(
                text = rem.subtitle,
                style = TextStyle(
                  fontFamily = PlusJakartaFontFamily,
                  fontWeight = FontWeight.Medium,
                  fontSize = 10.sp,
                  color = cardMuted
                ),
                maxLines = 1
              )
            }
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
              Box(
                modifier = Modifier
                  .clip(RoundedCornerShape(3.dp))
                  .background(p3DialogAccent)
                  .padding(horizontal = 7.dp, vertical = 2.dp)
              ) {
                Text(
                  text = if (rem.daysUntil == 0) "TODAY" else "${rem.daysUntil}d",
                  style = TextStyle(
                    fontFamily = displayFont,
                    fontWeight = FontWeight.Black,
                    fontSize = 12.sp,
                    color = palette.onAccent
                  )
                )
              }
              if (rem.source == CalendarEventSource.CUSTOM_REMINDER) {
                IconButton(
                  onClick = { onRemoveCustomDeadline(rem.id) },
                  modifier = Modifier.size(32.dp)
                ) {
                  Icon(
                    imageVector = Icons.Default.DeleteOutline,
                    contentDescription = "Remove target",
                    tint = cardMuted,
                    modifier = Modifier.size(16.dp)
                  )
                }
              }
            }
          }
        }

        Spacer(modifier = Modifier.height(10.dp))
        HorizontalDivider(color = p3DialogAccent.copy(alpha = 0.28f))
        Spacer(modifier = Modifier.height(8.dp))

        // Daily Schedule (all 7 periods)
        val activePeriodTitle = currentPeriod.titleFor(palette.mode).uppercase()
        Text(
          text = "DAILY TIME PERIODS · NOW $clockStr ($activePeriodTitle)",
          style = TextStyle(
            fontFamily = displayFont,
            fontWeight = FontWeight.Black,
            fontSize = 13.sp,
            letterSpacing = 0.6.sp,
            color = p3DialogAccent
          )
        )
        Spacer(modifier = Modifier.height(6.dp))

        val scheduleRows = listOf(
          DayPeriod.DARK_HOUR to "12:00 AM – 12:59 AM",
          DayPeriod.EARLY_MORNING to "1:00 AM – 8:59 AM",
          DayPeriod.MORNING to "9:00 AM – 11:59 AM",
          DayPeriod.LUNCH_TIME to "12:00 PM – $lunchEndLabel",
          DayPeriod.AFTER_SCHOOL to "$afterSchoolLabel – 4:59 PM",
          DayPeriod.EVENING to "5:00 PM – 8:59 PM",
          DayPeriod.LATE_NIGHT to "9:00 PM – 11:59 PM"
        )

        scheduleRows.forEach { (periodItem, rangeText) ->
          val active = periodItem == currentPeriod
          val isP3DarkHourRow = palette.mode == PersonaThemeMode.P3 && periodItem == DayPeriod.DARK_HOUR
          val rowTint = when {
            active && isP3DarkHourRow -> Color(0xFF56FF7A)
            active -> p3DialogAccent
            else -> cardMuted
          }
          val tagNote = periodItem.scheduleNoteFor(palette.mode, "Custom Start")
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(3.dp))
              .background(if (active) rowTint.copy(alpha = 0.16f) else Color.Transparent)
              .padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
              if (periodItem == DayPeriod.DARK_HOUR) {
                Icon(
                  imageVector = Icons.Default.NightsStay,
                  contentDescription = null,
                  tint = if (active && isP3DarkHourRow) Color(0xFF56FF7A) else rowTint,
                  modifier = Modifier.size(13.dp)
                )
              }
              Text(
                text = periodItem.titleFor(palette.mode),
                style = TextStyle(
                  fontFamily = PlusJakartaFontFamily,
                  fontWeight = if (active) FontWeight.ExtraBold else FontWeight.SemiBold,
                  fontSize = 12.sp,
                  color = cardText
                )
              )
            }
            Text(
              text = if (active) "$rangeText · ACTIVE" else "$rangeText ($tagNote)",
              style = TextStyle(
                fontFamily = PlusJakartaFontFamily,
                fontWeight = if (active) FontWeight.ExtraBold else FontWeight.Normal,
                fontSize = 10.5.sp,
                color = rowTint
              )
            )
          }
        }
        }
      }
    }
  }
}
