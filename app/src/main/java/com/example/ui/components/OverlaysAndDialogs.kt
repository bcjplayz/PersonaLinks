package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.ARCANAS
import com.example.model.DayPeriod
import com.example.model.LunarClockHelper
import com.example.model.PersonaThemeMode
import com.example.model.SocialLink
import com.example.model.SocialStatsCatalog
import com.example.ui.theme.AntonFontFamily
import com.example.ui.theme.CosmeticaFontFamily
import com.example.ui.theme.InstrumentSerifFontFamily
import com.example.ui.theme.LibreFranklinFontFamily
import com.example.ui.theme.LocalPersonaPalette
import com.example.ui.theme.P3Accent
import com.example.ui.theme.P3OnAccent
import com.example.ui.theme.P4Ink
import com.example.ui.theme.P4RainbowColors
import com.example.ui.theme.P5Accent
import com.example.ui.theme.PlayfairFontFamily
import com.example.ui.theme.PlusJakartaFontFamily
import com.example.ui.theme.SeverDangerRed
import com.example.viewmodel.BrokenBondCelebration
import com.example.viewmodel.ContractCeremonyMode
import com.example.viewmodel.ContractCeremonyState
import com.example.viewmodel.RankUpCelebration
import com.example.viewmodel.ReverseCelebration
import com.example.viewmodel.VelvetFortuneResult
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun CompanionDossierOverlay(
  link: SocialLink,
  onBack: () -> Unit,
  onEdit: () -> Unit,
  onSever: () -> Unit,
  onContractVow: () -> Unit,
  onRankUp: () -> Unit,
  onReverse: () -> Unit = {},
  onReconcile: () -> Unit = {},
  onPrevLink: (() -> Unit)? = null,
  onNextLink: (() -> Unit)? = null
) {
  BackHandler(onBack = onBack)
  val palette = LocalPersonaPalette.current
  val isP3 = palette.mode == PersonaThemeMode.P3
  val isP4 = palette.mode == PersonaThemeMode.P4
  val isP5 = palette.mode == PersonaThemeMode.P5
  val isMax = link.rankInt >= 10
  val isReversed = link.reversed
  val density = LocalDensity.current.density

  val restingTilt = when {
    isReversed -> if (isP4) 178f else 174.5f
    isP4 -> -1.5f
    isP5 -> -7.5f
    else -> -5.5f
  }
  val cardTilt by animateFloatAsState(
    targetValue = restingTilt,
    animationSpec = spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessLow),
    label = "dossier_card_tilt"
  )

  val infinite = rememberInfiniteTransition(label = "dossier_motion")
  val slowSpin by infinite.animateFloat(
    initialValue = 0f,
    targetValue = 360f,
    animationSpec = infiniteRepeatable(
      animation = tween(18000, easing = LinearEasing),
      repeatMode = RepeatMode.Restart
    ),
    label = "dossier_spin"
  )
  val driftPhase by infinite.animateFloat(
    initialValue = 0f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(
      animation = tween(7000, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse
    ),
    label = "dossier_drift"
  )

  Box(modifier = Modifier.fillMaxSize()) {
    when (palette.mode) {
      PersonaThemeMode.P3 -> {
        Canvas(modifier = Modifier.fillMaxSize()) {
          val w = size.width
          val h = size.height
          if (w <= 1f || h <= 1f) return@Canvas

          drawRect(
            brush = Brush.linearGradient(
              colors = listOf(Color(0xFF00AAFA), Color(0xFF005BD4), Color(0xFF003299)),
              start = Offset(w * 0.45f, 0f),
              end = Offset(w * 0.25f, h)
            )
          )

          val topBanner = Path().apply {
            moveTo(0f, 0f)
            lineTo(w, 0f)
            lineTo(w, h * 0.28f)
            lineTo(0f, h * 0.37f)
            close()
          }
          drawPath(topBanner, color = Color(0xFF041446).copy(alpha = 0.94f))

          drawRect(
            brush = Brush.radialGradient(
              colors = listOf(Color(0x5522EEFF), Color.Transparent),
              center = Offset(w * 0.56f, h * 0.08f),
              radius = (size.maxDimension * 0.48f).coerceAtLeast(1f)
            )
          )

          val bottomWhiteSlash = Path().apply {
            moveTo(w, h * 0.46f)
            lineTo(w, h)
            lineTo(w * 0.14f, h)
            close()
          }
          drawPath(bottomWhiteSlash, color = Color.White.copy(alpha = 0.90f))

          val shardBlue = Path().apply {
            moveTo(w * 0.43f, h * 0.35f)
            lineTo(w * 0.48f, h * 0.37f)
            lineTo(w * 0.45f, h * 0.43f)
            lineTo(w * 0.40f, h * 0.40f)
            close()
          }
          drawPath(shardBlue, color = Color(0xFF001489).copy(alpha = 0.85f))

          val shardPink = Path().apply {
            moveTo(w * 0.49f, h * 0.38f)
            lineTo(w * 0.515f, h * 0.39f)
            lineTo(w * 0.50f, h * 0.425f)
            close()
          }
          drawPath(shardPink, color = Color(0xFFE62B7A).copy(alpha = 0.78f))
        }
      }

      PersonaThemeMode.P4 -> {
        // Persona 4 Golden Social Link Detail backdrop (matching Fox_c6fcdab0.jpg)
        Canvas(modifier = Modifier.fillMaxSize()) {
          val w = size.width
          val h = size.height
          if (w <= 1f || h <= 1f) return@Canvas
          val floatY = (driftPhase - 0.5f) * 10.dp.toPx()

          drawRect(
            brush = Brush.verticalGradient(
              colors = listOf(Color(0xFFFFF438), Color(0xFFFFEA28), Color(0xFFFFD812))
            )
          )

          // Faint translucent TV-grid rounded squares
          val tile = 46.dp.toPx()
          val gap = 9.dp.toPx()
          for (col in 0 until 5) {
            for (row in 0 until 9) {
              val tx = w * 0.18f + col * (tile + gap)
              val ty = row * (tile + gap) + floatY * (if (col % 2 == 0) 0.4f else -0.4f)
              drawRoundRect(
                color = Color.White.copy(alpha = 0.10f + ((col + row) % 2) * 0.04f),
                topLeft = Offset(tx, ty),
                size = Size(tile, tile),
                cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx())
              )
            }
          }

          // Vertical Midnight-Channel rainbow stripe column down the right edge
          val stripeColW = 36.dp.toPx()
          val eachW = stripeColW / P4RainbowColors.size.toFloat()
          val rightX = w - stripeColW - 8.dp.toPx()
          P4RainbowColors.forEachIndexed { idx, col ->
            drawRect(
              color = col.copy(alpha = 0.90f),
              topLeft = Offset(rightX + idx * eachW, 0f),
              size = Size(eachW + 0.5f, h)
            )
          }

          // Rotating 6-petal yellow TV flower overlapping top-right rainbow column
          drawP4FlowerIcon(
            center = Offset(w - 28.dp.toPx(), 42.dp.toPx()),
            petalRadius = 30.dp.toPx(),
            rotationDeg = slowSpin,
            alpha = 0.96f
          )
        }
      }

      PersonaThemeMode.P5 -> {
        // Persona 5 Royal Confidant Dossier backdrop (crimson + jagged black diagonal sweep + spiky starbursts)
        Canvas(modifier = Modifier.fillMaxSize()) {
          val w = size.width
          val h = size.height
          if (w <= 1f || h <= 1f) return@Canvas
          val floatX = (driftPhase - 0.5f) * 14.dp.toPx()

          drawRect(
            brush = Brush.linearGradient(
              colors = listOf(Color(0xFF0A0A0D), Color(0xFF14060A), Color(0xFF070709))
            )
          )

          // Bold Phantom Red diagonal jagged slash across middle-right
          val redSlash = Path().apply {
            moveTo(0f, h * 0.34f)
            lineTo(w, h * 0.14f)
            lineTo(w, h * 0.54f)
            lineTo(0f, h * 0.72f)
            close()
          }
          drawPath(redSlash, color = Color(0xFFE60012).copy(alpha = 0.92f))

          // Off-white jagged cut-paper edge along lower slash
          val whiteEdge = Path().apply {
            moveTo(0f, h * 0.70f)
            lineTo(w, h * 0.52f)
            lineTo(w, h * 0.55f)
            lineTo(0f, h * 0.74f)
            close()
          }
          drawPath(whiteEdge, color = Color.White.copy(alpha = 0.88f))

          // Subtle kinetic spiky starbursts
          drawP5SpikyBurst(
            center = Offset(w * 0.84f + floatX * 0.5f, h * 0.18f),
            outerRadius = 56.dp.toPx(),
            innerRadius = 22.dp.toPx(),
            points = 9,
            rotationDeg = slowSpin * 0.35f,
            color = Color.Black.copy(alpha = 0.32f)
          )
          drawP5SpikyBurst(
            center = Offset(w * 0.16f - floatX * 0.4f, h * 0.84f),
            outerRadius = 62.dp.toPx(),
            innerRadius = 25.dp.toPx(),
            points = 8,
            rotationDeg = -slowSpin * 0.25f,
            color = P5Accent.copy(alpha = 0.20f)
          )
        }
      }
    }

    BoxWithConstraints(
      modifier = Modifier
        .fillMaxSize()
        .systemBarsPadding()
        .padding(horizontal = 14.dp, vertical = 10.dp),
      contentAlignment = Alignment.TopCenter
    ) {
      val isLandscape = maxWidth > maxHeight && maxWidth >= 600.dp

      Column(
        modifier = Modifier
          .fillMaxSize()
          .widthIn(max = if (isLandscape) 880.dp else 540.dp)
          .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.SpaceBetween
      ) {
        Column(modifier = Modifier.fillMaxWidth()) {
          // Top header with < / > switch arrows
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
              if (onPrevLink != null) {
                IconButton(
                  onClick = onPrevLink,
                  modifier = Modifier
                    .size(48.dp)
                    .testTag("btn_detail_prev")
                ) {
                  Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    contentDescription = "Previous Social Link",
                    tint = when {
                      isP3 -> Color(0xFFFF3A44)
                      isP4 -> P4Ink
                      else -> Color(0xFFFFE600)
                    },
                    modifier = Modifier.size(30.dp)
                  )
                }
              }

              when {
                isP4 -> {
                  Box(
                    modifier = Modifier
                      .clip(RoundedCornerShape(4.dp))
                      .background(Color.White.copy(alpha = 0.90f))
                      .border(2.dp, P4Ink, RoundedCornerShape(4.dp))
                      .padding(horizontal = 10.dp, vertical = 2.dp)
                  ) {
                    Text(
                      text = "S.LINK DETAILS",
                      style = TextStyle(
                        fontFamily = AntonFontFamily,
                        fontSize = 24.sp,
                        letterSpacing = 0.6.sp,
                        color = P4Ink
                      )
                    )
                  }
                }
                isP5 -> {
                  Box(
                    modifier = Modifier
                      .graphicsLayer { rotationZ = -2f }
                      .shadow(4.dp)
                      .background(Color.Black)
                      .border(2.dp, Color.White)
                      .padding(horizontal = 12.dp, vertical = 3.dp)
                  ) {
                    Text(
                      text = "CONFIDANT",
                      style = TextStyle(
                        fontFamily = AntonFontFamily,
                        fontStyle = FontStyle.Italic,
                        fontSize = 28.sp,
                        letterSpacing = 0.8.sp,
                        color = Color.White
                      )
                    )
                  }
                }
                else -> {
                  Text(
                    text = "SOCIAL LINK",
                    style = TextStyle(
                      fontFamily = AntonFontFamily,
                      fontSize = 34.sp,
                      letterSpacing = 0.5.sp,
                      color = Color.White,
                      shadow = Shadow(
                        color = Color(0x88000F2E),
                        offset = Offset(3f, 3f),
                        blurRadius = 6f
                      )
                    )
                  )
                }
              }

              if (onNextLink != null) {
                IconButton(
                  onClick = onNextLink,
                  modifier = Modifier
                    .size(48.dp)
                    .testTag("btn_detail_next")
                ) {
                  Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "Next Social Link",
                    tint = when {
                      isP3 -> Color(0xFFFF3A44)
                      isP4 -> P4Ink
                      else -> Color(0xFFFFE600)
                    },
                    modifier = Modifier.size(30.dp)
                  )
                }
              }
            }
          }

          Spacer(modifier = Modifier.height(6.dp))

          // Theme-accurate upper showcase
          if (isP4) {
            // Persona 4 Golden Dossier Layout (Fox_c6fcdab0.jpg: Left framed card + dark Name pill; Right orange header bar + summary + 10 pips)
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(12.dp),
              verticalAlignment = Alignment.Top
            ) {
              Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
              ) {
                Column(
                  modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color(0xFFE87800))
                    .border(2.dp, P4Ink, RoundedCornerShape(4.dp))
                    .padding(horizontal = 6.dp, vertical = 5.dp),
                  horizontalAlignment = Alignment.CenterHorizontally
                ) {
                  Text(
                    text = if (isMax) "MAX" else "Rank ${link.rankInt}",
                    style = TextStyle(
                      fontFamily = PlusJakartaFontFamily,
                      fontWeight = FontWeight.ExtraBold,
                      fontStyle = FontStyle.Italic,
                      fontSize = 15.sp,
                      color = Color.White
                    )
                  )
                  Spacer(modifier = Modifier.height(4.dp))
                  ArcanaCardCanvas(
                    arcanaName = link.arcana,
                    borderWidth = 1.5.dp,
                    cornerRadius = 2.dp,
                    modifier = Modifier
                      .size(
                        width = if (isLandscape) 114.dp else 94.dp,
                        height = if (isLandscape) 168.dp else 138.dp
                      )
                      .graphicsLayer {
                        rotationZ = cardTilt
                        cameraDistance = 14f * density
                      }
                  )
                }

                // Dark charcoal name plate right under card
                Box(
                  modifier = Modifier
                    .widthIn(min = 104.dp, max = 140.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color(0xFF333333))
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                  contentAlignment = Alignment.Center
                ) {
                  Text(
                    text = link.name,
                    style = TextStyle(
                      fontFamily = PlayfairFontFamily,
                      fontWeight = FontWeight.Bold,
                      fontSize = 14.sp,
                      color = Color.White
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                  )
                }
              }

              Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
              ) {
                // Orange bar with cream Arcana pill on left + role beside it
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color(0xFFE87800))
                    .padding(horizontal = 6.dp, vertical = 5.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                  Box(
                    modifier = Modifier
                      .clip(RoundedCornerShape(3.dp))
                      .background(Color(0xFFFFF8DF))
                      .padding(horizontal = 8.dp, vertical = 2.dp)
                  ) {
                    Text(
                      text = link.arcana,
                      style = TextStyle(
                        fontFamily = PlayfairFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp,
                        color = Color(0xFFC25E00)
                      )
                    )
                  }
                  Text(
                    text = link.role.ifBlank { link.name },
                    style = TextStyle(
                      fontFamily = PlayfairFontFamily,
                      fontWeight = FontWeight.Bold,
                      fontSize = 14.sp,
                      color = Color.White
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                  )
                }

                // 10 Star pips
                Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                  for (i in 1..10) {
                    val filled = i <= link.rankInt
                    Text(
                      text = "★",
                      fontSize = 17.sp,
                      color = when {
                        filled && isReversed -> Color(0xFFFF2432)
                        filled -> Color(0xFFD96B00)
                        else -> Color.Black.copy(alpha = 0.20f)
                      }
                    )
                  }
                }

                if (isReversed) {
                  Box(
                    modifier = Modifier
                      .clip(RoundedCornerShape(3.dp))
                      .background(Color(0xFFB91C1C))
                      .border(1.dp, Color(0xFFFF4D58), RoundedCornerShape(3.dp))
                      .padding(horizontal = 8.dp, vertical = 3.dp)
                  ) {
                    Text(
                      text = "REVERSED — RECONCILE TO RANK UP",
                      style = TextStyle(
                        fontFamily = AntonFontFamily,
                        fontStyle = FontStyle.Italic,
                        fontSize = 11.sp,
                        letterSpacing = 0.6.sp,
                        color = Color.White
                      )
                    )
                  }
                }

                Text(
                  text = link.description.ifBlank {
                    "A Social Link recorded in your Inaba journal."
                  },
                  style = TextStyle(
                    fontFamily = PlayfairFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    lineHeight = 21.sp,
                    color = Color(0xFFA85400)
                  )
                )
              }
            }
          } else if (isP5) {
            // Persona 5 Royal Confidant Header Banner (Image 4 dark banner + yellow Arcana & Rank + tilted white-bordered card)
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              ArcanaCardCanvas(
                arcanaName = link.arcana,
                borderWidth = 2.5.dp,
                cornerRadius = 2.dp,
                modifier = Modifier
                  .padding(top = 6.dp, start = 4.dp)
                  .size(
                    width = if (isLandscape) 120.dp else 96.dp,
                    height = if (isLandscape) 176.dp else 142.dp
                  )
                  .graphicsLayer {
                    rotationZ = cardTilt
                    cameraDistance = 14f * density
                    shadowElevation = 20f
                  }
                  .border(
                    width = 2.5.dp,
                    color = if (isReversed) Color(0xFFFF1A24) else Color.White,
                    shape = RoundedCornerShape(2.dp)
                  )
              )

              Column(
                modifier = Modifier
                  .weight(1f)
                  .graphicsLayer { rotationZ = -1.2f }
                  .shadow(8.dp)
                  .background(Color(0xFF1A191F))
                  .border(2.dp, if (isReversed) Color(0xFFFF1A24) else Color.White)
                  .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                  Box(
                    modifier = Modifier
                      .graphicsLayer { rotationZ = -3f }
                      .background(Color.White)
                      .padding(horizontal = 6.dp, vertical = 1.dp)
                  ) {
                    Text(
                      text = "CONFIDANT",
                      style = TextStyle(
                        fontFamily = AntonFontFamily,
                        fontStyle = FontStyle.Italic,
                        fontSize = 10.sp,
                        color = Color.Black
                      )
                    )
                  }
                  Text(
                    text = link.role.ifBlank { link.name },
                    style = TextStyle(
                      fontFamily = PlusJakartaFontFamily,
                      fontWeight = FontWeight.ExtraBold,
                      fontSize = 13.5.sp,
                      color = Color.White
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                  )
                }

                Row(
                  modifier = Modifier.fillMaxWidth(),
                  verticalAlignment = Alignment.Bottom,
                  horizontalArrangement = Arrangement.SpaceBetween
                ) {
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = "ARCANA",
                      style = TextStyle(
                        fontFamily = AntonFontFamily,
                        fontSize = 10.sp,
                        letterSpacing = 0.6.sp,
                        color = Color(0xFFD0D0DA)
                      )
                    )
                    Text(
                      text = link.arcana,
                      style = TextStyle(
                        fontFamily = AntonFontFamily,
                        fontStyle = FontStyle.Italic,
                        fontSize = if (link.arcana.length > 9) 24.sp else 30.sp,
                        color = Color(0xFFFFE600)
                      ),
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis
                    )
                  }

                  Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                      text = "RANK",
                      style = TextStyle(
                        fontFamily = AntonFontFamily,
                        fontStyle = FontStyle.Italic,
                        fontSize = 12.sp,
                        color = Color.White
                      ),
                      modifier = Modifier.padding(bottom = 8.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                      text = if (isMax) "MAX" else "${link.rankInt}",
                      style = TextStyle(
                        fontFamily = AntonFontFamily,
                        fontStyle = FontStyle.Italic,
                        fontSize = if (isMax) 30.sp else 44.sp,
                        lineHeight = 44.sp,
                        color = if (isReversed) Color(0xFFFF2432) else Color(0xFFFFE600)
                      )
                    )
                  }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                  for (i in 1..10) {
                    val filled = i <= link.rankInt
                    Text(
                      text = "★",
                      fontSize = 16.sp,
                      color = when {
                        filled && isReversed -> Color(0xFFFF2432)
                        filled -> Color(0xFFFFE600)
                        else -> Color(0xFF4A4A52)
                      }
                    )
                  }
                }

                if (isReversed) {
                  Box(
                    modifier = Modifier
                      .clip(RoundedCornerShape(2.dp))
                      .background(Color(0xFFB91C1C))
                      .padding(horizontal = 8.dp, vertical = 2.dp)
                  ) {
                    Text(
                      text = "REVERSED — RECONCILE TO RANK UP",
                      style = TextStyle(
                        fontFamily = AntonFontFamily,
                        fontStyle = FontStyle.Italic,
                        fontSize = 11.sp,
                        color = Color.White
                      )
                    )
                  }
                }
              }
            }
          } else {
            // Persona 3 Reload Dossier Top Section (preserved)
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.Top
            ) {
              Column(
                modifier = Modifier
                  .weight(1f)
                  .padding(end = 10.dp)
              ) {
                Text(
                  text = link.role.ifBlank { "Companion" },
                  style = TextStyle(
                    fontFamily = PlusJakartaFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = Color.White
                  ),
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                  modifier = Modifier.fillMaxWidth(),
                  verticalAlignment = Alignment.Bottom,
                  horizontalArrangement = Arrangement.SpaceBetween
                ) {
                  Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                  ) {
                    Box(
                      modifier = Modifier
                        .graphicsLayer { rotationZ = -7f }
                        .background(Color.Black)
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                      Text(
                        text = "ARCANA",
                        style = TextStyle(
                          fontFamily = AntonFontFamily,
                          fontSize = 10.sp,
                          letterSpacing = 0.4.sp,
                          color = Color.White
                        )
                      )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                      text = link.arcana,
                      style = TextStyle(
                        fontFamily = PlayfairFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontStyle = FontStyle.Italic,
                        fontSize = if (link.arcana.length > 9) 24.sp else 30.sp,
                        color = Color.White
                      ),
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis
                    )
                  }

                  Spacer(modifier = Modifier.width(6.dp))

                  Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                      text = "RANK",
                      style = TextStyle(
                        fontFamily = PlusJakartaFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.sp,
                        color = Color.White
                      ),
                      modifier = Modifier.padding(bottom = 8.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                      text = if (isMax) "MAX" else "${link.rankInt}",
                      style = TextStyle(
                        fontFamily = AntonFontFamily,
                        fontStyle = FontStyle.Italic,
                        fontSize = if (isMax) 32.sp else 46.sp,
                        lineHeight = 46.sp,
                        color = Color.White
                      )
                    )
                  }
                }

                Row(
                  horizontalArrangement = Arrangement.spacedBy(3.dp),
                  modifier = Modifier.padding(top = 4.dp, bottom = 6.dp)
                ) {
                  for (i in 1..10) {
                    val filled = i <= link.rankInt
                    Text(
                      text = "★",
                      fontSize = 17.sp,
                      color = if (filled) {
                        if (isReversed) Color(0xFFFF3A44) else Color.White
                      } else {
                        Color.White.copy(alpha = 0.28f)
                      }
                    )
                  }
                }

                if (isReversed) {
                  Box(
                    modifier = Modifier
                      .padding(bottom = 4.dp)
                      .clip(RoundedCornerShape(3.dp))
                      .background(Color(0xFFB91C1C))
                      .border(1.dp, Color(0xFFFF4D58), RoundedCornerShape(3.dp))
                      .padding(horizontal = 8.dp, vertical = 2.dp)
                  ) {
                    Text(
                      text = "REVERSED — RECONCILE TO RANK UP",
                      style = TextStyle(
                        fontFamily = AntonFontFamily,
                        fontStyle = FontStyle.Italic,
                        fontSize = 11.sp,
                        letterSpacing = 0.6.sp,
                        color = Color.White
                      )
                    )
                  }
                }
              }

              ArcanaCardCanvas(
                arcanaName = link.arcana,
                borderWidth = if (isReversed) 2.5.dp else 2.dp,
                cornerRadius = 3.dp,
                modifier = Modifier
                  .padding(top = 8.dp, end = 4.dp)
                  .size(
                    width = if (isLandscape) 128.dp else 104.dp,
                    height = if (isLandscape) 190.dp else 156.dp
                  )
                  .graphicsLayer {
                    rotationZ = cardTilt
                    cameraDistance = 14f * density
                    shadowElevation = 18f
                  }
                  .then(
                    if (isReversed) {
                      Modifier.border(2.dp, Color(0xFFFF2432), RoundedCornerShape(3.dp))
                    } else {
                      Modifier
                    }
                  )
              )
            }
          }

          Spacer(modifier = Modifier.height(12.dp))

          if (isLandscape) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(18.dp),
              verticalAlignment = Alignment.Top
            ) {
              DossierEventNoteBlock(
                name = link.name,
                note = link.latestEventNote,
                mode = palette.mode,
                modifier = Modifier.weight(1f)
              )
              if (!isP4) {
                DossierBioBlock(
                  name = link.name,
                  description = link.description,
                  mode = palette.mode,
                  modifier = Modifier.weight(1f)
                )
              }
            }
          } else {
            DossierEventNoteBlock(
              name = link.name,
              note = link.latestEventNote,
              mode = palette.mode,
              modifier = Modifier.fillMaxWidth()
            )
            if (!isP4) {
              Spacer(modifier = Modifier.height(14.dp))
              DossierBioBlock(
                name = link.name,
                description = link.description,
                mode = palette.mode,
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(start = if (isP3) 18.dp else 0.dp)
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Action Bar
        Column(
          modifier = Modifier.fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            DossierSmallButton(
              text = "BACK",
              onClick = onBack,
              textColor = when {
                isP3 -> Color.White
                isP4 -> P4Ink
                else -> Color.White
              },
              borderColor = when {
                isP3 -> Color(0xFF03103D)
                isP4 -> P4Ink
                else -> Color.White
              },
              backgroundColor = when {
                isP3 -> Color(0xE603103D)
                isP4 -> Color(0xFFFFF8DF)
                else -> Color(0xFF141418)
              },
              modifier = Modifier.weight(1f),
              testTag = "btn_detail_close"
            )
            DossierSmallButton(
              text = "EDIT",
              onClick = onEdit,
              textColor = when {
                isP3 -> Color.White
                isP4 -> P4Ink
                else -> Color.White
              },
              borderColor = when {
                isP3 -> Color(0xFF03103D)
                isP4 -> P4Ink
                else -> Color.White
              },
              backgroundColor = when {
                isP3 -> Color(0xE603103D)
                isP4 -> Color(0xFFFFF8DF)
                else -> Color(0xFF141418)
              },
              modifier = Modifier.weight(1f),
              testTag = "btn_detail_edit"
            )
            DossierSmallButton(
              text = "SEVER",
              onClick = onSever,
              textColor = Color.White,
              borderColor = Color(0xFF7F1D1D),
              backgroundColor = SeverDangerRed,
              modifier = Modifier.weight(1f),
              testTag = "btn_detail_delete"
            )
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            DossierSmallButton(
              text = if (isMax) "MAX BOND VOW" else "CONTRACT VOW",
              onClick = onContractVow,
              backgroundColor = when {
                isP4 -> Color(0xFF333333)
                isP5 -> Color.Black
                else -> Color(0xFF03103D)
              },
              textColor = when {
                isP4 -> Color(0xFFFFE53B)
                isP5 -> Color(0xFFFFE600)
                else -> P3Accent
              },
              borderColor = when {
                isP4 -> P4Ink
                isP5 -> Color.White
                else -> P3Accent
              },
              modifier = Modifier.weight(1.25f),
              testTag = "btn_detail_vow"
            )
            DossierSmallButton(
              text = if (isReversed) "RECONCILE" else "REVERSE",
              onClick = if (isReversed) onReconcile else onReverse,
              backgroundColor = if (isReversed) {
                when {
                  isP4 -> Color(0xFFE87800)
                  isP5 -> Color(0xFF141418)
                  else -> Color(0xFF03103D)
                }
              } else Color(0xFF2B0006),
              textColor = if (isReversed) {
                when {
                  isP4 -> Color.White
                  isP5 -> Color(0xFFFFE600)
                  else -> P3Accent
                }
              } else Color(0xFFFF4D58),
              borderColor = if (isReversed) {
                when {
                  isP4 -> P4Ink
                  isP5 -> Color.White
                  else -> P3Accent
                }
              } else Color(0xFFFF2432),
              modifier = Modifier.weight(1f),
              testTag = "btn_detail_reverse"
            )
          }

          val rankButtonEnabled = !isMax && !isReversed
          val rankButtonLabel = when {
            isReversed -> "BOND REVERSED — RECONCILE FIRST"
            isMax -> "MAX RANK REACHED (10 / 10)"
            else -> "+ RANK UP"
          }
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 52.dp)
              .alpha(if (rankButtonEnabled) 1f else 0.55f)
              .clip(RoundedCornerShape(4.dp))
              .background(
                when {
                  isReversed -> Color(0xFF28060A)
                  isMax -> Color(0xFF14243D)
                  else -> palette.accentMain
                }
              )
              .border(
                2.dp,
                when {
                  isReversed -> Color(0xFF7F1D1D)
                  isP3 -> Color(0xFF03103D)
                  else -> palette.borderColor
                },
                RoundedCornerShape(4.dp)
              )
              .clickable(enabled = rankButtonEnabled, role = Role.Button, onClick = onRankUp)
              .minimumInteractiveComponentSize()
              .padding(vertical = 12.dp)
              .testTag("btn_detail_rankup"),
            contentAlignment = Alignment.Center
          ) {
            Text(
              text = rankButtonLabel,
              style = TextStyle(
                fontFamily = AntonFontFamily,
                fontSize = if (isReversed) 17.sp else 20.sp,
                letterSpacing = 0.8.sp,
                color = when {
                  isReversed -> Color(0xFFFFA5AC)
                  isMax -> Color(0xFF9CB2C9)
                  else -> palette.onAccent
                }
              )
            )
          }
        }
      }
    }
  }
}

