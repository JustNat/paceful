package com.g3tech.paceful.ui.shared

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.tooling.preview.Preview
import com.g3tech.paceful.R
import com.g3tech.paceful.ui.theme.AppTheme

/** Top bar of detail screens: close button, title and an optional delete action ([onDelete] null hides it). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailTopAppBar(
    title: String,
    onBack: () -> Unit,
    onDelete: (() -> Unit)?,
    deleteContentDescription: String,
) {
    TopAppBar(
        title = { Text(title) },
        navigationIcon = {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = ImageVector.vectorResource(R.drawable.close_24),
                    contentDescription = stringResource(R.string.back),
                )
            }
        },
        actions = {
            if (onDelete != null) {
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = ImageVector.vectorResource(R.drawable.delete_24),
                        contentDescription = deleteContentDescription,
                        tint = MaterialTheme.colorScheme.error,
                    )
                }
            }
        },
        windowInsets = WindowInsets(0, 0, 0, 0),
    )
}

@Preview(showBackground = true)
@Composable
private fun DetailTopAppBarPreview() {
    AppTheme {
        DetailTopAppBar(title = "Study details", onBack = {}, onDelete = {}, deleteContentDescription = "Delete")
    }
}
