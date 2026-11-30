package com.vgb3.kstore.domain.interactor

import com.vgb3.kstore.domain.model.input.CreateVaultItem
import com.vgb3.kstore.domain.model.output.VaultItem
import com.vgb3.kstore.domain.model.output.VaultItemSummary
import com.vgb3.kstore.domain.repository.VaultRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext

class VaultInteractorImpl(
    private val vaultRepository: VaultRepository,
    private val coroutineDispatcher: CoroutineDispatcher = Dispatchers.IO
): VaultInteractor {
    override suspend fun createVaultItem(createVaultItem: CreateVaultItem): Long {
        val now = System.currentTimeMillis()
        val item = when(createVaultItem) {
            is CreateVaultItem.Login -> {
                //val vaultLogin = createVaultItem
                VaultItem.VaultLogin(
                    id = 0,
                    title = createVaultItem.title,
                    createdAt = now,
                    updatedAt = now,
                    isFavorite = false,
                    categoryId = createVaultItem.categoryId,
                    login = createVaultItem.login,
                    password = createVaultItem.password,
                    url = createVaultItem.url
                )
            }
            is CreateVaultItem.BankCard -> VaultItem.VaultBankCard(
                id = 0,
                title = createVaultItem.title,
                createdAt = now,
                updatedAt = now,
                isFavorite = false,
                categoryId = createVaultItem.categoryId,
                cardholderName = createVaultItem.cardholderName,
                cardNumber = createVaultItem.cardNumber,
                cvv = createVaultItem.cvv.toString(),
                expirationMonth = createVaultItem.expirationMonth,
                expirationYear = createVaultItem.expirationYear
            )
            is CreateVaultItem.SecureNote -> VaultItem.VaultSecureNote(
                id = 0,
                title = createVaultItem.title,
                createdAt = now,
                updatedAt = now,
                isFavorite = false,
                categoryId = createVaultItem.categoryId,
                note = createVaultItem.secret
            )
        }
        return withContext(coroutineDispatcher) {
            vaultRepository.createVaultItem(item)
        }
    }

    override fun getVaultSummaryItems(): Flow<List<VaultItemSummary>> {
        return vaultRepository
            .getVaultSummaryItems()
            .flowOn(coroutineDispatcher)
    }

    override suspend fun deleteVaultItem(id: Long) {
        withContext(coroutineDispatcher) {
            vaultRepository.deleteVaultItem(id)
        }
    }
}