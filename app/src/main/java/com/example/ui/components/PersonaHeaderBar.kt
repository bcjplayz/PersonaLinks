package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.LunarClockHelper
import com.example.model.PersonaThemeMode
import com.example.ui.theme.AntonFontFamily
import com.example.ui.theme.LocalPersonaPalette
import com.example.ui.theme.P4RainbowColors
import kotlinx.coroutines.delay
import java.util.Date

@Composable
fun PersonaHeaderBar(
  onDateTimeClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val palette = LocalPersonaPalette.current
  var now by remember { mutableStateOf(Date()) }

  LaunchedEffect(Unit) {
    while (true) {
      delay(15_000L)
      now = Date()
    }
  }

  val moon = remember(now) { LunarClockHelper.getMoonPhase(now) }
  val (period, dateStr, clockStr) = remember(now) { LunarClockHelper.currentPeriodAndClock(now) }
  val parts = dateStr.split(" ")
  val calStr = parts.getOrElse(0) { "--/--" }
  val dayStr = parts.getOrElse(1) { "---" }

  Column(modifier = modifier.fillMaxWidth()) {
    // Status bar background strip matching header
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .background(palette.headerBrush)
        .statusBarsPadding()
    ) {
      Column(modifier = Modifier.fillMaxWidth()) {
        if (palette.mode == PersonaThemeMode.P4) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .height(8.dp)
          ) {
            P4RainbowColors.forEach { stripColor ->
              Box(
                modifier = Modifier
                  .weight(1f)
                  .height(8.dp)
                  .background(stripColor)
              )
            }
          }
        }

        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 10.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = if (palette.mode == PersonaThemeMode.P5) "CONFIDANT" else "S.Link",
            style = MaterialTheme.typography.headlineMedium.copy(
              fontFamily = AntonFontFamily,
              fontSize = 24.sp,
              color = palette.headerText
            )
          )

          Column(
            horizontalAlignment = Alignment.End,
            modifier = Modifier
              .clip(RoundedCornerShape(4.dp))
              .clickable(
                role = Role.Button,
                onClickLabel = "Trigger time of day transition",
                onClick = onDateTimeClick
              )
              .minimumInteractiveComponentSize()
              .padding(horizontal = 6.dp, vertical = 2.dp)
              .testTag("header_datetime_trigger")
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Text(
                text = moon.emoji,
                fontSize = 15.sp
              )
              Spacer(modifier = Modifier.width(5.dp))
              Text(
                text = calStr,
                style = MaterialTheme.typography.titleMedium.copy(
                  fontFamily = AntonFontFamily,
                  fontSize = 18.sp,
                  color = palette.headerText
                )
              )
              Spacer(modifier = Modifier.width(5.dp))
              Box(
                modifier = Modifier
                  .clip(RoundedCornerShape(2.dp))
                  .background(palette.dayBadgeBg)
                  .padding(horizontal = 6.dp, vertical = 2.dp)
              ) {
                Text(
                  text = dayStr,
                  style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = AntonFontFamily,
                    fontSize = 11.sp,
                    color = palette.dayBadgeText
                  )
                )
              }
            }
            Text(
              text = "${period.title} // $clockStr",
              style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                color = palette.periodText
              )
            )
          }
        }
      }
    }
    HorizontalDivider(thickness = 2.dp, color = palette.borderColor)
  }
}
