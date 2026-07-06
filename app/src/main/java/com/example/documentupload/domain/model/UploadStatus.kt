package com.example.documentupload.domain.model

/**
 * Upload lifecycle of a single document type (e.g. Aadhar, PAN).
 */
enum class UploadStatus {
    /** No images captured yet, or captured count is below [DocumentItem.minCount]. */
    PENDING,

    /** Enough images captured (>= minCount) but not yet uploaded to the server. */
    READY_TO_UPLOAD,

    /** Upload API call in flight. */
    UPLOADING,

    /** Upload API call succeeded. */
    UPLOADED,

    /** Upload API call failed; user may retry. */
    FAILED,

    /** Optional document (minCount == 0) the user chose not to capture; treated as resolved. */
    SKIPPED
}
