package com.example.documentupload.data.repository

import android.net.Uri
import com.example.documentupload.data.mapper.DocumentMapper
import com.example.documentupload.data.remote.mock.DocumentMockDataSource
import com.example.documentupload.domain.model.DocumentItem
import com.example.documentupload.domain.repository.DocumentRepository

/**
 * Default [DocumentRepository] implementation, currently backed by [DocumentMockDataSource].
 * Swap the data source for a real Retrofit-backed one to hit a live backend; the ViewModel
 * and UI do not need to change since they only depend on the [DocumentRepository] interface.
 */
class DocumentRepositoryImpl(
    private val mockDataSource: DocumentMockDataSource
) : DocumentRepository {

    override suspend fun getDocumentConfig(): Result<List<DocumentItem>> = runCatching {
        val response = mockDataSource.fetchDocumentConfig()
        if (!response.success) {
            throw IllegalStateException(response.errorMessage?.ifBlank { "Unknown error" } ?: "Unknown error")
        }
        DocumentMapper.toDomain(response.documents)
    }

    override suspend fun uploadDocument(docCode: String, images: List<Uri>): Result<Unit> = runCatching {
        mockDataSource.uploadDocument(docCode, images.size)
    }
}
