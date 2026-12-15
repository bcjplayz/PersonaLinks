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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Star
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
import androidx.compose.ui.graphics.Brush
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
import com.example.model.P4WeatherCondition
import com.example.model.SocialStat
import com.example.model.StatDefinition
import com.example.ui.components.P4WeatherGlyph
import com.example.ui.theme.AntonFontFamily
import com.example.ui.theme.LocalIsMidnightChannel
import com.example.ui.theme.P4Accent
import com.example.ui.theme.P4Ink
import com.example.ui.theme.P4RainbowColors
import com.example.ui.theme.PlusJakartaFontFamily
import com.example.ui.theme.SeverDangerRed

@Composable
fun P4InabaCommandHeader(
  onQuickAddClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val isMidnightChannel = LocalIsMidnightChannel.current
  val enterAnim = remember { Animatable(0f) }
  LaunchedEffect(Unit) {
    enterAnim.animateTo(1f, tween(260, easing = FastOutSlowInEasing))
  }

  val cardBg = if (isMidnightChannel) Color(0xFF1E1B14) else Color(0xFFFFFBF0)
  val borderColor = if (isMidnightChannel) Color(0xFFFFE600) else P4Ink
  val titleColor = if (isMidnightChannel) Color(0xFFFFEA38) else P4Ink
  val subtitleColor = if (isMidnightChannel) Color(0xFFD6C98F) else Color(0xFF7A3800)
  val cardShape = RoundedCornerShape(6.dp)

  Row(
    modifier = modifier
      .fillMaxWidth()
      .graphicsLayer {
        alpha = enterAnim.value
        translationY = (1f - enterAnim.value) * -8f
      },
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically
  ) {
    Row(
      modifier = Modifier
        .weight(1f)
        .padding(end = 10.dp)
        .clip(cardShape)
        .background(cardBg)
        .border(2.dp, borderColor, cardShape)
        .padding(end = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      Column(
        modifier = Modifier
          .width(7.dp)
          .height(50.dp)
      ) {
        P4RainbowColors.forEach { stripColor ->
          Box(
            modifier = Modifier
              .weight(1f)
              .fillMaxWidth()
              .background(stripColor)
          )
        }
      }
      Column(modifier = Modifier.padding(vertical = 6.dp)) {
        Text(
          text = "INABA DAILY HUB",
          style = TextStyle(
            fontFamily = AntonFontFamily,
            fontStyle = FontStyle.Italic,
            fontSize = 19.sp,
            letterSpacing = 0.6.sp,
            color = titleColor
          ),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
        Text(
          text = if (isMidnightChannel) "MIDNIGHT CHANNEL · ON AIR" else "PERSONA 4 GOLDEN · S.LINK",
          style = TextStyle(
            fontFamily = PlusJakartaFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 10.sp,
            letterSpacing = 0.6.sp,
            color = subtitleColor
          ),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
      }
    }

    Box(modifier = Modifier.padding(bottom = 2.dp, end = 2.dp)) {
      Box(
        modifier = Modifier
          .matchParentSize()
          .offset(x = 3.dp, y = 3.dp)
          .clip(cardShape)
          .background(if (isMidnightChannel) Color(0xFFFFEA38) else P4Ink)
      )
      Row(
        modifier = Modifier
          .heightIn(min = 48.dp)
          .clip(cardShape)
          .background(Color(0xFFFF8800))
          .border(2.dp, borderColor, cardShape)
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
            fontFamily = AntonFontFamily,
            fontStyle = FontStyle.Italic,
            fontSize = 15.sp,
            letterSpacing = 0.5.sp,
            color = Color.White
          )
        )
      }
    }
  }
}

@Composable
fun P4InabaForecastCountdownCard(
  weather: P4WeatherCondition,
  calendarSnapshot: CalendarReminderSnapshot,
  onRequestCalendarPermission: () -> Unit,
  onOpenCalendarClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val isMidnightChannel = LocalIsMidnightChannel.current
  val upcoming = remember(calendarSnapshot.allReminders) {
    calendarSnapshot.allReminders.take(2)
  }

  val cardBg = if (isMidnightChannel) Color(0xFF1C1A13) else Color(0xFFFFFBF0)
  val innerBg = if (isMidnightChannel) Color(0xFF282418) else Color(0xFFFFF3C4)
  val borderColor = if (isMidnightChannel) Color(0xFFFFE600) else P4Ink
  val mainText = if (isMidnightChannel) Color(0xFFFFF4C2) else P4Ink
  val mutedText = if (isMidnightChannel) Color(0xFFD1C48F) else Color(0xFF6B5A3E)
  val shape = RoundedCornerShape(8.dp)

  Column(
    modifier = modifier
      .fillMaxWidth()
      .clip(shape)
      .background(cardBg)
      .border(2.dp, borderColor, shape)
      .testTag("p4_forecast_countdown_card")
  ) {
    // Crisp mini rainbow broadcast trim
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .height(4.dp)
    ) {
      P4RainbowColors.forEach { col ->
        Box(
          modifier = Modifier
            .weight(1f)
            .fillMaxHeight()
            .background(col)
        )
      }
    }

    Column(
      modifier = Modifier.padding(12.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          P4WeatherGlyph(
            weather = weather,
            modifier = Modifier.size(24.dp)
          )
          Column {
            Text(
              text = "TV FORECAST & SCHEDULE",
              style = TextStyle(
                fontFamily = AntonFontFamily,
                fontSize = 14.5.sp,
                letterSpacing = 0.6.sp,
                color = mainText
              )
            )
            Text(
              text = weather.forecastHeadline,
              style = TextStyle(
                fontFamily = PlusJakartaFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 10.sp,
                letterSpacing = 0.5.sp,
                color = if (isMidnightChannel) Color(0xFFFFE600) else Color(0xFFC25E00)
              )
            )
          }
        }

        Row(
          modifier = Modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(4.dp))
            .clickable(role = Role.Button, onClick = onOpenCalendarClick)
            .minimumInteractiveComponentSize()
            .padding(horizontal = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
          Icon(
            imageVector = Icons.Default.CalendarMonth,
            contentDescription = "Open Calendar",
            tint = if (isMidnightChannel) Color(0xFFFFE600) else Color(0xFFC25E00),
            modifier = Modifier.size(16.dp)
          )
          Text(
            text = "CALENDAR",
            style = TextStyle(
              fontFamily = AntonFontFamily,
              fontSize = 12.5.sp,
              letterSpacing = 0.5.sp,
              color = if (isMidnightChannel) Color(0xFFFFE600) else Color(0xFFC25E00)
            )
          )
        }
      }

      if (upcoming.isNotEmpty()) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          upcoming.forEach { ev ->
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(5.dp))
                .background(innerBg)
                .border(1.dp, borderColor.copy(alpha = 0.35f), RoundedCornerShape(5.dp))
                .clickable(role = Role.Button, onClick = onOpenCalendarClick)
                .padding(horizontal = 10.dp, vertical = 7.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                Text(
                  text = ev.title,
                  style = TextStyle(
                    fontFamily = PlusJakartaFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.sp,
                    color = mainText
                  ),
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis
                )
                Text(
                  text = ev.subtitle,
                  style = TextStyle(
                    fontFamily = PlusJakartaFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 11.sp,
                    color = mutedText
                  ),
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis
                )
              }
              Box(
                modifier = Modifier
                  .clip(RoundedCornerShape(4.dp))
                  .background(if (ev.daysUntil == 0) Color(0xFFFFE600) else Color(0xFFFF8800))
                  .border(1.2.dp, P4Ink, RoundedCornerShape(4.dp))
                  .padding(horizontal = 8.dp, vertical = 3.dp)
              ) {
                Text(
                  text = if (ev.daysUntil == 0) "TODAY" else "${ev.daysUntil}d",
                  style = TextStyle(
                    fontFamily = AntonFontFamily,
                    fontStyle = FontStyle.Italic,
                    fontSize = 12.sp,
                    color = if (ev.daysUntil == 0) P4Ink else Color.White
                  )
                )
              }
            }
          }
        }
      } else if (!calendarSnapshot.hasCalendarPermission) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(5.dp))
            .background(innerBg)
            .border(1.dp, borderColor.copy(alpha = 0.35f), RoundedCornerShape(5.dp))
            .clickable(role = Role.Button, onClick = onRequestCalendarPermission)
            .minimumInteractiveComponentSize()
            .padding(horizontal = 10.dp, vertical = 8.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = "Sync device calendar to show upcoming dates here.",
            style = TextStyle(
              fontFamily = PlusJakartaFontFamily,
              fontWeight = FontWeight.SemiBold,
              fontSize = 12.sp,
              color = mainText
            ),
            modifier = Modifier.weight(1f).padding(end = 8.dp)
          )
          Icon(
            imageVector = Icons.Default.Sync,
            contentDescription = "Sync calendar",
            tint = if (isMidnightChannel) Color(0xFFFFE600) else Color(0xFFC25E00),
            modifier = Modifier.size(18.dp)
          )
        }
      }
    }
  }
}

