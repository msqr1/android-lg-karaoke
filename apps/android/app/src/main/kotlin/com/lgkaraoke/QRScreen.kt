package com.lgkaraoke

import androidx.camera.compose.*
import androidx.camera.core.*
import androidx.camera.core.resolutionselector.*
import androidx.camera.lifecycle.*
import androidx.compose.foundation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.foundation.gestures.*
import androidx.compose.foundation.interaction.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.layout.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.platform.*
import androidx.compose.ui.text.style.*
import androidx.compose.ui.unit.*
import androidx.compose.ui.util.*
import androidx.compose.animation.core.*
import androidx.compose.ui.input.pointer.*
import androidx.lifecycle.*
import androidx.lifecycle.compose.*
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import java.util.*
import android.content.*

@Composable
fun ShutterButton(
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  ringColor: Color = MaterialTheme.colorScheme.primary,
  innerColor: Color = MaterialTheme.colorScheme.primary,
  size: Dp = 75.dp,
  ringWidthFrac: Float = 0.066f,
  gapFrac: Float = 0.04f,
) {
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()

  val innerScale by animateFloatAsState(
    targetValue = if (isPressed) (1f - 2f * (ringWidthFrac + gapFrac)) else 1f,
    animationSpec = spring(
      dampingRatio = Spring.DampingRatioLowBouncy,
      stiffness = Spring.StiffnessHigh,
    ),
    label = "shutterInnerScale",
  )

  val effectiveRing = if (enabled) ringColor else ringColor.copy(alpha = 0.38f)
  val effectiveInner = if (enabled) innerColor else innerColor.copy(alpha = 0.38f)

  Box(
    modifier = modifier
      .size(size)
      .clip(CircleShape)
      .border(width = 5.dp, color = effectiveRing, shape = CircleShape)
      .clickable(
        enabled = enabled,
        interactionSource = interactionSource,
        indication = null, // keeps the clean inner-shrink feel without extra ripple clutter
        onClick = onClick,
      ),
    contentAlignment = Alignment.Center,
  ) {
    Box(
      modifier = Modifier
        .fillMaxSize()
        .scale(innerScale)
        .clip(CircleShape)
        .background(effectiveInner)
    )
  }
}

class QRViewModel : ViewModel() {
  private val _surfaceReqs = MutableStateFlow<SurfaceRequest?>(null)
  val surfaceReqs: StateFlow<SurfaceRequest?> = _surfaceReqs.asStateFlow()
  private val photoUseCase = ImageCapture.Builder().build()
  private val useCases = listOf(
    Preview.Builder().build() {
      setSurfaceProvider { newSurfaceRequest ->
        _surfaceReqs.value = newSurfaceRequest
      }
    },
    photoUseCase
  )

  suspend fun bindToCam(
    ctx: Context,
    lifecycleOwner: LifecycleOwner,
  ) {
    val camProvider = ProcessCameraProvider.awaitInstance(ctx)
    val sessionConfig = SessionConfig(
      useCases = useCases,
      preferredFeatureGroup = listOf(
        GroupableFeature.PREVIEW_STABILIZATION,
        GroupableFeature.FPS_60
      )
    )

    // Suspend until canceled so the camera stays bound while the screen
    // stays active; LaunchedEffect cancels on disposal and unbinds.
    try {
      camProvider.bindToLifecycle(
        lifecycleOwner,
        CameraSelector.DEFAULT_BACK_CAMERA,
        sessionConfig,
      )
      awaitCancellation()
    } finally {
      camProvider.unbind(sessionConfig)
    }
  }

  fun takeAndProcessPhoto() {

  }
}


@Composable
fun QRScreen(v: QRViewModel, modifier: Modifier = Modifier) {
  val surfaceRequest by v.surfaceReqs.collectAsStateWithLifecycle()
  val lifecycleOwner = LocalLifecycleOwner.current
  val ctx = LocalContext.current
  LaunchedEffect(lifecycleOwner) {
    v.bindToCam(ctx.applicationContext, lifecycleOwner)
  }
  Column(
    modifier,
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Box(modifier = Modifier.fillMaxWidth().aspectRatio(1f)) {
      surfaceRequest?.let { req ->
        CameraXViewfinder(
          contentScale = ContentScale.Crop,
          isTapToFocusEnabled = true,
          isPinchToZoomEnabled = true,
          surfaceRequest = req,
          modifier = Modifier.fillMaxSize()
        )
      }
    }
    Box(
      modifier = Modifier.fillMaxWidth().weight(1f),
      contentAlignment = Alignment.Center,
    ) {
      Text(
        text = "Scanned status",
        textAlign = TextAlign.Center,
      )
    }
    BoxWithConstraints(
      modifier = Modifier.fillMaxWidth().weight(1f),
      contentAlignment = Alignment.Center,
    ) {
      ShutterButton(
        size = lerpClampDp(maxHeight, 60.dp, 75.dp),
        onClick = {},
      )
    }
  }
}