@Composable
private fun DossierEventNoteBlock(
  name: String,
  note: String,
  mode: PersonaThemeMode,
  modifier: Modifier = Modifier
) {
  val displayNote = note.ifBlank {
    "You spent time together. The bond between you has grown slightly deeper..."
  }
  when (mode) {
    PersonaThemeMode.P4 -> {
      // Cream box with dark charcoal header bar (Fox_c6fcdab0.jpg bottom-right box)
      Column(
        modifier = modifier
          .clip(RoundedCornerShape(4.dp))
          .background(Color(0xE6FFF9BA))
          .border(1.5.dp, Color(0xFFE08800), RoundedCornerShape(4.dp))
      ) {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF333333))
            .padding(horizontal = 12.dp, vertical = 4.dp)
        ) {
          Text(
            text = "$name // Last Memory",
            style = TextStyle(
              fontFamily = PlayfairFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 14.sp,
              color = Color.White
            )
          )
        }
        Text(
          text = displayNote,
          style = TextStyle(
            fontFamily = PlayfairFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 15.sp,
            lineHeight = 22.sp,
            color = Color(0xFFA65200)
          ),
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
        )
      }
    }
    PersonaThemeMode.P5 -> {
      Box(
        modifier = modifier
          .graphicsLayer { rotationZ = -0.8f }
          .shadow(6.dp)
          .background(Color(0xFFF6F6F9))
          .border(2.5.dp, Color.Black)
          .padding(horizontal = 14.dp, vertical = 11.dp)
      ) {
        Text(
          text = displayNote,
          style = TextStyle(
            fontFamily = PlusJakartaFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 14.5.sp,
            lineHeight = 21.sp,
            color = Color.Black
          )
        )
      }
    }
    PersonaThemeMode.P3 -> {
      Box(
        modifier = modifier
          .clip(RoundedCornerShape(4.dp))
          .background(Color(0x3D021034))
          .padding(horizontal = 12.dp, vertical = 10.dp)
      ) {
        Text(
          text = displayNote,
          style = TextStyle(
            fontFamily = PlusJakartaFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 15.sp,
            lineHeight = 22.sp,
            color = Color.White,
            shadow = Shadow(color = Color(0xAA010A24), offset = Offset(1f, 2f), blurRadius = 4f)
          )
        )
      }
    }
  }
}

@Composable
private fun DossierBioBlock(
  name: String,
  description: String,
  mode: PersonaThemeMode,
  modifier: Modifier = Modifier
) {
  val isP3 = mode == PersonaThemeMode.P3
  val isP5 = mode == PersonaThemeMode.P5
  Column(
    modifier = modifier
      .graphicsLayer {
        if (isP3) rotationZ = -1.2f
        else if (isP5) rotationZ = 0.8f
      }
      .shadow(6.dp, RoundedCornerShape(2.dp))
      .clip(RoundedCornerShape(2.dp))
      .background(if (isP3) Color(0xFF030D2E) else Color(0xFF141418))
      .border(2.dp, if (isP3) Color(0xFF00B4F0) else Color.White, RoundedCornerShape(2.dp))
      .padding(horizontal = 14.dp, vertical = 12.dp)
  ) {
    Text(
      text = name,
      style = TextStyle(
        fontFamily = if (isP5) AntonFontFamily else PlayfairFontFamily,
        fontWeight = FontWeight.Bold,
        fontStyle = FontStyle.Italic,
        fontSize = 24.sp,
        color = if (isP3) Color(0xFF00E5FF) else P5Accent
      )
    )
    Spacer(modifier = Modifier.height(4.dp))
    Text(
      text = description.ifBlank { "A companion profile registered in your bonds..." },
      style = TextStyle(
        fontFamily = PlusJakartaFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        color = Color.White
      )
    )
  }
}

@Composable
private fun DossierSmallButton(
  text: String,
  onClick: () -> Unit,
  textColor: Color,
  borderColor: Color,
  modifier: Modifier = Modifier,
  backgroundColor: Color? = null,
  testTag: String
) {
  val palette = LocalPersonaPalette.current
  Box(
    modifier = modifier
      .heightIn(min = 48.dp)
      .clip(RoundedCornerShape(4.dp))
      .background(backgroundColor ?: palette.cardBackground)
      .border(2.dp, borderColor, RoundedCornerShape(4.dp))
      .clickable(role = Role.Button, onClick = onClick)
      .minimumInteractiveComponentSize()
      .padding(horizontal = 8.dp, vertical = 10.dp)
      .testTag(testTag),
    contentAlignment = Alignment.Center
  ) {
    Text(
      text = text,
      style = TextStyle(
        fontFamily = AntonFontFamily,
        fontSize = 15.sp,
        letterSpacing = 0.5.sp,
        color = textColor
      ),
      maxLines = 1
    )
  }
}

