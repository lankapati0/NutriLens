package com.akhilav.nutrilens.utils.SuperAdmin

import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.tracing.AtomicBoolean
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.common.InputImage

class SuperAdminBarcodeAnalyzer(
    private val onBarcodeDetected:(String)-> Unit
): ImageAnalysis.Analyzer{
    private val scanner = BarcodeScanning.getClient()
    private val hasScanned = AtomicBoolean(false)

    @androidx.annotation.OptIn(ExperimentalGetImage::class)
    override fun analyze(imageProxy: ImageProxy){
        if (hasScanned.get()) {
            imageProxy.close()
            return
        }

        val mediaImage = imageProxy.image

        if (mediaImage == null) {
            imageProxy.close()
            return
        }
        val image = InputImage.fromMediaImage(
            mediaImage,
            imageProxy.imageInfo.rotationDegrees
        )

        scanner.process(image)
            .addOnSuccessListener { barcodes ->

                val barcode = barcodes.firstNotNullOfOrNull {
                    it.rawValue
                }

                if (
                    barcode != null &&
                    hasScanned.compareAndSet(false, true)
                ) {
                    onBarcodeDetected(barcode)
                }
            }
            .addOnCompleteListener {
                imageProxy.close()
            }
    }

        fun reset() {
            hasScanned.set(false)
        }

        fun close() {
            scanner.close()
        }

}