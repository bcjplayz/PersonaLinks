package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.model.ARCANAS
import com.example.model.PersonaThemeMode
import com.example.model.SocialLink
import com.example.ui.theme.AntonFontFamily
import com.example.ui.theme.ArsenalFontFamily
import com.example.ui.theme.LibreFranklinFontFamily
import com.example.ui.theme.LocalIsDarkHour
import com.example.ui.theme.LocalPersonaPalette
import com.example.ui.theme.P3Accent
import com.example.ui.theme.P4Accent
import com.example.ui.theme.P4Ink
import com.example.ui.theme.P4RainbowColors
import com.example.ui.theme.P5Accent
import com.example.ui.theme.P5RansomFontPool
import com.example.ui.theme.PlayfairFontFamily
import com.example.ui.theme.PlusJakartaFontFamily
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun P3RListBackdrop(
  modifier: Modifier = Modifier,
  content: @Composable BoxScope.() -> Unit
) {
  val palette = LocalPersonaPalette.current
  val isDarkHour = LocalIsDarkHour.current
  val textMeasurer = rememberTextMeasurer()
  val density = LocalDensity.current.density

  val infinite = rememberInfiniteTransition(label = "persona_list_motion")
  val driftPhase by infinite.animateFloat(
    initialValue = 0f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(
      animation = tween(9000, easing = LinearEasing),
      repeatMode = RepeatMode.Restart
    ),
    label = "list_drift"
  )
  val pulsePhase by infinite.animateFloat(
    initialValue = 0f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(
      animation = tween(4200, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse
    ),
    label = "list_pulse"
  )
  val slowSpin by infinite.animateFloat(
    initialValue = 0f,
    targetValue = 360f,
    animationSpec = infiniteRepeatable(
      animation = tween(18000, easing = LinearEasing),
      repeatMode = RepeatMode.Restart
    ),
    label = "p4_flower_spin"
  )

  Box(modifier = modifier.fillMaxSize().clipToBounds()) {
    when (palette.mode) {
      PersonaThemeMode.P3 -> {
        Canvas(modifier = Modifier.fillMaxSize()) {
          val w = size.width
          val h = size.height
          val floatY = sin(driftPhase * 2.0 * PI).toFloat() * 10.dp.toPx()
          val floatX = sin((driftPhase + 0.25f) * 2.0 * PI).toFloat() * 6.dp.toPx()
          val waveRad = driftPhase * 2f * PI.toFloat()

          val bgColors = if (isDarkHour) {
            listOf(
              Color(0xFF0A4016),
              Color(0xFF05290F),
              Color(0xFF03180B),
              Color(0xFF010D06)
            )
          } else {
            listOf(
              Color(0xFF009AE8),
              Color(0xFF0055CE),
              Color(0xFF002488),
              Color(0xFF00145C)
            )
          }
          drawRect(
            brush = Brush.linearGradient(
              colors = bgColors,
              start = Offset(0f, 0f),
              end = Offset(w, h)
            )
          )

          val glowColor = if (isDarkHour) Color(0x7039FF66) else Color(0x7026F2FF)
          val accentRingColor = if (isDarkHour) Color(0xFF56FF7A) else P3Accent

          drawRect(
            brush = Brush.radialGradient(
              colors = listOf(
                glowColor.copy(alpha = 0.34f + 0.14f * pulsePhase),
                Color.Transparent
              ),
              center = Offset(w * 0.14f + floatX, h * 0.06f),
              radius = size.maxDimension * 0.56f
            )
          )

          // Persona 3 Reload sweeping aquatic wave ribbon across upper canvas
          val waveBand = Path().apply {
            moveTo(0f, h * 0.12f)
            val steps = 24
            for (i in 0..steps) {
              val t = i.toFloat() / steps
              val x = w * t
              val y = h * (0.11f + 0.05f * t) + sin(t * 3.8f + waveRad) * 16.dp.toPx()
              lineTo(x, y)
            }
            for (i in steps downTo 0) {
              val t = i.toFloat() / steps
              val x = w * t
              val y = h * (0.24f + 0.06f * t) + cos(t * 3.2f - waveRad) * 14.dp.toPx()
              lineTo(x, y)
            }
            close()
          }
          drawPath(
            path = waveBand,
            color = if (isDarkHour) Color(0x2256FF7A) else Color(0x2278EFFF)
          )

          val topShard = Path().apply {
            moveTo(w * 0.18f + floatX * 0.5f, h * 0.04f + floatY * 0.4f)
            lineTo(w * 0.34f + floatX * 0.5f, h * 0.12f + floatY * 0.4f)
            lineTo(w * 0.24f + floatX * 0.5f, h * 0.25f + floatY * 0.4f)
            lineTo(w * 0.08f + floatX * 0.5f, h * 0.16f + floatY * 0.4f)
            close()
          }
          drawPath(
            topShard,
            color = (if (isDarkHour) Color(0xFF043B13) else Color(0xFF0020A6)).copy(alpha = 0.72f)
          )

          val leftSlash = Path().apply {
            moveTo(w * 0.42f, h * 0.36f)
            lineTo(w * 0.14f, h * 0.96f)
            lineTo(0f, h * 0.96f)
            lineTo(0f, h * 0.78f)
            close()
          }
          drawPath(leftSlash, color = Color.White.copy(alpha = 0.12f))

          val midPrism = Path().apply {
            moveTo(w * 0.62f + floatX, h * 0.10f - floatY * 0.5f)
            lineTo(w * 0.78f + floatX, h * 0.17f - floatY * 0.5f)
            lineTo(w * 0.58f + floatX, h * 0.54f - floatY * 0.5f)
            lineTo(w * 0.44f + floatX, h * 0.47f - floatY * 0.5f)
            close()
          }
          drawPath(midPrism, color = accentRingColor.copy(alpha = 0.09f + 0.04f * pulsePhase))

          val rightRibbon = Path().apply {
            moveTo(w * 1.05f, h * 0.18f)
            lineTo(w * 1.05f, h * 0.52f)
            lineTo(w * 0.62f, h * 0.96f)
            lineTo(w * 0.46f, h * 0.80f)
            close()
          }
          drawPath(
            rightRibbon,
            color = if (isDarkHour) Color(0x2439FF66) else Color(0x28D4F6FF)
          )

          val watermark = textMeasurer.measure(
            text = if (isDarkHour) "DARK HOUR" else "SOCIAL LINK",
            style = TextStyle(
              fontFamily = AntonFontFamily,
              fontSize = (minOf(w, h) * 0.082f / density).sp,
              letterSpacing = 1.5.sp,
              color = Color.White.copy(alpha = 0.18f)
            ),
            maxLines = 1
          )
          rotate(degrees = -52f, pivot = Offset(w * 0.82f, h * 0.56f)) {
            drawText(
              watermark,
              topLeft = Offset(
                w * 0.82f - watermark.size.width / 2f,
                h * 0.56f - watermark.size.height / 2f
              )
            )
          }

          drawCircle(
            color = accentRingColor.copy(alpha = 0.12f + 0.05f * pulsePhase),
            radius = size.minDimension * (0.33f + 0.02f * pulsePhase),
            center = Offset(w * 0.72f, h * 0.68f + floatY * 0.3f),
            style = Stroke(width = 1.5.dp.toPx())
          )
          drawCircle(
            color = accentRingColor.copy(alpha = 0.07f + 0.03f * pulsePhase),
            radius = size.minDimension * (0.24f + 0.015f * pulsePhase),
            center = Offset(w * 0.72f, h * 0.68f + floatY * 0.3f),
            style = Stroke(width = 1.dp.toPx())
          )
        }
      }

      PersonaThemeMode.P4 -> {
        Canvas(modifier = Modifier.fillMaxSize()) {
          val w = size.width
          val h = size.height
          val floatY = sin(driftPhase * 2.0 * PI).toFloat() * 7.dp.toPx()

          // Sunny Inaba canary-yellow & lime-gold vertical glow (matching Stats__1__9b119075.jpg)
          drawRect(
            brush = Brush.verticalGradient(
              colors = listOf(
                Color(0xFFFFF438),
                Color(0xFFF6FA46),
                Color(0xFFE8FA4A),
                Color(0xFFFFDC00)
              )
            )
          )

          // Top horizontal Midnight-Channel rainbow TV stripe bar
          val stripeTopH = 26.dp.toPx()
          val stripeH = stripeTopH / P4RainbowColors.size.toFloat()
          P4RainbowColors.forEachIndexed { idx, stripeColor ->
            drawRect(
              color = stripeColor.copy(alpha = 0.90f),
              topLeft = Offset(0f, idx * stripeH),
              size = Size(w, stripeH + 0.5f)
            )
          }

          // Subtle rounded TV-grid tiles drifting softly on right half
          val tileSize = 44.dp.toPx()
          val tileGap = 8.dp.toPx()
          for (col in 0 until 4) {
            for (row in 0 until 8) {
              val tx = w - (col + 1) * (tileSize + tileGap) + 12.dp.toPx()
              val ty = stripeTopH + 22.dp.toPx() + row * (tileSize + tileGap) + floatY * (if (col % 2 == 0) 0.6f else -0.4f)
              val tileAlpha = (0.08f + ((col + row) % 3) * 0.03f + 0.03f * pulsePhase).coerceIn(0.05f, 0.22f)
              drawRoundRect(
                color = Color.White.copy(alpha = tileAlpha),
                topLeft = Offset(tx, ty),
                size = Size(tileSize, tileSize),
                cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx())
              )
            }
          }

          // Horizontal subtle alternating TV scanline dividers
          val stepY = 74.dp.toPx()
          var yCursor = stripeTopH + 60.dp.toPx()
          var lineIdx = 0
          while (yCursor < h) {
            val lineCol = if (lineIdx % 2 == 0) Color(0xFF00A84E) else Color(0xFFFF8800)
            drawLine(
              color = lineCol.copy(alpha = 0.24f),
              start = Offset(0f, yCursor),
              end = Offset(w, yCursor),
              strokeWidth = 1.5.dp.toPx()
            )
            yCursor += stepY
            lineIdx += 1
          }

          // Spinning 6-petal yellow Inaba TV flower in top-right corner
          drawP4FlowerIcon(
            center = Offset(w - 34.dp.toPx(), stripeTopH + 22.dp.toPx()),
            petalRadius = 26.dp.toPx(),
            rotationDeg = slowSpin,
            alpha = 0.92f
          )
        }
      }

      PersonaThemeMode.P5 -> {
        Canvas(modifier = Modifier.fillMaxSize()) {
          val w = size.width
          val h = size.height
          val floatX = sin(driftPhase * 2.0 * PI).toFloat() * 8.dp.toPx()
          val floatY = sin((driftPhase + 0.35f) * 2.0 * PI).toFloat() * 8.dp.toPx()

          // 1. Vibrant crimson Phantom left-to-right gradient (matching Image 1 Camp Menu)
          drawRect(
            brush = Brush.linearGradient(
              colors = listOf(Color(0xFFE60012), Color(0xFFA8000D), Color(0xFF3E0005)),
              start = Offset(0f, 0f),
              end = Offset(w, h)
            )
          )

          // Faint vertical velvet/crimson hallway perspective bars on left
          val barW = 24.dp.toPx()
          var bx = 10.dp.toPx()
          while (bx < w * 0.45f) {
            drawRect(
              color = Color.Black.copy(alpha = 0.22f),
              topLeft = Offset(bx, 0f),
              size = Size(barW * 0.38f, h)
            )
            bx += barW
          }

          // 2. Right-side concentric black & off-white star-tunnel rings (clipped inside content backdrop)
          val starOrigin = Offset(w * 0.96f + floatX * 0.35f, h * 0.60f + floatY * 0.3f)
          for (ring in 8 downTo 1) {
            val isWhiteRing = ring % 2 == 0
            drawP5SpikyBurst(
              center = starOrigin,
              outerRadius = ring * 34.dp.toPx(),
              innerRadius = ring * 18.dp.toPx(),
              points = 5,
              rotationDeg = -18f + (if (ring % 2 == 0) 1f else -1f) * pulsePhase * 2.5f,
              color = if (isWhiteRing) Color(0xFFECECF2) else Color(0xFF0A0A0D)
            )
          }

          // 3. Diagonal stark black Phantom comic polygon slicing center
          val blackSweep = Path().apply {
            moveTo(w * 0.22f, 0f)
            lineTo(w * 0.72f, 0f)
            lineTo(w * 0.58f, h * 0.34f)
            lineTo(w * 0.86f, h * 0.74f)
            lineTo(w * 0.64f, h)
            lineTo(w * 0.08f, h)
            close()
          }
          drawPath(blackSweep, color = Color(0xFF07070A).copy(alpha = 0.96f))

          // 4. White cut-paper jagged slash & red comic lightning hand accent (Image 1 center)
          val whiteCutout = Path().apply {
            moveTo(w * 0.16f, h * 0.02f)
            lineTo(w * 0.42f, h * 0.06f)
            lineTo(w * 0.30f, h * 0.92f)
            lineTo(w * 0.05f, h * 0.86f)
            close()
          }
          drawPath(whiteCutout, color = Color(0xFFF4F4F8).copy(alpha = 0.92f))

          val redSlashAccent = Path().apply {
            moveTo(w * 0.52f, h * 0.16f + floatY * 0.3f)
            lineTo(w * 0.65f, h * 0.06f + floatY * 0.3f)
            lineTo(w * 0.38f, h * 0.52f + floatY * 0.3f)
            lineTo(w * 0.54f, h * 0.58f + floatY * 0.3f)
            lineTo(w * 0.24f, h * 0.76f + floatY * 0.3f)
            close()
          }
          drawPath(redSlashAccent, color = P5Accent.copy(alpha = 0.90f))

          // 5. Crisp white halftone dot cluster in upper-right-center (Image 1 Joker halftone aura)
          val dotStartX = w * 0.48f
          val dotStartY = h * 0.04f
          val dotStep = 12.dp.toPx()
          for (row in 0..7) {
            for (col in 0..6) {
              val distNorm = (row + col) / 13f
              val dotRadius = (4.2.dp.toPx() * (1f - distNorm * 0.72f)).coerceAtLeast(1.dp.toPx())
              drawCircle(
                color = Color.White.copy(alpha = (0.78f - distNorm * 0.55f).coerceAtLeast(0.12f)),
                radius = dotRadius,
                center = Offset(dotStartX + col * dotStep - row * 3.dp.toPx(), dotStartY + row * dotStep)
              )
            }
          }

          // 6. Slanted "CaMP & MaiN" + "01" kinetic watermark tags on right
          val campMark = textMeasurer.measure(
            text = "01",
            style = TextStyle(
              fontFamily = AntonFontFamily,
              fontStyle = FontStyle.Italic,
              fontSize = (minOf(w, h) * 0.22f / density).sp,
              color = Color.Black.copy(alpha = 0.22f)
            ),
            maxLines = 1
          )
          rotate(degrees = 11f, pivot = Offset(w * 0.84f, h * 0.36f)) {
            drawText(
              campMark,
              topLeft = Offset(
                w * 0.84f - campMark.size.width / 2f,
                h * 0.36f - campMark.size.height / 2f
              )
            )
          }

          val commandMark = textMeasurer.measure(
            text = "CoMMaND",
            style = TextStyle(
              fontFamily = AntonFontFamily,
              fontStyle = FontStyle.Italic,
              fontSize = (minOf(w, h) * 0.095f / density).sp,
              letterSpacing = 1.sp,
              color = Color.White.copy(alpha = 0.16f)
            ),
            maxLines = 1
          )
          rotate(degrees = -14f, pivot = Offset(w * 0.58f, h * 0.86f)) {
            drawText(
              commandMark,
              topLeft = Offset(
                w * 0.58f - commandMark.size.width / 2f,
                h * 0.86f - commandMark.size.height / 2f
              )
            )
          }
        }
      }
    }

    content()
  }
}

