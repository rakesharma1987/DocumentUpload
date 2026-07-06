package com.example.documentupload.ui.documentupload

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.documentupload.domain.model.CapturedImage
import com.example.documentupload.domain.model.DocumentItem
import com.example.documentupload.domain.model.UploadStatus
import com.example.documentupload.domain.repository.DocumentRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

/**
 * MVVM ViewModel driving the document capture/upload screen.
 *
 * Responsibilities:
 *  - Load the document-config list from the repository (mocked from the dummy JSON today).
 *  - Track which document row is currently selected.
 *  - Track locally captured images per document (added by the camera, removable via delete icon).
 *  - Decide when the bottom-end action button should show camera vs. upload (see [DocumentUploadUiState.actionButtonMode]).
 *  - Call the upload API for the selected document and, on success, mark it uploaded and
 *    automatically advance selection to the next not-yet-uploaded document.
 */
class DocumentUploadViewModel(
    private val repository: DocumentRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DocumentUploadUiState())
    val uiState: StateFlow<DocumentUploadUiState> = _uiState.asStateFlow()

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val messages: SharedFlow<String> = _messages

    init {
        loadDocuments()
    }

    fun loadDocuments() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repository.getDocumentConfig()
                .onSuccess { documents ->
                    val firstSelectable = documents.firstOrNull { !it.isResolved }?.docCode
                        ?: documents.firstOrNull()?.docCode
                    _uiState.update {
                        it.copy(isLoading = false, documents = documents, selectedDocCode = firstSelectable)
                    }
                }
                .onFailure { error ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = error.message) }
                }
        }
    }

    fun selectDocument(docCode: String) {
        val state = _uiState.value
        if (state.isUploading) return // avoid switching mid-upload
        if (docCode == state.selectedDocCode) return // already selected, no-op

        val current = state.selectedDocument
        if (current != null && !current.isResolved) {
            // Current document must be uploaded (or skipped, if optional) before moving on.
            _messages.tryEmit("Please upload ${current.title} before selecting another document.")
            return
        }

        _uiState.update { duplicateFromPreviousIfNeeded(it.copy(selectedDocCode = docCode), docCode) }
    }

    /** Called by the UI after ActivityResultContracts.TakePicture() succeeds for [uri]. */
    fun onImageCaptured(uri: Uri) {
        val state = _uiState.value
        val selected = state.selectedDocument ?: return

        if (selected.hasReachedMax) {
            _messages.tryEmit("Maximum of ${selected.maxCount} image(s) already captured for ${selected.title}.")
            return
        }

        val updatedImages = selected.capturedImages + CapturedImage(uri = uri)
        updateDocument(selected.docCode) { it.copy(capturedImages = updatedImages) }
    }

    fun onDeleteImage(imageId: String) {
        val selected = _uiState.value.selectedDocument ?: return
        if (selected.isResolved) return // locked once uploaded or skipped
        val updatedImages = selected.capturedImages.filterNot { it.id == imageId }
        updateDocument(selected.docCode) { it.copy(capturedImages = updatedImages) }
    }

    /** Invoked when the bottom-end button is tapped while in UPLOAD mode. */
    fun uploadSelectedDocument() {
        val state = _uiState.value
        val selected = state.selectedDocument ?: return
        // Duplicate documents (is_dup) skip the minimum-capture requirement since their
        // images were copied over from the previous document rather than captured directly.
        val meetsMinimum = selected.allowDuplicate || selected.capturedCount >= selected.minCount
        if (!meetsMinimum || state.isUploading) return

        viewModelScope.launch {
            _uiState.update { it.copy(isUploading = true) }
            updateDocument(selected.docCode) { it.copy(uploadStatus = UploadStatus.UPLOADING) }

            val imageUris = selected.capturedImages.map { it.uri }
            repository.uploadDocument(selected.docCode, imageUris)
                .onSuccess {
                    _messages.tryEmit("${selected.title} uploaded successfully.")
                    updateDocument(selected.docCode) { doc ->
                        doc.copy(
                            uploadStatus = UploadStatus.UPLOADED,
                            capturedImages = doc.capturedImages.map { it.copy(uploaded = true) }
                        )
                    }
                    _uiState.update { it.copy(isUploading = false) }
                    selectNextPendingDocument(selected.docCode)
                }
                .onFailure { error ->
                    _messages.tryEmit("Failed to upload ${selected.title}: ${error.message ?: "unknown error"}")
                    updateDocument(selected.docCode) { it.copy(uploadStatus = UploadStatus.FAILED) }
                    _uiState.update { it.copy(isUploading = false) }
                }
        }
    }

    /** Called when the skip button is tapped for an optional (minCount == 0) document. */
    fun skipSelectedDocument() {
        val state = _uiState.value
        val selected = state.selectedDocument ?: return
        if (state.isUploading || selected.isResolved || !selected.isOptional) return

        _messages.tryEmit("${selected.title} skipped.")
        updateDocument(selected.docCode) { it.copy(uploadStatus = UploadStatus.SKIPPED) }
        selectNextPendingDocument(selected.docCode)
    }

    /** After a successful upload (or skip), auto-select the next document that still needs attention. */
    private fun selectNextPendingDocument(justResolvedDocCode: String) {
        _uiState.update { state ->
            val currentIndex = state.documents.indexOfFirst { it.docCode == justResolvedDocCode }
            val ordered = state.documents.drop(currentIndex + 1) + state.documents.take(currentIndex + 1)
            val next = ordered.firstOrNull { !it.isResolved }
            if (next == null) {
                _messages.tryEmit("All documents have been uploaded.")
                state
            } else {
                duplicateFromPreviousIfNeeded(state.copy(selectedDocCode = next.docCode), next.docCode)
            }
        }
    }

    /**
     * When a document is flagged is_dup (allowDuplicate), it reuses the images already
     * captured for the document right before it in the list instead of requiring its own
     * camera capture. This copies those images over (once) the first time such a document
     * becomes selected, so its action button can go straight to the upload/tick state.
     */
    private fun duplicateFromPreviousIfNeeded(state: DocumentUploadUiState, docCode: String): DocumentUploadUiState {
        val index = state.documents.indexOfFirst { it.docCode == docCode }
        if (index <= 0) return state

        val target = state.documents[index]
        if (!target.allowDuplicate || target.isResolved || target.capturedImages.isNotEmpty()) return state

        val previous = state.documents[index - 1]
        if (previous.capturedImages.isEmpty()) return state

        val duplicatedImages = previous.capturedImages.map { it.copy(id = UUID.randomUUID().toString(), uploaded = false) }
        return state.copy(documents = state.documents.map {
            if (it.docCode == docCode) it.copy(capturedImages = duplicatedImages) else it
        })
    }

    private inline fun updateDocument(docCode: String, transform: (DocumentItem) -> DocumentItem) {
        _uiState.update { state ->
            state.copy(documents = state.documents.map { if (it.docCode == docCode) transform(it) else it })
        }
    }
}
