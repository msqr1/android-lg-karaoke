package com.lgkaraoke

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.background
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.util.fastRoundToInt
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.compose.ui.text.style.TextAlign
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VertSlider(
  value: Float,
  valueRange: ClosedFloatingPointRange<Float>,
  steps: Int,
  onValueChange: (Float) -> Unit,
  modifier: Modifier = Modifier,
  sliderHeight: Dp = 200.dp,
) {
  val sliderState = key(steps, valueRange) {
    rememberSliderState(
      value = value,
      steps = steps,
      trackRange = valueRange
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
    modifier = modifier.height(sliderHeight).minimumInteractiveComponentSize()
  )
}

class MicViewModel : ViewModel() {
  var prevGain by mutableFloatStateOf(0f)
    private set

  var prevEcho by mutableIntStateOf(0)
    private set

  var gain by mutableFloatStateOf(0f)
    private set

  var echo by mutableIntStateOf(0)
    private set

  val hasUnsavedChanges: Boolean
    get() = gain != prevGain || echo != prevEcho

  fun onGainChange(newGain: Float) {
    gain = (newGain * 10f).fastRoundToInt() / 10f
  }

  fun onEchoChange(newEcho: Float) {
    echo = newEcho.fastRoundToInt()
  }

  fun applySettings() {
    val newGain = gain
    val newEcho = echo
  }
}


@Composable
fun MicScreen(
  v: MicViewModel,
  modifier: Modifier = Modifier
) {
  Column(
    modifier = modifier.fillMaxSize(),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(
      12.dp,
      Alignment.CenterVertically
    )
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(
        24.dp,
        Alignment.CenterHorizontally
      )
    ) {
      Column(
        modifier = Modifier.weight(1f),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        VertSlider(
          value = v.gain,
          onValueChange = v::onGainChange,
          steps = 359,
          valueRange = -24f..12f
        )

        Text(
          text = "Gain: ${String.format(Locale.US, "%+.1f", v.gain)} dB",
          textAlign = TextAlign.Center
        )
      }

      Column(
        modifier = Modifier.weight(1f),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        VertSlider(
          value = v.echo.toFloat(),
          onValueChange = v::onEchoChange,
          steps = 499,
          valueRange = 0f..500f
        )
        Text(
          text = "Echo: ${String.format(Locale.US, "%3d", v.echo)} ms",
          textAlign = TextAlign.Center
        )
      }
    }
    Button(
      enabled = v.hasUnsavedChanges,
      onClick = v::applySettings
    ) {
      Text("Apply settings")
    }
  }
}
