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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.model.BondSortOption
import com.example.model.SocialLink
import com.example.model.UiState
import com.example.ui.components.P3RListBackdrop
import com.example.ui.components.PersonaCtaButton
import com.example.ui.components.PersonaSectionHeader
import com.example.ui.components.SocialLinkRowCard
import com.example.ui.theme.LocalPersonaPalette

@Composable
fun BondsListScreen(
  searchQuery: String,
  sortOption: BondSortOption,
  filteredLinks: List<SocialLink>,
  linksState: UiState<List<SocialLink>>,
  onSearchChange: (String) -> Unit,
  onSortChange: (BondSortOption) -> Unit,
  onEstablishBondClick: () -> Unit,
  onBondClick: (SocialLink) -> Unit,
  modifier: Modifier = Modifier
) {
  val palette = LocalPersonaPalette.current
  var sortMenuExpanded by remember { mutableStateOf(false) }

  P3RListBackdrop(modifier = modifier) {
    Box(
      modifier = Modifier.fillMaxSize(),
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
        val headerTitle = when (palette.mode) {
          com.example.model.PersonaThemeMode.P3 -> "List"
          com.example.model.PersonaThemeMode.P4 -> "S.Link"
          com.example.model.PersonaThemeMode.P5 -> "Confidant"
        }
        PersonaSectionHeader(
          title = headerTitle,
          subtitle = "Companions & Friends"
        )
      }

      item {
        PersonaCtaButton(
          text = "+ Establish Bond",
          onClick = onEstablishBondClick,
          testTag = "confidants_add_btn"
        )
      }

      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            placeholder = {
              Text(
                text = "Search companion or arcana...",
                color = palette.textMuted,
                maxLines = 1
              )
            },
            leadingIcon = {
              Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "Search bonds",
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
              .weight(1f)
              .testTag("confidant_search_input")
          )

          Box {
            Row(
              modifier = Modifier
                .heightIn(min = 54.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(palette.inputBg)
                .border(1.5.dp, palette.borderColor, RoundedCornerShape(4.dp))
                .clickable(role = Role.DropdownList) { sortMenuExpanded = true }
                .minimumInteractiveComponentSize()
                .padding(horizontal = 12.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(
                text = sortOption.label,
                style = MaterialTheme.typography.bodyMedium.copy(
                  color = palette.inputText,
                  fontWeight = FontWeight.Bold
                )
              )
              Spacer(modifier = Modifier.width(2.dp))
              Icon(
                imageVector = Icons.Default.ArrowDropDown,
                contentDescription = "Sort bonds",
                tint = palette.accentMain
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
        }
      }

      when (linksState) {
        is UiState.Loading -> {
          item {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 28.dp),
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
              modifier = Modifier.padding(12.dp)
            )
          }
        }
        is UiState.Success -> {
          if (filteredLinks.isEmpty()) {
            item {
              Text(
                text = "No bonds formed yet. Establish one above!",
                style = MaterialTheme.typography.bodyMedium.copy(
                  color = palette.textMuted,
                  fontWeight = FontWeight.Bold
                ),
                textAlign = TextAlign.Center,
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(vertical = 28.dp)
                  .testTag("empty_bonds_list")
              )
            }
          } else {
            itemsIndexed(filteredLinks, key = { idx, item -> item.id.ifBlank { "bond_$idx" } }) { idx, link ->
              SocialLinkRowCard(
                link = link,
                onClick = { onBondClick(link) },
                staggerIndex = idx
              )
            }
          }
        }
      }
    }
    }
  }
}
