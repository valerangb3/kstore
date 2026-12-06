package com.vgb3.kstore.data.repository

import com.vgb3.kstore.data.datasource.local.db.dao.VaultDao
import com.vgb3.kstore.data.datasource.local.db.entities.VaultEntity
import com.vgb3.kstore.data.datasource.local.db.entities.VaultLoginEntity
import com.vgb3.kstore.data.model.VaultItemType
import com.vgb3.kstore.data.model.output.VaultSummaryRowData
import com.vgb3.kstore.domain.model.output.VaultItem
import com.vgb3.kstore.domain.model.output.VaultItemSummary
import com.vgb3.kstore.domain.model.output.VaultRecordType
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert
import org.junit.Before
import org.junit.Test

class VaultRepositoryImplTest {
    private val vaultDao = mockk<VaultDao>()
    private val testDispatcher = StandardTestDispatcher()
    private lateinit var repository: VaultRepositoryImpl

    @Before
    fun setUp() {
        repository = VaultRepositoryImpl(
            vaultDao = vaultDao,
            coroutineDispatcher = testDispatcher
        )
    }

    @Test
    fun `should map vault item and return inserted row id`() = runTest(context = testDispatcher) {
        val now = System.currentTimeMillis()
        val vaultItem = VaultItem.VaultLogin(
            id = 0L,
            title = "ya.ru",
            url = "ya.ru",
            login = "foo",
            password = "bar",
            createdAt = now,
            updatedAt = now,
            isFavorite = false,
            categoryId = 1
        )

        val expectedVaultEntity = VaultEntity(
            id = vaultItem.id,
            title = vaultItem.title,
            createdAt = vaultItem.createdAt,
            updatedAt = vaultItem.updatedAt,
            isFavorite = false,
            categoryId = vaultItem.categoryId,
            type = VaultItemType.LOGIN
        )

        val expectedVaultLoginEntity = VaultLoginEntity(
            vaultItemId = vaultItem.id,
            login = vaultItem.login,
            password = vaultItem.password,
            urlString = vaultItem.url
        )

        coEvery {
            vaultDao.insertVaultLoginItem(expectedVaultEntity, expectedVaultLoginEntity)
        } returns 1L

        val result = repository.createVaultItem(vaultItem)
        Assert.assertEquals(1L, result)

        coVerify(exactly = 1) {
            vaultDao.insertVaultLoginItem(expectedVaultEntity, expectedVaultLoginEntity)
        }
    }

    @Test
    fun `should map vault entities to vault items`() = runTest(context = testDispatcher) {
        val now = System.currentTimeMillis()
        val entities = listOf(
            VaultSummaryRowData(
                id = 1L,
                title = "Yandex",
                createdAt = now,
                updatedAt = now,
                isFavorite = false,
                categoryId = 1,
                type = VaultItemType.LOGIN,
                login = "alex",
                cardLastFour = null,
                noteText = null
            ),
            VaultSummaryRowData(
                id = 2L,
                title = "Google",
                createdAt = now,
                updatedAt = now,
                isFavorite = false,
                categoryId = 1,
                type = VaultItemType.LOGIN,
                login = "devid",
                cardLastFour = null,
                noteText = null
            ),
        )

        val expected = listOf(
            VaultItemSummary(
                id = 1L,
                title = "Yandex",
                subTitle = "alex",
                createdAt = now,
                updatedAt = now,
                isFavorite = false,
                categoryId = 1,
                type = VaultRecordType.LOGIN
            ),
            VaultItemSummary(
                id = 2L,
                title = "Google",
                subTitle = "devid",
                createdAt = now,
                updatedAt = now,
                isFavorite = false,
                categoryId = 1,
                type = VaultRecordType.LOGIN
            )
        )

        every {
            vaultDao.getVaultSummaryItems()
        } returns flowOf(entities)

        val result = repository.getVaultSummaryItems().first()

        Assert.assertEquals(expected, result)
    }
}