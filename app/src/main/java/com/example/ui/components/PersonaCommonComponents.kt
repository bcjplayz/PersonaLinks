package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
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
import com.example.model.PersonaThemeMode
import com.example.model.SocialLink
import com.example.ui.theme.AntonFontFamily
import com.example.ui.theme.LocalPersonaPalette
import com.example.ui.theme.PlayfairFontFamily

@Composable
fun PersonaSectionHeader(
  title: String,
  subtitle: String,
  modifier: Modifier = Modifier
) {
  val palette = LocalPersonaPalette.current
  Row(
    modifier = modifier
      .fillMaxWidth()
      .padding(bottom = 10.dp),
    verticalAlignment = Alignment.Bottom,
    horizontalArrangement = Arrangement.spacedBy(10.dp)
  ) {
    when (palette.mode) {
      PersonaThemeMode.P3 -> {
        Text(
          text = title.uppercase(),
          style = MaterialTheme.typography.displayMedium.copy(
            fontFamily = AntonFontFamily,
            fontSize = 34.sp,
            color = Color.White,
            shadow = Shadow(
              color = palette.accentMain.copy(alpha = 0.85f),
              offset = Offset(3f, 3f),
              blurRadius = 10f
            )
          )
        )
      }
      PersonaThemeMode.P4 -> {
        Text(
          text = title.uppercase(),
          style = MaterialTheme.typography.displayMedium.copy(
            fontFamily = AntonFontFamily,
            fontSize = 34.sp,
            color = palette.textMain
          )
        )
      }
      PersonaThemeMode.P5 -> {
        Box(
          modifier = Modifier
            .graphicsLayer { rotationZ = -1.5f }
            .background(palette.accentMain)
            .border(2.dp, Color.White)
            .padding(horizontal = 12.dp, vertical = 2.dp)
        ) {
          Text(
            text = title.uppercase(),
            style = MaterialTheme.typography.displayMedium.copy(
              fontFamily = AntonFontFamily,
              fontSize = 30.sp,
              color = Color.White
            )
          )
        }
      }
    }

    Text(
      text = subtitle.uppercase(),
      style = MaterialTheme.typography.labelSmall.copy(
        color = palette.textMuted,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 12.sp
      ),
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      modifier = Modifier.padding(bottom = 4.dp)
    )
  }
}

@Composable
fun PersonaCtaButton(
  text: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  backgroundColor: Color? = null,
  contentColor: Color? = null,
  testTag: String = "persona_cta_button"
) {
  val palette = LocalPersonaPalette.current
  val bg = backgroundColor ?: palette.accentMain
  val fg = contentColor ?: palette.onAccent
  val skewRad = if (palette.skewDegrees != 0f) -0.10f else 0f

  Box(
    modifier = modifier
      .fillMaxWidth()
      .heightIn(min = 48.dp)
      .graphicsLayer {
        if (skewRad != 0f) {
          rotationZ = -0.8f
        }
      }
      .shadow(3.dp, RoundedCornerShape(3.dp))
      .clip(RoundedCornerShape(3.dp))
      .background(bg)
      .border(2.dp, palette.borderColor, RoundedCornerShape(3.dp))
      .clickable(role = Role.Button, onClick = onClick)
      .minimumInteractiveComponentSize()
      .padding(horizontal = 16.dp, vertical = 12.dp)
      .testTag(testTag),
    contentAlignment = Alignment.Center
  ) {
    Text(
      text = text.uppercase(),
      style = MaterialTheme.typography.labelLarge.copy(
        fontFamily = AntonFontFamily,
        fontSize = 18.sp,
        letterSpacing = 0.8.sp,
        color = fg
      ),
      maxLines = 1,
      overflow = TextOverflow.Ellipsis
    )
  }
}

@Composable
fun SocialLinkRowCard(
  link: SocialLink,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val palette = LocalPersonaPalette.current
  val shape = RoundedCornerShape(if (palette.mode == PersonaThemeMode.P4) 4.dp else 2.dp)
  val borderCol = when (palette.mode) {
    PersonaThemeMode.P3 -> palette.accentMain
    PersonaThemeMode.P4 -> Color(0xFFF59E0B)
    PersonaThemeMode.P5 -> palette.accentMain
  }

  Row(
    modifier = modifier
      .fillMaxWidth()
      .height(IntrinsicSize.Min)
      .heightIn(min = 66.dp)
      .shadow(2.dp, shape)
      .clip(shape)
      .background(palette.linkCardBackground)
      .border(2.dp, borderCol, shape)
      .clickable(role = Role.Button, onClick = onClick)
      .padding(horizontal = 8.dp, vertical = 6.dp)
      .testTag("social_link_card_${link.id}"),
    verticalAlignment = Alignment.CenterVertically
  ) {
    ArcanaCardCanvas(
      arcanaName = link.arcana,
      borderWidth = 1.5.dp,
      cornerRadius = 3.dp,
      compact = true,
      modifier = Modifier
        .size(width = 36.dp, height = 52.dp)
    )

    Spacer(modifier = Modifier.width(10.dp))

    Column(
      modifier = Modifier.weight(1f),
      verticalArrangement = Arrangement.Center
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        Row(verticalAlignment = Alignment.Bottom) {
          Text(
            text = "Rank",
            style = TextStyle(
              fontFamily = PlayfairFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 14.sp,
              color = palette.linkCardText
            )
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text(
            text = if (link.rankInt >= 10) "MAX" else "${link.rankInt}",
            style = TextStyle(
              fontFamily = AntonFontFamily,
              fontStyle = FontStyle.Italic,
              fontSize = 20.sp,
              color = palette.linkCardText
            )
          )
        }

        Spacer(modifier = Modifier.width(10.dp))

        Row(
          modifier = Modifier
            .weight(1f, fill = false)
            .width(148.dp)
            .height(7.dp),
          horizontalArrangement = Arrangement.spacedBy(2.5.dp)
        ) {
          for (pip in 1..10) {
            Box(
              modifier = Modifier
                .weight(1f)
                .height(7.dp)
                .clip(RoundedCornerShape(1.dp))
                .background(if (pip <= link.rankInt) palette.accentMain else palette.pipTrack)
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(4.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Box(
          modifier = Modifier
            .clip(RoundedCornerShape(2.dp))
            .background(palette.accentMain)
            .padding(horizontal = 7.dp, vertical = 2.dp)
        ) {
          Text(
            text = link.arcana.uppercase(),
            style = TextStyle(
              fontFamily = AntonFontFamily,
              fontSize = 11.sp,
              letterSpacing = 0.5.sp,
              color = palette.onAccent
            ),
            maxLines = 1
          )
        }

        Spacer(modifier = Modifier.width(8.dp))

        Text(
          text = link.name,
          style = MaterialTheme.typography.titleMedium.copy(
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            color = palette.linkCardText
          ),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
      }
    }
  }
}
