package com.vgb3.kstore.presentation.model

import com.vgb3.kstore.presentation.ui.model.DropdownOption

data class VaultFormUiState(
    val form: RecordFormUiState? = null,
    val categories: List<DropdownOption> = emptyList(),
    val isSaving: Boolean = false,
    val canSave: Boolean = false,
)