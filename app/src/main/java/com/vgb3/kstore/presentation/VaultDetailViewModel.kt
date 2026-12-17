package com.vgb3.kstore.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.vgb3.kstore.domain.interactor.VaultInteractor
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import com.vgb3.kstore.KStoreApplication
import com.vgb3.kstore.presentation.utils.map.toDetailDataUi
import com.vgb3.kstore.presentation.model.VaultDetailsUiState
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class VaultDetailViewModel(
    vaultInteractor: VaultInteractor,
    vaultId: Long
): ViewModel() {
    val vaultDetailsUiState: StateFlow<VaultDetailsUiState> = vaultInteractor
        .observeVaultItem(vaultId)
        .map { details ->
            details?.let {
                VaultDetailsUiState.Content(it.toDetailDataUi())
            } ?: VaultDetailsUiState.NotFound
        }
        .catch { emit(VaultDetailsUiState.Error) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = VaultDetailsUiState.Loading
        )

    companion object {
        fun factory(vaultId: Long): ViewModelProvider.Factory {
            return viewModelFactory {
                initializer {
                    val vaultInteractor = (this[APPLICATION_KEY] as KStoreApplication).diContainer.provideVaultInteractor()
                    VaultDetailViewModel(vaultInteractor, vaultId)
                }
            }
        }
    }
}