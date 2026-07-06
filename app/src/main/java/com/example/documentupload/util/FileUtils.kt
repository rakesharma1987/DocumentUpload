package com.example.documentupload.util

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Helper for creating a destination file/URI for camera capture (ActivityResultContracts.TakePicture
 * writes the photo into the URI we hand it, it does not return a Bitmap directly).
 */
object FileUtils {

    fun createImageUri(context: Context): Uri {
        val imagesDir = File(context.cacheDir, "captured_images").apply { if (!exists()) mkdirs() }
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmssSSS", Locale.US).format(Date())
        val file = File(imagesDir, "DOC_${timeStamp}.jpg")
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
    }
}
