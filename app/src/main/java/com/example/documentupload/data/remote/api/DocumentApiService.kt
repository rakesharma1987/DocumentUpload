package com.example.documentupload.data.remote.api

import com.example.documentupload.data.remote.dto.DocumentConfigResponseDto
import okhttp3.MultipartBody
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part

/**
 * Real Retrofit endpoints, kept ready for when the backend is wired up.
 * NOT used by default: [com.example.documentupload.data.repository.DocumentRepositoryImpl]
 * currently talks to [com.example.documentupload.data.remote.mock.DocumentMockDataSource] instead.
 * Point [com.example.documentupload.di.AppContainer] at a real Retrofit instance implementing
 * this interface to go live.
 */
interface DocumentApiService {

    @POST("api/documents/config")
    suspend fun getDocumentConfig(): Response<DocumentConfigResponseDto>

    @Multipart
    @POST("api/documents/upload")
    suspend fun uploadDocument(
        @Part("doc_cn") docCode: okhttp3.RequestBody,
        @Part images: List<MultipartBody.Part>
    ): Response<ResponseBody>
}
