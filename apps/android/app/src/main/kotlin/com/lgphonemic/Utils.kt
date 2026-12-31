package com.lgphonemic

import androidx.compose.ui.unit.*


/**
 * Linearly maps [value] from [inMin..inMax] to [outMin..outMax],
 * clamped to the [outMin..outMax] range.
 */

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
  inMin: Dp = 320.dp,
  inMax: Dp = 440.dp,
): Dp {
  val ratio = lerpClamp(
    value = value.value,
    inMin = inMin.value,
    inMax = inMax.value,
    outMin = 0f,
    outMax = 1f,
  )
  return outMin + (outMax - outMin) * ratio
}
