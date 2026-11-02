@file:Suppress("FunctionNaming", "ktlint:standard:function-naming")

package com.feeling.koreansigns

import android.content.ActivityNotFoundException
import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import coil3.compose.AsyncImage
import com.feeling.koreansigns.core.domain.CardId
import com.feeling.koreansigns.core.domain.LocaleResolutionPolicy
import com.feeling.koreansigns.core.domain.SignTextMatcher
import com.feeling.koreansigns.core.ui.FeelingHeader
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.io.File
import com.feeling.koreansigns.LocalizedText as Text

private enum class OcrStatus { IDLE, READING, DONE, NO_TEXT, FAILED, NO_CAMERA }

@Composable
fun SignCameraScreen(
    state: AppState,
    model: FeelingViewModel,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var status by rememberSaveable { mutableStateOf(OcrStatus.IDLE) }
    var lines by rememberSaveable { mutableStateOf(listOf<String>()) }
    val photo = remember { photoFile(context) }

    fun process(
        uri: Uri,
        temporary: Boolean,
    ) {
        status = OcrStatus.READING
        scope.launch {
            try {
                lines = SignTextReader.read(context, uri)
                status = if (lines.isEmpty()) OcrStatus.NO_TEXT else OcrStatus.DONE
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (
                @Suppress("TooGenericExceptionCaught") error: Exception,
            ) {
                android.util.Log.w("SignCamera", "OCR failed", error)
                status = OcrStatus.FAILED
            } finally {
                if (temporary) photo.delete()
            }
        }
    }
    val camera =
        rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { saved ->
            if (saved) process(photoUri(context, photo), temporary = true) else photo.delete()
        }
    val gallery =
        rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            uri?.let { process(it, temporary = false) }
        }

    CameraIntro()
    Button(onClick = {
        try {
            camera.launch(photoUri(context, photo))
        } catch (_: ActivityNotFoundException) {
            status = OcrStatus.NO_CAMERA
        }
    }, enabled = status != OcrStatus.READING, modifier = Modifier.fillMaxWidth()) { Text("Take a photo") }
    OutlinedButton(
        onClick = { gallery.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
        enabled = status != OcrStatus.READING,
        modifier = Modifier.fillMaxWidth(),
    ) { Text("Choose from gallery") }
    OcrResult(state, status, lines) { model.selectCard(it, returnTo = Screen.CAMERA) }
}

@Composable
private fun CameraIntro() {
    Card(
        Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = FeelingHeader, contentColor = Color.White),
    ) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Sign camera", color = Color.White, style = MaterialTheme.typography.headlineSmall)
            Text(
                "Photograph a Korean sign. The text is read on this phone without the internet.",
                color = Color.White,
            )
        }
    }
}

@Composable
private fun OcrResult(
    state: AppState,
    status: OcrStatus,
    lines: List<String>,
    onCard: (CardId) -> Unit,
) {
    val message =
        when (status) {
            OcrStatus.READING -> "Reading the sign…"
            OcrStatus.NO_TEXT -> "No Korean text was found. Try a closer, brighter photo."
            OcrStatus.FAILED -> "Could not read the photo. Please try again."
            OcrStatus.NO_CAMERA -> "No camera app is available. Choose a photo from the gallery."
            else -> null
        }
    if (status == OcrStatus.READING) CircularProgressIndicator()
    message?.let { Text(it, modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }) }
    if (status != OcrStatus.DONE) return
    val matches = SignTextMatcher.match(lines, state.library.cards.map { it.content })
    Text("Signs found in this app", style = MaterialTheme.typography.titleLarge)
    if (matches.isEmpty()) Text("This sign is not in the app yet.")
    matches.forEach { content ->
        val card = state.library.cards.first { it.content.id == content.id }
        MatchedCard(card, state, onCard)
    }
    Text("Text found in the photo", style = MaterialTheme.typography.titleMedium)
    androidx.compose.material3.Text(lines.joinToString("\n"), color = MaterialTheme.colorScheme.onSurfaceVariant)
}

@Composable
private fun MatchedCard(
    card: com.feeling.koreansigns.core.domain.LearningCard,
    state: AppState,
    onCard: (CardId) -> Unit,
) {
    val meaning = LocaleResolutionPolicy.resolve(state.library.settings.locale, card.translations).meaning
    Card(
        onClick = { onCard(card.content.id) },
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Row(
            Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AsyncImage(
                "file:///android_asset/${card.content.imagePath}",
                null,
                Modifier.size(64.dp).clip(RoundedCornerShape(12.dp)),
                contentScale = ContentScale.Crop,
            )
            Column {
                androidx.compose.material3.Text(card.content.korean, style = MaterialTheme.typography.titleLarge)
                androidx.compose.material3.Text("${card.content.romanization} · $meaning")
            }
        }
    }
}

private fun photoFile(context: Context): File = File(File(context.cacheDir, "ocr").apply { mkdirs() }, "sign.jpg")

private fun photoUri(
    context: Context,
    file: File,
): Uri = FileProvider.getUriForFile(context, "${context.packageName}.ocr", file)
