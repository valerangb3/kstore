package com.vgb3.kstore.domain.model.output

import com.vgb3.kstore.domain.model.VaultItem

data class VaultItemDetails(
    val vaultItem: VaultItem,
    val categoryKey: String?
)
