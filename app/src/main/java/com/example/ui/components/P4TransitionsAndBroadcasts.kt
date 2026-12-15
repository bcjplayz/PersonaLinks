package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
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
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.DayPeriod
import com.example.model.LunarClockHelper
import com.example.model.MidnightTvBlurb
import com.example.model.P4WeatherCondition
import com.example.model.PersonaThemeMode
import com.example.ui.theme.AntonFontFamily
import com.example.ui.theme.P4Ink
import com.example.ui.theme.P4RainbowColors
import com.example.ui.theme.PlusJakartaFontFamily
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun P4DayTransitionContent(
  date: Date,
  weather: P4WeatherCondition,
  onDismiss: () -> Unit
) {
  BackHandler(enabled = true) { onDismiss() }

  val targetDateKey = remember(date.time) { LunarClockHelper.dateKeyFor(date) }
  val timeline = remember(targetDateKey) { Animatable(0f) }
  LaunchedEffect(targetDateKey) {
    timeline.snapTo(0f)
    timeline.animateTo(
      targetValue = 1f,
      animationSpec = tween(durationMillis = 3200, easing = LinearEasing)
    )
  }

  val infinite = rememberInfiniteTransition(label = "p4_day_flower")
  val flowerSpin by infinite.animateFloat(
    initialValue = 0f,
    targetValue = 360f,
    animationSpec = infiniteRepeatable(
      animation = tween(16000, easing = LinearEasing),
      repeatMode = RepeatMode.Restart
    ),
    label = "p4_day_flower_spin"
  )

  val p = timeline.value
  val slideEase = remember { CubicBezierEasing(0.18f, 1f, 0.3f, 1f) }
  val slideProg = slideEase.transform(((p - 0.14f) / 0.42f).coerceIn(0f, 1f))
  val ribbonProg = slideEase.transform(((p - 0.04f) / 0.32f).coerceIn(0f, 1f))
  val globalAlpha = when {
    p < 0.07f -> p / 0.07f
    p > 0.88f -> ((1f - p) / 0.12f).coerceIn(0f, 1f)
    else -> 1f
  }

  val todayInfo = remember(targetDateKey) {
    val cal = Calendar.getInstance().apply { time = date }
    val monthText = SimpleDateFormat("MMMM", Locale.US).format(cal.time).uppercase()
    val dayNumText = cal.get(Calendar.DAY_OF_MONTH).toString()
    val weekdayText = SimpleDateFormat("EEEE", Locale.US).format(cal.time).uppercase()
    val yestCal = (cal.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, -1) }
    val yestNum = yestCal.get(Calendar.DAY_OF_MONTH).toString()
    val yestWeek = SimpleDateFormat("EEE", Locale.US).format(yestCal.time).uppercase()
    Triple(monthText, dayNumText, weekdayText) to (yestNum to yestWeek)
  }
  val (monthLabel, todayNum, todayWeek) = todayInfo.first
  val (yestNum, yestWeek) = todayInfo.second
  val resolvedWeather = remember(weather, date) {
    P4WeatherCondition.resolveFor(weather, DayPeriod.MORNING, date)
  }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .alpha(globalAlpha)
      .clickable(
        interactionSource = remember { MutableInteractionSource() },
        indication = null
      ) {
        if (p > 0.22f) onDismiss()
      }
      .systemBarsPadding()
      .testTag("p4_day_transition_overlay"),
    contentAlignment = Alignment.Center
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val w = size.width
      val h = size.height
      if (w <= 1f || h <= 1f) return@Canvas

      drawRect(
        brush = Brush.verticalGradient(
          colors = listOf(Color(0xFFFFF438), Color(0xFFFFDE00), Color(0xFFF6A800))
        )
      )

      // Sweeping P4 Rainbow TV Ribbon across the center
      val bandH = 44.dp.toPx()
      val eachH = bandH / P4RainbowColors.size.toFloat()
      val bandY = h * 0.48f - bandH * 0.5f
      P4RainbowColors.forEachIndexed { idx, col ->
        drawRect(
          color = col.copy(alpha = 0.92f),
          topLeft = Offset(0f, bandY + idx * eachH),
          size = Size(w * ribbonProg, eachH + 0.5f)
        )
      }

      drawP4FlowerIcon(
        center = Offset(w - 52.dp.toPx(), h * 0.16f),
        petalRadius = 40.dp.toPx(),
        rotationDeg = flowerSpin,
        alpha = 0.85f
      )
      drawP4FlowerIcon(
        center = Offset(48.dp.toPx(), h * 0.84f),
        petalRadius = 32.dp.toPx(),
        rotationDeg = -flowerSpin * 0.8f,
        alpha = 0.65f
      )
    }

    // Yesterday card sliding out left
    Column(
      modifier = Modifier
        .graphicsLayer {
          translationX = -slideProg * 340f - 40f
          alpha = (1f - slideProg * 1.35f).coerceIn(0f, 0.72f)
          rotationZ = -4f * slideProg
        }
        .clip(RoundedCornerShape(10.dp))
        .background(Color(0xFFFFF8DF))
        .border(2.dp, P4Ink.copy(alpha = 0.65f), RoundedCornerShape(10.dp))
        .padding(horizontal = 24.dp, vertical = 18.dp),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      Text(
        text = yestWeek,
        style = TextStyle(
          fontFamily = AntonFontFamily,
          fontSize = 15.sp,
          color = P4Ink.copy(alpha = 0.65f)
        )
      )
      Text(
        text = yestNum,
        style = TextStyle(
          fontFamily = AntonFontFamily,
          fontSize = 54.sp,
          color = P4Ink.copy(alpha = 0.65f)
        )
      )
    }

    // Today's Calendar Forecast Card sliding into center
    Box(
      modifier = Modifier.graphicsLayer {
        translationX = (1f - slideProg) * 320f
        alpha = slideProg.coerceIn(0f, 1f)
        scaleX = 0.92f + 0.08f * slideProg
        scaleY = 0.92f + 0.08f * slideProg
      }
    ) {
      Box(
        modifier = Modifier
          .matchParentSize()
          .offset(x = 6.dp, y = 6.dp)
          .clip(RoundedCornerShape(12.dp))
          .background(P4Ink)
      )
      Column(
        modifier = Modifier
          .widthIn(min = 240.dp, max = 300.dp)
          .clip(RoundedCornerShape(12.dp))
          .background(Color(0xFFFFFBF0))
          .border(3.dp, P4Ink, RoundedCornerShape(12.dp)),
        horizontalAlignment = Alignment.CenterHorizontally
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .height(8.dp)
        ) {
          P4RainbowColors.forEach { col ->
            Box(
              modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .background(col)
            )
          }
        }
        Column(
          modifier = Modifier.padding(horizontal = 24.dp, vertical = 18.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          Text(
            text = monthLabel,
            style = TextStyle(
              fontFamily = AntonFontFamily,
              fontSize = 18.sp,
              letterSpacing = 1.6.sp,
              color = Color(0xFFD96500)
            )
          )
          Text(
            text = todayNum,
            style = TextStyle(
              fontFamily = AntonFontFamily,
              fontStyle = FontStyle.Italic,
              fontSize = 72.sp,
              lineHeight = 72.sp,
              color = P4Ink
            )
          )
          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(4.dp))
              .background(P4Ink)
              .padding(horizontal = 14.dp, vertical = 4.dp)
          ) {
            Text(
              text = todayWeek,
              style = TextStyle(
                fontFamily = AntonFontFamily,
                fontSize = 14.sp,
                letterSpacing = 1.2.sp,
                color = Color(0xFFFFEA38)
              )
            )
          }

          Spacer(modifier = Modifier.height(6.dp))

          Row(
            modifier = Modifier
              .clip(RoundedCornerShape(8.dp))
              .background(Color(0xFFFFF3C4))
              .border(1.5.dp, P4Ink, RoundedCornerShape(8.dp))
              .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            P4WeatherGlyph(weather = resolvedWeather, modifier = Modifier.size(24.dp))
            Text(
              text = resolvedWeather.forecastHeadline,
              style = TextStyle(
                fontFamily = PlusJakartaFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 11.5.sp,
                letterSpacing = 0.4.sp,
                color = P4Ink
              )
            )
          }
        }
      }
    }
  }
}

