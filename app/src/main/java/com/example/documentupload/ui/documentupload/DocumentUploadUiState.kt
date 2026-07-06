package com.example.documentupload.ui.documentupload

import com.example.documentupload.domain.model.DocumentItem

/**
 * Mode of the single bottom-end action button.
 * CAMERA  -> default: not enough images captured yet for the selected document.
 * UPLOAD  -> minimum image count reached; tapping calls the upload API.
 * HIDDEN  -> nothing selected, or the selected document is already uploaded.
 */
enum class ActionButtonMode { CAMERA, UPLOAD, HIDDEN }

data class DocumentUploadUiState(
    val isLoading: Boolean = true,
    val documents: List<DocumentItem> = emptyList(),
    val selectedDocCode: String? = null,
    val isUploading: Boolean = false,
    val errorMessage: String? = null
) {
    val selectedDocument: DocumentItem?
        get() = documents.firstOrNull { it.docCode == selectedDocCode }

    val actionButtonMode: ActionButtonMode
        get() {
            val doc = selectedDocument ?: return ActionButtonMode.HIDDEN
            return when {
                doc.isResolved -> ActionButtonMode.HIDDEN
                // Duplicate documents (is_dup) reuse the previous document's images and
                // skip capture entirely, so they go straight to the tick/upload state.
                doc.allowDuplicate -> ActionButtonMode.UPLOAD
                // Optional document (minCount == 0) with nothing captured yet: offer the
                // camera (in case the user wants to capture it anyway) alongside a separate
                // skip action (see [showSkipButton]) rather than jumping straight to upload.
                doc.isOptional && doc.capturedCount == 0 -> ActionButtonMode.CAMERA
                doc.capturedCount >= doc.minCount -> ActionButtonMode.UPLOAD
                else -> ActionButtonMode.CAMERA
            }
        }

    /** Optional document, untouched so far: show a skip action next to the camera button. */
    val showSkipButton: Boolean
        get() {
            val doc = selectedDocument ?: return false
            return !doc.isResolved && !doc.allowDuplicate && doc.isOptional && doc.capturedCount == 0
        }

    val canCaptureMore: Boolean
        get() = selectedDocument?.let { !it.allowDuplicate && !it.hasReachedMax && !it.isResolved } ?: false

    val allMandatoryUploaded: Boolean
        get() = documents.filter { it.effectivelyMandatory }.all { it.isUploaded }
}
