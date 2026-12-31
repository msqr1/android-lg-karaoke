package com.mobilekaraoke.mic

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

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
  val useDarkTheme =
    when (theme) {
      Theme.SYSTEM -> isSystemInDarkTheme()
      Theme.LIGHT -> false
      Theme.DARK -> true
    }

  val colorScheme =
    if (useDarkTheme) {
      darkColorScheme()
    } else {
      lightColorScheme()
    }

  MaterialTheme(
    colorScheme = colorScheme,
    content = content,
  )
}
