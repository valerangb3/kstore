package com.vgb3.kstore.presentation.ui.widgets

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.vgb3.kstore.presentation.ui.widgets.utils.RecordTypeStyle

private val titleWhiteSpace = Regex("""\s+""")

private fun initialsForTitle(title: String) =
    title
        .split(titleWhiteSpace)
        .mapNotNull { word -> word.firstOrNull { it.isLetter() } }
        .take(2)
        .joinToString(separator = "") { it.uppercaseChar().toString() }

@Composable
private fun LoginInitials(
    initials: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Text(
        modifier = modifier,
        text = initials,
        style = MaterialTheme.typography.bodyLarge,
        fontWeight = FontWeight.SemiBold,
        color = color,
        maxLines = 1
    )
}

@Composable
fun VaultItemAvatar(
    style: RecordTypeStyle,
    modifier: Modifier = Modifier,
    title: String = "",
    shape: RoundedCornerShape = RoundedCornerShape(16.dp)
) {
    Box(
        modifier = modifier
            .background(style.container, shape),
        contentAlignment = Alignment.Center
    ) {
        val initials = if (title.isNotEmpty())
            initialsForTitle(title)
        else
            ""
        if (initials.isNotEmpty()) {
            LoginInitials(
                initials = initials,
                color = style.tint
            )
        } else {
            Icon(
                imageVector = style.icon,
                contentDescription = null,
                tint = style.tint
            )
        }
    }
}