internal fun DrawScope.drawP4FlowerIcon(
  center: Offset,
  petalRadius: Float,
  rotationDeg: Float,
  alpha: Float = 1f
) {
  val outlineColor = Color(0xFFE68A00).copy(alpha = alpha)
  val petalColor = Color(0xFFFFE53B).copy(alpha = alpha)
  rotate(degrees = rotationDeg, pivot = center) {
    for (i in 0 until 6) {
      val angle = Math.toRadians(i * 60.0)
      val px = center.x + (petalRadius * 0.56f * cos(angle)).toFloat()
      val py = center.y + (petalRadius * 0.56f * sin(angle)).toFloat()
      drawCircle(
        color = outlineColor,
        radius = petalRadius * 0.35f,
        center = Offset(px, py)
      )
      drawCircle(
        color = petalColor,
        radius = petalRadius * 0.29f,
        center = Offset(px, py)
      )
    }
    drawCircle(
      color = Color(0xFFFFB800).copy(alpha = alpha),
      radius = petalRadius * 0.24f,
      center = center
    )
  }
}

internal fun DrawScope.drawP5SpikyBurst(
  center: Offset,
  outerRadius: Float,
  innerRadius: Float,
  points: Int,
  rotationDeg: Float,
  color: Color
) {
  val path = Path()
  val total = points * 2
  val step = PI / points
  val base = Math.toRadians(rotationDeg.toDouble())
  for (i in 0 until total) {
    val r = if (i % 2 == 0) outerRadius else innerRadius
    val a = base + i * step
    val x = center.x + (r * cos(a)).toFloat()
    val y = center.y + (r * sin(a)).toFloat()
    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
  }
  path.close()
  drawPath(path, color = color)
}

