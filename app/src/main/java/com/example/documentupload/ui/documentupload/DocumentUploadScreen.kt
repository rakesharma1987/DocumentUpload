package com.example.documentupload.ui.documentupload

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.Arrangement
import com.example.documentupload.R
import com.example.documentupload.ui.documentupload.components.CaptureActionButton
import com.example.documentupload.ui.documentupload.components.CapturedImageGrid
import com.example.documentupload.ui.documentupload.components.DocumentCameraCaptureScreen
import com.example.documentupload.ui.documentupload.components.DocumentListItem
import com.example.documentupload.ui.documentupload.components.SkipActionButton
import com.example.documentupload.ui.theme.Burgundy

/**
 * [viewModel] is created and owned by the hosting Activity (via [com.example.documentupload.di.ViewModelFactory])
 * since it needs a [com.example.documentupload.domain.repository.DocumentRepository] dependency
 * that isn't available to a parameterless default factory.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DocumentUploadScreen(
    viewModel: DocumentUploadViewModel
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    // Whether the full-screen in-app camera (with the alignment guide drawn live on the
    // preview) is showing.
    var showCamera by remember { mutableStateOf(false) }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            showCamera = true
        } else {
            Toast.makeText(context, context.getString(R.string.msg_camera_permission_required), Toast.LENGTH_SHORT).show()
        }
    }

    // One-off messages (upload success/failure, max-reached, etc.) surfaced as toasts.
    LaunchedEffect(Unit) {
        viewModel.messages.collect { message ->
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
        }
    }

    if (showCamera) {
        DocumentCameraCaptureScreen(
            document = uiState.selectedDocument,
            onImageCaptured = { uri ->
                showCamera = false
                viewModel.onImageCaptured(uri)
            },
            onClose = { showCamera = false }
        )
        return
    }

    Scaffold(
        containerColor = Color.White,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.app_name)) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Burgundy,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White,
                    actionIconContentColor = Color.White
                )
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
                .padding(paddingValues)
        ) {
            when {
                uiState.isLoading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
                uiState.errorMessage != null -> {
                    Text(
                        text = "Failed to load documents: ${uiState.errorMessage}",
                        modifier = Modifier.align(Alignment.Center).padding(24.dp),
                        color = MaterialTheme.colorScheme.error
                    )
                }
                else -> {
                    Row(modifier = Modifier.fillMaxSize()) {
                        // Left: document list (LazyColumn == Compose's RecyclerView equivalent).
                        LazyColumn(
                            modifier = Modifier
                                .weight(0.42f)
                                .fillMaxHeight(),
                            contentPadding = PaddingValues(12.dp)
                        ) {
                            items(uiState.documents, key = { it.docCode }) { document ->
                                DocumentListItem(
                                    document = document,
                                    isSelected = document.docCode == uiState.selectedDocCode,
                                    onClick = { viewModel.selectDocument(document.docCode) },
                                    modifier = Modifier.padding(vertical = 4.dp)
                                )
                            }
                        }

                        VerticalDivider()

                        // Right: document name + min/max header, captured-image grid, and the camera/tick action button.
                        Box(
                            modifier = Modifier
                                .weight(0.58f)
                                .fillMaxHeight()
                        ) {
                            Column(modifier = Modifier.fillMaxSize()) {
                                uiState.selectedDocument?.let { document ->
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 12.dp)
                                    ) {
                                        Text(
                                            text = document.proofText,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            text = stringResource(
                                                R.string.label_captured_count,
                                                document.capturedCount,
                                                document.maxCount
                                            ) + " · " + stringResource(R.string.label_min_required, document.minCount),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    HorizontalDivider()
                                }

                                CapturedImageGrid(
                                    images = uiState.selectedDocument?.capturedImages.orEmpty(),
                                    onDelete = viewModel::onDeleteImage,
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth()
                                )
                            }

                            // Bottom-end action buttons: camera by default, tick once min captured
                            // (or immediately for duplicate documents). Optional (minCount == 0)
                            // documents that haven't been touched yet also get a skip button.
                            Row(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(20.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (uiState.showSkipButton) {
                                    SkipActionButton(onClick = viewModel::skipSelectedDocument)
                                }

                                CaptureActionButton(
                                    mode = uiState.actionButtonMode,
                                    isUploading = uiState.isUploading,
                                    onClick = {
                                        when (uiState.actionButtonMode) {
                                            ActionButtonMode.CAMERA -> {
                                                cameraPermissionLauncher.launch(android.Manifest.permission.CAMERA)
                                            }
                                            ActionButtonMode.UPLOAD -> viewModel.uploadSelectedDocument()
                                            ActionButtonMode.HIDDEN -> Unit
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
