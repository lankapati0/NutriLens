
package com.akhilav.nutrilens.utils.SuperAdmin

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import androidx.compose.ui.geometry.Rect
import android.util.Log
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.akhilav.nutrilens.utils.parser.IngredientTextLine
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import java.util.concurrent.atomic.AtomicBoolean

class SuperAdminLabelAnalyzer(
    private val onTextDetected: (List<IngredientTextLine>) -> Unit
) : ImageAnalysis.Analyzer {

    private val recognizer =
        TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

    private val isProcessing = AtomicBoolean(false)

    override fun analyze(imageProxy: ImageProxy) {
        analyze(imageProxy, null)
    }

    fun analyze(
        imageProxy: ImageProxy,
        selectedCrop: Rect?
    ) {
        if (!isProcessing.compareAndSet(false, true)) {
            imageProxy.close()
            return
        }

        var rotatedBitmap: Bitmap? = null
        var scanBitmap: Bitmap? = null

        try {
            // Convert captured JPEG image into Bitmap.
            if (imageProxy.format != android.graphics.ImageFormat.JPEG) {
                Log.e("NutriLensOCR", "Expected JPEG image")
                imageProxy.close()
                isProcessing.set(false)
                return
            }

            val buffer = imageProxy.planes[0].buffer
            val bytes = ByteArray(buffer.remaining())
            buffer.get(bytes)

            val rawBitmap = BitmapFactory.decodeByteArray(
                bytes,
                0,
                bytes.size
            )

            if (rawBitmap == null) {
                Log.e("NutriLensOCR", "Unable to decode captured image")
                imageProxy.close()
                isProcessing.set(false)
                return
            }

            // Rotate image according to CameraX rotation.
            val rotation = imageProxy.imageInfo.rotationDegrees

            rotatedBitmap = if (rotation != 0) {
                val matrix = Matrix().apply {
                    postRotate(rotation.toFloat())
                }

                Bitmap.createBitmap(
                    rawBitmap,
                    0,
                    0,
                    rawBitmap.width,
                    rawBitmap.height,
                    matrix,
                    true
                ).also {
                    if (!rawBitmap.isRecycled) rawBitmap.recycle()
                }
            } else {
                rawBitmap
            }

            val sourceBitmap = rotatedBitmap!!

            // Crop according to the selected reticle.
            scanBitmap = if (selectedCrop != null) {

                val left = selectedCrop.left.toInt().coerceIn(
                    0,
                    sourceBitmap.width - 1
                )

                val top = selectedCrop.top.toInt().coerceIn(
                    0,
                    sourceBitmap.height - 1
                )

                val right = selectedCrop.right.toInt().coerceIn(
                    left + 1,
                    sourceBitmap.width
                )

                val bottom = selectedCrop.bottom.toInt().coerceIn(
                    top + 1,
                    sourceBitmap.height
                )

                Bitmap.createBitmap(
                    sourceBitmap,
                    left,
                    top,
                    right - left,
                    bottom - top
                )

            } else {
                sourceBitmap
            }

            val bitmapToScan = scanBitmap!!

            val inputImage = InputImage.fromBitmap(
                bitmapToScan,
                0
            )

            recognizer.process(inputImage)
                .addOnSuccessListener { visionText ->

                    val textLines = visionText.textBlocks.flatMap { block ->
                        block.lines.mapNotNull { line ->

                            val bounds = line.boundingBox
                                ?: return@mapNotNull null

                            IngredientTextLine(
                                text = line.text,
                                left = bounds.left + (selectedCrop?.left?.toInt() ?: 0),
                                top = bounds.top +
                                        (selectedCrop?.top?.toInt() ?: 0),
                                right = bounds.right +
                                        (selectedCrop?.left?.toInt() ?: 0),
                                bottom = bounds.bottom +
                                        (selectedCrop?.top?.toInt() ?: 0)
                            )
                        }
                    }

                    if (textLines.isNotEmpty()) {
                        onTextDetected(textLines)
                    }

                }
                .addOnFailureListener { error ->
                    Log.e(
                        "NutriLensOCR",
                        "OCR processing failed",
                        error
                    )
                }
                .addOnCompleteListener {

                    if (scanBitmap !== rotatedBitmap) {
                        scanBitmap?.let {
                            if (!it.isRecycled) it.recycle()
                        }
                    }

                    rotatedBitmap?.let {
                        if (!it.isRecycled) it.recycle()
                    }

                    imageProxy.close()
                    isProcessing.set(false)
                }

        } catch (error: Exception) {

            Log.e(
                "NutriLensOCR",
                "Image processing failed",
                error
            )

            scanBitmap?.let {
                if (it !== rotatedBitmap && !it.isRecycled) {
                    it.recycle()
                }
            }

            rotatedBitmap?.let {
                if (!it.isRecycled) it.recycle()
            }

            imageProxy.close()
            isProcessing.set(false)
        }
    }

    fun close() {
        recognizer.close()
    }
}
