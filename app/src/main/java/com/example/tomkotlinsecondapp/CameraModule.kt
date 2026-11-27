package com.example.tomkotlinsecondapp

import android.Manifest
import android.content.pm.PackageManager
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.compose.CameraXViewfinder
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.core.ImageCapture
import androidx.camera.core.SurfaceRequest
import androidx.camera.view.PreviewView
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.zIndex
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner

@Composable
fun CameraComponent(
    cameraSelector: CameraSelector = CameraSelector.DEFAULT_BACK_CAMERA
)
{
    val context = LocalContext.current

    val lifecycleOwner = LocalLifecycleOwner.current

    var surfaceRequest by remember { mutableStateOf<SurfaceRequest?>(null) }

    LaunchedEffect(cameraSelector)
    {
        val cameraProvider = ProcessCameraProvider.getInstance(context).get()

        val preview = Preview.Builder().build().apply {
            setSurfaceProvider {
                request -> surfaceRequest = request
            }
        }

        try
        {
            cameraProvider.unbindAll()
            cameraProvider.bindToLifecycle(
                lifecycleOwner,
                cameraSelector,
                preview
            )
        }
        catch(e: Exception)
        {
            Log.d("CameraPreview", "There was an error with the camera.")
        }

    }

    surfaceRequest?.let { request -> CameraXViewfinder(request, modifier = Modifier.fillMaxSize().zIndex(4f))}
}

@Composable fun CameraPreview()
{
    val context = LocalContext.current

    var hasCameraPermission by remember{mutableStateOf(ContextCompat.checkSelfPermission(context,
        Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED)}

    val launcher = rememberLauncherForActivityResult(contract = ActivityResultContracts.RequestPermission()) {
        granted -> hasCameraPermission = granted
    }

    LaunchedEffect(Unit)
    {
        if(!hasCameraPermission)
        {
            launcher.launch(Manifest.permission.CAMERA)
        }
    }

    if(hasCameraPermission)
    {
        CameraComponent()
    }
    else
    {
        Log.d("CameraPreview()", "Camera doesn't have permission, crap!")
    }
}