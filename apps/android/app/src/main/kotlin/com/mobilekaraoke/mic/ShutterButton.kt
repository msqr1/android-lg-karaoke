package com.mobilekaraoke.mic

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun ShutterButton(
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  ringColor: Color = MaterialTheme.colorScheme.primary,
  innerColor: Color = MaterialTheme.colorScheme.primary,
  size: Dp = 75.dp,
  ringWidthFrac: Float = 0.08f,
  gapFrac: Float = 0.04f,
) {
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val effectiveRing = if (enabled) ringColor else ringColor.copy(alpha = 0.38f)
  val effectiveInner = if (enabled) innerColor else innerColor.copy(alpha = 0.38f)

  Box(
    modifier =
      modifier
        .size(size)
        .clip(CircleShape)
        .border(width = 5.dp, color = effectiveRing, shape = CircleShape)
        .clickable(
          enabled = enabled,
          interactionSource = interactionSource,
          indication = null,
          onClick = onClick,
        ),
    contentAlignment = Alignment.Center,
  ) {
    Box(
      modifier =
        Modifier
          .fillMaxSize()
          .scale(if (isPressed) (1f - 2f * (ringWidthFrac + gapFrac)) else 1f)
          .clip(CircleShape)
          .background(effectiveInner),
    )
  }
}
