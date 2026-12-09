package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

data class NoteParticle(
  val id: Long,
  val symbol: String,
  val origin: Offset
)

@Composable
fun MusicNoteParticlesLayer(
  particles: List<NoteParticle>,
  accentColor: Color,
  onParticleExpired: (Long) -> Unit,
  modifier: Modifier = Modifier
) {
  Box(modifier = modifier.fillMaxSize()) {
    particles.forEach { particle ->
      FloatingNoteItem(
        particle = particle,
        accentColor = accentColor,
        onFinished = { onParticleExpired(particle.id) }
      )
    }
  }
}

@Composable
private fun FloatingNoteItem(
  particle: NoteParticle,
  accentColor: Color,
  onFinished: () -> Unit
) {
  val yOffset = remember(particle.id) { Animatable(0f) }
  val alphaAnim = remember(particle.id) { Animatable(1f) }
  val scaleAnim = remember(particle.id) { Animatable(0.85f) }

  LaunchedEffect(particle.id) {
    val job1 = launch {
      yOffset.animateTo(-180f, animationSpec = tween(1150, easing = FastOutSlowInEasing))
    }
    val job2 = launch {
      alphaAnim.animateTo(0f, animationSpec = tween(1150))
    }
    val job3 = launch {
      scaleAnim.animateTo(1.45f, animationSpec = tween(1150))
    }
    job1.join()
    job2.join()
    job3.join()
    onFinished()
  }

  Text(
    text = particle.symbol,
    style = TextStyle(
      fontSize = 28.sp,
      color = accentColor,
      shadow = Shadow(
        color = accentColor,
        offset = Offset.Zero,
        blurRadius = 18f
      )
    ),
    modifier = Modifier
      .offset {
        IntOffset(
          x = (particle.origin.x - 24f).roundToInt(),
          y = (particle.origin.y + yOffset.value - 36f).roundToInt()
        )
      }
      .alpha(alphaAnim.value)
      .scale(scaleAnim.value)
  )
}
