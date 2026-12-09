package com.vgb3.kstore.presentation.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vgb3.kstore.R
import com.vgb3.kstore.domain.model.output.VaultItem
import com.vgb3.kstore.domain.model.output.VaultRecordType
import com.vgb3.kstore.presentation.ui.widgets.CommonTopBar
import com.vgb3.kstore.presentation.ui.widgets.Favorites
import com.vgb3.kstore.ui.theme.KStoreTheme

@Composable
private fun DetailField(
    label: String,
    value: String,
    recordType: VaultRecordType,
    modifier: Modifier = Modifier
) {
    Row(modifier = modifier) {
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = label,
                color = KStoreTheme.colors.labelText,
                style = MaterialTheme.typography.bodySmall
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
        Favorites(
            onClick = {}
        )
    }
}


@Composable
fun VaultDetailScreen(
    vaultLoginItem: VaultItem.VaultLogin,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            CommonTopBar(
                navigationIcon = {
                    IconButton(
                        modifier = Modifier.size(40.dp),
                        onClick = onBack
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.left_arrow_icon),
                            contentDescription = stringResource(R.string.app_back),
                            tint = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                },
                title = "Логин и пароль",
                modifier = Modifier,
            )
        }
    ) { innerPadding ->
        val contentModifier = Modifier
            .padding(innerPadding)
            .consumeWindowInsets(innerPadding)
            .padding(
                top = 16.dp,
                start = 16.dp,
                end = 16.dp,
            )
            //vaultLoginItems.
    }
}