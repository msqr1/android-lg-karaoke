package com.lgkaraoke

import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun HomeScreen(
  onScanClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Text("Android Microphone")
  Text("Part of the Android-LG Karaoke project")
  Button(onClick = onScanClick) {
    Text("Scan QR")
  }
}
