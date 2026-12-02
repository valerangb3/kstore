package com.vgb3.kstore.presentation.ui.widgets

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.TextUnit.Companion
import androidx.compose.ui.unit.sp

@Composable
fun FieldLabel(
    text: String,
    modifier: Modifier = Modifier,
    required: Boolean = false,
) {
    Text(
        modifier = modifier,
        text = if (required)
            "$text *"
        else
            text,
        fontWeight = FontWeight.W600,
        fontSize = 14.sp,
    )
}