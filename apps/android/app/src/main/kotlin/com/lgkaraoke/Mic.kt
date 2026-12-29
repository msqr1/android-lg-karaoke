package com.lgkaraoke

import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun MicScreen(
  onDisconnectClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Button(onClick = onDisconnectClick) {
    Text("Disconnect")
  }
}
