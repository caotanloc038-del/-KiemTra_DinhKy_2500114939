package vn.edu.vlsc.kiemtra_dinhky_2500114939

import android.util.Log
import androidx.annotation.OptIn
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions

class TextAnalyzer(
    private val onTextDetected: (lines: List<String>) -> Unit
) : ImageAnalysis.Analyzer {

    private val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
    var isPaused: Boolean = false

    @OptIn(ExperimentalGetImage::class)
    override fun analyze(imageProxy: ImageProxy) {
        if (isPaused) {
            imageProxy.close()
            return
        }

        val mediaImage = imageProxy.image
        if (mediaImage == null) {
            imageProxy.close()
            return
        }

        val rotationDegrees = imageProxy.imageInfo.rotationDegrees
        val inputImage = InputImage.fromMediaImage(mediaImage, rotationDegrees)

        recognizer.process(inputImage)
            .addOnSuccessListener { visionText ->
                val detectedLines = visionText.textBlocks
                    .flatMap { block -> block.lines.map { it.text.trim() } }
                    .filter { it.isNotBlank() }
                onTextDetected(detectedLines)
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "OCR Text Recognition failed", e)
            }
            .addOnCompleteListener {
                // Ràng buộc T7: Bắt buộc imageProxy.close() trong addOnCompleteListener
                imageProxy.close()
            }
    }

    fun close() {
        // Ràng buộc T11: recognizer.close() trong onDestroy()
        recognizer.close()
    }

    companion object {
        private const val TAG = "TextAnalyzer"
    }
}
