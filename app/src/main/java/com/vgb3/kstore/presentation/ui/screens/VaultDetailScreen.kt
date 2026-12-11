package com.vgb3.kstore.presentation.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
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
import com.vgb3.kstore.domain.model.VaultField
import com.vgb3.kstore.domain.model.output.VaultItem
import com.vgb3.kstore.domain.model.output.VaultRecordType
import com.vgb3.kstore.presentation.model.DetailDataUi
import com.vgb3.kstore.presentation.model.DetailFieldUi
import com.vgb3.kstore.presentation.model.DetailFieldsUi
import com.vgb3.kstore.presentation.model.DetailFooterUi
import com.vgb3.kstore.presentation.model.DetailHeaderUi
import com.vgb3.kstore.presentation.ui.widgets.CommonTopBar
import com.vgb3.kstore.presentation.ui.widgets.DetailField
import com.vgb3.kstore.presentation.ui.widgets.Favorites
import com.vgb3.kstore.presentation.ui.widgets.GroupContent
import com.vgb3.kstore.presentation.ui.widgets.VaultItemAvatar
import com.vgb3.kstore.presentation.ui.widgets.utils.RecordTypeStyle
import com.vgb3.kstore.presentation.ui.widgets.utils.styleFor
import com.vgb3.kstore.presentation.utils.initialsForTitle
import com.vgb3.kstore.ui.theme.KStoreIcons
import com.vgb3.kstore.ui.theme.KStoreTheme
import java.util.Locale.getDefault

@Composable
private fun DetailHeader(
    headerData: DetailHeaderUi,
    modifier: Modifier = Modifier,
    style: RecordTypeStyle = RecordTypeStyle(
        R.string.type_unknown,
        R.string.type_unknown_sub,
        KStoreIcons.UnknownNote,
        MaterialTheme.colorScheme.onSurfaceVariant,
        MaterialTheme.colorScheme.surfaceVariant
    ),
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
            initials = if (headerData.recordType == VaultRecordType.LOGIN && headerData.title.isNotBlank())
                initialsForTitle(headerData.title)
            else
                "",
            shape = avatarShape
        )
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = headerData.title.ifBlank { stringResource(R.string.vault_item_untitled) },
                maxLines = 1,
                fontSize = 16.sp,
                overflow = TextOverflow.Ellipsis,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.bodyLarge,
                lineHeight = 22.sp
            )
            headerData.categoryText?.let { text ->
                Text(
                    text = text,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Normal,
                    lineHeight = 18.sp
                )
            }
        }
        Favorites(
            inFavourite = headerData.isFavorite,
            onClick = {},
            tint = style.tint
        )
    }
}



@Composable
fun VaultDetailScreen(
    detailData: DetailDataUi,
    onBack: () -> Unit
) {
    val style = styleFor(detailData.headerUi.recordType)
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
                title = stringResource(style.title),
                modifier = Modifier,
            )
        }
    ) { innerPadding ->
            VaultContentDetail(
                detailData = detailData,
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
    detailData: DetailDataUi,
    style: RecordTypeStyle,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        GroupContent(
            contentPadding = PaddingValues(12.dp)
        ) {
            DetailHeader(
                headerData = detailData.headerUi,
                style = style,
            )
        }
        GroupContent(
            contentPadding = PaddingValues(horizontal = 12.dp)
        ) {
            Column {
                detailData.fieldsUi.items.forEachIndexed { index, detailDataUi ->
                    if (index > 0) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    }
                    val actions: (@Composable RowScope.() -> Unit)? = when (detailDataUi.vaultField) {
                        VaultField.LOGIN_VAULT_LOGIN ->  {
                            {
                                IconButton(onClick = {}) {
                                    Icon(
                                        painter = painterResource(R.drawable.copy),
                                        contentDescription = "Копировать логин"
                                    )
                                }
                            }
                        }
                        VaultField.LOGIN_VAULT_PASSWORD -> {
                            {
                                IconButton(onClick = {}) {
                                    Icon(
                                        painter = painterResource(R.drawable.copy),
                                        contentDescription = "Копировать логин"
                                    )
                                }
                            }
                        }
                        VaultField.BANK_CARD_NUMBER -> {
                            {
                                IconButton(onClick = {}) {
                                    Icon(
                                        painter = painterResource(R.drawable.copy),
                                        contentDescription = "Копировать логин"
                                    )
                                }
                            }
                        }
                        VaultField.BANK_CARD_CVV -> {
                            {
                                IconButton(onClick = {}) {
                                    Icon(
                                        painter = painterResource(R.drawable.copy),
                                        contentDescription = "Копировать логин"
                                    )
                                }
                            }
                        }
                        else -> null
                    }
                    DetailField(
                        field = detailDataUi,
                        actions = actions
                    )
                }
            }
        }
    }
}

