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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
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
import com.example.ui.theme.LocalPersonaPalette
import com.example.ui.theme.P3Accent
import com.example.ui.theme.P3OnAccent
import com.example.ui.theme.PlayfairFontFamily
import com.example.ui.theme.SeverDangerRed
import com.example.viewmodel.RankUpCelebration
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun CompanionDossierOverlay(
  link: SocialLink,
  onBack: () -> Unit,
  onEdit: () -> Unit,
  onSever: () -> Unit,
  onContractVow: () -> Unit,
  onRankUp: () -> Unit
) {
  BackHandler(onBack = onBack)
  val palette = LocalPersonaPalette.current
  val isMax = link.rankInt >= 10

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(palette.dossierBrush)
      .systemBarsPadding()
      .padding(14.dp),
    contentAlignment = Alignment.TopCenter
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 480.dp)
        .verticalScroll(rememberScrollState()),
      verticalArrangement = Arrangement.SpaceBetween
    ) {
      Column(modifier = Modifier.fillMaxWidth()) {
        Text(
          text = if (palette.mode == PersonaThemeMode.P5) "Confidant" else "Social Link",
          style = TextStyle(
            fontFamily = AntonFontFamily,
            fontStyle = FontStyle.Italic,
            fontSize = 28.sp,
            color = palette.textMain
          )
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
          text = link.role.ifBlank { "Companion" },
          style = MaterialTheme.typography.titleMedium.copy(
            fontWeight = FontWeight.Bold,
            color = palette.textMuted
          )
        )

        Spacer(modifier = Modifier.height(4.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.Bottom
        ) {
          Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(2.dp))
                .background(Color.Black)
                .padding(horizontal = 7.dp, vertical = 2.dp)
            ) {
              Text(
                text = "ARCANA",
                style = TextStyle(
                  fontFamily = AntonFontFamily,
                  fontSize = 11.sp,
                  color = Color.White
                )
              )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = link.arcana,
              style = TextStyle(
                fontFamily = AntonFontFamily,
                fontStyle = FontStyle.Italic,
                fontSize = 34.sp,
                color = palette.textMain
              ),
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
          }

          Row(verticalAlignment = Alignment.Bottom) {
            Text(
              text = "RANK",
              style = TextStyle(
                fontFamily = PlayfairFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = palette.textMain
              ),
              modifier = Modifier.padding(bottom = 6.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = "${link.rankInt}",
              style = TextStyle(
                fontFamily = AntonFontFamily,
                fontStyle = FontStyle.Italic,
                fontSize = 48.sp,
                color = if (palette.mode == PersonaThemeMode.P4) Color(0xFFD97706) else palette.accentMain
              )
            )
          }
        }

        // 10 Stars row
        Row(
          horizontalArrangement = Arrangement.spacedBy(5.dp),
          modifier = Modifier.padding(vertical = 8.dp)
        ) {
          for (i in 1..10) {
            val filled = i <= link.rankInt
            Text(
              text = "★",
              fontSize = 20.sp,
              color = if (filled) {
                if (palette.mode == PersonaThemeMode.P4) Color(0xFFD97706) else palette.accentMain
              } else {
                if (palette.mode == PersonaThemeMode.P4) Color.Black.copy(alpha = 0.2f) else Color.White.copy(alpha = 0.25f)
              }
            )
          }
        }

        // Dialogue + Tarot Card stage
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .padding(vertical = 8.dp),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Box(
            modifier = Modifier
              .weight(1f)
              .fillMaxHeight()
              .clip(RoundedCornerShape(4.dp))
              .background(palette.dialogueBg)
              .border(2.dp, palette.dialogueBorder, RoundedCornerShape(4.dp))
              .padding(14.dp),
            contentAlignment = Alignment.CenterStart
          ) {
            Text(
              text = link.latestEventNote.ifBlank {
                "You spent time together. The bond between you has grown slightly deeper..."
              },
              style = MaterialTheme.typography.bodyMedium.copy(
                color = palette.dialogueText,
                fontWeight = FontWeight.Medium,
                lineHeight = 20.sp
              )
            )
          }

          ArcanaCardCanvas(
            arcanaName = link.arcana,
            borderWidth = 2.dp,
            cornerRadius = 4.dp,
            modifier = Modifier.size(width = 112.dp, height = 178.dp)
          )
        }

        // Character Bio Card
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(palette.charCardBg)
            .border(2.dp, palette.charCardBorder, RoundedCornerShape(4.dp))
            .padding(12.dp)
        ) {
          Text(
            text = link.name,
            style = MaterialTheme.typography.headlineMedium.copy(
              fontFamily = AntonFontFamily,
              fontSize = 28.sp,
              color = if (palette.mode == PersonaThemeMode.P4) Color(0xFFD97706) else palette.accentMain
            )
          )
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = link.description.ifBlank { "A companion profile registered in your bonds..." },
            style = MaterialTheme.typography.bodyMedium.copy(
              color = palette.textMuted,
              lineHeight = 19.sp
            )
          )
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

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
            textColor = palette.textMain,
            borderColor = palette.borderColor,
            modifier = Modifier.weight(1f),
            testTag = "btn_detail_close"
          )
          DossierSmallButton(
            text = "EDIT",
            onClick = onEdit,
            textColor = palette.textMain,
            borderColor = palette.borderColor,
            modifier = Modifier.weight(1f),
            testTag = "btn_detail_edit"
          )
          DossierSmallButton(
            text = "SEVER",
            onClick = onSever,
            textColor = SeverDangerRed,
            borderColor = SeverDangerRed,
            modifier = Modifier.weight(1f),
            testTag = "btn_detail_delete"
          )
        }

        DossierSmallButton(
          text = "CONTRACT VOW",
          onClick = onContractVow,
          backgroundColor = Color(0xFF00223D),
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
            .background(palette.accentMain)
            .border(2.dp, palette.borderColor, RoundedCornerShape(4.dp))
            .clickable(enabled = !isMax, role = Role.Button, onClick = onRankUp)
            .minimumInteractiveComponentSize()
            .padding(vertical = 12.dp)
            .testTag("btn_detail_rankup"),
          contentAlignment = Alignment.Center
        ) {
          Text(
            text = if (isMax) "MAX RANK REACHED" else "+ RANK UP",
            style = TextStyle(
              fontFamily = AntonFontFamily,
              fontSize = 20.sp,
              letterSpacing = 0.8.sp,
              color = palette.onAccent
            )
          )
        }
      }
    }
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
  arcanaName: String,
  onDismiss: () -> Unit
) {
  BackHandler(onBack = onDismiss)

  val infinite = rememberInfiniteTransition(label = "velvet_awakening")
  val sway by infinite.animateFloat(
    initialValue = -8f,
    targetValue = 8f,
    animationSpec = infiniteRepeatable(
      animation = tween(2600, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse
    ),
    label = "card_sway"
  )
  val glowPulse by infinite.animateFloat(
    initialValue = 0.96f,
    targetValue = 1.04f,
    animationSpec = infiniteRepeatable(
      animation = tween(2200, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse
    ),
    label = "card_pulse"
  )
  val mistPhase by infinite.animateFloat(
    initialValue = 0f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(
      animation = tween(5000, easing = LinearEasing),
      repeatMode = RepeatMode.Restart
    ),
    label = "mist_phase"
  )

  var visibleLines by remember(arcanaName) { mutableIntStateOf(0) }
  LaunchedEffect(arcanaName) {
    visibleLines = 0
    delay(250)
    visibleLines = 1
    delay(850)
    visibleLines = 2
    delay(950)
    visibleLines = 3
  }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(
        Brush.radialGradient(
          colors = listOf(Color(0xFF004B78), Color(0xFF001F3B), Color(0xFF000C17))
        )
      )
      .systemBarsPadding(),
    contentAlignment = Alignment.Center
  ) {
    // Velvet Room blue particle embers
    Canvas(modifier = Modifier.fillMaxSize()) {
      val count = 24
      for (i in 0 until count) {
        val progress = (mistPhase + i / count.toFloat()) % 1f
        val xRatio = ((i * 37) % 100) / 100f
        val x = size.width * xRatio + sin(progress * 2 * PI + i).toFloat() * 18f
        val y = size.height * (1f - progress)
        val alpha = (1f - kotlin.math.abs(progress - 0.5f) * 2f).coerceIn(0f, 0.55f)
        drawCircle(
          color = P3Accent.copy(alpha = alpha),
          radius = (3 + (i % 5)).toFloat(),
          center = Offset(x, y)
        )
      }
    }

    Column(
      modifier = Modifier
        .fillMaxWidth()
        .widthIn(max = 440.dp)
        .padding(22.dp),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      ArcanaCardCanvas(
        arcanaName = arcanaName,
        borderWidth = 2.dp,
        cornerRadius = 6.dp,
        modifier = Modifier
          .size(width = 144.dp, height = 226.dp)
          .graphicsLayer {
            rotationY = sway
            scaleX = glowPulse
            scaleY = glowPulse
          }
      )

      Spacer(modifier = Modifier.height(22.dp))

      Column(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(4.dp))
          .background(Color(0xD9001428))
          .border(2.dp, P3Accent, RoundedCornerShape(4.dp))
          .padding(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        AnimatedVisibility(visible = visibleLines >= 1, enter = fadeIn(tween(600))) {
          Text(
            text = "I am thou... Thou art I...",
            style = TextStyle(
              fontFamily = PlayfairFontFamily,
              fontStyle = FontStyle.Italic,
              fontSize = 18.sp,
              color = Color.White
            ),
            textAlign = TextAlign.Center
          )
        }

        AnimatedVisibility(visible = visibleLines >= 2, enter = fadeIn(tween(600))) {
          Text(
            text = "Thou hast established a new bond...",
            style = TextStyle(
              fontFamily = PlayfairFontFamily,
              fontStyle = FontStyle.Italic,
              fontSize = 18.sp,
              color = Color.White
            ),
            textAlign = TextAlign.Center
          )
        }

        AnimatedVisibility(visible = visibleLines >= 3, enter = fadeIn(tween(700))) {
          Text(
            text = "Thou shalt have our blessing when thou choosest to create a Persona of the $arcanaName Arcana...",
            style = TextStyle(
              fontFamily = PlayfairFontFamily,
              fontStyle = FontStyle.Italic,
              fontSize = 17.sp,
              color = P3Accent,
              lineHeight = 24.sp
            ),
            textAlign = TextAlign.Center
          )
        }
      }

      Spacer(modifier = Modifier.height(22.dp))

      Box(
        modifier = Modifier
          .heightIn(min = 50.dp)
          .clip(RoundedCornerShape(4.dp))
          .background(P3Accent)
          .border(2.dp, Color.White, RoundedCornerShape(4.dp))
          .clickable(role = Role.Button, onClick = onDismiss)
          .minimumInteractiveComponentSize()
          .padding(horizontal = 36.dp, vertical = 12.dp)
          .testTag("btn_contract_continue"),
        contentAlignment = Alignment.Center
      ) {
        Text(
          text = "I UNDERSTAND",
          style = TextStyle(
            fontFamily = AntonFontFamily,
            fontSize = 18.sp,
            letterSpacing = 1.sp,
            color = P3OnAccent
          )
        )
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
  val palette = LocalPersonaPalette.current

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(palette.rankUpBrush)
      .systemBarsPadding(),
    contentAlignment = Alignment.Center
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .widthIn(max = 400.dp)
        .padding(18.dp),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      // Card + 10-Star Semicircle Arc
      Box(
        modifier = Modifier
          .size(width = 270.dp, height = 290.dp),
        contentAlignment = Alignment.BottomCenter
      ) {
        // Semicircle Star Halo
        val radiusX = 120f
        val radiusY = 108f
        val startAngle = PI * 1.05
        val endAngle = -PI * 0.05
        for (i in 0 until 10) {
          val t = i / 9.0
          val angle = startAngle + t * (endAngle - startAngle)
          val xDp = (radiusX * cos(angle)).dp
          val yDp = (-118f - radiusY * sin(angle)).dp
          val filled = (i + 1) <= celebration.newRank
          Text(
            text = "★",
            fontSize = 22.sp,
            color = if (filled) Color.White else Color.White.copy(alpha = 0.28f),
            style = if (filled) {
              TextStyle(
                shadow = Shadow(
                  color = palette.accentMain,
                  offset = Offset.Zero,
                  blurRadius = 14f
                )
              )
            } else {
              TextStyle.Default
            },
            modifier = Modifier
              .align(Alignment.Center)
              .offset(x = xDp, y = yDp)
          )
        }

        ArcanaCardCanvas(
          arcanaName = celebration.arcana,
          borderWidth = 2.dp,
          cornerRadius = 5.dp,
          modifier = Modifier
            .size(width = 164.dp, height = 250.dp)
            .graphicsLayer {
              rotationZ = -6f
              rotationY = 10f
            }
        )
      }

      Spacer(modifier = Modifier.height(6.dp))

      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
      ) {
        Text(
          text = "${celebration.newRank}",
          style = TextStyle(
            fontFamily = AntonFontFamily,
            fontStyle = FontStyle.Italic,
            fontSize = 92.sp,
            color = Color.White,
            shadow = Shadow(color = Color.Black.copy(alpha = 0.55f), offset = Offset(6f, 6f), blurRadius = 6f)
          )
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(horizontalAlignment = Alignment.Start) {
          Text(
            text = "RANK",
            style = TextStyle(
              fontFamily = AntonFontFamily,
              fontStyle = FontStyle.Italic,
              fontSize = 20.sp,
              letterSpacing = 2.sp,
              color = Color.White
            )
          )
          Text(
            text = celebration.arcana,
            style = TextStyle(
              fontFamily = AntonFontFamily,
              fontStyle = FontStyle.Italic,
              fontSize = 34.sp,
              color = Color.White
            )
          )
          Spacer(modifier = Modifier.height(4.dp))
          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(2.dp))
              .background(Color.Black)
              .padding(horizontal = 12.dp, vertical = 4.dp)
          ) {
            Text(
              text = celebration.role,
              style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.Bold,
                color = Color.White
              )
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(24.dp))

      Box(
        modifier = Modifier
          .heightIn(min = 50.dp)
          .clip(RoundedCornerShape(4.dp))
          .background(palette.accentMain)
          .border(2.dp, Color.White, RoundedCornerShape(4.dp))
          .clickable(role = Role.Button, onClick = onContinue)
          .minimumInteractiveComponentSize()
          .padding(horizontal = 36.dp, vertical = 12.dp)
          .testTag("btn_close_cinematic"),
        contentAlignment = Alignment.Center
      ) {
        Text(
          text = "CONTINUE",
          style = TextStyle(
            fontFamily = AntonFontFamily,
            fontSize = 18.sp,
            letterSpacing = 1.sp,
            color = palette.onAccent
          )
        )
      }
    }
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

      // Upper cyan slash ribbon
      val path1 = Path().apply {
        moveTo(-w * 0.2f, ribbon1OffsetY - h * 0.1f)
        lineTo(w * 1.2f, ribbon1OffsetY + h * 0.12f)
        lineTo(w * 1.2f, ribbon1OffsetY + h * 0.62f)
        lineTo(-w * 0.2f, ribbon1OffsetY + h * 0.40f)
        close()
      }
      drawPath(path1, color = Color(0xFF00C8FF))

      // Lower deep navy slash ribbon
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
            text = "Rank $rank",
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
              text = { Text("Rank $r") },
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
        text = "${celebration.name} advanced to Rank ${celebration.newRank}!",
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
