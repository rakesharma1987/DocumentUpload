package com.example.documentupload.ui.documentupload.components

import android.util.Log
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.documentupload.R
import com.example.documentupload.domain.model.DocumentItem
import com.example.documentupload.ui.theme.Burgundy
import com.example.documentupload.util.FileUtils

/**
 * Full-screen, in-app camera capture UI (CameraX). The dashed document-alignment guide is
 * drawn as a Compose Canvas layer directly on top of the *live* camera preview (not on a
 * separate pre-capture screen), so the user sees exactly where to line up the document
 * (e.g. Aadhar) while framing the shot, then taps the shutter to capture.
 *
 * The guide's shape adapts to the document being captured (see [DocumentGuideShape]):
 * ID-style documents (Masked Aadhar, PAN, Driving Licence) keep the original ID-card
 * rectangle, signature captures get a short, wide strip, and everything else gets an A4
 * page-shaped rectangle.
 *
 * Pinned to CameraX 1.5.3 / compileSdk 35: the 1.3.x line used here previously shipped a
 * native library (libimage_processing_util_jni.so) with LOAD segments that weren't aligned
 * to 16 KB page boundaries, which Android Studio flagged as "not compatible with 16 KB
 * devices". 1.5.x ships 16 KB-aligned native libs and only needs compileSdk 35 (unlike
 * 1.6.x, which migrated to the "CameraPipe" stack and pulls in artifacts requiring
 * compileSdk 36 + a newer Android Gradle plugin).
 */
