package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.PersonaThemeMode
import com.example.model.SocialStat
import com.example.model.SocialStatsCatalog
import com.example.model.StatPulseEffect
import com.example.ui.theme.AntonFontFamily
import com.example.ui.theme.ArsenalFontFamily
import com.example.ui.theme.LibreFranklinFontFamily
import com.example.ui.theme.P3Accent
import com.example.ui.theme.P4Ink
import com.example.ui.theme.P5Accent
import com.example.ui.theme.P5Gold
import com.example.ui.theme.PlayfairFontFamily
import com.example.ui.theme.PlusJakartaFontFamily
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun SocialStatsThemeBackdrop(
  themeMode: PersonaThemeMode,
  modifier: Modifier = Modifier,
  content: @Composable BoxScope.() -> Unit
) {
  Box(modifier = modifier.fillMaxSize()) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val w = size.width
      val h = size.height
      if (w <= 1f || h <= 1f) return@Canvas

      when (themeMode) {
        PersonaThemeMode.P3 -> {
          // Dark charcoal/slate field matching P3R Social Stats screen
          drawRect(
            brush = Brush.linearGradient(
              colors = listOf(Color(0xFF232834), Color(0xFF1A1E28), Color(0xFF141822)),
              start = Offset(0f, 0f),
              end = Offset(w, h)
            )
          )

          // Upper-left diagonal light metallic / blue P3R menu slash
          val upperLightTri = Path().apply {
            moveTo(0f, 0f)
            lineTo(w * 0.96f, 0f)
            lineTo(0f, h * 0.30f)
            close()
          }
          drawPath(upperLightTri, color = Color(0xFFD6DCE6))

          // Deep cobalt diagonal strip slicing across the upper corner
          val upperCobaltBar = Path().apply {
            moveTo(0f, h * 0.06f)
            lineTo(w * 0.80f, 0f)
            lineTo(w * 0.87f, 0f)
            lineTo(0f, h * 0.145f)
            close()
          }
          drawPath(upperCobaltBar, color = Color(0xFF060E24))

          // Thin cyan electric rim under the light diagonal cut
          val cyanAccentEdge = Path().apply {
            moveTo(0f, h * 0.292f)
            lineTo(w * 0.93f, 0f)
            lineTo(w * 0.965f, 0f)
            lineTo(0f, h * 0.305f)
            close()
          }
          drawPath(cyanAccentEdge, color = Color(0xFF009CE6).copy(alpha = 0.85f))

          // Subtle orange/gold diagonal arrow shard on the upper-left like the P3R screenshot
          val shard = Path().apply {
            moveTo(w * 0.09f, h * 0.22f)
            lineTo(w * 0.19f, h * 0.155f)
            lineTo(w * 0.145f, h * 0.205f)
            close()
          }
          drawPath(shard, color = Color(0xFFD98718).copy(alpha = 0.85f))
        }

        PersonaThemeMode.P4 -> {
          // Bright Inaba Sun Yellow backdrop
          drawRect(
            brush = Brush.verticalGradient(
              colors = listOf(Color(0xFFFFEA00), Color(0xFFFFE200))
            )
          )

          // Faint TV-screen square grid pattern on right half
          val cell = 24.dp.toPx()
          val gap = 4.dp.toPx()
          val startX = w * 0.56f
          var x = startX
          var col = 0
          while (x < w + cell) {
            var y = 0f
            while (y < h * 0.72f) {
              val alpha = (0.18f - (col * 0.015f)).coerceAtLeast(0.05f)
              drawRoundRect(
                color = Color(0xFFF3BA00).copy(alpha = alpha),
                topLeft = Offset(x, y),
                size = Size(cell - gap, cell - gap),
                cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
              )
              y += cell
            }
            x += cell
            col++
          }

          // Vertical P4 TV-test-bar stripes on the left edge
          val stripes = listOf(
            0.00f to 0.022f to Color(0xFF1565C0),
            0.022f to 0.036f to Color(0xFFFFFFFF),
            0.036f to 0.058f to Color(0xFFD81B60),
            0.058f to 0.072f to Color(0xFF2E7D32),
            0.072f to 0.112f to Color(0xFFFF8F00)
          )
          stripes.forEach { (range, color) ->
            val x0 = w * range.first
            val x1 = w * range.second
            val path = Path().apply {
              moveTo(x0, 0f)
              lineTo(x1, 0f)
              lineTo(x1 * 1.12f, h)
              lineTo(x0, h)
              close()
            }
            drawPath(path, color = color)
          }
          // Crisp dark hairline border right of test stripes
          drawLine(
            color = Color(0xFF3E2723).copy(alpha = 0.65f),
            start = Offset(w * 0.112f, 0f),
            end = Offset(w * 0.125f, h),
            strokeWidth = 1.5.dp.toPx()
          )
        }

        PersonaThemeMode.P5 -> {
          // Crimson outer corners + bold angled jet-black central field
          drawRect(color = Color(0xFFC80010))

          val redShade = Path().apply {
            moveTo(0f, 0f)
            lineTo(w * 0.42f, 0f)
            lineTo(0f, h * 0.35f)
            close()
          }
          drawPath(redShade, color = Color(0xFF8A0009))

          val blackField = Path().apply {
            moveTo(w * 0.16f, 0f)
            lineTo(w, 0f)
            lineTo(w * 0.90f, h)
            lineTo(0f, h)
            lineTo(0f, h * 0.38f)
            close()
          }
          drawPath(blackField, color = Color(0xFF060608))

          // Sharp white & red diagonal speed edge
          drawLine(
            color = Color.White.copy(alpha = 0.22f),
            start = Offset(w * 0.16f, 0f),
            end = Offset(0f, h * 0.38f),
            strokeWidth = 2.dp.toPx()
          )
        }
      }
    }
    content()
  }
}

