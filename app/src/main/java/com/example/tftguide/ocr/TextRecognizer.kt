package com.example.tftguide.ocr

import android.graphics.Bitmap
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.tasks.await

class TextRecognizer {
    private val client by lazy {
        TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
    }

    suspend fun recognize(bitmap: Bitmap): OcrResult {
        val image = InputImage.fromBitmap(bitmap, 0)
        val result = client.process(image).await()
        val lines = mutableListOf<String>()
        result.textBlocks.forEach { block ->
            block.lines.forEach { line ->
                val text = line.text.trim()
                if (text.isNotEmpty()) {
                    lines += text
                }
            }
        }
        return OcrResult(lines)
    }
}
