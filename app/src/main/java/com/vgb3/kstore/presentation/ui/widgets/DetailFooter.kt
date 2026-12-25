package com.vgb3.kstore.presentation.ui.widgets

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vgb3.kstore.R
import com.vgb3.kstore.presentation.model.DetailFooterUi
import com.vgb3.kstore.ui.theme.KStoreTheme

@Composable
fun DetailFooter(
    data: DetailFooterUi,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = "${stringResource(R.string.created)} ${data.created}",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            lineHeight = 17.sp,
            fontSize = 12.sp,
            fontWeight = FontWeight.Normal,
            overflow = TextOverflow.Ellipsis
        )
        data.updated?.let {
            Text(
                text = "${stringResource(R.string.updated)} $it",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                lineHeight = 17.sp,
                fontSize = 12.sp,
                fontWeight = FontWeight.Normal,
                overflow = TextOverflow.Ellipsis
            )
        }

    }
}