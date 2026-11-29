package com.jaylizapp.hexkey.ui

import android.graphics.Bitmap
import android.graphics.Matrix
import android.graphics.Color as AndroidColor
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlinx.coroutines.launch
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    currentHex: String,
    tolerance: Float,
    goldBrightness: Float,
    outputMode: Int,
    effectMode: Int,
    effectEnabled: Boolean,
    lensFacing: Int,
    onToleranceChanged: (Float) -> Unit,
    onBrightnessChanged: (Float) -> Unit,
    onToggleEffect: () -> Unit,
    onToggleOutput: () -> Unit,
    onToggleEffectMode: () -> Unit,
    onSwitchCamera: () -> Unit,
    onApplyHex: (String) -> Unit,
    onSampleTap: (Float, Float) -> Unit,
    processBitmap: (Bitmap) -> Unit
) {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    var hexInput by remember { mutableStateOf(currentHex) }
    var originalImageBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var selectedImageBitmap by remember { mutableStateOf<Bitmap?>(null) }
    val context = LocalContext.current

    // Live re-apply shader when parameters or original image change
    LaunchedEffect(currentHex, tolerance, goldBrightness, outputMode, effectMode, effectEnabled, originalImageBitmap) {
        originalImageBitmap?.let { orig ->
            val mutableBmp = orig.copy(Bitmap.Config.ARGB_8888, true)
            processBitmap(mutableBmp)
            selectedImageBitmap = mutableBmp
        }
    }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            val bitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                ImageDecoder.decodeBitmap(ImageDecoder.createSource(context.contentResolver, it))
            } else {
                @Suppress("DEPRECATION")
                android.provider.MediaStore.Images.Media.getBitmap(context.contentResolver, it)
            }
            originalImageBitmap = bitmap
            val mutableBitmap = bitmap.copy(Bitmap.Config.ARGB_8888, true)
            processBitmap(mutableBitmap)
            selectedImageBitmap = mutableBitmap
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = Color(0xFF181818),
                drawerContentColor = Color.White
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Icono",
                            tint = Color(0xFFFFF3A8),
                            modifier = Modifier.size(24.dp)
                        )
                        Text(
                            text = "HEXKEY",
                            style = TextStyle(
                                brush = GoldGradientBrush,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 20.sp
                            )
                        )
                    }

                    HorizontalDivider(color = Color(0xFF332714))

                    GoldButton(
                        text = if (effectEnabled) "Efecto: ON" else "Efecto: OFF",
                        onClick = onToggleEffect
                    )

                    GoldButton(
                        text = if (outputMode == 0) "Salida: GOLD" else "Salida: CROMA",
                        onClick = {
                            onToggleOutput()
                            if (outputMode == 0) {
                                imagePickerLauncher.launch("image/*")
                            }
                        }
                    )

                    GoldButton(
                        text = "Añadir Imagen (Croma)",
                        onClick = { imagePickerLauncher.launch("image/*") }
                    )

                    GoldButton(
                        text = if (effectMode == 1) "Modo: ÁTOMO" else "Modo: ONDA",
                        onClick = onToggleEffectMode
                    )

                    GoldButton(
                        text = "Cambiar Cámara",
                        onClick = {
                            originalImageBitmap = null
                            selectedImageBitmap = null
                            onSwitchCamera()
                        }
                    )

                    HorizontalDivider(color = Color(0xFF332714))

                    Text(text = "Color Hexadecimal Objetivo", color = Color(0xFFFFF3A8), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(Color.parseSafe(currentHex))
                                .border(1.dp, Color.White, CircleShape)
                        )
                        OutlinedTextField(
                            value = hexInput,
                            onValueChange = { hexInput = it },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            textStyle = LocalTextStyle.current.copy(fontFamily = FontFamily.Monospace, color = Color(0xFFFFF3A8))
                        )
                        Button(
                            onClick = { onApplyHex(hexInput) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC29B47))
                        ) {
                            Text("Aplicar", color = Color.Black, fontWeight = FontWeight.Bold)
                        }
                    }

                    HorizontalDivider(color = Color(0xFF332714))

                    Text(text = "Tolerancia: ${String.format(Locale.US, "%.2f", tolerance)}", color = Color.White, fontSize = 13.sp)
                    Slider(
                        value = tolerance,
                        onValueChange = onToleranceChanged,
                        valueRange = 0.05f..1.50f,
                        colors = SliderDefaults.colors(thumbColor = Color(0xFFFFF3A8), activeTrackColor = Color(0xFFC29B47))
                    )

                    Text(text = "Brillo Oro: ${String.format(Locale.US, "%.2f", goldBrightness)}", color = Color.White, fontSize = 13.sp)
                    Slider(
                        value = goldBrightness,
                        onValueChange = onBrightnessChanged,
                        valueRange = 0.10f..3.00f,
                        colors = SliderDefaults.colors(thumbColor = Color(0xFFFFF3A8), activeTrackColor = Color(0xFFC29B47))
                    )
                }
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = "Icono",
                                tint = Color(0xFFFFF3A8),
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "HEXKEY",
                                style = TextStyle(
                                    brush = GoldGradientBrush,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp
                                )
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, contentDescription = "Menú", tint = Color(0xFFFFF3A8))
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF141416))
                )
            },
            containerColor = Color(0xFF121212)
        ) { padding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                if (selectedImageBitmap != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            bitmap = selectedImageBitmap!!.asImageBitmap(),
                            contentDescription = "Imagen procesada",
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(8.dp)
                        )
                        Button(
                            onClick = {
                                originalImageBitmap = null
                                selectedImageBitmap = null
                            },
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC29B47))
                        ) {
                            Text("Volver a Cámara", color = Color.Black, fontWeight = FontWeight.Bold)
                        }
                    }
                } else {
                    RealTimeCameraShaderView(
                        lensFacing = lensFacing,
                        processBitmap = processBitmap,
                        onSampleTap = onSampleTap
                    )
                }

                Card(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(16.dp)
                        .fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xCC181818)),
                    border = BorderStroke(1.dp, Color(0xFF8C6221))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "Hex Objetivo: $currentHex",
                            color = Color(0xFFFFF3A8),
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "Tol: ${String.format(Locale.US, "%.2f", tolerance)} | Brillo: ${String.format(Locale.US, "%.2f", goldBrightness)} | Salida: ${if (outputMode == 0) "GOLD" else "CROMA"}",
                            color = Color.LightGray,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RealTimeCameraShaderView(
    lensFacing: Int,
    processBitmap: (Bitmap) -> Unit,
    onSampleTap: (Float, Float) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var processedBitmap by remember { mutableStateOf<Bitmap?>(null) }

    DisposableEffect(lensFacing) {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
        val cameraProvider = cameraProviderFuture.get()

        val imageAnalysis = ImageAnalysis.Builder()
            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
            .setOutputImageFormat(ImageAnalysis.OUTPUT_IMAGE_FORMAT_RGBA_8888)
            .build()

        imageAnalysis.setAnalyzer(ContextCompat.getMainExecutor(context)) { imageProxy ->
            val bitmap = imageProxy.toBitmap()
            if (bitmap != null) {
                val rotationDegrees = imageProxy.imageInfo.rotationDegrees.toFloat()
                val matrix = Matrix()
                if (rotationDegrees != 0f) {
                    matrix.postRotate(rotationDegrees)
                }
                if (lensFacing == CameraSelector.LENS_FACING_FRONT) {
                    matrix.postScale(-1f, 1f, bitmap.width / 2f, bitmap.height / 2f)
                }
                val rotatedBmp = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
                val mutableBmp = rotatedBmp.copy(Bitmap.Config.ARGB_8888, true)

                processBitmap(mutableBmp)
                processedBitmap = mutableBmp
            }
            imageProxy.close()
        }

        val cameraSelector = CameraSelector.Builder().requireLensFacing(lensFacing).build()

        try {
            cameraProvider.unbindAll()
            cameraProvider.bindToLifecycle(
                lifecycleOwner,
                cameraSelector,
                imageAnalysis
            )
        } catch (e: Exception) {
            e.printStackTrace()
        }

        onDispose {
            cameraProvider.unbindAll()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    onSampleTap(offset.x, offset.y)
                }
            },
        contentAlignment = Alignment.Center
    ) {
        if (processedBitmap != null) {
            Image(
                bitmap = processedBitmap!!.asImageBitmap(),
                contentDescription = "Real-time Shader Camera",
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Color(0xFFC29B47))
            }
        }
    }
}

@Composable
fun GoldButton(text: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(brush = GoldGradientBrush)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = Color(0xFF121212),
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp
        )
    }
}

fun Color.Companion.parseSafe(colorString: String): Color {
    return try {
        Color(AndroidColor.parseColor(colorString))
    } catch (_: Exception) {
        Color.White
    }
}
