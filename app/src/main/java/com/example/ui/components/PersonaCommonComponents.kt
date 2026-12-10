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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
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
import com.example.ui.theme.LocalPersonaPalette
import com.example.ui.theme.P3Accent
import com.example.ui.theme.P4Accent
import com.example.ui.theme.P4Ink
import com.example.ui.theme.P5Accent
import com.example.ui.theme.PlayfairFontFamily
import com.example.ui.theme.PlusJakartaFontFamily
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun P3RListBackdrop(
  modifier: Modifier = Modifier,
  content: @Composable BoxScope.() -> Unit
) {
  val palette = LocalPersonaPalette.current
  val textMeasurer = rememberTextMeasurer()

  val infinite = rememberInfiniteTransition(label = "p3r_list_motion")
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

  Box(modifier = modifier.fillMaxSize()) {
    if (palette.mode == PersonaThemeMode.P3) {
      Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val floatY = sin(driftPhase * 2.0 * PI).toFloat() * 10.dp.toPx()
        val floatX = sin((driftPhase + 0.25f) * 2.0 * PI).toFloat() * 6.dp.toPx()

        drawRect(
          brush = Brush.linearGradient(
            colors = listOf(
              Color(0xFF009AE8),
              Color(0xFF0055CE),
              Color(0xFF002488),
              Color(0xFF00145C)
            ),
            start = Offset(0f, 0f),
            end = Offset(w, h)
          )
        )

        // Breathing cyan surface glare at top-left
        drawRect(
          brush = Brush.radialGradient(
            colors = listOf(
              Color(0x7026F2FF).copy(alpha = 0.36f + 0.14f * pulsePhase),
              Color.Transparent
            ),
            center = Offset(w * 0.14f + floatX, h * 0.06f),
            radius = size.maxDimension * 0.56f
          )
        )

        // Floating angled royal blue shard behind LIST header
        val topShard = Path().apply {
          moveTo(w * 0.18f + floatX * 0.5f, h * 0.04f + floatY * 0.4f)
          lineTo(w * 0.34f + floatX * 0.5f, h * 0.12f + floatY * 0.4f)
          lineTo(w * 0.24f + floatX * 0.5f, h * 0.25f + floatY * 0.4f)
          lineTo(w * 0.08f + floatX * 0.5f, h * 0.16f + floatY * 0.4f)
          close()
        }
        drawPath(topShard, color = Color(0xFF0020A6).copy(alpha = 0.72f))

        // White angular speed slash behind left list stack (matching P3R LIST screen)
        val leftSlash = Path().apply {
          moveTo(w * 0.42f, h * 0.36f)
          lineTo(w * 0.14f, h * 0.96f)
          lineTo(0f, h * 0.96f)
          lineTo(0f, h * 0.78f)
          close()
        }
        drawPath(leftSlash, color = Color.White.copy(alpha = 0.16f))

        // Diagonal drifting aqua prism streak across background
        val midPrism = Path().apply {
          moveTo(w * 0.62f + floatX, h * 0.10f - floatY * 0.5f)
          lineTo(w * 0.78f + floatX, h * 0.17f - floatY * 0.5f)
          lineTo(w * 0.58f + floatX, h * 0.54f - floatY * 0.5f)
          lineTo(w * 0.44f + floatX, h * 0.47f - floatY * 0.5f)
          close()
        }
        drawPath(midPrism, color = P3Accent.copy(alpha = 0.09f + 0.04f * pulsePhase))

        // Diagonal white/ice ribbon along lower-right edge with "SOCIAL LINK" watermark
        val rightRibbon = Path().apply {
          moveTo(w * 1.05f, h * 0.18f)
          lineTo(w * 1.05f, h * 0.52f)
          lineTo(w * 0.62f, h * 0.96f)
          lineTo(w * 0.46f, h * 0.80f)
          close()
        }
        drawPath(rightRibbon, color = Color(0x28D4F6FF))

        val watermark = textMeasurer.measure(
          text = "SOCIAL LINK",
          style = TextStyle(
            fontFamily = AntonFontFamily,
            fontSize = (minOf(w, h) * 0.082f / density).sp,
            letterSpacing = 1.5.sp,
            color = Color.White.copy(alpha = 0.20f)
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

        // Subtle cyan water-caustic rings
        drawCircle(
          color = P3Accent.copy(alpha = 0.11f + 0.05f * pulsePhase),
          radius = size.minDimension * (0.33f + 0.02f * pulsePhase),
          center = Offset(w * 0.72f, h * 0.68f + floatY * 0.3f),
          style = Stroke(width = 1.5.dp.toPx())
        )
      }
    } else {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(palette.appBackgroundBrush)
      )
    }

    content()
  }
}

