package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Close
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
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
import com.example.ui.theme.AntonFontFamily
import com.example.ui.theme.InstrumentSerifFontFamily
import com.example.ui.theme.LocalPersonaPalette
import com.example.ui.theme.P3Accent
import com.example.ui.theme.P3OnAccent
import com.example.ui.theme.PlayfairFontFamily
import com.example.ui.theme.PlusJakartaFontFamily
import com.example.ui.theme.SeverDangerRed
import com.example.viewmodel.ContractCeremonyMode
import com.example.viewmodel.ContractCeremonyState
import com.example.viewmodel.RankUpCelebration
import kotlinx.coroutines.delay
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
  onPrevLink: (() -> Unit)? = null,
  onNextLink: (() -> Unit)? = null
) {
  BackHandler(onBack = onBack)
  val palette = LocalPersonaPalette.current
  val isP3 = palette.mode == PersonaThemeMode.P3
  val isMax = link.rankInt >= 10
  val cardTilt = remember { -5.5f }

  Box(modifier = Modifier.fillMaxSize()) {
    // Background matching Persona 3 Reload Social Link Dossier (Image 2)
    if (isP3) {
      Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        // Base royal-to-aqua P3R backdrop
        drawRect(
          brush = Brush.linearGradient(
            colors = listOf(Color(0xFF00AAFA), Color(0xFF005BD4), Color(0xFF003299)),
            start = Offset(w * 0.45f, 0f),
            end = Offset(w * 0.25f, h)
          )
        )

        // Upper slanted deep-cobalt banner behind Arcana / Rank / Stars
        val topBanner = Path().apply {
          moveTo(0f, 0f)
          lineTo(w, 0f)
          lineTo(w, h * 0.28f)
          lineTo(0f, h * 0.37f)
          close()
        }
        drawPath(topBanner, color = Color(0xFF041446).copy(alpha = 0.94f))

        // Subtle cyan highlight streak across top edge
        drawRect(
          brush = Brush.radialGradient(
            colors = listOf(Color(0x5522EEFF), Color.Transparent),
            center = Offset(w * 0.56f, h * 0.08f),
            radius = size.maxDimension * 0.48f
          )
        )

        // Lower-right white diagonal corner slash (Image 2 bottom-right)
        val bottomWhiteSlash = Path().apply {
          moveTo(w, h * 0.46f)
          lineTo(w, h)
          lineTo(w * 0.14f, h)
          close()
        }
        drawPath(bottomWhiteSlash, color = Color.White.copy(alpha = 0.90f))

        // Small cobalt/crimson geometric shards near the diagonal seam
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
    } else {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(palette.dossierBrush)
      )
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
          // Top giant header: SOCIAL LINK with optional < / > switch arrows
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
                    tint = if (isP3) Color(0xFFFF3A44) else palette.accentMain,
                    modifier = Modifier.size(30.dp)
                  )
                }
              }

              Text(
                text = if (palette.mode == PersonaThemeMode.P5) "CONFIDANT" else "SOCIAL LINK",
                style = TextStyle(
                  fontFamily = AntonFontFamily,
                  fontSize = 34.sp,
                  letterSpacing = 0.5.sp,
                  color = if (isP3) Color.White else palette.textMain,
                  shadow = Shadow(
                    color = Color(0x88000F2E),
                    offset = Offset(3f, 3f),
                    blurRadius = 6f
                  )
                )
              )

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
                    tint = if (isP3) Color(0xFFFF3A44) else palette.accentMain,
                    modifier = Modifier.size(30.dp)
                  )
                }
              }
            }
          }

          Spacer(modifier = Modifier.height(2.dp))

          // Upper section: Left (Affiliation, Arcana, Rank, 10 Stars) + Right (Tilted Tarot Card)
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
                  color = if (isP3) Color.White else palette.textMuted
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
                      color = if (isP3) Color.White else palette.textMain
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
                      color = if (isP3) Color.White else palette.textMain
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
                      color = if (isP3) {
                        Color.White
                      } else if (palette.mode == PersonaThemeMode.P4) {
                        Color(0xFFD97706)
                      } else {
                        palette.accentMain
                      }
                    )
                  )
                }
              }

              // 10 Stars row matching Image 2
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
                      if (isP3) Color.White else if (palette.mode == PersonaThemeMode.P4) Color(0xFFD97706) else palette.accentMain
                    } else {
                      if (isP3) Color.White.copy(alpha = 0.28f) else if (palette.mode == PersonaThemeMode.P4) Color.Black.copy(alpha = 0.2f) else Color.White.copy(alpha = 0.25f)
                    }
                  )
                }
              }
            }

            // Large tilted Tarot Card centerpiece (no character portrait)
            ArcanaCardCanvas(
              arcanaName = link.arcana,
              borderWidth = 2.dp,
              cornerRadius = 3.dp,
              modifier = Modifier
                .padding(top = 8.dp, end = 4.dp)
                .size(
                  width = if (isLandscape) 128.dp else 104.dp,
                  height = if (isLandscape) 190.dp else 156.dp
                )
                .graphicsLayer {
                  rotationZ = cardTilt
                  shadowElevation = 18f
                }
            )
          }

          Spacer(modifier = Modifier.height(10.dp))

          if (isLandscape) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(18.dp),
              verticalAlignment = Alignment.Top
            ) {
              DossierEventNoteBlock(
                note = link.latestEventNote,
                isP3 = isP3,
                modifier = Modifier.weight(1f)
              )
              DossierBioBlock(
                name = link.name,
                description = link.description,
                isP3 = isP3,
                modifier = Modifier.weight(1f)
              )
            }
          } else {
            DossierEventNoteBlock(
              note = link.latestEventNote,
              isP3 = isP3,
              modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(14.dp))
            DossierBioBlock(
              name = link.name,
              description = link.description,
              isP3 = isP3,
              modifier = Modifier
                .fillMaxWidth()
                .padding(start = 18.dp)
            )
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
              textColor = if (isP3) Color.White else palette.textMain,
              borderColor = if (isP3) Color(0xFF03103D) else palette.borderColor,
              backgroundColor = if (isP3) Color(0xE603103D) else null,
              modifier = Modifier.weight(1f),
              testTag = "btn_detail_close"
            )
            DossierSmallButton(
              text = "EDIT",
              onClick = onEdit,
              textColor = if (isP3) Color.White else palette.textMain,
              borderColor = if (isP3) Color(0xFF03103D) else palette.borderColor,
              backgroundColor = if (isP3) Color(0xE603103D) else null,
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

          DossierSmallButton(
            text = if (isMax) "MAX BOND VOW" else "CONTRACT VOW",
            onClick = onContractVow,
            backgroundColor = Color(0xFF03103D),
            textColor = P3Accent,
            borderColor = P3Accent,
            modifier = Modifier.fillMaxWidth(),
            testTag = "btn_detail_vow"
          )

          Box(
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 52.dp)
              .alpha(if (isMax) 0.55f else 1f)
              .clip(RoundedCornerShape(4.dp))
              .background(if (isMax) Color(0xFF14243D) else palette.accentMain)
              .border(2.dp, if (isP3) Color(0xFF03103D) else palette.borderColor, RoundedCornerShape(4.dp))
              .clickable(enabled = !isMax, role = Role.Button, onClick = onRankUp)
              .minimumInteractiveComponentSize()
              .padding(vertical = 12.dp)
              .testTag("btn_detail_rankup"),
            contentAlignment = Alignment.Center
          ) {
            Text(
              text = if (isMax) "MAX RANK REACHED (10 / 10)" else "+ RANK UP",
              style = TextStyle(
                fontFamily = AntonFontFamily,
                fontSize = 20.sp,
                letterSpacing = 0.8.sp,
                color = if (isMax) Color(0xFF9CB2C9) else palette.onAccent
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
  note: String,
  isP3: Boolean,
  modifier: Modifier = Modifier
) {
  val palette = LocalPersonaPalette.current
  val displayNote = note.ifBlank {
    "You spent time together. The bond between you has grown slightly deeper..."
  }
  Box(
    modifier = modifier
      .clip(RoundedCornerShape(4.dp))
      .background(if (isP3) Color(0x3D021034) else palette.dialogueBg)
      .then(
        if (isP3) Modifier else Modifier.border(2.dp, palette.dialogueBorder, RoundedCornerShape(4.dp))
      )
      .padding(horizontal = 12.dp, vertical = 10.dp)
  ) {
    Text(
      text = displayNote,
      style = TextStyle(
        fontFamily = PlusJakartaFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 22.sp,
        color = if (isP3) Color.White else palette.dialogueText,
        shadow = if (isP3) {
          Shadow(color = Color(0xAA010A24), offset = Offset(1f, 2f), blurRadius = 4f)
        } else {
          null
        }
      )
    )
  }
}

@Composable
private fun DossierBioBlock(
  name: String,
  description: String,
  isP3: Boolean,
  modifier: Modifier = Modifier
) {
  val palette = LocalPersonaPalette.current
  Column(
    modifier = modifier
      .graphicsLayer {
        if (isP3) rotationZ = -1.2f
      }
      .shadow(6.dp, RoundedCornerShape(2.dp))
      .clip(RoundedCornerShape(2.dp))
      .background(if (isP3) Color(0xFF030D2E) else palette.charCardBg)
      .border(2.dp, if (isP3) Color(0xFF00B4F0) else palette.charCardBorder, RoundedCornerShape(2.dp))
      .padding(horizontal = 14.dp, vertical = 12.dp)
  ) {
    Text(
      text = name,
      style = TextStyle(
        fontFamily = PlayfairFontFamily,
        fontWeight = FontWeight.Bold,
        fontStyle = FontStyle.Italic,
        fontSize = 24.sp,
        color = if (isP3) Color(0xFF00E5FF) else if (palette.mode == PersonaThemeMode.P4) Color(0xFFD97706) else palette.accentMain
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
        color = if (isP3) Color.White else palette.textMuted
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

  var visibleLines by remember(ceremony) { mutableIntStateOf(0) }
  LaunchedEffect(ceremony) {
    visibleLines = 0
    delay(160)
    visibleLines = 1
    delay(750)
    visibleLines = 2
    delay(850)
    visibleLines = 3
    if (isMaxRank) {
      delay(850)
      visibleLines = 4
    }
  }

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
      drawRect(
        brush = Brush.radialGradient(
          colors = listOf(Color(0xFF1958BD).copy(alpha = 0.24f), Color.Transparent),
          center = Offset(size.width * 0.55f, size.height * 0.52f),
          radius = size.maxDimension * 0.65f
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

    // Staggered full-screen Velvet Room poetry (matching Image 1 & Image 3)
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
        AnimatedVisibility(visible = visibleLines >= 1, enter = fadeIn(tween(550))) {
          Text(
            text = buildP3PoetryLine(
              PoetrySegment("I", lgSize),
              PoetrySegment(" am thou ...   ", smSize),
              PoetrySegment("Thou", mdSize),
              PoetrySegment(" art ", smSize),
              PoetrySegment("I", mdSize),
              PoetrySegment("...", smSize)
            ),
            modifier = Modifier
              .fillMaxWidth()
              .padding(start = if (isLandscape) 42.dp else 4.dp)
          )
        }

        if (!isMaxRank) {
          // Image 1: New Social Link Established
          AnimatedVisibility(visible = visibleLines >= 2, enter = fadeIn(tween(600))) {
            Text(
              text = buildP3PoetryLine(
                PoetrySegment("Thou", mdSize),
                PoetrySegment(" hast established a ", smSize),
                PoetrySegment("new bond", mdSize),
                PoetrySegment("...", smSize)
              ),
              modifier = Modifier
                .fillMaxWidth()
                .padding(start = if (isLandscape) 170.dp else 36.dp)
            )
          }

          AnimatedVisibility(visible = visibleLines >= 3, enter = fadeIn(tween(650))) {
            Column(verticalArrangement = Arrangement.spacedBy(if (isLandscape) 14.dp else 18.dp)) {
              Text(
                text = buildP3PoetryLine(
                  PoetrySegment("Thou", mdSize),
                  PoetrySegment(" shalt have our ", smSize),
                  PoetrySegment("blessing", mdSize),
                  PoetrySegment(" when ", smSize),
                  PoetrySegment("thou", mdSize),
                  PoetrySegment(" choosest", smSize)
                ),
                modifier = Modifier.fillMaxWidth()
              )
              Text(
                text = buildP3PoetryLine(
                  PoetrySegment("to create a ", smSize),
                  PoetrySegment("Persona", mdSize),
                  PoetrySegment(" of the ", smSize),
                  PoetrySegment(arcanaName, lgSize),
                  PoetrySegment(" Arcana...", smSize)
                ),
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(start = if (isLandscape) 156.dp else 32.dp)
              )
            }
          }
        } else {
          // Image 3: Rank 10 Maxed Awakening
          AnimatedVisibility(visible = visibleLines >= 2, enter = fadeIn(tween(600))) {
            Column(verticalArrangement = Arrangement.spacedBy(if (isLandscape) 10.dp else 14.dp)) {
              Text(
                text = buildP3PoetryLine(
                  PoetrySegment("The ", smSize),
                  PoetrySegment("bond", mdSize),
                  PoetrySegment(" thou hast ", smSize),
                  PoetrySegment("nurtured", mdSize),
                  PoetrySegment(" hath ", smSize),
                  PoetrySegment("finally", mdSize),
                  PoetrySegment(" matured.", smSize)
                ),
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(start = if (isLandscape) 118.dp else 24.dp)
              )
              Text(
                text = buildP3PoetryLine(
                  PoetrySegment("The innermost ", smSize),
                  PoetrySegment("power", mdSize),
                  PoetrySegment(" of the ", smSize),
                  PoetrySegment(arcanaName, lgSize),
                  PoetrySegment(" Arcana hath been set free.", smSize)
                ),
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(start = if (isLandscape) 104.dp else 20.dp)
              )
            }
          }

          AnimatedVisibility(visible = visibleLines >= 3, enter = fadeIn(tween(650))) {
            Text(
              text = buildP3PoetryLine(
                PoetrySegment("We", mdSize),
                PoetrySegment(" now bestow upon thee...", smSize)
              ),
              modifier = Modifier
                .fillMaxWidth()
                .padding(top = if (isLandscape) 12.dp else 14.dp)
            )
          }

          AnimatedVisibility(visible = visibleLines >= 4, enter = fadeIn(tween(650))) {
            Text(
              text = buildP3PoetryLine(
                PoetrySegment("The ", smSize),
                PoetrySegment("ultimate form", mdSize),
                PoetrySegment(" of the ", smSize),
                PoetrySegment(arcanaName, lgSize),
                PoetrySegment(" within thy self...", smSize)
              ),
              modifier = Modifier
                .fillMaxWidth()
                .padding(start = if (isLandscape) 94.dp else 20.dp)
            )
          }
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
  val size: TextUnit
)

private fun buildP3PoetryLine(vararg parts: PoetrySegment): AnnotatedString {
  val glowShadow = Shadow(
    color = Color(0xCC021028),
    offset = Offset(2f, 3f),
    blurRadius = 10f
  )
  return buildAnnotatedString {
    parts.forEach { segment ->
      withStyle(
        SpanStyle(
          fontFamily = InstrumentSerifFontFamily,
          fontWeight = FontWeight.Normal,
          fontSize = segment.size,
          letterSpacing = (-0.25).sp,
          color = Color.White,
          shadow = glowShadow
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
  BackHandler(onBack = onContinue)

  val cardEnter = remember(celebration) { Animatable(0f) }
  val rankEnter = remember(celebration) { Animatable(0f) }
  val newStarPop = remember(celebration) { Animatable(0f) }

  LaunchedEffect(celebration) {
    cardEnter.snapTo(0f)
    rankEnter.snapTo(0f)
    newStarPop.snapTo(0f)
    cardEnter.animateTo(1f, tween(210, easing = FastOutSlowInEasing))
    rankEnter.animateTo(1f, tween(180, easing = FastOutSlowInEasing))
    newStarPop.animateTo(1.36f, tween(140, easing = FastOutSlowInEasing))
    newStarPop.animateTo(1f, tween(180, easing = FastOutSlowInEasing))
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

    // P3R cobalt column, horizontal cyan band, electric blue shards, and 4-point sparkles (Image 2)
    Canvas(modifier = Modifier.fillMaxSize()) {
      val w = size.width
      val h = size.height

      // 1. Vertical royal blue column behind card
      val colLeft = if (isLandscape) w * 0.11f else w * 0.22f
      val colRight = if (isLandscape) w * 0.34f else w * 0.78f
      drawRect(
        color = Color(0xFF1A5AF0).copy(alpha = 0.88f),
        topLeft = Offset(colLeft, 0f),
        size = androidx.compose.ui.geometry.Size(colRight - colLeft, h)
      )

      // 2. Horizontal cyan ribbon behind rank info
      val bandTop = if (isLandscape) h * 0.56f else h * 0.59f
      val bandBottom = if (isLandscape) h * 0.71f else h * 0.73f
      drawRect(
        color = Color(0xFF0099D6).copy(alpha = 0.88f),
        topLeft = Offset(0f, bandTop),
        size = androidx.compose.ui.geometry.Size(w, bandBottom - bandTop)
      )

      // 3. Dark royal angled accent shard at lower-left
      val leftShard = Path().apply {
        moveTo(0f, h * 0.74f)
        lineTo(w * 0.12f, h * 0.70f)
        lineTo(w * 0.18f, h)
        lineTo(0f, h)
        close()
      }
      drawPath(leftShard, color = Color(0xFF0020A8).copy(alpha = 0.90f))

      // 4. Electric cobalt diagonal polygon shard behind the giant Rank Number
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
      drawPath(rankShard, color = Color(0xFF002CFF).copy(alpha = 0.92f))

      // 5. Four-point P3R sparkle bursts & trailing dust motes
      drawFourPointSparkle(Offset(w * 0.17f, h * 0.08f), 7.dp.toPx(), P3Accent)
      drawFourPointSparkle(Offset(w * 0.51f, h * 0.36f), 6.dp.toPx(), P3Accent)
      drawFourPointSparkle(Offset(w * 0.19f, h * 0.88f), 5.5.dp.toPx(), Color.White)
      drawFourPointSparkle(Offset(w * 0.41f, h * 0.27f), 4.5.dp.toPx(), Color.White.copy(alpha = 0.9f))
      drawFourPointSparkle(Offset(w * 0.77f, h * 0.47f), 5.dp.toPx(), P3Accent.copy(alpha = 0.85f))

      listOf(
        Offset(w * 0.43f, h * 0.20f),
        Offset(w * 0.48f, h * 0.15f),
        Offset(w * 0.54f, h * 0.11f),
        Offset(w * 0.58f, h * 0.08f),
        Offset(w * 0.29f, h * 0.86f)
      ).forEachIndexed { idx, pt ->
        drawCircle(
          color = P3Accent.copy(alpha = 0.75f),
          radius = (1.6f + (idx % 2) * 0.8f).dp.toPx(),
          center = pt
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
            newStarScale = newStarPop.value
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
                alpha = rankEnter.value
                translationX = (1f - rankEnter.value) * 36f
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
            newStarScale = newStarPop.value
          )
          RankUpNumberAndBanner(
            newRank = celebration.newRank,
            arcana = celebration.arcana,
            role = celebration.role,
            compact = true,
            modifier = Modifier
              .offset(y = (-14).dp)
              .graphicsLayer {
                alpha = rankEnter.value
                translationX = (1f - rankEnter.value) * 32f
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
  newStarScale: Float
) {
  val haloWidth = cardWidth * 1.72f
  val haloHeight = cardHeight * 1.32f

  Box(
    modifier = Modifier.size(width = haloWidth, height = haloHeight),
    contentAlignment = Alignment.Center
  ) {
    // Unfilled stars sit behind the card along the tilted 10-star halo
    Canvas(modifier = Modifier.fillMaxSize()) {
      drawHaloStars(
        newRank = newRank,
        drawFilledOnly = false,
        cardW = cardWidth.toPx(),
        cardH = cardHeight.toPx(),
        newStarScale = newStarScale
      )
    }

    ArcanaCardCanvas(
      arcanaName = arcanaName,
      borderWidth = 1.5.dp,
      cornerRadius = 3.dp,
      modifier = Modifier
        .size(width = cardWidth, height = cardHeight)
        .graphicsLayer {
          val s = 0.84f + 0.16f * cardEnterProgress
          scaleX = s
          scaleY = s
          alpha = cardEnterProgress
          rotationZ = -9f - (1f - cardEnterProgress) * 14f
          shadowElevation = 22f
        }
    )

    // Earned solid white glowing stars sit in front (matching Star #1 at bottom-left of card in Image 2)
    Canvas(modifier = Modifier.fillMaxSize()) {
      drawHaloStars(
        newRank = newRank,
        drawFilledOnly = true,
        cardW = cardWidth.toPx(),
        cardH = cardHeight.toPx(),
        newStarScale = newStarScale
      )
    }
  }
}

private fun DrawScope.drawHaloStars(
  newRank: Int,
  drawFilledOnly: Boolean,
  cardW: Float,
  cardH: Float,
  newStarScale: Float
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
      val popScale = if (starNumber == newRank) newStarScale.coerceAtLeast(0.05f) else 1f
      val outerR = 19.dp.toPx() * popScale
      val innerR = 7.6.dp.toPx() * popScale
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
private fun P3OkButton(
  onClick: () -> Unit,
  testTag: String,
  modifier: Modifier = Modifier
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
        .border(2.2.dp, Color(0xFFA2EE00), CircleShape),
      contentAlignment = Alignment.Center
    ) {
      Text(
        text = "A",
        style = TextStyle(
          fontFamily = PlusJakartaFontFamily,
          fontWeight = FontWeight.ExtraBold,
          fontSize = 15.sp,
          color = Color(0xFFA2EE00)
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
fun TimeTransitionOverlay(period: DayPeriod?) {
  if (period == null) return

  val slashProgress = remember(period) { Animatable(0f) }
  LaunchedEffect(period) {
    slashProgress.snapTo(0f)
    slashProgress.animateTo(1f, tween(340, easing = FastOutSlowInEasing))
    delay(920L)
    slashProgress.animateTo(0f, tween(320, easing = FastOutSlowInEasing))
  }

  val moon = remember(period) { LunarClockHelper.getMoonPhase() }
  val (_, dateStr, _) = remember(period) { LunarClockHelper.currentPeriodAndClock() }
  val p = slashProgress.value

  Box(
    modifier = Modifier.fillMaxSize(),
    contentAlignment = Alignment.Center
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val w = size.width
      val h = size.height
      val ribbon1OffsetY = -h * (1f - p)
      val ribbon2OffsetY = h * (1f - p)

      val path1 = Path().apply {
        moveTo(-w * 0.2f, ribbon1OffsetY - h * 0.1f)
        lineTo(w * 1.2f, ribbon1OffsetY + h * 0.12f)
        lineTo(w * 1.2f, ribbon1OffsetY + h * 0.62f)
        lineTo(-w * 0.2f, ribbon1OffsetY + h * 0.40f)
        close()
      }
      drawPath(path1, color = Color(0xFF00C8FF))

      val path2 = Path().apply {
        moveTo(-w * 0.2f, ribbon2OffsetY + h * 0.40f)
        lineTo(w * 1.2f, ribbon2OffsetY + h * 0.62f)
        lineTo(w * 1.2f, ribbon2OffsetY + h * 1.2f)
        lineTo(-w * 0.2f, ribbon2OffsetY + h * 1.2f)
        close()
      }
      drawPath(path2, color = Color(0xFF001F3B))
    }

    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      modifier = Modifier
        .alpha(p)
        .scale(0.85f + 0.15f * p)
        .padding(24.dp)
    ) {
      Text(
        text = period.title,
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
          color = P3Accent
        ),
        textAlign = TextAlign.Center
      )
    }
  }
}

@Composable
fun AddEditBondDialog(
  existingLink: SocialLink?,
  onDismiss: () -> Unit,
  onSubmit: (name: String, role: String, arcana: String, rank: Int, description: String) -> Unit
) {
  val palette = LocalPersonaPalette.current
  var name by remember(existingLink) { mutableStateOf(existingLink?.name ?: "") }
  var role by remember(existingLink) { mutableStateOf(existingLink?.role ?: "") }
  var arcana by remember(existingLink) { mutableStateOf(existingLink?.arcana ?: ARCANAS.first().name) }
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
      Spacer(modifier = Modifier.height(4.dp))
      Box {
        val selectedArc = ARCANAS.firstOrNull { it.name == arcana } ?: ARCANAS[0]
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 50.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(palette.inputBg)
            .border(1.5.dp, palette.borderColor, RoundedCornerShape(4.dp))
            .clickable(role = Role.DropdownList) { arcanaMenuOpen = true }
            .padding(horizontal = 12.dp),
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
          ARCANAS.forEach { a ->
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
            if (name.trim().isEmpty()) {
              nameError = true
            } else {
              onSubmit(name, role, arcana, rank, description)
            }
          },
          backgroundColor = palette.accentMain,
          textColor = palette.onAccent,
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
private fun DialogButton(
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
