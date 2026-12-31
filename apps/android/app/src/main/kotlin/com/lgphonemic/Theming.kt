package com.lgphonemic

import androidx.compose.material3.*
import androidx.compose.foundation.*
import androidx.compose.runtime.*

enum class Theme {
  SYSTEM,
  LIGHT,
  DARK,
}

@Composable
fun Themed(
  theme: Theme = Theme.SYSTEM,
  content: @Composable () -> Unit,
) {
  val useDarkTheme = when (theme) {
    Theme.SYSTEM -> isSystemInDarkTheme()
    Theme.LIGHT -> false
    Theme.DARK -> true
  }

  val colorScheme = if (useDarkTheme) {
    darkColorScheme()
  } else {
    lightColorScheme()
  }

  MaterialTheme(
    colorScheme = colorScheme,
    content = content
  )
}
