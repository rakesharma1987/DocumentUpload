package com.example.documentupload.di

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.documentupload.domain.repository.DocumentRepository
import com.example.documentupload.ui.documentupload.DocumentUploadViewModel

class ViewModelFactory(
    private val documentRepository: DocumentRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(DocumentUploadViewModel::class.java)) {
            return DocumentUploadViewModel(documentRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