@Preview
@Composable
private fun DetailHeaderPreview() {
    val now = System.currentTimeMillis()
    val vaultItem = VaultItem.VaultLogin(
        id = 0L,
        title = "GitHub Work",
        url = "ya.ru",
        login = "foo",
        password = "bar",
        createdAt = now,
        updatedAt = now,
        isFavorite = true,
        categoryId = 1
    )
    val headerTitle = "Тестовая категория (придет из vm)"
    val detailDataLogin = DetailDataUi(
        headerUi = DetailHeaderUi(
            title = vaultItem.title,
            categoryText = headerTitle,
            recordType = VaultRecordType.LOGIN,
            isFavorite = vaultItem.isFavorite
        ),
        fieldsUi = DetailFieldsUi(
            items = listOf(
                DetailFieldUi(
                    label = stringResource(R.string.field_site_app),
                    value = vaultItem.url,
                    vaultField = VaultField.LOGIN_VAULT_URL
                ),
                DetailFieldUi(
                    label = stringResource(R.string.field_login_email),
                    value = vaultItem.login,
                    vaultField = VaultField.LOGIN_VAULT_LOGIN
                ),
                DetailFieldUi(
                    label = stringResource(R.string.field_password),
                    value = vaultItem.password,
                    vaultField = VaultField.LOGIN_VAULT_PASSWORD
                )
            )
        ),
        footerUi = DetailFooterUi(
            created = now.toString(),
            updated = now.toString()
        )
    )
    val detailDataBank = DetailDataUi(
        headerUi = DetailHeaderUi(
            title = "T-Bank",
            categoryText = "Личное",
            recordType = VaultRecordType.BANK_CARD,
            isFavorite = true
        ),
        fieldsUi = DetailFieldsUi(
            items = listOf(
                DetailFieldUi(
                    label = stringResource(R.string.field_card_holder),
                    value = "Valery Karev".uppercase(getDefault()),
                    vaultField = VaultField.BANK_CARD_HOLDER
                ),
                DetailFieldUi(
                    label = stringResource(R.string.field_card_number),
                    value = "•••• •••• •••• ••••",
                    vaultField = VaultField.BANK_CARD_NUMBER
                ),
                DetailFieldUi(
                    label = stringResource(R.string.field_card_expiry),
                    value = "08/29",
                    vaultField = VaultField.BANK_CARD_EXPIRY
                ),
                DetailFieldUi(
                    label = stringResource(R.string.field_cvv),
                    value = "•••",
                    vaultField = VaultField.BANK_CARD_CVV
                )
            )
        ),
        footerUi = DetailFooterUi(
            created = now.toString(),
            updated = now.toString()
        )
    )

    val detailDataSecure = DetailDataUi(
        headerUi = DetailHeaderUi(
            title = "Wi-fi",
            categoryText = "Работа",
            recordType = VaultRecordType.SECURE_NOTE,
            isFavorite = false
        ),
        fieldsUi = DetailFieldsUi(
            items = listOf(
                DetailFieldUi(
                    label = stringResource(R.string.field_note_text),
                    value = vaultItem.url,
                    vaultField = VaultField.SECURE_NOTE_TEXT
                )
            )
        ),
        footerUi = DetailFooterUi(
            created = now.toString(),
            updated = now.toString()
        )
    )

    KStoreTheme {
        VaultDetailScreen(
            detailData = detailDataLogin,
            onBack = {}
        )
    }
}