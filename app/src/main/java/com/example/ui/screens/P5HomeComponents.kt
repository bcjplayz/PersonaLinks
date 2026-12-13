package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CalendarReminderSnapshot
import com.example.model.SocialStat
import com.example.model.StatDefinition
import com.example.ui.components.P5RansomTitle
import com.example.ui.theme.ArsenalFontFamily
import com.example.ui.theme.LibreFranklinFontFamily
import com.example.ui.theme.P5Accent
import com.example.ui.theme.SeverDangerRed

@Composable
fun P5CampCommandHeader(
  onQuickAddClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val enterAnim = remember { Animatable(0f) }
  LaunchedEffect(Unit) {
    enterAnim.animateTo(1f, tween(340, easing = FastOutSlowInEasing))
  }
  val plaqueShape = remember {
    GenericShape { size, _ ->
      moveTo(0f, size.height * 0.08f)
      lineTo(size.width * 0.98f, 0f)
      lineTo(size.width, size.height * 0.88f)
      lineTo(size.width * 0.02f, size.height)
      close()
    }
  }
  val addBtnShape = remember {
    GenericShape { size, _ ->
      moveTo(size.width * 0.07f, 0f)
      lineTo(size.width, size.height * 0.09f)
      lineTo(size.width * 0.93f, size.height)
      lineTo(0f, size.height * 0.90f)
      close()
    }
  }

  Row(
    modifier = modifier
      .fillMaxWidth()
      .graphicsLayer {
        alpha = enterAnim.value
        translationX = (1f - enterAnim.value) * -28f
      },
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically
  ) {
    // Slanted "CaMP & MaiN / CoMMaND SeLecT" plaque inspired by Image 1
    Box(
      modifier = Modifier
        .weight(1f)
        .padding(end = 8.dp)
        .graphicsLayer { rotationZ = -2.2f }
        .shadow(6.dp, plaqueShape)
        .clip(plaqueShape)
        .background(Color.Black)
        .border(2.dp, Color.White, plaqueShape)
        .padding(horizontal = 12.dp, vertical = 7.dp)
    ) {
      Column {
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
              text = "01",
              style = TextStyle(
                fontFamily = LibreFranklinFontFamily,
                fontWeight = FontWeight.Black,
                fontStyle = FontStyle.Italic,
                fontSize = 11.sp,
                color = Color.White
              )
            )
          }
          P5RansomTitle(
            text = "CaMP & MaiN",
            fontSizeSp = 19.5f,
            baseColor = Color.White,
            accentBoxColor = P5Accent
          )
        }
        Text(
          text = "COMMAND SELECT · PHANTOM NETWORK",
          style = TextStyle(
            fontFamily = ArsenalFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 10.sp,
            letterSpacing = 0.9.sp,
            color = Color(0xFFFFD8DB)
          ),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
      }
    }

    // Jagged Crimson "+ NEW LINK" Command Button
    Row(
      modifier = Modifier
        .heightIn(min = 48.dp)
        .graphicsLayer { rotationZ = 2f }
        .shadow(6.dp, addBtnShape)
        .clip(addBtnShape)
        .background(P5Accent)
        .border(2.dp, Color.Black, addBtnShape)
        .clickable(role = Role.Button, onClick = onQuickAddClick)
        .minimumInteractiveComponentSize()
        .padding(horizontal = 13.dp, vertical = 10.dp)
        .testTag("home_quick_add_btn"),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
      Icon(
        imageVector = Icons.Default.Add,
        contentDescription = null,
        tint = Color.White,
        modifier = Modifier.size(18.dp)
      )
      Text(
        text = "NEW LINK",
        style = TextStyle(
          fontFamily = LibreFranklinFontFamily,
          fontWeight = FontWeight.Black,
          fontStyle = FontStyle.Italic,
          fontSize = 14.sp,
          letterSpacing = 0.4.sp,
          color = Color.White
        )
      )
    }
  }
}

