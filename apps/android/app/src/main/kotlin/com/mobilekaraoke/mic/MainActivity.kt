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
import androidx.navigation.toRoute
import kotlinx.serialization.Serializable

@Serializable
sealed interface Route {
  @Serializable
  data object Home : Route

  @Serializable
  data object QR : Route

  @Serializable
  data object Mic : Route

  @Serializable
  data object Settings : Route

  val title: String
    get() =
      when (this) {
        Home -> "Mobile Karaoke"
        QR -> "Scan QR"
        Mic -> "Microphone"
        Settings -> "Settings"
      }
}

@OptIn(ExperimentalMaterial3Api::class)
class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      Themed {
        val navCtrlr = rememberNavController()
        val currDst = navCtrlr.currentBackStackEntryAsState().value?.destination
        val currRoute: Route? =
          when {
            currDst?.hasRoute<Route.Home>() == true -> Route.Home
            currDst?.hasRoute<Route.QR>() == true -> Route.QR
            currDst?.hasRoute<Route.Mic>() == true -> Route.Mic
            currDst?.hasRoute<Route.Settings>() == true -> Route.Settings
            else -> null
          }
        Scaffold(
          topBar = {
            TopAppBar(
              title = {
                Text(currRoute?.title ?: "", textAlign = TextAlign.Center)
              },
              navigationIcon = {
                if (navCtrlr.previousBackStackEntry != null) {
                  IconButton(onClick = { navCtrlr.popBackStack() }) {
                    Icon(
                      imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                      contentDescription = "Navigate back",
                    )
                  }
                }
              },
              actions = {
                if (currRoute != Route.Settings) {
                  IconButton(
                    onClick = { navCtrlr.navigate(Route.Settings) { launchSingleTop = true } },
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
                startDestination = Route.Home,
                enterTransition = { EnterTransition.None },
                exitTransition = { ExitTransition.None },
                popEnterTransition = { EnterTransition.None },
                popExitTransition = { ExitTransition.None },
                predictivePopEnterTransition = { EnterTransition.None },
                predictivePopExitTransition = { ExitTransition.None },
                sizeTransform = { null },
                modifier = Modifier.fillMaxSize(),
              ) {
                composable<Route.Home> {
                  HomeScreen(
                    onScanClick = { navCtrlr.navigate(Route.QR) { launchSingleTop = true } },
                    modifier = Modifier.fillMaxSize(),
                  )
                }
                composable<Route.Mic> {
                  MicScreen(
                    modifier = Modifier.fillMaxSize(),
                  )
                }
                composable<Route.QR> {
                  QRScreen(
                    onConnected = {
                      navCtrlr.navigate(Route.Mic) {
                        popUpTo<Route.QR> { inclusive = true }
                      }
                    },
                    modifier = Modifier.fillMaxSize(),
                  )
                }
                composable<Route.Settings> {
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
