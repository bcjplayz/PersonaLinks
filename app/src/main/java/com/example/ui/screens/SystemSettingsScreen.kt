package com.example.ui.screens

import android.app.Activity
import android.app.TimePickerDialog
import android.content.Context
import android.content.ContextWrapper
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.DayPeriod
import com.example.model.LunarClockHelper
import com.example.model.P4WeatherCondition
import com.example.model.PersonaThemeMode
import com.example.ui.components.PersonaCtaButton
import com.example.ui.components.PersonaSectionHeader
import com.example.ui.theme.AntonFontFamily
import com.example.ui.theme.ArsenalFontFamily
import com.example.ui.theme.CosmeticaFontFamily
import com.example.ui.theme.LibreFranklinFontFamily
import com.example.ui.theme.LocalPersonaPalette
import com.example.ui.theme.P3Accent
import com.example.ui.theme.P3OnAccent
import com.example.ui.theme.P4Accent
import com.example.ui.theme.P4Ink
import com.example.ui.theme.P5Accent
import com.example.ui.theme.PlusJakartaFontFamily
import com.example.ui.theme.SeverDangerRed
import java.util.Date

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SystemSettingsScreen(
  activeTheme: PersonaThemeMode,
  hasCustomAudio: Boolean,
  sfxEnabled: Boolean,
  bgmEnabled: Boolean,
  backgroundAudioEnabled: Boolean = true,
  romanceRouteEnabled: Boolean,
  allowDuplicateArcana: Boolean,
  afterSchoolStartMinutes: Int,
  developerSettingsEnabled: Boolean,
  simulatedHourOverride: Int,
  forceDayTransitionOnResume: Boolean,
  p4WeatherOverride: P4WeatherCondition = P4WeatherCondition.AUTO,
  crtScanlinesEnabled: Boolean = false,
  currentClockDate: Date,
  activeBondCount: Int,
  userEmail: String?,
  onSelectTheme: (PersonaThemeMode) -> Unit,
  onToggleSfx: (Boolean) -> Unit,
  onToggleBgm: (Boolean) -> Unit,
  onToggleBackgroundAudio: (Boolean) -> Unit = {},
  onToggleRomanceRoute: (Boolean) -> Unit,
  onToggleAllowDuplicateArcana: (Boolean) -> Unit,
  onUpdateAfterSchoolStartMinutes: (Int) -> Unit,
  onToggleDeveloperSettings: (Boolean) -> Unit,
  onSelectSimulatedHour: (Int) -> Unit,
  onToggleForceDayTransition: (Boolean) -> Unit,
  onSelectP4WeatherOverride: (P4WeatherCondition) -> Unit = {},
  onToggleCrtScanlines: (Boolean) -> Unit = {},
  onPreviewDarkHour: () -> Unit,
  onPreviewDayTransition: () -> Unit,
  onPreviewTimeTransition: () -> Unit,
  onPreviewRankUpSplash: () -> Unit,
  onPreviewContractAwakening: () -> Unit,
  onPreviewStatPulse: () -> Unit,
  onDrawVelvetFortune: () -> Unit,
  onTriggerNoteShower: () -> Unit,
  onTriggerMidnightTvBroadcast: () -> Unit = {},
  onResetDevOverrides: () -> Unit = {},
  onResetDailyLocks: () -> Unit,
  onForceCalendarSync: () -> Unit,
  onLoadAudioClick: () -> Unit,
  onPreviewAudioClick: () -> Unit,
  onClearAudioClick: () -> Unit,
  onExportJsonClick: () -> Unit,
  onImportJsonClick: () -> Unit,
  onResetDataClick: () -> Unit,
  onSignOutClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val palette = LocalPersonaPalette.current
  val context = LocalContext.current
  val afterSchoolLabel = remember(afterSchoolStartMinutes) {
    LunarClockHelper.formatMinutesAsClock(afterSchoolStartMinutes)
  }
  val lunchEndLabel = remember(afterSchoolStartMinutes) {
    LunarClockHelper.formatMinutesAsClock(afterSchoolStartMinutes - 1)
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
      verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
      item {
        PersonaSectionHeader(
          title = "System",
          subtitle = "Configuration & Data"
        )
      }

      // 1. Visual Theme Card
      item {
        SystemCardSection(title = "VISUAL THEME") {
          PersonaCtaButton(
            text = if (activeTheme == PersonaThemeMode.P3) "✓ Persona 3 Reload (Cyan Aquatic)" else "Persona 3 Reload (Cyan Aquatic)",
            onClick = { onSelectTheme(PersonaThemeMode.P3) },
            backgroundColor = P3Accent,
            contentColor = P3OnAccent,
            testTag = "theme_btn_p3"
          )
          Spacer(modifier = Modifier.height(8.dp))
          PersonaCtaButton(
            text = if (activeTheme == PersonaThemeMode.P4) "✓ Persona 4 Golden (Inaba Sun)" else "Persona 4 Golden (Inaba Sun)",
            onClick = { onSelectTheme(PersonaThemeMode.P4) },
            backgroundColor = P4Accent,
            contentColor = P4Ink,
            testTag = "theme_btn_p4"
          )
          Spacer(modifier = Modifier.height(8.dp))
          PersonaCtaButton(
            text = if (activeTheme == PersonaThemeMode.P5) "✓ Persona 5 Royal (Phantom Red)" else "Persona 5 Royal (Phantom Red)",
            onClick = { onSelectTheme(PersonaThemeMode.P5) },
            backgroundColor = P5Accent,
            contentColor = Color.White,
            testTag = "theme_btn_p5"
          )
        }
      }

      // 2. Social Link Rules ("The True Persona Experience")
      item {
        SystemCardSection(title = "SOCIAL LINK RULES") {
          Text(
            text = "THE TRUE PERSONA EXPERIENCE",
            style = TextStyle(
              fontFamily = when (activeTheme) {
                PersonaThemeMode.P3 -> CosmeticaFontFamily
                PersonaThemeMode.P5 -> LibreFranklinFontFamily
                PersonaThemeMode.P4 -> AntonFontFamily
              },
              fontWeight = FontWeight.Black,
              fontSize = 13.sp,
              letterSpacing = 0.7.sp,
              color = if (!allowDuplicateArcana) palette.textMain else palette.textMuted
            )
          )
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = if (!allowDuplicateArcana) {
              "Restrictive mode active (default): One Social Link per Arcana. Already-taken Arcana are hidden when making a new Social Link."
            } else {
              "Restrictive mode paused: Duplicate Arcana is ON, so already-taken Arcana stay visible."
            },
            style = MaterialTheme.typography.bodySmall.copy(
              color = palette.textMuted,
              lineHeight = 18.sp
            )
          )
          Spacer(modifier = Modifier.height(8.dp))
          AudioToggleRow(
            title = "Allow Duplicate Arcana",
            subtitle = "Off by default. Turn ON to bypass the restriction and allow multiple Social Links with the same Arcana.",
            checked = allowDuplicateArcana,
            onCheckedChange = onToggleAllowDuplicateArcana
          )
        }
      }

      // 3. Calendar & Time of Day Configuration
      item {
        SystemCardSection(title = "CALENDAR & TIME OF DAY") {
          Text(
            text = "AFTER SCHOOL START TIME",
            style = TextStyle(
              fontFamily = when (activeTheme) {
                PersonaThemeMode.P3 -> CosmeticaFontFamily
                PersonaThemeMode.P5 -> LibreFranklinFontFamily
                PersonaThemeMode.P4 -> AntonFontFamily
              },
              fontWeight = FontWeight.Black,
              fontSize = 13.sp,
              letterSpacing = 0.7.sp,
              color = palette.textMain
            )
          )
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = "Lunch Time runs 12:00 PM – $lunchEndLabel. After School runs $afterSchoolLabel – 4:59 PM.",
            style = MaterialTheme.typography.bodySmall.copy(
              color = palette.textMuted,
              lineHeight = 18.sp
            )
          )
          Spacer(modifier = Modifier.height(10.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            PersonaCtaButton(
              text = "-15 MIN",
              onClick = { onUpdateAfterSchoolStartMinutes((afterSchoolStartMinutes - 15).coerceIn(13 * 60, 16 * 60 + 45)) },
              backgroundColor = palette.cardBackground,
              contentColor = palette.textMain,
              testTag = "btn_after_school_minus",
              modifier = Modifier.weight(1f)
            )
            PersonaCtaButton(
              text = afterSchoolLabel,
              onClick = {
                val initHour = (afterSchoolStartMinutes / 60).coerceIn(13, 16)
                val initMin = (afterSchoolStartMinutes % 60).coerceIn(0, 59)
                val hostActivity = context.findActivity()
                if (hostActivity != null && !hostActivity.isFinishing && !hostActivity.isDestroyed) {
                  try {
                    TimePickerDialog(
                      hostActivity,
                      { _, pickedHour, pickedMin ->
                        val chosenTotal = (pickedHour * 60 + pickedMin).coerceIn(13 * 60, 16 * 60 + 45)
                        onUpdateAfterSchoolStartMinutes(chosenTotal)
                      },
                      initHour,
                      initMin,
                      false
                    ).show()
                  } catch (_: Exception) {
                  }
                }
              },
              testTag = "btn_after_school_picker",
              modifier = Modifier.weight(1.4f)
            )
            PersonaCtaButton(
              text = "+15 MIN",
              onClick = { onUpdateAfterSchoolStartMinutes((afterSchoolStartMinutes + 15).coerceIn(13 * 60, 16 * 60 + 45)) },
              backgroundColor = palette.cardBackground,
              contentColor = palette.textMain,
              testTag = "btn_after_school_plus",
              modifier = Modifier.weight(1f)
            )
          }

          Spacer(modifier = Modifier.height(8.dp))
          val presets = listOf(
            13 * 60 to "1:00 PM",
            14 * 60 to "2:00 PM",
            14 * 60 + 30 to "2:30 PM",
            15 * 60 to "3:00 PM",
            15 * 60 + 30 to "3:30 PM"
          )
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            presets.forEach { (presetMinutes, label) ->
              val selected = afterSchoolStartMinutes == presetMinutes
              Box(
                modifier = Modifier
                  .clip(RoundedCornerShape(4.dp))
                  .background(if (selected) palette.accentMain else palette.inputBg)
                  .border(1.5.dp, if (selected) palette.accentMain else palette.borderColor.copy(alpha = 0.55f), RoundedCornerShape(4.dp))
                  .clickable(role = Role.Button) {
                    onUpdateAfterSchoolStartMinutes(presetMinutes)
                  }
                  .minimumInteractiveComponentSize()
                  .padding(horizontal = 10.dp, vertical = 6.dp)
                  .testTag("after_school_preset_$presetMinutes"),
                contentAlignment = Alignment.Center
              ) {
                Text(
                  text = label,
                  style = TextStyle(
                    fontFamily = PlusJakartaFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 11.5.sp,
                    color = if (selected) palette.onAccent else palette.textMain
                  )
                )
              }
            }
          }

          Spacer(modifier = Modifier.height(10.dp))
          Text(
            text = if (activeTheme == PersonaThemeMode.P3) {
              "Dark Hour (12:00 AM – 12:59 AM) strikes automatically at midnight. Day Transitions play once per day when opening the app after 1:00 AM."
            } else {
              "Midnight Channel runs 12:00 AM – 12:59 AM. Day Transitions play once per day when opening the app after 1:00 AM."
            },
            style = MaterialTheme.typography.bodySmall.copy(
              color = palette.textMuted,
              fontSize = 11.sp,
              lineHeight = 16.sp
            )
          )
        }
      }

      // 2. Contract Audio & SFX Card
      item {
        SystemCardSection(title = "AUDIO, BGM & SFX") {
          AudioToggleRow(
            title = "UI & Rank-Up SFX",
            subtitle = "Zero-latency P3R chimes, star pops & menu ticks",
            checked = sfxEnabled,
            onCheckedChange = onToggleSfx
          )
          Spacer(modifier = Modifier.height(6.dp))
          AudioToggleRow(
            title = "Background Music (BGM)",
            subtitle = "Rank-Up & Velvet Room ceremony score",
            checked = bgmEnabled,
            onCheckedChange = onToggleBgm
          )
          Spacer(modifier = Modifier.height(6.dp))
          AudioToggleRow(
            title = "Background OST Playback",
            subtitle = "Keep Sound tab tracks playing when switching apps or locking screen",
            checked = backgroundAudioEnabled,
            onCheckedChange = onToggleBackgroundAudio
          )
          Spacer(modifier = Modifier.height(6.dp))
          AudioToggleRow(
            title = "Romance Route Rank-10 Voices",
            subtitle = "Intimate Rank 10 vows for Priestess, Empress, Lovers, Justice & Strength",
            checked = romanceRouteEnabled,
            onCheckedChange = onToggleRomanceRoute
          )
          Spacer(modifier = Modifier.height(10.dp))
          Text(
            text = if (hasCustomAudio) {
              "Custom contract audio file is active. Tap below to revert to the built-in per-Arcana voice clips."
            } else {
              "Per-Arcana \"I am thou, Thou art I\" New Bond & Rank 10 voices are preloaded for instant playback."
            },
            style = MaterialTheme.typography.bodySmall.copy(
              color = palette.textMuted,
              lineHeight = 18.sp
            )
          )
          Spacer(modifier = Modifier.height(10.dp))
          PersonaCtaButton(
            text = "LOAD CONTRACT AUDIO FILE",
            onClick = onLoadAudioClick,
            testTag = "btn_load_audio"
          )
          Spacer(modifier = Modifier.height(8.dp))
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            PersonaCtaButton(
              text = "TEST SOUND",
              onClick = onPreviewAudioClick,
              backgroundColor = palette.cardBackground,
              contentColor = palette.textMain,
              testTag = "btn_preview_audio",
              modifier = Modifier.weight(1f)
            )
            if (hasCustomAudio) {
              PersonaCtaButton(
                text = "USE BUNDLED",
                onClick = onClearAudioClick,
                backgroundColor = palette.cardBackground,
                contentColor = palette.textMain,
                testTag = "btn_clear_audio",
                modifier = Modifier.weight(1f)
              )
            }
          }
        }
      }

      // 3. Save State Backup Card
      item {
        SystemCardSection(title = "SAVE STATE BACKUP") {
          Text(
            text = "Cloud sync is active via Firestore. You can also export or restore your bonds and stats via JSON backup files.",
            style = MaterialTheme.typography.bodySmall.copy(
              color = palette.textMuted,
              lineHeight = 18.sp
            )
          )
          Spacer(modifier = Modifier.height(10.dp))
          PersonaCtaButton(
            text = "EXPORT BACKUP (JSON)",
            onClick = onExportJsonClick,
            testTag = "btn_export_json"
          )
          Spacer(modifier = Modifier.height(8.dp))
          PersonaCtaButton(
            text = "IMPORT BACKUP (JSON)",
            onClick = onImportJsonClick,
            backgroundColor = palette.cardBackground,
            contentColor = palette.textMain,
            testTag = "btn_import_json"
          )
          Spacer(modifier = Modifier.height(8.dp))
          PersonaCtaButton(
            text = "RESET ALL DATA",
            onClick = onResetDataClick,
            backgroundColor = SeverDangerRed,
            contentColor = Color.White,
            testTag = "btn_reset_data"
          )
        }
      }

      // 4. Developer Settings Card (manually enabled)
      item {
        SystemCardSection(title = "DEVELOPER SETTINGS") {
          AudioToggleRow(
            title = "Developer Mode",
            subtitle = "Off by default. Unlock animation tests, time-of-day overrides, and clock diagnostics.",
            checked = developerSettingsEnabled,
            onCheckedChange = onToggleDeveloperSettings
          )

          if (developerSettingsEnabled) {
            val sectionLabelFont = when (activeTheme) {
              PersonaThemeMode.P3 -> CosmeticaFontFamily
              PersonaThemeMode.P5 -> LibreFranklinFontFamily
              PersonaThemeMode.P4 -> AntonFontFamily
            }
            val isMidnightSimulated = simulatedHourOverride == 0
            val toggleDarkHourLabel = when {
              isMidnightSimulated && activeTheme == PersonaThemeMode.P3 -> "EXIT DARK HOUR TEST"
              isMidnightSimulated -> "EXIT MIDNIGHT CH. TEST"
              activeTheme == PersonaThemeMode.P3 -> "TEST DARK HOUR"
              else -> "TEST MIDNIGHT CH."
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
              text = "QUICK THEME PREVIEW",
              style = TextStyle(
                fontFamily = sectionLabelFont,
                fontWeight = FontWeight.Black,
                fontSize = 12.5.sp,
                letterSpacing = 0.6.sp,
                color = palette.textMain
              )
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              listOf(
                PersonaThemeMode.P3 to "P3 RELOAD",
                PersonaThemeMode.P4 to "P4 GOLDEN",
                PersonaThemeMode.P5 to "P5 ROYAL"
              ).forEach { (mode, shortLabel) ->
                val isSelected = activeTheme == mode
                Box(
                  modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(4.dp))
                    .background(if (isSelected) palette.accentMain else palette.inputBg)
                    .border(
                      1.5.dp,
                      if (isSelected) palette.accentMain else palette.borderColor.copy(alpha = 0.55f),
                      RoundedCornerShape(4.dp)
                    )
                    .clickable(role = Role.Button) { onSelectTheme(mode) }
                    .minimumInteractiveComponentSize()
                    .padding(horizontal = 6.dp, vertical = 6.dp)
                    .testTag("dev_quick_theme_${mode.key}"),
                  contentAlignment = Alignment.Center
                ) {
                  Text(
                    text = shortLabel,
                    style = TextStyle(
                      fontFamily = sectionLabelFont,
                      fontWeight = FontWeight.ExtraBold,
                      fontSize = 11.sp,
                      color = if (isSelected) palette.onAccent else palette.textMain
                    )
                  )
                }
              }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
              text = "DIRECT SCREEN & ANIMATION TESTS",
              style = TextStyle(
                fontFamily = sectionLabelFont,
                fontWeight = FontWeight.Black,
                fontSize = 12.5.sp,
                letterSpacing = 0.6.sp,
                color = palette.textMain
              )
            )
            Spacer(modifier = Modifier.height(6.dp))
            val midnightAnimLabel = if (activeTheme == PersonaThemeMode.P3) {
              "DARK HOUR ANIMATION"
            } else {
              "MIDNIGHT CH. ANIMATION"
            }
            val midnightBtnBg = if (activeTheme == PersonaThemeMode.P3) Color(0xFF0A4D18) else Color(0xFF1F1C10)
            val midnightBtnFg = if (activeTheme == PersonaThemeMode.P3) Color(0xFF56FF7A) else Color(0xFFFFEA38)
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              PersonaCtaButton(
                text = toggleDarkHourLabel,
                onClick = { onSelectSimulatedHour(if (isMidnightSimulated) -1 else 0) },
                backgroundColor = if (isMidnightSimulated) palette.accentMain else midnightBtnBg,
                contentColor = if (isMidnightSimulated) palette.onAccent else midnightBtnFg,
                testTag = "btn_test_dark_hour_mode",
                modifier = Modifier.weight(1f)
              )
              PersonaCtaButton(
                text = midnightAnimLabel,
                onClick = onPreviewDarkHour,
                backgroundColor = midnightBtnBg,
                contentColor = midnightBtnFg,
                testTag = "btn_test_dark_hour",
                modifier = Modifier.weight(1f)
              )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              PersonaCtaButton(
                text = "PASSING DAY ANIMATION",
                onClick = onPreviewDayTransition,
                backgroundColor = if (activeTheme == PersonaThemeMode.P4) Color(0xFFFF8800) else Color(0xFF0047A8),
                contentColor = Color.White,
                testTag = "btn_test_day_transition",
                modifier = Modifier.weight(1f)
              )
              PersonaCtaButton(
                text = "TEST TIME TRANSITION",
                onClick = onPreviewTimeTransition,
                backgroundColor = palette.cardBackground,
                contentColor = palette.textMain,
                testTag = "btn_test_time_slash",
                modifier = Modifier.weight(1f)
              )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              PersonaCtaButton(
                text = "TEST RANK-UP SPLASH",
                onClick = onPreviewRankUpSplash,
                backgroundColor = palette.cardBackground,
                contentColor = palette.textMain,
                testTag = "btn_test_rank_up",
                modifier = Modifier.weight(1f)
              )
              PersonaCtaButton(
                text = "TEST AWAKENING",
                onClick = onPreviewContractAwakening,
                backgroundColor = palette.cardBackground,
                contentColor = palette.textMain,
                testTag = "btn_test_awakening",
                modifier = Modifier.weight(1f)
              )
            }

            Spacer(modifier = Modifier.height(12.dp))
            Text(
              text = "VELVET FUN EXTRAS",
              style = TextStyle(
                fontFamily = sectionLabelFont,
                fontWeight = FontWeight.Black,
                fontSize = 12.5.sp,
                letterSpacing = 0.6.sp,
                color = palette.textMain
              )
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              PersonaCtaButton(
                text = "DRAW VELVET FORTUNE",
                onClick = onDrawVelvetFortune,
                backgroundColor = palette.accentMain,
                contentColor = palette.onAccent,
                testTag = "btn_dev_velvet_fortune",
                modifier = Modifier.weight(1f)
              )
              PersonaCtaButton(
                text = "NOTE BURST SHOWER",
                onClick = onTriggerNoteShower,
                backgroundColor = palette.cardBackground,
                contentColor = palette.textMain,
                testTag = "btn_dev_note_shower",
                modifier = Modifier.weight(1f)
              )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              PersonaCtaButton(
                text = "STAT PULSE (+3)",
                onClick = onPreviewStatPulse,
                backgroundColor = palette.cardBackground,
                contentColor = palette.textMain,
                testTag = "btn_test_stat_pulse",
                modifier = Modifier.weight(1f)
              )
              PersonaCtaButton(
                text = "INABA MIDNIGHT TV",
                onClick = onTriggerMidnightTvBroadcast,
                backgroundColor = Color(0xFF1F1C10),
                contentColor = Color(0xFFFFEA38),
                testTag = "btn_dev_midnight_tv",
                modifier = Modifier.weight(1f)
              )
            }

            Spacer(modifier = Modifier.height(12.dp))
            Text(
              text = "P4 TV WEATHER & CRT PREVIEW",
              style = TextStyle(
                fontFamily = sectionLabelFont,
                fontWeight = FontWeight.Black,
                fontSize = 12.5.sp,
                letterSpacing = 0.6.sp,
                color = palette.textMain
              )
            )
            Spacer(modifier = Modifier.height(4.dp))
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(6.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
              P4WeatherCondition.entries.forEach { weatherOpt ->
                val selected = p4WeatherOverride == weatherOpt
                Box(
                  modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .background(if (selected) palette.accentMain else palette.inputBg)
                    .border(
                      1.5.dp,
                      if (selected) palette.accentMain else palette.borderColor.copy(alpha = 0.55f),
                      RoundedCornerShape(4.dp)
                    )
                    .clickable(role = Role.Button) {
                      onSelectP4WeatherOverride(weatherOpt)
                    }
                    .minimumInteractiveComponentSize()
                    .padding(horizontal = 10.dp, vertical = 6.dp)
                    .testTag("dev_weather_${weatherOpt.key}"),
                  contentAlignment = Alignment.Center
                ) {
                  Text(
                    text = weatherOpt.chipLabel,
                    style = TextStyle(
                      fontFamily = if (activeTheme == PersonaThemeMode.P3) CosmeticaFontFamily else PlusJakartaFontFamily,
                      fontWeight = FontWeight.ExtraBold,
                      fontSize = 11.sp,
                      color = if (selected) palette.onAccent else palette.textMain
                    )
                  )
                }
              }
            }
            Spacer(modifier = Modifier.height(6.dp))
            AudioToggleRow(
              title = "Retro CRT Scanlines",
              subtitle = "Overlays faint television scanlines across the whole screen.",
              checked = crtScanlinesEnabled,
              onCheckedChange = onToggleCrtScanlines
            )

            Spacer(modifier = Modifier.height(12.dp))
            Text(
              text = "TIME OF DAY SIMULATION",
              style = TextStyle(
                fontFamily = sectionLabelFont,
                fontWeight = FontWeight.Black,
                fontSize = 12.5.sp,
                letterSpacing = 0.6.sp,
                color = palette.textMain
              )
            )
            Spacer(modifier = Modifier.height(4.dp))
            val midnightChipLabel = if (activeTheme == PersonaThemeMode.P3) {
              "12 AM (Dark Hour)"
            } else {
              "12 AM (Midnight Ch.)"
            }
            val hourSlots = listOf(
              -1 to "Live Clock",
              0 to midnightChipLabel,
              7 to "7 AM (Early AM)",
              10 to "10 AM (Morning)",
              12 to "12 PM (Lunch)",
              15 to "3 PM (After School)",
              18 to "6 PM (Evening)",
              22 to "10 PM (Late Night)"
            )
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(6.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
              hourSlots.forEach { (hourVal, label) ->
                val selected = simulatedHourOverride == hourVal
                Box(
                  modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .background(if (selected) palette.accentMain else palette.inputBg)
                    .border(
                      1.5.dp,
                      if (selected) palette.accentMain else palette.borderColor.copy(alpha = 0.55f),
                      RoundedCornerShape(4.dp)
                    )
                    .clickable(role = Role.Button) {
                      onSelectSimulatedHour(hourVal)
                    }
                    .minimumInteractiveComponentSize()
                    .padding(horizontal = 10.dp, vertical = 6.dp)
                    .testTag("dev_sim_hour_$hourVal"),
                  contentAlignment = Alignment.Center
                ) {
                  Text(
                    text = label,
                    style = TextStyle(
                      fontFamily = if (activeTheme == PersonaThemeMode.P3) CosmeticaFontFamily else PlusJakartaFontFamily,
                      fontWeight = FontWeight.ExtraBold,
                      fontSize = 11.sp,
                      color = if (selected) palette.onAccent else palette.textMain
                    )
                  )
                }
              }
            }

            Spacer(modifier = Modifier.height(10.dp))
            AudioToggleRow(
              title = "Force Day Screen on Resume",
              subtitle = "Plays the Day Transition screen every time you return to the app.",
              checked = forceDayTransitionOnResume,
              onCheckedChange = onToggleForceDayTransition
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              PersonaCtaButton(
                text = "RESET DAILY LOCKS",
                onClick = onResetDailyLocks,
                backgroundColor = palette.cardBackground,
                contentColor = palette.textMain,
                testTag = "btn_dev_reset_locks",
                modifier = Modifier.weight(1f)
              )
              PersonaCtaButton(
                text = "SYNC CALENDAR",
                onClick = onForceCalendarSync,
                backgroundColor = palette.cardBackground,
                contentColor = palette.textMain,
                testTag = "btn_dev_sync_calendar",
                modifier = Modifier.weight(1f)
              )
            }
            Spacer(modifier = Modifier.height(8.dp))
            PersonaCtaButton(
              text = "RESET DEV OVERRIDES",
              onClick = onResetDevOverrides,
              backgroundColor = palette.cardBackground,
              contentColor = palette.accentMain,
              testTag = "btn_dev_reset_overrides"
            )

            Spacer(modifier = Modifier.height(10.dp))
            val (curPeriod, curDateStr, curClockStr) = remember(currentClockDate, afterSchoolStartMinutes) {
              LunarClockHelper.currentPeriodAndClock(currentClockDate, afterSchoolStartMinutes)
            }
            val periodLabel = curPeriod.titleFor(activeTheme)
            val clockSourceLabel = if (simulatedHourOverride < 0) "Live System" else "Simulated ($simulatedHourOverride:15)"
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(4.dp))
                .background(palette.inputBg)
                .border(1.dp, palette.borderColor.copy(alpha = 0.4f), RoundedCornerShape(4.dp))
                .padding(horizontal = 10.dp, vertical = 8.dp),
              verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
              Text(
                text = "DIAGNOSTIC TELEMETRY",
                style = TextStyle(
                  fontFamily = PlusJakartaFontFamily,
                  fontWeight = FontWeight.ExtraBold,
                  fontSize = 10.sp,
                  letterSpacing = 0.8.sp,
                  color = palette.accentMain
                )
              )
              Text(
                text = "Theme: ${activeTheme.displayName} · Bonds: $activeBondCount",
                style = MaterialTheme.typography.bodySmall.copy(
                  fontFamily = if (activeTheme == PersonaThemeMode.P5) ArsenalFontFamily else PlusJakartaFontFamily,
                  color = palette.textMain,
                  fontSize = 11.5.sp
                )
              )
              Text(
                text = "Time: $curDateStr · $curClockStr ($periodLabel)",
                style = MaterialTheme.typography.bodySmall.copy(
                  fontFamily = if (activeTheme == PersonaThemeMode.P5) ArsenalFontFamily else PlusJakartaFontFamily,
                  color = palette.textMuted,
                  fontSize = 11.sp
                )
              )
              Text(
                text = "Clock Source: $clockSourceLabel",
                style = MaterialTheme.typography.bodySmall.copy(
                  fontFamily = if (activeTheme == PersonaThemeMode.P5) ArsenalFontFamily else PlusJakartaFontFamily,
                  color = palette.textMuted,
                  fontSize = 11.sp
                )
              )
            }
          }
        }
      }

      // 5. Account Card
      item {
        SystemCardSection(title = "CLOUD ACCOUNT") {
          Text(
            text = "Signed in as ${userEmail ?: "Google User"}",
            style = MaterialTheme.typography.bodyMedium.copy(
              color = palette.textMain,
              fontWeight = FontWeight.Bold
            )
          )
          Spacer(modifier = Modifier.height(10.dp))
          PersonaCtaButton(
            text = "SIGN OUT",
            onClick = onSignOutClick,
            backgroundColor = palette.cardBackground,
            contentColor = palette.textMain,
            testTag = "btn_sign_out"
          )
        }
      }
    }
  }
}

