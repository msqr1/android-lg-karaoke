package com.lgkaraoke

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.activity.compose.BackHandler
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class QRViewModel : ViewModel() {
}

@Composable
fun QRScreen(v: QRViewModel, modifier: Modifier = Modifier) {
  Column(
    modifier,
  ) {

  }
}
