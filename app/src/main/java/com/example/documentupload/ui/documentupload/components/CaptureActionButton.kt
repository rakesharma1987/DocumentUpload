package com.example.documentupload.ui.documentupload.components

import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.documentupload.R
import com.example.documentupload.ui.documentupload.ActionButtonMode
import com.example.documentupload.ui.theme.Burgundy

/**
 * Single bottom-end action button that toggles between camera (default) and tick/upload
 * once the minimum required number of images has been captured for the selected document.
 */
@Composable
fun CaptureActionButton(
    mode: ActionButtonMode,
    isUploading: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (mode == ActionButtonMode.HIDDEN) return

    FloatingActionButton(
        onClick = onClick,
        modifier = modifier,
        containerColor = Color.White
    ) {
        if (isUploading) {
            CircularProgressIndicator(
                modifier = Modifier.size(ActionIconSize),
                strokeWidth = 2.dp,
                color = Burgundy
            )
        } else when (mode) {
            ActionButtonMode.CAMERA -> Icon(
                imageVector = Icons.Default.CameraAlt,
                contentDescription = stringResource(R.string.content_desc_camera),
                tint = Burgundy,
                modifier = Modifier.size(ActionIconSize)
            )
            ActionButtonMode.UPLOAD -> Icon(
                imageVector = Icons.Default.Check,
                contentDescription = stringResource(R.string.content_desc_upload),
                tint = Burgundy,
                modifier = Modifier.size(ActionIconSize)
            )
            ActionButtonMode.HIDDEN -> Unit
        }
    }
}

/**
 * Small secondary button shown alongside [CaptureActionButton] for optional (minCount == 0)
 * documents the user hasn't touched yet: lets them move on without capturing anything.
 */
@Composable
fun SkipActionButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    FloatingActionButton(
        onClick = onClick,
        modifier = modifier,
        containerColor = Color.White
    ) {
        Icon(
            imageVector = Icons.Default.SkipNext,
            contentDescription = stringResource(R.string.content_desc_skip),
            tint = Burgundy,
            modifier = Modifier.size(ActionIconSize)
        )
    }
}

private val ActionIconSize = 24.dp