@Composable
fun SocialStatsHeaderBanner(
  themeMode: PersonaThemeMode,
  modifier: Modifier = Modifier
) {
  when (themeMode) {
    PersonaThemeMode.P3 -> {
      Row(
        modifier = modifier
          .fillMaxWidth()
          .padding(top = 2.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Box(
          modifier = Modifier
            .graphicsLayer { rotationZ = -6f }
            .padding(start = 6.dp)
        ) {
          Text(
            text = "SOCIAL STATS",
            style = TextStyle(
              fontFamily = AntonFontFamily,
              fontStyle = FontStyle.Italic,
              fontSize = 31.sp,
              letterSpacing = 0.8.sp,
              color = Color.White,
              shadow = Shadow(
                color = Color(0xFF040B24),
                offset = Offset(4f, 4f),
                blurRadius = 3f
              )
            )
          )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = "◆",
          fontSize = 15.sp,
          color = P3Accent,
          modifier = Modifier.padding(top = 4.dp)
        )
      }
    }

    PersonaThemeMode.P4 -> {
      Row(
        modifier = modifier
          .fillMaxWidth()
          .padding(start = 26.dp, end = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = "SOCIAL QUALITIES",
          style = TextStyle(
            fontFamily = PlusJakartaFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 11.sp,
            letterSpacing = 1.sp,
            color = P4Ink.copy(alpha = 0.78f)
          )
        )
        Box {
          // Dark ink outline effect behind crisp white "Status" matching P4 screenshot
          Text(
            text = "Status",
            style = TextStyle(
              fontFamily = PlusJakartaFontFamily,
              fontWeight = FontWeight.Black,
              fontSize = 34.sp,
              color = Color(0xFF1F1B18),
              shadow = Shadow(
                color = Color(0xFF1F1B18),
                offset = Offset(3f, 3f),
                blurRadius = 1f
              )
            )
          )
          Text(
            text = "Status",
            style = TextStyle(
              fontFamily = PlusJakartaFontFamily,
              fontWeight = FontWeight.Black,
              fontSize = 34.sp,
              color = Color.White
            )
          )
        }
      }
    }

    PersonaThemeMode.P5 -> {
      Row(
        modifier = modifier
          .fillMaxWidth()
          .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        Box(
          modifier = Modifier
            .graphicsLayer { rotationZ = -2.5f }
            .background(Color.Black)
            .border(2.dp, Color.White)
            .padding(horizontal = 12.dp, vertical = 3.dp)
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
              text = "SOCIAL ",
              style = TextStyle(
                fontFamily = AntonFontFamily,
                fontSize = 24.sp,
                letterSpacing = 0.8.sp,
                color = Color.White
              )
            )
            Box(
              modifier = Modifier
                .background(P5Accent)
                .padding(horizontal = 5.dp)
            ) {
              Text(
                text = "STATS",
                style = TextStyle(
                  fontFamily = AntonFontFamily,
                  fontSize = 24.sp,
                  letterSpacing = 0.8.sp,
                  color = P5Gold
                )
              )
            }
          }
        }
        Text(
          text = "PARAMETERS",
          style = TextStyle(
            fontFamily = AntonFontFamily,
            fontSize = 13.sp,
            letterSpacing = 1.2.sp,
            color = Color.White.copy(alpha = 0.72f)
          )
        )
      }
    }
  }
}

@Composable
fun SocialStatsChartCard(
  themeMode: PersonaThemeMode,
  statsMap: Map<String, SocialStat>,
  activePulse: StatPulseEffect? = null,
  modifier: Modifier = Modifier
) {
  val textMeasurer = rememberTextMeasurer()
  val density = LocalDensity.current.density

  val pulseAnim = remember { Animatable(1f) }
  LaunchedEffect(activePulse?.token) {
    if (activePulse != null) {
      pulseAnim.snapTo(0f)
      pulseAnim.animateTo(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing)
      )
    }
  }

  val infinite = rememberInfiniteTransition(label = "stats_ambient")
  val ambientGlow by infinite.animateFloat(
    initialValue = 0f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(
      animation = tween(2600, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse
    ),
    label = "ambient_glow"
  )
  val slowSpin by infinite.animateFloat(
    initialValue = 0f,
    targetValue = 360f,
    animationSpec = infiniteRepeatable(
      animation = tween(22000, easing = LinearEasing),
      repeatMode = RepeatMode.Restart
    ),
    label = "slow_spin"
  )

  val chartHeight = when (themeMode) {
    PersonaThemeMode.P3 -> 292.dp
    PersonaThemeMode.P4 -> 304.dp
    PersonaThemeMode.P5 -> 318.dp
  }

  val pulsedStats = activePulse?.statNames ?: emptySet()
  val pulseProgress = pulseAnim.value
  val isPulsing = activePulse != null && pulseProgress < 0.995f

  Box(
    modifier = modifier.fillMaxWidth(),
    contentAlignment = Alignment.Center
  ) {
    Canvas(
      modifier = Modifier
        .fillMaxWidth()
        .height(chartHeight)
    ) {
      val w = size.width
      val h = size.height
      if (w <= 1f || h <= 1f) return@Canvas

      when (themeMode) {
        PersonaThemeMode.P3 -> {
          drawPersona3StatsChart(
            w = w,
            h = h,
            density = density,
            statsMap = statsMap,
            textMeasurer = textMeasurer,
            ambientGlow = ambientGlow,
            pulsedStats = pulsedStats,
            pulseProgress = pulseProgress,
            isPulsing = isPulsing
          )
        }

        PersonaThemeMode.P4 -> {
          drawPersona4StatsChart(
            w = w,
            h = h,
            density = density,
            statsMap = statsMap,
            textMeasurer = textMeasurer,
            ambientGlow = ambientGlow,
            pulsedStats = pulsedStats,
            pulseProgress = pulseProgress,
            isPulsing = isPulsing
          )
        }

        PersonaThemeMode.P5 -> {
          drawPersona5StatsChart(
            w = w,
            h = h,
            density = density,
            statsMap = statsMap,
            textMeasurer = textMeasurer,
            ambientGlow = ambientGlow,
            slowSpin = slowSpin,
            pulsedStats = pulsedStats,
            pulseProgress = pulseProgress,
            isPulsing = isPulsing
          )
        }
      }
    }
  }
}