@Composable
fun P5PalaceCountdownCard(
  calendarSnapshot: CalendarReminderSnapshot,
  onRequestCalendarPermission: () -> Unit,
  onOpenCalendarClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val primary = calendarSnapshot.primaryReminder
  val followUps = remember(calendarSnapshot.allReminders) {
    calendarSnapshot.allReminders.drop(1).take(2)
  }
  val bannerShape = remember {
    GenericShape { size, _ ->
      moveTo(0f, size.height * 0.03f)
      lineTo(size.width, 0f)
      lineTo(size.width * 0.985f, size.height * 0.97f)
      lineTo(size.width * 0.015f, size.height)
      close()
    }
  }
  val ribbonShape = remember {
    GenericShape { size, _ ->
      moveTo(0f, size.height * 0.12f)
      lineTo(size.width, 0f)
      lineTo(size.width * 0.98f, size.height * 0.92f)
      lineTo(size.width * 0.02f, size.height)
      close()
    }
  }
  val countBoxShape = remember {
    GenericShape { size, _ ->
      moveTo(size.width * 0.08f, 0f)
      lineTo(size.width, size.height * 0.06f)
      lineTo(size.width * 0.91f, size.height)
      lineTo(0f, size.height * 0.94f)
      close()
    }
  }

  Column(
    modifier = modifier
      .fillMaxWidth()
      .shadow(8.dp, bannerShape)
      .clip(bannerShape)
      .background(Color(0xEB0A0A0E))
      .border(2.dp, Color.White, bannerShape)
      .padding(horizontal = 12.dp, vertical = 10.dp)
      .testTag("p5_palace_countdown_card"),
    verticalArrangement = Arrangement.spacedBy(6.dp)
  ) {
    // Top Image-2 style "Days until <Event>: <Count>" header
    val rawPrimaryTitle = (primary?.title ?: "Christmas").trimEnd().removeSuffix(":").trimEnd()
    val displayPrimaryTitle = if (rawPrimaryTitle.contains(":")) rawPrimaryTitle else "$rawPrimaryTitle:"
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = "Days until",
          style = TextStyle(
            fontFamily = LibreFranklinFontFamily,
            fontWeight = FontWeight.Black,
            fontStyle = FontStyle.Italic,
            fontSize = 12.sp,
            letterSpacing = 0.4.sp,
            color = P5Accent
          )
        )
        Text(
          text = displayPrimaryTitle,
          style = TextStyle(
            fontFamily = LibreFranklinFontFamily,
            fontWeight = FontWeight.Black,
            fontStyle = FontStyle.Italic,
            fontSize = 21.sp,
            lineHeight = 23.sp,
            color = Color.White,
            shadow = Shadow(color = Color.Black, offset = Offset(3f, 3f), blurRadius = 2f)
          ),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
      }

      Spacer(modifier = Modifier.width(8.dp))

      Box(
        modifier = Modifier
          .graphicsLayer { rotationZ = -4.5f }
          .clip(countBoxShape)
          .background(P5Accent)
          .border(2.dp, Color.White, countBoxShape)
          .padding(horizontal = 12.dp, vertical = 3.dp),
        contentAlignment = Alignment.Center
      ) {
        Text(
          text = when (val d = primary?.daysUntil) {
            null -> "—"
            0 -> "TODAY"
            else -> "$d"
          },
          style = TextStyle(
            fontFamily = LibreFranklinFontFamily,
            fontWeight = FontWeight.Black,
            fontStyle = FontStyle.Italic,
            fontSize = if (primary?.daysUntil == 0) 17.sp else 25.sp,
            lineHeight = 25.sp,
            color = Color.Black
          )
        )
      }
    }

    // Bright red slanted mission bar directly below (matching "Steal Madarame's heart")
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .graphicsLayer { rotationZ = -1.2f }
        .clip(ribbonShape)
        .background(P5Accent)
        .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
      Text(
        text = primary?.subtitle ?: "Dec 25 · Calendar Holiday",
        style = TextStyle(
          fontFamily = ArsenalFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 13.sp,
          color = Color.White
        ),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
    }

    // Sub-objective upcoming calendar rows (`『 ... 』` matching Image 2)
    followUps.forEach { ev ->
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = "『 ${ev.title} (${ev.dateLabel}) 』",
          style = TextStyle(
            fontFamily = ArsenalFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 12.5.sp,
            color = Color.White.copy(alpha = 0.94f)
          ),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f)
        )
        Text(
          text = if (ev.daysUntil == 0) "TODAY" else "${ev.daysUntil} DAYS",
          style = TextStyle(
            fontFamily = LibreFranklinFontFamily,
            fontWeight = FontWeight.Black,
            fontStyle = FontStyle.Italic,
            fontSize = 11.5.sp,
            color = Color(0xFFFFB3B8)
          )
        )
      }
    }

    // Calendar Sync / Open Calendar actions
    Row(
      modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      if (!calendarSnapshot.hasCalendarPermission) {
        Row(
          modifier = Modifier
            .weight(1f)
            .heightIn(min = 48.dp)
            .background(Color.White)
            .border(1.5.dp, Color.Black)
            .clickable(role = Role.Button, onClick = onRequestCalendarPermission)
            .minimumInteractiveComponentSize()
            .padding(horizontal = 10.dp, vertical = 8.dp)
            .testTag("p5_sync_calendar_btn"),
          horizontalArrangement = Arrangement.Center,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Icon(
            imageVector = Icons.Default.Sync,
            contentDescription = null,
            tint = Color.Black,
            modifier = Modifier.size(15.dp)
          )
          Spacer(modifier = Modifier.width(5.dp))
          Text(
            text = "SYNC DEVICE CALENDAR",
            style = TextStyle(
              fontFamily = LibreFranklinFontFamily,
              fontWeight = FontWeight.Black,
              fontSize = 11.sp,
              letterSpacing = 0.4.sp,
              color = Color.Black
            ),
            maxLines = 1
          )
        }
      }

      Row(
        modifier = Modifier
          .weight(1f)
          .heightIn(min = 48.dp)
          .background(Color(0xFF1A1A22))
          .border(1.5.dp, Color.White)
          .clickable(role = Role.Button, onClick = onOpenCalendarClick)
          .minimumInteractiveComponentSize()
          .padding(horizontal = 10.dp, vertical = 8.dp)
          .testTag("p5_open_calendar_btn"),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Icon(
          imageVector = Icons.Default.CalendarMonth,
          contentDescription = null,
          tint = Color.White,
          modifier = Modifier.size(15.dp)
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
          text = if (calendarSnapshot.hasCalendarPermission) "CALENDAR & TARGETS" else "CUSTOM TARGETS",
          style = TextStyle(
            fontFamily = LibreFranklinFontFamily,
            fontWeight = FontWeight.Black,
            fontSize = 11.sp,
            letterSpacing = 0.4.sp,
            color = Color.White
          ),
          maxLines = 1
        )
      }
    }
  }
}

