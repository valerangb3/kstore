package com.vgb3.kstore.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import com.vgb3.kstore.domain.model.settings.ThemeMode
import com.vgb3.kstore.presentation.VaultDetailViewModel
import com.vgb3.kstore.presentation.VaultFormViewModel
import com.vgb3.kstore.presentation.VaultViewModel
import com.vgb3.kstore.presentation.ui.screens.CreateRecordScreen
import com.vgb3.kstore.presentation.ui.screens.SettingsScreen
import com.vgb3.kstore.presentation.ui.screens.VaultDetailScreen
import com.vgb3.kstore.presentation.ui.screens.VaultScreen

@Composable
fun entryProvider(navigator: TopLevelBackStack, appThemeState: State<ThemeMode>): (NavKey) -> NavEntry<NavKey> = entryProvider {
    entry<AppRoute.VaultList> {
        val vm = viewModel<VaultViewModel>(factory = VaultViewModel.Factory)
        val recordTypes by vm.recordTypes.collectAsStateWithLifecycle()
        val vaultState by vm.vaultState.collectAsStateWithLifecycle()
        val pendingDelete by vm.pendingDelete.collectAsStateWithLifecycle()
        VaultScreen(
            modifier = Modifier.padding(
                start = 24.dp,
                end = 24.dp,
            ),
            recordTypes = recordTypes,
            vaultState = vaultState,
            pendingDelete = pendingDelete,
            onDeleteRequest = vm::onDeleteRequest,
            onNavigateToCreate = { type -> navigator.add(AppRoute.VaultCreate(type)) },
            onNavigateToDetailsScreen = { vaultId, recordType ->
                navigator.add(AppRoute.VaultDetails(vaultId, recordType))
            },
            onConfirmDelete = vm::onDeleteConfirm,
            onDismissDelete = vm::onDeleteDismiss
        )
    }
    entry<AppRoute.VaultCreate> { key ->
        val vm = viewModel<VaultFormViewModel>(factory = VaultFormViewModel.factory(key.type))
        val formState by vm.uiState.collectAsStateWithLifecycle()
        CreateRecordScreen(
            formState = formState,
            type = key.type,
            onSave = {
                vm.createVault {
                    if (navigator.currentKey == key) {
                        navigator.removeLast()
                    }
                }
            },
            onClose = { navigator.removeLast() },
            onInput = vm::onInput,
            onSelect = vm::onCategorySelected,
        )
    }
    entry<AppRoute.VaultDetails> { vault ->
        val vm = viewModel<VaultDetailViewModel>(factory = VaultDetailViewModel.factory(vault.vaultId))
        val state by vm.vaultDetailsUiState.collectAsStateWithLifecycle()
        VaultDetailScreen(
            state = state,
            vaultType = vault.recordType,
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
        SettingsScreen(appThemeState = appThemeState.value)
    }
}