@Composable
fun P4InabaSocialSummaryCard(
  activeCount: Int,
  maxedCount: Int,
  reversedCount: Int,
  onViewAllBondsClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val isMidnightChannel = LocalIsMidnightChannel.current
  val cardBg = if (isMidnightChannel) Color(0xFF1C1A13) else Color(0xFFFFFBF0)
  val tileBg = if (isMidnightChannel) Color(0xFF282418) else Color(0xFFFFF3C4)
  val borderColor = if (isMidnightChannel) Color(0xFFFFE600) else P4Ink
  val primaryText = if (isMidnightChannel) Color(0xFFFFF4C2) else P4Ink
  val mutedText = if (isMidnightChannel) Color(0xFFD1C48F) else Color(0xFF6B5A3E)
  val accentColor = if (isMidnightChannel) Color(0xFFFFE600) else Color(0xFFD96500)
  val shape = RoundedCornerShape(8.dp)

  Box(modifier = modifier.fillMaxWidth().padding(bottom = 3.dp, end = 3.dp)) {
    Box(
      modifier = Modifier
        .matchParentSize()
        .offset(x = 3.dp, y = 3.dp)
        .clip(shape)
        .background(if (isMidnightChannel) Color(0xFFFF8800) else P4Ink)
    )
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .clip(shape)
        .background(cardBg)
        .border(2.dp, borderColor, shape)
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
          Icon(
            imageVector = Icons.Default.Group,
            contentDescription = null,
            tint = accentColor,
            modifier = Modifier.size(18.dp)
          )
          Text(
            text = "SOCIAL LINK STATUS",
            style = TextStyle(
              fontFamily = AntonFontFamily,
              fontSize = 15.5.sp,
              letterSpacing = 0.7.sp,
              color = primaryText
            )
          )
        }

        Row(
          modifier = Modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(4.dp))
            .clickable(role = Role.Button, onClick = onViewAllBondsClick)
            .minimumInteractiveComponentSize()
            .padding(horizontal = 8.dp)
            .testTag("home_view_all_bonds_btn"),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
          Text(
            text = "ALL BONDS",
            style = TextStyle(
              fontFamily = AntonFontFamily,
              fontSize = 13.sp,
              letterSpacing = 0.5.sp,
              color = accentColor
            )
          )
          Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
            contentDescription = "View all bonds",
            tint = accentColor,
            modifier = Modifier.size(16.dp)
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        P4MetricTile(
          label = "ACTIVE",
          value = "$activeCount",
          valueColor = primaryText,
          labelColor = mutedText,
          bgColor = tileBg,
          borderColor = borderColor.copy(alpha = 0.45f),
          modifier = Modifier.weight(1f)
        )
        P4MetricTile(
          label = "MAXED",
          value = "$maxedCount",
          valueColor = if (maxedCount > 0) accentColor else primaryText,
          labelColor = mutedText,
          bgColor = tileBg,
          borderColor = borderColor.copy(alpha = 0.45f),
          modifier = Modifier.weight(1f)
        )
        P4MetricTile(
          label = "REVERSED",
          value = "$reversedCount",
          valueColor = if (reversedCount > 0) SeverDangerRed else mutedText,
          labelColor = mutedText,
          bgColor = tileBg,
          borderColor = if (reversedCount > 0) SeverDangerRed else borderColor.copy(alpha = 0.45f),
          modifier = Modifier.weight(1f)
        )
      }
    }
  }
}