@Composable
fun PersonaSectionHeader(
  title: String,
  subtitle: String,
  modifier: Modifier = Modifier
) {
  val palette = LocalPersonaPalette.current
  val isDarkHour = LocalIsDarkHour.current
  Row(
    modifier = modifier
      .fillMaxWidth()
      .padding(bottom = 6.dp),
    verticalAlignment = Alignment.Bottom,
    horizontalArrangement = Arrangement.spacedBy(10.dp)
  ) {
    when (palette.mode) {
      PersonaThemeMode.P3 -> {
        val p3AccentBar = if (isDarkHour) Color(0xFF56FF7A) else P3Accent
        Column {
          Text(
            text = title.uppercase(),
            style = MaterialTheme.typography.displayMedium.copy(
              fontFamily = AntonFontFamily,
              fontStyle = FontStyle.Italic,
              fontSize = 35.sp,
              color = Color.White,
              shadow = Shadow(
                color = if (isDarkHour) Color(0xCC023A12) else Color(0xCC001858),
                offset = Offset(4f, 4f),
                blurRadius = 6f
              )
            )
          )
          Box(
            modifier = Modifier
              .width(72.dp)
              .height(3.5.dp)
              .graphicsLayer { rotationZ = -2f }
              .background(p3AccentBar)
          )
        }
      }
      PersonaThemeMode.P4 -> {
        // White-outlined ink display header matching P4 "S.Link" pill
        Box(
          modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .background(Color.White.copy(alpha = 0.88f))
            .border(2.dp, P4Ink, RoundedCornerShape(4.dp))
            .padding(horizontal = 10.dp, vertical = 2.dp)
        ) {
          Text(
            text = title,
            style = MaterialTheme.typography.displayMedium.copy(
              fontFamily = AntonFontFamily,
              fontSize = 28.sp,
              color = P4Ink,
              shadow = Shadow(
                color = Color(0x66FF9900),
                offset = Offset(2f, 2f),
                blurRadius = 0f
              )
            )
          )
        }
      }
      PersonaThemeMode.P5 -> {
        // Slanted ransom-note black/red tag matching "CaMP & MaiN / CoMMaND SeLecT"
        Box(
          modifier = Modifier
            .graphicsLayer { rotationZ = -2.4f }
            .shadow(4.dp)
            .background(Color.Black)
            .border(2.dp, Color.White)
            .padding(horizontal = 12.dp, vertical = 4.dp)
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            Box(
              modifier = Modifier
                .background(P5Accent)
                .border(1.dp, Color.White)
                .padding(horizontal = 5.dp, vertical = 1.dp)
            ) {
              Text(
                text = "★",
                style = TextStyle(fontSize = 12.sp, color = Color.White)
              )
            }
            P5RansomTitle(
              text = title,
              fontSizeSp = 22f,
              baseColor = Color.White,
              accentBoxColor = P5Accent
            )
          }
        }
      }
    }

    if (subtitle.isNotBlank()) {
      Text(
        text = subtitle.uppercase(),
        style = MaterialTheme.typography.labelSmall.copy(
          color = if (palette.mode == PersonaThemeMode.P4) P4Ink else palette.textMuted,
          fontFamily = if (palette.mode == PersonaThemeMode.P5) LibreFranklinFontFamily else PlusJakartaFontFamily,
          fontWeight = FontWeight.ExtraBold,
          fontSize = 11.5.sp
        ),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.padding(bottom = 5.dp)
      )
    }
  }
}

