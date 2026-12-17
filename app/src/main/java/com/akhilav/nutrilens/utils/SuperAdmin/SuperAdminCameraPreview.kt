package com.akhilav.nutrilens.utils.SuperAdmin

import android.annotation.SuppressLint
import android.graphics.RectF
import android.util.Log
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.akhilav.nutrilens.utils.parser.IngredientTextLine

import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions

import com.google.android.gms.tasks.Tasks

import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.concurrent.atomics.ExperimentalAtomicApi
import android.view.View
import androidx.camera.core.UseCaseGroup
import androidx.camera.view.TransformExperimental
import androidx.camera.view.transform.CoordinateTransform
import androidx.camera.view.transform.ImageProxyTransformFactory
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp


@androidx.annotation.OptIn(TransformExperimental::class)
private fun mapReticleToImage(
    previewView: PreviewView,
    image: ImageProxy,
    scanRect: androidx.compose.ui.geometry.Rect
): Rect? {

    val previewTransform = previewView.outputTransform
        ?: return null

    val imageTransform = ImageProxyTransformFactory()
        .apply {
            setUsingCropRect(true)
            setUsingRotationDegrees(true)
        }
        .getOutputTransform(image)

    val selectedRect = RectF(
        scanRect.left * previewView.width,
        scanRect.top * previewView.height,
        scanRect.right * previewView.width,
        scanRect.bottom * previewView.height
    )

    CoordinateTransform(
        previewTransform,
        imageTransform
    ).mapRect(selectedRect)

    val rotatedWidth =
        if (image.imageInfo.rotationDegrees == 90 ||
            image.imageInfo.rotationDegrees == 270
        ) image.height else image.width

    val rotatedHeight =
        if (image.imageInfo.rotationDegrees == 90 ||
            image.imageInfo.rotationDegrees == 270
        ) image.width else image.height

    val left = selectedRect.left.toInt().coerceIn(0, rotatedWidth)
    val top = selectedRect.top.toInt().coerceIn(0, rotatedHeight)
    val right = selectedRect.right.toInt().coerceIn(0, rotatedWidth)
    val bottom = selectedRect.bottom.toInt().coerceIn(0, rotatedHeight)

    if (right <= left || bottom <= top) return null

    return Rect(left.toFloat(), top.toFloat(), right.toFloat(), bottom.toFloat())
}