@Composable
fun P4InabaQualitiesCard(
  statDefs: List<StatDefinition>,
  statsMap: Map<String, SocialStat>,
  onOpenStatsClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val isMidnightChannel = LocalIsMidnightChannel.current
  val cardBg = if (isMidnightChannel) Color(0xFF1C1A13) else Color(0xFFFFFBF0)
  val trackBg = if (isMidnightChannel) Color(0xFF2B271B) else Color(0xFFFFEFB3)
  val borderColor = if (isMidnightChannel) Color(0xFFFFE600) else P4Ink
  val primaryText = if (isMidnightChannel) Color(0xFFFFF4C2) else P4Ink
  val mutedText = if (isMidnightChannel) Color(0xFFD1C48F) else Color(0xFF6B5A3E)
  val accentColor = if (isMidnightChannel) Color(0xFFFFE600) else Color(0xFFD96500)
  val shape = RoundedCornerShape(8.dp)

  Box(modifier = modifier.fillMaxWidth().padding(bottom = 3.dp, end = 3.dp)) {
    Box(
      modifier = Modifier
        .matchParentSize()
        .offset(x = 3.dp, y = 3.dp)
        .clip(shape)
        .background(if (isMidnightChannel) Color(0xFFFF8800) else P4Ink)
    )
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .clip(shape)
        .background(cardBg)
        .border(2.dp, borderColor, shape)
        .clickable(
          role = Role.Button,
          onClickLabel = "Open Social Qualities screen",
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
          Icon(
            imageVector = Icons.Default.Star,
            contentDescription = null,
            tint = accentColor,
            modifier = Modifier.size(18.dp)
          )
          Text(
            text = "SOCIAL QUALITIES",
            style = TextStyle(
              fontFamily = AntonFontFamily,
              fontSize = 15.5.sp,
              letterSpacing = 0.7.sp,
              color = primaryText
            )
          )
        }

        Text(
          text = "TRAIN & TASKS ›",
          style = TextStyle(
            fontFamily = AntonFontFamily,
            fontSize = 12.5.sp,
            letterSpacing = 0.5.sp,
            color = accentColor
          )
        )
      }

      Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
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
                fontFamily = PlusJakartaFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 11.sp,
                color = primaryText
              ),
              modifier = Modifier.widthIn(min = 96.dp),
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )

            Box(
              modifier = Modifier
                .weight(1f)
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(trackBg)
                .border(1.dp, borderColor.copy(alpha = 0.45f), RoundedCornerShape(4.dp))
            ) {
              Box(
                modifier = Modifier
                  .fillMaxHeight()
                  .fillMaxWidth(if (isMax) 1f else progress.coerceAtLeast(0.06f))
                  .background(
                    Brush.horizontalGradient(
                      colors = if (isMax) listOf(Color(0xFFFF8800), Color(0xFFFFE600))
                      else listOf(P4Accent, Color(0xFFFF7A00))
                    )
                  )
              )
            }

            Text(
              text = if (isMax) "MAX" else "LV.$rank",
              style = TextStyle(
                fontFamily = AntonFontFamily,
                fontStyle = FontStyle.Italic,
                fontSize = 13.5.sp,
                color = if (isMax) accentColor else primaryText
              ),
              modifier = Modifier.widthIn(min = 34.dp)
            )

            Text(
              text = rankLabel,
              style = TextStyle(
                fontFamily = PlusJakartaFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                color = mutedText
              ),
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.widthIn(max = 86.dp)
            )
          }
        }
      }
    }
  }
}

@Composable
private fun P4MetricTile(
  label: String,
  value: String,
  valueColor: Color,
  labelColor: Color,
  bgColor: Color,
  borderColor: Color,
  modifier: Modifier = Modifier
) {
  Column(
    modifier = modifier
      .clip(RoundedCornerShape(5.dp))
      .background(bgColor)
      .border(1.4.dp, borderColor, RoundedCornerShape(5.dp))
      .padding(horizontal = 8.dp, vertical = 8.dp),
    horizontalAlignment = Alignment.CenterHorizontally
  ) {
    Text(
      text = value,
      style = TextStyle(
        fontFamily = AntonFontFamily,
        fontStyle = FontStyle.Italic,
        fontSize = 23.sp,
        lineHeight = 24.sp,
        color = valueColor
      )
    )
    Text(
      text = label,
      style = TextStyle(
        fontFamily = PlusJakartaFontFamily,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 10.sp,
        letterSpacing = 0.6.sp,
        color = labelColor
      )
    )
  }
}
