package com.example.documentupload.data.remote.mock

import android.content.Context
import com.example.documentupload.data.remote.dto.DocumentConfigResponseDto
import com.google.gson.Gson
import kotlinx.coroutines.delay
import java.io.BufferedReader
import java.io.InputStreamReader

/**
 * Stand-in for the real document-config API. Reads the dummy JSON you supplied
 * (bundled at app/src/main/assets/document_config.json) and simulates a small
 * network delay so the loading UI is exercised realistically.
 *
 * Replace usages of this class with a real [com.example.documentupload.data.remote.api.DocumentApiService]
 * call once the backend endpoint is available.
 */
class DocumentMockDataSource(
    private val appContext: Context,
    private val gson: Gson = Gson()
) {
    suspend fun fetchDocumentConfig(): DocumentConfigResponseDto {
        delay(600) // simulate network latency
        val json = appContext.assets.open(ASSET_FILE_NAME).use { input ->
            BufferedReader(InputStreamReader(input)).readText()
        }
        return gson.fromJson(json, DocumentConfigResponseDto::class.java)
    }

    /** Simulates the upload endpoint: always succeeds after a short delay. */
    suspend fun uploadDocument(docCode: String, imageCount: Int) {
        delay(900 + (imageCount * 200L))
        // No-op: in a real implementation this posts multipart images to the server.
    }

    companion object {
        private const val ASSET_FILE_NAME = "document_config.json"
    }
}