@Composable
fun MidnightChannelTransitionOverlay(
  visible: Boolean,
  onDismiss: () -> Unit
) {
  if (!visible) return

  BackHandler(enabled = true) { onDismiss() }

  val timeline = remember { Animatable(0f) }
  LaunchedEffect(visible) {
    timeline.snapTo(0f)
    timeline.animateTo(
      targetValue = 1f,
      animationSpec = tween(durationMillis = 3100, easing = LinearEasing)
    )
  }

  val p = timeline.value
  val globalAlpha = when {
    p < 0.08f -> p / 0.08f
    p > 0.88f -> ((1f - p) / 0.12f).coerceIn(0f, 1f)
    else -> 1f
  }
  val revealProgress = ((p - 0.18f) / 0.34f).coerceIn(0f, 1f)
  val flashAlpha = if (p in 0.24f..0.38f) {
    (1f - ((p - 0.24f) / 0.14f)).coerceIn(0f, 1f) * 0.48f
  } else 0f

  Box(
    modifier = Modifier
      .fillMaxSize()
      .alpha(globalAlpha)
      .clickable(
        interactionSource = remember { MutableInteractionSource() },
        indication = null
      ) {
        if (p > 0.22f) onDismiss()
      }
      .testTag("midnight_channel_overlay"),
    contentAlignment = Alignment.Center
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val w = size.width
      val h = size.height
      if (w <= 1f || h <= 1f) return@Canvas

      // Moody TV dark slate & yellow Midnight Fog bloom
      drawRect(color = Color(0xFF09090B).copy(alpha = 0.94f))
      drawRect(
        brush = Brush.radialGradient(
          colors = listOf(
            Color(0xFFFFE600).copy(alpha = 0.36f * revealProgress),
            Color(0xFF705800).copy(alpha = 0.22f * revealProgress),
            Color.Transparent
          ),
          center = Offset(w * 0.5f, h * 0.48f),
          radius = (size.maxDimension * 0.65f).coerceAtLeast(1f)
        )
      )

      // Subtle CRT rainbow flash bar + horizontal scanlines
      val barH = 18.dp.toPx()
      val eachH = barH / P4RainbowColors.size.toFloat()
      val barAlpha = (0.85f * (1f - (p - 0.4f).coerceAtLeast(0f))).coerceIn(0.18f, 0.85f)
      P4RainbowColors.forEachIndexed { idx, col ->
        drawRect(
          color = col.copy(alpha = barAlpha),
          topLeft = Offset(0f, h * 0.18f + idx * eachH),
          size = Size(w * revealProgress, eachH + 0.5f)
        )
      }

      var scanY = 0f
      val step = 7.dp.toPx()
      while (scanY < h) {
        drawLine(
          color = Color(0xFFFFE600).copy(alpha = 0.08f),
          start = Offset(0f, scanY),
          end = Offset(w, scanY),
          strokeWidth = 1.dp.toPx()
        )
        scanY += step
      }

      // Centered glowing CRT television frame
      val frameW = (w * 0.78f).coerceAtMost(330.dp.toPx())
      val frameH = 190.dp.toPx() * (0.2f + 0.8f * revealProgress)
      val left = (w - frameW) * 0.5f
      val top = (h - frameH) * 0.48f
      drawRoundRect(
        color = Color(0xFF161519),
        topLeft = Offset(left, top),
        size = Size(frameW, frameH),
        cornerRadius = CornerRadius(18.dp.toPx(), 18.dp.toPx())
      )
      drawRoundRect(
        color = Color(0xFFFFE600).copy(alpha = 0.90f),
        topLeft = Offset(left, top),
        size = Size(frameW, frameH),
        cornerRadius = CornerRadius(18.dp.toPx(), 18.dp.toPx()),
        style = Stroke(width = 3.dp.toPx())
      )

      if (flashAlpha > 0f) {
        drawRect(color = Color(0xFFFFF59D).copy(alpha = flashAlpha))
      }
    }

    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(6.dp),
      modifier = Modifier
        .alpha(revealProgress)
        .scale(0.9f + 0.1f * revealProgress)
        .padding(28.dp)
    ) {
      Text(
        text = "00:00  //  ON AIR",
        style = TextStyle(
          fontFamily = PlusJakartaFontFamily,
          fontWeight = FontWeight.ExtraBold,
          fontSize = 12.sp,
          letterSpacing = 2.2.sp,
          color = Color(0xFFFF9900)
        )
      )
      Text(
        text = "MIDNIGHT CHANNEL",
        style = TextStyle(
          fontFamily = AntonFontFamily,
          fontStyle = FontStyle.Italic,
          fontSize = 32.sp,
          letterSpacing = 1.4.sp,
          color = Color(0xFFFFEA38),
          shadow = Shadow(color = Color.Black, offset = Offset(4f, 4f), blurRadius = 4f)
        ),
        textAlign = TextAlign.Center
      )
      Text(
        text = "A faint glow flickers across the dark screen...",
        style = TextStyle(
          fontFamily = PlusJakartaFontFamily,
          fontWeight = FontWeight.SemiBold,
          fontSize = 12.sp,
          color = Color(0xFFE7DFB5)
        ),
        textAlign = TextAlign.Center
      )
    }
  }
}