@Composable
fun DocumentCameraCaptureScreen(
    document: DocumentItem?,
    onImageCaptured: (android.net.Uri) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val documentTitle = document?.title.orEmpty()
    val guideShape = resolveGuideShape(document)
    val lifecycleOwner = LocalLifecycleOwner.current
    val imageCapture = remember { ImageCapture.Builder().build() }
    var isCapturing by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                val previewView = PreviewView(ctx)
                val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                cameraProviderFuture.addListener({
                    val cameraProvider = cameraProviderFuture.get()
                    val preview = Preview.Builder().build().also {
                        it.setSurfaceProvider(previewView.surfaceProvider)
                    }
                    try {
                        cameraProvider.unbindAll()
                        cameraProvider.bindToLifecycle(
                            lifecycleOwner,
                            CameraSelector.DEFAULT_BACK_CAMERA,
                            preview,
                            imageCapture
                        )
                    } catch (e: Exception) {
                        Log.e("DocumentCamera", "Failed to bind camera", e)
                        errorMessage = "Unable to start the camera."
                    }
                }, ContextCompat.getMainExecutor(ctx))
                previewView
            }
        )

        // Dimmed backdrop with a bright dashed rectangle drawn live on top of the preview,
        // showing exactly where to place the document (e.g. Aadhar card) for capture.
        DocumentGuideOverlay(shape = guideShape, modifier = Modifier.fillMaxSize())

        // Top bar: close button + document name / instructions.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .background(Color.Black.copy(alpha = 0.45f))
                .padding(horizontal = 8.dp, vertical = 8.dp)
        ) {
            IconButton(onClick = onClose, modifier = Modifier.align(Alignment.CenterStart)) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = stringResource(R.string.content_desc_close_camera),
                    tint = Color.White
                )
            }
            Text(
                text = "Position $documentTitle within the frame",
                color = Color.White,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = 48.dp)
            )
        }

        errorMessage?.let { message ->
            Text(
                text = message,
                color = Color.White,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(24.dp)
            )
        }

        // Bottom-center shutter button.
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 32.dp)
                .size(72.dp)
                .clip(CircleShape)
                .background(Color.White)
        ) {
            if (isCapturing) {
                CircularProgressIndicator(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(32.dp),
                    color = Burgundy,
                    strokeWidth = 3.dp
                )
            } else {
                IconButton(
                    onClick = {
                        if (isCapturing) return@IconButton
                        isCapturing = true
                        errorMessage = null
                        captureDocumentPhoto(
                            imageCapture = imageCapture,
                            context = context,
                            onSaved = { uri ->
                                isCapturing = false
                                onImageCaptured(uri)
                            },
                            onError = {
                                isCapturing = false
                                errorMessage = "Failed to capture image. Please try again."
                            }
                        )
                    },
                    modifier = Modifier.align(Alignment.Center)
                ) {
                    Icon(
                        imageVector = Icons.Default.CameraAlt,
                        contentDescription = stringResource(R.string.content_desc_camera),
                        tint = Burgundy,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            ProcessCameraProvider.getInstance(context).get().unbindAll()
        }
    }
}

/**
 * Which alignment-guide rectangle to draw, based on the document being captured:
 * - [ID_CARD]: Masked Aadhar, PAN, Driving Licence — standard ID-card rectangle.
 * - [SIGNATURE]: uses the exact same guide as [ID_CARD] (same as PAN).
 * - [A4]: everything else — a tall A4-page-shaped rectangle.
 */
private enum class DocumentGuideShape { ID_CARD, A4, SIGNATURE }

private val ID_CARD_TITLE_KEYWORDS = listOf("aadhar", "aadhaar", "pan", "driving licence", "driving license")
private val SIGNATURE_TITLE_KEYWORDS = listOf("signature", "sign")

private fun resolveGuideShape(document: DocumentItem?): DocumentGuideShape {
    if (document == null) return DocumentGuideShape.A4

    // Match against the display title, the proof-text label, and the internal name: some
    // documents (e.g. the "ID Proof" entry whose doc_proof_txt is "MASK AADHAR") only carry
    // the identifying name in proofText rather than in the title itself. The isSignature
    // (doc_issh) flag also isn't reliable on its own - the "Signature" entry in the config
    // has doc_issh = "false" - so fall back to matching on text too.
    val searchableText = "${document.title} ${document.proofText} ${document.name}".lowercase()

    if (document.isSignature || SIGNATURE_TITLE_KEYWORDS.any { searchableText.contains(it) }) {
        return DocumentGuideShape.SIGNATURE
    }
    val isIdCard = ID_CARD_TITLE_KEYWORDS.any { searchableText.contains(it) }
    return if (isIdCard) DocumentGuideShape.ID_CARD else DocumentGuideShape.A4
}

/**
 * Dashed rectangle guide (dimmed everywhere else) showing where the document should be
 * positioned relative to the live camera preview. The rectangle's proportions depend on
 * [shape]: ID-card ratio (unchanged), a short signature strip, or an A4 page shape.
 */
@Composable
private fun DocumentGuideOverlay(shape: DocumentGuideShape, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val guideWidth: Float
        val guideHeight: Float
        when (shape) {
            DocumentGuideShape.ID_CARD, DocumentGuideShape.SIGNATURE -> {
                // Standard ID-card rectangle (e.g. Masked Aadhar, PAN, Driving Licence).
                // Signature uses this exact same guide as PAN.
                guideWidth = size.width * 0.82f
                guideHeight = guideWidth / 1.65f
            }
            DocumentGuideShape.A4 -> {
                // A4 page shape (portrait, 1 : 1.414), sized off the available height so it
                // fits the preview, capped so it never gets narrower than the ID-card guide.
                guideHeight = size.height * 0.78f
                guideWidth = (guideHeight / 1.414f).coerceAtMost(size.width * 0.82f)
            }
        }
        val left = (size.width - guideWidth) / 2f
        val top = (size.height - guideHeight) / 2f
        val cornerRadius = CornerRadius(20.dp.toPx(), 20.dp.toPx())
        val scrimColor = Color.Black.copy(alpha = 0.45f)

        // Dim everything outside the guide rectangle (drawn as four strips so we never need
        // an offscreen/clear blend-mode layer).
        drawRect(color = scrimColor, topLeft = Offset.Zero, size = Size(size.width, top))
        drawRect(
            color = scrimColor,
            topLeft = Offset(0f, top + guideHeight),
            size = Size(size.width, size.height - top - guideHeight)
        )
        drawRect(color = scrimColor, topLeft = Offset(0f, top), size = Size(left, guideHeight))
        drawRect(
            color = scrimColor,
            topLeft = Offset(left + guideWidth, top),
            size = Size(size.width - left - guideWidth, guideHeight)
        )

        // Dashed border around the clear "place your document here" window.
        drawRoundRect(
            color = Color.White,
            topLeft = Offset(left, top),
            size = Size(guideWidth, guideHeight),
            cornerRadius = cornerRadius,
            style = Stroke(
                width = 3.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(22f, 14f), 0f)
            )
        )
    }
}

private fun captureDocumentPhoto(
    imageCapture: ImageCapture,
    context: android.content.Context,
    onSaved: (android.net.Uri) -> Unit,
    onError: (Exception) -> Unit
) {
    val uri = FileUtils.createImageUri(context)
    val outputStream = try {
        context.contentResolver.openOutputStream(uri)
    } catch (e: Exception) {
        onError(e)
        return
    }
    if (outputStream == null) {
        onError(IllegalStateException("Unable to open output stream for $uri"))
        return
    }

    val outputOptions = ImageCapture.OutputFileOptions.Builder(outputStream).build()
    imageCapture.takePicture(
        outputOptions,
        ContextCompat.getMainExecutor(context),
        object : ImageCapture.OnImageSavedCallback {
            override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                runCatching { outputStream.close() }
                onSaved(uri)
            }

            override fun onError(exception: ImageCaptureException) {
                runCatching { outputStream.close() }
                onError(exception)
            }
        }
    )
}
