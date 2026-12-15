package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.example.model.PersonaThemeMode

@Immutable
data class PersonaPalette(
  val mode: PersonaThemeMode,
  val isDark: Boolean,
  val appBackgroundBrush: Brush,
  val headerBrush: Brush,
  val dossierBrush: Brush,
  val rankUpBrush: Brush,
  val cardBackground: Color,
  val linkCardBackground: Color,
  val linkCardText: Color,
  val accentMain: Color,
  val onAccent: Color,
  val accentSecondary: Color,
  val borderColor: Color,
  val textMain: Color,
  val textMuted: Color,
  val headerText: Color,
  val periodText: Color,
  val dayBadgeBg: Color,
  val dayBadgeText: Color,
  val navBg: Color,
  val navActive: Color,
  val navInactive: Color,
  val dialogueBg: Color,
  val dialogueText: Color,
  val dialogueBorder: Color,
  val charCardBg: Color,
  val charCardBorder: Color,
  val pipTrack: Color,
  val inputBg: Color,
  val inputText: Color,
  val skewDegrees: Float
)

val LocalPersonaPalette = staticCompositionLocalOf {
  paletteFor(PersonaThemeMode.P3)
}

val LocalIsDarkHour = staticCompositionLocalOf { false }

val LocalIsMidnightChannel = staticCompositionLocalOf { false }

fun paletteFor(mode: PersonaThemeMode): PersonaPalette = when (mode) {
  PersonaThemeMode.P3 -> PersonaPalette(
    mode = PersonaThemeMode.P3,
    isDark = true,
    appBackgroundBrush = Brush.linearGradient(listOf(P3BgTop, P3BgMid, P3BgLow, P3BgDeep)),
    headerBrush = Brush.horizontalGradient(listOf(Color(0xFF00C8FF), Color(0xFF0090D8), Color(0xFF006096))),
    dossierBrush = Brush.verticalGradient(listOf(P3DossierTop, P3DossierMid, P3DossierDeep)),
    rankUpBrush = Brush.radialGradient(listOf(Color(0xFF005691), Color(0xFF001C36), Color(0xFF000C17))),
    cardBackground = P3Card,
    linkCardBackground = P3CardAlt,
    linkCardText = P3TextMain,
    accentMain = P3Accent,
    onAccent = P3OnAccent,
    accentSecondary = Color.White,
    borderColor = P3Accent,
    textMain = P3TextMain,
    textMuted = P3TextMuted,
    headerText = Color.White,
    periodText = Color(0xFFE0F4FF),
    dayBadgeBg = Color.Black,
    dayBadgeText = Color.White,
    navBg = P3NavBg,
    navActive = P3Accent,
    navInactive = P3NavInactive,
    dialogueBg = P3DialogueBg,
    dialogueText = Color.White,
    dialogueBorder = P3Accent,
    charCardBg = Color(0xBF001C34),
    charCardBorder = P3Accent,
    pipTrack = Color.White.copy(alpha = 0.22f),
    inputBg = Color(0xFF001324),
    inputText = Color.White,
    skewDegrees = -8f
  )

  PersonaThemeMode.P4 -> PersonaPalette(
    mode = PersonaThemeMode.P4,
    isDark = false,
    appBackgroundBrush = Brush.verticalGradient(listOf(P4Bg, Color(0xFFFADB00))),
    headerBrush = Brush.horizontalGradient(listOf(P4Header, P4Header)),
    dossierBrush = Brush.verticalGradient(listOf(P4DossierTop, P4DossierMid, P4DossierDeep)),
    rankUpBrush = Brush.radialGradient(listOf(Color(0xFFFFD54F), Color(0xFFFFB300), Color(0xFFFF8F00))),
    cardBackground = P4Surface,
    linkCardBackground = P4Card,
    linkCardText = P4Ink,
    accentMain = P4Accent,
    onAccent = P4Ink,
    accentSecondary = Color(0xFFFF7700),
    borderColor = P4Ink,
    textMain = P4Ink,
    textMuted = P4TextMuted,
    headerText = Color(0xFF221C00),
    periodText = P4PeriodText,
    dayBadgeBg = P4Ink,
    dayBadgeText = P4Header,
    navBg = P4Ink,
    navActive = P4Header,
    navInactive = P4NavInactive,
    dialogueBg = Color.White,
    dialogueText = P4Ink,
    dialogueBorder = P4Ink,
    charCardBg = Color.White,
    charCardBorder = P4Accent,
    pipTrack = Color.Black.copy(alpha = 0.15f),
    inputBg = Color.White,
    inputText = P4Ink,
    skewDegrees = 0f
  )

  PersonaThemeMode.P5 -> PersonaPalette(
    mode = PersonaThemeMode.P5,
    isDark = true,
    appBackgroundBrush = Brush.verticalGradient(listOf(P5Bg, P5BgSecondary)),
    headerBrush = Brush.horizontalGradient(listOf(P5Accent, Color(0xFFC2000E))),
    dossierBrush = Brush.verticalGradient(listOf(P5DossierTop, P5DossierMid, P5DossierDeep)),
    rankUpBrush = Brush.radialGradient(listOf(Color(0xFF8A000A), Color(0xFF290003), P5Bg)),
    cardBackground = P5Card,
    linkCardBackground = P5Card,
    linkCardText = Color.White,
    accentMain = P5Accent,
    onAccent = Color.White,
    accentSecondary = Color.White,
    borderColor = Color.White,
    textMain = P5TextMain,
    textMuted = P5TextMuted,
    headerText = Color.White,
    periodText = Color.White,
    dayBadgeBg = Color.Black,
    dayBadgeText = Color.White,
    navBg = P5NavBg,
    navActive = P5Accent,
    navInactive = P5NavInactive,
    dialogueBg = Color.White,
    dialogueText = Color.Black,
    dialogueBorder = Color.Black,
    charCardBg = Color.Black,
    charCardBorder = P5Accent,
    pipTrack = Color.White.copy(alpha = 0.22f),
    inputBg = Color(0xFF0E0E12),
    inputText = Color.White,
    skewDegrees = -8f
  )
}

@Composable
fun SLinkTheme(
  mode: PersonaThemeMode = PersonaThemeMode.P3,
  content: @Composable () -> Unit
) {
  val palette = paletteFor(mode)
  val colorScheme = if (palette.isDark) {
    darkColorScheme(
      primary = palette.accentMain,
      onPrimary = palette.onAccent,
      secondary = palette.accentSecondary,
      background = if (mode == PersonaThemeMode.P3) P3BgMid else P5Bg,
      surface = palette.cardBackground,
      onSurface = palette.textMain,
      onBackground = palette.textMain,
      outline = palette.borderColor,
      error = SeverDangerRed
    )
  } else {
    lightColorScheme(
      primary = palette.accentMain,
      onPrimary = palette.onAccent,
      secondary = palette.accentSecondary,
      background = P4Bg,
      surface = palette.cardBackground,
      onSurface = palette.textMain,
      onBackground = palette.textMain,
      outline = palette.borderColor,
      error = SeverDangerRed
    )
  }

  CompositionLocalProvider(LocalPersonaPalette provides palette) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = when (mode) {
        PersonaThemeMode.P3 -> P3Typography
        PersonaThemeMode.P4 -> PersonaTypography
        PersonaThemeMode.P5 -> P5Typography
      },
      content = content
    )
  }
}