@Composable
fun P5CampCooperationCard(
  activeCount: Int,
  maxedCount: Int,
  reversedCount: Int,
  onViewAllBondsClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val cardShape = remember {
    GenericShape { size, _ ->
      moveTo(size.width * 0.015f, 0f)
      lineTo(size.width, size.height * 0.04f)
      lineTo(size.width * 0.985f, size.height)
      lineTo(0f, size.height * 0.96f)
      close()
    }
  }

  Column(
    modifier = modifier
      .fillMaxWidth()
      .graphicsLayer { rotationZ = -0.8f }
      .shadow(6.dp, cardShape)
      .clip(cardShape)
      .background(Color.White)
      .border(2.2.dp, Color.Black, cardShape)
      .padding(horizontal = 12.dp, vertical = 10.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp)
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Box(
        modifier = Modifier
          .graphicsLayer { rotationZ = -1.6f }
          .background(Color.Black)
          .padding(horizontal = 9.dp, vertical = 3.dp)
      ) {
        P5RansomTitle(
          text = "CooPeRaTioN",
          fontSizeSp = 16.5f,
          baseColor = Color.White,
          accentBoxColor = P5Accent
        )
      }

      Row(
        modifier = Modifier
          .heightIn(min = 48.dp)
          .background(P5Accent)
          .border(1.5.dp, Color.Black)
          .clickable(role = Role.Button, onClick = onViewAllBondsClick)
          .minimumInteractiveComponentSize()
          .padding(horizontal = 10.dp, vertical = 6.dp)
          .testTag("home_view_all_bonds_btn"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
      ) {
        Text(
          text = "ALL BONDS",
          style = TextStyle(
            fontFamily = LibreFranklinFontFamily,
            fontWeight = FontWeight.Black,
            fontStyle = FontStyle.Italic,
            fontSize = 12.5.sp,
            color = Color.White
          )
        )
        Icon(
          imageVector = Icons.AutoMirrored.Filled.ArrowForward,
          contentDescription = "View all bonds",
          tint = Color.White,
          modifier = Modifier.size(15.dp)
        )
      }
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      P5CommandMetricBlock(
        label = "ACTIVE",
        value = "$activeCount",
        valueColor = Color.White,
        bgColor = Color.Black,
        accentColor = Color.White,
        modifier = Modifier.weight(1f)
      )
      P5CommandMetricBlock(
        label = "MAXED",
        value = "$maxedCount",
        valueColor = if (maxedCount > 0) Color(0xFFFFD600) else Color.White,
        bgColor = Color.Black,
        accentColor = P5Accent,
        modifier = Modifier.weight(1f)
      )
      P5CommandMetricBlock(
        label = "REVERSED",
        value = "$reversedCount",
        valueColor = if (reversedCount > 0) Color(0xFFFF5E66) else Color(0xFFB8B8C0),
        bgColor = Color.Black,
        accentColor = if (reversedCount > 0) SeverDangerRed else Color(0xFF4A4A52),
        modifier = Modifier.weight(1f)
      )
    }
  }
}

