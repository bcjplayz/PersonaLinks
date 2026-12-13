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
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

data class NoteParticle(
  val id: Long,
  val symbol: String,
  val origin: Offset,
  val driftX: Float = 0f,
  val delayMs: Long = 0L,
  val tintOverride: Color? = null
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
      key(particle.id) {
        FloatingNoteItem(
          particle = particle,
          accentColor = particle.tintOverride ?: accentColor,
          onFinished = { onParticleExpired(particle.id) }
        )
      }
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
  val xOffset = remember(particle.id) { Animatable(0f) }
  val alphaAnim = remember(particle.id) { Animatable(if (particle.delayMs > 0L) 0f else 1f) }
  val scaleAnim = remember(particle.id) { Animatable(0.75f) }

  LaunchedEffect(particle.id) {
    if (particle.delayMs > 0L) {
      delay(particle.delayMs)
    }
    alphaAnim.snapTo(1f)
    val job1 = launch {
      yOffset.animateTo(-210f, animationSpec = tween(1150, easing = FastOutSlowInEasing))
    }
    val job2 = launch {
      xOffset.animateTo(particle.driftX, animationSpec = tween(1150, easing = FastOutSlowInEasing))
    }
    val job3 = launch {
      delay(220L)
      alphaAnim.animateTo(0f, animationSpec = tween(930))
    }
    val job4 = launch {
      scaleAnim.animateTo(1.5f, animationSpec = tween(1150, easing = FastOutSlowInEasing))
    }
    job1.join()
    job2.join()
    job3.join()
    job4.join()
    onFinished()
  }

  Text(
    text = particle.symbol,
    style = TextStyle(
      fontSize = 30.sp,
      fontWeight = FontWeight.Bold,
      color = accentColor,
      shadow = Shadow(
        color = Color.Black.copy(alpha = 0.65f),
        offset = Offset(2f, 2f),
        blurRadius = 10f
      )
    ),
    modifier = Modifier
      .offset {
        IntOffset(
          x = (particle.origin.x + xOffset.value - 24f).roundToInt(),
          y = (particle.origin.y + yOffset.value - 42f).roundToInt()
        )
      }
      .alpha(alphaAnim.value)
      .scale(scaleAnim.value)
  )
}
