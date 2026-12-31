package com.lgphonemic

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Matrix
import android.os.Handler
import android.os.Looper
import androidx.camera.compose.CameraXViewfinder
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.core.SessionConfig
import androidx.camera.core.SurfaceRequest
import androidx.camera.core.featuregroup.GroupableFeature
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.lifecycle.awaitInstance
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.Executors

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

class QRViewModel(
  private val onScanned: (List<String>) -> Unit,
) : ViewModel() {
  private val _surfaceReqs = MutableStateFlow<SurfaceRequest?>(null)
  val surfaceReqs: StateFlow<SurfaceRequest?> = _surfaceReqs.asStateFlow()

  private val _frozenPhoto = MutableStateFlow<Bitmap?>(null)
  val frozenPhoto: StateFlow<Bitmap?> = _frozenPhoto.asStateFlow()

  private val _status = MutableStateFlow("")
  val status: StateFlow<String> = _status.asStateFlow()

  private val _isProcessing = MutableStateFlow(false)
  val isProcessing: StateFlow<Boolean> = _isProcessing.asStateFlow()

  private var hasSucceeded = false

  private val photoUseCase =
    ImageCapture
      .Builder()
      .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
      .build()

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

  private val scanner =
    BarcodeScanning.getClient(
      BarcodeScannerOptions
        .Builder()
        .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
        .build(),
    )

  private val captureExecutor = Executors.newSingleThreadExecutor()
  private val mainHandler = Handler(Looper.getMainLooper())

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

  fun takeAndProcessPhoto() {
    if (_isProcessing.value || hasSucceeded) return
    _isProcessing.value = true
    _status.value = ""

    photoUseCase.takePicture(
      captureExecutor,
      object : ImageCapture.OnImageCapturedCallback() {
        override fun onCaptureSuccess(imageProxy: ImageProxy) {
          val bitmap =
            try {
              val rotation = imageProxy.imageInfo.rotationDegrees
              val raw = imageProxy.toBitmap()
              rotateBitmap(raw, rotation)
            } catch (e: Exception) {
              _status.value = "${e.message ?: "Photo decoding failed"}. Please retry."
              _isProcessing.value = false
              return
            } finally {
              imageProxy.close()
            }

          _frozenPhoto.value = bitmap

          scanner
            .process(InputImage.fromBitmap(bitmap, 0))
            .addOnSuccessListener { barcodes ->
              val values = barcodes.mapNotNull { it.rawValue }
              if (values.isEmpty()) {
                _status.value = "No QR code found. Please retry."
              } else if (!hasSucceeded) {
                hasSucceeded = true
                mainHandler.post { onScanned(values) }
              }
            }.addOnFailureListener { e ->
              _status.value = "${e.message ?: "Barcode scan failed"}. Please retry."
            }.addOnCompleteListener {
              _frozenPhoto.value = null
              _isProcessing.value = false
            }
        }

        override fun onError(exception: ImageCaptureException) {
          _status.value = "${exception.message ?: "Capture failed"}. Please retry."
          _frozenPhoto.value = null
          _isProcessing.value = false
        }
      },
    )
  }

  private fun rotateBitmap(
    bitmap: Bitmap,
    degrees: Int,
  ): Bitmap {
    if (degrees % 360 == 0) return bitmap
    val matrix = Matrix().apply { postRotate(degrees.toFloat()) }
    return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
  }

  override fun onCleared() {
    super.onCleared()
    scanner.close()
    captureExecutor.shutdown()
  }

  class Factory(
    private val onScanned: (List<String>) -> Unit,
  ) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
      require(modelClass.isAssignableFrom(QRViewModel::class.java))
      return QRViewModel(onScanned) as T
    }
  }
}

@Composable
fun QRScreen(
  v: QRViewModel,
  modifier: Modifier = Modifier,
) {
  val surfaceRequest by v.surfaceReqs.collectAsStateWithLifecycle()
  val frozenPhoto by v.frozenPhoto.collectAsStateWithLifecycle()
  val status by v.status.collectAsStateWithLifecycle()
  val isProcessing by v.isProcessing.collectAsStateWithLifecycle()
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
      frozenPhoto?.let { photo ->
        Image(
          bitmap = photo.asImageBitmap(),
          contentDescription = "Captured frame while scanning QR code",
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
        )
      }
    }
    Box(
      modifier = Modifier.fillMaxWidth().weight(1f),
      contentAlignment = Alignment.Center,
    ) {
      Text(
        text = status,
        textAlign = TextAlign.Center,
      )
    }
    BoxWithConstraints(
      modifier = Modifier.fillMaxWidth().weight(1f),
      contentAlignment = Alignment.Center,
    ) {
      ShutterButton(
        size = lerpClampDp(maxHeight, 70.dp, 80.dp),
        enabled = !isProcessing,
        onClick = v::takeAndProcessPhoto,
      )
    }
  }
}
