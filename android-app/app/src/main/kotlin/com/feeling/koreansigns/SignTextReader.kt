package com.feeling.koreansigns

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.korean.KoreanTextRecognizerOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

// Reads Korean text with ML Kit's bundled on-device model; images never leave the phone.
object SignTextReader {
    suspend fun read(
        context: Context,
        uri: Uri,
    ): List<String> = recognize(withContext(Dispatchers.IO) { InputImage.fromFilePath(context, uri) })

    suspend fun read(bitmap: Bitmap): List<String> = recognize(InputImage.fromBitmap(bitmap, 0))

    private suspend fun recognize(image: InputImage): List<String> =
        suspendCancellableCoroutine { continuation ->
            val recognizer = TextRecognition.getClient(KoreanTextRecognizerOptions.Builder().build())
            continuation.invokeOnCancellation { recognizer.close() }
            recognizer
                .process(image)
                .addOnSuccessListener { text ->
                    recognizer.close()
                    continuation.resume(text.textBlocks.flatMap { block -> block.lines.map { it.text } })
                }.addOnFailureListener { error ->
                    recognizer.close()
                    continuation.resumeWithException(error)
                }
        }
}
