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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.PersonaThemeMode
import com.example.model.SocialStat
import com.example.model.SocialStatsCatalog
import com.example.model.StatDefinition
import com.example.ui.components.PersonaSectionHeader
import com.example.ui.components.SocialStatsChartCard
import com.example.ui.theme.AntonFontFamily
import com.example.ui.theme.LocalPersonaPalette

@Composable
fun SocialStatsScreen(
  themeMode: PersonaThemeMode,
  statsMap: Map<String, SocialStat>,
  onTrainStat: (StatDefinition, SocialStat?, Offset) -> Unit,
  modifier: Modifier = Modifier
) {
  val palette = LocalPersonaPalette.current
  val definitions = remember(themeMode) { SocialStatsCatalog.definitionsFor(themeMode) }
  val subtitle = when (themeMode) {
    PersonaThemeMode.P3 -> "Persona 3 Tri-Aptitudes"
    PersonaThemeMode.P4 -> "Social Qualities"
    PersonaThemeMode.P5 -> "Social Parameters"
  }

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter
  ) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 640.dp),
      contentPadding = PaddingValues(horizontal = 12.dp, vertical = 14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      item {
        PersonaSectionHeader(
          title = "Stats",
          subtitle = subtitle
        )
      }

      item {
        SocialStatsChartCard(
          themeMode = themeMode,
          statsMap = statsMap
        )
      }

      items(definitions, key = { "${themeMode.key}_${it.name}" }) { def ->
        val currentStat = statsMap[def.name]
        val rank = (currentStat?.rankInt ?: 1).coerceIn(1, def.maxRank)
        val points = (currentStat?.pointsInt ?: 0).coerceIn(0, def.pointsPerRank)
        val isMax = rank >= def.maxRank
        val stageTitle = def.titles.getOrElse(rank - 1) { "Known" }

        var buttonCenter by remember { mutableStateOf(Offset(400f, 600f)) }

        Column(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(4.dp))
            .background(palette.cardBackground)
            .border(2.dp, palette.borderColor, RoundedCornerShape(4.dp))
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
                  color = palette.textMain
                )
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = "[$stageTitle]",
                style = MaterialTheme.typography.bodySmall.copy(
                  fontWeight = FontWeight.Bold,
                  color = palette.textMuted,
                  fontSize = 13.sp
                )
              )
            }

            Text(
              text = if (isMax) "MAX" else "Lv.$rank",
              style = TextStyle(
                fontFamily = AntonFontFamily,
                fontSize = 24.sp,
                color = palette.accentMain
              )
            )
          }

          Spacer(modifier = Modifier.height(6.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
          ) {
            for (p in 1..def.pointsPerRank) {
              val filled = isMax || (p <= points)
              Box(
                modifier = Modifier
                  .weight(1f)
                  .height(10.dp)
                  .clip(RoundedCornerShape(2.dp))
                  .background(if (filled) palette.accentMain else palette.pipTrack)
              )
            }
          }

          Spacer(modifier = Modifier.height(8.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = if (isMax) "Mastered quality." else "Points: $points/${def.pointsPerRank}",
              style = MaterialTheme.typography.bodySmall.copy(
                color = palette.textMuted,
                fontWeight = FontWeight.Bold
              )
            )

            Box(
              modifier = Modifier
                .onGloballyPositioned { coords ->
                  val pos = coords.positionInRoot()
                  buttonCenter = Offset(
                    pos.x + coords.size.width / 2f,
                    pos.y + coords.size.height / 2f
                  )
                }
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(if (isMax) palette.pipTrack else palette.accentMain)
                .border(1.5.dp, palette.borderColor, RoundedCornerShape(3.dp))
                .clickable(
                  enabled = !isMax,
                  role = Role.Button,
                  onClick = { onTrainStat(def, currentStat, buttonCenter) }
                )
                .minimumInteractiveComponentSize()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .testTag("train_stat_${def.name.lowercase()}"),
              contentAlignment = Alignment.Center
            ) {
              Text(
                text = if (isMax) "COMPLETED" else "+ TRAIN",
                style = TextStyle(
                  fontFamily = AntonFontFamily,
                  fontSize = 14.sp,
                  letterSpacing = 0.6.sp,
                  color = if (isMax) palette.textMuted else palette.onAccent
                )
              )
            }
          }
        }
      }
    }
  }
}
