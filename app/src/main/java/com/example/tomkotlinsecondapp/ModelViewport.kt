package com.example.tomkotlinsecondapp

import android.graphics.drawable.Icon
import android.icu.text.Transliterator
import android.view.Choreographer
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.geometry.Offset
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.android.filament.Skybox
import com.google.android.filament.Colors
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.zIndex
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.romainguy.kotlin.math.Float3
import io.github.sceneview.Scene
import io.github.sceneview.SceneView
import io.github.sceneview.math.Position
import io.github.sceneview.math.Rotation
import io.github.sceneview.math.Scale
import io.github.sceneview.node.ModelNode
import io.github.sceneview.rememberCameraManipulator
import io.github.sceneview.rememberCameraNode
import io.github.sceneview.rememberCollisionSystem
import io.github.sceneview.rememberEngine
import io.github.sceneview.rememberEnvironment
import io.github.sceneview.rememberEnvironmentLoader
import io.github.sceneview.rememberMainLightNode
import io.github.sceneview.rememberMaterialLoader
import io.github.sceneview.rememberModelLoader
//import io.github.sceneview.rememberNodes
import io.github.sceneview.rememberRenderer
import io.github.sceneview.rememberScene
import io.github.sceneview.rememberView
import com.google.android.filament.MaterialInstance
import dagger.hilt.android.AndroidEntryPoint
import io.github.sceneview.rememberModelInstance
import io.github.sceneview.safeDestroyMaterialInstance
import kotlinx.coroutines.delay
import kotlin.math.roundToInt
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun GuitarViewPort(guitarViewModel: GuitarOrder, roomViewModel: RoomViewModel)
{
    /*

    var fibonacciList = mutableListOf<Int>(0, 1)

    var fibonacciResults: MutableList<Int> = mutableListOf<Int>()

    var fibSum: Int = 0

    var upperLimit: Int = 0

    fibonacciResults.add(0)

    fibonacciResults.add(1)

    println("Please add in the upper limit for the fibonacci series.")

    upperLimit = readln().toInt()

    if(upperLimit < 0) {

        println("Less than zero, not valid.")

    }
    else if(upperLimit == 0) {

        println("Equal to zero, then Fibonacci = 0")

    }
    else {

        for(i in 0..upperLimit)
        {
            if(i > 1)
            {
                fibSum = fibonacciResults[i] + fibonacciResults[i - 1]

                fibonacciResults.add(fibSum)
            }
        }

        println("$fibSum")
    } */

    val cDataState by guitarViewModel.dataState.collectAsStateWithLifecycle()

    val fDataState by guitarViewModel.deployedState.collectAsStateWithLifecycle()

    val fetchedSpecs by roomViewModel.fetchedSpecs.collectAsStateWithLifecycle()

    val engine = rememberEngine()

    val modelLoaderDef = rememberModelLoader(engine)

    val materialLoaderDef = rememberMaterialLoader(engine)

    var isLoading by remember {mutableStateOf(true)}

    var cameraOrbitHome = Float3(0.0f, 0.0f, 1.3f)

    var cameraPosition = Float3(0.0f, 0.0f, 1.3f)

    val cameraRotation = Float3(0.0f, 0.0f, -2.6f)

    val cameraNodeDef = rememberCameraNode(engine){position = cameraPosition; rotation = cameraRotation}

    val environmentLoaderDef = rememberEnvironmentLoader(engine)

    val view = rememberView(engine)

    Box(modifier = Modifier
        .height(900.dp).width(400.dp).background(Color.White), contentAlignment = Alignment.Center,)
    {
        LaunchedEffect(cDataState.colorInput, cDataState.modelIndVal)
        {
            isLoading = true

            delay(1500L.milliseconds)

            isLoading = false
        }

        if(isLoading)
        {


            Box(modifier = Modifier.fillMaxSize().background(Color.LightGray, RoundedCornerShape(22.dp)).zIndex(1f), contentAlignment = Alignment.Center)
            {
                CircularProgressIndicator(modifier = Modifier.size(100.dp), strokeWidth = 10.dp, trackColor = Color(66, 203, 245), color = Color.White)
            }
        }

        if(fDataState.deployedState)
        {
            Box(
                modifier = Modifier.fillMaxWidth().fillMaxHeight().background(Color.Transparent)
                    .zIndex(2f)
                    .clickable(
                        interactionSource = null,
                        indication = null
                    ) { guitarViewModel.updateDataState(7, " ", 0.0) },
                contentAlignment = Alignment.Center
            )
            {}
        }

        key(cDataState.colorInput, cDataState.modelIndVal)
        {

            //roomViewModel.getParamsFromRoom(1)

            //roomViewModel.insertParamsIntoRoom(1, cDataState.colorInput, cDataState.modelIndVal)

            SceneView(
                modifier = Modifier.fillMaxSize().border(6.dp, Color.White)
                    .align(Alignment.Center),

                engine = engine,

                view = view,

                renderer = rememberRenderer(engine),

                scene = rememberScene(engine),

                materialLoader = materialLoaderDef,

                modelLoader = modelLoaderDef,

                cameraNode = cameraNodeDef
            )
            {
                when (cDataState.modelIndVal)
                {
                    "Telecaster" -> {

                        key(cDataState.colorInput, )
                        {
                            rememberModelInstance(modelLoaderDef, "tele_25_inch_body.glb")?.let { model ->

                                if(cDataState.colorInput != "Navy Blue")
                                {
                                    LaunchedEffect(cDataState.colorInput)
                                    {
                                        when (cDataState.colorInput) {

                                            "Red" -> {
                                                model.materialInstances.forEach { materialInstance ->
                                                    materialInstance.setParameter(
                                                        "baseColorFactor",
                                                        Colors.RgbaType.SRGB,
                                                        1.0f,
                                                        0.0f,
                                                        0.0f,
                                                        1.0f
                                                    )
                                                }
                                            }

                                            "White" -> {
                                                model.materialInstances.forEach { materialInstance ->
                                                    materialInstance.setParameter(
                                                        "baseColorFactor",
                                                        Colors.RgbaType.SRGB,
                                                        1.0f,
                                                        1.0f,
                                                        1.0f,
                                                        1.0f
                                                    )
                                                }
                                            }

                                            "Pine Green" -> {
                                                model.materialInstances.forEach { materialInstance ->
                                                    materialInstance.setParameter(
                                                        "baseColorFactor",
                                                        Colors.RgbaType.SRGB,
                                                        0.1098039f,
                                                        0.3411764f,
                                                        0.1529411f,
                                                        1.0f
                                                    )
                                                }
                                            }

                                            "Sky Blue" -> {
                                                model.materialInstances.forEach { materialInstance ->
                                                    materialInstance.setParameter(
                                                        "baseColorFactor",
                                                        Colors.RgbaType.SRGB,
                                                        0.2588235f,
                                                        0.8313725f,
                                                        0.9607843f,
                                                        1.0f
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                ModelNode(
                                    modelInstance = model,

                                    position = Position(0.0f, -1.0f, 0.0f),

                                    rotation = Rotation(0.0f, 0.0f, 90.0f)
                                )

                            }
                        }

                        rememberModelInstance(modelLoaderDef, "tele_25_components.glb")?.let{ model ->

                            ModelNode (
                                modelInstance = model,

                                position = Position(0.0f, -1.0f, 0.0f),

                                rotation = Rotation (0.0f, 0.0f, 90.0f)
                            )

                        }

                        rememberModelInstance(modelLoaderDef, "25_inch_neck_assembly.glb")?.let{ model ->
                            ModelNode (
                                modelInstance = model,

                                position = Position(0.0f, -1.0f, 0.0f),

                                rotation = Rotation (0.0f, 0.0f, 90.0f)
                            )
                        }

                    }

                    "Growler" -> {

                        key(cDataState.colorInput)
                        {
                            rememberModelInstance(modelLoaderDef, "growler_25_inch_body.glb")?.let { model ->

                                if(cDataState.colorInput != "Navy Blue")
                                {
                                    LaunchedEffect(cDataState.colorInput)
                                    {
                                        when (cDataState.colorInput) {

                                            "Red" -> {
                                                model.materialInstances.forEach { materialInstance ->
                                                    materialInstance.setParameter(
                                                        "baseColorFactor",
                                                        Colors.RgbaType.SRGB,
                                                        1.0f,
                                                        0.0f,
                                                        0.0f,
                                                        1.0f
                                                    )
                                                }
                                            }

                                            "White" -> {
                                                model.materialInstances.forEach { materialInstance ->
                                                    materialInstance.setParameter(
                                                        "baseColorFactor",
                                                        Colors.RgbaType.SRGB,
                                                        1.0f,
                                                        1.0f,
                                                        1.0f,
                                                        1.0f
                                                    )
                                                }
                                            }

                                            "Pine Green" -> {
                                                model.materialInstances.forEach { materialInstance ->
                                                    materialInstance.setParameter(
                                                        "baseColorFactor",
                                                        Colors.RgbaType.SRGB,
                                                        0.1098039f,
                                                        0.3411764f,
                                                        0.1529411f,
                                                        1.0f
                                                    )
                                                }
                                            }

                                            "Sky Blue" -> {
                                                model.materialInstances.forEach { materialInstance ->
                                                    materialInstance.setParameter(
                                                        "baseColorFactor",
                                                        Colors.RgbaType.SRGB,
                                                        0.2588235f,
                                                        0.8313725f,
                                                        0.9607843f,
                                                        1.0f
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                ModelNode(
                                    modelInstance = model,

                                    position = Position(0.0f, -1.0f, 0.0f),

                                    rotation = Rotation(0.0f, 0.0f, 90.0f)
                                )

                            }
                        }

                        rememberModelInstance(modelLoaderDef, "growler_25_components.glb")?.let{ model ->

                            ModelNode (
                                modelInstance = model,

                                position = Position(0.0f, -1.0f, 0.0f),

                                rotation = Rotation (0.0f, 0.0f, 90.0f)
                            )

                        }

                        rememberModelInstance(modelLoaderDef, "25_inch_neck_assembly.glb")?.let{ model ->
                            ModelNode (
                                modelInstance = model,

                                position = Position(0.0f, -1.0f, 0.0f),

                                rotation = Rotation (0.0f, 0.0f, 90.0f)
                            )
                        }
                    }
                }
            }

        }

        Column(modifier = Modifier.width(400.dp).height(900.dp).zIndex(1f)
            .border(8.dp, Color.White, RoundedCornerShape(22.dp)), verticalArrangement = Arrangement.Bottom,
            horizontalAlignment = Alignment.Start)
        {

        }

        Column(modifier = Modifier.width(400.dp).height(900.dp).zIndex(3f), verticalArrangement = Arrangement.Bottom,
            horizontalAlignment = Alignment.Start)
        {
            FABComponent(guitarViewModel = guitarViewModel, roomViewModel = roomViewModel)

            //ConfirmSection(guitarViewModel = guitarViewModel)
        }
    }

}
