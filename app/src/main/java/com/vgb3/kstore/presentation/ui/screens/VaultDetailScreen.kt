package com.vgb3.kstore.presentation.ui.screens

import android.content.ClipData
import android.os.PersistableBundle
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vgb3.kstore.R
import com.vgb3.kstore.domain.model.VaultField
import com.vgb3.kstore.domain.model.VaultItem
import com.vgb3.kstore.domain.model.output.VaultRecordType
import com.vgb3.kstore.presentation.model.DetailDataUi
import com.vgb3.kstore.presentation.model.DetailFieldUi
import com.vgb3.kstore.presentation.model.DetailFieldsUi
import com.vgb3.kstore.presentation.model.DetailFooterUi
import com.vgb3.kstore.presentation.model.DetailHeaderUi
import com.vgb3.kstore.presentation.model.VaultDetailsUiState
import com.vgb3.kstore.presentation.ui.widgets.Buttons.PrimaryButton
import com.vgb3.kstore.presentation.ui.widgets.CommonTopBar
import com.vgb3.kstore.presentation.ui.widgets.DetailField
import com.vgb3.kstore.presentation.ui.widgets.DetailFooter
import com.vgb3.kstore.presentation.ui.widgets.VaultEmptyState
import com.vgb3.kstore.presentation.ui.widgets.Favorites
import com.vgb3.kstore.presentation.ui.widgets.GroupContent
import com.vgb3.kstore.presentation.ui.widgets.RecordErrorIcon
import com.vgb3.kstore.presentation.ui.widgets.VaultItemAvatar
import com.vgb3.kstore.presentation.ui.widgets.utils.RecordTypeStyle
import com.vgb3.kstore.presentation.ui.widgets.utils.styleFor
import com.vgb3.kstore.presentation.utils.formatCardNumber
import com.vgb3.kstore.presentation.utils.formatDateTime
import com.vgb3.kstore.presentation.utils.initialsForTitle
import com.vgb3.kstore.presentation.utils.map.toCategoryTitleRes
import com.vgb3.kstore.presentation.utils.map.toLabelRes
import com.vgb3.kstore.ui.theme.KStoreIcons
import com.vgb3.kstore.ui.theme.KStoreTheme
import kotlinx.coroutines.launch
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
            headerData.categoryKey?.let { key ->
                Text(
                    text = stringResource(key.toCategoryTitleRes()),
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
private fun VaultDetailErrorContent(
    title: String,
    description: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    mainIcon: @Composable () -> Unit,
) {
    VaultEmptyState(
        modifier = modifier,
        action = {
            PrimaryButton(
                onClick = onBack,
                modifier = Modifier.fillMaxWidth(),
                content = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            modifier = Modifier.size(14.dp),
                            contentDescription = null,
                            painter = painterResource(R.drawable.bulleted_list_icon)
                        )
                        Text(
                            text = stringResource(R.string.to_record_list) ,
                            fontSize = 16.sp,
                        )
                    }
                }
            )
        },
        title = title,
        description = description,
        topEndIcon = {
            Icon(
                painter = painterResource(R.drawable.card_lock_icon),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        },
        bottomStartIcon = {
            Icon(
                painter = painterResource(R.drawable.key_icon),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        },
        mainIcon = mainIcon,
    )
}

@Composable
fun VaultDetailScreen(
    state: VaultDetailsUiState,
    vaultType: VaultRecordType,
    onBack: () -> Unit
) {
    val style = styleFor(vaultType)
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
        Box(modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
            .consumeWindowInsets(innerPadding)
        ) {
            when (state) {
                is VaultDetailsUiState.Content -> {
                    VaultContentDetail(
                        modifier = Modifier.padding(
                            top = 16.dp,
                            start = 16.dp,
                            end = 16.dp,
                        ),
                        detailData = state.data,
                        style = style,
                    )
                }
                VaultDetailsUiState.Loading -> CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center)
                )
                VaultDetailsUiState.NotFound -> VaultDetailErrorContent(
                    onBack = onBack,
                    title = stringResource(R.string.error_record_not_found_title),
                    description = stringResource(R.string.error_record_not_found_description),
                    mainIcon = {
                        Icon(
                            painter = painterResource(R.drawable.folder_not_found),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                )
                VaultDetailsUiState.Error -> VaultDetailErrorContent(
                    onBack = onBack,
                    title = stringResource(R.string.error_loading_record_title),
                    description = stringResource(R.string.error_loading_record_description),
                    mainIcon = { RecordErrorIcon() }
                )
            }
        }
    }
}

