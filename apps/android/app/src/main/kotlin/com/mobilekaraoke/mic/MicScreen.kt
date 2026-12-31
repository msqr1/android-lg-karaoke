package com.mobilekaraoke.mic

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastRoundToInt
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import java.util.Locale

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

  fun applyEffects() {
    prevGain = gain
    prevEcho = echo
  }
}

@Composable
fun MicScreen(
  v: MicViewModel = viewModel(),
  modifier: Modifier = Modifier,
) {
  BoxWithConstraints(
    modifier = modifier.fillMaxSize(),
  ) {
    val sliderHeight =
      lerpClampDp(
        value = maxHeight,
        outMin = 150.dp,
        outMax = 300.dp,
        inMin = MIN_SCREEN_H,
        inMax = MAX_SCREEN_H,
      )
    Column(
      modifier = modifier.fillMaxSize(),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement =
        Arrangement.spacedBy(
          12.dp,
          Alignment.CenterVertically,
        ),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement =
          Arrangement.spacedBy(
            24.dp,
            Alignment.CenterHorizontally,
          ),
      ) {
        Column(
          modifier = Modifier.weight(1f),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          VSlider(
            value = v.gain,
            onValueChange = v::onGainChange,
            steps = 359,
            valueRange = -24f..12f,
            height = sliderHeight,
          )
          Text(
            "Gain: ${String.format(Locale.US, "%+.1f", v.gain)} dB",
            textAlign = TextAlign.Center,
          )
        }

        Column(
          modifier = Modifier.weight(1f),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          VSlider(
            value = v.echo.toFloat(),
            onValueChange = v::onEchoChange,
            steps = 499,
            valueRange = 0f..500f,
            height = sliderHeight,
          )
          Text(
            "Echo: ${String.format(Locale.US, "%3d", v.echo)} ms",
            textAlign = TextAlign.Center,
          )
        }
      }
      Button(
        enabled = v.hasUnsavedChanges,
        onClick = v::applyEffects,
      ) {
        Text("Apply effects")
      }
    }
  }
}
