package com.example.ui.components

import android.content.Context
import android.graphics.BitmapFactory
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.ARCANAS
import com.example.model.PersonaThemeMode
import com.example.ui.theme.CosmeticaFontFamily
import com.example.ui.theme.LocalPersonaPalette
import kotlin.math.max
import kotlin.math.roundToInt

private object TarotSpriteSheetCache {
  @Volatile private var p3Sheet: ImageBitmap? = null
  @Volatile private var p5Sheet: ImageBitmap? = null

  fun getSheet(context: Context, isP5: Boolean): ImageBitmap? {
    val existing = if (isP5) p5Sheet else p3Sheet
    if (existing != null) return existing
    synchronized(this) {
      val doubleCheck = if (isP5) p5Sheet else p3Sheet
      if (doubleCheck != null) return doubleCheck
      return try {
        val resId = if (isP5) R.drawable.tarot_p5 else R.drawable.tarot_p3
        val boundsOpts = BitmapFactory.Options().apply {
          inJustDecodeBounds = true
          inScaled = false
        }
        BitmapFactory.decodeResource(context.resources, resId, boundsOpts)
        var sampleSize = 1
        val maxSide = max(boundsOpts.outWidth, boundsOpts.outHeight)
        while (maxSide / sampleSize > 1536) {
          sampleSize *= 2
        }
        val decodeOpts = BitmapFactory.Options().apply {
          inScaled = false
          inSampleSize = sampleSize
        }
        val decodedBitmap = BitmapFactory.decodeResource(context.resources, resId, decodeOpts) ?: return null
        val decoded = decodedBitmap.asImageBitmap()
        if (isP5) p5Sheet = decoded else p3Sheet = decoded
        decoded
      } catch (_: Throwable) {
        null
      }
    }
  }
}

@Composable
fun ArcanaCardCanvas(
  arcanaName: String,
  modifier: Modifier = Modifier,
  borderWidth: Dp = 2.dp,
  cornerRadius: Dp = 4.dp,
  colorFilter: ColorFilter? = null,
  @Suppress("UNUSED_PARAMETER") compact: Boolean = false
) {
  val context = LocalContext.current
  val palette = LocalPersonaPalette.current
  val isP5 = palette.mode == PersonaThemeMode.P5
  val arcana = remember(arcanaName) {
    ARCANAS.firstOrNull { it.name.equals(arcanaName.trim(), ignoreCase = true) } ?: ARCANAS[0]
  }
  val useP5Sheet = isP5 && !arcana.name.equals("World", ignoreCase = true)
  val sheet = remember(useP5Sheet) {
    TarotSpriteSheetCache.getSheet(context.applicationContext, useP5Sheet)
  }
  val textMeasurer = rememberTextMeasurer()
  val fallbackLayout = remember(arcana.roman, sheet == null, textMeasurer) {
    if (sheet != null) null else {
      textMeasurer.measure(
        text = arcana.roman,
        style = TextStyle(
          fontFamily = CosmeticaFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 20.sp,
          color = Color.White
        ),
        maxLines = 1
      )
    }
  }

  val shape = RoundedCornerShape(cornerRadius)
  Canvas(
    modifier = modifier
      .clip(shape)
      .border(borderWidth, palette.borderColor, shape)
  ) {
    if (size.width <= 1f || size.height <= 1f) {
      return@Canvas
    }
    if (sheet == null || sheet.width <= 0 || sheet.height <= 0) {
      drawRect(color = if (isP5) Color(0xFF1A1014) else Color(0xFF041438))
      fallbackLayout?.let { layout ->
        drawText(
          textLayoutResult = layout,
          topLeft = Offset(
            (size.width - layout.size.width) * 0.5f,
            (size.height - layout.size.height) * 0.5f
          )
        )
      }
      return@Canvas
    }
    val cols = if (useP5Sheet) 7 else 5
    val rows = if (useP5Sheet) 3 else 5
    val cellW = sheet.width.toFloat() / cols
    val cellH = sheet.height.toFloat() / rows

    val col = (if (useP5Sheet) arcana.p5Col else arcana.p3Col).coerceIn(0, cols - 1)
    val row = (if (useP5Sheet) arcana.p5Row else arcana.p3Row).coerceIn(0, rows - 1)

    val trimX = (cellW * 0.015f).roundToInt().coerceAtLeast(1)
    val srcYTrim = (cellH * 0.012f).roundToInt().coerceAtLeast(1)

    val srcX = ((col * cellW).roundToInt() + trimX).coerceIn(0, (sheet.width - 1).coerceAtLeast(0))
    val srcY = ((row * cellH).roundToInt() + srcYTrim).coerceIn(0, (sheet.height - 1).coerceAtLeast(0))
    val srcW = (cellW.roundToInt() - trimX * 2).coerceIn(1, (sheet.width - srcX).coerceAtLeast(1))
    val srcH = (cellH.roundToInt() - srcYTrim * 2).coerceIn(1, (sheet.height - srcY).coerceAtLeast(1))

    drawImage(
      image = sheet,
      srcOffset = IntOffset(srcX, srcY),
      srcSize = IntSize(srcW, srcH),
      dstOffset = IntOffset.Zero,
      dstSize = IntSize(
        width = size.width.roundToInt().coerceAtLeast(1),
        height = size.height.roundToInt().coerceAtLeast(1)
      ),
      filterQuality = FilterQuality.High,
      colorFilter = colorFilter
    )
  }
}
