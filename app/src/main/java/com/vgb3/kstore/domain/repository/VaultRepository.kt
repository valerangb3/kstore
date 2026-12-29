package com.vgb3.kstore.domain.repository

import com.vgb3.kstore.domain.model.CreateVaultResult
import com.vgb3.kstore.domain.model.UpdateVaultResult
import com.vgb3.kstore.domain.model.VaultItem
import com.vgb3.kstore.domain.model.output.VaultItemDetails
import com.vgb3.kstore.domain.model.output.VaultItemSummary
import kotlinx.coroutines.flow.Flow

interface VaultRepository {

    fun observeVaultItem(id: Long): Flow<VaultItemDetails?>

    fun getVaultSummaryItems(): Flow<List<VaultItemSummary>>

    suspend fun createVaultItem(vaultItem: VaultItem): CreateVaultResult.Save

    suspend fun deleteVaultItem(id: Long)

    suspend fun updateVaultItem(vaultItem: VaultItem): UpdateVaultResult
}