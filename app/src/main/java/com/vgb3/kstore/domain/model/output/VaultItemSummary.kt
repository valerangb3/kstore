package com.vgb3.kstore.domain.model.output

import kotlinx.serialization.Serializable

@Serializable
enum class VaultRecordType {
    LOGIN, BANK_CARD, SECURE_NOTE
}

data class VaultItemSummary(
    val id: Long,
    val title: String,
    val subTitle: String?,
    val createdAt: Long,
    val updatedAt: Long,
    val isFavorite: Boolean,
    val categoryId: Int?,
    val type: VaultRecordType,
)
