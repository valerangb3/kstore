package com.vgb3.kstore.presentation.ui.widgets

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.vgb3.kstore.R

@Composable
fun RecordErrorIcon(modifier: Modifier = Modifier) {
    Box(modifier = modifier.size(80.dp)) {
        Icon(
            modifier = Modifier.matchParentSize(),
            painter = painterResource(R.drawable.record_error),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary
        )
        Icon(
            modifier = Modifier.matchParentSize(),
            painter = painterResource(R.drawable.error_badge),
            contentDescription = null,
            tint = Color.Unspecified
        )
    }
}