private data class P3CircleSpec(
  val name: String,
  val rank: Int,
  val stageTitle: String,
  val center: Offset,
  val fillColor: Color,
  val glyphColor: Color,
  val rankBeforeName: Boolean
)

private fun DrawScope.drawPersona3StatsChart(
  w: Float,
  h: Float,
  density: Float,
  statsMap: Map<String, SocialStat>,
  textMeasurer: TextMeasurer,
  ambientGlow: Float,
  pulsedStats: Set<String>,
  pulseProgress: Float,
  isPulsing: Boolean
) {
  val defs = SocialStatsCatalog.p3Stats.associateBy { it.name }
  val courageRank = (statsMap["Courage"]?.rankInt ?: 1).coerceIn(1, 6)
  val charmRank = (statsMap["Charm"]?.rankInt ?: 1).coerceIn(1, 6)
  val academicsRank = (statsMap["Academics"]?.rankInt ?: 1).coerceIn(1, 6)

  val circleR = minOf(w * 0.25f, h * 0.275f)
  val charmCenter = Offset(w * 0.56f, h * 0.305f)
  val courageCenter = Offset(w * 0.315f, h * 0.655f)
  val academicsCenter = Offset(w * 0.695f, h * 0.665f)

  val specs = listOf(
    P3CircleSpec(
      name = "Courage",
      rank = courageRank,
      stageTitle = defs["Courage"]?.titles?.getOrElse(courageRank - 1) { "Timid" } ?: "Timid",
      center = courageCenter,
      fillColor = Color(0xDF1D83F5),
      glyphColor = Color(0xFF00B7FF),
      rankBeforeName = false
    ),
    P3CircleSpec(
      name = "Academics",
      rank = academicsRank,
      stageTitle = defs["Academics"]?.titles?.getOrElse(academicsRank - 1) { "Slacker" } ?: "Slacker",
      center = academicsCenter,
      fillColor = Color(0xE80A41DF),
      glyphColor = Color(0xFF0078FF),
      rankBeforeName = true
    ),
    P3CircleSpec(
      name = "Charm",
      rank = charmRank,
      stageTitle = defs["Charm"]?.titles?.getOrElse(charmRank - 1) { "Plain" } ?: "Plain",
      center = charmCenter,
      fillColor = Color(0xDF46B8FF),
      glyphColor = Color(0xFF47DBFF),
      rankBeforeName = true
    )
  )

  // Outer faint concentric ripple rings around every stat circle (4 rings per circle)
  specs.forEach { spec ->
    for (ringIdx in 1..4) {
      val ringR = circleR * (1.13f + ringIdx * 0.135f)
      drawCircle(
        color = Color(0xFFCFE6FF).copy(alpha = 0.16f - ringIdx * 0.024f),
        radius = ringR,
        center = spec.center,
        style = Stroke(width = 1.2.dp.toPx())
      )
    }
  }

  // Main overlapping blue circles
  specs.forEach { spec ->
    val isStatPulsing = isPulsing && spec.name in pulsedStats
    val flashAlpha = if (isStatPulsing) (1f - pulseProgress) * 0.35f else 0f

    drawCircle(
      color = spec.fillColor,
      radius = circleR,
      center = spec.center
    )
    if (flashAlpha > 0f) {
      drawCircle(
        color = Color.White.copy(alpha = flashAlpha),
        radius = circleR,
        center = spec.center
      )
    }
  }

  // Luminous white/ice triangle at the central intersection of the 3 circles
  val avgProgress = ((courageRank + charmRank + academicsRank) / 18f).coerceIn(0.35f, 1f)
  val pulseTriBoost = if (isPulsing) (1f - pulseProgress) * 0.16f else 0f
  val triCx = w * 0.525f
  val triCy = h * 0.545f
  val triR = circleR * (0.44f + 0.12f * avgProgress + 0.03f * ambientGlow + pulseTriBoost)

  val triPath = Path().apply {
    val p0 = Offset(triCx + triR * 0.16f, triCy - triR * 0.98f)
    val p1 = Offset(triCx - triR * 0.96f, triCy + triR * 0.56f)
    val p2 = Offset(triCx + triR * 0.92f, triCy + triR * 0.72f)
    moveTo(p0.x, p0.y)
    lineTo(p1.x, p1.y)
    lineTo(p2.x, p2.y)
    close()
  }

  // Soft outer triangle glow
  drawPath(
    path = triPath,
    color = Color(0xFF9CE8FF).copy(alpha = 0.35f + 0.15f * ambientGlow + pulseTriBoost),
    style = Stroke(width = 7.dp.toPx(), join = StrokeJoin.Round)
  )
  // Translucent ice-to-white triangle interior
  drawPath(
    path = triPath,
    brush = Brush.radialGradient(
      colors = listOf(
        Color.White.copy(alpha = 0.92f),
        Color(0xFFBEEBFF).copy(alpha = 0.62f),
        Color(0xFF5DC4FF).copy(alpha = 0.36f)
      ),
      center = Offset(triCx, triCy),
      radius = (triR * 1.1f).coerceAtLeast(1f)
    )
  )
  drawPath(
    path = triPath,
    color = Color.White,
    style = Stroke(width = 2.4.dp.toPx(), join = StrokeJoin.Round)
  )

  // White shrinking circle motion graphic around any boosted stat circle!
  if (isPulsing) {
    specs.filter { it.name in pulsedStats }.forEach { spec ->
      val shrinkR = circleR * (1.88f - 1.32f * pulseProgress)
      val ringAlpha = (1f - pulseProgress * 0.85f).coerceIn(0f, 1f)
      drawCircle(
        color = Color.White.copy(alpha = ringAlpha),
        radius = shrinkR,
        center = spec.center,
        style = Stroke(width = (4.2f - 2.4f * pulseProgress).coerceAtLeast(0.5f).dp.toPx())
      )
      drawCircle(
        color = Color(0xFF7BE8FF).copy(alpha = ringAlpha * 0.55f),
        radius = shrinkR * 1.07f,
        center = spec.center,
        style = Stroke(width = 1.6.dp.toPx())
      )
    }
  }

  // Overlaid slanted P3R Rank + StatName + Black Stage Ribbon
  specs.forEach { spec ->
    val ribbonW = circleR * 1.98f
    val ribbonH = 22.dp.toPx()
    val anchor = spec.center

    rotate(degrees = -9.5f, pivot = anchor) {
      val rankStr = "${spec.rank}"
      val rankRes = textMeasurer.measure(
        text = rankStr,
        style = TextStyle(
          fontFamily = AntonFontFamily,
          fontStyle = FontStyle.Italic,
          fontSize = 35.sp,
          color = Color.White,
          shadow = Shadow(color = Color(0x88001A4D), offset = Offset(3f, 3f), blurRadius = 4f)
        ),
        maxLines = 1
      )
      val nameRes = textMeasurer.measure(
        text = spec.name,
        style = TextStyle(
          fontFamily = PlusJakartaFontFamily,
          fontWeight = FontWeight.ExtraBold,
          fontStyle = FontStyle.Italic,
          fontSize = 18.sp,
          color = Color.White,
          shadow = Shadow(color = Color(0xAA001233), offset = Offset(2f, 2f), blurRadius = 3f)
        ),
        maxLines = 1
      )

      val gap = 6.dp.toPx()
      val totalTopW = rankRes.size.width + gap + nameRes.size.width
      val topStartX = anchor.x - totalTopW / 2f
      val baselineY = anchor.y - 4.dp.toPx()

      if (spec.rankBeforeName) {
        drawText(
          rankRes,
          topLeft = Offset(topStartX, baselineY - rankRes.size.height * 0.78f)
        )
        drawText(
          nameRes,
          topLeft = Offset(topStartX + rankRes.size.width + gap, baselineY - nameRes.size.height * 0.92f)
        )
      } else {
        drawText(
          nameRes,
          topLeft = Offset(topStartX, baselineY - nameRes.size.height * 0.92f)
        )
        drawText(
          rankRes,
          topLeft = Offset(topStartX + nameRes.size.width + gap, baselineY - rankRes.size.height * 0.78f)
        )
      }

      // Black slanted ribbon bar directly under Rank + Name
      val ribLeft = anchor.x - ribbonW * 0.48f
      val ribTop = anchor.y + 3.dp.toPx()
      val ribPath = Path().apply {
        moveTo(ribLeft, ribTop)
        lineTo(ribLeft + ribbonW, ribTop)
        lineTo(ribLeft + ribbonW - 6.dp.toPx(), ribTop + ribbonH)
        lineTo(ribLeft - 6.dp.toPx(), ribTop + ribbonH)
        close()
      }
      drawPath(ribPath, color = Color(0xFF04070D))

      // Glowing cyan/blue diamond glyph on left edge of ribbon
      val glyphCx = ribLeft + 10.dp.toPx()
      val glyphCy = ribTop + ribbonH / 2f
      val gR = 7.dp.toPx()
      val diamond = Path().apply {
        moveTo(glyphCx, glyphCy - gR)
        lineTo(glyphCx + gR * 1.1f, glyphCy)
        lineTo(glyphCx, glyphCy + gR)
        lineTo(glyphCx - gR * 1.1f, glyphCy)
        close()
      }
      drawPath(diamond, color = spec.glyphColor)
      drawPath(diamond, color = Color.White.copy(alpha = 0.65f), style = Stroke(width = 1.dp.toPx()))

      // White stage title centered in black ribbon
      val stageRes = textMeasurer.measure(
        text = spec.stageTitle,
        style = TextStyle(
          fontFamily = PlayfairFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = (13f * (density / density)).sp,
          color = Color.White
        ),
        maxLines = 1
      )
      drawText(
        stageRes,
        topLeft = Offset(
          ribLeft + 16.dp.toPx() + (ribbonW - 22.dp.toPx() - stageRes.size.width) / 2f,
          ribTop + (ribbonH - stageRes.size.height) / 2f
        )
      )
    }
  }
}

