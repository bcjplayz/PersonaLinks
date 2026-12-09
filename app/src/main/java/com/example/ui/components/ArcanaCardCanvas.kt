package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ARCANAS
import com.example.model.PersonaThemeMode
import com.example.ui.theme.AntonFontFamily
import com.example.ui.theme.LocalPersonaPalette
import com.example.ui.theme.PlayfairFontFamily
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun ArcanaCardCanvas(
  arcanaName: String,
  modifier: Modifier = Modifier,
  borderWidth: Dp = 2.dp,
  cornerRadius: Dp = 4.dp,
  compact: Boolean = false
) {
  val palette = LocalPersonaPalette.current
  val textMeasurer = rememberTextMeasurer()
  val arcana = ARCANAS.firstOrNull { it.name.equals(arcanaName.trim(), ignoreCase = true) } ?: ARCANAS[0]

  val cardBgColors = when (palette.mode) {
    PersonaThemeMode.P3 -> listOf(Color(0xFF042646), Color(0xFF011324))
    PersonaThemeMode.P4 -> listOf(Color(0xFFFFEA8A), Color(0xFFFFC107))
    PersonaThemeMode.P5 -> listOf(Color(0xFF1A090C), Color(0xFF09090B))
  }
  val frameColor = when (palette.mode) {
    PersonaThemeMode.P3 -> Color(0xFF00F0FF)
    PersonaThemeMode.P4 -> Color(0xFF2B2318)
    PersonaThemeMode.P5 -> Color(0xFFE60012)
  }
  val emblemColor = when (palette.mode) {
    PersonaThemeMode.P3 -> Color(0xFF8BF7FF)
    PersonaThemeMode.P4 -> Color(0xFF2B2318)
    PersonaThemeMode.P5 -> Color(0xFFF5F5F5)
  }
  val titleColor = when (palette.mode) {
    PersonaThemeMode.P3 -> Color.White
    PersonaThemeMode.P4 -> Color(0xFF2B2318)
    PersonaThemeMode.P5 -> Color.White
  }

  val shape = RoundedCornerShape(cornerRadius)
  Canvas(
    modifier = modifier
      .clip(shape)
      .border(borderWidth, palette.borderColor, shape)
  ) {
    val w = size.width
    val h = size.height
    drawRect(brush = Brush.verticalGradient(cardBgColors))

    // Inner filigree frame
    val inset = (w * 0.08f).coerceAtLeast(2f)
    drawRoundRect(
      color = frameColor.copy(alpha = 0.85f),
      topLeft = Offset(inset, inset),
      size = Size(w - inset * 2, h - inset * 2),
      cornerRadius = CornerRadius(inset, inset),
      style = Stroke(width = if (compact) 1.2f else 2f)
    )

    // Corner diamonds
    val cornerOffset = inset * 1.9f
    val diamondSize = if (compact) 2.5f else 4.5f
    listOf(
      Offset(cornerOffset, cornerOffset),
      Offset(w - cornerOffset, cornerOffset),
      Offset(cornerOffset, h - cornerOffset),
      Offset(w - cornerOffset, h - cornerOffset)
    ).forEach { pt ->
      drawDiamond(pt, diamondSize, frameColor.copy(alpha = 0.8f))
    }

    // Center Arcana Emblem
    val center = Offset(w / 2f, h * 0.48f)
    val emblemRadius = (w * 0.27f).coerceAtLeast(6f)
    drawArcanaEmblem(
      symbolIndex = arcana.symbolIndex,
      center = center,
      radius = emblemRadius,
      primary = frameColor,
      secondary = emblemColor,
      compact = compact
    )

    // Roman numeral at top
    drawCenteredText(
      textMeasurer = textMeasurer,
      text = arcana.roman,
      center = Offset(w / 2f, h * (if (compact) 0.21f else 0.17f)),
      style = TextStyle(
        fontFamily = PlayfairFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = if (compact) 9.sp else 14.sp,
        color = titleColor
      )
    )

    // Arcana Name at bottom (only if not tiny thumbnail)
    if (!compact) {
      drawCenteredText(
        textMeasurer = textMeasurer,
        text = arcana.name.uppercase(),
        center = Offset(w / 2f, h * 0.83f),
        style = TextStyle(
          fontFamily = AntonFontFamily,
          fontSize = (w * 0.095f).coerceIn(9f, 13f).sp,
          letterSpacing = 0.8.sp,
          color = frameColor
        )
      )
    }
  }
}

private fun DrawScope.drawDiamond(center: Offset, r: Float, color: Color) {
  val path = Path().apply {
    moveTo(center.x, center.y - r)
    lineTo(center.x + r, center.y)
    lineTo(center.x, center.y + r)
    lineTo(center.x - r, center.y)
    close()
  }
  drawPath(path, color)
}

private fun DrawScope.drawCenteredText(
  textMeasurer: TextMeasurer,
  text: String,
  center: Offset,
  style: TextStyle
) {
  val measured = textMeasurer.measure(text = text, style = style, maxLines = 1)
  drawText(
    textLayoutResult = measured,
    topLeft = Offset(
      x = center.x - measured.size.width / 2f,
      y = center.y - measured.size.height / 2f
    )
  )
}