@SuppressLint("RememberReturnType", "RestrictedApi")
@Composable
fun SuperAdminCameraPreview(
    modifier: Modifier = Modifier,
    captureRequest: Int,
    barcodeResetRequest: Int,
    onBarcodeDetected: (String) -> Unit,
    onTextDetected: (List<IngredientTextLine>) -> Unit,
    isFlashOn: Boolean
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val currentOnBarcode by rememberUpdatedState(onBarcodeDetected)
    val currentOnText by rememberUpdatedState(onTextDetected)

    var scanRect by remember {mutableStateOf(
        androidx.compose.ui.geometry.Rect(
            left = 0.15f,
            top = 0.25f,
            right = 0.85f,
            bottom = 0.65f
        )
    )}

    val previewView = remember {
        PreviewView(context).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
            setBackgroundColor(android.graphics.Color.TRANSPARENT)
        }
    }

    val cameraExecutor = remember {
        Executors.newSingleThreadExecutor()
    }

    val imageCapture = remember {
        ImageCapture.Builder()
            .setCaptureMode(ImageCapture.CAPTURE_MODE_MAXIMIZE_QUALITY)
            .setBufferFormat(android.graphics.ImageFormat.JPEG)
            .build()
    }

    var camera by remember {
        mutableStateOf<androidx.camera.core.Camera?>(null)
    }

    val analyzer = remember {
        SuperAdminCombinedAnalyzer(
            onBarcodeDetected = { currentOnBarcode(it) },
            onTextDetected = { currentOnText(it) }
        )
    }

    LaunchedEffect(barcodeResetRequest) {
        if (barcodeResetRequest > 0) {
            analyzer.resetBarcode()
            analyzer.resetOcr()
        }
    }

    val captureLabelAnalyzer = remember {
        SuperAdminLabelAnalyzer {lines ->
            currentOnText(lines)
        }
    }

    LaunchedEffect(isFlashOn, camera) {
        camera?.let {
            if (it.cameraInfo.hasFlashUnit()) {
                it.cameraControl.enableTorch(isFlashOn)
            }
        }
    }

    DisposableEffect(lifecycleOwner) {
        val cameraProviderFuture =
            ProcessCameraProvider.getInstance(context)

        val mainExecutor = ContextCompat.getMainExecutor(context)

        cameraProviderFuture.addListener({

            val cameraProvider = cameraProviderFuture.get()

            val preview = Preview.Builder().build()
            preview.setSurfaceProvider(
                ContextCompat.getMainExecutor(context),
                previewView.surfaceProvider
            )

            val imageAnalysis = ImageAnalysis.Builder()
                .setBackpressureStrategy(
                    ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST
                )
                .setTargetResolution(android.util.Size(1080,1920))
                .build()
                .also {
                    it.setAnalyzer(cameraExecutor, analyzer)
                }

            try {
                camera = cameraProvider.bindToLifecycle(
                    lifecycleOwner,
                    CameraSelector.DEFAULT_BACK_CAMERA,
                    preview,
                    imageAnalysis,
                    imageCapture
                )
            } catch (e: Exception) {
                e.printStackTrace()
                Log.d("NutriLensCamera","Camera binding failed",e)
            }

        }, mainExecutor)

        onDispose {
            if (cameraProviderFuture.isDone) {
                cameraProviderFuture.get().unbindAll()
            }

            analyzer.close()
            captureLabelAnalyzer.close()
            cameraExecutor.shutdown()
        }
    }



    LaunchedEffect(captureRequest) {
        if (captureRequest > 0) {
            imageCapture.takePicture(
                cameraExecutor,
                object : ImageCapture.OnImageCapturedCallback() {

                    override fun onCaptureSuccess(image: ImageProxy) {

                        val cropRect = mapReticleToImage(
                            previewView = previewView,
                            image = image,
                            scanRect = scanRect
                        )

                        if (cropRect == null) {
                            image.close()
                            android.util.Log.e(
                                "NutriLensOCR",
                                "Unable to calculate selected crop region"
                            )
                            return
                        }

                        captureLabelAnalyzer.analyze(image, cropRect)
                    }

                    override fun onError(exception: ImageCaptureException) {
                        exception.printStackTrace()
                    }
                }
            )
        }
    }

    Box(modifier = Modifier){
        // Existing camera preview
        AndroidView(
            factory = { previewView },
            modifier = Modifier.matchParentSize(),
            onRelease = { view ->
                view.visibility = View.VISIBLE
            }
        )

        // Adjustable scanning reticle
        Canvas(
            modifier = Modifier
                .matchParentSize()
                .pointerInput(Unit) {

                    var activeHandle = -1

                    detectDragGestures(
                        onDragStart = { offset ->

                            val left = scanRect.left * size.width
                            val top = scanRect.top * size.height
                            val right = scanRect.right * size.width
                            val bottom = scanRect.bottom * size.height

                            val corners = listOf(
                                Offset(left, top),
                                Offset(right, top),
                                Offset(left, bottom),
                                Offset(right, bottom)
                            )

                            val closest = corners.indices.minByOrNull {
                                (offset - corners[it]).getDistance()
                            }

                            activeHandle =
                                if (
                                    closest != null &&
                                    (offset - corners[closest]).getDistance() < 65f
                                ) {
                                    closest
                                } else {
                                    4 // Move entire rectangle
                                }
                        },

                        onDrag = { change, dragAmount ->

                            change.consume()

                            val dx = dragAmount.x / size.width
                            val dy = dragAmount.y / size.height

                            val r = scanRect

                            val minWidth = 0.18f
                            val minHeight = 0.12f

                            scanRect = when (activeHandle) {

                                // Top-left
                                0 -> Rect(
                                    (r.left + dx).coerceIn(
                                        0f, r.right - minWidth
                                    ),
                                    (r.top + dy).coerceIn(
                                        0f, r.bottom - minHeight
                                    ),
                                    r.right,
                                    r.bottom
                                )

                                // Top-right
                                1 -> Rect(
                                    r.left,
                                    (r.top + dy).coerceIn(
                                        0f, r.bottom - minHeight
                                    ),
                                    (r.right + dx).coerceIn(
                                        r.left + minWidth, 1f
                                    ),
                                    r.bottom
                                )

                                // Bottom-left
                                2 -> Rect(
                                    (r.left + dx).coerceIn(
                                        0f, r.right - minWidth
                                    ),
                                    r.top,
                                    r.right,
                                    (r.bottom + dy).coerceIn(
                                        r.top + minHeight, 1f
                                    )
                                )

                                // Bottom-right
                                3 -> Rect(
                                    r.left,
                                    r.top,
                                    (r.right + dx).coerceIn(
                                        r.left + minWidth, 1f
                                    ),
                                    (r.bottom + dy).coerceIn(
                                        r.top + minHeight, 1f
                                    )
                                )

                                // Move rectangle
                                4 -> {
                                    val width = r.width
                                    val height = r.height

                                    val newLeft = (r.left + dx)
                                        .coerceIn(0f, 1f - width)

                                    val newTop = (r.top + dy)
                                        .coerceIn(0f, 1f - height)

                                    Rect(
                                        newLeft,
                                        newTop,
                                        newLeft + width,
                                        newTop + height
                                    )
                                }

                                else -> r
                            }
                        },

                        onDragEnd = {
                            activeHandle = -1
                        }
                    )
                }
        ) {

            val left = scanRect.left * size.width
            val top = scanRect.top * size.height
            val right = scanRect.right * size.width
            val bottom = scanRect.bottom * size.height

            // Rectangle outline
            drawRect(
                color = Color.White,
                topLeft = Offset(left, top),
                size = androidx.compose.ui.geometry.Size(
                    right - left,
                    bottom - top
                ),
                style = Stroke(width = 3.dp.toPx())
            )

            // Four resize handles
            val corners = listOf(
                Offset(left, top),
                Offset(right, top),
                Offset(left, bottom),
                Offset(right, bottom)
            )

            corners.forEach { corner ->

                drawCircle(
                    color = Color.White,
                    radius = 13.dp.toPx(),
                    center = corner
                )

                drawCircle(
                    color = Color(0xFF2196F3),
                    radius = 7.dp.toPx(),
                    center = corner
                )
            }
        }
    }

}