@Composable
fun PersonaSectionHeader(
  title: String,
  subtitle: String,
  modifier: Modifier = Modifier
) {
  val palette = LocalPersonaPalette.current
  Row(
    modifier = modifier
      .fillMaxWidth()
      .padding(bottom = 6.dp),
    verticalAlignment = Alignment.Bottom,
    horizontalArrangement = Arrangement.spacedBy(10.dp)
  ) {
    when (palette.mode) {
      PersonaThemeMode.P3 -> {
        Text(
          text = title.uppercase(),
          style = MaterialTheme.typography.displayMedium.copy(
            fontFamily = AntonFontFamily,
            fontStyle = FontStyle.Italic,
            fontSize = 36.sp,
            color = Color.White,
            shadow = Shadow(
              color = Color(0xCC001858),
              offset = Offset(4f, 4f),
              blurRadius = 6f
            )
          )
        )
      }
      PersonaThemeMode.P4 -> {
        Text(
          text = title.uppercase(),
          style = MaterialTheme.typography.displayMedium.copy(
            fontFamily = AntonFontFamily,
            fontSize = 34.sp,
            color = palette.textMain
          )
        )
      }
      PersonaThemeMode.P5 -> {
        Box(
          modifier = Modifier
            .graphicsLayer { rotationZ = -1.5f }
            .background(palette.accentMain)
            .border(2.dp, Color.White)
            .padding(horizontal = 12.dp, vertical = 2.dp)
        ) {
          Text(
            text = title.uppercase(),
            style = MaterialTheme.typography.displayMedium.copy(
              fontFamily = AntonFontFamily,
              fontSize = 30.sp,
              color = Color.White
            )
          )
        }
      }
    }

    if (subtitle.isNotBlank()) {
      Text(
        text = subtitle.uppercase(),
        style = MaterialTheme.typography.labelSmall.copy(
          color = palette.textMuted,
          fontWeight = FontWeight.ExtraBold,
          fontSize = 12.sp
        ),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.padding(bottom = 5.dp)
      )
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
    palette.mode == PersonaThemeMode.P4 -> P4Ink
    else -> Color(0xFF14131A)
  }
  val outerBorder = when {
    isReversed -> Color(0xFFFF1E2D)
    palette.mode == PersonaThemeMode.P3 -> Color(0xFFE6FAFF)
    palette.mode == PersonaThemeMode.P4 -> Color(0xFFFFE600)
    else -> Color.White
  }
  val innerBorder = when {
    isReversed -> Color(0xFFFF6B76).copy(alpha = 0.72f)
    palette.mode == PersonaThemeMode.P3 && isMax -> Color.White.copy(alpha = 0.65f)
    palette.mode == PersonaThemeMode.P3 -> Color(0xFF00D6FF).copy(alpha = 0.85f)
    palette.mode == PersonaThemeMode.P4 -> P4Accent.copy(alpha = 0.85f)
    else -> P5Accent.copy(alpha = 0.85f)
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
  val isMax = link.rankInt >= 10
  val isReversed = link.reversed
  val density = LocalDensity.current
  val skewPx = remember(density) { with(density) { 10.dp.toPx() } }
  val barShape = remember(skewPx) { rememberSlantedBarShape(skewPx) }

  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val pressScale by animateFloatAsState(
    targetValue = if (isPressed) 0.975f else 1f,
    animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMedium),
    label = "row_press_scale"
  )
  val cardTiltZ by animateFloatAsState(
    targetValue = if (isReversed) 171f else -9f,
    animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessLow),
    label = "row_card_tilt"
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
    palette.mode == PersonaThemeMode.P3 -> {
      if (isMax) {
        topBg = Color.White
        bottomBg = Color.White
        topTextColor = Color(0xFF0A101E)
        rankLabelColor = Color(0xFF0A101E)
        bottomTextColor = Color(0xFF0A101E)
        outerBorderColor = Color(0xFFE61E2A)
        dividerColor = Color(0xFF0A101E)
      } else {
        topBg = Color(0xFF03103D)
        bottomBg = Color(0xFF00D6FF)
        topTextColor = Color.White
        rankLabelColor = Color.White
        bottomTextColor = Color(0xFF020D29)
        outerBorderColor = Color(0xFF010B28)
        dividerColor = Color(0xFF010B28)
      }
    }
    palette.mode == PersonaThemeMode.P4 -> {
      topBg = if (isMax) P4Ink else Color(0xFFFFF8DF)
      bottomBg = P4Accent
      topTextColor = if (isMax) Color(0xFFFFE600) else P4Ink
      rankLabelColor = if (isMax) Color.White else P4Ink
      bottomTextColor = P4Ink
      outerBorderColor = P4Ink
      dividerColor = P4Ink
    }
    else -> {
      topBg = if (isMax) P5Accent else Color(0xFF14131A)
      bottomBg = if (isMax) Color.White else P5Accent
      topTextColor = Color.White
      rankLabelColor = if (isMax) Color(0xFFFFD700) else Color.White
      bottomTextColor = if (isMax) Color.Black else Color.White
      outerBorderColor = Color.White
      dividerColor = Color.Black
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
        val e = enterAnim.value
        alpha = e.coerceIn(0f, 1f)
        translationX = (1f - e) * -28f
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
    // Slanted 2-band P3R Social Link Bar
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .align(Alignment.CenterStart)
        .padding(start = 22.dp)
        .shadow(4.dp, barShape)
        .clip(barShape)
        .border(
          width = if ((isMax || isReversed) && palette.mode == PersonaThemeMode.P3) 2.2.dp else 1.8.dp,
          color = outerBorderColor,
          shape = barShape
        )
    ) {
      // Top band: Arcana name + optional REV badge + RANK / MAX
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

      // Crisp dark divider between top Arcana bar and lower Name/Role ribbon
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(1.5.dp)
          .background(dividerColor)
      )

      // Bottom ribbon: Companion Name & Role/Affiliation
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

    // Protruding tilted P3R Roman Numeral Card overlapping the left edge (flips 180° when Reversed)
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