@Composable
fun ContractAwakeningOverlay(
  ceremony: ContractCeremonyState,
  onDismiss: () -> Unit
) {
  BackHandler(onBack = onDismiss)
  val arcanaName = ceremony.arcana
  val isMaxRank = ceremony.mode == ContractCeremonyMode.MAX_RANK_10

  val infinite = rememberInfiniteTransition(label = "velvet_awakening")
  val mistPhase by infinite.animateFloat(
    initialValue = 0f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(
      animation = tween(6500, easing = LinearEasing),
      repeatMode = RepeatMode.Restart
    ),
    label = "mist_phase"
  )

  var visiblePhase by remember(ceremony) { mutableIntStateOf(0) }
  LaunchedEffect(ceremony) {
    visiblePhase = 0
    if (!isMaxRank) {
      if (ceremony.hasVoice) {
        // Synchronized to Elizabeth's ~16s New Bond narration (new_0..new_21.mp3)
        delay(180L)
        visiblePhase = 1 // "I am thou ..."
        delay(1970L)
        visiblePhase = 2 // "Thou art I..."
        delay(2350L)
        visiblePhase = 3 // "Thou hast established a new bond..."
        delay(4250L)
        visiblePhase = 4 // "Thou shalt have our blessing when thou choosest"
        delay(3200L)
        visiblePhase = 5 // "to create a Persona of the <Arcana> Arcana..."
      } else {
        delay(200L)
        visiblePhase = 1
        delay(1300L)
        visiblePhase = 2
        delay(1700L)
        visiblePhase = 3
        delay(1900L)
        visiblePhase = 4
        delay(1800L)
        visiblePhase = 5
      }
    } else {
      if (ceremony.hasVoice) {
        // Synchronized to Elizabeth's ~26s Rank 10 Max narration (max_1..max_21.mp3)
        delay(350L)
        visiblePhase = 1 // "I am thou ..."
        delay(1400L)
        visiblePhase = 2 // "Thou art I..."
        delay(1850L)
        visiblePhase = 3 // "The bond thou hast nurtured hath finally matured."
        delay(5650L)
        visiblePhase = 4 // "The innermost power of the <Arcana> Arcana hath been set free."
        delay(7950L)
        visiblePhase = 5 // "We now bestow upon thee..."
        delay(4550L)
        visiblePhase = 6 // "The ultimate form of the <Arcana> within thy self..."
      } else {
        delay(250L)
        visiblePhase = 1
        delay(1300L)
        visiblePhase = 2
        delay(1700L)
        visiblePhase = 3
        delay(2100L)
        visiblePhase = 4
        delay(1900L)
        visiblePhase = 5
        delay(1900L)
        visiblePhase = 6
      }
    }
  }

  val p1Alpha by animateFloatAsState(
    targetValue = if (visiblePhase >= 1) 1f else 0f,
    animationSpec = tween(durationMillis = 950, easing = FastOutSlowInEasing),
    label = "ceremony_p1"
  )
  val p2Alpha by animateFloatAsState(
    targetValue = if (visiblePhase >= 2) 1f else 0f,
    animationSpec = tween(durationMillis = 950, easing = FastOutSlowInEasing),
    label = "ceremony_p2"
  )
  val p3Alpha by animateFloatAsState(
    targetValue = if (visiblePhase >= 3) 1f else 0f,
    animationSpec = tween(durationMillis = 1050, easing = FastOutSlowInEasing),
    label = "ceremony_p3"
  )
  val p4Alpha by animateFloatAsState(
    targetValue = if (visiblePhase >= 4) 1f else 0f,
    animationSpec = tween(durationMillis = 1050, easing = FastOutSlowInEasing),
    label = "ceremony_p4"
  )
  val p5Alpha by animateFloatAsState(
    targetValue = if (visiblePhase >= 5) 1f else 0f,
    animationSpec = tween(durationMillis = 1050, easing = FastOutSlowInEasing),
    label = "ceremony_p5"
  )
  val p6Alpha by animateFloatAsState(
    targetValue = if (visiblePhase >= 6) 1f else 0f,
    animationSpec = tween(durationMillis = 1050, easing = FastOutSlowInEasing),
    label = "ceremony_p6"
  )

  BoxWithConstraints(
    modifier = Modifier
      .fillMaxSize()
      .background(
        Brush.verticalGradient(
          colors = if (isMaxRank) {
            listOf(Color(0xFF041028), Color(0xFF08214D), Color(0xFF0A2E6C))
          } else {
            listOf(Color(0xFF061635), Color(0xFF0A2960), Color(0xFF0D3A88))
          }
        )
      )
      .clickable(
        interactionSource = remember { MutableInteractionSource() },
        indication = null,
        onClick = onDismiss
      )
      .systemBarsPadding()
  ) {
    val isLandscape = maxWidth > maxHeight
    val scale = if (isLandscape) {
      (maxWidth / 720.dp).coerceIn(0.88f, 1.32f)
    } else {
      (maxWidth / 390.dp).coerceIn(0.84f, 1.22f)
    }
    val smSize = (15f * scale).sp
    val mdSize = (26f * scale).sp
    val lgSize = (33f * scale).sp

    // Velvet Room atmospheric rings (Image 1) + subtle ambient blue glow & embers
    Canvas(modifier = Modifier.fillMaxSize()) {
      if (size.width <= 1f || size.height <= 1f) return@Canvas
      drawRect(
        brush = Brush.radialGradient(
          colors = listOf(Color(0xFF1958BD).copy(alpha = 0.24f), Color.Transparent),
          center = Offset(size.width * 0.55f, size.height * 0.52f),
          radius = (size.maxDimension * 0.65f).coerceAtLeast(1f)
        )
      )

      if (!isMaxRank) {
        val ringCenter = Offset(size.width * 0.80f, size.height * 0.72f)
        drawCircle(
          color = Color(0xFF288CFF).copy(alpha = 0.34f),
          radius = size.minDimension * 0.42f,
          center = ringCenter,
          style = Stroke(width = 2.dp.toPx())
        )
        drawCircle(
          color = Color(0xFF3CA8FF).copy(alpha = 0.24f),
          radius = size.minDimension * 0.29f,
          center = ringCenter,
          style = Stroke(width = 1.5.dp.toPx())
        )
      }

      val count = 16
      for (i in 0 until count) {
        val progress = (mistPhase + i / count.toFloat()) % 1f
        val xRatio = ((i * 47) % 100) / 100f
        val x = size.width * xRatio + sin(progress * 2 * PI + i).toFloat() * 12f
        val y = size.height * (1f - progress)
        val alpha = (1f - kotlin.math.abs(progress - 0.5f) * 2f).coerceIn(0f, 0.28f)
        drawCircle(
          color = P3Accent.copy(alpha = alpha),
          radius = (1.5f + (i % 3)).dp.toPx(),
          center = Offset(x, y)
        )
      }
    }

    // Phrase-synchronized full-screen Velvet Room poetry (matching Elizabeth's speech cadence)
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(
          horizontal = if (isLandscape) 40.dp else 18.dp,
          vertical = if (isLandscape) 20.dp else 24.dp
        )
    ) {
      Column(
        modifier = Modifier
          .align(Alignment.Center)
          .fillMaxWidth()
          .widthIn(max = 680.dp),
        verticalArrangement = Arrangement.spacedBy(if (isLandscape) 14.dp else 18.dp)
      ) {
        Text(
          text = buildP3PoetryLine(
            PoetrySegment("I", lgSize, p1Alpha),
            PoetrySegment(" am thou ...   ", smSize, p1Alpha),
            PoetrySegment("Thou", mdSize, p2Alpha),
            PoetrySegment(" art ", smSize, p2Alpha),
            PoetrySegment("I", mdSize, p2Alpha),
            PoetrySegment("...", smSize, p2Alpha)
          ),
          modifier = Modifier
            .fillMaxWidth()
            .padding(start = if (isLandscape) 42.dp else 4.dp)
            .graphicsLayer {
              translationY = (1f - p1Alpha) * 8f
            }
        )

        if (!isMaxRank) {
          // New Social Link Established
          Text(
            text = buildP3PoetryLine(
              PoetrySegment("Thou", mdSize, p3Alpha),
              PoetrySegment(" hast established a ", smSize, p3Alpha),
              PoetrySegment("new bond", mdSize, p3Alpha),
              PoetrySegment("...", smSize, p3Alpha)
            ),
            modifier = Modifier
              .fillMaxWidth()
              .padding(start = if (isLandscape) 170.dp else 36.dp)
              .graphicsLayer {
                translationY = (1f - p3Alpha) * 8f
              }
          )

          Column(verticalArrangement = Arrangement.spacedBy(if (isLandscape) 14.dp else 18.dp)) {
            Text(
              text = buildP3PoetryLine(
                PoetrySegment("Thou", mdSize, p4Alpha),
                PoetrySegment(" shalt have our ", smSize, p4Alpha),
                PoetrySegment("blessing", mdSize, p4Alpha),
                PoetrySegment(" when ", smSize, p4Alpha),
                PoetrySegment("thou", mdSize, p4Alpha),
                PoetrySegment(" choosest", smSize, p4Alpha)
              ),
              modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                  translationY = (1f - p4Alpha) * 8f
                }
            )
            Text(
              text = buildP3PoetryLine(
                PoetrySegment("to create a ", smSize, p5Alpha),
                PoetrySegment("Persona", mdSize, p5Alpha),
                PoetrySegment(" of the ", smSize, p5Alpha),
                PoetrySegment(arcanaName, lgSize, p5Alpha),
                PoetrySegment(" Arcana...", smSize, p5Alpha)
              ),
              modifier = Modifier
                .fillMaxWidth()
                .padding(start = if (isLandscape) 156.dp else 32.dp)
                .graphicsLayer {
                  translationY = (1f - p5Alpha) * 8f
                }
            )
          }
        } else {
          // Rank 10 Maxed Awakening
          Column(verticalArrangement = Arrangement.spacedBy(if (isLandscape) 10.dp else 14.dp)) {
            Text(
              text = buildP3PoetryLine(
                PoetrySegment("The ", smSize, p3Alpha),
                PoetrySegment("bond", mdSize, p3Alpha),
                PoetrySegment(" thou hast ", smSize, p3Alpha),
                PoetrySegment("nurtured", mdSize, p3Alpha),
                PoetrySegment(" hath ", smSize, p3Alpha),
                PoetrySegment("finally", mdSize, p3Alpha),
                PoetrySegment(" matured.", smSize, p3Alpha)
              ),
              modifier = Modifier
                .fillMaxWidth()
                .padding(start = if (isLandscape) 118.dp else 24.dp)
                .graphicsLayer {
                  translationY = (1f - p3Alpha) * 8f
                }
            )
            Text(
              text = buildP3PoetryLine(
                PoetrySegment("The innermost ", smSize, p4Alpha),
                PoetrySegment("power", mdSize, p4Alpha),
                PoetrySegment(" of the ", smSize, p4Alpha),
                PoetrySegment(arcanaName, lgSize, p4Alpha),
                PoetrySegment(" Arcana hath been set free.", smSize, p4Alpha)
              ),
              modifier = Modifier
                .fillMaxWidth()
                .padding(start = if (isLandscape) 104.dp else 20.dp)
                .graphicsLayer {
                  translationY = (1f - p4Alpha) * 8f
                }
            )
          }

          Text(
            text = buildP3PoetryLine(
              PoetrySegment("We", mdSize, p5Alpha),
              PoetrySegment(" now bestow upon thee...", smSize, p5Alpha)
            ),
            modifier = Modifier
              .fillMaxWidth()
              .padding(top = if (isLandscape) 12.dp else 14.dp)
              .graphicsLayer {
                translationY = (1f - p5Alpha) * 8f
              }
          )

          Text(
            text = buildP3PoetryLine(
              PoetrySegment("The ", smSize, p6Alpha),
              PoetrySegment("ultimate form", mdSize, p6Alpha),
              PoetrySegment(" of the ", smSize, p6Alpha),
              PoetrySegment(arcanaName, lgSize, p6Alpha),
              PoetrySegment(" within thy self...", smSize, p6Alpha)
            ),
            modifier = Modifier
              .fillMaxWidth()
              .padding(start = if (isLandscape) 94.dp else 20.dp)
              .graphicsLayer {
                translationY = (1f - p6Alpha) * 8f
              }
          )
        }
      }

      P3OkButton(
        onClick = onDismiss,
        testTag = "btn_contract_continue",
        modifier = Modifier.align(Alignment.BottomEnd)
      )
    }
  }
}

private data class PoetrySegment(
  val text: String,
  val size: TextUnit,
  val alpha: Float = 1f
)

private fun buildP3PoetryLine(vararg parts: PoetrySegment): AnnotatedString {
  return buildAnnotatedString {
    parts.forEach { segment ->
      val a = segment.alpha.coerceIn(0f, 1f)
      withStyle(
        SpanStyle(
          fontFamily = InstrumentSerifFontFamily,
          fontWeight = FontWeight.Normal,
          fontSize = segment.size,
          letterSpacing = (-0.25).sp,
          color = Color.White.copy(alpha = a),
          shadow = Shadow(
            color = Color(0xCC021028).copy(alpha = 0.8f * a),
            offset = Offset(2f, 3f),
            blurRadius = 10f
          )
        )
      ) {
        append(segment.text)
      }
    }
  }
}

@Composable
fun RankUpCinematicOverlay(
  celebration: RankUpCelebration,
  onContinue: () -> Unit
) {
  val palette = LocalPersonaPalette.current
  when (palette.mode) {
    PersonaThemeMode.P5 -> P5RankUpCinematicOverlay(
      celebration = celebration,
      onContinue = onContinue
    )
    PersonaThemeMode.P4 -> P4RankUpCinematicOverlay(
      celebration = celebration,
      onContinue = onContinue
    )
    PersonaThemeMode.P3 -> P3RankUpCinematicOverlay(
      celebration = celebration,
      onContinue = onContinue
    )
  }
}

