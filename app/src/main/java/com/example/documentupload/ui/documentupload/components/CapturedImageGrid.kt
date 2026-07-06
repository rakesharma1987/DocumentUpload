package com.example.documentupload.ui.documentupload.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.documentupload.R
import com.example.documentupload.domain.model.CapturedImage
import com.example.documentupload.ui.theme.Burgundy

/**
 * Top-of-screen grid ("gridview") of images captured so far for the currently selected
 * document. Each thumbnail carries a delete icon that removes it from the list.
 */
@Composable
fun CapturedImageGrid(
    images: List<CapturedImage>,
    onDelete: (imageId: String) -> Unit,
    modifier: Modifier = Modifier
) {
    if (images.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .padding(24.dp),
        ) {
            Text(
                text = "No images captured yet for this document.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = modifier.fillMaxWidth(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(12.dp)
    ) {
        items(images, key = { it.id }) { image ->
            CapturedImageCell(image = image, onDelete = { onDelete(image.id) })
        }
    }
}

@Composable
private fun CapturedImageCell(image: CapturedImage, onDelete: () -> Unit) {
    Box(
        modifier = Modifier
            .padding(10.dp)
            .aspectRatio(0.85f)
    ) {
        AsyncImage(
            model = image.uri,
            contentDescription = stringResource(R.string.content_desc_captured_image),
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(12.dp))
        )
        IconButton(
            onClick = onDelete,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(6.dp)
                .size(32.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Delete,
                contentDescription = stringResource(R.string.content_desc_delete_image),
                tint = Burgundy,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
