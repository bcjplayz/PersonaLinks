package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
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
import com.example.model.BondSortOption
import com.example.model.PersonaThemeMode
import com.example.model.SocialLink
import com.example.model.SocialStat
import com.example.model.SocialStatsCatalog
import com.example.model.UiState
import com.example.ui.components.P3RListBackdrop
import com.example.ui.components.PersonaSectionHeader
import com.example.ui.components.SocialLinkRowCard
import com.example.ui.theme.AntonFontFamily
import com.example.ui.theme.LocalPersonaPalette
import com.example.ui.theme.P3Accent
import com.example.ui.theme.PlusJakartaFontFamily

@Composable
fun StatusHomeScreen(
  themeMode: PersonaThemeMode,
  statsMap: Map<String, SocialStat>,
  allLinks: List<SocialLink>,
  linksState: UiState<List<SocialLink>>,
  searchQuery: String,
  sortOption: BondSortOption,
  onSearchChange: (String) -> Unit,
  onSortChange: (BondSortOption) -> Unit,
  onQuickAddClick: () -> Unit,
  onOpenStatsClick: () -> Unit,
  onBondClick: (SocialLink) -> Unit,
  modifier: Modifier = Modifier
) {
  val palette = LocalPersonaPalette.current
  var sortMenuExpanded by remember { mutableStateOf(false) }
  var searchOpen by remember { mutableStateOf(searchQuery.isNotBlank()) }
  val isP3 = palette.mode == PersonaThemeMode.P3

  val statDefs = remember(themeMode) { SocialStatsCatalog.definitionsFor(themeMode) }

  P3RListBackdrop(modifier = modifier) {
    Box(
      modifier = Modifier.fillMaxSize(),
      contentAlignment = Alignment.TopCenter
    ) {
      LazyColumn(
        modifier = Modifier
          .fillMaxSize()
          .widthIn(max = 620.dp),
        contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        // P3R "LIST" Top Bar with Sort + Search + Quick Add
        item {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            PersonaSectionHeader(
              title = "List",
              subtitle = if (linksState is UiState.Success) "${linksState.data.size} Active" else "",
              modifier = Modifier.weight(1f)
            )

            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
              // Sort selector pill
              Box {
                Row(
                  modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(if (isP3) Color(0xCC03103D) else palette.cardBackground)
                    .border(1.5.dp, palette.borderColor, RoundedCornerShape(3.dp))
                    .clickable(role = Role.DropdownList) { sortMenuExpanded = true }
                    .minimumInteractiveComponentSize()
                    .padding(horizontal = 10.dp),
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Text(
                    text = sortOption.label.uppercase(),
                    style = TextStyle(
                      fontFamily = AntonFontFamily,
                      fontSize = 13.sp,
                      letterSpacing = 0.4.sp,
                      color = if (isP3) Color.White else palette.textMain
                    )
                  )
                  Icon(
                    imageVector = Icons.Default.ArrowDropDown,
                    contentDescription = "Sort Social Links",
                    tint = palette.accentMain,
                    modifier = Modifier.size(18.dp)
                  )
                }

                DropdownMenu(
                  expanded = sortMenuExpanded,
                  onDismissRequest = { sortMenuExpanded = false }
                ) {
                  BondSortOption.entries.forEach { option ->
                    DropdownMenuItem(
                      text = { Text(option.label) },
                      onClick = {
                        sortMenuExpanded = false
                        onSortChange(option)
                      }
                    )
                  }
                }
              }

              // Toggle Search icon button
              IconButton(
                onClick = {
                  if (searchOpen && searchQuery.isNotBlank()) {
                    onSearchChange("")
                  }
                  searchOpen = !searchOpen
                },
                modifier = Modifier
                  .size(48.dp)
                  .clip(RoundedCornerShape(3.dp))
                  .background(if (isP3) Color(0xCC03103D) else palette.cardBackground)
                  .border(1.5.dp, palette.borderColor, RoundedCornerShape(3.dp))
                  .testTag("home_search_toggle")
              ) {
                Icon(
                  imageVector = if (searchOpen) Icons.Default.Close else Icons.Default.Search,
                  contentDescription = if (searchOpen) "Close search" else "Search Social Links",
                  tint = palette.accentMain
                )
              }
            }
          }
        }

        // Collapsible quick search bar
        item {
          AnimatedVisibility(visible = searchOpen) {
            OutlinedTextField(
              value = searchQuery,
              onValueChange = onSearchChange,
              placeholder = {
                Text(
                  text = "Filter by name, arcana, or club...",
                  color = palette.textMuted,
                  maxLines = 1
                )
              },
              leadingIcon = {
                Icon(
                  imageVector = Icons.Default.Search,
                  contentDescription = null,
                  tint = palette.accentMain
                )
              },
              singleLine = true,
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
                .padding(bottom = 2.dp)
                .testTag("home_search_input")
            )
          }
        }

        // Compact P3R Quick-Add + Social Stats Aptitude Pill Row
        item {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Row(
              modifier = Modifier
                .heightIn(min = 48.dp)
                .graphicsLayer {
                  if (isP3) rotationZ = -0.6f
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
                  fontFamily = AntonFontFamily,
                  fontSize = 15.sp,
                  letterSpacing = 0.6.sp,
                  color = palette.onAccent
                )
              )
            }

            // Compact Social Aptitudes Strip (links straight to Stats radar tab)
            Row(
              modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(if (isP3) Color(0xCC02113B) else palette.cardBackground)
                .border(1.5.dp, palette.borderColor.copy(alpha = 0.7f), RoundedCornerShape(3.dp))
                .clickable(
                  role = Role.Button,
                  onClickLabel = "Open Social Stats chart",
                  onClick = onOpenStatsClick
                )
                .minimumInteractiveComponentSize()
                .padding(horizontal = 10.dp, vertical = 6.dp)
                .testTag("home_stats_pill"),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween
            ) {
              Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                statDefs.take(3).forEach { def ->
                  val rank = (statsMap[def.name]?.rankInt ?: 1).coerceIn(1, def.maxRank)
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                      text = def.name.take(3).uppercase(),
                      style = TextStyle(
                        fontFamily = PlusJakartaFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 10.sp,
                        color = if (isP3) P3Accent else palette.accentMain
                      )
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                      text = if (rank >= def.maxRank) "M" else "$rank",
                      style = TextStyle(
                        fontFamily = AntonFontFamily,
                        fontStyle = FontStyle.Italic,
                        fontSize = 14.sp,
                        color = if (isP3) Color.White else palette.textMain
                      )
                    )
                  }
                }
              }
              Text(
                text = "STATS ›",
                style = TextStyle(
                  fontFamily = AntonFontFamily,
                  fontSize = 12.sp,
                  color = palette.textMuted
                ),
                maxLines = 1
              )
            }
          }
        }

        // Social Links Stack (Image 1 LIST)
        when (linksState) {
          is UiState.Loading -> {
            item {
              Column(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(vertical = 32.dp),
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
            if (allLinks.isEmpty()) {
              item {
                Column(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 18.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(if (isP3) Color(0xD903103D) else palette.cardBackground)
                    .border(1.8.dp, palette.borderColor, RoundedCornerShape(4.dp))
                    .padding(18.dp)
                    .testTag("empty_recent_bonds"),
                  verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                  Text(
                    text = if (searchQuery.isBlank()) "NO SOCIAL LINKS FORMED YET" else "NO MATCHING SOCIAL LINKS",
                    style = TextStyle(
                      fontFamily = AntonFontFamily,
                      fontStyle = FontStyle.Italic,
                      fontSize = 20.sp,
                      color = if (isP3) P3Accent else palette.accentMain
                    )
                  )
                  Text(
                    text = if (searchQuery.isBlank()) {
                      "Tap NEW LINK above to establish your first Arcana bond."
                    } else {
                      "No Social Links match \"$searchQuery\"."
                    },
                    style = MaterialTheme.typography.bodyMedium.copy(
                      color = if (isP3) Color.White else palette.textMain
                    )
                  )
                }
              }
            } else {
              itemsIndexed(allLinks, key = { _, item -> item.id }) { idx, link ->
                SocialLinkRowCard(
                  link = link,
                  onClick = { onBondClick(link) },
                  staggerIndex = idx,
                  modifier = Modifier.widthIn(max = 520.dp)
                )
              }

              // Image 1 P3R bottom-right guide prompt
              item {
                Spacer(modifier = Modifier.height(6.dp))
                Column(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, end = 4.dp),
                  horizontalAlignment = Alignment.End
                ) {
                  Text(
                    text = "Whose S. Link do you want to view?",
                    style = TextStyle(
                      fontFamily = PlusJakartaFontFamily,
                      fontWeight = FontWeight.Bold,
                      fontSize = 14.sp,
                      color = if (isP3) Color.White else palette.textMain,
                      shadow = Shadow(
                        color = Color(0xCC010A24),
                        offset = Offset(2f, 2f),
                        blurRadius = 4f
                      )
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                  )
                  Spacer(modifier = Modifier.height(4.dp))
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                  ) {
                    Box(
                      modifier = Modifier
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(if (isP3) Color(0xAA021032) else palette.cardBackground)
                        .border(1.5.dp, Color(0xFFA2EE00), CircleShape),
                      contentAlignment = Alignment.Center
                    ) {
                      Text(
                        text = "A",
                        style = TextStyle(
                          fontFamily = PlusJakartaFontFamily,
                          fontWeight = FontWeight.ExtraBold,
                          fontSize = 10.sp,
                          color = Color(0xFFA2EE00)
                        )
                      )
                    }
                    Text(
                      text = "Tap any link to view dossier",
                      style = TextStyle(
                        fontFamily = PlusJakartaFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = if (isP3) Color(0xFFE0F6FF) else palette.textMuted
                      )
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
