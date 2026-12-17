package com.vgb3.kstore.presentation.ui.widgets

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vgb3.kstore.domain.model.VaultField
import com.vgb3.kstore.presentation.model.DetailFieldUi
import com.vgb3.kstore.presentation.utils.map.toLabelRes
import com.vgb3.kstore.ui.theme.KStoreTheme

@Composable
fun DetailField(
    vaultField: VaultField,
    label: String,
    displayValue: String,
    modifier: Modifier = Modifier,
    actions: (@Composable RowScope.() -> Unit)? = null
) {
    Row(
        modifier = modifier
            .padding(vertical = 8.dp)
            .fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = label,
                color = KStoreTheme.colors.labelText,
                fontSize = 12.sp,
                lineHeight = 17.sp,
                fontWeight = FontWeight.Normal,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = displayValue,
                fontSize = 15.sp,
                lineHeight = 20.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = when (vaultField) {
                    VaultField.SECURE_NOTE_TEXT -> Int.MAX_VALUE
                    VaultField.BANK_CARD_NUMBER -> 2
                    else -> 1
                },
                overflow = TextOverflow.Ellipsis
            )
        }
        actions?.let { actionsContent ->
            actionsContent()
        }
    }
}

@Preview
@Composable
fun DetailFieldPreview() {
    val detailField1 = DetailFieldUi(
        value = "https://github.com",
        vaultField = VaultField.LOGIN_VAULT_URL
    )
    val detailField2 = DetailFieldUi(
        value = "alex@example.com",
        vaultField = VaultField.LOGIN_VAULT_LOGIN
    )
    val detailField3 = DetailFieldUi(
        value = "••••••••",
        vaultField = VaultField.LOGIN_VAULT_PASSWORD
    )
    KStoreTheme {
        Surface() {
            GroupContent(
                contentPadding = PaddingValues(horizontal = 12.dp)
            ) {
                Column {
                    DetailField(
                        label = stringResource(detailField1.vaultField.toLabelRes()),
                        vaultField = detailField1.vaultField,
                        displayValue = "https://github.com"
                    )
                    DetailField(
                        label = stringResource(detailField2.vaultField.toLabelRes()),
                        vaultField = detailField2.vaultField,
                        displayValue = "alex@example.com"
                    )
                    DetailField(
                        label = stringResource(detailField3.vaultField.toLabelRes()),
                        vaultField = detailField3.vaultField,
                        displayValue = "••••••••"
                    )
                }
            }
        }
    }
}