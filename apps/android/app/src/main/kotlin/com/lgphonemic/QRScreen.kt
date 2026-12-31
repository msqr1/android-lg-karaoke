package com.lgphonemic

import android.content.Context
import androidx.camera.compose.CameraXViewfinder
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.Preview
import androidx.camera.core.SessionConfig
import androidx.camera.core.SurfaceRequest
import androidx.camera.core.featuregroup.GroupableFeature
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.lifecycle.awaitInstance
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

@Composable
fun ShutterButton(
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  ringColor: Color = MaterialTheme.colorScheme.primary,
  innerColor: Color = MaterialTheme.colorScheme.primary,
  size: Dp = 75.dp,
  ringWidthFrac: Float = 0.1f,
  gapFrac: Float = 0.04f,
) {
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()

  val innerScale by animateFloatAsState(
    targetValue = if (isPressed) (1f - 2f * (ringWidthFrac + gapFrac)) else 1f,
    animationSpec =
      spring(
        dampingRatio = Spring.DampingRatioLowBouncy,
        stiffness = Spring.StiffnessMedium,
      ),
    label = "shutterInnerScale",
  )

  val effectiveRing = if (enabled) ringColor else ringColor.copy(alpha = 0.38f)
  val effectiveInner = if (enabled) innerColor else innerColor.copy(alpha = 0.38f)

  Box(
    modifier =
      modifier
        .size(size)
        .clip(CircleShape)
        .border(width = 5.dp, color = effectiveRing, shape = CircleShape)
        .clickable(
          enabled = enabled,
          interactionSource = interactionSource,
          indication = null,
          onClick = onClick,
        ),
    contentAlignment = Alignment.Center,
  ) {
    Box(
      modifier =
        Modifier
          .fillMaxSize()
          .scale(innerScale)
          .clip(CircleShape)
          .background(effectiveInner),
    )
  }
}

class QRViewModel : ViewModel() {
  private val _surfaceReqs = MutableStateFlow<SurfaceRequest?>(null)
  val surfaceReqs: StateFlow<SurfaceRequest?> = _surfaceReqs.asStateFlow()
  private val photoUseCase = ImageCapture.Builder().build()
  val sessionCfg =
    SessionConfig(
      useCases =
        listOf(
          Preview.Builder().build().apply {
            setSurfaceProvider { newSurfaceRequest ->
              _surfaceReqs.value = newSurfaceRequest
            }
          },
          photoUseCase,
        ),
      preferredFeatureGroup =
        listOf(
          GroupableFeature.PREVIEW_STABILIZATION,
          GroupableFeature.FPS_60,
        ),
    )

  suspend fun bindToCam(
    ctx: Context,
    lifecycleOwner: LifecycleOwner,
  ) {
    val camProvider = ProcessCameraProvider.awaitInstance(ctx)
    try {
      camProvider.bindToLifecycle(
        lifecycleOwner,
        CameraSelector.DEFAULT_BACK_CAMERA,
        sessionCfg,
      )
      awaitCancellation()
    } finally {
      camProvider.unbind(sessionCfg)
    }
  }

  fun takeAndProcessPhoto() {}
}

@Composable
fun QRScreen(
  v: QRViewModel,
  modifier: Modifier = Modifier,
) {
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
          modifier = Modifier.fillMaxSize(),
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
        size = lerpClampDp(maxHeight, 65.dp, 80.dp),
        onClick = {},
      )
    }
  }
}
