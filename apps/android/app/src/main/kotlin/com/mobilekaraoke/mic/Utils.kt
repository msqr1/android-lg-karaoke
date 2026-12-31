package com.mobilekaraoke.mic

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

val MIN_SCREEN_W = 320.dp
val MAX_SCREEN_W = 440.dp
val MIN_SCREEN_H = 480.dp
val MAX_SCREEN_H = 900.dp

fun lerpClamp(
  value: Float,
  inMin: Float,
  inMax: Float,
  outMin: Float,
  outMax: Float,
): Float {
  if (inMax == inMin) return outMin
  val t = ((value - inMin) / (inMax - inMin)).coerceIn(0f, 1f)
  return outMin + (outMax - outMin) * t
}

fun lerpClampDp(
  value: Dp,
  outMin: Dp,
  outMax: Dp,
  inMin: Dp,
  inMax: Dp,
): Dp =
  lerpClamp(
    value = value.value,
    inMin = inMin.value,
    inMax = inMax.value,
    outMin = outMin.value,
    outMax = outMax.value,
  ).dp
