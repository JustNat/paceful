package com.g3tech.paceful.ui.study.components

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.unit.dp
import com.g3tech.paceful.R

@Composable
fun AddTopicButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    OutlinedButton(modifier = modifier.fillMaxWidth(), onClick = onClick) {
        Icon(
            imageVector = ImageVector.vectorResource(R.drawable.add_24),
            contentDescription = null,
        )
        Spacer(Modifier.width(8.dp))
        Text(stringResource(R.string.add_topic))
    }
}