@Composable
private fun AudioToggleRow(
  title: String,
  subtitle: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit
) {
  val palette = LocalPersonaPalette.current
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(vertical = 2.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically
  ) {
    Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
      Text(
        text = title,
        style = MaterialTheme.typography.bodyMedium.copy(
          color = palette.textMain,
          fontWeight = FontWeight.Bold
        )
      )
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodySmall.copy(
          color = palette.textMuted,
          fontSize = 11.sp,
          lineHeight = 14.sp
        )
      )
    }
    Switch(
      checked = checked,
      onCheckedChange = onCheckedChange,
      colors = SwitchDefaults.colors(
        checkedThumbColor = palette.onAccent,
        checkedTrackColor = palette.accentMain,
        uncheckedThumbColor = palette.textMuted,
        uncheckedTrackColor = palette.pipTrack
      ),
      modifier = Modifier.testTag("switch_${title.lowercase().replace(Regex("[^a-z0-9]+"), "_")}")
    )
  }
}

@Composable
private fun SystemCardSection(
  title: String,
  content: @Composable () -> Unit
) {
  val palette = LocalPersonaPalette.current
  val headerFont = when (palette.mode) {
    PersonaThemeMode.P3 -> CosmeticaFontFamily
    PersonaThemeMode.P5 -> LibreFranklinFontFamily
    PersonaThemeMode.P4 -> AntonFontFamily
  }
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(4.dp))
      .background(palette.cardBackground)
      .border(2.dp, palette.borderColor, RoundedCornerShape(4.dp))
      .padding(14.dp)
  ) {
    Text(
      text = title,
      style = TextStyle(
        fontFamily = headerFont,
        fontWeight = FontWeight.Black,
        fontSize = 18.sp,
        letterSpacing = 0.6.sp,
        color = palette.accentMain
      )
    )
    Spacer(modifier = Modifier.height(8.dp))
    content()
  }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
  is Activity -> this
  is ContextWrapper -> baseContext.findActivity()
  else -> null
}
