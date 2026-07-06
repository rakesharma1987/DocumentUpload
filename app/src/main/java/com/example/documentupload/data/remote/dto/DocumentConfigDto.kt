package com.example.documentupload.data.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * Raw response shape of the document-config API, exactly as it comes over the wire.
 * All numeric-looking and boolean-looking fields are kept as String here because that is
 * how the backend actually sends them (see the dummy JSON supplied for this project).
 * Conversion to proper Kotlin types happens in [com.example.documentupload.data.mapper.DocumentMapper].
 */
data class DocumentConfigResponseDto(
    @SerializedName("ss") val success: Boolean,
    @SerializedName("em") val errorMessage: String?,
    @SerializedName("da") val documents: List<DocumentDto>,
    @SerializedName("tn") val token: String?
)

data class DocumentDto(
    @SerializedName("doc_nm") val docName: String,
    @SerializedName("doc_ttl") val docTitle: String,
    @SerializedName("doc_min") val docMin: String,
    @SerializedName("doc_max") val docMax: String,
    @SerializedName("doc_ism") val docIsMandatory: String,
    @SerializedName("status") val status: String,
    @SerializedName("doc_cn") val docCode: String,
    @SerializedName("doc_msg") val docMessage: String,
    @SerializedName("prev") val prev: String?,
    @SerializedName("doc_isadr") val docIsAddress: String,
    @SerializedName("doc_issh") val docIsSignature: String,
    @SerializedName("is_dup") val isDuplicateAllowed: String,
    @SerializedName("doc_proof_txt") val docProofText: String,
    @SerializedName("is_ckyc") val isCkyc: String
)
