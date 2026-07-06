package com.example.documentupload.di

import android.content.Context
import com.example.documentupload.data.remote.mock.DocumentMockDataSource
import com.example.documentupload.data.repository.DocumentRepositoryImpl
import com.example.documentupload.domain.repository.DocumentRepository
import com.google.gson.Gson

/**
 * Lightweight manual DI container (no Hilt/Dagger dependency needed for this scope).
 * Provides a single [DocumentRepository] instance backed by the mock data source.
 *
 * To switch to a real backend: build a Retrofit instance + a
 * `DocumentApiService`-backed [DocumentRepository] implementation here instead.
 */
class AppContainer(context: Context) {

    private val appContext = context.applicationContext
    private val gson = Gson()
    private val mockDataSource = DocumentMockDataSource(appContext, gson)

    val documentRepository: DocumentRepository = DocumentRepositoryImpl(mockDataSource)
}
