package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.PersonaThemeMode
import com.example.model.SocialStat
import com.example.model.SocialStatsCatalog
import com.example.model.StatDefinition
import com.example.model.StatPulseEffect
import com.example.model.StatTask
import com.example.ui.components.SocialStatsChartCard
import com.example.ui.components.SocialStatsHeaderBanner
import com.example.ui.components.SocialStatsThemeBackdrop
import com.example.ui.theme.AntonFontFamily
import com.example.ui.theme.CosmeticaFontFamily
import com.example.ui.theme.LibreFranklinFontFamily
import com.example.ui.theme.LocalPersonaPalette
import com.example.ui.theme.P4Accent
import com.example.ui.theme.P4Ink
import com.example.ui.theme.P5Accent
import com.example.ui.theme.P5Gold

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SocialStatsScreen(
  themeMode: PersonaThemeMode,
  statsMap: Map<String, SocialStat>,
  statTasks: List<StatTask>,
  activePulse: StatPulseEffect?,
  onTrainStat: (StatDefinition, SocialStat?, Int, Offset) -> Unit,
  onAddTaskClick: () -> Unit,
  onCompleteTask: (StatTask, Offset) -> Unit,
  onDeleteTask: (String) -> Unit,
  modifier: Modifier = Modifier
) {
  val palette = LocalPersonaPalette.current
  val definitions = remember(themeMode) { SocialStatsCatalog.definitionsFor(themeMode) }
  val displayFont = when (themeMode) {
    PersonaThemeMode.P3 -> CosmeticaFontFamily
    PersonaThemeMode.P5 -> LibreFranklinFontFamily
    PersonaThemeMode.P4 -> AntonFontFamily
  }

  val cardBg = when (themeMode) {
    PersonaThemeMode.P3 -> Color(0xD90E1524)
    PersonaThemeMode.P4 -> Color(0xF5FFF8DF)
    PersonaThemeMode.P5 -> Color(0xEB141419)
  }
  val cardBorder = when (themeMode) {
    PersonaThemeMode.P3 -> Color(0xFF288CFF).copy(alpha = 0.72f)
    PersonaThemeMode.P4 -> P4Ink
    PersonaThemeMode.P5 -> Color.White.copy(alpha = 0.88f)
  }
  val cardTextMain = when (themeMode) {
    PersonaThemeMode.P3 -> Color.White
    PersonaThemeMode.P4 -> P4Ink
    PersonaThemeMode.P5 -> Color.White
  }
  val cardTextMuted = when (themeMode) {
    PersonaThemeMode.P3 -> Color(0xFFA9D8FF)
    PersonaThemeMode.P4 -> Color(0xFF6B5D4D)
    PersonaThemeMode.P5 -> Color(0xFFD1D1D6)
  }
  val cardAccent = when (themeMode) {
    PersonaThemeMode.P3 -> Color(0xFF44B6FF)
    PersonaThemeMode.P4 -> Color(0xFFFF8F00)
    PersonaThemeMode.P5 -> P5Gold
  }
  val cardOnAccent = when (themeMode) {
    PersonaThemeMode.P3 -> Color(0xFF04142B)
    PersonaThemeMode.P4 -> Color.White
    PersonaThemeMode.P5 -> Color.Black
  }

  SocialStatsThemeBackdrop(
    themeMode = themeMode,
    modifier = modifier
  ) {
    Box(
      modifier = Modifier.fillMaxSize(),
      contentAlignment = Alignment.TopCenter
    ) {
      LazyColumn(
        modifier = Modifier
          .fillMaxSize()
          .widthIn(max = 660.dp),
        contentPadding = PaddingValues(
          start = if (themeMode == PersonaThemeMode.P4) 24.dp else 12.dp,
          end = 12.dp,
          top = 10.dp,
          bottom = 18.dp
        ),
        verticalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        item {
          SocialStatsHeaderBanner(themeMode = themeMode)
        }

        item {
          SocialStatsChartCard(
            themeMode = themeMode,
            statsMap = statsMap,
            activePulse = activePulse
          )
        }

        // Quick 1-Click Stat Tasks Header
        item {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(top = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Column {
              Text(
                text = "QUICK ACTIVITIES",
                style = TextStyle(
                  fontFamily = displayFont,
                  fontWeight = FontWeight.Black,
                  fontSize = 20.sp,
                  letterSpacing = 0.8.sp,
                  color = cardTextMain
                )
              )
              Text(
                text = "Tap any task to add stat points in one click",
                style = MaterialTheme.typography.bodySmall.copy(
                  fontSize = 11.5.sp,
                  fontWeight = FontWeight.SemiBold,
                  color = cardTextMuted
                )
              )
            }

            Row(
              modifier = Modifier
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(if (themeMode == PersonaThemeMode.P5) P5Accent else cardAccent)
                .border(1.5.dp, cardBorder, RoundedCornerShape(4.dp))
                .clickable(role = Role.Button, onClick = onAddTaskClick)
                .minimumInteractiveComponentSize()
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .testTag("btn_add_stat_task"),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
              val btnTextCol = if (themeMode == PersonaThemeMode.P5) Color.White else cardOnAccent
              Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "New Task",
                tint = btnTextCol,
                modifier = Modifier.size(18.dp)
              )
              Text(
                text = "NEW TASK",
                style = TextStyle(
                  fontFamily = displayFont,
                  fontWeight = FontWeight.Black,
                  fontSize = 14.sp,
                  letterSpacing = 0.6.sp,
                  color = btnTextCol
                )
              )
            }
          }
        }

        if (statTasks.isEmpty()) {
          item {
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(4.dp))
                .background(cardBg.copy(alpha = 0.85f))
                .border(1.5.dp, cardBorder.copy(alpha = 0.6f), RoundedCornerShape(4.dp))
                .clickable(role = Role.Button, onClick = onAddTaskClick)
                .padding(horizontal = 14.dp, vertical = 14.dp)
            ) {
              Text(
                text = "No quick tasks yet — tap NEW TASK to add \"Studying\", \"Hung out with friends\", or custom one-off & repeatable activities.",
                style = MaterialTheme.typography.bodySmall.copy(
                  color = cardTextMuted,
                  fontWeight = FontWeight.SemiBold,
                  lineHeight = 18.sp
                )
              )
            }
          }
        } else {
          items(statTasks.size, key = { idx ->
            val t = statTasks[idx]
            if (t.id.isNotBlank()) "task_${t.id}" else "task_idx_$idx"
          }) { idx ->
            val task = statTasks[idx]
            var taskCenter by remember { mutableStateOf(Offset(400f, 700f)) }

            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(4.dp))
                .background(cardBg)
                .border(1.8.dp, cardBorder, RoundedCornerShape(4.dp))
                .onGloballyPositioned { coords ->
                  val pos = coords.positionInRoot()
                  taskCenter = Offset(
                    pos.x + coords.size.width * 0.65f,
                    pos.y + coords.size.height / 2f
                  )
                }
                .clickable(role = Role.Button) {
                  onCompleteTask(task, taskCenter)
                }
                .minimumInteractiveComponentSize()
                .padding(start = 12.dp, top = 8.dp, bottom = 8.dp, end = 4.dp)
                .testTag("stat_task_card_${task.id}"),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                  Text(
                    text = task.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                      fontWeight = FontWeight.ExtraBold,
                      fontSize = 16.sp,
                      color = cardTextMain
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                  )
                  Box(
                    modifier = Modifier
                      .clip(RoundedCornerShape(2.dp))
                      .background(
                        if (task.repeatable) cardAccent.copy(alpha = 0.22f)
                        else Color(0xFFFF5252).copy(alpha = 0.22f)
                      )
                      .padding(horizontal = 6.dp, vertical = 2.dp)
                  ) {
                    Text(
                      text = if (task.repeatable) {
                        if (task.completionCountInt > 0) "REPEAT ×${task.completionCountInt}" else "REPEATABLE"
                      } else {
                        "ONE-OFF"
                      },
                      style = TextStyle(
                        fontFamily = displayFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        letterSpacing = 0.5.sp,
                        color = if (task.repeatable) cardAccent else Color(0xFFFF6E6E)
                      )
                    )
                  }
                }

                Spacer(modifier = Modifier.height(4.dp))

                FlowRow(
                  horizontalArrangement = Arrangement.spacedBy(5.dp),
                  verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                  task.statNames.forEach { statName ->
                    Box(
                      modifier = Modifier
                        .clip(RoundedCornerShape(2.dp))
                        .background(cardBorder.copy(alpha = 0.16f))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                      Text(
                        text = statName,
                        style = MaterialTheme.typography.bodySmall.copy(
                          fontSize = 11.sp,
                          fontWeight = FontWeight.Bold,
                          color = cardTextMain
                        )
                      )
                    }
                  }
                }
              }

              Spacer(modifier = Modifier.width(6.dp))

              // +Pts Tap Pill
              val notesIcon = "♪".repeat(task.pointsInt.coerceIn(1, 3))
              Box(
                modifier = Modifier
                  .clip(RoundedCornerShape(3.dp))
                  .background(cardAccent)
                  .padding(horizontal = 10.dp, vertical = 7.dp),
                contentAlignment = Alignment.Center
              ) {
                Text(
                  text = "+${task.pointsInt} $notesIcon",
                  style = TextStyle(
                    fontFamily = displayFont,
                    fontWeight = FontWeight.Black,
                    fontSize = 14.sp,
                    letterSpacing = 0.4.sp,
                    color = cardOnAccent
                  )
                )
              }

              IconButton(
                onClick = { onDeleteTask(task.id) },
                modifier = Modifier
                  .size(48.dp)
                  .testTag("btn_delete_stat_task_${task.id}")
              ) {
                Icon(
                  imageVector = Icons.Default.Close,
                  contentDescription = "Delete task ${task.title}",
                  tint = cardTextMuted,
                  modifier = Modifier.size(18.dp)
                )
              }
            }
          }
        }

        item {
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = "STAT BREAKDOWN",
            style = TextStyle(
              fontFamily = displayFont,
              fontWeight = FontWeight.Black,
              fontSize = 19.sp,
              letterSpacing = 0.8.sp,
              color = cardTextMain
            )
          )
        }

        items(definitions, key = { "${themeMode.key}_${it.name}" }) { def ->
          val currentStat = statsMap[def.name]
          val rank = (currentStat?.rankInt ?: 1).coerceIn(1, def.maxRank)
          val isMax = rank >= def.maxRank
          val stepLimit = def.pointsNeededForRank(rank)
          val stepPoints = if (isMax) stepLimit else (currentStat?.pointsInt ?: 0).coerceIn(0, stepLimit)
          val totalPoints = def.totalPointsAt(rank, stepPoints)
          val nextRankTotal = def.totalPointsNeededForNextRank(rank)
          val stageTitle = def.titles.getOrElse(rank - 1) { "Known" }

          val targetProgress = if (isMax) 1f else (stepPoints.toFloat() / stepLimit.toFloat()).coerceIn(0f, 1f)
          val animatedProgress by animateFloatAsState(
            targetValue = targetProgress,
            animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing),
            label = "stat_progress_${def.name}"
          )

          var buttonCenter by remember { mutableStateOf(Offset(400f, 600f)) }

          Column(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(4.dp))
              .background(cardBg)
              .border(2.dp, cardBorder, RoundedCornerShape(4.dp))
              .padding(horizontal = 12.dp, vertical = 10.dp)
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Row(verticalAlignment = Alignment.Bottom) {
                Text(
                  text = def.name,
                  style = MaterialTheme.typography.titleLarge.copy(
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = cardTextMain
                  )
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = "[$stageTitle]",
                  style = MaterialTheme.typography.bodySmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = cardTextMuted,
                    fontSize = 13.sp
                  )
                )
              }

              Text(
                text = if (isMax) "MAX" else "Lv.$rank",
                style = TextStyle(
                  fontFamily = displayFont,
                  fontWeight = FontWeight.Black,
                  fontSize = 24.sp,
                  color = cardAccent
                )
              )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Box(
              modifier = Modifier
                .fillMaxWidth()
                .height(12.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(if (themeMode == PersonaThemeMode.P4) P4Accent.copy(alpha = 0.22f) else palette.pipTrack)
                .border(1.dp, cardBorder.copy(alpha = 0.45f), RoundedCornerShape(2.dp))
            ) {
              Canvas(modifier = Modifier.fillMaxSize()) {
                val fillW = size.width * animatedProgress
                if (fillW > 0f) {
                  drawRect(
                    color = cardAccent,
                    size = Size(fillW, size.height)
                  )
                }
                val tickColor = cardBg.copy(alpha = 0.65f)
                for (t in 1..4) {
                  val tx = size.width * (t / 5f)
                  drawLine(
                    color = tickColor,
                    start = Offset(tx, 0f),
                    end = Offset(tx, size.height),
                    strokeWidth = 1.5.dp.toPx()
                  )
                }
              }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Column {
                Text(
                  text = if (isMax) {
                    "Mastered (${def.maxTotalPoints} total pts)"
                  } else {
                    "Rank Pts: $stepPoints/$stepLimit"
                  },
                  style = MaterialTheme.typography.bodySmall.copy(
                    color = cardTextMain,
                    fontWeight = FontWeight.Bold
                  )
                )
                if (!isMax) {
                  Text(
                    text = "Total: $totalPoints / $nextRankTotal pts (Next Lv.${rank + 1})",
                    style = MaterialTheme.typography.bodySmall.copy(
                      color = cardTextMuted,
                      fontSize = 11.5.sp,
                      fontWeight = FontWeight.SemiBold
                    )
                  )
                }
              }

              if (isMax) {
                Box(
                  modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(cardBorder.copy(alpha = 0.14f))
                    .border(1.5.dp, cardBorder, RoundedCornerShape(3.dp))
                    .padding(horizontal = 14.dp, vertical = 8.dp)
                    .testTag("train_stat_${def.name.lowercase()}"),
                  contentAlignment = Alignment.Center
                ) {
                  Text(
                    text = "COMPLETED",
                    style = TextStyle(
                      fontFamily = displayFont,
                      fontWeight = FontWeight.Black,
                      fontSize = 14.sp,
                      letterSpacing = 0.6.sp,
                      color = cardTextMuted
                    )
                  )
                }
              } else {
                Row(
                  horizontalArrangement = Arrangement.spacedBy(5.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  modifier = Modifier.onGloballyPositioned { coords ->
                    val pos = coords.positionInRoot()
                    buttonCenter = Offset(
                      pos.x + coords.size.width / 2f,
                      pos.y + coords.size.height / 2f
                    )
                  }
                ) {
                  StatTrainNoteButton(
                    label = "+1 ♪",
                    accentBg = cardAccent,
                    textColor = cardOnAccent,
                    borderColor = cardBorder,
                    fontFamily = displayFont,
                    onClick = { onTrainStat(def, currentStat, 1, buttonCenter) },
                    testTag = "train_stat_${def.name.lowercase()}"
                  )
                  StatTrainNoteButton(
                    label = "+2",
                    accentBg = cardBg,
                    textColor = cardAccent,
                    borderColor = cardAccent,
                    fontFamily = displayFont,
                    onClick = { onTrainStat(def, currentStat, 2, buttonCenter) },
                    testTag = "train_stat_${def.name.lowercase()}_2"
                  )
                  StatTrainNoteButton(
                    label = "+3",
                    accentBg = cardBg,
                    textColor = cardAccent,
                    borderColor = cardAccent,
                    fontFamily = displayFont,
                    onClick = { onTrainStat(def, currentStat, 3, buttonCenter) },
                    testTag = "train_stat_${def.name.lowercase()}_3"
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun StatTrainNoteButton(
  label: String,
  accentBg: Color,
  textColor: Color,
  borderColor: Color,
  fontFamily: androidx.compose.ui.text.font.FontFamily,
  onClick: () -> Unit,
  testTag: String
) {
  Box(
    modifier = Modifier
      .heightIn(min = 48.dp)
      .clip(RoundedCornerShape(3.dp))
      .background(accentBg)
      .border(1.5.dp, borderColor, RoundedCornerShape(3.dp))
      .clickable(role = Role.Button, onClick = onClick)
      .minimumInteractiveComponentSize()
      .padding(horizontal = 10.dp, vertical = 8.dp)
      .testTag(testTag),
    contentAlignment = Alignment.Center
  ) {
    Text(
      text = label,
      style = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.Black,
        fontSize = 14.sp,
        letterSpacing = 0.4.sp,
        color = textColor
      )
    )
  }
}