private class SuperAdminCombinedAnalyzer(
    private val onBarcodeDetected: (String) -> Unit,
    private val onTextDetected: (List<IngredientTextLine>) -> Unit
) : ImageAnalysis.Analyzer {

    private val barcodeScanner = BarcodeScanning.getClient()

    private val textRecognizer = TextRecognition.getClient(
        TextRecognizerOptions.DEFAULT_OPTIONS
    )

    @OptIn(ExperimentalAtomicApi::class)
    private val hasScannedBarcode = AtomicBoolean(false)
    @OptIn(ExperimentalAtomicApi::class)
    private val isProcessing = AtomicBoolean(false)
    private val recentOcrLines = LinkedHashMap<String, IngredientTextLine>()
    private val lastSeenTime = LinkedHashMap<String, Long>()
    private val OCR_LINE_TIMEOUT = 3000L

    @androidx.annotation.OptIn(ExperimentalGetImage::class)
    @OptIn(ExperimentalAtomicApi::class)
    override fun analyze(imageProxy: ImageProxy) {

        if (!isProcessing.compareAndSet(false, true)) {
            imageProxy.close()
            return
        }

        val mediaImage = imageProxy.image

        if (mediaImage == null) {
            isProcessing.set(false)
            imageProxy.close()
            return
        }

        android.util.Log.d(
            "OCR_FRAME_SIZE",
            "Width: ${imageProxy.width}, " +
                    "Height: ${imageProxy.height}, " +
                    "Rotation: ${imageProxy.imageInfo.rotationDegrees}"
        )

        val inputImage = InputImage.fromMediaImage(
            mediaImage,
            imageProxy.imageInfo.rotationDegrees
        )

        val barcodeTask = barcodeScanner.process(inputImage)


        barcodeTask.addOnSuccessListener { barcodes ->

            val barcode = barcodes.firstNotNullOfOrNull {
                it.rawValue
            }

            if (
                barcode != null &&
                hasScannedBarcode.compareAndSet(false, true)
            ) {
                resetOcr()
                onBarcodeDetected(barcode)
            }
        }


        Tasks.whenAllComplete(barcodeTask)
            .addOnCompleteListener {
                isProcessing.set(false)
                imageProxy.close()
            }
    }

    @OptIn(ExperimentalAtomicApi::class)
    fun resetBarcode() {
        hasScannedBarcode.set(false)
    }

    @OptIn(ExperimentalAtomicApi::class)
    fun resetOcr(){
        synchronized(recentOcrLines){
            recentOcrLines.clear()
            lastSeenTime.clear()
        }
    }

    fun close() {
        barcodeScanner.close()
        textRecognizer.close()
    }



}
