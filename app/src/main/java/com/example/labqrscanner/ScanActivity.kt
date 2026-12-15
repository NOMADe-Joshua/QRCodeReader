package com.example.labqrscanner

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Size
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.core.resolutionselector.ResolutionSelector
import androidx.camera.core.resolutionselector.ResolutionStrategy
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.example.labqrscanner.data.ChemicalCode
import com.example.labqrscanner.data.PlaceCode
import com.example.labqrscanner.ui.theme.LabQRScannerTheme
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import kotlinx.coroutines.delay
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean


class ScanActivity : ComponentActivity() {

    companion object {
        const val EXTRA_SCANNED_TEXT = "scanned_text"

        /**
         * True to scan a place (location) code instead of a bottle. Only codes that
         * [PlaceCode] accepts (GCORT...) are taken as places.
         */
        const val EXTRA_SCAN_PLACE = "scan_place"

        /**
         * A code already scanned for the other half of the pair (the bottle when a
         * place is wanted, or the place when a bottle is wanted). Scanning it again
         * is rejected, since it is almost always a mix-up.
         */
        const val EXTRA_REJECT_CODE = "reject_code"

        /** Instruction shown at the bottom of the camera image. */
        const val EXTRA_HINT = "hint"

        fun intent(
            context: Context,
            scanPlace: Boolean = false,
            rejectCode: String? = null,
            hint: String? = null
        ): Intent = Intent(context, ScanActivity::class.java)
            .putExtra(EXTRA_SCAN_PLACE, scanPlace)
            .putExtra(EXTRA_REJECT_CODE, rejectCode)
            .putExtra(EXTRA_HINT, hint)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val scanPlace = intent.getBooleanExtra(EXTRA_SCAN_PLACE, false)
        val rejectCode = intent.getStringExtra(EXTRA_REJECT_CODE)
        val hint = intent.getStringExtra(EXTRA_HINT)
            ?: if (scanPlace) "Scan the QR code of the place" else "Point the camera at a QR code"
        setContent {
            LabQRScannerTheme {
                ScannerScreen(
                    scanPlace = scanPlace,
                    rejectCode = rejectCode,
                    hint = hint,
                    onBarcodeScanned = { value ->
                        setResult(RESULT_OK, Intent().putExtra(EXTRA_SCANNED_TEXT, value))
                        finish()
                    },
                    onCancel = { finish() }
                )
            }
        }
    }
}

@Composable
private fun ScannerScreen(
    scanPlace: Boolean,
    rejectCode: String?,
    hint: String,
    onBarcodeScanned: (String) -> Unit,
    onCancel: () -> Unit
) {
    val context = LocalContext.current
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted -> hasCameraPermission = granted }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(errorMessage) {
        if (errorMessage != null) {
            delay(2000)
            errorMessage = null
        }
    }

    Scaffold { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            if (hasCameraPermission) {
                CameraPreview(
                    validate = { value ->
                        when {
                            value.isBlank() -> "Not readable"
                            value == rejectCode ->
                                if (scanPlace) "That is the bottle - scan the place code"
                                else "That is the place - scan a bottle"
                            scanPlace && !PlaceCode.isValid(value) ->
                                "Not a place code - place codes start with GCORT"
                            !scanPlace && PlaceCode.isValid(value) ->
                                "That is a place code - scan a bottle"
                            !scanPlace && !ChemicalCode.isValid(value) -> "Not readable"
                            else -> null
                        }
                    },
                    onBarcodeScanned = onBarcodeScanned,
                    onInvalidBarcode = { message -> errorMessage = message }
                )
                // Viewfinder: a rounded frame the user aims at, so it is obvious
                // where the code has to sit instead of just a raw camera image.
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(260.dp)
                        .border(
                            width = 3.dp,
                            color = MaterialTheme.colorScheme.primary,
                            shape = RoundedCornerShape(28.dp)
                        )
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.Black.copy(alpha = 0.65f),
                    contentColor = Color.White,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(32.dp)
                ) {
                    Text(
                        text = hint,
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
                    )
                }
                errorMessage?.let { message ->
                    Text(
                        text = message,
                        color = MaterialTheme.colorScheme.onError,
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.titleSmall,
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.error)
                            .padding(16.dp)
                    )
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Camera permission is required to scan QR codes.")
                    Button(
                        onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                        modifier = Modifier.padding(top = 16.dp)
                    ) {
                        Text("Grant permission")
                    }
                    Button(
                        onClick = onCancel,
                        modifier = Modifier.padding(top = 8.dp)
                    ) {
                        Text("Cancel")
                    }
                }
            }
        }
    }
}

@Suppress("UNCHECKED_CAST")
@Composable
private fun CameraPreview(
    /** Returns null when the value is accepted, otherwise the message to show. */
    validate: (String) -> String?,
    onBarcodeScanned: (String) -> Unit,
    onInvalidBarcode: (String) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val currentOnBarcodeScanned by rememberUpdatedState(onBarcodeScanned)
    val currentOnInvalidBarcode by rememberUpdatedState(onInvalidBarcode)

    AndroidView(
        modifier = Modifier.fillMaxSize(),
        factory = { ctx ->
            val previewView = PreviewView(ctx)
            val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
            val hasScanned = AtomicBoolean(false)
            val analysisExecutor = Executors.newSingleThreadExecutor()
            val scanner = BarcodeScanning.getClient(
                BarcodeScannerOptions.Builder()
                    .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
                    .build()
            )

            cameraProviderFuture.addListener({
                val cameraProvider = cameraProviderFuture.get()

                val preview = Preview.Builder().build().also {
                    it.surfaceProvider = previewView.surfaceProvider
                }

                val resolutionSelector = ResolutionSelector.Builder()
                    .setResolutionStrategy(
                        ResolutionStrategy(
                            Size(1280, 720),
                            ResolutionStrategy.FALLBACK_RULE_CLOSEST_HIGHER_THEN_LOWER
                        )
                    )
                    .build()

                val imageAnalysis = ImageAnalysis.Builder()
                    .setResolutionSelector(resolutionSelector)
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build()

                imageAnalysis.setAnalyzer(analysisExecutor) { imageProxy ->
                    val mediaImage = imageProxy.image
                    if (mediaImage == null || hasScanned.get()) {
                        imageProxy.close()
                        return@setAnalyzer
                    }
                    val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
                    scanner.process(image)
                        .addOnSuccessListener { barcodes ->
                            val value = barcodes.firstOrNull()?.rawValue
                            if (value != null) {
                                val error = validate(value)
                                if (error == null) {
                                    if (hasScanned.compareAndSet(false, true)) {
                                        currentOnBarcodeScanned(value)
                                    }
                                } else {
                                    currentOnInvalidBarcode(error)
                                }
                            }
                        }
                        .addOnCompleteListener { imageProxy.close() }
                }

                try {
                    cameraProvider.unbindAll()
                    cameraProvider.bindToLifecycle(
                        lifecycleOwner,
                        CameraSelector.DEFAULT_BACK_CAMERA,
                        preview,
                        imageAnalysis
                    )
                } catch (_: Exception) {
                    // Camera binding failed; the preview simply stays blank.
                }
            }, ContextCompat.getMainExecutor(ctx))

            previewView.tag = analysisExecutor to scanner
            previewView
        },
        onRelease = { view ->
            val (executor, scanner) = view.tag as Pair<java.util.concurrent.ExecutorService, com.google.mlkit.vision.barcode.BarcodeScanner>
            executor.shutdown()
            scanner.close()
        }
    )
}
