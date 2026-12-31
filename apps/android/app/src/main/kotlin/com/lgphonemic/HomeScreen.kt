package com.lgphonemic

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.foundation.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.unit.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.util.*
import androidx.lifecycle.*
import kotlinx.coroutines.*
import androidx.compose.ui.text.style.*
import java.util.*
import android.*
import android.content.pm.*
import androidx.activity.compose.*
import androidx.activity.result.contract.*
import androidx.compose.ui.platform.*
import androidx.core.content.*

@Composable
fun HomeScreen(
  onScanClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val ctx = LocalContext.current
  val launcher = rememberLauncherForActivityResult(
    ActivityResultContracts.RequestPermission()
  ) { granted ->
    if (granted) {
      onScanClick()
    }
  }
  Box(
    modifier,
    contentAlignment = Alignment.Center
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
