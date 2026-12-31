package com.lgphonemic

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.viewmodel.compose.viewModel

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
          backStack.removeAt(backStack.lastIndex)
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
              },
            )
          },
        ) { innerPadding ->
          Row(
            modifier =
              Modifier
                .fillMaxSize()
                .padding(innerPadding),
          ) {
            Spacer(modifier = Modifier.weight(0.05f))
            Box(
              modifier =
                Modifier
                  .weight(0.9f)
                  .fillMaxHeight(),
            ) {
              val screenModifier = Modifier.fillMaxSize()
              when (backStack.last()) {
                Screen.Home -> {
                  HomeScreen(
                    onScanClick = { backStack.add(Screen.QR) },
                    modifier = screenModifier,
                  )
                }

                Screen.Mic -> {
                  MicScreen(
                    v = viewModel(),
                    modifier = screenModifier,
                  )
                }

                Screen.QR -> {
                  QRScreen(
                    v =
                      viewModel(
                        factory =
                          QRViewModel.Factory {
                            backStack.set(backStack.lastIndex, Screen.Mic)
                          },
                      ),
                    modifier = screenModifier,
                  )
                }

                Screen.Settings -> {
                  SettingsScreen(
                    v = viewModel(),
                    modifier = screenModifier,
                  )
                }
              }
            }
            Spacer(modifier = Modifier.weight(0.05f))
          }
        }
      }
    }
  }
}