@Composable
fun P5RansomTitle(
  text: String,
  fontSizeSp: Float = 20f,
  baseColor: Color = Color.White,
  accentBoxColor: Color = P5Accent,
  modifier: Modifier = Modifier
) {
  val fontPool = P5RansomFontPool
  Row(
    modifier = modifier,
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(2.dp)
  ) {
    text.forEachIndexed { idx, ch ->
      if (ch == ' ') {
        Spacer(modifier = Modifier.width(5.dp))
      } else {
        val isAccentTile = idx == 0 || (idx > 2 && ch.isLetter() && idx % 5 == 0)
        val tilt = when (idx % 4) {
          0 -> -4f
          1 -> 2.5f
          2 -> -2f
          else -> 3.5f
        }
        val chosenFont = fontPool[idx % fontPool.size]
        val isMixedLower = ch.isLetter() && (idx % 4 == 1 || idx % 7 == 3)
        val displayChar = if (text.any { it.isLowerCase() }) {
          ch.toString()
        } else if (isMixedLower) {
          ch.lowercase()
        } else {
          ch.uppercase()
        }

        Box(
          modifier = Modifier
            .graphicsLayer { rotationZ = tilt }
            .then(
              if (isAccentTile) {
                Modifier
                  .background(accentBoxColor)
                  .padding(horizontal = 4.dp, vertical = 1.dp)
              } else {
                Modifier.padding(horizontal = 0.5.dp)
              }
            )
        ) {
          Text(
            text = displayChar,
            style = TextStyle(
              fontFamily = chosenFont,
              fontWeight = FontWeight.Black,
              fontStyle = if (idx % 3 == 1) FontStyle.Italic else FontStyle.Normal,
              fontSize = (if (isAccentTile) fontSizeSp else fontSizeSp - 0.5f).sp,
              lineHeight = (fontSizeSp + 2f).sp,
              color = if (isAccentTile) Color.White else baseColor,
              shadow = Shadow(
                color = Color.Black,
                offset = Offset(2f, 2f),
                blurRadius = 1f
              )
            )
          )
        }
      }
    }
  }
}