private fun DrawScope.drawPersona4StatsChart(
  w: Float,
  h: Float,
  density: Float,
  statsMap: Map<String, SocialStat>,
  textMeasurer: TextMeasurer,
  ambientGlow: Float,
  pulsedStats: Set<String>,
  pulseProgress: Float,
  isPulsing: Boolean
) {
  val defs = SocialStatsCatalog.p4Stats
  val cx = w * 0.50f
  val cy = h * 0.535f
  val orbitR = minOf(w, h) * 0.325f
  val sunR = minOf(w, h) * 0.135f
  val radarR = orbitR * 0.66f

  // Outer orange pentagon frame linking the 5 medallions (as in P4G screenshot)
  val outerFrame = Path()
  for (i in 0 until 5) {
    val angle = -PI / 2 + (i * 2.0 * PI / 5)
    val vx = cx + (cos(angle) * orbitR).toFloat()
    val vy = cy + (sin(angle) * orbitR).toFloat()
    if (i == 0) outerFrame.moveTo(vx, vy) else outerFrame.lineTo(vx, vy)
  }
  outerFrame.close()
  drawPath(outerFrame, color = Color(0xFFFF9800), style = Stroke(width = 4.5.dp.toPx(), join = StrokeJoin.Round))

  // Inner black-outlined pentagon + 5 spokes with step dots
  val radarFrame = Path()
  val spokeTips = mutableListOf<Offset>()
  for (i in 0 until 5) {
    val angle = -PI / 2 + (i * 2.0 * PI / 5)
    val rx = cx + (cos(angle) * radarR).toFloat()
    val ry = cy + (sin(angle) * radarR).toFloat()
    spokeTips.add(Offset(rx, ry))
    if (i == 0) radarFrame.moveTo(rx, ry) else radarFrame.lineTo(rx, ry)
  }
  radarFrame.close()

  // User stat progression polygon with warm amber fill + glowing vertex highlights
  val statPoly = Path()
  val statPoints = mutableListOf<Offset>()
  defs.forEachIndexed { i, def ->
    val rank = (statsMap[def.name]?.rankInt ?: 1).coerceIn(1, 5)
    val r = (rank / 5f) * radarR
    val angle = -PI / 2 + (i * 2.0 * PI / 5)
    val px = cx + (cos(angle) * r).toFloat()
    val py = cy + (sin(angle) * r).toFloat()
    statPoints.add(Offset(px, py))
    if (i == 0) statPoly.moveTo(px, py) else statPoly.lineTo(px, py)
  }
  statPoly.close()

  // Subtle warm background inside radar frame
  drawPath(radarFrame, color = Color(0xFFFFCA28).copy(alpha = 0.25f))
  // Filled orange/gold stat polygon
  drawPath(
    path = statPoly,
    brush = Brush.radialGradient(
      colors = listOf(Color(0xFFFF9800), Color(0xFFFFA726), Color(0xFFFF8F00)),
      center = Offset(cx, cy),
      radius = radarR.coerceAtLeast(1f)
    )
  )

  // Glowing white-yellow aura burst at each vertex (signature P4 CRT glow!)
  val vertexAuraR = (radarR * 0.38f).coerceAtLeast(1f)
  statPoints.forEach { pt ->
    drawCircle(
      brush = Brush.radialGradient(
        colors = listOf(
          Color(0xFFFFFFCC).copy(alpha = 0.85f + 0.12f * ambientGlow),
          Color(0xFFFFE082).copy(alpha = 0.35f),
          Color.Transparent
        ),
        center = pt,
        radius = vertexAuraR
      ),
      radius = vertexAuraR,
      center = pt
    )
  }

  // Crisp black spokes + 5 dots along each spoke + black pentagon frame
  for (i in 0 until 5) {
    val angle = -PI / 2 + (i * 2.0 * PI / 5)
    val tip = spokeTips[i]
    drawLine(
      color = Color(0xFF1A1612),
      start = Offset(cx, cy),
      end = tip,
      strokeWidth = 2.2.dp.toPx()
    )
    for (step in 1..5) {
      val dr = (step / 5f) * radarR
      val dx = cx + (cos(angle) * dr).toFloat()
      val dy = cy + (sin(angle) * dr).toFloat()
      drawCircle(
        color = Color(0xFF1A1612),
        radius = if (step == 5) 3.4.dp.toPx() else 2.2.dp.toPx(),
        center = Offset(dx, dy)
      )
    }
  }
  drawCircle(color = Color(0xFF1A1612), radius = 3.8.dp.toPx(), center = Offset(cx, cy))
  drawPath(statPoly, color = Color(0xFF1A1612), style = Stroke(width = 2.2.dp.toPx(), join = StrokeJoin.Round))
  drawPath(radarFrame, color = Color(0xFF1A1612), style = Stroke(width = 2.6.dp.toPx(), join = StrokeJoin.Round))

  // 5 Orange Circular Medallions with Black Stat Name & White Stage Title
  defs.forEachIndexed { i, def ->
    val rank = (statsMap[def.name]?.rankInt ?: 1).coerceIn(1, 5)
    val title = def.titles.getOrElse(rank - 1) { "Basic" }
    val angle = -PI / 2 + (i * 2.0 * PI / 5)
    val mx = cx + (cos(angle) * orbitR).toFloat()
    val my = cy + (sin(angle) * orbitR).toFloat()

    val isBoosted = isPulsing && def.name in pulsedStats
    drawCircle(
      color = Color(0xFFFF9800),
      radius = sunR,
      center = Offset(mx, my)
    )
    if (isBoosted) {
      drawCircle(
        color = Color.White.copy(alpha = (1f - pulseProgress) * 0.45f),
        radius = sunR,
        center = Offset(mx, my)
      )
      val ringR = sunR * (1.82f - 0.90f * pulseProgress)
      drawCircle(
        color = Color.White.copy(alpha = (1f - pulseProgress * 0.85f).coerceIn(0f, 1f)),
        radius = ringR.coerceAtLeast(1f),
        center = Offset(mx, my),
        style = Stroke(width = (3.8f - 2.0f * pulseProgress).coerceAtLeast(0.5f).dp.toPx())
      )
    }

    val nameRes = textMeasurer.measure(
      text = def.name,
      style = TextStyle(
        fontFamily = PlayfairFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = (11.5f * (density / density)).sp,
        color = Color(0xFF1C1611)
      ),
      maxLines = 1
    )
    drawText(
      nameRes,
      topLeft = Offset(mx - nameRes.size.width / 2f, my - nameRes.size.height - 1.dp.toPx())
    )

    val titleRes = textMeasurer.measure(
      text = title,
      style = TextStyle(
        fontFamily = PlayfairFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = (11.5f * (density / density)).sp,
        color = Color.White
      ),
      maxLines = 1
    )
    drawText(
      titleRes,
      topLeft = Offset(mx - titleRes.size.width / 2f, my + 2.dp.toPx())
    )
  }
}