@Composable
fun P4TimeTransitionContent(
  period: DayPeriod,
  progress: Float,
  weather: P4WeatherCondition = P4WeatherCondition.SUNNY
) {
  val (_, dateStr, _) = remember(period) { LunarClockHelper.currentPeriodAndClock() }
  val resolvedWeather = remember(weather, period) {
    P4WeatherCondition.resolveFor(weather, period)
  }

  Box(
    modifier = Modifier.fillMaxSize(),
    contentAlignment = Alignment.Center
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val w = size.width
      val h = size.height
      if (w <= 1f || h <= 1f) return@Canvas

      val wipeW = w * progress.coerceIn(0f, 1f)
      drawRect(
        color = Color(0xFF161519).copy(alpha = 0.90f * progress),
        size = Size(w, h)
      )

      val bandH = 38.dp.toPx()
      val eachH = bandH / P4RainbowColors.size.toFloat()
      val topY = h * 0.5f - bandH * 0.5f
      P4RainbowColors.forEachIndexed { idx, col ->
        drawRect(
          color = col,
          topLeft = Offset(0f, topY + idx * eachH),
          size = Size(wipeW, eachH + 0.5f)
        )
      }
    }

    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      modifier = Modifier
        .alpha(progress)
        .scale(0.88f + 0.12f * progress)
        .clip(RoundedCornerShape(10.dp))
        .background(Color(0xFFFFFBF0))
        .border(3.dp, P4Ink, RoundedCornerShape(10.dp))
        .padding(horizontal = 24.dp, vertical = 16.dp)
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        P4WeatherGlyph(weather = resolvedWeather, modifier = Modifier.size(26.dp))
        Text(
          text = "INABA TIME // $dateStr",
          style = TextStyle(
            fontFamily = PlusJakartaFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 11.5.sp,
            letterSpacing = 1.sp,
            color = Color(0xFFC25E00)
          )
        )
      }
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = period.titleFor(PersonaThemeMode.P4).uppercase(),
        style = TextStyle(
          fontFamily = AntonFontFamily,
          fontStyle = FontStyle.Italic,
          fontSize = 36.sp,
          color = P4Ink
        ),
        textAlign = TextAlign.Center
      )
    }
  }
}