@Composable
fun PersonaCtaButton(
  text: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  backgroundColor: Color? = null,
  contentColor: Color? = null,
  testTag: String = "persona_cta_button"
) {
  val palette = LocalPersonaPalette.current
  val bg = backgroundColor ?: palette.accentMain
  val fg = contentColor ?: palette.onAccent
  val skewRad = if (palette.skewDegrees != 0f) -0.10f else 0f

  Box(
    modifier = modifier
      .fillMaxWidth()
      .heightIn(min = 48.dp)
      .graphicsLayer {
        if (skewRad != 0f) {
          rotationZ = -0.8f
        }
      }
      .shadow(3.dp, RoundedCornerShape(3.dp))
      .clip(RoundedCornerShape(3.dp))
      .background(bg)
      .border(2.dp, palette.borderColor, RoundedCornerShape(3.dp))
      .clickable(role = Role.Button, onClick = onClick)
      .minimumInteractiveComponentSize()
      .padding(horizontal = 16.dp, vertical = 12.dp)
      .testTag(testTag),
    contentAlignment = Alignment.Center
  ) {
    Text(
      text = text.uppercase(),
      style = MaterialTheme.typography.labelLarge.copy(
        fontFamily = AntonFontFamily,
        fontSize = 18.sp,
        letterSpacing = 0.8.sp,
        color = fg
      ),
      maxLines = 1,
      overflow = TextOverflow.Ellipsis
    )
  }
}

private fun rememberSlantedBarShape(skewPx: Float) = GenericShape { size, _ ->
  moveTo(0f, 0f)
  lineTo(size.width - skewPx, 0f)
  lineTo(size.width, size.height)
  lineTo(skewPx, size.height)
  close()
}

private fun rememberP5JaggedBarShape(notchPx: Float) = GenericShape { size, _ ->
  moveTo(0f, 3f)
  lineTo(size.width, 0f)
  lineTo(size.width - notchPx * 0.7f, size.height)
  lineTo(notchPx * 0.45f, size.height - 2f)
  close()
}

@Composable
fun ArcanaRomanBadgeCard(
  arcanaName: String,
  isMax: Boolean,
  isReversed: Boolean,
  modifier: Modifier = Modifier
) {
  val palette = LocalPersonaPalette.current
  val roman = remember(arcanaName) {
    val found = ARCANAS.firstOrNull { it.name.equals(arcanaName.trim(), ignoreCase = true) }?.roman
    when {
      found == null || found == "—" -> "★"
      else -> found
    }
  }

  val cardBg = when {
    isReversed -> Color(0xFF2B0006)
    palette.mode == PersonaThemeMode.P3 && isMax -> Color(0xFF0A101E)
    palette.mode == PersonaThemeMode.P3 -> Color(0xFF03103D)
    palette.mode == PersonaThemeMode.P4 -> if (isMax) P4Ink else Color(0xFF3B2809)
    else -> if (isMax) P5Accent else Color(0xFF14131A)
  }
  val outerBorder = when {
    isReversed -> Color(0xFFFF1E2D)
    palette.mode == PersonaThemeMode.P3 -> Color(0xFFE6FAFF)
    palette.mode == PersonaThemeMode.P4 -> if (isMax) Color.White else Color(0xFFF28C00)
    else -> Color.White
  }
  val innerBorder = when {
    isReversed -> Color(0xFFFF6B76).copy(alpha = 0.72f)
    palette.mode == PersonaThemeMode.P3 && isMax -> Color.White.copy(alpha = 0.65f)
    palette.mode == PersonaThemeMode.P3 -> Color(0xFF00D6FF).copy(alpha = 0.85f)
    palette.mode == PersonaThemeMode.P4 -> Color(0xFFFFE53B).copy(alpha = 0.90f)
    else -> if (isMax) Color(0xFFFFE600).copy(alpha = 0.95f) else P5Accent.copy(alpha = 0.85f)
  }

  val fontSize = when {
    roman.length <= 1 -> 21.sp
    roman.length == 2 -> 19.sp
    roman.length == 3 -> 16.sp
    roman.length == 4 -> 13.5.sp
    else -> 11.5.sp
  }

  Box(
    modifier = modifier
      .size(width = 40.dp, height = 56.dp)
      .shadow(6.dp, RoundedCornerShape(2.dp))
      .clip(RoundedCornerShape(2.dp))
      .background(cardBg)
      .border(1.5.dp, outerBorder, RoundedCornerShape(2.dp))
      .padding(3.dp)
      .border(1.dp, innerBorder, RoundedCornerShape(1.dp)),
    contentAlignment = Alignment.Center
  ) {
    Text(
      text = roman,
      style = TextStyle(
        fontFamily = AntonFontFamily,
        fontSize = fontSize,
        letterSpacing = (-0.3).sp,
        color = if (isReversed) Color(0xFFFFD8DC) else Color.White
      ),
      maxLines = 1,
      softWrap = false,
      textAlign = TextAlign.Center
    )
  }
}

@Composable
fun SocialLinkRowCard(
  link: SocialLink,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  staggerIndex: Int = 0
) {
  val palette = LocalPersonaPalette.current
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val pressScale by animateFloatAsState(
    targetValue = if (isPressed) 0.975f else 1f,
    animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMedium),
    label = "row_press_scale"
  )

  val enterAnim = remember { Animatable(0f) }
  LaunchedEffect(link.id) {
    enterAnim.snapTo(0f)
    delay((staggerIndex.coerceIn(0, 8) * 28L))
    enterAnim.animateTo(
      targetValue = 1f,
      animationSpec = spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessMediumLow)
    )
  }

  when (palette.mode) {
    PersonaThemeMode.P4 -> P4SocialLinkRowCard(
      link = link,
      enterProgress = enterAnim.value,
      pressScale = pressScale,
      interactionSource = interactionSource,
      onClick = onClick,
      modifier = modifier
    )
    PersonaThemeMode.P5 -> P5ConfidantRowCard(
      link = link,
      staggerIndex = staggerIndex,
      enterProgress = enterAnim.value,
      pressScale = pressScale,
      interactionSource = interactionSource,
      onClick = onClick,
      modifier = modifier
    )
    PersonaThemeMode.P3 -> P3SocialLinkRowCard(
      link = link,
      enterProgress = enterAnim.value,
      pressScale = pressScale,
      interactionSource = interactionSource,
      onClick = onClick,
      modifier = modifier
    )
  }
}

