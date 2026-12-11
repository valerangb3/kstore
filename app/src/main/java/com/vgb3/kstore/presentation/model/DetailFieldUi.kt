package com.vgb3.kstore.presentation.model

import com.vgb3.kstore.domain.model.VaultField

data class DetailFieldUi(
    val label: String,
    val value: String,
    val vaultField: VaultField
)

data class DetailFieldsUi(
    val items: List<DetailFieldUi>
)
