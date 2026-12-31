package com.mobilekaraoke.mic

import androidx.compose.foundation.layout.height
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.VerticalSlider
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberSliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VSlider(
  value: Float,
  valueRange: ClosedFloatingPointRange<Float>,
  steps: Int,
  onValueChange: (Float) -> Unit,
  modifier: Modifier = Modifier,
  height: Dp = 200.dp,
) {
  val sliderState =
    key(steps, valueRange) {
      rememberSliderState(
        value = value,
        steps = steps,
        trackRange = valueRange,
      )
    }

  LaunchedEffect(value, sliderState) {
    if (sliderState.value != value) {
      sliderState.value = value
    }
  }

  VerticalSlider(
    state = sliderState,
    onValueChange = { next ->
      sliderState.value = next
      onValueChange(next)
    },
    topToBottom = false,
    modifier = modifier.height(height).minimumInteractiveComponentSize(),
  )
}