private fun DrawScope.drawPersona5StatsChart(
  w: Float,
  h: Float,
  density: Float,
  statsMap: Map<String, SocialStat>,
  textMeasurer: TextMeasurer,
  ambientGlow: Float,
  slowSpin: Float,
  pulsedStats: Set<String>,
  pulseProgress: Float,
  isPulsing: Boolean
) {
  val defs = SocialStatsCatalog.p5Stats
  val cx = w * 0.50f
  val cy = h * 0.525f
  val outerStarR = minOf(w, h) * 0.415f
  val radarMaxR = outerStarR * 0.54f

  // 1. Large dark charcoal 5-pointed outer star backdrop
  val outerStarPath = buildStarPath(cx = cx, cy = cy, outerR = outerStarR, innerR = outerStarR * 0.48f)
  drawPath(outerStarPath, color = Color(0xFF232327))

  // 2. Concentric dark star rings inside the charcoal star
  val ringScales = listOf(0.56f, 0.44f, 0.34f, 0.24f)
  ringScales.forEach { scale ->
    val ringStar = buildStarPath(
      cx = cx,
      cy = cy,
      outerR = outerStarR * scale,
      innerR = outerStarR * scale * 0.48f
    )
    drawPath(ringStar, color = Color(0xFF0A0A0C), style = Stroke(width = 2.dp.toPx(), join = StrokeJoin.Miter))
  }

  // Tiny pale blue vertex pins on the inner guide star (as in P5 screenshot)
  for (i in 0 until 5) {
    val angle = -PI / 2 + (i * 2.0 * PI / 5)
    val px = cx + (cos(angle) * radarMaxR).toFloat()
    val py = cy + (sin(angle) * radarMaxR).toFloat()
    drawCircle(color = Color(0xFF4FC3F7).copy(alpha = 0.7f), radius = 1.8.dp.toPx(), center = Offset(px, py))
  }

  // 3. Dark translucent thematic silhouette icons behind each star tip
  defs.forEachIndexed { i, def ->
    val angle = -PI / 2 + (i * 2.0 * PI / 5)
    val iconCenter = Offset(
      cx + (cos(angle) * (outerStarR * 0.75f)).toFloat(),
      cy + (sin(angle) * (outerStarR * 0.75f)).toFloat()
    )
    drawP5StatSilhouette(
      statName = def.name,
      center = iconCenter,
      radius = outerStarR * 0.16f,
      color = Color.Black.copy(alpha = 0.52f)
    )
  }

  // 4. Faceted 3D Golden Inner Stat Star
  val tipPts = mutableListOf<Offset>()
  val tipRadii = FloatArray(5)
  defs.forEachIndexed { i, def ->
    val rank = (statsMap[def.name]?.rankInt ?: 1).coerceIn(1, 5)
    val r = (0.18f + 0.82f * (rank / 5f)) * radarMaxR
    tipRadii[i] = r
    val angle = -PI / 2 + (i * 2.0 * PI / 5)
    tipPts.add(Offset(cx + (cos(angle) * r).toFloat(), cy + (sin(angle) * r).toFloat()))
  }

  val valleyPts = mutableListOf<Offset>()
  for (i in 0 until 5) {
    val next = (i + 1) % 5
    val avgR = ((tipRadii[i] + tipRadii[next]) * 0.5f) * 0.43f
    val vAngle = -PI / 2 + ((i + 0.5) * 2.0 * PI / 5)
    valleyPts.add(Offset(cx + (cos(vAngle) * avgR).toFloat(), cy + (sin(vAngle) * avgR).toFloat()))
  }

  val lightGold = Color(0xFFFFE548)
  val warmAmber = Color(0xFFD98B00)
  val ridgeGold = Color(0xFFFFF49C)
  val centerPt = Offset(cx, cy)

  for (i in 0 until 5) {
    val prevValley = valleyPts[(i + 4) % 5]
    val tip = tipPts[i]
    val nextValley = valleyPts[i]

    val leftFacet = Path().apply {
      moveTo(centerPt.x, centerPt.y)
      lineTo(prevValley.x, prevValley.y)
      lineTo(tip.x, tip.y)
      close()
    }
    drawPath(leftFacet, color = lightGold)

    val rightFacet = Path().apply {
      moveTo(centerPt.x, centerPt.y)
      lineTo(tip.x, tip.y)
      lineTo(nextValley.x, nextValley.y)
      close()
    }
    drawPath(rightFacet, color = warmAmber)

    // Subtle ridge line from center to star tip
    drawLine(
      color = ridgeGold.copy(alpha = 0.6f + 0.25f * ambientGlow),
      start = centerPt,
      end = tip,
      strokeWidth = 1.dp.toPx()
    )
  }

  // Gold star crisp perimeter
  val starOutline = Path().apply {
    for (i in 0 until 5) {
      val tip = tipPts[i]
      val valley = valleyPts[i]
      if (i == 0) moveTo(tip.x, tip.y) else lineTo(tip.x, tip.y)
      lineTo(valley.x, valley.y)
    }
    close()
  }
  drawPath(starOutline, color = Color(0xFFFFF59D), style = Stroke(width = 1.5.dp.toPx(), join = StrokeJoin.Miter))

  // 5. Stat-Up Shrinking Starburst Motion Graphic on boosted tip(s)
  if (isPulsing) {
    defs.forEachIndexed { i, def ->
      if (def.name in pulsedStats) {
        val angle = -PI / 2 + (i * 2.0 * PI / 5)
        val labelCenter = Offset(
          cx + (cos(angle) * (outerStarR * 0.72f)).toFloat(),
          cy + (sin(angle) * (outerStarR * 0.72f)).toFloat()
        )
        val alpha = (1f - pulseProgress * 0.85f).coerceIn(0f, 1f)
        val ringR = 52.dp.toPx() * (1.75f - 1.15f * pulseProgress)
        drawCircle(
          color = P5Gold.copy(alpha = alpha),
          radius = ringR.coerceAtLeast(1f),
          center = labelCenter,
          style = Stroke(width = (3.8f - 2.0f * pulseProgress).coerceAtLeast(0.5f).dp.toPx())
        )
        drawCircle(
          color = Color.White.copy(alpha = alpha * 0.9f),
          radius = ringR * 0.72f,
          center = labelCenter,
          style = Stroke(width = 1.8.dp.toPx())
        )
        drawCircle(
          color = Color(0xFFFF1A24).copy(alpha = alpha * 0.7f),
          radius = 12.dp.toPx() * (1f - pulseProgress * 0.5f),
          center = tipPts[i]
        )
      }
    }
  }

  // 6. Clean P5 Libre Franklin Labels + Gold Rank Square + Crisp Arsenal Stage Title
  defs.forEachIndexed { i, def ->
    val rank = (statsMap[def.name]?.rankInt ?: 1).coerceIn(1, 5)
    val stageTitle = def.titles.getOrElse(rank - 1) { "" }
    val angle = -PI / 2 + (i * 2.0 * PI / 5)
    val labelRadius = when (i) {
      0 -> outerStarR * 0.77f
      1, 4 -> outerStarR * 0.74f
      else -> outerStarR * 0.78f
    }
    val lx = cx + (cos(angle) * labelRadius).toFloat()
    val ly = cy + (sin(angle) * labelRadius).toFloat()

    val tilt = when (i) {
      0 -> -2f
      1 -> 2f
      2 -> 1.5f
      3 -> -2f
      else -> -1.5f
    }

    rotate(degrees = tilt, pivot = Offset(lx, ly)) {
      val nameRes = textMeasurer.measure(
        text = def.name.uppercase(),
        style = TextStyle(
          fontFamily = LibreFranklinFontFamily,
          fontWeight = FontWeight.Black,
          fontStyle = FontStyle.Italic,
          fontSize = 12.sp,
          letterSpacing = 0.4.sp,
          color = Color.Black
        ),
        maxLines = 1
      )
      val rankRes = textMeasurer.measure(
        text = "$rank",
        style = TextStyle(
          fontFamily = LibreFranklinFontFamily,
          fontWeight = FontWeight.Black,
          fontStyle = FontStyle.Italic,
          fontSize = 12.5.sp,
          color = Color(0xFFFFD600)
        ),
        maxLines = 1
      )

      val padX = 6.dp.toPx()
      val padY = 2.5.dp.toPx()
      val boxW = nameRes.size.width + padX * 2f
      val boxH = nameRes.size.height + padY * 2f
      val rankBoxSize = boxH
      val totalW = boxW + rankBoxSize + 3.dp.toPx()
      val startX = lx - totalW / 2f
      val topY = ly - boxH * 0.72f

      drawRect(
        color = Color(0xFFFFC800),
        topLeft = Offset(startX, topY),
        size = Size(boxW, boxH)
      )
      drawRect(
        color = Color.Black,
        topLeft = Offset(startX, topY),
        size = Size(boxW, boxH),
        style = Stroke(width = 1.5.dp.toPx())
      )
      drawText(nameRes, topLeft = Offset(startX + padX, topY + padY))

      val rx = startX + boxW + 3.dp.toPx()
      drawRect(
        color = Color.Black,
        topLeft = Offset(rx, topY + 2.dp.toPx()),
        size = Size(rankBoxSize, rankBoxSize)
      )
      drawRect(
        color = Color(0xFFFFC800),
        topLeft = Offset(rx, topY + 2.dp.toPx()),
        size = Size(rankBoxSize, rankBoxSize),
        style = Stroke(width = 1.5.dp.toPx())
      )
      drawText(
        rankRes,
        topLeft = Offset(
          rx + (rankBoxSize - rankRes.size.width) / 2f,
          topY + 2.dp.toPx() + (rankBoxSize - rankRes.size.height) / 2f
        )
      )

      val stageRes = textMeasurer.measure(
        text = stageTitle,
        style = TextStyle(
          fontFamily = ArsenalFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 11.5.sp,
          color = Color.White,
          shadow = Shadow(color = Color.Black, offset = Offset(2f, 2f), blurRadius = 3f)
        ),
        maxLines = 1
      )
      drawText(
        stageRes,
        topLeft = Offset(lx - stageRes.size.width / 2f, topY + boxH + 4.dp.toPx())
      )
    }
  }
}

