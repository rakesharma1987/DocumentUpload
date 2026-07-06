package com.example.documentupload.ui.documentupload

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import com.example.documentupload.di.AppContainer
import com.example.documentupload.di.ViewModelFactory
import com.example.documentupload.ui.theme.DocumentUploadTheme

/**
 * Single-activity entry point. Hosts the Compose UI and wires up the ViewModel with its
 * (mocked, for now) repository dependency via a small manual DI container.
 */
class DocumentUploadActivity : ComponentActivity() {

    private val appContainer by lazy { AppContainer(applicationContext) }

    private val viewModel: DocumentUploadViewModel by viewModels {
        ViewModelFactory(appContainer.documentRepository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            DocumentUploadTheme {
                DocumentUploadScreen(viewModel = viewModel)
            }
        }
    }
}
