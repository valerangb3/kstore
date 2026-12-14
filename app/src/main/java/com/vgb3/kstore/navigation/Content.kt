package com.vgb3.kstore.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import com.vgb3.kstore.R
import com.vgb3.kstore.domain.model.VaultField
import com.vgb3.kstore.domain.model.output.VaultItem
import com.vgb3.kstore.domain.model.output.VaultRecordType
import com.vgb3.kstore.presentation.VaultFormViewModel
import com.vgb3.kstore.presentation.VaultViewModel
import com.vgb3.kstore.presentation.model.DetailDataUi
import com.vgb3.kstore.presentation.model.DetailFieldUi
import com.vgb3.kstore.presentation.model.DetailFieldsUi
import com.vgb3.kstore.presentation.model.DetailFooterUi
import com.vgb3.kstore.presentation.model.DetailHeaderUi
import com.vgb3.kstore.presentation.ui.screens.CreateRecordScreen
import com.vgb3.kstore.presentation.ui.screens.SettingsScreen
import com.vgb3.kstore.presentation.ui.screens.VaultDetailScreen
import com.vgb3.kstore.presentation.ui.screens.VaultScreen
import com.vgb3.kstore.presentation.utils.formatDateTime

@Composable
fun entryProvider(
    vaultViewModel: VaultViewModel,
    vaultFormViewModel: VaultFormViewModel,
    navigator: TopLevelBackStack
): (NavKey) -> NavEntry<NavKey> = entryProvider {
    entry<AppRoute.VaultList> {
        VaultScreen(
            modifier = Modifier.padding(
                start = 24.dp,
                end = 24.dp,
            ),
            vaultViewModel,
            onNavigateToCreate = { type -> navigator.add(AppRoute.VaultCreate(type)) },
            onNavigateToDetailsScreen = { vaultId ->
                navigator.add(AppRoute.VaultDetails(vaultId))
            }
        )
    }
    entry<AppRoute.VaultCreate> { key ->
        CreateRecordScreen(
            type = key.type,
            vaultFormViewModel = vaultFormViewModel,
            onSave = {
                vaultFormViewModel.createVault {
                    if (navigator.currentKey == key) {
                        navigator.removeLast()
                    }
                }
            },
            onClose = { navigator.removeLast() }
        )
    }
    entry<AppRoute.VaultDetails> { vault ->
        //vault.vaultId
        //здесь нужно прокинуть при создании vm параметр vaultId
        //Вот тут будет state экрана: loading, content, error у нас пока будет content, остальные экраны чуть позже

        val now = System.currentTimeMillis()
        val vaultItem = VaultItem.VaultLogin(
            id = 0L,
            title = "ya.ru",
            url = "ya.ru",
            login = "foo",
            password = "bar",
            createdAt = now,
            updatedAt = now,
            isFavorite = false,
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
                created = formatDateTime(vaultItem.createdAt),
                updated = vaultItem.updatedAt
                    .takeIf { it != vaultItem.createdAt }
                    ?.let(::formatDateTime)
            )
        )
        VaultDetailScreen(
            detailData = detailDataLogin,
            onBack = {
                navigator.removeLast()
            }
        )
    }
    entry<AppRoute.VaultGenerator> {
        Text("Generator")
    }
    entry<AppRoute.VaultSecurity> {
        Text("Security")
    }
    entry<AppRoute.VaultSettings> {
        SettingsScreen()
    }
}