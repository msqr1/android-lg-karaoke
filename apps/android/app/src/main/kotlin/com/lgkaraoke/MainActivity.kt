package com.lgkaraoke

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier

enum class Screen {
  HOME,
  QR,
  MIC,
}

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    setContent {
      Root()
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Root() {
  var currScreen by remember { mutableStateOf(Screen.HOME) }
  Scaffold(
    topBar = {
      TopAppBar(
        colors =
          TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            titleContentColor = MaterialTheme.colorScheme.primary,
          ),
        title = {
          val label =
            when (currScreen) {
              Screen.HOME -> "Home"
              Screen.QR -> "Scan QR"
              Screen.MIC -> "Microphone"
            }
          Text(label)
        },
      )
    },
  ) { innerPadding ->
    val contentModifier = Modifier.padding(innerPadding)

    when (currScreen) {
      Screen.HOME ->
        HomeScreen(
          onScanClick = { currScreen = Screen.QR },
          modifier = contentModifier,
        )

      Screen.MIC ->
        MicScreen(
          onDisconnectClick = { currScreen = Screen.HOME },
          modifier = contentModifier,
        )

      Screen.QR -> QRScreen(modifier = contentModifier)
    }
  }
}
