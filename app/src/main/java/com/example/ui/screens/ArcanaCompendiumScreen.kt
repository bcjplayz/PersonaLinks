package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.ArcanaCompendiumCatalog
import com.example.model.ArcanaCompendiumEntry
import com.example.model.PersonaThemeMode
import com.example.model.SocialLink
import com.example.model.UiState
import com.example.ui.components.ArcanaCardCanvas
import com.example.ui.components.P3RListBackdrop
import com.example.ui.components.PersonaCtaButton
import com.example.ui.components.PersonaSectionHeader
import com.example.ui.theme.AntonFontFamily
import com.example.ui.theme.ArsenalFontFamily
import com.example.ui.theme.CosmeticaFontFamily
import com.example.ui.theme.LibreFranklinFontFamily
import com.example.ui.theme.LocalPersonaPalette
import com.example.ui.theme.P3Accent
import com.example.ui.theme.P4Accent
import com.example.ui.theme.P4Ink
import com.example.ui.theme.P5Accent
import com.example.ui.theme.PlayfairFontFamily
import com.example.ui.theme.PlusJakartaFontFamily
import kotlinx.coroutines.delay

private enum class CompendiumFilter(val label: String) {
  ALL("All (22)"),
  CLAIMED("Bonded"),
  AVAILABLE("Unbonded")
}

