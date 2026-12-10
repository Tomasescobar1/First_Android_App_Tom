package com.example.tomkotlinsecondapp

import android.Manifest
import android.content.Context
import android.net.Uri
import android.content.pm.PackageManager
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.compose.CameraXViewfinder
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.SurfaceRequest
import androidx.camera.view.PreviewView
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

var photoName: String = ""
@Composable
fun CameraComponent(
    cameraSelector: CameraSelector = CameraSelector.DEFAULT_BACK_CAMERA, onPhotoSaved: (File) -> Unit
)
{
    val context = LocalContext.current

    val lifecycleOwner = LocalLifecycleOwner.current

    var surfaceRequest by remember { mutableStateOf<SurfaceRequest?>(null) }

    val imageCapture = remember { ImageCapture.Builder().setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY).build() }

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
                preview,
                imageCapture
            )
        }
        catch(e: Exception)
        {
            Log.d("CameraPreview", "There was an error with the camera.")
        }

    }

    Box(modifier = Modifier.fillMaxSize().zIndex(4f), contentAlignment = Alignment.BottomCenter)
    {
        surfaceRequest?.let { request ->
            CameraXViewfinder(
                request
            )
        }
        Box(modifier = Modifier.zIndex(5f).fillMaxWidth().height(300.dp), contentAlignment = Alignment.TopCenter)
        {
            Column(modifier = Modifier.fillMaxHeight(), verticalArrangement = Arrangement.Top, horizontalAlignment = Alignment.CenterHorizontally)
            {
                Box(
                    modifier = Modifier.zIndex(5f).width(200.dp).height(80.dp)
                        .background(Color(66, 203, 245), RoundedCornerShape(16.dp))
                        .border(4.dp, Color.Black, RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center
                )
                {
                    TextButton(
                        onClick = {
                            capturePhotoToFile(
                                context = context,
                                imageCapture = imageCapture,
                                onSaved = onPhotoSaved
                            )
                        },
                        modifier = Modifier.background(
                            Color.White,
                            RoundedCornerShape(12.dp)
                        )
                            .width(150.dp)
                    ) {
                        Text(
                            text = "Take photo",
                            color = Color.Black,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Box(modifier = Modifier.height(60.dp))

                Box(
                    modifier = Modifier.zIndex(5f).width(200.dp).height(80.dp)
                        .background(Color(66, 203, 245), RoundedCornerShape(16.dp))
                        .border(4.dp, Color.Black, RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center
                )
                {
                    TextButton(
                        onClick = {},
                        modifier = Modifier.background(
                            Color.White,
                            RoundedCornerShape(12.dp)
                        )
                            .width(150.dp)
                    ) {
                        Text(
                            text = "Find photo",
                            color = Color.Black,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

private fun capturePhotoToFile(context: Context, imageCapture: ImageCapture, onSaved: (File) -> Unit)
{
    val photoFile = File(context.cacheDir, "IMG_${System.currentTimeMillis()}.jpg")

    photoName = photoFile.name.toString()

    val outPutOptions = ImageCapture.OutputFileOptions.Builder(photoFile).build()

    val mainExecutor = ContextCompat.getMainExecutor(context)

    imageCapture.takePicture(
        outPutOptions,
        mainExecutor,
        object: ImageCapture.OnImageSavedCallback {
            override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults){
                onSaved(photoFile)
                Log.e("Photo child:", photoFile.name.toString())

            }
            override fun onError(exception: ImageCaptureException){
                Log.e("CameraCapture", "Failed to capture, crap", exception)
            }
        })
}

suspend fun findPhotoByName(context: Context, fileName: String): Uri? = withContext(Dispatchers.IO)
{
    val file = File(context.cacheDir, fileName)

    if(file.exists() && file.length() > 0L)
    {
        Uri.fromFile(file)
    }
    else
    {
        null
    }
}

@Composable fun CameraView()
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
        CameraComponent(
            onPhotoSaved = {}
        )
    }
    else
    {
        Log.d("CameraPreview()", "Camera doesn't have permission, crap!")
    }
}