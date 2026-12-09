package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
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
import com.example.ui.theme.AntonFontFamily
import com.example.ui.theme.LocalPersonaPalette
import com.example.ui.theme.P4Accent
import com.example.ui.theme.P4AccentDark
import com.example.ui.theme.P4Ink
import com.example.ui.theme.P5Gold
import com.example.ui.theme.PlayfairFontFamily
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun SocialStatsChartCard(
  themeMode: PersonaThemeMode,
  statsMap: Map<String, SocialStat>,
  modifier: Modifier = Modifier
) {
  val palette = LocalPersonaPalette.current
  val textMeasurer = rememberTextMeasurer()
  val shape = RoundedCornerShape(4.dp)

  Box(
    modifier = modifier
      .fillMaxWidth()
      .clip(shape)
      .background(palette.cardBackground)
      .border(2.dp, palette.borderColor, shape)
      .padding(10.dp),
    contentAlignment = Alignment.Center
  ) {
    Canvas(
      modifier = Modifier
        .fillMaxWidth()
        .height(250.dp)
    ) {
      val w = size.width
      val h = size.height

      when (themeMode) {
        PersonaThemeMode.P3 -> {
          val courage = (statsMap["Courage"]?.rankInt ?: 1).coerceIn(1, 6)
          val charm = (statsMap["Charm"]?.rankInt ?: 1).coerceIn(1, 6)
          val academics = (statsMap["Academics"]?.rankInt ?: 1).coerceIn(1, 6)

          val r = (minOf(w, h) * 0.22f)
          val topCenter = Offset(w * 0.50f, h * 0.31f)
          val leftCenter = Offset(w * 0.32f, h * 0.67f)
          val rightCenter = Offset(w * 0.68f, h * 0.67f)

          val circles = listOf(
            Triple(topCenter, Color(0xA600E6FF) to Color.White, "Charm" to charm),
            Triple(leftCenter, Color(0x9900A0F5) to Color(0xFF00F0FF), "Courage" to courage),
            Triple(rightCenter, Color(0xA6005FD2) to Color(0xFF38A8FF), "Academics" to academics)
          )

          circles.forEach { (center, colors, _) ->
            drawCircle(color = colors.first, radius = r, center = center)
            drawCircle(color = colors.second, radius = r, center = center, style = Stroke(width = 2.5.dp.toPx()))
          }

          val cx = w * 0.50f
          val cy = h * 0.55f
          val poly = Path().apply {
            moveTo(cx + (topCenter.x - cx) * (charm / 6f), cy + (topCenter.y - cy) * (charm / 6f))
            lineTo(cx + (leftCenter.x - cx) * (courage / 6f), cy + (leftCenter.y - cy) * (courage / 6f))
            lineTo(cx + (rightCenter.x - cx) * (academics / 6f), cy + (rightCenter.y - cy) * (academics / 6f))
            close()
          }
          drawPath(poly, color = Color.White.copy(alpha = 0.88f))
          drawPath(poly, color = Color.White, style = Stroke(width = 2.dp.toPx()))

          circles.forEach { (center, _, labelPair) ->
            val rankRes = textMeasurer.measure(
              text = "${labelPair.second}",
              style = TextStyle(
                fontFamily = AntonFontFamily,
                fontStyle = FontStyle.Italic,
                fontSize = 22.sp,
                color = Color.White
              )
            )
            drawText(
              rankRes,
              topLeft = Offset(center.x - rankRes.size.width / 2f, center.y - rankRes.size.height / 2f - 8.dp.toPx())
            )
            val lblRes = textMeasurer.measure(
              text = labelPair.first.uppercase(),
              style = TextStyle(
                fontFamily = AntonFontFamily,
                fontSize = 11.sp,
                letterSpacing = 0.8.sp,
                color = Color.White
              )
            )
            drawText(
              lblRes,
              topLeft = Offset(center.x - lblRes.size.width / 2f, center.y + 8.dp.toPx())
            )
          }
        }

        PersonaThemeMode.P4 -> {
          val defs = SocialStatsCatalog.p4Stats
          val cx = w / 2f
          val cy = h / 2f + 6.dp.toPx()
          val outerR = minOf(w, h) * 0.34f

          val outerPath = Path()
          for (i in 0 until 5) {
            val angle = -PI / 2 + (i * 2.0 * PI / 5)
            val x = cx + (cos(angle) * outerR).toFloat()
            val y = cy + (sin(angle) * outerR).toFloat()
            if (i == 0) outerPath.moveTo(x, y) else outerPath.lineTo(x, y)
          }
          outerPath.close()
          drawPath(outerPath, color = P4Accent, style = Stroke(width = 2.5.dp.toPx()))

          for (i in 0 until 5) {
            val angle = -PI / 2 + (i * 2.0 * PI / 5)
            val x = cx + (cos(angle) * (outerR * 0.76f)).toFloat()
            val y = cy + (sin(angle) * (outerR * 0.76f)).toFloat()
            drawLine(P4Ink, Offset(cx, cy), Offset(x, y), strokeWidth = 2.dp.toPx())
            for (step in 1..5) {
              val dotR = (step / 5f) * (outerR * 0.76f)
              val dx = cx + (cos(angle) * dotR).toFloat()
              val dy = cy + (sin(angle) * dotR).toFloat()
              drawCircle(P4Ink, radius = if (step == 5) 3.dp.toPx() else 2.dp.toPx(), center = Offset(dx, dy))
            }
          }
          drawCircle(P4Ink, radius = 4.dp.toPx(), center = Offset(cx, cy))

          val fillPath = Path()
          defs.forEachIndexed { i, def ->
            val rank = (statsMap[def.name]?.rankInt ?: 1).coerceIn(1, 5)
            val r = (rank / 5f) * (outerR * 0.76f)
            val angle = -PI / 2 + (i * 2.0 * PI / 5)
            val x = cx + (cos(angle) * r).toFloat()
            val y = cy + (sin(angle) * r).toFloat()
            if (i == 0) fillPath.moveTo(x, y) else fillPath.lineTo(x, y)
          }
          fillPath.close()
          drawPath(fillPath, color = P4Accent.copy(alpha = 0.45f))
          drawPath(fillPath, color = P4Ink, style = Stroke(width = 2.5.dp.toPx()))

          val sunR = 33.dp.toPx()
          defs.forEachIndexed { i, def ->
            val rank = (statsMap[def.name]?.rankInt ?: 1).coerceIn(1, 5)
            val title = def.titles.getOrElse(rank - 1) { "Basic" }
            val angle = -PI / 2 + (i * 2.0 * PI / 5)
            val sx = cx + (cos(angle) * outerR).toFloat()
            val sy = cy + (sin(angle) * outerR).toFloat()

            drawCircle(color = P4Accent, radius = sunR, center = Offset(sx, sy))
            drawCircle(color = P4AccentDark, radius = sunR, center = Offset(sx, sy), style = Stroke(width = 1.5.dp.toPx()))

            val kRes = textMeasurer.measure(
              text = def.name,
              style = TextStyle(fontFamily = PlayfairFontFamily, fontWeight = FontWeight.Bold, fontSize = 10.sp, color = P4Ink),
              maxLines = 1
            )
            drawText(kRes, topLeft = Offset(sx - kRes.size.width / 2f, sy - kRes.size.height))

            val tRes = textMeasurer.measure(
              text = title,
              style = TextStyle(fontFamily = PlayfairFontFamily, fontStyle = FontStyle.Italic, fontSize = 10.sp, color = Color.White),
              maxLines = 1
            )
            drawText(tRes, topLeft = Offset(sx - tRes.size.width / 2f, sy + 2.dp.toPx()))
          }
        }

        PersonaThemeMode.P5 -> {
          val defs = SocialStatsCatalog.p5Stats
          val cx = w / 2f
          val cy = h / 2f + 4.dp.toPx()
          val outerR = minOf(w, h) * 0.34f

          for (lvl in 1..5) {
            val r = (lvl / 5f) * outerR
            val ringPath = Path()
            for (i in 0 until 5) {
              val angle = -PI / 2 + (i * 2.0 * PI / 5)
              val x = cx + (cos(angle) * r).toFloat()
              val y = cy + (sin(angle) * r).toFloat()
              if (i == 0) ringPath.moveTo(x, y) else ringPath.lineTo(x, y)
            }
            ringPath.close()
            drawPath(ringPath, color = Color.White.copy(alpha = 0.22f), style = Stroke(width = 1.dp.toPx()))
          }

          val statPath = Path()
          defs.forEachIndexed { i, def ->
            val rank = (statsMap[def.name]?.rankInt ?: 1).coerceIn(1, 5)
            val r = (rank / 5f) * outerR
            val angle = -PI / 2 + (i * 2.0 * PI / 5)
            val x = cx + (cos(angle) * r).toFloat()
            val y = cy + (sin(angle) * r).toFloat()
            if (i == 0) statPath.moveTo(x, y) else statPath.lineTo(x, y)
          }
          statPath.close()
          drawPath(statPath, color = P5Gold.copy(alpha = 0.92f))
          drawPath(statPath, color = Color.White, style = Stroke(width = 2.5.dp.toPx()))

          defs.forEachIndexed { i, def ->
            val rank = (statsMap[def.name]?.rankInt ?: 1).coerceIn(1, 5)
            val title = def.titles.getOrElse(rank - 1) { "" }
            val angle = -PI / 2 + (i * 2.0 * PI / 5)
            val lx = cx + (cos(angle) * (outerR + 24.dp.toPx())).toFloat()
            val ly = cy + (sin(angle) * (outerR + 20.dp.toPx())).toFloat()

            val kRes = textMeasurer.measure(
              text = "${def.name.uppercase()} $rank",
              style = TextStyle(fontFamily = AntonFontFamily, fontStyle = FontStyle.Italic, fontSize = 11.sp, color = Color.White),
              maxLines = 1
            )
            drawText(kRes, topLeft = Offset(lx - kRes.size.width / 2f, ly - kRes.size.height / 2f - 5.dp.toPx()))

            val tRes = textMeasurer.measure(
              text = title,
              style = TextStyle(fontSize = 9.sp, fontWeight = FontWeight.Bold, color = P5Gold),
              maxLines = 1
            )
            drawText(tRes, topLeft = Offset(lx - tRes.size.width / 2f, ly + 4.dp.toPx()))
          }
        }
      }
    }
  }
}
