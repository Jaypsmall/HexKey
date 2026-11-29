package com.jaylizapp.hexkey

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.view.PreviewView
import androidx.compose.runtime.*
import androidx.core.content.ContextCompat
import com.jaylizapp.hexkey.engine.HexKeyEngine
import com.jaylizapp.hexkey.ui.HexKeyTheme
import com.jaylizapp.hexkey.ui.MainScreen
import java.util.Locale

class MainActivity : ComponentActivity() {

    private var currentHex by mutableStateOf("#C29B47")
    private var tolerance by mutableStateOf(0.30f)
    private var goldBrightness by mutableStateOf(1.00f)
    private var outputMode by mutableStateOf(0) // 0 = GOLD, 1 = CROMA
    private var effectMode by mutableStateOf(1) // 0 = ONDA, 1 = ATOMO
    private var effectEnabled by mutableStateOf(true)
    private var lensFacing by mutableStateOf(CameraSelector.LENS_FACING_BACK)

    private var previewViewRef: PreviewView? = null

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (!isGranted) {
            Toast.makeText(this, "Permiso de cámara requerido.", Toast.LENGTH_LONG).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            requestPermissionLauncher.launch(Manifest.permission.CAMERA)
        }

        syncEngine()

        setContent {
            HexKeyTheme {
                MainScreen(
                    currentHex = currentHex,
                    tolerance = tolerance,
                    goldBrightness = goldBrightness,
                    outputMode = outputMode,
                    effectMode = effectMode,
                    effectEnabled = effectEnabled,
                    onToleranceChanged = { tolerance = it; syncEngine() },
                    onBrightnessChanged = { goldBrightness = it; syncEngine() },
                    onToggleEffect = { effectEnabled = !effectEnabled; syncEngine() },
                    onToggleOutput = { outputMode = if (outputMode == 0) 1 else 0; syncEngine() },
                    onToggleEffectMode = { effectMode = if (effectMode == 0) 1 else 0; syncEngine() },
                    onSwitchCamera = { lensFacing = if (lensFacing == CameraSelector.LENS_FACING_BACK) CameraSelector.LENS_FACING_FRONT else CameraSelector.LENS_FACING_BACK },
                    onApplyHex = { hex ->
                        if (HexKeyEngine.setTargetHex(hex)) {
                            currentHex = hex.uppercase(Locale.getDefault())
                            syncEngine()
                        }
                    },
                    onPreviewCreated = { pv -> previewViewRef = pv },
                    onSampleTap = { x, y -> sampleColorAt(x, y) },
                    processBitmap = { bmp -> HexKeyEngine.processBitmapNative(bmp) }
                )
            }
        }
    }

    private fun syncEngine() {
        HexKeyEngine.setTargetHex(currentHex)
        HexKeyEngine.setShaderParams(tolerance, goldBrightness, outputMode, effectMode, effectEnabled)
    }

    private fun sampleColorAt(x: Float, y: Float) {
        val pv = previewViewRef ?: return
        val bitmap = pv.bitmap ?: return
        val w = pv.width
        val h = pv.height
        if (w <= 0 || h <= 0) return

        val bx = ((x / w) * bitmap.width).toInt().coerceIn(0, bitmap.width - 1)
        val by = ((y / h) * bitmap.height).toInt().coerceIn(0, bitmap.height - 1)

        val pixel = bitmap.getPixel(bx, by)
        val r = android.graphics.Color.red(pixel)
        val g = android.graphics.Color.green(pixel)
        val b = android.graphics.Color.blue(pixel)

        val detected = HexKeyEngine.onTapSampleRgb(x.toInt(), y.toInt(), r, g, b)
        currentHex = detected
        syncEngine()
    }
}