@Composable
private fun P5RankUpCinematicOverlay(
  celebration: RankUpCelebration,
  onContinue: () -> Unit
) {
  BackHandler(onBack = onContinue)

  val slashEnter = remember(celebration) { Animatable(0f) }
  val chainSlide = remember(celebration) { Animatable(0f) }
  val cardEnter = remember(celebration) { Animatable(0f) }
  val bannerEnter = remember(celebration) { Animatable(0f) }
  val newStarPop = remember(celebration) { Animatable(0f) }
  val density = LocalDensity.current.density

  val infinite = rememberInfiniteTransition(label = "p5_rankup_ambient")
  val chainShift by infinite.animateFloat(
    initialValue = 0f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(
      animation = tween(3200, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse
    ),
    label = "p5_chain_sway"
  )
  val burstPulse by infinite.animateFloat(
    initialValue = 0f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(
      animation = tween(1600, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse
    ),
    label = "p5_burst_pulse"
  )

  LaunchedEffect(celebration) {
    slashEnter.snapTo(0f)
    chainSlide.snapTo(0f)
    cardEnter.snapTo(0f)
    bannerEnter.snapTo(0f)
    newStarPop.snapTo(0f)

    launch { slashEnter.animateTo(1f, tween(240, easing = FastOutSlowInEasing)) }
    launch {
      delay(40L)
      chainSlide.animateTo(1f, tween(340, easing = FastOutSlowInEasing))
    }
    launch {
      delay(60L)
      cardEnter.animateTo(1f, spring(dampingRatio = 0.68f, stiffness = Spring.StiffnessMediumLow))
    }
    launch {
      delay(140L)
      bannerEnter.animateTo(1f, spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMedium))
    }
    delay(240L)
    newStarPop.animateTo(1.45f, tween(140, easing = FastOutSlowInEasing))
    newStarPop.animateTo(1f, spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMedium))
  }

  BoxWithConstraints(
    modifier = Modifier
      .fillMaxSize()
      .background(
        Brush.verticalGradient(
          colors = listOf(Color(0xFF14161D), Color(0xFF0E1015), Color(0xFF07080B))
        )
      )
      .clickable(
        interactionSource = remember { MutableInteractionSource() },
        indication = null,
        onClick = onContinue
      )
      .systemBarsPadding()
  ) {
    val isLandscape = maxWidth > maxHeight
    val cardWidth = if (isLandscape) {
      (maxHeight * 0.44f).coerceIn(136.dp, 196.dp)
    } else {
      (maxWidth * 0.42f).coerceIn(146.dp, 196.dp)
    }
    val cardHeight = cardWidth * 1.48f

    // Persona 5 Royal jagged Phantom Red shards & crisscrossing dark-gray iron chains (Image 4)
    Canvas(modifier = Modifier.fillMaxSize()) {
      val w = size.width
      val h = size.height
      if (w <= 1f || h <= 1f) return@Canvas
      val sp = slashEnter.value.coerceIn(0f, 1f)
      val cp = chainSlide.value.coerceIn(0f, 1f)
      val sway = (chainShift - 0.5f) * 14.dp.toPx()

      // Bold Phantom Red diagonal shards sweeping across the dark backdrop
      val redShard1 = Path().apply {
        moveTo(0f, h * 0.62f)
        lineTo(w * 0.48f * sp, h)
        lineTo(0f, h)
        close()
      }
      drawPath(redShard1, color = Color(0xFFFF0014).copy(alpha = 0.94f * sp))

      val redShard2 = Path().apply {
        moveTo(w * 0.25f, h)
        lineTo(w, h * 0.08f)
        lineTo(w, h * 0.42f)
        lineTo(w * 0.58f, h)
        close()
      }
      drawPath(redShard2, color = Color(0xFFFF0014).copy(alpha = 0.92f * sp))

      // Subtle black halftone starburst accent behind left card
      drawP5SpikyBurst(
        center = Offset(if (isLandscape) w * 0.22f else w * 0.5f, if (isLandscape) h * 0.52f else h * 0.31f),
        outerRadius = size.minDimension * (0.28f + 0.03f * burstPulse),
        innerRadius = size.minDimension * 0.14f,
        points = 10,
        rotationDeg = burstPulse * 12f,
        color = Color.Black.copy(alpha = 0.55f * sp)
      )

      // Crisscrossing dark-gray iron chains (characteristic Persona 5 Confidant Rank-Up overlay)
      drawP5ChainStreak(
        start = Offset(-w * 0.08f, h * 0.48f + sway),
        end = Offset(w * 0.68f, -h * 0.06f + sway),
        progress = cp,
        linkSize = 22.dp.toPx(),
        color = Color(0xFF45464E)
      )
      drawP5ChainStreak(
        start = Offset(w * 0.44f, -h * 0.08f - sway * 0.5f),
        end = Offset(w * 1.06f, h * 0.42f - sway * 0.5f),
        progress = cp,
        linkSize = 30.dp.toPx(),
        color = Color(0xFF3A3B42)
      )
      drawP5ChainStreak(
        start = Offset(-w * 0.06f, h * 0.68f - sway),
        end = Offset(w * 0.82f, h * 1.06f - sway),
        progress = cp,
        linkSize = 24.dp.toPx(),
        color = Color(0xFF34353C)
      )
    }

    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(horizontal = 18.dp, vertical = 18.dp)
    ) {
      if (isLandscape) {
        Row(
          modifier = Modifier
            .align(Alignment.Center)
            .fillMaxWidth()
            .widthIn(max = 860.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.Center
        ) {
          ArcanaCardCanvas(
            arcanaName = celebration.arcana,
            borderWidth = 3.dp,
            cornerRadius = 2.dp,
            modifier = Modifier
              .size(width = cardWidth, height = cardHeight)
              .graphicsLayer {
                val c = cardEnter.value
                alpha = c.coerceIn(0f, 1f)
                scaleX = 0.78f + 0.22f * c
                scaleY = 0.78f + 0.22f * c
                rotationZ = -8f - (1f - c) * 16f
                rotationY = (1f - c.coerceIn(0f, 1f)) * -28f
                cameraDistance = 14f * density
                shadowElevation = 24f
              }
              .border(3.dp, Color.White, RoundedCornerShape(2.dp))
          )
          Spacer(modifier = Modifier.width(18.dp))
          P5RankUpBannerBlock(
            celebration = celebration,
            compact = false,
            bannerProgress = bannerEnter.value,
            newStarScale = newStarPop.value
          )
        }
      } else {
        Column(
          modifier = Modifier
            .align(Alignment.Center)
            .fillMaxWidth()
            .widthIn(max = 460.dp)
            .padding(bottom = 40.dp),
          horizontalAlignment = Alignment.CenterHorizontally
        ) {
          ArcanaCardCanvas(
            arcanaName = celebration.arcana,
            borderWidth = 3.dp,
            cornerRadius = 2.dp,
            modifier = Modifier
              .size(width = cardWidth, height = cardHeight)
              .graphicsLayer {
                val c = cardEnter.value
                alpha = c.coerceIn(0f, 1f)
                scaleX = 0.78f + 0.22f * c
                scaleY = 0.78f + 0.22f * c
                rotationZ = -8f - (1f - c) * 16f
                rotationY = (1f - c.coerceIn(0f, 1f)) * -28f
                cameraDistance = 14f * density
                shadowElevation = 24f
              }
              .border(3.dp, Color.White, RoundedCornerShape(2.dp))
          )
          Spacer(modifier = Modifier.height(14.dp))
          P5RankUpBannerBlock(
            celebration = celebration,
            compact = true,
            bannerProgress = bannerEnter.value,
            newStarScale = newStarPop.value
          )
        }
      }

      // P5-style Close / OK pill bottom-right
      Row(
        modifier = Modifier
          .align(Alignment.BottomEnd)
          .heightIn(min = 48.dp)
          .graphicsLayer { rotationZ = -3f }
          .shadow(4.dp)
          .background(Color.White)
          .border(2.5.dp, Color.Black)
          .clickable(role = Role.Button, onClick = onContinue)
          .minimumInteractiveComponentSize()
          .padding(horizontal = 14.dp, vertical = 8.dp)
          .testTag("btn_close_cinematic"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
      ) {
        Text(
          text = "✕",
          style = TextStyle(
            fontFamily = PlusJakartaFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 15.sp,
            color = P5Accent
          )
        )
        Text(
          text = "Close",
          style = TextStyle(
            fontFamily = AntonFontFamily,
            fontStyle = FontStyle.Italic,
            fontSize = 20.sp,
            color = Color.Black
          )
        )
      }
    }
  }
}

private fun DrawScope.drawP5ChainStreak(
  start: Offset,
  end: Offset,
  progress: Float,
  linkSize: Float,
  color: Color
) {
  if (progress <= 0.01f) return
  val dx = end.x - start.x
  val dy = end.y - start.y
  val dist = kotlin.math.hypot(dx, dy).coerceAtLeast(1f)
  val angleDeg = Math.toDegrees(kotlin.math.atan2(dy.toDouble(), dx.toDouble())).toFloat()
  val step = linkSize * 1.15f
  val count = (dist / step).toInt().coerceAtLeast(1)
  val drawCount = (count * progress).toInt().coerceAtLeast(1)

  for (i in 0 until drawCount) {
    val t = i.toFloat() / count.toFloat()
    val cx = start.x + dx * t
    val cy = start.y + dy * t
    rotate(degrees = angleDeg, pivot = Offset(cx, cy)) {
      if (i % 2 == 0) {
        drawRoundRect(
          color = Color.Black.copy(alpha = 0.65f),
          topLeft = Offset(cx - linkSize * 0.55f + 3f, cy - linkSize * 0.28f + 3f),
          size = Size(linkSize * 1.1f, linkSize * 0.56f),
          cornerRadius = CornerRadius(linkSize * 0.16f, linkSize * 0.16f),
          style = Stroke(width = linkSize * 0.22f)
        )
        drawRoundRect(
          color = color,
          topLeft = Offset(cx - linkSize * 0.55f, cy - linkSize * 0.28f),
          size = Size(linkSize * 1.1f, linkSize * 0.56f),
          cornerRadius = CornerRadius(linkSize * 0.16f, linkSize * 0.16f),
          style = Stroke(width = linkSize * 0.18f)
        )
      } else {
        drawLine(
          color = color.copy(alpha = 0.92f),
          start = Offset(cx - linkSize * 0.45f, cy),
          end = Offset(cx + linkSize * 0.45f, cy),
          strokeWidth = linkSize * 0.18f,
          cap = StrokeCap.Round
        )
      }
    }
  }
}

@Composable
private fun P5RankUpBannerBlock(
  celebration: RankUpCelebration,
  compact: Boolean,
  bannerProgress: Float,
  newStarScale: Float
) {
  val isDoubleDigit = celebration.newRank >= 10
  val rankNumSize = if (compact) {
    if (isDoubleDigit) 82.sp else 96.sp
  } else {
    if (isDoubleDigit) 96.sp else 114.sp
  }

  Column(
    modifier = Modifier.graphicsLayer {
      val b = bannerProgress
      alpha = b.coerceIn(0f, 1f)
      translationX = (1f - b) * 40f
      rotationZ = -4.5f
    },
    horizontalAlignment = Alignment.Start
  ) {
    // Angled white/black "CONFIDANT" tag + role (Image 4 top bar)
    Row(
      modifier = Modifier
        .shadow(6.dp)
        .background(Color.White)
        .border(2.dp, Color.Black)
        .padding(horizontal = 10.dp, vertical = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      Box(
        modifier = Modifier
          .background(Color.Black)
          .padding(horizontal = 6.dp, vertical = 2.dp)
      ) {
        Text(
          text = "CONFIDANT",
          style = TextStyle(
            fontFamily = AntonFontFamily,
            fontStyle = FontStyle.Italic,
            fontSize = if (compact) 11.sp else 13.sp,
            color = Color.White
          )
        )
      }
      Text(
        text = celebration.role.ifBlank { celebration.name },
        style = TextStyle(
          fontFamily = PlusJakartaFontFamily,
          fontWeight = FontWeight.ExtraBold,
          fontSize = if (compact) 15.sp else 17.sp,
          color = Color.Black
        ),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
    }

    Spacer(modifier = Modifier.height(6.dp))

    // Charcoal skewed main block: ARCANA <Name> + 10 Stars + GIANT Yellow Rank numeral
    Box(
      modifier = Modifier
        .shadow(8.dp)
        .background(Color(0xFF1D1D22))
        .border(2.5.dp, Color.Black)
        .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            Text(
              text = "ARCANA",
              style = TextStyle(
                fontFamily = AntonFontFamily,
                fontStyle = FontStyle.Italic,
                fontSize = if (compact) 11.sp else 13.sp,
                color = Color.White
              ),
              modifier = Modifier.padding(bottom = 5.dp)
            )
            Text(
              text = celebration.arcana,
              style = TextStyle(
                fontFamily = AntonFontFamily,
                fontStyle = FontStyle.Italic,
                fontSize = if (compact) 26.sp else 32.sp,
                lineHeight = if (compact) 28.sp else 34.sp,
                color = Color(0xFFFFE600),
                shadow = Shadow(color = Color.Black, offset = Offset(3f, 3f), blurRadius = 2f)
              ),
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
          }

          Row(
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            for (i in 1..10) {
              val filled = i <= celebration.newRank
              val isNewest = i == celebration.newRank
              Text(
                text = "★",
                fontSize = if (compact) 16.sp else 19.sp,
                color = if (filled) Color(0xFFFFE600) else Color(0xFF4A4A52),
                modifier = if (isNewest) {
                  Modifier.graphicsLayer {
                    val s = newStarScale.coerceAtLeast(0.1f)
                    scaleX = s
                    scaleY = s
                  }
                } else Modifier
              )
            }
          }
        }

        Row(verticalAlignment = Alignment.Bottom) {
          Text(
            text = "RANK",
            style = TextStyle(
              fontFamily = AntonFontFamily,
              fontStyle = FontStyle.Italic,
              fontSize = if (compact) 12.sp else 14.sp,
              color = Color.White
            ),
            modifier = Modifier.padding(bottom = 12.dp)
          )
          Spacer(modifier = Modifier.width(3.dp))
          Text(
            text = "${celebration.newRank}",
            style = TextStyle(
              fontFamily = AntonFontFamily,
              fontStyle = FontStyle.Italic,
              fontSize = rankNumSize,
              lineHeight = rankNumSize,
              color = Color(0xFFFFE600),
              shadow = Shadow(color = Color.Black, offset = Offset(5f, 5f), blurRadius = 2f)
            )
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(6.dp))

    // Clean companion bond tag underneath (without confidant ability cards)
    Box(
      modifier = Modifier
        .background(Color(0xFF0A0A0D))
        .border(1.8.dp, P5Accent)
        .padding(horizontal = 12.dp, vertical = 5.dp)
    ) {
      Text(
        text = "✦  ${celebration.name} — Bond Strengthened",
        style = TextStyle(
          fontFamily = PlusJakartaFontFamily,
          fontWeight = FontWeight.ExtraBold,
          fontSize = if (compact) 13.sp else 15.sp,
          color = Color.White
        )
      )
    }
  }
}

@Composable
private fun P4RankUpCinematicOverlay(
  celebration: RankUpCelebration,
  onContinue: () -> Unit
) {
  BackHandler(onBack = onContinue)

  val cardEnter = remember(celebration) { Animatable(0f) }
  val rankEnter = remember(celebration) { Animatable(0f) }
  val newStarPop = remember(celebration) { Animatable(0f) }
  val infinite = rememberInfiniteTransition(label = "p4_rankup_ambient")
  val slowSpin by infinite.animateFloat(
    initialValue = 0f,
    targetValue = 360f,
    animationSpec = infiniteRepeatable(
      animation = tween(14000, easing = LinearEasing),
      repeatMode = RepeatMode.Restart
    ),
    label = "p4_rankup_flower"
  )

  LaunchedEffect(celebration) {
    cardEnter.snapTo(0f)
    rankEnter.snapTo(0f)
    newStarPop.snapTo(0f)

    launch { cardEnter.animateTo(1f, spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow)) }
    launch {
      delay(110L)
      rankEnter.animateTo(1f, spring(dampingRatio = 0.76f, stiffness = Spring.StiffnessMedium))
    }
    delay(200L)
    newStarPop.animateTo(1.4f, tween(140))
    newStarPop.animateTo(1f, spring(dampingRatio = 0.56f, stiffness = Spring.StiffnessMedium))
  }

  BoxWithConstraints(
    modifier = Modifier
      .fillMaxSize()
      .background(
        Brush.radialGradient(
          colors = listOf(Color(0xFFFFF44F), Color(0xFFFFD812), Color(0xFFF59E0B))
        )
      )
      .clickable(
        interactionSource = remember { MutableInteractionSource() },
        indication = null,
        onClick = onContinue
      )
      .systemBarsPadding()
  ) {
    val isLandscape = maxWidth > maxHeight
    val cardWidth = if (isLandscape) {
      (maxHeight * 0.44f).coerceIn(140.dp, 198.dp)
    } else {
      (maxWidth * 0.44f).coerceIn(150.dp, 198.dp)
    }
    val cardHeight = cardWidth * 1.48f

    Canvas(modifier = Modifier.fillMaxSize()) {
      val w = size.width
      val h = size.height
      if (w <= 1f || h <= 1f) return@Canvas

      // Radiating warm sunbeam wedges centered behind card
      val sunCenter = Offset(w * 0.5f, h * 0.38f)
      val beamReach = size.maxDimension * 0.85f
      val sweep = rankEnter.value.coerceIn(0f, 1f)
      for (i in 0 until 12) {
        val a1 = ((i * 30f) + slowSpin * 0.35f) * (kotlin.math.PI.toFloat() / 180f)
        val a2 = ((i * 30f + 13f) + slowSpin * 0.35f) * (kotlin.math.PI.toFloat() / 180f)
        val rayPath = Path().apply {
          moveTo(sunCenter.x, sunCenter.y)
          lineTo(sunCenter.x + kotlin.math.cos(a1) * beamReach, sunCenter.y + kotlin.math.sin(a1) * beamReach)
          lineTo(sunCenter.x + kotlin.math.cos(a2) * beamReach, sunCenter.y + kotlin.math.sin(a2) * beamReach)
          close()
        }
        drawPath(rayPath, color = Color.White.copy(alpha = 0.14f * sweep))
      }

      // Subtle horizontal broadcast scanlines
      var scanY = 0f
      val scanStep = 10.dp.toPx()
      while (scanY < h) {
        drawLine(
          color = Color.Black.copy(alpha = 0.04f),
          start = Offset(0f, scanY),
          end = Offset(w, scanY),
          strokeWidth = 1.dp.toPx()
        )
        scanY += scanStep
      }

      val stripeBandH = 34.dp.toPx()
      val eachH = stripeBandH / P4RainbowColors.size.toFloat()
      P4RainbowColors.forEachIndexed { idx, col ->
        drawRect(
          color = col.copy(alpha = 0.90f),
          topLeft = Offset(0f, h * 0.10f + idx * eachH),
          size = Size(w * sweep, eachH + 0.5f)
        )
      }
      drawP4FlowerIcon(
        center = Offset(w - 46.dp.toPx(), h * 0.14f),
        petalRadius = 36.dp.toPx(),
        rotationDeg = slowSpin,
        alpha = 0.92f
      )
    }

    Column(
      modifier = Modifier
        .align(Alignment.Center)
        .fillMaxWidth()
        .padding(horizontal = 24.dp, vertical = 20.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      Box(
        modifier = Modifier
          .clip(RoundedCornerShape(6.dp))
          .background(Color(0xFFE87800))
          .border(2.5.dp, P4Ink, RoundedCornerShape(6.dp))
          .padding(10.dp)
          .graphicsLayer {
            val c = cardEnter.value
            alpha = c.coerceIn(0f, 1f)
            scaleX = 0.82f + 0.18f * c
            scaleY = 0.82f + 0.18f * c
          }
      ) {
        ArcanaCardCanvas(
          arcanaName = celebration.arcana,
          borderWidth = 2.dp,
          cornerRadius = 3.dp,
          modifier = Modifier.size(width = cardWidth, height = cardHeight)
        )
      }

      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.graphicsLayer {
          val r = rankEnter.value
          alpha = r.coerceIn(0f, 1f)
          translationY = (1f - r) * 20f
        }
      ) {
        Text(
          text = if (celebration.newRank >= 10) "RANK MAX!" else "RANK ${celebration.newRank}",
          style = TextStyle(
            fontFamily = AntonFontFamily,
            fontStyle = FontStyle.Italic,
            fontSize = 46.sp,
            color = P4Ink,
            shadow = Shadow(color = Color.White, offset = Offset(3f, 3f), blurRadius = 0f)
          )
        )
        Box(
          modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .background(Color(0xFF333333))
            .padding(horizontal = 16.dp, vertical = 6.dp)
        ) {
          Text(
            text = "${celebration.arcana}  //  ${celebration.name}",
            style = TextStyle(
              fontFamily = PlayfairFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 18.sp,
              color = Color.White
            )
          )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
          for (i in 1..10) {
            val filled = i <= celebration.newRank
            val isNewest = i == celebration.newRank
            Text(
              text = "★",
              fontSize = 20.sp,
              color = if (filled) Color(0xFFCC5800) else Color.Black.copy(alpha = 0.22f),
              modifier = if (isNewest) {
                Modifier.graphicsLayer {
                  val s = newStarPop.value.coerceAtLeast(0.1f)
                  scaleX = s
                  scaleY = s
                }
              } else Modifier
            )
          }
        }
      }
    }

    P3OkButton(
      onClick = onContinue,
      testTag = "btn_close_cinematic",
      badgeColor = Color(0xFFE87800),
      modifier = Modifier
        .align(Alignment.BottomEnd)
        .padding(horizontal = 20.dp, vertical = 18.dp)
    )
  }
}

@Composable
private fun P3RankUpCinematicOverlay(
  celebration: RankUpCelebration,
  onContinue: () -> Unit
) {
  BackHandler(onBack = onContinue)

  val colEnter = remember(celebration) { Animatable(0f) }
  val bandEnter = remember(celebration) { Animatable(0f) }
  val shardEnter = remember(celebration) { Animatable(0f) }
  val cardEnter = remember(celebration) { Animatable(0f) }
  val rankEnter = remember(celebration) { Animatable(0f) }
  val newStarPop = remember(celebration) { Animatable(0f) }
  val shockwaveProgress = remember(celebration) { Animatable(0f) }

  val infinite = rememberInfiniteTransition(label = "rankup_ambient")
  val sparklePulse by infinite.animateFloat(
    initialValue = 0f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(
      animation = tween(1800, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse
    ),
    label = "sparkle_pulse"
  )
  val motePhase by infinite.animateFloat(
    initialValue = 0f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(
      animation = tween(5400, easing = LinearEasing),
      repeatMode = RepeatMode.Restart
    ),
    label = "mote_phase"
  )

  LaunchedEffect(celebration) {
    colEnter.snapTo(0f)
    bandEnter.snapTo(0f)
    shardEnter.snapTo(0f)
    cardEnter.snapTo(0f)
    rankEnter.snapTo(0f)
    newStarPop.snapTo(0f)
    shockwaveProgress.snapTo(0f)

    launch { colEnter.animateTo(1f, tween(240, easing = FastOutSlowInEasing)) }
    launch {
      delay(45L)
      bandEnter.animateTo(1f, tween(240, easing = FastOutSlowInEasing))
    }
    launch {
      delay(80L)
      shardEnter.animateTo(1f, tween(260, easing = FastOutSlowInEasing))
    }
    launch {
      delay(60L)
      cardEnter.animateTo(1f, spring(dampingRatio = 0.68f, stiffness = Spring.StiffnessMediumLow))
    }
    launch {
      delay(150L)
      rankEnter.animateTo(1f, spring(dampingRatio = 0.76f, stiffness = Spring.StiffnessMedium))
    }
    delay(210L)
    launch { shockwaveProgress.animateTo(1f, tween(540, easing = FastOutSlowInEasing)) }
    newStarPop.animateTo(1.42f, tween(140, easing = FastOutSlowInEasing))
    newStarPop.animateTo(1f, spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMedium))
  }

  BoxWithConstraints(
    modifier = Modifier
      .fillMaxSize()
      .background(
        Brush.verticalGradient(
          colors = listOf(Color(0xFF061634), Color(0xFF071B3E), Color(0xFF030B1B))
        )
      )
      .clickable(
        interactionSource = remember { MutableInteractionSource() },
        indication = null,
        onClick = onContinue
      )
      .systemBarsPadding()
  ) {
    val isLandscape = maxWidth > maxHeight
    val cardWidth = if (isLandscape) {
      (maxHeight * 0.44f).coerceIn(145.dp, 210.dp)
    } else {
      (maxWidth * 0.44f).coerceIn(155.dp, 210.dp)
    }
    val cardHeight = cardWidth * 1.48f

    // Choreographed P3R cobalt column, sweeping cyan band, electric shards & twinkling sparkles
    Canvas(modifier = Modifier.fillMaxSize()) {
      val w = size.width
      val h = size.height
      if (w <= 1f || h <= 1f) return@Canvas

      // 1. Vertical royal blue column behind card (animates top-to-bottom)
      val colLeft = if (isLandscape) w * 0.11f else w * 0.22f
      val colRight = if (isLandscape) w * 0.34f else w * 0.78f
      val colP = colEnter.value.coerceIn(0f, 1f)
      drawRect(
        color = Color(0xFF1A5AF0).copy(alpha = 0.88f * colP),
        topLeft = Offset(colLeft, 0f),
        size = Size(colRight - colLeft, h * colP)
      )

      // 2. Horizontal cyan ribbon behind rank info (sweeps left-to-right)
      val bandTop = if (isLandscape) h * 0.56f else h * 0.59f
      val bandBottom = if (isLandscape) h * 0.71f else h * 0.73f
      val bandP = bandEnter.value.coerceIn(0f, 1f)
      drawRect(
        color = Color(0xFF0099D6).copy(alpha = 0.88f * bandP),
        topLeft = Offset(0f, bandTop),
        size = Size(w * bandP, bandBottom - bandTop)
      )

      // 3. Dark royal angled accent shard at lower-left
      val shardP = shardEnter.value.coerceIn(0f, 1f)
      val shardSlide = (1f - shardP) * 48.dp.toPx()
      val leftShard = Path().apply {
        moveTo(0f, h * 0.74f + shardSlide)
        lineTo(w * 0.12f, h * 0.70f + shardSlide)
        lineTo(w * 0.18f, h)
        lineTo(0f, h)
        close()
      }
      drawPath(leftShard, color = Color(0xFF0020A8).copy(alpha = 0.90f * shardP))

      // 4. Electric cobalt diagonal polygon shard behind the giant Rank Number
      val rankShardShiftX = (1f - shardP) * w * 0.14f
      val rankShard = if (isLandscape) {
        Path().apply {
          moveTo(w * 0.38f + rankShardShiftX, h * 0.35f)
          lineTo(w * 0.59f + rankShardShiftX, h * 0.43f)
          lineTo(w * 0.47f + rankShardShiftX, h * 0.86f)
          lineTo(w * 0.25f + rankShardShiftX, h * 0.76f)
          close()
        }
      } else {
        Path().apply {
          moveTo(w * 0.26f + rankShardShiftX, h * 0.44f)
          lineTo(w * 0.62f + rankShardShiftX, h * 0.50f)
          lineTo(w * 0.48f + rankShardShiftX, h * 0.83f)
          lineTo(w * 0.12f + rankShardShiftX, h * 0.77f)
          close()
        }
      }
      drawPath(rankShard, color = Color(0xFF002CFF).copy(alpha = 0.92f * shardP))

      // 5. Animated twinkling four-point P3R sparkle bursts & drifting light motes
      val s1 = 0.82f + 0.32f * sparklePulse
      val s2 = 1.14f - 0.32f * sparklePulse
      drawFourPointSparkle(Offset(w * 0.17f, h * 0.08f), 7.dp.toPx() * s1, P3Accent.copy(alpha = shardP))
      drawFourPointSparkle(Offset(w * 0.51f, h * 0.36f), 6.dp.toPx() * s2, P3Accent.copy(alpha = shardP))
      drawFourPointSparkle(Offset(w * 0.19f, h * 0.88f), 5.5.dp.toPx() * s1, Color.White.copy(alpha = shardP))
      drawFourPointSparkle(Offset(w * 0.41f, h * 0.27f), 4.5.dp.toPx() * s2, Color.White.copy(alpha = 0.9f * shardP))
      drawFourPointSparkle(Offset(w * 0.77f, h * 0.47f), 5.dp.toPx() * s1, P3Accent.copy(alpha = 0.85f * shardP))

      listOf(
        Offset(w * 0.43f, h * 0.20f),
        Offset(w * 0.48f, h * 0.15f),
        Offset(w * 0.54f, h * 0.11f),
        Offset(w * 0.58f, h * 0.08f),
        Offset(w * 0.29f, h * 0.86f)
      ).forEachIndexed { idx, pt ->
        val driftY = sin((motePhase + idx * 0.19f) * 2.0 * PI).toFloat() * 6.dp.toPx()
        val driftAlpha = (0.45f + 0.45f * sin((motePhase + idx * 0.27f) * 2.0 * PI).toFloat()).coerceIn(0.2f, 0.9f)
        drawCircle(
          color = P3Accent.copy(alpha = driftAlpha * shardP),
          radius = (1.6f + (idx % 2) * 0.8f).dp.toPx(),
          center = Offset(pt.x, pt.y + driftY)
        )
      }
    }

    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(horizontal = 20.dp, vertical = 18.dp)
    ) {
      if (isLandscape) {
        // 16:9 side-by-side matching Image 2 directly
        Row(
          modifier = Modifier
            .align(Alignment.Center)
            .fillMaxWidth()
            .widthIn(max = 840.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.Center
        ) {
          RankUpCardWithHalo(
            arcanaName = celebration.arcana,
            newRank = celebration.newRank,
            cardWidth = cardWidth,
            cardHeight = cardHeight,
            cardEnterProgress = cardEnter.value,
            newStarScale = newStarPop.value,
            shockwaveProgress = shockwaveProgress.value
          )
          Spacer(modifier = Modifier.width(6.dp))
          RankUpNumberAndBanner(
            newRank = celebration.newRank,
            arcana = celebration.arcana,
            role = celebration.role,
            compact = false,
            modifier = Modifier
              .padding(top = 48.dp)
              .graphicsLayer {
                val r = rankEnter.value
                alpha = r.coerceIn(0f, 1f)
                translationX = (1f - r) * 44f
                scaleX = 0.94f + 0.06f * r
                scaleY = 0.94f + 0.06f * r
              }
          )
        }
      } else {
        // Portrait composition preserving card halo + giant overlapping number + banner across cyan band
        Column(
          modifier = Modifier
            .align(Alignment.Center)
            .fillMaxWidth()
            .widthIn(max = 460.dp)
            .padding(bottom = 36.dp),
          horizontalAlignment = Alignment.CenterHorizontally
        ) {
          RankUpCardWithHalo(
            arcanaName = celebration.arcana,
            newRank = celebration.newRank,
            cardWidth = cardWidth,
            cardHeight = cardHeight,
            cardEnterProgress = cardEnter.value,
            newStarScale = newStarPop.value,
            shockwaveProgress = shockwaveProgress.value
          )
          RankUpNumberAndBanner(
            newRank = celebration.newRank,
            arcana = celebration.arcana,
            role = celebration.role,
            compact = true,
            modifier = Modifier
              .offset(y = (-14).dp)
              .graphicsLayer {
                val r = rankEnter.value
                alpha = r.coerceIn(0f, 1f)
                translationX = (1f - r) * 38f
                scaleX = 0.94f + 0.06f * r
                scaleY = 0.94f + 0.06f * r
              }
          )
        }
      }

      P3OkButton(
        onClick = onContinue,
        testTag = "btn_close_cinematic",
        modifier = Modifier.align(Alignment.BottomEnd)
      )
    }
  }
}

@Composable
private fun RankUpCardWithHalo(
  arcanaName: String,
  newRank: Int,
  cardWidth: Dp,
  cardHeight: Dp,
  cardEnterProgress: Float,
  newStarScale: Float,
  shockwaveProgress: Float
) {
  val haloWidth = cardWidth * 1.72f
  val haloHeight = cardHeight * 1.32f
  val density = LocalDensity.current.density

  Box(
    modifier = Modifier.size(width = haloWidth, height = haloHeight),
    contentAlignment = Alignment.Center
  ) {
    // Unfilled stars sit behind the card along the tilted 10-star halo
    Canvas(modifier = Modifier.fillMaxSize()) {
      if (size.width <= 1f || size.height <= 1f) return@Canvas
      drawHaloStars(
        newRank = newRank,
        drawFilledOnly = false,
        cardW = cardWidth.toPx(),
        cardH = cardHeight.toPx(),
        newStarScale = newStarScale,
        shockwaveProgress = shockwaveProgress
      )
    }

    ArcanaCardCanvas(
      arcanaName = arcanaName,
      borderWidth = 1.5.dp,
      cornerRadius = 3.dp,
      modifier = Modifier
        .size(width = cardWidth, height = cardHeight)
        .graphicsLayer {
          val clamped = cardEnterProgress.coerceIn(0f, 1.25f)
          val s = 0.78f + 0.22f * cardEnterProgress
          scaleX = s
          scaleY = s
          alpha = clamped.coerceIn(0f, 1f)
          rotationY = (1f - cardEnterProgress.coerceIn(0f, 1f)) * -32f
          rotationZ = -9f - (1f - cardEnterProgress) * 14f
          cameraDistance = 16f * density
          shadowElevation = 22f
        }
    )

    // Earned solid white glowing stars sit in front (matching Star #1 at bottom-left of card in Image 2)
    Canvas(modifier = Modifier.fillMaxSize()) {
      if (size.width <= 1f || size.height <= 1f) return@Canvas
      drawHaloStars(
        newRank = newRank,
        drawFilledOnly = true,
        cardW = cardWidth.toPx(),
        cardH = cardHeight.toPx(),
        newStarScale = newStarScale,
        shockwaveProgress = shockwaveProgress
      )
    }
  }
}

private fun DrawScope.drawHaloStars(
  newRank: Int,
  drawFilledOnly: Boolean,
  cardW: Float,
  cardH: Float,
  newStarScale: Float,
  shockwaveProgress: Float
) {
  val cx = size.width * 0.5f
  val cy = size.height * 0.5f
  val rx = cardW * 0.72f
  val ry = cardH * 0.57f
  val startDeg = 122.0
  val stepDeg = 27.5

  for (i in 0 until 10) {
    val starNumber = i + 1
    val filled = starNumber <= newRank
    if (filled != drawFilledOnly) continue

    val angleRad = Math.toRadians(startDeg + i * stepDeg)
    val sx = cx + (rx * cos(angleRad)).toFloat()
    val sy = cy + (ry * sin(angleRad)).toFloat()

    if (filled) {
      val isNewest = starNumber == newRank
      val popScale = if (isNewest) newStarScale.coerceAtLeast(0.05f) else 1f
      val outerR = 19.dp.toPx() * popScale
      val innerR = 7.6.dp.toPx() * popScale

      if (isNewest && shockwaveProgress in 0.01f..0.99f) {
        val ringR = (14.dp + 30.dp * shockwaveProgress).toPx()
        val ringAlpha = (1f - shockwaveProgress) * 0.85f
        drawCircle(
          color = P3Accent.copy(alpha = ringAlpha),
          radius = ringR,
          center = Offset(sx, sy),
          style = Stroke(width = 2.5.dp.toPx() * (1f - shockwaveProgress * 0.5f))
        )
      }

      drawPath(
        path = createFivePointStarPath(Offset(sx, sy), outerR * 1.32f, innerR * 1.32f, -10f),
        color = P3Accent.copy(alpha = 0.34f)
      )
      drawPath(
        path = createFivePointStarPath(Offset(sx, sy), outerR, innerR, -10f),
        color = Color.White
      )
    } else {
      val outerR = 13.5.dp.toPx()
      val innerR = 5.4.dp.toPx()
      val starPath = createFivePointStarPath(Offset(sx, sy), outerR, innerR, -10f)
      drawPath(starPath, color = Color(0xFF071A3C).copy(alpha = 0.92f))
      drawPath(starPath, color = Color(0xFFD0E3FA), style = Stroke(width = 1.8.dp.toPx()))
    }
  }
}

private fun createFivePointStarPath(
  center: Offset,
  outerRadius: Float,
  innerRadius: Float,
  rotationDeg: Float
): Path {
  val path = Path()
  val baseAngle = Math.toRadians(-90.0 + rotationDeg)
  val step = PI / 5.0
  for (i in 0 until 10) {
    val r = if (i % 2 == 0) outerRadius else innerRadius
    val a = baseAngle + i * step
    val x = center.x + (r * cos(a)).toFloat()
    val y = center.y + (r * sin(a)).toFloat()
    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
  }
  path.close()
  return path
}

private fun DrawScope.drawFourPointSparkle(
  center: Offset,
  radius: Float,
  color: Color
) {
  val inner = radius * 0.24f
  val path = Path().apply {
    moveTo(center.x, center.y - radius)
    lineTo(center.x + inner, center.y - inner)
    lineTo(center.x + radius, center.y)
    lineTo(center.x + inner, center.y + inner)
    lineTo(center.x, center.y + radius)
    lineTo(center.x - inner, center.y + inner)
    lineTo(center.x - radius, center.y)
    lineTo(center.x - inner, center.y - inner)
    close()
  }
  drawPath(path, color = color)
}

@Composable
private fun RankUpNumberAndBanner(
  newRank: Int,
  arcana: String,
  role: String,
  compact: Boolean,
  modifier: Modifier = Modifier
) {
  val isDoubleDigit = newRank >= 10
  val numberSize = when {
    compact && isDoubleDigit -> 102.sp
    compact -> 118.sp
    isDoubleDigit -> 118.sp
    else -> 138.sp
  }
  val arcanaSize = when {
    arcana.length >= 13 -> if (compact) 26.sp else 32.sp
    compact -> 34.sp
    else -> 42.sp
  }

  Row(
    modifier = modifier,
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.Center
  ) {
    Text(
      text = "$newRank",
      style = TextStyle(
        fontFamily = AntonFontFamily,
        fontSize = numberSize,
        lineHeight = numberSize,
        letterSpacing = if (isDoubleDigit) (-4).sp else 0.sp,
        color = Color.White,
        shadow = Shadow(
          color = Color(0x8800102A),
          offset = Offset(4f, 6f),
          blurRadius = 6f
        )
      )
    )
    Spacer(modifier = Modifier.width(if (compact) 10.dp else 14.dp))
    Column(horizontalAlignment = Alignment.Start) {
      Text(
        text = "RANK",
        style = TextStyle(
          fontFamily = PlusJakartaFontFamily,
          fontWeight = FontWeight.ExtraBold,
          fontSize = if (compact) 15.sp else 17.sp,
          letterSpacing = 0.8.sp,
          color = Color.White
        )
      )
      Text(
        text = arcana,
        style = TextStyle(
          fontFamily = PlusJakartaFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = arcanaSize,
          lineHeight = arcanaSize,
          color = Color.White
        ),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
      Spacer(modifier = Modifier.height(5.dp))
      Box(
        modifier = Modifier
          .widthIn(min = if (compact) 145.dp else 190.dp)
          .background(Color(0xFF0E1624))
          .padding(horizontal = 14.dp, vertical = 5.dp)
      ) {
        Text(
          text = role,
          style = TextStyle(
            fontFamily = PlusJakartaFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = if (compact) 13.sp else 15.sp,
            color = Color(0xFF14CCFF)
          ),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
      }
    }
  }
}

@Composable
fun ReverseBondCinematicOverlay(
  celebration: ReverseCelebration,
  onContinue: () -> Unit
) {
  BackHandler(onBack = onContinue)

  // Phase 1: Blue Mirage entrance (0..380ms)
  val mirageEnter = remember(celebration) { Animatable(0f) }
  // Phase 2: Blue -> Crimson corruption + jet-black slash + halo fade (380..920ms)
  val corruptionProgress = remember(celebration) { Animatable(0f) }
  val flipRotationZ = remember(celebration) { Animatable(-9f) }
  val flipTwistY = remember(celebration) { Animatable(0f) }
  val cardPunchScale = remember(celebration) { Animatable(0.84f) }
  // Phase 3: "Reverse!" stamp slam (880ms+)
  val stampEnter = remember(celebration) { Animatable(0f) }
  val impactShake = remember(celebration) { Animatable(0f) }

  val infinite = rememberInfiniteTransition(label = "reverse_ambient")
  val driftPhase by infinite.animateFloat(
    initialValue = 0f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(
      animation = tween(3800, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse
    ),
    label = "reverse_shard_drift"
  )

  LaunchedEffect(celebration) {
    mirageEnter.snapTo(0f)
    corruptionProgress.snapTo(0f)
    flipRotationZ.snapTo(-9f)
    flipTwistY.snapTo(0f)
    cardPunchScale.snapTo(0.84f)
    stampEnter.snapTo(0f)
    impactShake.snapTo(0f)

    // Phase 1: Opens like a genuine P3R Rank-Up screen (blue column, halo stars, upright card)
    launch { mirageEnter.animateTo(1f, tween(260, easing = FastOutSlowInEasing)) }
    launch {
      cardPunchScale.animateTo(1.03f, tween(260, easing = FastOutSlowInEasing))
      cardPunchScale.animateTo(1f, tween(140))
    }

    delay(380L)

    // Phase 2: Crimson corruption sweeps over, stars fade, card flips 180 degrees upside down
    launch { corruptionProgress.animateTo(1f, tween(420, easing = FastOutSlowInEasing)) }
    launch {
      cardPunchScale.animateTo(1.10f, tween(180, easing = FastOutSlowInEasing))
      cardPunchScale.animateTo(1f, spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow))
    }
    launch {
      flipTwistY.animateTo(32f, tween(240, easing = FastOutSlowInEasing))
      flipTwistY.animateTo(0f, tween(300, easing = FastOutSlowInEasing))
    }
    launch {
      delay(60L)
      flipRotationZ.animateTo(
        targetValue = 171f,
        animationSpec = spring(dampingRatio = 0.68f, stiffness = Spring.StiffnessLow)
      )
    }

    delay(460L)

    // Phase 3: "Reverse!" crimson stamp slams over the Rank number
    launch {
      impactShake.snapTo(1f)
      impactShake.animateTo(0f, tween(280, easing = FastOutSlowInEasing))
    }
    stampEnter.animateTo(1f, spring(dampingRatio = 0.58f, stiffness = Spring.StiffnessMedium))
  }

  val density = LocalDensity.current.density
  val corrupt = corruptionProgress.value.coerceIn(0f, 1f)
  val bgTop = lerp(Color(0xFF00112D), Color(0xFF420006), corrupt)
  val bgMid = lerp(Color(0xFF00236E), Color(0xFF7A000C), corrupt)
  val bgBot = lerp(Color(0xFF010D28), Color(0xFF220003), corrupt)
  val haloAlpha = (mirageEnter.value * (1f - corrupt * 1.15f)).coerceIn(0f, 1f)

  BoxWithConstraints(
    modifier = Modifier
      .fillMaxSize()
      .background(Brush.verticalGradient(colors = listOf(bgTop, bgMid, bgBot)))
      .clickable(
        interactionSource = remember { MutableInteractionSource() },
        indication = null,
        onClick = onContinue
      )
      .systemBarsPadding()
  ) {
    val isLandscape = maxWidth > maxHeight
    val cardWidth = if (isLandscape) {
      (maxHeight * 0.44f).coerceIn(140.dp, 200.dp)
    } else {
      (maxWidth * 0.42f).coerceIn(148.dp, 196.dp)
    }
    val cardHeight = cardWidth * 1.48f
    val shakePx = impactShake.value * 5.dp.value * density * sin(impactShake.value * 24f)

    // Phase 1 blue mirage shapes cross-fading into Phase 2 crimson shards & jet-black diagonal slash
    Canvas(modifier = Modifier.fillMaxSize()) {
      val w = size.width
      val h = size.height
      if (w <= 1f || h <= 1f) return@Canvas
      val m = mirageEnter.value.coerceIn(0f, 1f)
      val c = corrupt
      val drift = (driftPhase - 0.5f) * 14.dp.toPx()

      // P3R vertical column behind card (shifts from royal blue to dark blood-crimson)
      val colLeft = if (isLandscape) w * 0.11f else w * 0.22f
      val colRight = if (isLandscape) w * 0.34f else w * 0.78f
      drawRect(
        color = lerp(Color(0xFF1A5AF0), Color(0xFF3E0006), c).copy(alpha = 0.88f * m),
        topLeft = Offset(colLeft, 0f),
        size = androidx.compose.ui.geometry.Size(colRight - colLeft, h * m)
      )

      // Horizontal band behind rank info (shifts cyan -> black-crimson)
      val bandTop = if (isLandscape) h * 0.56f else h * 0.59f
      val bandBottom = if (isLandscape) h * 0.71f else h * 0.73f
      drawRect(
        color = lerp(Color(0xFF0099D6), Color(0xFF140003), c).copy(alpha = 0.86f * m),
        topLeft = Offset(0f, bandTop),
        size = androidx.compose.ui.geometry.Size(w * m, bandBottom - bandTop)
      )

      // Electric cobalt rank shard fading out as corruption hits
      if (c < 0.99f) {
        val rankShard = if (isLandscape) {
          Path().apply {
            moveTo(w * 0.38f, h * 0.35f)
            lineTo(w * 0.59f, h * 0.43f)
            lineTo(w * 0.47f, h * 0.86f)
            lineTo(w * 0.25f, h * 0.76f)
            close()
          }
        } else {
          Path().apply {
            moveTo(w * 0.26f, h * 0.44f)
            lineTo(w * 0.62f, h * 0.50f)
            lineTo(w * 0.48f, h * 0.83f)
            lineTo(w * 0.12f, h * 0.77f)
            close()
          }
        }
        drawPath(rankShard, color = Color(0xFF002CFF).copy(alpha = 0.86f * m * (1f - c)))
      }

      if (c > 0.01f) {
        // Scattered dark-crimson polygons
        val shard1 = Path().apply {
          moveTo(0f, h * 0.72f + drift)
          lineTo(w * 0.16f, h * 0.67f + drift)
          lineTo(w * 0.22f, h)
          lineTo(0f, h)
          close()
        }
        drawPath(shard1, color = Color(0xFF540008).copy(alpha = 0.88f * c))

        val shard2 = Path().apply {
          moveTo(w * 0.82f, h * 0.38f - drift)
          lineTo(w, h * 0.44f - drift)
          lineTo(w, h * 0.80f - drift)
          lineTo(w * 0.74f, h * 0.68f - drift)
          close()
        }
        drawPath(shard2, color = Color(0xFF4F0007).copy(alpha = 0.88f * c))

        // Sweeping diagonal jet-black slash behind card & crossing center-right
        val slashOffset = (1f - c) * -w * 0.45f
        val blackSlash = Path().apply {
          moveTo(0f, h * 0.10f + slashOffset)
          lineTo(w * 0.90f, h * 0.52f)
          lineTo(w * 0.24f, h * 0.68f)
          lineTo(0f, h * 0.54f + slashOffset)
          close()
        }
        drawPath(blackSlash, color = Color.Black.copy(alpha = 0.95f * c))

        // Lower-center jet-black vertical/angled block behind Rank & Name
        val lowerBlackSlash = Path().apply {
          moveTo(w * 0.42f, h * 0.50f)
          lineTo(w * 0.84f, h * 0.66f)
          lineTo(w * 0.84f, h)
          lineTo(w * 0.42f, h)
          close()
        }
        drawPath(lowerBlackSlash, color = Color.Black.copy(alpha = 0.92f * c))

        // Glowing crimson aura behind reversed card
        drawRect(
          brush = Brush.radialGradient(
            colors = listOf(Color(0x66FF0D1B).copy(alpha = 0.5f * c), Color.Transparent),
            center = Offset(if (isLandscape) w * 0.25f else w * 0.5f, if (isLandscape) h * 0.50f else h * 0.34f),
            radius = (size.minDimension * 0.48f).coerceAtLeast(1f)
          )
        )
      }
    }

    Box(
      modifier = Modifier
        .fillMaxSize()
        .graphicsLayer { translationX = shakePx }
        .padding(horizontal = 20.dp, vertical = 18.dp)
    ) {
      if (isLandscape) {
        Row(
          modifier = Modifier
            .align(Alignment.Center)
            .fillMaxWidth()
            .widthIn(max = 840.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.Center
        ) {
          ReverseCardWithFadingHalo(
            arcanaName = celebration.arcana,
            rank = celebration.rank,
            cardWidth = cardWidth,
            cardHeight = cardHeight,
            haloAlpha = haloAlpha,
            flipRotationZ = flipRotationZ.value,
            flipTwistY = flipTwistY.value,
            cardScale = cardPunchScale.value
          )
          Spacer(modifier = Modifier.width(10.dp))
          ReverseRankAndStampBlock(
            celebration = celebration,
            compact = false,
            enterProgress = mirageEnter.value,
            corruptionProgress = corrupt,
            stampProgress = stampEnter.value
          )
        }
      } else {
        Column(
          modifier = Modifier
            .align(Alignment.Center)
            .fillMaxWidth()
            .widthIn(max = 460.dp)
            .padding(bottom = 36.dp),
          horizontalAlignment = Alignment.CenterHorizontally
        ) {
          ReverseCardWithFadingHalo(
            arcanaName = celebration.arcana,
            rank = celebration.rank,
            cardWidth = cardWidth,
            cardHeight = cardHeight,
            haloAlpha = haloAlpha,
            flipRotationZ = flipRotationZ.value,
            flipTwistY = flipTwistY.value,
            cardScale = cardPunchScale.value
          )
          Spacer(modifier = Modifier.height(6.dp))
          ReverseRankAndStampBlock(
            celebration = celebration,
            compact = true,
            enterProgress = mirageEnter.value,
            corruptionProgress = corrupt,
            stampProgress = stampEnter.value
          )
        }
      }

      P3OkButton(
        onClick = onContinue,
        testTag = "btn_close_reverse",
        badgeColor = lerp(Color(0xFFA2EE00), Color(0xFFFF3A44), corrupt),
        modifier = Modifier.align(Alignment.BottomEnd)
      )
    }
  }
}

@Composable
private fun ReverseCardWithFadingHalo(
  arcanaName: String,
  rank: Int,
  cardWidth: Dp,
  cardHeight: Dp,
  haloAlpha: Float,
  flipRotationZ: Float,
  flipTwistY: Float,
  cardScale: Float
) {
  val haloWidth = cardWidth * 1.62f
  val haloHeight = cardHeight * 1.26f
  val density = LocalDensity.current.density

  Box(
    modifier = Modifier.size(width = haloWidth, height = haloHeight),
    contentAlignment = Alignment.Center
  ) {
    if (haloAlpha > 0.01f) {
      Canvas(
        modifier = Modifier
          .fillMaxSize()
          .alpha(haloAlpha)
      ) {
        if (size.width <= 1f || size.height <= 1f) return@Canvas
        drawHaloStars(
          newRank = rank,
          drawFilledOnly = false,
          cardW = cardWidth.toPx(),
          cardH = cardHeight.toPx(),
          newStarScale = 1f,
          shockwaveProgress = 0f
        )
        drawHaloStars(
          newRank = rank,
          drawFilledOnly = true,
          cardW = cardWidth.toPx(),
          cardH = cardHeight.toPx(),
          newStarScale = 1f,
          shockwaveProgress = 0f
        )
      }
    }

    ArcanaCardCanvas(
      arcanaName = arcanaName,
      borderWidth = 2.dp,
      cornerRadius = 3.dp,
      modifier = Modifier
        .size(width = cardWidth, height = cardHeight)
        .graphicsLayer {
          rotationZ = flipRotationZ
          rotationY = flipTwistY
          scaleX = cardScale
          scaleY = cardScale
          cameraDistance = 14f * density
          shadowElevation = 24f
        }
    )
  }
}

@Composable
private fun ReverseRankAndStampBlock(
  celebration: ReverseCelebration,
  compact: Boolean,
  enterProgress: Float,
  corruptionProgress: Float,
  stampProgress: Float
) {
  val isDoubleDigit = celebration.rank >= 10
  val numberSize = when {
    compact && isDoubleDigit -> 96.sp
    compact -> 114.sp
    isDoubleDigit -> 114.sp
    else -> 136.sp
  }
  val stampSize = if (compact) 46.sp else 58.sp
  val arcanaSize = when {
    celebration.arcana.length >= 13 -> if (compact) 28.sp else 36.sp
    compact -> 38.sp
    else -> 46.sp
  }
  val initialHighlightColor = lerp(Color(0xFF14CCFF), Color(0xFFFF1A24), corruptionProgress)
  val companionStyled = remember(celebration.name, initialHighlightColor) {
    val clean = celebration.name.trim().ifBlank { "Companion" }
    buildAnnotatedString {
      withStyle(SpanStyle(color = initialHighlightColor)) {
        append(clean.take(1))
      }
      if (clean.length > 1) {
        withStyle(SpanStyle(color = Color.White)) {
          append(clean.substring(1))
        }
      }
    }
  }

  Box(
    modifier = Modifier.graphicsLayer {
      alpha = enterProgress.coerceIn(0f, 1f)
      translationX = (1f - enterProgress) * 28f
    }
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.Center
    ) {
      Text(
        text = "${celebration.rank}",
        style = TextStyle(
          fontFamily = AntonFontFamily,
          fontSize = numberSize,
          lineHeight = numberSize,
          letterSpacing = if (isDoubleDigit) (-4).sp else 0.sp,
          color = Color.White,
          shadow = Shadow(
            color = Color.Black,
            offset = Offset(4f, 6f),
            blurRadius = 6f
          )
        )
      )
      Spacer(modifier = Modifier.width(if (compact) 10.dp else 14.dp))
      Column(
        horizontalAlignment = Alignment.Start,
        modifier = Modifier.padding(top = if (compact) 22.dp else 28.dp)
      ) {
        Text(
          text = "RANK",
          style = TextStyle(
            fontFamily = PlusJakartaFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = if (compact) 14.sp else 17.sp,
            letterSpacing = 0.8.sp,
            color = Color.White
          )
        )
        Text(
          text = celebration.arcana,
          style = TextStyle(
            fontFamily = InstrumentSerifFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = arcanaSize,
            lineHeight = arcanaSize,
            color = Color.White
          ),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(8.dp))
        Box(
          modifier = Modifier
            .widthIn(min = if (compact) 160.dp else 210.dp)
            .background(
              Brush.horizontalGradient(
                colors = listOf(Color(0xCC000000), Color(0x66000000), Color.Transparent)
              )
            )
            .padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
          Text(
            text = companionStyled,
            style = TextStyle(
              fontFamily = InstrumentSerifFontFamily,
              fontSize = if (compact) 19.sp else 22.sp
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
        }
      }
    }

    // Phase 3: Slanted bright crimson "Reverse!" stamp slamming over the Rank number
    if (stampProgress > 0.01f) {
      val stampScale = 1.48f - 0.48f * stampProgress
      Text(
        text = "Reverse!",
        style = TextStyle(
          fontFamily = AntonFontFamily,
          fontStyle = FontStyle.Italic,
          fontSize = stampSize,
          lineHeight = stampSize,
          color = Color(0xFFFF0D1B),
          shadow = Shadow(
            color = Color.Black,
            offset = Offset(5f, 5f),
            blurRadius = 6f
          )
        ),
        modifier = Modifier
          .align(Alignment.TopStart)
          .padding(start = if (compact) 24.dp else 34.dp)
          .graphicsLayer {
            rotationZ = -9f
            scaleX = stampScale
            scaleY = stampScale
            alpha = stampProgress.coerceIn(0f, 1f)
          }
      )
    }
  }
}

@Composable
fun BrokenBondCinematicOverlay(
  celebration: BrokenBondCelebration,
  onContinue: () -> Unit
) {
  BackHandler(onBack = onContinue)

  val cardEnter = remember(celebration) { Animatable(0f) }
  val desaturateProgress = remember(celebration) { Animatable(0f) }
  val slashSweep = remember(celebration) { Animatable(0f) }
  val splitProgress = remember(celebration) { Animatable(0f) }
  val textReveal = remember(celebration) { Animatable(0f) }

  LaunchedEffect(celebration) {
    cardEnter.snapTo(0f)
    desaturateProgress.snapTo(0f)
    slashSweep.snapTo(0f)
    splitProgress.snapTo(0f)
    textReveal.snapTo(0f)

    // 1. Upright card enters
    cardEnter.animateTo(1f, tween(260, easing = FastOutSlowInEasing))
    delay(80L)

    // 2. Crimson wash + monochrome card desaturation
    desaturateProgress.animateTo(1f, tween(420, easing = FastOutSlowInEasing))
    delay(110L)

    // 3. Sharp diagonal slash cuts across center and splits card into 2 drifting halves
    launch { slashSweep.animateTo(1f, tween(210, easing = FastOutSlowInEasing)) }
    delay(90L)
    launch {
      splitProgress.animateTo(
        targetValue = 1f,
        animationSpec = spring(dampingRatio = 0.76f, stiffness = Spring.StiffnessLow)
      )
    }
    delay(240L)

    // 4. Broken notice fades in cleanly
    textReveal.animateTo(1f, tween(280, easing = FastOutSlowInEasing))
  }

  val desat = desaturateProgress.value.coerceIn(0f, 1f)
  val split = splitProgress.value.coerceIn(0f, 1f)
  val slash = slashSweep.value.coerceIn(0f, 1f)

  val grayColorFilter = remember(desat) {
    if (desat <= 0.01f) null
    else ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(1f - desat) })
  }

  // Diagonal split shapes matching the ~50deg card sever in broken-social-link.gif
  val topRightHalfShape = remember {
    GenericShape { size, _ ->
      moveTo(0f, size.height * 0.24f)
      lineTo(0f, 0f)
      lineTo(size.width, 0f)
      lineTo(size.width, size.height * 0.76f)
      close()
    }
  }
  val bottomLeftHalfShape = remember {
    GenericShape { size, _ ->
      moveTo(0f, size.height * 0.24f)
      lineTo(size.width, size.height * 0.76f)
      lineTo(size.width, size.height)
      lineTo(0f, size.height)
      close()
    }
  }

  val bgCenter = lerp(Color(0xFF0A0D18), Color(0xFF33060A), desat)
  val bgEdge = lerp(Color(0xFF04050A), Color(0xFF100204), desat)

  BoxWithConstraints(
    modifier = Modifier
      .fillMaxSize()
      .background(
        Brush.radialGradient(
          colors = listOf(bgCenter, bgEdge)
        )
      )
      .clickable(
        interactionSource = remember { MutableInteractionSource() },
        indication = null,
        onClick = onContinue
      )
      .systemBarsPadding()
  ) {
    val isLandscape = maxWidth > maxHeight
    val cardWidth = if (isLandscape) {
      (maxHeight * 0.42f).coerceIn(136.dp, 188.dp)
    } else {
      (maxWidth * 0.44f).coerceIn(150.dp, 198.dp)
    }
    val cardHeight = cardWidth * 1.48f

    Column(
      modifier = Modifier
        .align(Alignment.Center)
        .fillMaxWidth()
        .padding(horizontal = 24.dp, vertical = 20.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center
    ) {
      Box(
        modifier = Modifier.size(width = cardWidth * 1.45f, height = cardHeight * 1.18f),
        contentAlignment = Alignment.Center
      ) {
        val cardOpacity = cardEnter.value.coerceIn(0f, 1f)
        val baseScale = 0.84f + 0.16f * cardEnter.value

        // Upper-right severed half
        ArcanaCardCanvas(
          arcanaName = celebration.arcana,
          borderWidth = 2.dp,
          cornerRadius = 3.dp,
          colorFilter = grayColorFilter,
          modifier = Modifier
            .size(width = cardWidth, height = cardHeight)
            .graphicsLayer {
              alpha = cardOpacity
              scaleX = baseScale
              scaleY = baseScale
              translationX = split * 18.dp.toPx()
              translationY = -split * 20.dp.toPx()
              rotationZ = split * 7f
              shadowElevation = 20f
            }
            .clip(topRightHalfShape)
        )

        // Lower-left severed half
        ArcanaCardCanvas(
          arcanaName = celebration.arcana,
          borderWidth = 2.dp,
          cornerRadius = 3.dp,
          colorFilter = grayColorFilter,
          modifier = Modifier
            .size(width = cardWidth, height = cardHeight)
            .graphicsLayer {
              alpha = cardOpacity
              scaleX = baseScale
              scaleY = baseScale
              translationX = -split * 20.dp.toPx()
              translationY = split * 22.dp.toPx()
              rotationZ = -split * 8f
              shadowElevation = 20f
            }
            .clip(bottomLeftHalfShape)
        )

        // Diagonal slash beam & fracture shards
        Canvas(modifier = Modifier.fillMaxSize()) {
          val w = size.width
          val h = size.height
          if (w <= 1f || h <= 1f) return@Canvas

          if (slash > 0.01f && split < 0.85f) {
            val slashAlpha = (slash * (1f - split * 1.05f)).coerceIn(0f, 1f)
            val startPt = Offset(w * 0.04f, h * 0.14f)
            val endPt = Offset(
              x = w * 0.04f + (w * 0.92f) * slash,
              y = h * 0.14f + (h * 0.72f) * slash
            )
            drawLine(
              color = SeverDangerRed.copy(alpha = 0.75f * slashAlpha),
              start = startPt,
              end = endPt,
              strokeWidth = 10.dp.toPx(),
              cap = StrokeCap.Round
            )
            drawLine(
              color = Color.White.copy(alpha = 0.96f * slashAlpha),
              start = startPt,
              end = endPt,
              strokeWidth = 3.2.dp.toPx(),
              cap = StrokeCap.Round
            )
          }

          if (split > 0.02f) {
            val shardAlpha = (1f - split * 0.35f).coerceIn(0f, 1f) * split.coerceAtMost(1f)
            val shardVectors = listOf(
              Triple(Offset(w * 0.32f, h * 0.38f), Offset(-26f, -18f), 7.dp.toPx()),
              Triple(Offset(w * 0.56f, h * 0.46f), Offset(28f, -14f), 8.dp.toPx()),
              Triple(Offset(w * 0.44f, h * 0.56f), Offset(-22f, 24f), 6.dp.toPx()),
              Triple(Offset(w * 0.68f, h * 0.64f), Offset(26f, 22f), 7.5.dp.toPx()),
              Triple(Offset(w * 0.49f, h * 0.49f), Offset(4f, -30f), 5.dp.toPx())
            )
            shardVectors.forEachIndexed { idx, (origin, vel, radius) ->
              val px = origin.x + vel.x.dp.toPx() * split
              val py = origin.y + vel.y.dp.toPx() * split
              val shardPath = Path().apply {
                moveTo(px, py - radius)
                lineTo(px + radius * 0.85f, py + radius * 0.2f)
                lineTo(px - radius * 0.45f, py + radius)
                close()
              }
              drawPath(
                path = shardPath,
                color = if (idx % 2 == 0) Color.White.copy(alpha = shardAlpha) else SeverDangerRed.copy(alpha = shardAlpha)
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.graphicsLayer {
          alpha = textReveal.value.coerceIn(0f, 1f)
          translationY = (1f - textReveal.value) * 16f
        }
      ) {
        Box(
          modifier = Modifier
            .clip(RoundedCornerShape(3.dp))
            .background(SeverDangerRed)
            .padding(horizontal = 14.dp, vertical = 4.dp)
        ) {
          Text(
            text = "BROKEN SOCIAL LINK",
            style = TextStyle(
              fontFamily = AntonFontFamily,
              fontStyle = FontStyle.Italic,
              fontSize = 18.sp,
              letterSpacing = 1.2.sp,
              color = Color.White
            )
          )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
          text = "${celebration.arcana.uppercase()} — ${celebration.name}",
          style = TextStyle(
            fontFamily = InstrumentSerifFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 26.sp,
            color = Color.White
          ),
          textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = "The bond formed at Rank ${celebration.rank} has been severed.",
          style = TextStyle(
            fontFamily = PlusJakartaFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp,
            color = Color(0xFFD6B8BC)
          ),
          textAlign = TextAlign.Center
        )
      }
    }

    P3OkButton(
      onClick = onContinue,
      testTag = "btn_close_broken",
      badgeColor = SeverDangerRed,
      modifier = Modifier
        .align(Alignment.BottomEnd)
        .padding(horizontal = 20.dp, vertical = 18.dp)
    )
  }
}

@Composable
private fun P3OkButton(
  onClick: () -> Unit,
  testTag: String,
  modifier: Modifier = Modifier,
  badgeColor: Color = Color(0xFFA2EE00)
) {
  Row(
    modifier = modifier
      .heightIn(min = 48.dp)
      .clip(RoundedCornerShape(24.dp))
      .clickable(role = Role.Button, onClick = onClick)
      .minimumInteractiveComponentSize()
      .padding(horizontal = 10.dp, vertical = 6.dp)
      .testTag(testTag),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(5.dp)
  ) {
    Box(
      modifier = Modifier
        .size(28.dp)
        .clip(CircleShape)
        .background(Color(0x55000000))
        .border(2.2.dp, badgeColor, CircleShape),
      contentAlignment = Alignment.Center
    ) {
      Text(
        text = "A",
        style = TextStyle(
          fontFamily = PlusJakartaFontFamily,
          fontWeight = FontWeight.ExtraBold,
          fontSize = 15.sp,
          color = badgeColor
        )
      )
    }
    Text(
      text = "OK",
      style = TextStyle(
        fontFamily = AntonFontFamily,
        fontStyle = FontStyle.Italic,
        fontSize = 24.sp,
        letterSpacing = 0.8.sp,
        color = Color.White,
        shadow = Shadow(
          color = Color(0xCC001228),
          offset = Offset(2f, 2f),
          blurRadius = 6f
        )
      )
    )
  }
}

@Composable
fun TimeTransitionOverlay(
  period: DayPeriod?,
  p4Weather: com.example.model.P4WeatherCondition = com.example.model.P4WeatherCondition.SUNNY
) {
  if (period == null) return

  val palette = LocalPersonaPalette.current
  val slashProgress = remember(period) { Animatable(0f) }
  LaunchedEffect(period) {
    slashProgress.snapTo(0f)
    slashProgress.animateTo(1f, tween(340, easing = FastOutSlowInEasing))
    delay(920L)
    slashProgress.animateTo(0f, tween(320, easing = FastOutSlowInEasing))
  }

  val p = slashProgress.value
  if (palette.mode == PersonaThemeMode.P4) {
    P4TimeTransitionContent(
      period = period,
      progress = p,
      weather = p4Weather
    )
    return
  }

  val moon = remember(period) { LunarClockHelper.getMoonPhase() }
  val (_, dateStr, _) = remember(period) { LunarClockHelper.currentPeriodAndClock() }
  val slashTopColor = when (palette.mode) {
    PersonaThemeMode.P3 -> Color(0xFF00C8FF)
    PersonaThemeMode.P4 -> Color(0xFFFFD600)
    PersonaThemeMode.P5 -> Color(0xFFE60012)
  }
  val slashBottomColor = when (palette.mode) {
    PersonaThemeMode.P3 -> Color(0xFF001F3B)
    PersonaThemeMode.P4 -> Color(0xFF2B1E08)
    PersonaThemeMode.P5 -> Color(0xFF0B0B0E)
  }
  val subAccentColor = when (palette.mode) {
    PersonaThemeMode.P3 -> P3Accent
    PersonaThemeMode.P4 -> Color(0xFFFFE53B)
    PersonaThemeMode.P5 -> Color(0xFFFFD8DB)
  }

  Box(
    modifier = Modifier.fillMaxSize(),
    contentAlignment = Alignment.Center
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val w = size.width
      val h = size.height
      if (w <= 1f || h <= 1f) return@Canvas
      val ribbon1OffsetY = -h * (1f - p)
      val ribbon2OffsetY = h * (1f - p)

      val path1 = Path().apply {
        moveTo(-w * 0.2f, ribbon1OffsetY - h * 0.1f)
        lineTo(w * 1.2f, ribbon1OffsetY + h * 0.12f)
        lineTo(w * 1.2f, ribbon1OffsetY + h * 0.62f)
        lineTo(-w * 0.2f, ribbon1OffsetY + h * 0.40f)
        close()
      }
      drawPath(path1, color = slashTopColor)

      val path2 = Path().apply {
        moveTo(-w * 0.2f, ribbon2OffsetY + h * 0.40f)
        lineTo(w * 1.2f, ribbon2OffsetY + h * 0.62f)
        lineTo(w * 1.2f, ribbon2OffsetY + h * 1.2f)
        lineTo(-w * 0.2f, ribbon2OffsetY + h * 1.2f)
        close()
      }
      drawPath(path2, color = slashBottomColor)
    }

    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      modifier = Modifier
        .alpha(p)
        .scale(0.85f + 0.15f * p)
        .padding(24.dp)
    ) {
      Text(
        text = period.titleFor(palette.mode),
        style = TextStyle(
          fontFamily = AntonFontFamily,
          fontStyle = FontStyle.Italic,
          fontSize = 48.sp,
          color = Color.White,
          shadow = Shadow(color = Color.Black, offset = Offset(6f, 6f), blurRadius = 4f)
        ),
        textAlign = TextAlign.Center
      )
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = "$dateStr // ${moon.name.uppercase()}",
        style = TextStyle(
          fontFamily = AntonFontFamily,
          fontSize = 18.sp,
          letterSpacing = 2.sp,
          color = subAccentColor
        ),
        textAlign = TextAlign.Center
      )
    }
  }
}

@Composable
fun AddEditBondDialog(
  existingLink: SocialLink?,
  existingLinks: List<SocialLink> = emptyList(),
  allowDuplicateArcana: Boolean = false,
  initialArcana: String? = null,
  onDismiss: () -> Unit,
  onSubmit: (name: String, role: String, arcana: String, rank: Int, description: String) -> Unit
) {
  val palette = LocalPersonaPalette.current
  val takenArcanaKeys = remember(existingLinks, existingLink, allowDuplicateArcana) {
    if (allowDuplicateArcana) {
      emptySet()
    } else {
      existingLinks
        .filter { it.id != existingLink?.id }
        .map { it.arcana.trim().lowercase() }
        .toSet()
    }
  }
  val selectableArcanas = remember(takenArcanaKeys) {
    ARCANAS.filter { it.name.lowercase() !in takenArcanaKeys }
  }
  val defaultArcanaName = remember(existingLink, initialArcana, selectableArcanas) {
    val preferred = existingLink?.arcana ?: initialArcana
    when {
      preferred != null && selectableArcanas.any { it.name.equals(preferred, ignoreCase = true) } ->
        selectableArcanas.first { it.name.equals(preferred, ignoreCase = true) }.name
      else -> selectableArcanas.firstOrNull()?.name ?: ARCANAS.first().name
    }
  }

  var name by remember(existingLink) { mutableStateOf(existingLink?.name ?: "") }
  var role by remember(existingLink) { mutableStateOf(existingLink?.role ?: "") }
  var arcana by remember(existingLink, defaultArcanaName) { mutableStateOf(defaultArcanaName) }
  var rank by remember(existingLink) { mutableIntStateOf(existingLink?.rankInt ?: 1) }
  var description by remember(existingLink) { mutableStateOf(existingLink?.description ?: "") }
  var arcanaMenuOpen by remember { mutableStateOf(false) }
  var rankMenuOpen by remember { mutableStateOf(false) }
  var nameError by remember { mutableStateOf(false) }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false)
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth(0.92f)
        .widthIn(max = 440.dp)
        .clip(RoundedCornerShape(6.dp))
        .background(palette.cardBackground)
        .border(2.dp, palette.borderColor, RoundedCornerShape(6.dp))
        .padding(16.dp)
        .verticalScroll(rememberScrollState())
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = if (existingLink == null) "ESTABLISH BOND" else "MODIFY BOND",
          style = TextStyle(
            fontFamily = AntonFontFamily,
            fontSize = 22.sp,
            color = palette.textMain
          )
        )
        IconButton(onClick = onDismiss) {
          Icon(
            imageVector = Icons.Default.Close,
            contentDescription = "Close dialog",
            tint = palette.textMain
          )
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      Text(
        text = "Person / Companion Name *",
        style = MaterialTheme.typography.labelSmall.copy(color = palette.textMain)
      )
      Spacer(modifier = Modifier.height(4.dp))
      OutlinedTextField(
        value = name,
        onValueChange = {
          name = it
          nameError = false
        },
        isError = nameError,
        singleLine = true,
        placeholder = { Text("e.g. Best Friend, Mentor, Coworker", color = palette.textMuted) },
        colors = OutlinedTextFieldDefaults.colors(
          focusedContainerColor = palette.inputBg,
          unfocusedContainerColor = palette.inputBg,
          focusedTextColor = palette.inputText,
          unfocusedTextColor = palette.inputText,
          focusedBorderColor = palette.accentMain,
          unfocusedBorderColor = palette.borderColor
        ),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("form_confidant_name")
      )

      Spacer(modifier = Modifier.height(10.dp))

      Text(
        text = "Affiliation / Club / Group",
        style = MaterialTheme.typography.labelSmall.copy(color = palette.textMain)
      )
      Spacer(modifier = Modifier.height(4.dp))
      OutlinedTextField(
        value = role,
        onValueChange = { role = it },
        singleLine = true,
        placeholder = { Text("e.g. SEES, Investigation Team, Track Team", color = palette.textMuted) },
        colors = OutlinedTextFieldDefaults.colors(
          focusedContainerColor = palette.inputBg,
          unfocusedContainerColor = palette.inputBg,
          focusedTextColor = palette.inputText,
          unfocusedTextColor = palette.inputText,
          focusedBorderColor = palette.accentMain,
          unfocusedBorderColor = palette.borderColor
        ),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("form_confidant_role")
      )

      Spacer(modifier = Modifier.height(10.dp))

      Text(
        text = "Associated Arcana",
        style = MaterialTheme.typography.labelSmall.copy(color = palette.textMain)
      )
      if (!allowDuplicateArcana && takenArcanaKeys.isNotEmpty()) {
        Spacer(modifier = Modifier.height(2.dp))
        Text(
          text = "The True Persona Experience (Restrictive): ${takenArcanaKeys.size} taken Arcana hidden",
          style = MaterialTheme.typography.bodySmall.copy(
            color = palette.textMuted,
            fontSize = 11.sp
          )
        )
      }
      Spacer(modifier = Modifier.height(4.dp))
      if (selectableArcanas.isEmpty()) {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(4.dp))
            .background(palette.inputBg)
            .border(1.5.dp, SeverDangerRed, RoundedCornerShape(4.dp))
            .padding(12.dp)
            .testTag("arcana_all_taken_notice")
        ) {
          Text(
            text = "All Arcana are already claimed! Turn ON Duplicate Arcana in System settings to add more.",
            style = MaterialTheme.typography.bodySmall.copy(
              color = Color(0xFFFF6B76),
              fontWeight = FontWeight.Bold
            )
          )
        }
      } else {
        Box {
          val selectedArc = selectableArcanas.firstOrNull { it.name == arcana } ?: selectableArcanas.first()
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 50.dp)
              .clip(RoundedCornerShape(4.dp))
              .background(palette.inputBg)
              .border(1.5.dp, palette.borderColor, RoundedCornerShape(4.dp))
              .clickable(role = Role.DropdownList) { arcanaMenuOpen = true }
              .padding(horizontal = 12.dp)
              .testTag("form_confidant_arcana_picker"),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = "${selectedArc.roman} - ${selectedArc.name}",
              color = palette.inputText,
              fontWeight = FontWeight.Bold
            )
            Icon(
              imageVector = Icons.Default.ArrowDropDown,
              contentDescription = "Select Arcana",
              tint = palette.accentMain
            )
          }
          DropdownMenu(
            expanded = arcanaMenuOpen,
            onDismissRequest = { arcanaMenuOpen = false },
            modifier = Modifier.heightIn(max = 320.dp)
          ) {
            selectableArcanas.forEach { a ->
              DropdownMenuItem(
                text = { Text("${a.roman} - ${a.name}") },
                onClick = {
                  arcana = a.name
                  arcanaMenuOpen = false
                }
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      Text(
        text = "Initial Rank (1 - 10)",
        style = MaterialTheme.typography.labelSmall.copy(color = palette.textMain)
      )
      Spacer(modifier = Modifier.height(4.dp))
      Box {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 50.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(palette.inputBg)
            .border(1.5.dp, palette.borderColor, RoundedCornerShape(4.dp))
            .clickable(role = Role.DropdownList) { rankMenuOpen = true }
            .padding(horizontal = 12.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = if (rank >= 10) "Rank 10 (MAX)" else "Rank $rank",
            color = palette.inputText,
            fontWeight = FontWeight.Bold
          )
          Icon(
            imageVector = Icons.Default.ArrowDropDown,
            contentDescription = "Select Rank",
            tint = palette.accentMain
          )
        }
        DropdownMenu(
          expanded = rankMenuOpen,
          onDismissRequest = { rankMenuOpen = false }
        ) {
          for (r in 1..10) {
            DropdownMenuItem(
              text = { Text(if (r == 10) "Rank 10 (MAX)" else "Rank $r") },
              onClick = {
                rank = r
                rankMenuOpen = false
              }
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      Text(
        text = "Profile & Notes",
        style = MaterialTheme.typography.labelSmall.copy(color = palette.textMain)
      )
      Spacer(modifier = Modifier.height(4.dp))
      OutlinedTextField(
        value = description,
        onValueChange = { description = it },
        minLines = 3,
        maxLines = 5,
        placeholder = { Text("Personality traits, shared memories, how you met...", color = palette.textMuted) },
        colors = OutlinedTextFieldDefaults.colors(
          focusedContainerColor = palette.inputBg,
          unfocusedContainerColor = palette.inputBg,
          focusedTextColor = palette.inputText,
          unfocusedTextColor = palette.inputText,
          focusedBorderColor = palette.accentMain,
          unfocusedBorderColor = palette.borderColor
        ),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("form_confidant_desc")
      )

      Spacer(modifier = Modifier.height(16.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)
      ) {
        DialogButton(
          text = "CANCEL",
          onClick = onDismiss,
          backgroundColor = Color.Transparent,
          textColor = palette.textMain,
          borderColor = palette.borderColor,
          testTag = "btn_cancel_confidant"
        )
        DialogButton(
          text = "SEAL BOND",
          onClick = {
            if (selectableArcanas.isNotEmpty()) {
              if (name.trim().isEmpty()) {
                nameError = true
              } else {
                onSubmit(name, role, arcana, rank, description)
              }
            }
          },
          backgroundColor = if (selectableArcanas.isEmpty()) palette.pipTrack else palette.accentMain,
          textColor = if (selectableArcanas.isEmpty()) palette.textMuted else palette.onAccent,
          borderColor = palette.borderColor,
          testTag = "btn_seal_bond"
        )
      }
    }
  }
}

@Composable
fun EventMemoryDialog(
  celebration: RankUpCelebration,
  onSkip: () -> Unit,
  onSubmit: (String) -> Unit
) {
  val palette = LocalPersonaPalette.current
  var note by remember(celebration) { mutableStateOf("") }

  Dialog(
    onDismissRequest = onSkip,
    properties = DialogProperties(usePlatformDefaultWidth = false)
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth(0.92f)
        .widthIn(max = 420.dp)
        .clip(RoundedCornerShape(6.dp))
        .background(palette.cardBackground)
        .border(2.dp, palette.borderColor, RoundedCornerShape(6.dp))
        .padding(16.dp)
    ) {
      Text(
        text = "EVENT MEMORY",
        style = TextStyle(
          fontFamily = AntonFontFamily,
          fontSize = 22.sp,
          color = palette.textMain
        )
      )
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = if (celebration.newRank >= 10) {
          "${celebration.name} reached MAX Rank 10!"
        } else {
          "${celebration.name} advanced to Rank ${celebration.newRank}!"
        },
        style = TextStyle(
          fontFamily = AntonFontFamily,
          fontSize = 18.sp,
          color = palette.accentMain
        )
      )
      Spacer(modifier = Modifier.height(10.dp))
      Text(
        text = "What happened during this encounter?",
        style = MaterialTheme.typography.labelSmall.copy(color = palette.textMain)
      )
      Spacer(modifier = Modifier.height(6.dp))
      OutlinedTextField(
        value = note,
        onValueChange = { note = it },
        minLines = 3,
        maxLines = 5,
        placeholder = {
          Text("Describe the conversation, memory, or moment that deepened your connection...", color = palette.textMuted)
        },
        colors = OutlinedTextFieldDefaults.colors(
          focusedContainerColor = palette.inputBg,
          unfocusedContainerColor = palette.inputBg,
          focusedTextColor = palette.inputText,
          unfocusedTextColor = palette.inputText,
          focusedBorderColor = palette.accentMain,
          unfocusedBorderColor = palette.borderColor
        ),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("rankup_note_input")
      )

      Spacer(modifier = Modifier.height(16.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)
      ) {
        DialogButton(
          text = "SKIP",
          onClick = onSkip,
          backgroundColor = Color.Transparent,
          textColor = palette.textMain,
          borderColor = palette.borderColor,
          testTag = "btn_cancel_rankup"
        )
        DialogButton(
          text = "LOG MEMORY",
          onClick = { onSubmit(note) },
          backgroundColor = palette.accentMain,
          textColor = palette.onAccent,
          borderColor = palette.borderColor,
          testTag = "btn_log_memory"
        )
      }
    }
  }
}

@Composable
fun ConfirmActionDialog(
  title: String,
  message: String,
  confirmLabel: String,
  isDestructive: Boolean = false,
  onDismiss: () -> Unit,
  onConfirm: () -> Unit
) {
  val palette = LocalPersonaPalette.current
  Dialog(onDismissRequest = onDismiss) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(6.dp))
        .background(palette.cardBackground)
        .border(2.dp, palette.borderColor, RoundedCornerShape(6.dp))
        .padding(18.dp)
    ) {
      Text(
        text = title,
        style = TextStyle(
          fontFamily = AntonFontFamily,
          fontSize = 20.sp,
          color = palette.textMain
        )
      )
      Spacer(modifier = Modifier.height(8.dp))
      Text(
        text = message,
        style = MaterialTheme.typography.bodyMedium.copy(color = palette.textMuted)
      )
      Spacer(modifier = Modifier.height(18.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)
      ) {
        DialogButton(
          text = "CANCEL",
          onClick = onDismiss,
          backgroundColor = Color.Transparent,
          textColor = palette.textMain,
          borderColor = palette.borderColor,
          testTag = "btn_confirm_cancel"
        )
        DialogButton(
          text = confirmLabel,
          onClick = onConfirm,
          backgroundColor = if (isDestructive) SeverDangerRed else palette.accentMain,
          textColor = if (isDestructive) Color.White else palette.onAccent,
          borderColor = if (isDestructive) SeverDangerRed else palette.borderColor,
          testTag = "btn_confirm_ok"
        )
      }
    }
  }
}

@Composable
internal fun DialogButton(
  text: String,
  onClick: () -> Unit,
  backgroundColor: Color,
  textColor: Color,
  borderColor: Color,
  testTag: String
) {
  Box(
    modifier = Modifier
      .heightIn(min = 48.dp)
      .clip(RoundedCornerShape(4.dp))
      .background(backgroundColor)
      .border(1.5.dp, borderColor, RoundedCornerShape(4.dp))
      .clickable(role = Role.Button, onClick = onClick)
      .minimumInteractiveComponentSize()
      .padding(horizontal = 16.dp, vertical = 10.dp)
      .testTag(testTag),
    contentAlignment = Alignment.Center
  ) {
    Text(
      text = text,
      style = TextStyle(
        fontFamily = AntonFontFamily,
        fontSize = 15.sp,
        letterSpacing = 0.6.sp,
        color = textColor
      )
    )
  }
}

@Composable
fun PersonaToastBanner(
  message: String?,
  modifier: Modifier = Modifier
) {
  val palette = LocalPersonaPalette.current
  AnimatedVisibility(
    visible = message != null,
    enter = slideInVertically { -it } + fadeIn(),
    exit = slideOutVertically { -it } + fadeOut(),
    modifier = modifier
      .statusBarsPadding()
      .padding(top = 12.dp, start = 16.dp, end = 16.dp)
  ) {
    val toastBg = if (palette.mode == PersonaThemeMode.P4) Color(0xFF2B2318) else palette.accentMain
    val toastText = if (palette.mode == PersonaThemeMode.P4) Color(0xFFFFE600) else palette.onAccent
    val toastBorder = if (palette.mode == PersonaThemeMode.P4) Color(0xFFFFE600) else palette.borderColor

    Box(
      modifier = Modifier
        .shadow(6.dp, RoundedCornerShape(4.dp))
        .clip(RoundedCornerShape(4.dp))
        .background(toastBg)
        .border(2.dp, toastBorder, RoundedCornerShape(4.dp))
        .padding(horizontal = 20.dp, vertical = 10.dp)
    ) {
      Text(
        text = message ?: "",
        style = TextStyle(
          fontFamily = AntonFontFamily,
          fontSize = 15.sp,
          letterSpacing = 0.8.sp,
          color = toastText
        ),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddStatTaskDialog(
  themeMode: PersonaThemeMode,
  onDismiss: () -> Unit,
  onSubmit: (title: String, statNames: List<String>, pointsPerCompletion: Int, repeatable: Boolean) -> Unit
) {
  val palette = LocalPersonaPalette.current
  val availableDefs = remember(themeMode) { SocialStatsCatalog.definitionsFor(themeMode) }
  var title by remember { mutableStateOf("") }
  var selectedStats by remember(themeMode) {
    mutableStateOf(listOfNotNull(availableDefs.firstOrNull()?.name))
  }
  var points by remember { mutableIntStateOf(2) }
  var repeatable by remember { mutableStateOf(true) }
  var statsMenuOpen by remember { mutableStateOf(false) }
  var pointsMenuOpen by remember { mutableStateOf(false) }
  var titleError by remember { mutableStateOf(false) }
  var statsError by remember { mutableStateOf(false) }

  val presets = remember(themeMode) {
    val first = availableDefs.firstOrNull()?.name ?: "Courage"
    val second = availableDefs.getOrNull(1)?.name ?: first
    val third = availableDefs.lastOrNull()?.name ?: first
    listOf(
      Triple("Studying", listOf(third), 2),
      Triple("Hung out with friends", listOf(second), 2),
      Triple("Workout", listOf(first), 2),
      Triple("Part-time job", listOf(first, second), 1)
    )
  }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false)
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth(0.92f)
        .widthIn(max = 440.dp)
        .clip(RoundedCornerShape(6.dp))
        .background(palette.cardBackground)
        .border(2.dp, palette.borderColor, RoundedCornerShape(6.dp))
        .padding(16.dp)
        .verticalScroll(rememberScrollState())
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = "ADD QUICK TASK",
          style = TextStyle(
            fontFamily = AntonFontFamily,
            fontSize = 22.sp,
            color = palette.textMain
          )
        )
        IconButton(onClick = onDismiss) {
          Icon(
            imageVector = Icons.Default.Close,
            contentDescription = "Close dialog",
            tint = palette.textMain
          )
        }
      }

      Spacer(modifier = Modifier.height(6.dp))

      Text(
        text = "Quick Presets",
        style = MaterialTheme.typography.labelSmall.copy(color = palette.textMuted)
      )
      Spacer(modifier = Modifier.height(4.dp))
      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
      ) {
        presets.forEach { (presetName, presetStats, presetPts) ->
          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(3.dp))
              .background(palette.inputBg)
              .border(1.dp, palette.borderColor.copy(alpha = 0.65f), RoundedCornerShape(3.dp))
              .clickable(role = Role.Button) {
                title = presetName
                selectedStats = presetStats
                points = presetPts
                titleError = false
                statsError = false
              }
              .padding(horizontal = 9.dp, vertical = 5.dp)
          ) {
            Text(
              text = presetName,
              style = MaterialTheme.typography.bodySmall.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 11.5.sp,
                color = palette.accentMain
              )
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      Text(
        text = "Task Name *",
        style = MaterialTheme.typography.labelSmall.copy(color = palette.textMain)
      )
      Spacer(modifier = Modifier.height(4.dp))
      OutlinedTextField(
        value = title,
        onValueChange = {
          title = it.take(60)
          titleError = false
        },
        isError = titleError,
        singleLine = true,
        placeholder = { Text("e.g. Studying, Hung out with friends", color = palette.textMuted) },
        colors = OutlinedTextFieldDefaults.colors(
          focusedContainerColor = palette.inputBg,
          unfocusedContainerColor = palette.inputBg,
          focusedTextColor = palette.inputText,
          unfocusedTextColor = palette.inputText,
          focusedBorderColor = palette.accentMain,
          unfocusedBorderColor = palette.borderColor
        ),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("form_task_title")
      )

      Spacer(modifier = Modifier.height(10.dp))

      Text(
        text = "Stats Boosted (Select 1 or more) *",
        style = MaterialTheme.typography.labelSmall.copy(
          color = if (statsError) SeverDangerRed else palette.textMain
        )
      )
      Spacer(modifier = Modifier.height(4.dp))
      Box {
        val summary = if (selectedStats.isEmpty()) {
          "Select stat(s)..."
        } else {
          selectedStats.joinToString(", ")
        }
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 50.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(palette.inputBg)
            .border(
              1.5.dp,
              if (statsError) SeverDangerRed else palette.borderColor,
              RoundedCornerShape(4.dp)
            )
            .clickable(role = Role.DropdownList) { statsMenuOpen = true }
            .padding(horizontal = 12.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = summary,
            color = if (selectedStats.isEmpty()) palette.textMuted else palette.inputText,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
          )
          Icon(
            imageVector = Icons.Default.ArrowDropDown,
            contentDescription = "Select stats",
            tint = palette.accentMain
          )
        }
        DropdownMenu(
          expanded = statsMenuOpen,
          onDismissRequest = { statsMenuOpen = false }
        ) {
          availableDefs.forEach { def ->
            val isChecked = def.name in selectedStats
            DropdownMenuItem(
              text = {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                  Checkbox(
                    checked = isChecked,
                    onCheckedChange = null,
                    colors = CheckboxDefaults.colors(
                      checkedColor = palette.accentMain,
                      checkmarkColor = palette.onAccent
                    )
                  )
                  Text(
                    text = def.name,
                    fontWeight = if (isChecked) FontWeight.Bold else FontWeight.Medium
                  )
                }
              },
              onClick = {
                statsError = false
                selectedStats = if (isChecked) {
                  selectedStats.filterNot { it == def.name }
                } else {
                  selectedStats + def.name
                }
              }
            )
          }
          DropdownMenuItem(
            text = {
              Text(
                text = "Done Selecting",
                fontWeight = FontWeight.ExtraBold,
                color = palette.accentMain
              )
            },
            onClick = { statsMenuOpen = false }
          )
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      Text(
        text = "Points Added Per Completion",
        style = MaterialTheme.typography.labelSmall.copy(color = palette.textMain)
      )
      Spacer(modifier = Modifier.height(4.dp))
      Box {
        val ptsLabel = when (points) {
          1 -> "+1 ♪ (Small)"
          2 -> "+2 ♪♪ (Medium)"
          else -> "+3 ♪♪♪ (Large)"
        }
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 50.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(palette.inputBg)
            .border(1.5.dp, palette.borderColor, RoundedCornerShape(4.dp))
            .clickable(role = Role.DropdownList) { pointsMenuOpen = true }
            .padding(horizontal = 12.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = ptsLabel,
            color = palette.inputText,
            fontWeight = FontWeight.Bold
          )
          Icon(
            imageVector = Icons.Default.ArrowDropDown,
            contentDescription = "Select points",
            tint = palette.accentMain
          )
        }
        DropdownMenu(
          expanded = pointsMenuOpen,
          onDismissRequest = { pointsMenuOpen = false }
        ) {
          listOf(
            1 to "+1 ♪ (Small)",
            2 to "+2 ♪♪ (Medium)",
            3 to "+3 ♪♪♪ (Large)"
          ).forEach { (valPts, label) ->
            DropdownMenuItem(
              text = { Text(label, fontWeight = FontWeight.Bold) },
              onClick = {
                points = valPts
                pointsMenuOpen = false
              }
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      Text(
        text = "Task Type",
        style = MaterialTheme.typography.labelSmall.copy(color = palette.textMain)
      )
      Spacer(modifier = Modifier.height(6.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        val repSelected = repeatable
        Box(
          modifier = Modifier
            .weight(1f)
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(if (repSelected) palette.accentMain else palette.inputBg)
            .border(
              1.5.dp,
              if (repSelected) palette.borderColor else palette.borderColor.copy(alpha = 0.45f),
              RoundedCornerShape(4.dp)
            )
            .clickable(role = Role.RadioButton) { repeatable = true }
            .minimumInteractiveComponentSize()
            .padding(horizontal = 8.dp, vertical = 8.dp)
            .testTag("btn_task_repeatable"),
          contentAlignment = Alignment.Center
        ) {
          Text(
            text = "REPEATABLE",
            style = TextStyle(
              fontFamily = AntonFontFamily,
              fontSize = 14.sp,
              letterSpacing = 0.6.sp,
              color = if (repSelected) palette.onAccent else palette.textMuted
            )
          )
        }
        Box(
          modifier = Modifier
            .weight(1f)
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(if (!repSelected) palette.accentMain else palette.inputBg)
            .border(
              1.5.dp,
              if (!repSelected) palette.borderColor else palette.borderColor.copy(alpha = 0.45f),
              RoundedCornerShape(4.dp)
            )
            .clickable(role = Role.RadioButton) { repeatable = false }
            .minimumInteractiveComponentSize()
            .padding(horizontal = 8.dp, vertical = 8.dp)
            .testTag("btn_task_oneoff"),
          contentAlignment = Alignment.Center
        ) {
          Text(
            text = "ONE-OFF",
            style = TextStyle(
              fontFamily = AntonFontFamily,
              fontSize = 14.sp,
              letterSpacing = 0.6.sp,
              color = if (!repSelected) palette.onAccent else palette.textMuted
            )
          )
        }
      }

      Spacer(modifier = Modifier.height(16.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)
      ) {
        DialogButton(
          text = "CANCEL",
          onClick = onDismiss,
          backgroundColor = Color.Transparent,
          textColor = palette.textMain,
          borderColor = palette.borderColor,
          testTag = "btn_cancel_task"
        )
        DialogButton(
          text = "SAVE TASK",
          onClick = {
            val cleanTitle = title.trim()
            if (cleanTitle.isEmpty()) {
              titleError = true
            } else if (selectedStats.isEmpty()) {
              statsError = true
            } else {
              onSubmit(cleanTitle, selectedStats, points, repeatable)
            }
          },
          backgroundColor = palette.accentMain,
          textColor = palette.onAccent,
          borderColor = palette.borderColor,
          testTag = "btn_save_task"
        )
      }
    }
  }
}

@Composable
fun VelvetFortuneDialog(
  fortune: VelvetFortuneResult,
  onDrawAgain: () -> Unit,
  onDismiss: () -> Unit
) {
  val palette = LocalPersonaPalette.current
  val displayFont = when (palette.mode) {
    PersonaThemeMode.P3 -> CosmeticaFontFamily
    PersonaThemeMode.P5 -> LibreFranklinFontFamily
    PersonaThemeMode.P4 -> AntonFontFamily
  }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false)
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth(0.9f)
        .widthIn(max = 420.dp)
        .clip(RoundedCornerShape(6.dp))
        .background(palette.cardBackground)
        .border(2.dp, palette.accentMain, RoundedCornerShape(6.dp))
        .padding(18.dp)
        .verticalScroll(rememberScrollState())
        .testTag("velvet_fortune_dialog"),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = "VELVET FORTUNE READING",
          style = TextStyle(
            fontFamily = displayFont,
            fontWeight = FontWeight.Black,
            fontSize = 18.sp,
            letterSpacing = 0.7.sp,
            color = palette.accentMain
          )
        )
        IconButton(onClick = onDismiss) {
          Icon(
            imageVector = Icons.Default.Close,
            contentDescription = "Close fortune reading",
            tint = palette.textMain
          )
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      ArcanaCardCanvas(
        arcanaName = fortune.arcanaKey,
        modifier = Modifier
          .width(128.dp)
          .height(200.dp)
      )

      Spacer(modifier = Modifier.height(12.dp))

      Text(
        text = fortune.displayTitle,
        style = TextStyle(
          fontFamily = displayFont,
          fontWeight = FontWeight.Black,
          fontSize = 20.sp,
          color = palette.textMain
        ),
        textAlign = TextAlign.Center
      )

      Spacer(modifier = Modifier.height(8.dp))

      Text(
        text = fortune.fortuneText,
        style = MaterialTheme.typography.bodyMedium.copy(
          color = palette.textMuted,
          lineHeight = 20.sp
        ),
        textAlign = TextAlign.Center
      )

      Spacer(modifier = Modifier.height(12.dp))

      Box(
        modifier = Modifier
          .clip(RoundedCornerShape(4.dp))
          .background(palette.accentMain.copy(alpha = 0.16f))
          .border(1.dp, palette.accentMain, RoundedCornerShape(4.dp))
          .padding(horizontal = 12.dp, vertical = 6.dp)
      ) {
        Text(
          text = "LUCKY STAT: ${fortune.luckyStat.uppercase()}",
          style = TextStyle(
            fontFamily = displayFont,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 12.sp,
            letterSpacing = 0.6.sp,
            color = palette.accentMain
          )
        )
      }

      Spacer(modifier = Modifier.height(16.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)
      ) {
        DialogButton(
          text = "CLOSE",
          onClick = onDismiss,
          backgroundColor = Color.Transparent,
          textColor = palette.textMain,
          borderColor = palette.borderColor,
          testTag = "btn_fortune_close"
        )
        DialogButton(
          text = "DRAW AGAIN",
          onClick = onDrawAgain,
          backgroundColor = palette.accentMain,
          textColor = palette.onAccent,
          borderColor = palette.borderColor,
          testTag = "btn_fortune_redraw"
        )
      }
    }
  }
}
