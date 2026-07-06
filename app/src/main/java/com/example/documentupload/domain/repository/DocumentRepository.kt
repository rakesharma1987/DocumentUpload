package com.example.documentupload.domain.repository

import android.net.Uri
import com.example.documentupload.domain.model.DocumentItem

/**
 * Abstraction over the document-config and document-upload APIs.
 *
 * The mock implementation ([com.example.documentupload.data.repository.DocumentRepositoryImpl])
 * currently serves the config from a bundled dummy JSON asset and simulates the upload call.
 * Swap in a Retrofit-backed implementation of this interface to talk to the real backend
 * without touching the ViewModel or UI layers.
 */
interface DocumentRepository {

    /** Fetches the list of document types the user needs to capture/upload. */
    suspend fun getDocumentConfig(): Result<List<DocumentItem>>

    /** Uploads the captured images for a given document. Returns success/failure. */
    suspend fun uploadDocument(docCode: String, images: List<Uri>): Result<Unit>
}