@Composable
private fun P5CommandMetricBlock(
  label: String,
  value: String,
  valueColor: Color,
  bgColor: Color,
  accentColor: Color,
  modifier: Modifier = Modifier
) {
  Column(
    modifier = modifier
      .background(bgColor)
      .border(1.5.dp, accentColor)
      .padding(horizontal = 6.dp, vertical = 7.dp),
    horizontalAlignment = Alignment.CenterHorizontally
  ) {
    Text(
      text = value,
      style = TextStyle(
        fontFamily = LibreFranklinFontFamily,
        fontWeight = FontWeight.Black,
        fontStyle = FontStyle.Italic,
        fontSize = 22.sp,
        lineHeight = 23.sp,
        color = valueColor
      )
    )
    Text(
      text = label,
      style = TextStyle(
        fontFamily = LibreFranklinFontFamily,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 9.5.sp,
        letterSpacing = 0.6.sp,
        color = Color(0xFFE0E0E6)
      )
    )
  }
}

@Composable
fun P5CampParametersCard(
  statDefs: List<StatDefinition>,
  statsMap: Map<String, SocialStat>,
  onOpenStatsClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val cardShape = remember {
    GenericShape { size, _ ->
      moveTo(0f, size.height * 0.03f)
      lineTo(size.width * 0.985f, 0f)
      lineTo(size.width, size.height * 0.96f)
      lineTo(size.width * 0.015f, size.height)
      close()
    }
  }

  Column(
    modifier = modifier
      .fillMaxWidth()
      .graphicsLayer { rotationZ = 0.7f }
      .shadow(6.dp, cardShape)
      .clip(cardShape)
      .background(Color(0xFF0A0A0D))
      .border(2.2.dp, Color.White, cardShape)
      .clickable(
        role = Role.Button,
        onClickLabel = "Open Social Stats screen",
        onClick = onOpenStatsClick
      )
      .minimumInteractiveComponentSize()
      .padding(12.dp)
      .testTag("home_stats_pill"),
    verticalArrangement = Arrangement.spacedBy(8.dp)
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Box(
        modifier = Modifier
          .graphicsLayer { rotationZ = -1.5f }
          .background(Color.White)
          .padding(horizontal = 8.dp, vertical = 2.dp)
      ) {
        P5RansomTitle(
          text = "STaTuS / STaTS",
          fontSizeSp = 15.5f,
          baseColor = Color.Black,
          accentBoxColor = P5Accent
        )
      }

      Text(
        text = "TRAIN & TASKS ›",
        style = TextStyle(
          fontFamily = LibreFranklinFontFamily,
          fontWeight = FontWeight.Black,
          fontStyle = FontStyle.Italic,
          fontSize = 12.sp,
          letterSpacing = 0.4.sp,
          color = P5Accent
        )
      )
    }

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
      statDefs.forEach { def ->
        val stat = statsMap[def.name]
        val rank = (stat?.rankInt ?: 1).coerceIn(1, def.maxRank)
        val isMax = rank >= def.maxRank
        val rankLabel = def.titles.getOrElse((rank - 1).coerceIn(0, (def.titles.size - 1).coerceAtLeast(0))) { "Rank $rank" }
        val progress = if (isMax) 1f else {
          val pts = (stat?.pointsInt ?: 0).coerceAtLeast(0)
          val needed = def.pointsNeededForRank(rank).coerceAtLeast(1)
          (pts.toFloat() / needed.toFloat()).coerceIn(0f, 1f)
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          Text(
            text = def.name.uppercase(),
            style = TextStyle(
              fontFamily = LibreFranklinFontFamily,
              fontWeight = FontWeight.ExtraBold,
              fontSize = 11.sp,
              color = Color.White
            ),
            modifier = Modifier.widthIn(min = 84.dp),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )

          Box(
            modifier = Modifier
              .weight(1f)
              .height(8.dp)
              .background(Color(0xFF1F1F26))
              .border(1.dp, Color.White.copy(alpha = 0.7f))
          ) {
            Box(
              modifier = Modifier
                .fillMaxSize()
                .fillMaxWidth(if (isMax) 1f else progress.coerceAtLeast(0.06f))
                .background(if (isMax) Color(0xFFFFD600) else P5Accent)
            )
          }

          Text(
            text = if (isMax) "MAX" else "LV.$rank",
            style = TextStyle(
              fontFamily = LibreFranklinFontFamily,
              fontWeight = FontWeight.Black,
              fontStyle = FontStyle.Italic,
              fontSize = 12.5.sp,
              color = if (isMax) Color(0xFFFFD600) else Color.White
            ),
            modifier = Modifier.widthIn(min = 34.dp)
          )

          Text(
            text = rankLabel,
            style = TextStyle(
              fontFamily = ArsenalFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 12.sp,
              color = Color(0xFFD0C4C8)
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.widthIn(max = 88.dp)
          )
        }
      }
    }
  }
}