@Composable
fun ArcanaCompendiumScreen(
  linksState: UiState<List<SocialLink>>,
  allowDuplicateArcana: Boolean,
  onEstablishBondForArcana: (String) -> Unit,
  onOpenExistingBond: (SocialLink) -> Unit,
  modifier: Modifier = Modifier
) {
  val palette = LocalPersonaPalette.current
  val isP3 = palette.mode == PersonaThemeMode.P3
  val isP4 = palette.mode == PersonaThemeMode.P4
  val isP5 = palette.mode == PersonaThemeMode.P5

  var searchQuery by remember { mutableStateOf("") }
  var selectedFilter by remember { mutableStateOf(CompendiumFilter.ALL) }
  var selectedEntry by remember { mutableStateOf<ArcanaCompendiumEntry?>(null) }

  val allLinks = (linksState as? UiState.Success)?.data ?: emptyList()
  val linksByArcana = remember(allLinks) {
    allLinks.groupBy { it.arcana.trim().lowercase() }
  }
  val claimedMajorCount = remember(linksByArcana) {
    ArcanaCompendiumCatalog.entries.count { entry ->
      !linksByArcana[entry.arcanaKey.lowercase()].isNullOrEmpty()
    }
  }

  val filteredEntries = remember(searchQuery, selectedFilter, linksByArcana) {
    val q = searchQuery.trim().lowercase()
    ArcanaCompendiumCatalog.entries.filter { entry ->
      val matchedLinks = linksByArcana[entry.arcanaKey.lowercase()].orEmpty()
      val matchesFilter = when (selectedFilter) {
        CompendiumFilter.ALL -> true
        CompendiumFilter.CLAIMED -> matchedLinks.isNotEmpty()
        CompendiumFilter.AVAILABLE -> matchedLinks.isEmpty()
      }
      val matchesQuery = q.isEmpty() ||
        entry.displayTitle.lowercase().contains(q) ||
        entry.arcanaKey.lowercase().contains(q) ||
        entry.roman.lowercase().contains(q) ||
        entry.themes.any { it.lowercase().contains(q) } ||
        entry.description.lowercase().contains(q)
      matchesFilter && matchesQuery
    }
  }

  val cardSurface = when {
    isP3 -> Color(0xDC03103D)
    isP4 -> Color(0xFFFFFCEB)
    else -> Color(0xFF16151B)
  }
  val primaryTextColor = if (isP3) Color.White else palette.textMain
  val secondaryTextColor = if (isP3) Color(0xFFD0E7FF) else palette.textMuted
  val accentHighlight = when {
    isP3 -> P3Accent
    isP4 -> Color(0xFFD96B00)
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
          .widthIn(max = 640.dp),
        contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 14.dp, bottom = 26.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        item {
          PersonaSectionHeader(
            title = "Arcana",
            subtitle = "Compendium & Guide"
          )
        }

        // Intro Guide Banner
        item {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(4.dp))
              .background(cardSurface)
              .border(2.dp, palette.borderColor, RoundedCornerShape(4.dp))
              .padding(14.dp)
              .testTag("compendium_intro_card"),
            verticalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f)
              ) {
                Icon(
                  imageVector = Icons.Default.AutoAwesome,
                  contentDescription = null,
                  tint = accentHighlight,
                  modifier = Modifier.size(18.dp)
                )
                Text(
                  text = ArcanaCompendiumCatalog.GUIDE_TITLE,
                  style = TextStyle(
                    fontFamily = when {
                      isP3 -> CosmeticaFontFamily
                      isP4 -> PlayfairFontFamily
                      else -> LibreFranklinFontFamily
                    },
                    fontWeight = if (isP5) FontWeight.Black else FontWeight.Bold,
                    fontSize = if (isP4) 17.sp else 18.sp,
                    letterSpacing = if (isP4) 0.sp else 0.5.sp,
                    color = primaryTextColor
                  )
                )
              }
            }

            Text(
              text = ArcanaCompendiumCatalog.GUIDE_INTRO,
              style = MaterialTheme.typography.bodyMedium.copy(
                color = secondaryTextColor,
                lineHeight = 20.sp
              )
            )

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Box(
                modifier = Modifier
                  .clip(RoundedCornerShape(3.dp))
                  .background(
                    when {
                      isP4 -> Color(0xFFF08800)
                      isP5 -> P5Accent
                      else -> P3Accent
                    }
                  )
                  .padding(horizontal = 8.dp, vertical = 4.dp)
              ) {
                Text(
                  text = "$claimedMajorCount / 22 ARCANA BONDED",
                  style = TextStyle(
                    fontFamily = when {
                      isP3 -> CosmeticaFontFamily
                      isP5 -> LibreFranklinFontFamily
                      else -> AntonFontFamily
                    },
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.5.sp,
                    letterSpacing = 0.6.sp,
                    color = if (isP3) Color(0xFF002244) else Color.White
                  )
                )
              }

              Box(
                modifier = Modifier
                  .clip(RoundedCornerShape(3.dp))
                  .background(
                    when {
                      isP4 -> Color(0xFF333333)
                      isP5 -> Color.Black
                      else -> Color(0xFF010A29)
                    }
                  )
                  .border(1.dp, palette.borderColor.copy(alpha = 0.6f), RoundedCornerShape(3.dp))
                  .padding(horizontal = 8.dp, vertical = 4.dp)
              ) {
                Text(
                  text = if (allowDuplicateArcana) "DUPLICATES: ON" else "TRUE PERSONA (1 PER ARCANA)",
                  style = TextStyle(
                    fontFamily = when {
                      isP3 -> CosmeticaFontFamily
                      isP5 -> LibreFranklinFontFamily
                      else -> AntonFontFamily
                    },
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    letterSpacing = 0.5.sp,
                    color = if (allowDuplicateArcana) Color(0xFFFFD600) else Color.White
                  )
                )
              }
            }
          }
        }

        // Search & Filter Bar
        item {
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
              value = searchQuery,
              onValueChange = { searchQuery = it },
              placeholder = {
                Text(
                  text = "Search Arcana, numeral, or theme...",
                  color = palette.textMuted,
                  maxLines = 1
                )
              },
              leadingIcon = {
                Icon(
                  imageVector = Icons.Default.Search,
                  contentDescription = "Search Arcana",
                  tint = palette.accentMain
                )
              },
              trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                  IconButton(onClick = { searchQuery = "" }) {
                    Icon(
                      imageVector = Icons.Default.Close,
                      contentDescription = "Clear search",
                      tint = palette.textMuted
                    )
                  }
                }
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
                .testTag("compendium_search_input")
            )

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              CompendiumFilter.entries.forEach { filter ->
                val selected = filter == selectedFilter
                val pillBg = if (selected) {
                  when {
                    isP4 -> Color(0xFFF08800)
                    isP5 -> P5Accent
                    else -> P3Accent
                  }
                } else {
                  cardSurface
                }
                val pillText = if (selected) {
                  if (isP3) Color(0xFF002244) else Color.White
                } else {
                  primaryTextColor
                }

                Box(
                  modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(pillBg)
                    .border(
                      width = if (selected) 2.dp else 1.5.dp,
                      color = if (selected && isP5) Color.White else palette.borderColor,
                      shape = RoundedCornerShape(4.dp)
                    )
                    .clickable(role = Role.Tab) { selectedFilter = filter }
                    .minimumInteractiveComponentSize()
                    .padding(horizontal = 8.dp, vertical = 8.dp)
                    .testTag("compendium_filter_${filter.name.lowercase()}"),
                  contentAlignment = Alignment.Center
                ) {
                  Text(
                    text = filter.label.uppercase(),
                    style = TextStyle(
                      fontFamily = when {
                        isP3 -> CosmeticaFontFamily
                        isP5 -> LibreFranklinFontFamily
                        else -> AntonFontFamily
                      },
                      fontWeight = FontWeight.Bold,
                      fontSize = 13.sp,
                      letterSpacing = 0.6.sp,
                      color = pillText
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                  )
                }
              }
            }
          }
        }

        if (filteredEntries.isEmpty()) {
          item {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(4.dp))
                .background(cardSurface)
                .border(1.5.dp, palette.borderColor, RoundedCornerShape(4.dp))
                .padding(22.dp)
                .testTag("compendium_empty_state"),
              horizontalAlignment = Alignment.CenterHorizontally
            ) {
              Text(
                text = "NO MATCHING ARCANA",
                style = TextStyle(
                  fontFamily = AntonFontFamily,
                  fontSize = 18.sp,
                  color = accentHighlight
                )
              )
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = "Try a different keyword or switch the filter back to All (22).",
                style = MaterialTheme.typography.bodySmall.copy(color = secondaryTextColor),
                textAlign = TextAlign.Center
              )
            }
          }
        } else {
          itemsIndexed(filteredEntries, key = { _, e -> e.arcanaKey }) { idx, entry ->
            val matchedLinks = linksByArcana[entry.arcanaKey.lowercase()].orEmpty()
            ArcanaCompendiumCard(
              entry = entry,
              matchedLinks = matchedLinks,
              staggerIndex = idx,
              onClick = { selectedEntry = entry }
            )
          }
        }
      }
    }
  }

  selectedEntry?.let { entry ->
    val matchedLinks = linksByArcana[entry.arcanaKey.lowercase()].orEmpty()
    ArcanaCompendiumDetailDialog(
      entry = entry,
      matchedLinks = matchedLinks,
      allowDuplicateArcana = allowDuplicateArcana,
      onDismiss = { selectedEntry = null },
      onEstablishBond = {
        selectedEntry = null
        onEstablishBondForArcana(entry.arcanaKey)
      },
      onOpenExistingBond = { link ->
        selectedEntry = null
        onOpenExistingBond(link)
      }
    )
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ArcanaCompendiumCard(
  entry: ArcanaCompendiumEntry,
  matchedLinks: List<SocialLink>,
  staggerIndex: Int,
  onClick: () -> Unit
) {
  val palette = LocalPersonaPalette.current
  val isP3 = palette.mode == PersonaThemeMode.P3
  val isP4 = palette.mode == PersonaThemeMode.P4
  val isP5 = palette.mode == PersonaThemeMode.P5

  val entranceProgress = remember(entry.arcanaKey) { Animatable(0f) }
  LaunchedEffect(entry.arcanaKey) {
    delay((staggerIndex.coerceAtMost(8)) * 28L)
    entranceProgress.animateTo(
      targetValue = 1f,
      animationSpec = spring(dampingRatio = 0.84f, stiffness = Spring.StiffnessMediumLow)
    )
  }

  val cardBg = when {
    isP3 -> Color(0xEB01174A)
    isP4 -> Color(0xFFFFFDF0)
    else -> Color(0xFF141319)
  }
  val borderColor = when {
    matchedLinks.isNotEmpty() && isP3 -> P3Accent
    matchedLinks.isNotEmpty() && isP4 -> Color(0xFFF08800)
    matchedLinks.isNotEmpty() && isP5 -> Color(0xFFFFE600)
    isP4 -> Color(0xFFD68B00)
    else -> palette.borderColor
  }
  val titleColor = when {
    isP3 -> Color.White
    isP4 -> P4Ink
    else -> Color(0xFFFFE600)
  }
  val bodyColor = when {
    isP3 -> Color(0xFFE0F2FE)
    isP4 -> Color(0xFF3E3122)
    else -> Color(0xFFE6E6EC)
  }
  val themeHighlightColor = when {
    isP3 -> P3Accent
    isP4 -> Color(0xFFB45309)
    else -> Color(0xFFFF4D58)
  }

  val safeTagKey = entry.arcanaKey.lowercase().replace(" ", "_")

  Row(
    modifier = Modifier
      .fillMaxWidth()
      .graphicsLayer {
        val p = entranceProgress.value
        alpha = p
        translationY = (1f - p) * 20f
        if (isP5) rotationZ = if (staggerIndex % 2 == 0) -0.45f else 0.45f
      }
      .shadow(if (isP5) 6.dp else 3.dp, RoundedCornerShape(4.dp))
      .clip(RoundedCornerShape(4.dp))
      .background(cardBg)
      .border(if (matchedLinks.isNotEmpty()) 2.dp else 1.5.dp, borderColor, RoundedCornerShape(4.dp))
      .clickable(role = Role.Button, onClick = onClick)
      .minimumInteractiveComponentSize()
      .padding(12.dp)
      .testTag("compendium_card_$safeTagKey"),
    horizontalArrangement = Arrangement.spacedBy(12.dp),
    verticalAlignment = Alignment.Top
  ) {
    // Authentic Tarot Artwork
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
      ArcanaCardCanvas(
        arcanaName = entry.arcanaKey,
        borderWidth = 2.dp,
        cornerRadius = if (isP5) 2.dp else 4.dp,
        modifier = Modifier
          .size(width = 72.dp, height = 108.dp)
          .graphicsLayer {
            if (isP3) rotationZ = -2.5f
            if (isP5) rotationZ = -2f
          }
          .shadow(4.dp, RoundedCornerShape(if (isP5) 2.dp else 4.dp))
      )

      if (matchedLinks.isNotEmpty()) {
        val topRank = matchedLinks.maxOf { it.rankInt }
        val badgeText = if (matchedLinks.size == 1) {
          if (topRank >= 10) "MAX" else "RK $topRank"
        } else {
          "${matchedLinks.size} BONDS"
        }
        Box(
          modifier = Modifier
            .clip(RoundedCornerShape(3.dp))
            .background(
              when {
                isP4 -> Color(0xFFF08800)
                isP5 -> P5Accent
                else -> P3Accent
              }
            )
            .padding(horizontal = 6.dp, vertical = 2.dp)
        ) {
          Text(
            text = badgeText,
            style = TextStyle(
              fontFamily = when {
                isP3 -> CosmeticaFontFamily
                isP5 -> LibreFranklinFontFamily
                else -> AntonFontFamily
              },
              fontWeight = FontWeight.Bold,
              fontSize = 11.sp,
              color = if (isP3) Color(0xFF002244) else Color.White
            )
          )
        }
      }
    }

    // Compendium Text Content
    Column(
      modifier = Modifier.weight(1f),
      verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
      Text(
        text = entry.displayTitle,
        style = TextStyle(
          fontFamily = when {
            isP3 -> CosmeticaFontFamily
            isP4 -> PlayfairFontFamily
            else -> LibreFranklinFontFamily
          },
          fontWeight = if (isP5) FontWeight.Black else FontWeight.Bold,
          fontStyle = if (isP5) FontStyle.Italic else FontStyle.Normal,
          fontSize = if (isP4) 19.sp else 20.sp,
          letterSpacing = if (isP4) 0.sp else 0.4.sp,
          color = titleColor
        )
      )

      Text(
        text = buildAnnotatedString {
          withStyle(
            SpanStyle(
              fontWeight = FontWeight.ExtraBold,
              color = themeHighlightColor
            )
          ) {
            append("Themes: ")
          }
          withStyle(
            SpanStyle(
              fontWeight = FontWeight.SemiBold,
              fontStyle = FontStyle.Italic,
              color = bodyColor
            )
          ) {
            append(entry.themesText)
          }
        },
        style = MaterialTheme.typography.bodySmall.copy(
          fontSize = 12.5.sp,
          lineHeight = 17.sp
        )
      )

      Text(
        text = entry.description,
        style = MaterialTheme.typography.bodySmall.copy(
          fontSize = 12.5.sp,
          lineHeight = 18.sp,
          color = bodyColor.copy(alpha = 0.92f)
        )
      )

      if (matchedLinks.isNotEmpty()) {
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
          matchedLinks.forEach { link ->
            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(3.dp))
                .background(
                  when {
                    isP4 -> Color(0xFF333333)
                    isP5 -> Color.White.copy(alpha = 0.12f)
                    else -> Color(0xFF03103D)
                  }
                )
                .border(1.dp, borderColor.copy(alpha = 0.6f), RoundedCornerShape(3.dp))
                .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
              Text(
                text = "${link.name} • Rank ${link.rankInt}",
                style = TextStyle(
                  fontFamily = PlusJakartaFontFamily,
                  fontWeight = FontWeight.Bold,
                  fontSize = 10.5.sp,
                  color = if (isP4) Color(0xFFFFE53B) else Color.White
                )
              )
            }
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ArcanaCompendiumDetailDialog(
  entry: ArcanaCompendiumEntry,
  matchedLinks: List<SocialLink>,
  allowDuplicateArcana: Boolean,
  onDismiss: () -> Unit,
  onEstablishBond: () -> Unit,
  onOpenExistingBond: (SocialLink) -> Unit
) {
  val palette = LocalPersonaPalette.current
  val isP3 = palette.mode == PersonaThemeMode.P3
  val isP4 = palette.mode == PersonaThemeMode.P4
  val isP5 = palette.mode == PersonaThemeMode.P5

  var spinTarget by remember(entry.arcanaKey) { mutableFloatStateOf(0f) }
  val animatedSpin by animateFloatAsState(
    targetValue = spinTarget,
    animationSpec = tween(durationMillis = 620, easing = FastOutSlowInEasing),
    label = "compendium_card_spin"
  )

  val canEstablish = allowDuplicateArcana || matchedLinks.isEmpty()

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false)
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth(0.92f)
        .widthIn(max = 460.dp)
        .clip(RoundedCornerShape(6.dp))
        .background(
          when {
            isP3 -> Color(0xFF021647)
            isP4 -> Color(0xFFFFFBE6)
            else -> Color(0xFF141319)
          }
        )
        .border(2.dp, palette.borderColor, RoundedCornerShape(6.dp))
        .padding(16.dp)
        .verticalScroll(rememberScrollState()),
      verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = entry.displayTitle,
          style = TextStyle(
            fontFamily = when {
              isP3 -> CosmeticaFontFamily
              isP4 -> PlayfairFontFamily
              else -> LibreFranklinFontFamily
            },
            fontWeight = if (isP5) FontWeight.Black else FontWeight.Bold,
            fontStyle = if (isP5) FontStyle.Italic else FontStyle.Normal,
            fontSize = 23.sp,
            color = if (isP5) Color(0xFFFFE600) else palette.textMain
          ),
          modifier = Modifier.weight(1f)
        )
        IconButton(onClick = onDismiss) {
          Icon(
            imageVector = Icons.Default.Close,
            contentDescription = "Close Arcana detail",
            tint = palette.textMain
          )
        }
      }

      // Large Tarot Card Showcase (tap to spin!)
      Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
      ) {
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          ArcanaCardCanvas(
            arcanaName = entry.arcanaKey,
            borderWidth = 2.5.dp,
            cornerRadius = if (isP5) 2.dp else 5.dp,
            modifier = Modifier
              .size(width = 136.dp, height = 204.dp)
              .graphicsLayer {
                rotationY = animatedSpin
                cameraDistance = 14f * density
                shadowElevation = 18f
              }
              .clickable(
                role = Role.Button,
                onClickLabel = "Inspect Tarot Card"
              ) { spinTarget += 360f }
          )
          Text(
            text = "Tap card to spin",
            style = MaterialTheme.typography.labelSmall.copy(
              color = palette.textMuted,
              fontSize = 10.5.sp
            )
          )
        }
      }

      // Theme Pills
      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
          text = "THEMES",
          style = TextStyle(
            fontFamily = AntonFontFamily,
            fontSize = 13.sp,
            letterSpacing = 0.8.sp,
            color = palette.accentMain
          )
        )
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          entry.themes.forEach { themeWord ->
            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(3.dp))
                .background(
                  when {
                    isP4 -> Color(0xFFF08800)
                    isP5 -> Color.Black
                    else -> Color(0xFF002B5C)
                  }
                )
                .border(
                  1.dp,
                  if (isP5) Color(0xFFFFE600) else palette.borderColor.copy(alpha = 0.7f),
                  RoundedCornerShape(3.dp)
                )
                .padding(horizontal = 9.dp, vertical = 4.dp)
            ) {
              Text(
                text = themeWord.replaceFirstChar { it.uppercase() },
                style = TextStyle(
                  fontFamily = PlusJakartaFontFamily,
                  fontWeight = FontWeight.Bold,
                  fontSize = 12.sp,
                  color = if (isP5) Color(0xFFFFE600) else Color.White
                )
              )
            }
          }
        }
      }

      // Meaning Description
      Text(
        text = entry.description,
        style = MaterialTheme.typography.bodyMedium.copy(
          color = palette.textMain,
          lineHeight = 21.sp
        )
      )

      if (matchedLinks.isNotEmpty()) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text(
            text = "ACTIVE SOCIAL LINKS",
            style = TextStyle(
              fontFamily = AntonFontFamily,
              fontSize = 13.sp,
              letterSpacing = 0.8.sp,
              color = palette.accentMain
            )
          )
          matchedLinks.forEach { link ->
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(
                  when {
                    isP4 -> Color(0xFF333333)
                    isP5 -> Color.Black
                    else -> Color(0xFF03103D)
                  }
                )
                .border(1.dp, palette.borderColor, RoundedCornerShape(4.dp))
                .clickable(role = Role.Button) { onOpenExistingBond(link) }
                .minimumInteractiveComponentSize()
                .padding(horizontal = 12.dp, vertical = 8.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = link.name,
                  style = TextStyle(
                    fontFamily = PlusJakartaFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Color.White
                  )
                )
                if (link.role.isNotBlank()) {
                  Text(
                    text = link.role,
                    style = MaterialTheme.typography.bodySmall.copy(
                      color = Color.White.copy(alpha = 0.72f),
                      fontSize = 11.5.sp
                    )
                  )
                }
              }
              Text(
                text = if (link.rankInt >= 10) "MAX" else "RANK ${link.rankInt}",
                style = TextStyle(
                  fontFamily = AntonFontFamily,
                  fontStyle = FontStyle.Italic,
                  fontSize = 16.sp,
                  color = if (isP4) Color(0xFFFFE53B) else palette.accentMain
                )
              )
            }
          }
        }
      }

      if (canEstablish) {
        PersonaCtaButton(
          text = "ESTABLISH ${entry.arcanaKey.uppercase()} BOND",
          onClick = onEstablishBond,
          testTag = "btn_compendium_establish_bond"
        )
      } else {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(4.dp))
            .background(palette.pipTrack)
            .border(1.dp, palette.borderColor.copy(alpha = 0.5f), RoundedCornerShape(4.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
          contentAlignment = Alignment.Center
        ) {
          Text(
            text = "ARCANA ALREADY CLAIMED • ENABLE DUPLICATE ARCANA IN SYSTEM TO ADD ANOTHER",
            style = TextStyle(
              fontFamily = AntonFontFamily,
              fontSize = 12.sp,
              letterSpacing = 0.5.sp,
              color = palette.textMuted
            ),
            textAlign = TextAlign.Center
          )
        }
      }
    }
  }
}