@Composable
private fun P4SocialLinkRowCard(
  link: SocialLink,
  enterProgress: Float,
  pressScale: Float,
  interactionSource: MutableInteractionSource,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val isMax = link.rankInt >= 10
  val isReversed = link.reversed

  val rankMeterProgress by animateFloatAsState(
    targetValue = if (enterProgress > 0.25f) link.rankInt / 10f else 0f,
    animationSpec = tween(420, easing = FastOutSlowInEasing),
    label = "p4_pip_sweep"
  )
  val filledCount = (rankMeterProgress * 10f).toInt().coerceIn(0, 10)
  val cardTiltZ by animateFloatAsState(
    targetValue = if (isReversed) 180f else 0f,
    animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessLow),
    label = "p4_card_flip"
  )

  val rowSurface = when {
    isReversed -> Color(0xFF2B0006)
    isMax -> Color(0xFF2B241B)
    else -> Color(0x99FFFCE0)
  }
  val rowBorder = when {
    isReversed -> Color(0xFFFF2432)
    isMax -> Color.White
    else -> Color(0xFFE88200)
  }
  val rankTitleColor = when {
    isReversed -> Color(0xFFFF7D87)
    isMax -> Color.White
    else -> Color(0xFFE27400)
  }
  val pillBg = when {
    isReversed -> Color(0xFFB91C1C)
    isMax -> Color.White
    else -> Color(0xFFF08800)
  }
  val pillText = when {
    isReversed -> Color.White
    isMax -> P4Ink
    else -> Color.White
  }
  val nameColor = when {
    isReversed || isMax -> Color.White
    else -> Color(0xFF8C5200)
  }
  val pipTrackColor = when {
    isReversed -> Color(0xFF5C0C14)
    isMax -> Color.White.copy(alpha = 0.28f)
    else -> Color(0xFFF08800)
  }
  val pipFilledColor = when {
    isReversed -> Color(0xFFFF3A44)
    isMax -> Color(0xFFFFE53B)
    else -> Color(0xFFFFF4C2)
  }

  val subtitleLabel = remember(link.name, link.role) {
    val cleanName = link.name.trim()
    val cleanRole = link.role.trim()
    when {
      cleanRole.isBlank() || cleanRole.equals("Companion", ignoreCase = true) || cleanRole.equals(cleanName, ignoreCase = true) -> cleanName
      else -> "$cleanName · $cleanRole"
    }
  }

  Row(
    modifier = modifier
      .fillMaxWidth()
      .heightIn(min = 72.dp)
      .graphicsLayer {
        alpha = enterProgress.coerceIn(0f, 1f)
        translationX = (1f - enterProgress) * -24f
        scaleX = pressScale
        scaleY = pressScale
      }
      .clip(RoundedCornerShape(6.dp))
      .background(rowSurface)
      .border(1.8.dp, rowBorder, RoundedCornerShape(6.dp))
      .clickable(
        interactionSource = interactionSource,
        indication = null,
        role = Role.Button,
        onClick = onClick
      )
      .minimumInteractiveComponentSize()
      .padding(horizontal = 10.dp, vertical = 8.dp)
      .testTag("social_link_card_${link.id}"),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(10.dp)
  ) {
    // Framed Tarot mini-card box (Image 1 left edge)
    ArcanaRomanBadgeCard(
      arcanaName = link.arcana,
      isMax = isMax,
      isReversed = isReversed,
      modifier = Modifier
        .graphicsLayer {
          rotationZ = cardTiltZ
        }
    )

    // Middle-Left: "Rank X" + solid orange Arcana pill
    Column(
      modifier = Modifier.width(102.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
      ) {
        Text(
          text = if (isMax) "MAX" else "Rank ${link.rankInt}",
          style = TextStyle(
            fontFamily = PlusJakartaFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontStyle = FontStyle.Italic,
            fontSize = 14.sp,
            color = rankTitleColor
          )
        )
        if (isReversed) {
          Text(
            text = "REV",
            style = TextStyle(
              fontFamily = AntonFontFamily,
              fontSize = 10.sp,
              color = Color.White
            ),
            modifier = Modifier
              .clip(RoundedCornerShape(2.dp))
              .background(Color(0xFFFF1A24))
              .padding(horizontal = 4.dp, vertical = 1.dp)
          )
        }
      }
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(4.dp))
          .background(pillBg)
          .padding(horizontal = 6.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
      ) {
        Text(
          text = link.arcana,
          style = TextStyle(
            fontFamily = PlusJakartaFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 12.5.sp,
            color = pillText
          ),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
      }
    }

    // Right: 10-pip horizontal progress bar + Companion serif name
    Column(
      modifier = Modifier.weight(1f),
      verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(5.dp))
          .background(pipTrackColor)
          .padding(horizontal = 4.dp, vertical = 3.dp),
        horizontalArrangement = Arrangement.spacedBy(2.5.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        for (i in 1..10) {
          val lit = i <= filledCount
          Box(
            modifier = Modifier
              .weight(1f)
              .height(6.dp)
              .clip(RoundedCornerShape(3.dp))
              .background(if (lit) pipFilledColor else Color.Black.copy(alpha = 0.16f))
          )
        }
      }

      Text(
        text = subtitleLabel,
        style = TextStyle(
          fontFamily = PlayfairFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 16.sp,
          color = nameColor
        ),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
    }
  }
}

