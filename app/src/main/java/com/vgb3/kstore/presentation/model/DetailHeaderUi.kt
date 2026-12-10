package com.vgb3.kstore.presentation.model

import com.vgb3.kstore.domain.model.output.VaultRecordType

data class DetailHeaderUi(
    val title: String,
    val recordType: VaultRecordType,
    val isFavorite: Boolean,
    val categoryText: String? = null,
)
