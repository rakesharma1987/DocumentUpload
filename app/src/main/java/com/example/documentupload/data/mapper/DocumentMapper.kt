package com.example.documentupload.data.mapper

import com.example.documentupload.data.remote.dto.DocumentDto
import com.example.documentupload.domain.model.DocumentItem
import com.example.documentupload.domain.model.UploadStatus

/**
 * Converts the wire-format [DocumentDto] (everything is a String on the API) into the
 * strongly typed domain model [DocumentItem] used by the ViewModel/UI.
 */
object DocumentMapper {

    fun toDomain(dto: DocumentDto): DocumentItem = DocumentItem(
        docCode = dto.docCode,
        name = dto.docName,
        title = dto.docTitle,
        minCount = dto.docMin.toIntOrDefault(0),
        maxCount = dto.docMax.toIntOrDefault(1).coerceAtLeast(dto.docMin.toIntOrDefault(0)),
        isMandatory = dto.docIsMandatory.toBooleanFlagOrDefault(false),
        isActive = dto.status.toBooleanFlagOrDefault(true),
        message = dto.docMessage,
        isAddressProof = dto.docIsAddress.toStrictBooleanOrDefault(false),
        isSignature = dto.docIsSignature.toStrictBooleanOrDefault(false),
        allowDuplicate = dto.isDuplicateAllowed.toStrictBooleanOrDefault(false),
        proofText = dto.docProofText,
        isCkyc = dto.isCkyc.toBooleanFlagOrDefault(false),
        capturedImages = emptyList(),
        // A document with minCount == 0 is technically "ready" immediately (no capture required).
        uploadStatus = if (dto.docMin.toIntOrDefault(0) == 0) UploadStatus.READY_TO_UPLOAD else UploadStatus.PENDING
    )

    fun toDomain(dtoList: List<DocumentDto>): List<DocumentItem> =
        dtoList.filter { it.status.toBooleanFlagOrDefault(true) }.map(::toDomain)

    /** "0"/"1" style numeric string -> Int, with a safe fallback. */
    private fun String?.toIntOrDefault(default: Int): Int = this?.trim()?.toIntOrNull() ?: default

    /** "0"/"1" style numeric string used as a boolean flag (non-zero == true). */
    private fun String?.toBooleanFlagOrDefault(default: Boolean): Boolean =
        this?.trim()?.toIntOrNull()?.let { it != 0 } ?: default

    /** literal "true"/"false" string -> Boolean, with a safe fallback. */
    private fun String?.toStrictBooleanOrDefault(default: Boolean): Boolean =
        this?.trim()?.toBooleanStrictOrNull() ?: default
}
