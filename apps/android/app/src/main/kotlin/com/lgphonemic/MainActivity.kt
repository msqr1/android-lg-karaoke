package com.lgphonemic

import android.os.*
import androidx.activity.*
import androidx.activity.compose.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.style.*
import androidx.compose.material.icons.*
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.filled.*
import androidx.lifecycle.viewmodel.compose.*


sealed interface Screen {
  data object Home : Screen
  data object QR : Screen
  data object Mic : Screen
  data object Settings : Screen
}

@OptIn(ExperimentalMaterial3Api::class)
class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      val backStack = rememberSaveable { mutableStateListOf<Screen>(Screen.Home) }
      val canNavigateBack = backStack.size > 1
      val back = {
        if (canNavigateBack) {
          backStack.removeLast()
        }
      }
      BackHandler(enabled = canNavigateBack) { back() }
      Themed {
        Scaffold(
          topBar = {
            TopAppBar(
              title = {
                val label =
                  when (backStack.last()) {
                    Screen.Home -> "LG PhoneMic"
                    Screen.QR -> "Scan QR"
                    Screen.Mic -> "Microphone"
                    Screen.Settings -> "Settings"
                  }
                Text(label, textAlign = TextAlign.Center)
              },
              navigationIcon = {
                if (canNavigateBack) {
                  IconButton(onClick = { back() }) {
                    Icon(
                      imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                      contentDescription = "Navigate back",
                    )
                  }
                }
              },
              actions = {
                if (backStack.last() != Screen.Settings) {
                  IconButton(onClick = { backStack.add(Screen.Settings) }) {
                    Icon(
                      imageVector = Icons.Filled.Settings,
                      contentDescription = "Open settings",
                    )
                  }
                }

              }
            )
          },
        ) { innerPadding ->
          Row(
            modifier = Modifier
              .fillMaxSize()
              .padding(innerPadding)
          ) {
            Spacer(modifier = Modifier.weight(0.05f))
            Box(
              modifier = Modifier
                .weight(0.9f)
                .fillMaxHeight()
            ) {
              val screenModifier = Modifier.fillMaxSize()
              when (backStack.last()) {
                Screen.Home ->
                  HomeScreen(
                    onScanClick = { backStack.add(Screen.QR) },
                    modifier = screenModifier,
                  )

                Screen.Mic ->
                  MicScreen(
                    v = viewModel(),
                    modifier = screenModifier,
                  )

                Screen.QR ->
                  QRScreen(
                    v = viewModel(),
                    modifier = screenModifier,
                  )

                Screen.Settings ->
                  SettingsScreen(
                    v = viewModel(),
                    modifier = screenModifier
                  )
              }
            }
            Spacer(modifier = Modifier.weight(0.05f))
          }
        }
      }
    }
  }
}
