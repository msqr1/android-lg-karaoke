package com.mobilekaraoke.mic

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat

@Composable
fun HomeScreen(
  onScanClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val ctx = LocalContext.current
  val launcher =
    rememberLauncherForActivityResult(
      ActivityResultContracts.RequestPermission(),
    ) { granted ->
      if (granted) {
        onScanClick()
      }
    }
  Box(
    modifier,
    contentAlignment = Alignment.Center,
  ) {
    Button(onClick = {
      if (ContextCompat.checkSelfPermission(ctx, Manifest.permission.CAMERA) ==
        PackageManager.PERMISSION_GRANTED
      ) {
        onScanClick()
      } else {
        launcher.launch(Manifest.permission.CAMERA)
      }
    }) {
      Text("Scan QR to connect")
    }
  }
}