@Composable
private fun P5ConfidantRowCard(
  link: SocialLink,
  staggerIndex: Int,
  enterProgress: Float,
  pressScale: Float,
  interactionSource: MutableInteractionSource,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val isMax = link.rankInt >= 10
  val isReversed = link.reversed
  val density = LocalDensity.current
  val notchPx = remember(density) { with(density) { 12.dp.toPx() } }
  val jaggedShape = remember(notchPx) { rememberP5JaggedBarShape(notchPx) }

  val cardTiltZ by animateFloatAsState(
    targetValue = if (isReversed) 172f else -7.5f,
    animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessLow),
    label = "p5_card_flip"
  )

  val rowTilt = if (staggerIndex % 2 == 0) -1.2f else -0.4f

  val topBg = when {
    isReversed -> Color(0xFF140205)
    isMax -> P5Accent
    else -> Color(0xFF16151B)
  }
  val bottomBg = when {
    isReversed -> Color(0xFFB91C1C)
    isMax -> Color(0xFFEBFCEB)
    else -> Color(0xFFF6F6F8)
  }
  val arcanaColor = when {
    isReversed -> Color(0xFFFF7A84)
    isMax -> Color.White
    else -> Color.White
  }
  val rankNumColor = when {
    isReversed -> Color(0xFFFF2B38)
    isMax -> Color(0xFFFFE600)
    else -> Color.White
  }
  val bottomTextColor = when {
    isReversed -> Color.White
    else -> Color.Black
  }
  val borderCol = when {
    isReversed -> Color(0xFFFF1A24)
    isMax -> Color.White
    else -> Color.Black
  }

  val subtitleLabel = remember(link.name, link.role) {
    val cleanName = link.name.trim()
    val cleanRole = link.role.trim()
    when {
      cleanRole.isBlank() || cleanRole.equals("Companion", ignoreCase = true) || cleanRole.equals(cleanName, ignoreCase = true) -> cleanName
      else -> "$cleanName  //  $cleanRole"
    }
  }

  Box(
    modifier = modifier
      .fillMaxWidth()
      .heightIn(min = 74.dp)
      .graphicsLayer {
        alpha = enterProgress.coerceIn(0f, 1f)
        translationX = (1f - enterProgress) * -32f
        rotationZ = rowTilt
        scaleX = pressScale
        scaleY = pressScale
      }
      .clickable(
        interactionSource = interactionSource,
        indication = null,
        role = Role.Button,
        onClick = onClick
      )
      .minimumInteractiveComponentSize()
      .padding(vertical = 3.dp)
      .testTag("social_link_card_${link.id}")
  ) {
    // Hard black comic offset shadow + jagged strip
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .align(Alignment.CenterStart)
        .padding(start = 24.dp)
        .shadow(6.dp, jaggedShape)
        .clip(jaggedShape)
        .border(2.dp, borderCol, jaggedShape)
    ) {
      // Top black/red strip: Arcana name + huge slanted Rank on right
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .background(topBg)
          .padding(start = 28.dp, end = 16.dp, top = 4.dp, bottom = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        Row(
          modifier = Modifier.weight(1f),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          if (isMax) {
            Text(
              text = "ARCANA",
              style = TextStyle(
                fontFamily = LibreFranklinFontFamily,
                fontWeight = FontWeight.Black,
                fontStyle = FontStyle.Italic,
                fontSize = 10.sp,
                color = Color(0xFFFFE600)
              )
            )
          }
          Text(
            text = link.arcana,
            style = TextStyle(
              fontFamily = LibreFranklinFontFamily,
              fontWeight = FontWeight.Black,
              fontStyle = FontStyle.Italic,
              fontSize = 19.sp,
              letterSpacing = 0.2.sp,
              color = arcanaColor
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
        }

        Row(
          verticalAlignment = Alignment.Bottom,
          horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
          if (isReversed) {
            Text(
              text = "REV",
              style = TextStyle(
                fontFamily = LibreFranklinFontFamily,
                fontWeight = FontWeight.Black,
                fontStyle = FontStyle.Italic,
                fontSize = 11.sp,
                color = Color.White
              ),
              modifier = Modifier
                .padding(bottom = 5.dp)
                .background(Color(0xFFFF1A24))
                .padding(horizontal = 4.dp, vertical = 1.dp)
            )
          }
          if (isMax) {
            Text(
              text = "MAX",
              style = TextStyle(
                fontFamily = LibreFranklinFontFamily,
                fontWeight = FontWeight.Black,
                fontStyle = FontStyle.Italic,
                fontSize = 23.sp,
                color = rankNumColor
              )
            )
          } else {
            Text(
              text = "RANK",
              style = TextStyle(
                fontFamily = LibreFranklinFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontStyle = FontStyle.Italic,
                fontSize = 10.5.sp,
                color = Color(0xFFD6D6DE)
              ),
              modifier = Modifier.padding(bottom = 4.dp)
            )
            Text(
              text = "${link.rankInt}",
              style = TextStyle(
                fontFamily = LibreFranklinFontFamily,
                fontWeight = FontWeight.Black,
                fontStyle = FontStyle.Italic,
                fontSize = 25.sp,
                lineHeight = 25.sp,
                color = rankNumColor
              )
            )
          }
        }
      }

      // Sharp comic black divider
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(2.dp)
          .background(Color.Black)
      )

      // Bottom white/mint strip: Companion Name (Arsenal regular P5 font)
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .background(bottomBg)
          .padding(start = 28.dp, end = 16.dp, top = 4.dp, bottom = 5.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = subtitleLabel,
          style = TextStyle(
            fontFamily = ArsenalFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 14.5.sp,
            color = bottomTextColor
          ),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
      }
    }

    // Tilted crisp white-bordered Tarot Roman numeral badge on left edge
    ArcanaRomanBadgeCard(
      arcanaName = link.arcana,
      isMax = isMax,
      isReversed = isReversed,
      modifier = Modifier
        .align(Alignment.CenterStart)
        .offset(x = 3.dp)
        .zIndex(1f)
        .graphicsLayer {
          rotationZ = cardTiltZ
          shadowElevation = 10f
        }
    )
  }
}

