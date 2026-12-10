package com.vgb3.kstore.presentation.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vgb3.kstore.R
import com.vgb3.kstore.domain.model.output.VaultItem
import com.vgb3.kstore.domain.model.output.VaultRecordType
import com.vgb3.kstore.presentation.ui.widgets.CommonTopBar
import com.vgb3.kstore.presentation.ui.widgets.Favorites
import com.vgb3.kstore.presentation.ui.widgets.VaultItemAvatar
import com.vgb3.kstore.presentation.ui.widgets.utils.RecordTypeStyle
import com.vgb3.kstore.presentation.ui.widgets.utils.styleFor
import com.vgb3.kstore.ui.theme.KStoreIcons
import com.vgb3.kstore.ui.theme.KStoreTheme

@Composable
private fun DetailHeader(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    inFavourite: Boolean = false,
    style: RecordTypeStyle = RecordTypeStyle(
        R.string.type_unknown,
        R.string.type_unknown_sub,
        KStoreIcons.UnknownNote,
        MaterialTheme.colorScheme.onSurfaceVariant,
        MaterialTheme.colorScheme.surfaceVariant
    ),
    avatarTitle: String = ""
) {
    val avatarShape = RoundedCornerShape(12.dp)
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        VaultItemAvatar(
            modifier = Modifier.size(44.dp),
            style = style,
            title = avatarTitle,
            shape = avatarShape
        )
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = label,
                maxLines = 1,
                fontSize = 16.sp,
                overflow = TextOverflow.Ellipsis,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.bodyLarge,
                lineHeight = 22.sp
            )
            Text(
                text = value,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall,
                fontSize = 13.sp,
                fontWeight = FontWeight.Normal,
                lineHeight = 18.sp
            )
        }
        Favorites(
            inFavourite = inFavourite,
            onClick = {},
            tint = style.tint
        )
    }
}


@Composable
fun VaultDetailScreen(
    vaultItem: VaultItem,
    onBack: () -> Unit
) {
    val recordType = when (vaultItem) {
        is VaultItem.VaultLogin -> VaultRecordType.LOGIN
        is VaultItem.VaultBankCard -> VaultRecordType.BANK_CARD
        is VaultItem.VaultSecureNote -> VaultRecordType.SECURE_NOTE
    }
    val style = styleFor(recordType)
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
            VaultContentDetail(
                vaultItem = vaultItem,
                style = style,
                modifier = Modifier
                    .padding(innerPadding)
                    .consumeWindowInsets(innerPadding)
                    .padding(
                        top = 16.dp,
                        start = 16.dp,
                        end = 16.dp,
                    )
            )
    }
}

@Composable
fun VaultContentDetail(
    vaultItem: VaultItem,
    style: RecordTypeStyle,
    modifier: Modifier = Modifier
) {
    val avatarTitle = if (vaultItem is VaultItem.VaultLogin)
        vaultItem.title
    else
        ""
    Column(modifier = modifier) {
        DetailHeader(
            avatarTitle = avatarTitle,
            style = style,
            label = "GitHub Work",
            value = "Работа",
            inFavourite = vaultItem.isFavorite
        )
    }
}

@Preview
@Composable
private fun DetailHeaderPreview() {
    val now = System.currentTimeMillis()
    val vaultItem = VaultItem.VaultLogin(
        id = 0L,
        title = "ya.ru",
        url = "ya.ru",
        login = "foo",
        password = "bar",
        createdAt = now,
        updatedAt = now,
        isFavorite = true,
        categoryId = 1
    )
    KStoreTheme {
        VaultDetailScreen(
            vaultItem = vaultItem,
            onBack = {}
        )
    }
}