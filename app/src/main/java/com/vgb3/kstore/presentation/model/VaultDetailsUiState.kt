package com.vgb3.kstore.presentation.model

sealed interface VaultDetailsUiState {
    data object Loading: VaultDetailsUiState
    data object NotFound: VaultDetailsUiState
    data object Error: VaultDetailsUiState
    data class Content(
        val data: DetailDataUi
    ): VaultDetailsUiState
}