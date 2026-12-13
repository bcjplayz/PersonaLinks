package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

val AntonFontFamily = FontFamily(
  Font(R.font.anton, FontWeight.Normal)
)

val PlayfairFontFamily = FontFamily(
  Font(R.font.playfair_display, FontWeight.Normal),
  Font(R.font.playfair_display, FontWeight.Bold)
)

val InstrumentSerifFontFamily = FontFamily(
  Font(R.font.instrument_serif, FontWeight.Normal)
)

val PlusJakartaFontFamily = FontFamily(
  Font(R.font.plus_jakarta_sans, FontWeight.Normal),
  Font(R.font.plus_jakarta_sans, FontWeight.Medium),
  Font(R.font.plus_jakarta_sans, FontWeight.Bold),
  Font(R.font.plus_jakarta_sans, FontWeight.ExtraBold)
)

// Persona 5 Royal Regular Text (Optima-inspired free Google Font)
val ArsenalFontFamily = FontFamily(
  Font(R.font.arsenal, FontWeight.Normal),
  Font(R.font.arsenal, FontWeight.Bold)
)

// Persona 5 Royal Time, Deadline, Actions & HUD (Franklin Gothic family)
val LibreFranklinFontFamily = FontFamily(
  Font(R.font.libre_franklin, FontWeight.Medium),
  Font(R.font.libre_franklin, FontWeight.Bold),
  Font(R.font.libre_franklin, FontWeight.ExtraBold),
  Font(R.font.libre_franklin, FontWeight.Black)
)

// Persona 5 Royal Main Menu Ransom-Note Mix (Clarendon slab, Futura geometric, Cooper chunky, Times serif, Franklin)
val ArvoFontFamily = FontFamily(
  Font(R.font.arvo, FontWeight.Bold)
)

val JostFontFamily = FontFamily(
  Font(R.font.jost, FontWeight.ExtraBold)
)

val TitanOneFontFamily = FontFamily(
  Font(R.font.titan_one, FontWeight.Normal)
)

val P5RansomFontPool = listOf(
  PlayfairFontFamily,
  TitanOneFontFamily,
  ArvoFontFamily,
  JostFontFamily,
  LibreFranklinFontFamily
)

val PersonaTypography = Typography(
  displayLarge = TextStyle(
    fontFamily = AntonFontFamily,
    fontWeight = FontWeight.Normal,
    fontSize = 48.sp,
    lineHeight = 50.sp,
    letterSpacing = 0.5.sp
  ),
  displayMedium = TextStyle(
    fontFamily = AntonFontFamily,
    fontWeight = FontWeight.Normal,
    fontSize = 34.sp,
    lineHeight = 36.sp,
    letterSpacing = 0.5.sp
  ),
  headlineMedium = TextStyle(
    fontFamily = AntonFontFamily,
    fontWeight = FontWeight.Normal,
    fontSize = 26.sp,
    lineHeight = 30.sp,
    letterSpacing = 0.4.sp
  ),
  titleLarge = TextStyle(
    fontFamily = PlusJakartaFontFamily,
    fontWeight = FontWeight.ExtraBold,
    fontSize = 20.sp,
    lineHeight = 24.sp
  ),
  titleMedium = TextStyle(
    fontFamily = PlusJakartaFontFamily,
    fontWeight = FontWeight.Bold,
    fontSize = 16.sp,
    lineHeight = 20.sp
  ),
  bodyLarge = TextStyle(
    fontFamily = PlusJakartaFontFamily,
    fontWeight = FontWeight.Medium,
    fontSize = 15.sp,
    lineHeight = 22.sp
  ),
  bodyMedium = TextStyle(
    fontFamily = PlusJakartaFontFamily,
    fontWeight = FontWeight.Normal,
    fontSize = 14.sp,
    lineHeight = 20.sp
  ),
  labelLarge = TextStyle(
    fontFamily = AntonFontFamily,
    fontWeight = FontWeight.Normal,
    fontSize = 15.sp,
    lineHeight = 18.sp,
    letterSpacing = 0.8.sp
  ),
  labelMedium = TextStyle(
    fontFamily = PlayfairFontFamily,
    fontWeight = FontWeight.Bold,
    fontStyle = FontStyle.Italic,
    fontSize = 14.sp,
    lineHeight = 18.sp
  ),
  labelSmall = TextStyle(
    fontFamily = PlusJakartaFontFamily,
    fontWeight = FontWeight.Bold,
    fontSize = 11.sp,
    lineHeight = 14.sp,
    letterSpacing = 0.5.sp
  )
)

// Persona 5 Royal dedicated typography: Arsenal for regular text, Libre Franklin for HUD/actions
val P5Typography = Typography(
  displayLarge = TextStyle(
    fontFamily = LibreFranklinFontFamily,
    fontWeight = FontWeight.Black,
    fontSize = 46.sp,
    lineHeight = 48.sp,
    letterSpacing = 0.4.sp
  ),
  displayMedium = TextStyle(
    fontFamily = LibreFranklinFontFamily,
    fontWeight = FontWeight.Black,
    fontSize = 32.sp,
    lineHeight = 35.sp,
    letterSpacing = 0.3.sp
  ),
  headlineMedium = TextStyle(
    fontFamily = LibreFranklinFontFamily,
    fontWeight = FontWeight.Black,
    fontSize = 25.sp,
    lineHeight = 29.sp,
    letterSpacing = 0.3.sp
  ),
  titleLarge = TextStyle(
    fontFamily = ArsenalFontFamily,
    fontWeight = FontWeight.Bold,
    fontSize = 20.sp,
    lineHeight = 24.sp
  ),
  titleMedium = TextStyle(
    fontFamily = ArsenalFontFamily,
    fontWeight = FontWeight.Bold,
    fontSize = 16.sp,
    lineHeight = 21.sp
  ),
  bodyLarge = TextStyle(
    fontFamily = ArsenalFontFamily,
    fontWeight = FontWeight.Normal,
    fontSize = 15.sp,
    lineHeight = 22.sp
  ),
  bodyMedium = TextStyle(
    fontFamily = ArsenalFontFamily,
    fontWeight = FontWeight.Normal,
    fontSize = 14.sp,
    lineHeight = 20.sp
  ),
  labelLarge = TextStyle(
    fontFamily = LibreFranklinFontFamily,
    fontWeight = FontWeight.Black,
    fontSize = 15.sp,
    lineHeight = 18.sp,
    letterSpacing = 0.6.sp
  ),
  labelMedium = TextStyle(
    fontFamily = LibreFranklinFontFamily,
    fontWeight = FontWeight.ExtraBold,
    fontStyle = FontStyle.Italic,
    fontSize = 13.5.sp,
    lineHeight = 17.sp
  ),
  labelSmall = TextStyle(
    fontFamily = LibreFranklinFontFamily,
    fontWeight = FontWeight.Bold,
    fontSize = 11.sp,
    lineHeight = 14.sp,
    letterSpacing = 0.4.sp
  )
)