@Composable
fun VaultContentDetail(
    detailData: DetailDataUi,
    style: RecordTypeStyle,
    modifier: Modifier = Modifier,
) {
    val clipboard = LocalClipboard.current
    val scope = rememberCoroutineScope()
    fun copyField(label: String, value: String, sensitive: Boolean) {

        val clip = ClipData.newPlainText(label, value)
        if (sensitive) {
            clip.description.extras = PersistableBundle().apply {
                putBoolean("android.content.extra.IS_SENSITIVE", true)
            }
        }
        scope.launch { clipboard.setClipEntry(ClipEntry(clip)) }
    }
    Column(
        modifier = modifier.verticalScroll(rememberScrollState()),
    ) {
        GroupContent(
            contentPadding = PaddingValues(12.dp)
        ) {
            DetailHeader(
                headerData = detailData.headerUi,
                style = style,
            )
        }
        Spacer(modifier = Modifier.height(14.dp))
        GroupContent(
            contentPadding = PaddingValues(horizontal = 12.dp)
        ) {
            Column {
                detailData.fieldsUi.items.forEachIndexed { index, detailDataUi ->
                    if (index > 0) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    }
                    var isVisible by remember(detailDataUi.vaultField) { mutableStateOf(false) }

                    val value = detailDataUi.value
                    val label = stringResource(detailDataUi.vaultField.toLabelRes())
                    val displayValue = when (detailDataUi.vaultField) {
                        VaultField.BANK_CARD_NUMBER -> formatCardNumber(value, masked = !isVisible)
                        VaultField.LOGIN_VAULT_PASSWORD -> if (isVisible) value else "••••••••"
                        VaultField.BANK_CARD_CVV -> if (isVisible) value else "•".repeat(value.count(Char::isDigit))
                        else -> value
                    }

                    val actions: (@Composable RowScope.() -> Unit)? = when (detailDataUi.vaultField) {
                        VaultField.LOGIN_VAULT_LOGIN ->  {
                            {
                                IconButton(onClick = { copyField(label, value, false) }) {
                                    Icon(
                                        painter = painterResource(R.drawable.copy),
                                        contentDescription = stringResource(R.string.copy_login_description),
                                        tint = KStoreTheme.colors.placeholderText
                                    )
                                }
                            }
                        }
                        VaultField.LOGIN_VAULT_PASSWORD -> {
                            {
                                IconButton(onClick = { isVisible = !isVisible }) {
                                    Icon(
                                        imageVector = if (isVisible) {
                                            Icons.Outlined.Visibility
                                        } else {
                                            Icons.Outlined.VisibilityOff
                                        },
                                        contentDescription = stringResource(
                                            if (isVisible) {
                                                R.string.hide_password
                                            } else {
                                                R.string.show_password
                                            }
                                        ),
                                        tint = KStoreTheme.colors.placeholderText
                                    )
                                }
                                IconButton(onClick = { copyField(label, value, true) }) {
                                    Icon(
                                        painter = painterResource(R.drawable.copy),
                                        contentDescription = stringResource(R.string.copy_password_description),
                                        tint = KStoreTheme.colors.placeholderText
                                    )
                                }
                            }
                        }
                        VaultField.BANK_CARD_NUMBER -> {
                            {
                                IconButton(onClick = { isVisible = !isVisible }) {
                                    Icon(
                                        imageVector = if (isVisible) {
                                            Icons.Outlined.Visibility
                                        } else {
                                            Icons.Outlined.VisibilityOff
                                        },
                                        contentDescription = stringResource(
                                            if (isVisible) {
                                                R.string.hide_bank_card_number
                                            } else {
                                                R.string.show_bank_card_number
                                            }
                                        ),
                                        tint = KStoreTheme.colors.placeholderText
                                    )
                                }
                                IconButton(onClick = { copyField(label, value, true) }) {
                                    Icon(
                                        painter = painterResource(R.drawable.copy),
                                        contentDescription = stringResource(R.string.copy_card_number_description),
                                        tint = KStoreTheme.colors.placeholderText
                                    )
                                }
                            }
                        }
                        VaultField.BANK_CARD_CVV -> {
                            {
                                IconButton(onClick = { isVisible = !isVisible }) {
                                    Icon(
                                        imageVector = if (isVisible) {
                                            Icons.Outlined.Visibility
                                        } else {
                                            Icons.Outlined.VisibilityOff
                                        },
                                        contentDescription = stringResource(
                                            if (isVisible) {
                                                R.string.hide_cvv
                                            } else {
                                                R.string.show_cvv
                                            }
                                        ),
                                        tint = KStoreTheme.colors.placeholderText
                                    )
                                }
                                IconButton(onClick = { copyField(label, value, true) }) {
                                    Icon(
                                        painter = painterResource(R.drawable.copy),
                                        contentDescription = stringResource(R.string.copy_cvv_description),
                                        tint = KStoreTheme.colors.placeholderText
                                    )
                                }
                            }
                        }
                        VaultField.SECURE_NOTE_TEXT -> {
                            {
                                IconButton(onClick = { copyField(label, value, true) }) {
                                    Icon(
                                        painter = painterResource(R.drawable.copy),
                                        contentDescription = stringResource(R.string.copy_secure_note_description),
                                        tint = KStoreTheme.colors.placeholderText
                                    )
                                }
                            }
                        }
                        else -> null
                    }
                    DetailField(
                        label = label,
                        vaultField = detailDataUi.vaultField,
                        actions = actions,
                        displayValue = displayValue
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        DetailFooter(detailData.footerUi)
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

    val detailDataLogin = DetailDataUi(
        headerUi = DetailHeaderUi(
            title = vaultItem.title,
            categoryKey = "PERSONAL",
            recordType = VaultRecordType.LOGIN,
            isFavorite = vaultItem.isFavorite
        ),
        fieldsUi = DetailFieldsUi(
            items = listOf(
                DetailFieldUi(
                    value = vaultItem.url,
                    vaultField = VaultField.LOGIN_VAULT_URL
                ),
                DetailFieldUi(
                    value = vaultItem.login,
                    vaultField = VaultField.LOGIN_VAULT_LOGIN
                ),
                DetailFieldUi(
                    value = vaultItem.password,
                    vaultField = VaultField.LOGIN_VAULT_PASSWORD
                )
            )
        ),
        footerUi = DetailFooterUi(
            created = formatDateTime(now),
            updated = formatDateTime(now)
        )
    )
    val detailDataBank = DetailDataUi(
        headerUi = DetailHeaderUi(
            title = "T-Bank",
            categoryKey = "WORK",
            recordType = VaultRecordType.BANK_CARD,
            isFavorite = true
        ),
        fieldsUi = DetailFieldsUi(
            items = listOf(
                DetailFieldUi(
                    value = "Valery Karev".uppercase(getDefault()),
                    vaultField = VaultField.BANK_CARD_HOLDER
                ),
                DetailFieldUi(
                    //"•••• •••• •••• ••••"
                    value = "1234234534564567",
                    vaultField = VaultField.BANK_CARD_NUMBER
                ),
                DetailFieldUi(
                    value = "08/29",
                    vaultField = VaultField.BANK_CARD_EXPIRY
                ),
                DetailFieldUi(
                    value = "1234",
                    vaultField = VaultField.BANK_CARD_CVV
                )
            )
        ),
        footerUi = DetailFooterUi(
            created = formatDateTime(now),
            updated = null
        )
    )

    val detailDataSecure = DetailDataUi(
        headerUi = DetailHeaderUi(
            title = "Wi-fi",
            categoryKey = "FINANCE",
            recordType = VaultRecordType.SECURE_NOTE,
            isFavorite = false
        ),
        fieldsUi = DetailFieldsUi(
            items = listOf(
                DetailFieldUi(
                    value = "пароль от wifi: qwerty\nподсказка: iq\nip: 188.168.0.1\n".repeat(12),
                    vaultField = VaultField.SECURE_NOTE_TEXT
                )
            )
        ),
        footerUi = DetailFooterUi(
            created = formatDateTime(now - 86_400_000L),
            updated = formatDateTime(now)
        )
    )
    val uiState = VaultDetailsUiState.Content(detailDataBank)
    KStoreTheme {
        VaultDetailScreen(
            state = uiState,
            vaultType = uiState.data.headerUi.recordType,
            onBack = {}
        )
    }
}