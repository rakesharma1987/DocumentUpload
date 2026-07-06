package com.example.documentupload.domain.model

/**
 * Domain representation of one document type coming from the "da" array of the
 * document-config API (aadhar, pan, voter id, form 16, birth certificate, ...).
 *
 * Field names are deliberately spelled out (not the terse API field names) so the
 * rest of the app reads clearly; see [com.example.documentupload.data.mapper.DocumentMapper]
 * for the mapping from the raw API DTO.
 */
data class DocumentItem(
    /** Stable unique key for this document type, e.g. "O_OTHERS", "E_SIGNATURE" (maps to doc_cn). */
    val docCode: String,
    /** Internal name, e.g. "Terms_and_Conditions" (maps to doc_nm). */
    val name: String,
    /** Display title shown in the list, e.g. "Terms and Conditions" (maps to doc_ttl). */
    val title: String,
    /** Minimum number of images required before upload is allowed (maps to doc_min). */
    val minCount: Int,
    /** Maximum number of images allowed for this document (maps to doc_max). */
    val maxCount: Int,
    /** Whether this document is mandatory (maps to doc_ism). */
    val isMandatory: Boolean,
    /** Whether this document type is currently active/selectable (maps to status). */
    val isActive: Boolean,
    /** Helper message shown to the user, e.g. "Please capture the image." (maps to doc_msg). */
    val message: String,
    /** Whether this document represents an address proof (maps to doc_isadr). */
    val isAddressProof: Boolean,
    /** Whether this document requires a signature capture (maps to doc_issh). */
    val isSignature: Boolean,
    /** Whether duplicate documents are allowed (maps to is_dup). */
    val allowDuplicate: Boolean,
    /** Proof text label, e.g. "Terms and Conditions" (maps to doc_proof_txt). */
    val proofText: String,
    /** Whether this document is part of CKYC (maps to is_ckyc). */
    val isCkyc: Boolean,
    /** Images captured locally for this document (not yet or already uploaded). */
    val capturedImages: List<CapturedImage> = emptyList(),
    /** Current upload lifecycle state. */
    val uploadStatus: UploadStatus = UploadStatus.PENDING
) {
    val capturedCount: Int get() = capturedImages.size
    val hasReachedMin: Boolean get() = capturedCount >= minCount
    val hasReachedMax: Boolean get() = capturedCount >= maxCount
    val isUploaded: Boolean get() = uploadStatus == UploadStatus.UPLOADED

    /** A document with no minimum capture requirement is optional, regardless of [isMandatory]. */
    val isOptional: Boolean get() = minCount <= 0

    /** [isMandatory] as reported by the API, but overridden to false when there's nothing required to capture. */
    val effectivelyMandatory: Boolean get() = isMandatory && !isOptional

    /** True once this document no longer needs attention, either uploaded or explicitly skipped. */
    val isResolved: Boolean get() = isUploaded || uploadStatus == UploadStatus.SKIPPED
}
