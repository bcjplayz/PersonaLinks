package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.example.model.PersonaThemeMode
import com.example.model.SocialLink
import com.example.model.SocialStat
import com.example.model.SocialStatsCatalog
import com.example.model.UiState
import com.example.ui.components.P3RListBackdrop
import com.example.ui.components.PersonaSectionHeader
import com.example.ui.components.SocialLinkRowCard
import com.example.ui.theme.AntonFontFamily
import com.example.ui.theme.ArsenalFontFamily
import com.example.ui.theme.CosmeticaFontFamily
import com.example.ui.theme.LibreFranklinFontFamily
import com.example.ui.theme.LocalIsMidnightChannel
import com.example.ui.theme.LocalPersonaPalette
import com.example.ui.theme.P3Accent
import com.example.ui.theme.P4Accent
import com.example.ui.theme.P5Accent
import com.example.ui.theme.PlusJakartaFontFamily
import com.example.ui.theme.SeverDangerRed

@Composable
fun StatusHomeScreen(
  themeMode: PersonaThemeMode,
  statsMap: Map<String, SocialStat>,
  recentLinks: List<SocialLink>,
  linksState: UiState<List<SocialLink>>,
  calendarSnapshot: CalendarReminderSnapshot,
  p4Weather: P4WeatherCondition = P4WeatherCondition.SUNNY,
  onRequestCalendarPermission: () -> Unit,
  onOpenCalendarClick: () -> Unit,
  onQuickAddClick: () -> Unit,
  onOpenStatsClick: () -> Unit,
  onViewAllBondsClick: () -> Unit,
  onBondClick: (SocialLink) -> Unit,
  modifier: Modifier = Modifier
) {
  val palette = LocalPersonaPalette.current
  val isMidnightChannel = LocalIsMidnightChannel.current
  val isP3 = palette.mode == PersonaThemeMode.P3
  val isP4 = palette.mode == PersonaThemeMode.P4
  val isP5 = palette.mode == PersonaThemeMode.P5

  val statDefs = remember(themeMode) { SocialStatsCatalog.definitionsFor(themeMode) }
  val allLinks = (linksState as? UiState.Success)?.data ?: emptyList()
  val activeCount = allLinks.size
  val maxedCount = remember(allLinks) { allLinks.count { it.rankInt >= 10 } }
  val reversedCount = remember(allLinks) { allLinks.count { it.reversed } }

  val cardSurface = when {
    isP3 -> Color(0xD803103D)
    else -> palette.cardBackground
  }
  val subSurface = when {
    isP3 -> Color(0xCC010A29)
    isP4 -> Color(0xFFFFF8DF)
    else -> Color(0xFF17171B)
  }
  val primaryTextColor = when {
    isP3 -> Color.White
    isP4 && isMidnightChannel -> Color(0xFFFFEA38)
    else -> palette.textMain
  }
  val secondaryTextColor = when {
    isP3 -> Color(0xFFD0E7FF)
    isP4 && isMidnightChannel -> Color(0xFFD6C98F)
    else -> palette.textMuted
  }
  val accentHighlight = when {
    isP3 -> P3Accent
    isP4 -> if (isMidnightChannel) Color(0xFFFFE600) else P4Accent
    else -> P5Accent
  }

  P3RListBackdrop(modifier = modifier) {
    Box(
      modifier = Modifier.fillMaxSize(),
      contentAlignment = Alignment.TopCenter
    ) {
      LazyColumn(
        modifier = Modifier
          .fillMaxSize()
          .widthIn(max = 620.dp),
        contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        // Distinct Home Command Header
        item {
          when {
            isP5 -> P5CampCommandHeader(onQuickAddClick = onQuickAddClick)
            isP4 -> P4InabaCommandHeader(onQuickAddClick = onQuickAddClick)
            else -> {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                PersonaSectionHeader(
                  title = "Home",
                  subtitle = "${themeMode.displayName} Overview",
                  modifier = Modifier.weight(1f)
                )

                // Quick "+ NEW LINK" button
                Row(
                  modifier = Modifier
                    .heightIn(min = 48.dp)
                    .graphicsLayer {
                      if (isP3) rotationZ = -0.8f
                    }
                    .clip(RoundedCornerShape(3.dp))
                    .background(palette.accentMain)
                    .border(1.8.dp, if (isP3) Color(0xFF010B28) else palette.borderColor, RoundedCornerShape(3.dp))
                    .clickable(role = Role.Button, onClick = onQuickAddClick)
                    .minimumInteractiveComponentSize()
                    .padding(horizontal = 12.dp, vertical = 8.dp)
                    .testTag("home_quick_add_btn"),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                  Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                    tint = palette.onAccent,
                    modifier = Modifier.size(18.dp)
                  )
                  Text(
                    text = "NEW LINK",
                    style = TextStyle(
                      fontFamily = if (isP3) CosmeticaFontFamily else AntonFontFamily,
                      fontWeight = FontWeight.Bold,
                      fontSize = 15.sp,
                      letterSpacing = 0.6.sp,
                      color = palette.onAccent
                    )
                  )
                }
              }
            }
          }
        }

        if (isP5) {
          item {
            P5PalaceCountdownCard(
              calendarSnapshot = calendarSnapshot,
              onRequestCalendarPermission = onRequestCalendarPermission,
              onOpenCalendarClick = onOpenCalendarClick
            )
          }
        } else if (isP4) {
          item {
            P4InabaForecastCountdownCard(
              weather = p4Weather,
              calendarSnapshot = calendarSnapshot,
              onRequestCalendarPermission = onRequestCalendarPermission,
              onOpenCalendarClick = onOpenCalendarClick
            )
          }
        }

        // Bonds Summary Strip (Active / Maxed / Reversed)
        item {
          when {
            isP5 -> P5CampCooperationCard(
              activeCount = activeCount,
              maxedCount = maxedCount,
              reversedCount = reversedCount,
              onViewAllBondsClick = onViewAllBondsClick
            )
            isP4 -> P4InabaSocialSummaryCard(
              activeCount = activeCount,
              maxedCount = maxedCount,
              reversedCount = reversedCount,
              onViewAllBondsClick = onViewAllBondsClick
            )
            else -> {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(4.dp))
                .background(cardSurface)
                .border(1.8.dp, palette.borderColor, RoundedCornerShape(4.dp))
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
                    tint = accentHighlight,
                    modifier = Modifier.size(18.dp)
                  )
                  Text(
                    text = "SOCIAL LINK SUMMARY",
                    style = TextStyle(
                      fontFamily = if (isP3) CosmeticaFontFamily else AntonFontFamily,
                      fontWeight = FontWeight.Bold,
                      fontSize = 15.5.sp,
                      letterSpacing = 0.8.sp,
                      color = primaryTextColor
                    )
                  )
                }

                Row(
                  modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(3.dp))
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
                      fontFamily = if (isP3) CosmeticaFontFamily else AntonFontFamily,
                      fontWeight = FontWeight.Bold,
                      fontSize = 13.sp,
                      letterSpacing = 0.5.sp,
                      color = accentHighlight
                    )
                  )
                  Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "View all bonds",
                    tint = accentHighlight,
                    modifier = Modifier.size(16.dp)
                  )
                }
              }

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
              ) {
                HomeMetricTile(
                  label = "ACTIVE",
                  value = "$activeCount",
                  valueColor = primaryTextColor,
                  labelColor = secondaryTextColor,
                  bgColor = subSurface,
                  borderColor = palette.borderColor.copy(alpha = 0.55f),
                  modifier = Modifier.weight(1f)
                )
                HomeMetricTile(
                  label = "MAXED",
                  value = "$maxedCount",
                  valueColor = if (maxedCount > 0) accentHighlight else primaryTextColor,
                  labelColor = secondaryTextColor,
                  bgColor = subSurface,
                  borderColor = palette.borderColor.copy(alpha = 0.55f),
                  modifier = Modifier.weight(1f)
                )
                HomeMetricTile(
                  label = "REVERSED",
                  value = "$reversedCount",
                  valueColor = if (reversedCount > 0) SeverDangerRed else secondaryTextColor,
                  labelColor = secondaryTextColor,
                  bgColor = subSurface,
                  borderColor = if (reversedCount > 0) SeverDangerRed.copy(alpha = 0.8f) else palette.borderColor.copy(alpha = 0.55f),
                  modifier = Modifier.weight(1f)
                )
              }
            }
            }
          }
        }

        // Social Stats Snapshot Card (clickable -> Stats tab)
        item {
          when {
            isP5 -> P5CampParametersCard(
              statDefs = statDefs,
              statsMap = statsMap,
              onOpenStatsClick = onOpenStatsClick
            )
            isP4 -> P4InabaQualitiesCard(
              statDefs = statDefs,
              statsMap = statsMap,
              onOpenStatsClick = onOpenStatsClick
            )
            else -> {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(4.dp))
                .background(cardSurface)
                .border(1.8.dp, palette.borderColor, RoundedCornerShape(4.dp))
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
                  Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = null,
                    tint = accentHighlight,
                    modifier = Modifier.size(18.dp)
                  )
                  Text(
                    text = "SOCIAL PARAMETERS",
                    style = TextStyle(
                      fontFamily = if (isP3) CosmeticaFontFamily else AntonFontFamily,
                      fontWeight = FontWeight.Bold,
                      fontSize = 15.5.sp,
                      letterSpacing = 0.8.sp,
                      color = primaryTextColor
                    )
                  )
                }

                Text(
                  text = "TRAIN & TASKS ›",
                  style = TextStyle(
                    fontFamily = if (isP3) CosmeticaFontFamily else AntonFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.5.sp,
                    letterSpacing = 0.5.sp,
                    color = accentHighlight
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
                        fontFamily = if (isP3) CosmeticaFontFamily else PlusJakartaFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.5.sp,
                        color = primaryTextColor
                      ),
                      modifier = Modifier.widthIn(min = 84.dp),
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis
                    )

                    Box(
                      modifier = Modifier
                        .weight(1f)
                        .height(7.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(subSurface)
                        .border(1.dp, palette.borderColor.copy(alpha = 0.35f), RoundedCornerShape(3.dp))
                    ) {
                      Box(
                        modifier = Modifier
                          .fillMaxHeight()
                          .fillMaxWidth(if (isMax) 1f else (progress.coerceAtLeast(0.06f)))
                          .background(if (isMax) accentHighlight else palette.accentMain)
                      )
                    }

                    Text(
                      text = if (isMax) "MAX" else "LV.$rank",
                      style = TextStyle(
                        fontFamily = if (isP3) CosmeticaFontFamily else AntonFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontStyle = FontStyle.Italic,
                        fontSize = 13.5.sp,
                        color = if (isMax) accentHighlight else primaryTextColor
                      ),
                      modifier = Modifier.widthIn(min = 34.dp)
                    )

                    Text(
                      text = rankLabel,
                      style = TextStyle(
                        fontFamily = if (isP3) CosmeticaFontFamily else PlusJakartaFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.5.sp,
                        color = secondaryTextColor
                      ),
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                      modifier = Modifier.widthIn(max = 90.dp)
                    )
                  }
                }
              }
            }
            }
          }
        }

        // Recent Bonds Section Header
        item {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(top = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = "RECENT BONDS",
              style = TextStyle(
                fontFamily = when {
                  isP3 -> CosmeticaFontFamily
                  isP5 -> LibreFranklinFontFamily
                  else -> AntonFontFamily
                },
                fontWeight = if (isP5) FontWeight.Black else FontWeight.Bold,
                fontStyle = FontStyle.Italic,
                fontSize = 18.sp,
                letterSpacing = 0.8.sp,
                color = primaryTextColor
              )
            )
            if (activeCount > 0) {
              Text(
                text = "Showing ${recentLinks.size} of $activeCount",
                style = TextStyle(
                  fontFamily = when {
                    isP3 -> CosmeticaFontFamily
                    isP5 -> ArsenalFontFamily
                    else -> PlusJakartaFontFamily
                  },
                  fontWeight = FontWeight.Bold,
                  fontSize = 12.5.sp,
                  color = secondaryTextColor
                )
              )
            }
          }
        }

        when (linksState) {
          is UiState.Loading -> {
            item {
              Column(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
              ) {
                CircularProgressIndicator(color = palette.accentMain)
              }
            }
          }
          is UiState.Error -> {
            item {
              Text(
                text = linksState.message,
                style = MaterialTheme.typography.bodyMedium.copy(
                  color = MaterialTheme.colorScheme.error,
                  fontWeight = FontWeight.Bold
                ),
                modifier = Modifier.padding(8.dp)
              )
            }
          }
          is UiState.Success -> {
            if (recentLinks.isEmpty()) {
              item {
                Column(
                  modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(4.dp))
                    .background(cardSurface)
                    .border(1.8.dp, palette.borderColor, RoundedCornerShape(4.dp))
                    .padding(18.dp)
                    .testTag("empty_recent_bonds"),
                  verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                  Text(
                    text = "NO SOCIAL LINKS FORMED YET",
                    style = TextStyle(
                      fontFamily = if (isP3) CosmeticaFontFamily else AntonFontFamily,
                      fontWeight = FontWeight.Bold,
                      fontStyle = FontStyle.Italic,
                      fontSize = 20.sp,
                      color = accentHighlight
                    )
                  )
                  Text(
                    text = "Tap NEW LINK above to establish your first Arcana bond.",
                    style = MaterialTheme.typography.bodyMedium.copy(
                      color = primaryTextColor
                    )
                  )
                }
              }
            } else {
              itemsIndexed(recentLinks, key = { idx, item -> item.id.ifBlank { "recent_$idx" } }) { idx, link ->
                SocialLinkRowCard(
                  link = link,
                  onClick = { onBondClick(link) },
                  staggerIndex = idx,
                  modifier = Modifier.widthIn(max = 520.dp)
                )
              }

              if (activeCount > recentLinks.size) {
                item {
                  Row(
                    modifier = Modifier
                      .fillMaxWidth()
                      .heightIn(min = 48.dp)
                      .clip(RoundedCornerShape(4.dp))
                      .background(cardSurface)
                      .border(1.5.dp, accentHighlight.copy(alpha = 0.7f), RoundedCornerShape(4.dp))
                      .clickable(role = Role.Button, onClick = onViewAllBondsClick)
                      .minimumInteractiveComponentSize()
                      .padding(horizontal = 14.dp, vertical = 10.dp)
                      .testTag("home_footer_view_all"),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                  ) {
                    Text(
                      text = "VIEW ALL $activeCount BONDS IN DIRECTORY",
                      style = TextStyle(
                        fontFamily = if (isP3) CosmeticaFontFamily else AntonFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        letterSpacing = 0.6.sp,
                        color = accentHighlight
                      )
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Icon(
                      imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                      contentDescription = null,
                      tint = accentHighlight,
                      modifier = Modifier.size(16.dp)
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
}

@Composable
private fun HomeMetricTile(
  label: String,
  value: String,
  valueColor: Color,
  labelColor: Color,
  bgColor: Color,
  borderColor: Color,
  modifier: Modifier = Modifier
) {
  val isP3 = LocalPersonaPalette.current.mode == PersonaThemeMode.P3
  Column(
    modifier = modifier
      .clip(RoundedCornerShape(3.dp))
      .background(bgColor)
      .border(1.2.dp, borderColor, RoundedCornerShape(3.dp))
      .padding(horizontal = 8.dp, vertical = 8.dp),
    horizontalAlignment = Alignment.CenterHorizontally
  ) {
    Text(
      text = value,
      style = TextStyle(
        fontFamily = if (isP3) CosmeticaFontFamily else AntonFontFamily,
        fontWeight = FontWeight.Bold,
        fontStyle = FontStyle.Italic,
        fontSize = 23.sp,
        lineHeight = 24.sp,
        color = valueColor
      )
    )
    Text(
      text = label,
      style = TextStyle(
        fontFamily = if (isP3) CosmeticaFontFamily else PlusJakartaFontFamily,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 10.5.sp,
        letterSpacing = 0.6.sp,
        color = labelColor
      )
    )
  }
}
