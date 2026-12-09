package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.PersonaThemeMode
import com.example.model.SocialLink
import com.example.model.SocialStat
import com.example.model.UiState
import com.example.ui.components.PersonaCtaButton
import com.example.ui.components.PersonaSectionHeader
import com.example.ui.components.SocialLinkRowCard
import com.example.ui.components.SocialStatsChartCard
import com.example.ui.theme.LocalPersonaPalette

@Composable
fun StatusHomeScreen(
  themeMode: PersonaThemeMode,
  statsMap: Map<String, SocialStat>,
  recentLinks: List<SocialLink>,
  linksState: UiState<List<SocialLink>>,
  onQuickAddClick: () -> Unit,
  onBondClick: (SocialLink) -> Unit,
  modifier: Modifier = Modifier
) {
  val palette = LocalPersonaPalette.current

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
          title = "Status",
          subtitle = "Parameters & Alignment"
        )
      }

      item {
        PersonaCtaButton(
          text = "+ Form Social Link",
          onClick = onQuickAddClick,
          testTag = "home_quick_add_btn"
        )
      }

      item {
        SocialStatsChartCard(
          themeMode = themeMode,
          statsMap = statsMap
        )
      }

      item {
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = "Recent Bonds",
          style = MaterialTheme.typography.titleLarge.copy(
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = palette.textMain
          )
        )
      }

      when (linksState) {
        is UiState.Loading -> {
          item {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 20.dp),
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
              Text(
                text = "No active bonds formed yet. Tap \"+ Form Social Link\" above to awaken a new bond.",
                style = MaterialTheme.typography.bodyMedium.copy(
                  color = palette.textMuted,
                  fontWeight = FontWeight.Bold
                ),
                modifier = Modifier
                  .padding(vertical = 8.dp)
                  .testTag("empty_recent_bonds")
              )
            }
          } else {
            items(recentLinks, key = { it.id }) { link ->
              SocialLinkRowCard(
                link = link,
                onClick = { onBondClick(link) }
              )
            }
          }
        }
      }
    }
  }
}
