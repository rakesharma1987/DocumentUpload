package com.example.documentupload.ui.documentupload.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.documentupload.domain.model.DocumentItem
import com.example.documentupload.ui.theme.Burgundy
import com.example.documentupload.ui.theme.BurgundyTint

/**
 * One row of the document list (the "recyclerview" from the spec, implemented with Compose's
 * LazyColumn — the direct Compose equivalent). Shows the document title on the left and a
 * green-tick / pending status icon on the right. Tapping a row selects it as the active document.
 */
@Composable
fun DocumentListItem(
    document: DocumentItem,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Explicit (non-dynamic-theme) colors so the row stays legible regardless of the
    // device's Material You wallpaper-derived color scheme.
    val background = if (isSelected) BurgundyTint else Color(0xFFF2F2F2)
    val textColor = if (isSelected) Burgundy else Color(0xFF1A1A1A)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(background, RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Text(
            text = document.title,
            style = MaterialTheme.typography.bodyMedium,
            color = textColor,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
            modifier = Modifier.weight(1f)
        )
        DocumentStatusIcon(status = document.uploadStatus)
    }
}
