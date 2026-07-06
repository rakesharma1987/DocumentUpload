package com.example.documentupload.domain.model

import android.net.Uri
import java.util.UUID

/**
 * A single photo captured for a document, held locally until (and after) upload.
 */
data class CapturedImage(
    val id: String = UUID.randomUUID().toString(),
    val uri: Uri,
    val uploaded: Boolean = false
)