private fun buildStarPath(cx: Float, cy: Float, outerR: Float, innerR: Float): Path {
  return Path().apply {
    for (i in 0 until 5) {
      val outerAngle = -PI / 2 + (i * 2.0 * PI / 5)
      val ox = cx + (cos(outerAngle) * outerR).toFloat()
      val oy = cy + (sin(outerAngle) * outerR).toFloat()
      if (i == 0) moveTo(ox, oy) else lineTo(ox, oy)

      val innerAngle = -PI / 2 + ((i + 0.5) * 2.0 * PI / 5)
      val ix = cx + (cos(innerAngle) * innerR).toFloat()
      val iy = cy + (sin(innerAngle) * innerR).toFloat()
      lineTo(ix, iy)
    }
    close()
  }
}

private fun DrawScope.drawP5StatSilhouette(
  statName: String,
  center: Offset,
  radius: Float,
  color: Color
) {
  when (statName) {
    "Knowledge" -> {
      // Stylized glasses silhouette
      val lensR = radius * 0.42f
      val leftLens = Offset(center.x - radius * 0.52f, center.y)
      val rightLens = Offset(center.x + radius * 0.52f, center.y)
      drawCircle(color = color, radius = lensR, center = leftLens, style = Stroke(width = radius * 0.20f))
      drawCircle(color = color, radius = lensR, center = rightLens, style = Stroke(width = radius * 0.20f))
      drawLine(
        color = color,
        start = Offset(leftLens.x + lensR * 0.8f, center.y - radius * 0.12f),
        end = Offset(rightLens.x - lensR * 0.8f, center.y - radius * 0.12f),
        strokeWidth = radius * 0.18f,
        cap = StrokeCap.Round
      )
    }

    "Guts" -> {
      // Bold fist silhouette
      drawRoundRect(
        color = color,
        topLeft = Offset(center.x - radius * 0.55f, center.y - radius * 0.35f),
        size = Size(radius * 1.1f, radius * 0.9f),
        cornerRadius = CornerRadius(radius * 0.25f, radius * 0.25f)
      )
      drawRoundRect(
        color = color,
        topLeft = Offset(center.x - radius * 0.35f, center.y + radius * 0.45f),
        size = Size(radius * 0.7f, radius * 0.35f),
        cornerRadius = CornerRadius(radius * 0.15f, radius * 0.15f)
      )
    }

    "Proficiency" -> {
      // 8-point compass / gear star
      val star = Path().apply {
        for (k in 0 until 8) {
          val a = k * PI / 4
          val r = if (k % 2 == 0) radius * 0.95f else radius * 0.42f
          val px = center.x + (cos(a) * r).toFloat()
          val py = center.y + (sin(a) * r).toFloat()
          if (k == 0) moveTo(px, py) else lineTo(px, py)
        }
        close()
      }
      drawPath(star, color = color)
    }

    "Kindness" -> {
      // Stylized heart silhouette
      val heart = Path().apply {
        moveTo(center.x, center.y + radius * 0.78f)
        cubicTo(
          center.x - radius * 1.15f, center.y + radius * 0.15f,
          center.x - radius * 0.75f, center.y - radius * 0.95f,
          center.x, center.y - radius * 0.25f
        )
        cubicTo(
          center.x + radius * 0.75f, center.y - radius * 0.95f,
          center.x + radius * 1.15f, center.y + radius * 0.15f,
          center.x, center.y + radius * 0.78f
        )
        close()
      }
      drawPath(heart, color = color)
    }

    else -> {
      // Stylized lips silhouette (Charm)
      val lips = Path().apply {
        moveTo(center.x - radius * 0.92f, center.y)
        quadraticTo(center.x - radius * 0.42f, center.y - radius * 0.58f, center.x, center.y - radius * 0.22f)
        quadraticTo(center.x + radius * 0.42f, center.y - radius * 0.58f, center.x + radius * 0.92f, center.y)
        quadraticTo(center.x, center.y + radius * 0.68f, center.x - radius * 0.92f, center.y)
        close()
      }
      drawPath(lips, color = color)
    }
  }
}
