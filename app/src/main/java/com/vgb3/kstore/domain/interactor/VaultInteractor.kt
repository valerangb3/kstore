package com.vgb3.kstore.domain.interactor

import com.vgb3.kstore.domain.model.CreateVaultResult
import com.vgb3.kstore.domain.model.FieldErrorCode
import com.vgb3.kstore.domain.model.VaultField
import com.vgb3.kstore.domain.model.input.CreateVaultItem
import com.vgb3.kstore.domain.model.output.VaultItemDetails
import com.vgb3.kstore.domain.model.output.VaultItemSummary
import kotlinx.coroutines.flow.Flow

interface VaultInteractor {
    fun observeVaultItem(id: Long): Flow<VaultItemDetails?>
    fun validateField(field: VaultField, value: String): FieldErrorCode
    fun getVaultSummaryItems(): Flow<List<VaultItemSummary>>
    suspend fun createVaultItem(createVaultItem: CreateVaultItem): CreateVaultResult
    suspend fun deleteVaultItem(id: Long)
}