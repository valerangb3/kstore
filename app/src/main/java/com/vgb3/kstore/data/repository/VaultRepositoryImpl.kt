package com.vgb3.kstore.data.repository

import androidx.sqlite.SQLiteException
import com.vgb3.kstore.data.datasource.local.db.dao.VaultDao
import com.vgb3.kstore.data.datasource.local.db.entities.VaultEntity
import com.vgb3.kstore.data.datasource.local.db.exception.MissingVaultChildException
import com.vgb3.kstore.data.model.VaultItemType
import com.vgb3.kstore.data.utils.map.toVaultBankCardData
import com.vgb3.kstore.data.utils.map.toVaultBankCardEntity
import com.vgb3.kstore.data.utils.map.toVaultEntity
import com.vgb3.kstore.data.utils.map.toVaultItemDetails
import com.vgb3.kstore.data.utils.map.toVaultItemSummary
import com.vgb3.kstore.data.utils.map.toVaultLoginData
import com.vgb3.kstore.data.utils.map.toVaultLoginEntity
import com.vgb3.kstore.data.utils.map.toVaultSecureNoteData
import com.vgb3.kstore.data.utils.map.toVaultSecureNoteEntity
import com.vgb3.kstore.data.utils.map.toVaultSummaryData
import com.vgb3.kstore.domain.model.CreateVaultResult
import com.vgb3.kstore.domain.model.UpdateVaultResult
import com.vgb3.kstore.domain.model.VaultItem
import com.vgb3.kstore.domain.model.output.VaultItemDetails
import com.vgb3.kstore.domain.model.output.VaultItemSummary
import com.vgb3.kstore.domain.repository.VaultRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map

class VaultRepositoryImpl(
    private val vaultDao: VaultDao,
    private val coroutineDispatcher: CoroutineDispatcher = Dispatchers.IO
) : VaultRepository {

    private suspend fun loadIcon() {
        //TODO need implement load icon
    }

    private suspend fun createLoginItem(
        vaultEntity: VaultEntity,
        login: VaultItem.VaultLogin
    ): Long {
        return vaultDao.insertVaultLoginItem(
            item = vaultEntity,
            login = login
                .toVaultLoginData()
                .toVaultLoginEntity()
        )
    }

    private suspend fun createBankCardItem(
        vaultEntity: VaultEntity,
        bankCard: VaultItem.VaultBankCard
    ): Long {
        return vaultDao.insertVaultBankCardItem(
            item = vaultEntity,
            bankCard = bankCard
                .toVaultBankCardData()
                .toVaultBankCardEntity()
        )
    }

    private suspend fun createSecureNoteItem(
        vaultEntity: VaultEntity,
        secureNote: VaultItem.VaultSecureNote
    ): Long {
        return vaultDao.insertVaultSecureNoteItem(
            item = vaultEntity,
            secureNote = secureNote
                .toVaultSecureNoteData()
                .toVaultSecureNoteEntity()
        )
    }

    override fun getVaultSummaryItems(): Flow<List<VaultItemSummary>> {
        return vaultDao.getVaultSummaryItems()
            .map { vaultSummaryRow ->
                vaultSummaryRow.map { row -> row.toVaultItemSummary() }
            }
            .flowOn(coroutineDispatcher)
    }

    override suspend fun createVaultItem(vaultItem: VaultItem): CreateVaultResult.Save {
        val type = when (vaultItem) {
            is VaultItem.VaultLogin -> VaultItemType.LOGIN
            is VaultItem.VaultBankCard -> VaultItemType.BANK_CARD
            is VaultItem.VaultSecureNote -> VaultItemType.SECURE_NOTE
        }
        val vaultEntity = vaultItem
            .toVaultSummaryData(type)
            .toVaultEntity()

        return try {
            val vaultId = when (vaultItem) {
                is VaultItem.VaultLogin -> createLoginItem(vaultEntity, vaultItem)
                is VaultItem.VaultBankCard -> createBankCardItem(vaultEntity, vaultItem)
                is VaultItem.VaultSecureNote -> createSecureNoteItem(vaultEntity, vaultItem)
            }
            CreateVaultResult.Success(vaultId)
        } catch (_: SQLiteException) {
            CreateVaultResult.Failure
        }
    }

    override suspend fun deleteVaultItem(id: Long) {
        vaultDao.deleteVaultItem(id)
    }

    override fun observeVaultItem(id: Long): Flow<VaultItemDetails?> {
        return vaultDao
            .observeVaultDetails(id)
            .map { it?.toVaultItemDetails() }
            .flowOn(coroutineDispatcher)
    }

    override suspend fun updateVaultItem(vaultItem: VaultItem): UpdateVaultResult {
        val vaultData = when (vaultItem) {
            is VaultItem.VaultLogin -> vaultItem.toVaultLoginData()
            is VaultItem.VaultBankCard -> vaultItem.toVaultBankCardData()
            is VaultItem.VaultSecureNote -> vaultItem.toVaultSecureNoteData()
        }
        return try {
            val result = vaultDao.updateVault(vaultData)
            if (result) UpdateVaultResult.UPDATED
            else UpdateVaultResult.NOT_FOUND
        } catch (_: SQLiteException) {
            UpdateVaultResult.UPDATE_FAILED
        } catch (_: MissingVaultChildException) {
            UpdateVaultResult.UPDATE_FAILED
        }
    }
}