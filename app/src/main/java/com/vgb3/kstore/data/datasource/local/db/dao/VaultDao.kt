package com.vgb3.kstore.data.datasource.local.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.vgb3.kstore.data.datasource.local.db.entities.VaultBankCardEntity
import com.vgb3.kstore.data.datasource.local.db.entities.VaultRecordTypeEntity
import com.vgb3.kstore.data.datasource.local.db.entities.VaultCategoryEntity
import com.vgb3.kstore.data.datasource.local.db.entities.VaultEntity
import com.vgb3.kstore.data.datasource.local.db.entities.VaultLoginEntity
import com.vgb3.kstore.data.datasource.local.db.entities.VaultItemDetailsEntity
import com.vgb3.kstore.data.datasource.local.db.entities.VaultSecureNoteEntity
import com.vgb3.kstore.data.datasource.local.db.entities.VaultUpdateEntity
import com.vgb3.kstore.data.datasource.local.db.exception.MissingVaultChildException
import com.vgb3.kstore.data.model.VaultData
import com.vgb3.kstore.data.model.output.VaultSummaryRowData
import com.vgb3.kstore.data.utils.map.toVaultBankCardEntity
import com.vgb3.kstore.data.utils.map.toVaultLoginEntity
import com.vgb3.kstore.data.utils.map.toVaultSecureNoteEntity
import com.vgb3.kstore.data.utils.map.toVaultUpdateEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface VaultDao {
    @Insert(entity = VaultEntity::class)
    suspend fun insertNewVault(vault: VaultEntity): Long

    @Insert(entity = VaultLoginEntity::class)
    suspend fun insertLoginVault(vaultLogin: VaultLoginEntity): Long

    @Insert(entity = VaultBankCardEntity::class)
    suspend fun insertBankCardVault(vaultBankCard: VaultBankCardEntity): Long

    @Insert(entity = VaultSecureNoteEntity::class)
    suspend fun insertSecureNoteVault(vaultSecureNote: VaultSecureNoteEntity): Long

    @Query("SELECT * FROM vault_table")
    fun getVaultSummaryItemsOld(): Flow<List<VaultEntity>>

    @Query("""
        SELECT
            vault.id,
            vault.title,
            vault.createdAt,
            vault.updatedAt,
            vault.isFavorite,
            vault.categoryId,
            vault.type,
            
            login.login AS login,
            note.note as noteText,
            CASE
                WHEN length(card.cardNumber) BETWEEN 10 AND 19
                    THEN substr(card.cardNumber, -4)
            END AS cardLastFour
            
        FROM vault_table AS vault
        LEFT JOIN vault_login_table as login
            ON login.vaultItemId = vault.id
            
        LEFT JOIN vault_bank_card_table as card
            ON card.vaultItemId = vault.id
        LEFT JOIN vault_secure_note_table as note
            ON note.vaultItemId = vault.id
    """)
    fun getVaultSummaryItems(): Flow<List<VaultSummaryRowData>>

    @Query("SELECT * FROM vault_login_table WHERE vaultItemId = :vaultLoginId")
    suspend fun getVaultLoginItem(vaultLoginId: Long): VaultLoginEntity

    @Transaction
    suspend fun insertVaultLoginItem(item: VaultEntity, login: VaultLoginEntity): Long {
        val generatedId = insertNewVault(item)
        insertLoginVault(login.copy(vaultItemId = generatedId))
        return generatedId
    }

    @Transaction
    suspend fun insertVaultBankCardItem(item: VaultEntity, bankCard: VaultBankCardEntity): Long {
        val generatedId = insertNewVault(item)
        insertBankCardVault(bankCard.copy(vaultItemId = generatedId))
        return generatedId
    }

    @Transaction
    suspend fun insertVaultSecureNoteItem(item: VaultEntity, secureNote: VaultSecureNoteEntity): Long {
        val generatedId = insertNewVault(item)
        insertSecureNoteVault(secureNote.copy(vaultItemId = generatedId))
        return generatedId
    }

    @Query("SELECT * FROM vault_category_table")
    fun getCategories(): Flow<List<VaultCategoryEntity>>

    @Query("SELECT * FROM record_types ORDER BY sortOrder")
    fun getTypes(): Flow<List<VaultRecordTypeEntity>>

    @Insert(entity = VaultCategoryEntity::class)
    suspend fun insertCategoryVault(category: List<VaultCategoryEntity>): List<Long>

    @Insert(entity = VaultRecordTypeEntity::class)
    suspend fun insertRecordType(category: List<VaultRecordTypeEntity>): List<Long>

    @Query("DELETE FROM vault_table WHERE id = :id")
    suspend fun deleteVaultItem(id: Long): Int

    @Transaction
    @Query("SELECT * FROM vault_table WHERE id = :vaultId")
    fun observeVaultDetails(vaultId: Long): Flow<VaultItemDetailsEntity?>

    @Update
    suspend fun updateLoginEntity(login: VaultLoginEntity): Int

    @Update
    suspend fun updateSecureNoteEntity(secureNote: VaultSecureNoteEntity): Int

    @Update
    suspend fun updateBankCardEntity(bankCard: VaultBankCardEntity): Int

    @Update(entity = VaultEntity::class)
    suspend fun updateVaultEntity(vault: VaultUpdateEntity): Int

    @Transaction
    suspend fun updateVault(vaultData: VaultData): Boolean {
        val parentUpdateResult = updateVaultEntity(vaultData.toVaultUpdateEntity())
        if (parentUpdateResult == 0) return false
        val childUpdateResult = when (vaultData) {
            is VaultData.VaultLogin -> updateLoginEntity(vaultData.toVaultLoginEntity())
            is VaultData.VaultSecureNote -> updateSecureNoteEntity(vaultData.toVaultSecureNoteEntity())
            is VaultData.VaultBankCard -> updateBankCardEntity(vaultData.toVaultBankCardEntity())
        }
        if (childUpdateResult == 0) throw MissingVaultChildException(vaultData.id)
        return true
    }
}