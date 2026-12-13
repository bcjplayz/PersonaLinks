package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.graphics.Color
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
    enterAnim.animateTo(1f, tween(280, easing = FastOutSlowInEasing))
  }
  val shape = RoundedCornerShape(4.dp)

  Row(
    modifier = modifier
      .fillMaxWidth()
      .graphicsLayer {
        alpha = enterAnim.value
        translationY = (1f - enterAnim.value) * -10f
      },
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically
  ) {
    Row(
      modifier = Modifier
        .weight(1f)
        .padding(end = 10.dp)
        .clip(shape)
        .background(Color(0xFF0C0C11))
        .border(1.5.dp, Color.White, shape)
        .padding(end = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      Box(
        modifier = Modifier
          .width(6.dp)
          .height(48.dp)
          .background(P5Accent)
      )
      Column(modifier = Modifier.padding(vertical = 6.dp)) {
        Text(
          text = "HOME OVERVIEW",
          style = TextStyle(
            fontFamily = LibreFranklinFontFamily,
            fontWeight = FontWeight.Black,
            fontStyle = FontStyle.Italic,
            fontSize = 19.sp,
            letterSpacing = 0.6.sp,
            color = Color.White
          ),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
        Text(
          text = "PHANTOM NETWORK · CONFIDANT HUB",
          style = TextStyle(
            fontFamily = ArsenalFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 10.5.sp,
            letterSpacing = 0.6.sp,
            color = Color(0xFFD6C2C5)
          ),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
      }
    }

    Row(
      modifier = Modifier
        .heightIn(min = 48.dp)
        .shadow(4.dp, shape)
        .clip(shape)
        .background(P5Accent)
        .border(1.8.dp, Color.White, shape)
        .clickable(role = Role.Button, onClick = onQuickAddClick)
        .minimumInteractiveComponentSize()
        .padding(horizontal = 14.dp, vertical = 10.dp)
        .testTag("home_quick_add_btn"),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(5.dp)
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
  val upcoming = remember(calendarSnapshot.allReminders) {
    calendarSnapshot.allReminders.take(3)
  }
  val cardShape = RoundedCornerShape(4.dp)

  Column(
    modifier = modifier
      .fillMaxWidth()
      .shadow(4.dp, cardShape)
      .clip(cardShape)
      .background(Color(0xEE0D0D12))
      .border(1.5.dp, Color.White.copy(alpha = 0.85f), cardShape)
      .padding(12.dp)
      .testTag("p5_palace_countdown_card"),
    verticalArrangement = Arrangement.spacedBy(8.dp)
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Text(
        text = "UPCOMING SCHEDULE",
        style = TextStyle(
          fontFamily = LibreFranklinFontFamily,
          fontWeight = FontWeight.Black,
          fontStyle = FontStyle.Italic,
          fontSize = 14.sp,
          letterSpacing = 0.6.sp,
          color = Color.White
        )
      )
      Text(
        text = if (calendarSnapshot.hasCalendarPermission) "DEVICE SYNCED" else "MILESTONES",
        style = TextStyle(
          fontFamily = ArsenalFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 11.sp,
          color = P5Accent
        )
      )
    }

    if (upcoming.isNotEmpty()) {
      Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        upcoming.forEach { ev ->
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(3.dp))
              .background(Color(0xFF171720))
              .padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
              Text(
                text = ev.title,
                style = TextStyle(
                  fontFamily = ArsenalFontFamily,
                  fontWeight = FontWeight.Bold,
                  fontSize = 13.5.sp,
                  color = Color.White
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
              Text(
                text = ev.subtitle,
                style = TextStyle(
                  fontFamily = ArsenalFontFamily,
                  fontSize = 11.sp,
                  color = Color(0xFFC0B6BA)
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
            }
            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(3.dp))
                .background(if (ev.daysUntil == 0) Color(0xFFFFD600) else P5Accent)
                .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
              Text(
                text = if (ev.daysUntil == 0) "TODAY" else "${ev.daysUntil}d",
                style = TextStyle(
                  fontFamily = LibreFranklinFontFamily,
                  fontWeight = FontWeight.Black,
                  fontStyle = FontStyle.Italic,
                  fontSize = 12.sp,
                  color = if (ev.daysUntil == 0) Color.Black else Color.White
                )
              )
            }
          }
        }
      }
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      if (!calendarSnapshot.hasCalendarPermission) {
        Row(
          modifier = Modifier
            .weight(1f)
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(3.dp))
            .background(Color.White)
            .border(1.5.dp, Color.Black, RoundedCornerShape(3.dp))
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
            text = "SYNC CALENDAR",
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
          .clip(RoundedCornerShape(3.dp))
          .background(Color(0xFF1A1A22))
          .border(1.5.dp, Color.White, RoundedCornerShape(3.dp))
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
          text = "CALENDAR & TARGETS",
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
  val cardShape = RoundedCornerShape(4.dp)

  Column(
    modifier = modifier
      .fillMaxWidth()
      .shadow(4.dp, cardShape)
      .clip(cardShape)
      .background(Color.White)
      .border(2.dp, Color.Black, cardShape)
      .padding(12.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp)
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
      ) {
        Box(
          modifier = Modifier
            .width(5.dp)
            .height(22.dp)
            .background(P5Accent)
        )
        Text(
          text = "COOPERATION",
          style = TextStyle(
            fontFamily = LibreFranklinFontFamily,
            fontWeight = FontWeight.Black,
            fontStyle = FontStyle.Italic,
            fontSize = 16.sp,
            letterSpacing = 0.6.sp,
            color = Color.Black
          )
        )
      }

      Row(
        modifier = Modifier
          .heightIn(min = 48.dp)
          .clip(RoundedCornerShape(3.dp))
          .background(P5Accent)
          .border(1.5.dp, Color.Black, RoundedCornerShape(3.dp))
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
            fontSize = 12.sp,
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
        bgColor = Color(0xFF101016),
        accentColor = Color.Black,
        modifier = Modifier.weight(1f)
      )
      P5CommandMetricBlock(
        label = "MAXED",
        value = "$maxedCount",
        valueColor = if (maxedCount > 0) Color(0xFFFFD600) else Color.White,
        bgColor = Color(0xFF101016),
        accentColor = P5Accent,
        modifier = Modifier.weight(1f)
      )
      P5CommandMetricBlock(
        label = "REVERSED",
        value = "$reversedCount",
        valueColor = if (reversedCount > 0) Color(0xFFFF5E66) else Color(0xFFB8B8C0),
        bgColor = Color(0xFF101016),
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
      .clip(RoundedCornerShape(3.dp))
      .background(bgColor)
      .border(1.5.dp, accentColor, RoundedCornerShape(3.dp))
      .padding(horizontal = 6.dp, vertical = 8.dp),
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
  val cardShape = RoundedCornerShape(4.dp)

  Column(
    modifier = modifier
      .fillMaxWidth()
      .shadow(4.dp, cardShape)
      .clip(cardShape)
      .background(Color(0xEE0D0D12))
      .border(1.8.dp, Color.White, cardShape)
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
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
      ) {
        Box(
          modifier = Modifier
            .width(5.dp)
            .height(20.dp)
            .background(P5Accent)
        )
        Text(
          text = "SOCIAL STATS",
          style = TextStyle(
            fontFamily = LibreFranklinFontFamily,
            fontWeight = FontWeight.Black,
            fontStyle = FontStyle.Italic,
            fontSize = 15.sp,
            letterSpacing = 0.6.sp,
            color = Color.White
          )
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
              .clip(RoundedCornerShape(2.dp))
              .background(Color(0xFF1F1F26))
              .border(1.dp, Color.White.copy(alpha = 0.65f), RoundedCornerShape(2.dp))
          ) {
            Box(
              modifier = Modifier
                .fillMaxHeight()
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
