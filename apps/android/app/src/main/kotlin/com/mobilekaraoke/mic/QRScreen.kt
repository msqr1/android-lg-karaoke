package com.mobilekaraoke.mic

import android.content.Context
import android.graphics.Bitmap
import android.util.Rational
import android.view.Surface
import androidx.camera.compose.CameraXViewfinder
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.core.SessionConfig
import androidx.camera.core.SurfaceRequest
import androidx.camera.core.ViewPort
import androidx.camera.core.featuregroup.GroupableFeature
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.lifecycle.awaitInstance
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.asExecutor
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.util.concurrent.Executor
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

suspend fun captureImgProxy(
  photoUseCase: ImageCapture,
  executor: Executor = Dispatchers.IO.asExecutor(),
): ImageProxy =
  suspendCancellableCoroutine { continuation ->
    photoUseCase.takePicture(
      executor,
      object : ImageCapture.OnImageCapturedCallback() {
        override fun onCaptureSuccess(imgProxy: ImageProxy) {
          if (continuation.isActive) {
            continuation.resume(imgProxy)
          } else {
            imgProxy.close()
          }
        }

        override fun onError(exception: ImageCaptureException) {
          if (continuation.isActive) {
            continuation.resumeWithException(exception)
          }
        }
      },
    )
  }

class QRViewModel : ViewModel() {
  private val _surfaceReqs = MutableStateFlow<SurfaceRequest?>(null)
  val surfaceReqs: StateFlow<SurfaceRequest?> = _surfaceReqs.asStateFlow()

  private val photoUseCase =
    ImageCapture
      .Builder()
      .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
      .build()

  private val sessionCfg =
    SessionConfig(
      useCases =
        listOf(
          Preview.Builder().build().apply {
            setSurfaceProvider { newSurfaceReq ->
              _surfaceReqs.value = newSurfaceReq
            }
          },
          photoUseCase,
        ),
      viewPort =
        ViewPort
          .Builder(
            Rational(1, 1),
            Surface.ROTATION_0,
          ).setScaleType(ViewPort.FILL_CENTER)
          .build(),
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

  private val scanner =
    lazy {
      BarcodeScanning.getClient(
        BarcodeScannerOptions
          .Builder()
          .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
          .build(),
      )
    }

  private val _status = MutableStateFlow("")
  val status: StateFlow<String> = _status.asStateFlow()

  private val _processing = MutableStateFlow(false)
  val processing: StateFlow<Boolean> = _processing.asStateFlow()

  fun takeAndProcessPhoto(onConnected: () -> Unit) {
    if (_processing.value) return
    _processing.value = true
    _status.value = "Processing..."

    viewModelScope.launch {
      try {
        val imgProxy = captureImgProxy(photoUseCase)
        val (bitmap, rotation) =
          try {
            withContext(Dispatchers.Default) {
              val full = imgProxy.toBitmap()
              val cropRect = imgProxy.cropRect
              val cropped =
                Bitmap.createBitmap(
                  full,
                  cropRect.left,
                  cropRect.top,
                  cropRect.width(),
                  cropRect.height(),
                )
              if (cropped !== full) {
                full.recycle()
              }
              cropped to imgProxy.imageInfo.rotationDegrees
            }
          } finally {
            imgProxy.close()
          }

        try {
          val qrCodes = scanner.value.process(InputImage.fromBitmap(bitmap, rotation)).await()
          if (qrCodes.isEmpty()) {
            _status.value = "No QR code found. Please retry."
            return@launch
          }
          if (qrCodes.size > 1) {
            _status.value = "Multiple QR codes detected. Please retry."
            return@launch
          }
          val bytes =
            qrCodes[0].rawBytes ?: run {
              _status.value = "Unable to read QR code. Please retry."
              return@launch
            }
          // try_connect
          _status.value = ""
          onConnected()
        } finally {
          bitmap.recycle()
        }
      } catch (e: ImageCaptureException) {
        _status.value = "${e.message ?: "Capture failed."} Please retry."
      } catch (e: Exception) {
        _status.value = "${e.message ?: "QR scan failed."} Please retry."
      } finally {
        _processing.value = false
      }
    }
  }

  override fun onCleared() {
    super.onCleared()
    if (scanner.isInitialized()) {
      scanner.value.close()
    }
  }
}

@Composable
fun QRScreen(
  v: QRViewModel = viewModel(),
  onConnected: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val surfaceRequest by v.surfaceReqs.collectAsStateWithLifecycle()
  val status by v.status.collectAsStateWithLifecycle()
  val processing by v.processing.collectAsStateWithLifecycle()
  val lifecycleOwner = LocalLifecycleOwner.current
  val ctx = LocalContext.current

  LaunchedEffect(lifecycleOwner) {
    v.bindToCam(ctx.applicationContext, lifecycleOwner)
  }

  Column(
    modifier,
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Box(
      modifier =
        Modifier
          .fillMaxWidth()
          .aspectRatio(1f)
          .background(MaterialTheme.colorScheme.surfaceContainerHighest),
    ) {
      surfaceRequest?.let { req ->
        CameraXViewfinder(
          contentScale = ContentScale.Fit,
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
        status,
        textAlign = TextAlign.Center,
      )
    }
    BoxWithConstraints(
      modifier = Modifier.fillMaxWidth().weight(1f),
      contentAlignment = Alignment.Center,
    ) {
      ShutterButton(
        size =
          lerpClampDp(
            value = minOf(maxWidth, maxHeight),
            outMin = 67.dp,
            outMax = 77.dp,
            inMin = 120.dp,
            inMax = 240.dp,
          ),
        enabled = !processing,
        onClick = {
          (v::takeAndProcessPhoto)(onConnected)
        },
      )
    }
  }
}