private fun DrawScope.drawArcanaEmblem(
  symbolIndex: Int,
  center: Offset,
  radius: Float,
  primary: Color,
  secondary: Color,
  compact: Boolean
) {
  val strokeW = if (compact) 1.4f else 2.2f
  // Outer celestial halo ring
  drawCircle(
    color = primary.copy(alpha = 0.35f),
    radius = radius * 1.15f,
    center = center,
    style = Stroke(width = strokeW * 0.7f)
  )

  when (symbolIndex % 8) {
    0 -> { // Fool / World / Tower: Radiant eight-pointed star + mask diamond
      drawStarBurst(center, radius, radius * 0.42f, 8, primary, strokeW)
      drawCircle(color = secondary, radius = radius * 0.22f, center = center)
    }
    1 -> { // Magician / Hermit / Sun: Flame / Lantern triangle & sun rays
      drawStarBurst(center, radius * 1.05f, radius * 0.55f, 12, primary.copy(alpha = 0.75f), strokeW * 0.8f)
      drawPolygon(center, radius * 0.68f, 3, -PI / 2, secondary, strokeW)
      drawCircle(color = primary, radius = radius * 0.18f, center = center)
    }
    2 -> { // Priestess / Fortune / Moon: Crescent Moon & Eye
      drawCircle(color = secondary, radius = radius * 0.78f, center = center, style = Stroke(width = strokeW))
      drawCircle(
        color = primary,
        radius = radius * 0.52f,
        center = Offset(center.x - radius * 0.14f, center.y),
        style = Stroke(width = strokeW)
      )
      drawDiamond(Offset(center.x + radius * 0.16f, center.y), radius * 0.24f, secondary)
    }
    3 -> { // Empress / Strength / Judgement: Crown / Wings & Infinity
      drawPolygon(center, radius * 0.85f, 6, 0.0, primary, strokeW)
      drawStarBurst(center, radius * 0.65f, radius * 0.25f, 6, secondary, strokeW)
    }
    4 -> { // Emperor / Hanged Man / Aeon: Upright Cross & Diamond Crest
      drawLine(primary, Offset(center.x, center.y - radius), Offset(center.x, center.y + radius), strokeW * 1.2f)
      drawLine(primary, Offset(center.x - radius * 0.78f, center.y - radius * 0.2f), Offset(center.x + radius * 0.78f, center.y - radius * 0.2f), strokeW * 1.2f)
      drawDiamond(center, radius * 0.42f, secondary)
    }
    5 -> { // Hierophant / Death / World: Concentric Seal & Twin Keys
      drawCircle(color = primary, radius = radius * 0.88f, center = center, style = Stroke(width = strokeW))
      drawPolygon(center, radius * 0.72f, 4, PI / 4, secondary, strokeW)
      drawCircle(color = primary, radius = radius * 0.24f, center = center)
    }
    6 -> { // Lovers / Temperance / Faith: Overlapping Twin Circles / Chalice
      drawCircle(
        color = primary,
        radius = radius * 0.54f,
        center = Offset(center.x - radius * 0.28f, center.y),
        style = Stroke(width = strokeW)
      )
      drawCircle(
        color = secondary,
        radius = radius * 0.54f,
        center = Offset(center.x + radius * 0.28f, center.y),
        style = Stroke(width = strokeW)
      )
      drawDiamond(center, radius * 0.22f, primary)
    }
    else -> { // Chariot / Justice / Devil / Star / Councillor: Scales & Pentagram Star
      drawStarBurst(center, radius * 0.96f, radius * 0.38f, 5, primary, strokeW)
      drawCircle(color = secondary, radius = radius * 0.42f, center = center, style = Stroke(width = strokeW))
    }
  }
}

private fun DrawScope.drawStarBurst(
  center: Offset,
  outerR: Float,
  innerR: Float,
  points: Int,
  color: Color,
  strokeW: Float
) {
  val path = Path()
  val step = PI / points
  for (i in 0 until points * 2) {
    val r = if (i % 2 == 0) outerR else innerR
    val angle = -PI / 2 + i * step
    val x = center.x + (cos(angle) * r).toFloat()
    val y = center.y + (sin(angle) * r).toFloat()
    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
  }
  path.close()
  drawPath(path, color = color, style = Stroke(width = strokeW))
}

private fun DrawScope.drawPolygon(
  center: Offset,
  radius: Float,
  sides: Int,
  rotationRad: Double,
  color: Color,
  strokeW: Float
) {
  val path = Path()
  for (i in 0 until sides) {
    val angle = rotationRad + (i * 2.0 * PI / sides)
    val x = center.x + (cos(angle) * radius).toFloat()
    val y = center.y + (sin(angle) * radius).toFloat()
    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
  }
  path.close()
  drawPath(path, color = color, style = Stroke(width = strokeW))
}