@Composable
private fun P3SocialLinkRowCard(
  link: SocialLink,
  enterProgress: Float,
  pressScale: Float,
  interactionSource: MutableInteractionSource,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val isMax = link.rankInt >= 10
  val isReversed = link.reversed
  val density = LocalDensity.current
  val skewPx = remember(density) { with(density) { 10.dp.toPx() } }
  val barShape = remember(skewPx) { rememberSlantedBarShape(skewPx) }

  val cardTiltZ by animateFloatAsState(
    targetValue = if (isReversed) 171f else -9f,
    animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessLow),
    label = "row_card_tilt"
  )

  val topBg: Color
  val bottomBg: Color
  val topTextColor: Color
  val rankLabelColor: Color
  val bottomTextColor: Color
  val outerBorderColor: Color
  val dividerColor: Color

  when {
    isReversed -> {
      topBg = Color(0xFF280005)
      bottomBg = Color(0xFFB91C1C)
      topTextColor = Color.White
      rankLabelColor = Color(0xFFFF8A93)
      bottomTextColor = Color.White
      outerBorderColor = Color(0xFFFF1A24)
      dividerColor = Color(0xFF0A0002)
    }
    isMax -> {
      topBg = Color.White
      bottomBg = Color.White
      topTextColor = Color(0xFF0A101E)
      rankLabelColor = Color(0xFF0A101E)
      bottomTextColor = Color(0xFF0A101E)
      outerBorderColor = Color(0xFFE61E2A)
      dividerColor = Color(0xFF0A101E)
    }
    else -> {
      topBg = Color(0xFF03103D)
      bottomBg = Color(0xFF00D6FF)
      topTextColor = Color.White
      rankLabelColor = Color.White
      bottomTextColor = Color(0xFF020D29)
      outerBorderColor = Color(0xFF010B28)
      dividerColor = Color(0xFF010B28)
    }
  }

  val subtitleLabel = remember(link.name, link.role) {
    val cleanName = link.name.trim()
    val cleanRole = link.role.trim()
    when {
      cleanRole.isBlank() || cleanRole.equals("Companion", ignoreCase = true) -> cleanName
      cleanRole.equals(cleanName, ignoreCase = true) -> cleanName
      else -> "$cleanName · $cleanRole"
    }
  }

  Box(
    modifier = modifier
      .fillMaxWidth()
      .heightIn(min = 72.dp)
      .graphicsLayer {
        alpha = enterProgress.coerceIn(0f, 1f)
        translationX = (1f - enterProgress) * -28f
        scaleX = pressScale
        scaleY = pressScale
      }
      .clickable(
        interactionSource = interactionSource,
        indication = null,
        role = Role.Button,
        onClick = onClick
      )
      .minimumInteractiveComponentSize()
      .padding(vertical = 2.dp)
      .testTag("social_link_card_${link.id}")
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .align(Alignment.CenterStart)
        .padding(start = 22.dp)
        .shadow(4.dp, barShape)
        .clip(barShape)
        .border(
          width = if (isMax || isReversed) 2.2.dp else 1.8.dp,
          color = outerBorderColor,
          shape = barShape
        )
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .background(topBg)
          .padding(start = 32.dp, end = 16.dp, top = 5.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        Text(
          text = link.arcana,
          style = TextStyle(
            fontFamily = PlayfairFontFamily,
            fontWeight = FontWeight.Bold,
            fontStyle = FontStyle.Italic,
            fontSize = 20.sp,
            color = topTextColor
          ),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f)
        )

        Spacer(modifier = Modifier.width(6.dp))

        if (isReversed) {
          Box(
            modifier = Modifier
              .padding(end = 6.dp)
              .clip(RoundedCornerShape(2.dp))
              .background(Color(0xFFFF1A24))
              .padding(horizontal = 5.dp, vertical = 1.dp)
          ) {
            Text(
              text = "REV",
              style = TextStyle(
                fontFamily = AntonFontFamily,
                fontStyle = FontStyle.Italic,
                fontSize = 11.sp,
                color = Color.White
              )
            )
          }
        }

        if (isMax) {
          Text(
            text = "MAX",
            style = TextStyle(
              fontFamily = AntonFontFamily,
              fontStyle = FontStyle.Italic,
              fontSize = 25.sp,
              letterSpacing = (-0.5).sp,
              color = rankLabelColor
            )
          )
        } else {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
              text = "RANK",
              style = TextStyle(
                fontFamily = PlusJakartaFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 10.sp,
                letterSpacing = 0.5.sp,
                color = rankLabelColor
              ),
              modifier = Modifier.padding(top = 4.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = "${link.rankInt}",
              style = TextStyle(
                fontFamily = AntonFontFamily,
                fontStyle = FontStyle.Italic,
                fontSize = 25.sp,
                color = rankLabelColor
              )
            )
          }
        }
      }

      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(1.5.dp)
          .background(dividerColor)
      )

      Box(
        modifier = Modifier
          .fillMaxWidth()
          .background(bottomBg)
          .padding(start = 34.dp, end = 14.dp, top = 3.dp, bottom = 4.dp),
        contentAlignment = Alignment.Center
      ) {
        Text(
          text = subtitleLabel,
          style = TextStyle(
            fontFamily = PlayfairFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 13.5.sp,
            color = bottomTextColor
          ),
          textAlign = TextAlign.Center,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
      }
    }

    ArcanaRomanBadgeCard(
      arcanaName = link.arcana,
      isMax = isMax,
      isReversed = isReversed,
      modifier = Modifier
        .align(Alignment.CenterStart)
        .offset(x = 3.dp)
        .zIndex(1f)
        .graphicsLayer {
          rotationZ = cardTiltZ
          shadowElevation = 10f
        }
    )
  }
}
