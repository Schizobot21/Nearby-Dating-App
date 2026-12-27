package com.example.ui.components

import android.util.Log
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner

private const val TAG = "LiveCameraPreview"

/**
 * Live CameraX preview for Go Live Studio and active broadcasts.
 * Automatically falls back between front and back cameras if only one sensor exists.
 */
@Composable
fun LiveCameraPreview(
    useFrontCamera: Boolean,
    modifier: Modifier = Modifier,
    onCameraError: ((String) -> Unit)? = null
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val previewView = remember {
        PreviewView(context).apply {
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
    }
    var cameraProvider by remember { mutableStateOf<ProcessCameraProvider?>(null) }

    DisposableEffect(context) {
        val future = ProcessCameraProvider.getInstance(context)
        val executor = ContextCompat.getMainExecutor(context)
        val listener = Runnable {
            runCatching {
                cameraProvider = future.get()
            }.onFailure { err ->
                Log.e(TAG, "Failed to get CameraProvider", err)
                onCameraError?.invoke("Camera unavailable on this device.")
            }
        }
        future.addListener(listener, executor)

        onDispose {
            runCatching {
                cameraProvider?.unbindAll()
            }
        }
    }

    LaunchedEffect(cameraProvider, useFrontCamera, lifecycleOwner) {
        val provider = cameraProvider ?: return@LaunchedEffect
        val preferred = if (useFrontCamera) {
            CameraSelector.DEFAULT_FRONT_CAMERA
        } else {
            CameraSelector.DEFAULT_BACK_CAMERA
        }
        val fallback = if (useFrontCamera) {
            CameraSelector.DEFAULT_BACK_CAMERA
        } else {
            CameraSelector.DEFAULT_FRONT_CAMERA
        }

        val selector = when {
            runCatching { provider.hasCamera(preferred) }.getOrDefault(false) -> preferred
            runCatching { provider.hasCamera(fallback) }.getOrDefault(false) -> fallback
            else -> {
                onCameraError?.invoke("No camera sensor detected on this device.")
                return@LaunchedEffect
            }
        }

        runCatching {
            provider.unbindAll()
            val preview = Preview.Builder().build().also {
                it.surfaceProvider = previewView.surfaceProvider
            }
            provider.bindToLifecycle(lifecycleOwner, selector, preview)
        }.onFailure { err ->
            Log.e(TAG, "Failed to bind camera preview", err)
            onCameraError?.invoke("Could not start camera preview.")
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        AndroidView(
            factory = { previewView },
            modifier = Modifier.fillMaxSize()
        )
    }
}
