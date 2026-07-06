package com.example.documentupload.ui.documentupload.components

import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.NotInterested
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.documentupload.R
import com.example.documentupload.domain.model.UploadStatus
import com.example.documentupload.ui.theme.StatusPending
import com.example.documentupload.ui.theme.StatusSkipped
import com.example.documentupload.ui.theme.StatusSuccess

/**
 * Green tick when captured + uploaded, a grey "skipped" icon for optional documents the user
 * chose not to capture, and a pending icon otherwise (matches the requirement: "if it is
 * captured and uploaded then a green tick and if it is not ... then pending icon").
 */
@Composable
fun DocumentStatusIcon(status: UploadStatus, modifier: Modifier = Modifier) {
    when (status) {
        UploadStatus.UPLOADED -> Icon(
            imageVector = Icons.Default.CheckCircle,
            contentDescription = stringResource(R.string.content_desc_uploaded),
            tint = StatusSuccess,
            modifier = modifier.size(24.dp)
        )
        UploadStatus.SKIPPED -> Icon(
            imageVector = Icons.Default.NotInterested,
            contentDescription = stringResource(R.string.content_desc_skipped),
            tint = StatusSkipped,
            modifier = modifier.size(24.dp)
        )
        else -> Icon(
            imageVector = Icons.Default.Schedule,
            contentDescription = stringResource(R.string.content_desc_pending),
            tint = StatusPending,
            modifier = modifier.size(24.dp)
        )
    }
}
