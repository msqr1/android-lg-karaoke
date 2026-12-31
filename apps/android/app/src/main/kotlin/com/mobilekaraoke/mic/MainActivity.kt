package com.mobilekaraoke.mic

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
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
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import kotlinx.serialization.Serializable

@Serializable data object HomeRoute

@Serializable data object QRRoute

@Serializable data object MicRoute

@Serializable data object SettingsRoute

@OptIn(ExperimentalMaterial3Api::class)
class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      Themed {
        val navCtrlr = rememberNavController()
        val currEntry by navCtrlr.currentBackStackEntryAsState()
        val currDst = currEntry?.destination
        val canNavigateBack = currDst?.hasRoute<HomeRoute>() != true
        Scaffold(
          topBar = {
            TopAppBar(
              title = {
                val label =
                  when {
                    currDst?.hasRoute<HomeRoute>() == true -> "LG PhoneMic"
                    currDst?.hasRoute<QRRoute>() == true -> "Scan QR"
                    currDst?.hasRoute<MicRoute>() == true -> "Microphone"
                    currDst?.hasRoute<SettingsRoute>() == true -> "Settings"
                    else -> "LG PhoneMic"
                  }
                Text(label, textAlign = TextAlign.Center)
              },
              navigationIcon = {
                if (canNavigateBack) {
                  IconButton(onClick = { navCtrlr.popBackStack() }) {
                    Icon(
                      imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                      contentDescription = "Navigate back",
                    )
                  }
                }
              },
              actions = {
                if (currDst?.hasRoute<SettingsRoute>() != true) {
                  IconButton(
                    onClick = { navCtrlr.navigate(SettingsRoute) { launchSingleTop = true } },
                  ) {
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
              NavHost(
                navController = navCtrlr,
                startDestination = HomeRoute,
                enterTransition = { EnterTransition.None },
                exitTransition = { ExitTransition.None },
                popEnterTransition = { EnterTransition.None },
                popExitTransition = { ExitTransition.None },
                predictivePopEnterTransition = { EnterTransition.None },
                predictivePopExitTransition = { ExitTransition.None },
                sizeTransform = { null },
                modifier = Modifier.fillMaxSize(),
              ) {
                composable<HomeRoute> {
                  HomeScreen(
                    onScanClick = { navCtrlr.navigate(QRRoute) { launchSingleTop = true } },
                    modifier = Modifier.fillMaxSize(),
                  )
                }

                composable<MicRoute> {
                  MicScreen(
                    modifier = Modifier.fillMaxSize(),
                  )
                }

                composable<QRRoute> {
                  QRScreen(
                    onConnected = {
                      navCtrlr.navigate(MicRoute) {
                        popUpTo<QRRoute> { inclusive = true }
                      }
                    },
                    modifier = Modifier.fillMaxSize(),
                  )
                }

                composable<SettingsRoute> {
                  SettingsScreen(
                    modifier = Modifier.fillMaxSize(),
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