@Composable
fun MidnightTvBroadcastDialog(
  blurb: MidnightTvBlurb,
  onZapChannel: () -> Unit,
  onDismiss: () -> Unit
) {
  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false)
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth(0.9f)
        .widthIn(max = 420.dp)
        .clip(RoundedCornerShape(10.dp))
        .background(Color(0xFF161519))
        .border(2.5.dp, Color(0xFFFFE600), RoundedCornerShape(10.dp))
        .verticalScroll(rememberScrollState())
        .testTag("midnight_tv_dialog")
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .height(6.dp)
      ) {
        P4RainbowColors.forEach { col ->
          Box(
            modifier = Modifier
              .weight(1f)
              .fillMaxHeight()
              .background(col)
          )
        }
      }

      Column(
        modifier = Modifier.padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            Icon(
              imageVector = Icons.Default.Tv,
              contentDescription = null,
              tint = Color(0xFFFFE600),
              modifier = Modifier.size(22.dp)
            )
            Text(
              text = blurb.channelTag,
              style = TextStyle(
                fontFamily = AntonFontFamily,
                fontSize = 16.sp,
                letterSpacing = 0.8.sp,
                color = Color(0xFFFFE600)
              )
            )
          }
          IconButton(onClick = onDismiss) {
            Icon(
              imageVector = Icons.Default.Close,
              contentDescription = "Close Midnight TV",
              tint = Color(0xFFFFF4C2)
            )
          }
        }

        Column(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFF232016))
            .border(1.5.dp, Color(0xFFFF9900), RoundedCornerShape(8.dp))
            .padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          Text(
            text = blurb.showTitle,
            style = TextStyle(
              fontFamily = AntonFontFamily,
              fontStyle = FontStyle.Italic,
              fontSize = 21.sp,
              color = Color(0xFFFFEA38)
            )
          )
          Text(
            text = blurb.forecastLine,
            style = MaterialTheme.typography.bodyMedium.copy(
              color = Color(0xFFFFFBF0),
              fontWeight = FontWeight.SemiBold,
              lineHeight = 20.sp
            )
          )
          Text(
            text = blurb.moodNote,
            style = MaterialTheme.typography.bodySmall.copy(
              color = Color(0xFFFFB74D),
              fontWeight = FontWeight.Bold
            )
          )
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)
        ) {
          DialogButton(
            text = "POWER OFF",
            onClick = onDismiss,
            backgroundColor = Color.Transparent,
            textColor = Color(0xFFFFF4C2),
            borderColor = Color(0xFFFFE600),
            testTag = "btn_midnight_tv_close"
          )
          DialogButton(
            text = "ZAP CHANNEL",
            onClick = onZapChannel,
            backgroundColor = Color(0xFFFFE600),
            textColor = P4Ink,
            borderColor = Color(0xFFFFE600),
            testTag = "btn_midnight_tv_zap"
          )
        }
      }
    }
  }
}
