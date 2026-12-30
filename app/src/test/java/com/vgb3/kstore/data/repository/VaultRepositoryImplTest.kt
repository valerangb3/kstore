package com.vgb3.kstore.data.repository

import com.vgb3.kstore.data.datasource.local.db.dao.VaultDao
import com.vgb3.kstore.data.datasource.local.db.entities.VaultEntity
import com.vgb3.kstore.data.datasource.local.db.entities.VaultLoginEntity
import com.vgb3.kstore.data.model.VaultData
import com.vgb3.kstore.data.model.VaultItemType
import com.vgb3.kstore.data.model.output.VaultSummaryRowData
import com.vgb3.kstore.data.utils.map.bankCardDetailsEntity
import com.vgb3.kstore.data.utils.map.toVaultItemDetails
import com.vgb3.kstore.domain.model.CardExpiry
import com.vgb3.kstore.domain.model.CreateVaultResult
import com.vgb3.kstore.domain.model.UpdateVaultResult
import com.vgb3.kstore.domain.model.VaultItem
import com.vgb3.kstore.domain.model.output.VaultItemSummary
import com.vgb3.kstore.domain.model.output.VaultRecordType
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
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
        Assert.assertEquals(CreateVaultResult.Success(1L), result)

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

    @Test
    fun `should emit null when vault item does not exist`() = runTest(context = testDispatcher) {
        val vaultId = 1L
        every { vaultDao.observeVaultDetails(vaultId) } returns flowOf(null)

        val actual = repository.observeVaultItem(vaultId).first()

        Assert.assertNull(actual)
    }

    @Test
    fun `should emit vault item details when vault item exists`() = runTest(context = testDispatcher) {
        val entity = bankCardDetailsEntity()
        val vaultId = entity.vaultItem.id

        every { vaultDao.observeVaultDetails(vaultId) } returns flowOf(entity)

        val expected = entity.toVaultItemDetails()
        val actual = repository.observeVaultItem(vaultId).first()

        Assert.assertEquals(expected, actual)
    }

    @Test
    fun `should emit updated vault item details and null after deletion`() = runTest(context = testDispatcher) {
        val entity = bankCardDetailsEntity()
        val vaultId = entity.vaultItem.id
        val updatedEntity = entity.copy(
            vaultItem = entity.vaultItem.copy(title = "New title")
        )

        every { vaultDao.observeVaultDetails(vaultId) } returns flowOf(entity, updatedEntity, null)

        val expected = listOf(entity.toVaultItemDetails(), updatedEntity.toVaultItemDetails(), null)
        val actual = repository.observeVaultItem(vaultId).toList()

        Assert.assertEquals(expected, actual)
    }

    @Test
    fun `should map login and return updated when vault item exists`() = runTest(context = testDispatcher) {
        val createdAt = 1000L
        val updatedAt = createdAt + 1000L

        val vaultItem = VaultItem.VaultLogin(
            id = 42L,
            title = "Yandex",
            url = "https://ya.ru",
            login = "foo",
            password = "bar",
            createdAt = createdAt,
            updatedAt = updatedAt,
            isFavorite = true,
            categoryId = 1
        )
        val vaultData = VaultData.VaultLogin(
            id = 42L,
            title = "Yandex",
            url = "https://ya.ru",
            login = "foo",
            password = "bar",
            createdAt = createdAt,
            updatedAt = updatedAt,
            isFavorite = true,
            categoryId = 1
        )
        val expected = UpdateVaultResult.UPDATED

        coEvery { vaultDao.updateVault(vaultData) } returns true

        val actual = repository.updateVaultItem(vaultItem)

        Assert.assertEquals(expected, actual)

        coVerify(exactly = 1) { vaultDao.updateVault(vaultData) }
        coVerify(exactly = 0) { vaultDao.insertVaultLoginItem(any(), any()) }
    }

    @Test
    fun `should map bank card and return updated when vault item exists`() = runTest(context = testDispatcher) {
        val createdAt = 1000L
        val updatedAt = createdAt + 1000L

        val vaultItem = VaultItem.VaultBankCard(
            id = 42L,
            title = "T-Bank",
            cardNumber = "1234234534564567",
            cardExpiry = CardExpiry(3, 12),
            cardholderName = "Valery Petrov",
            cvv = "099",
            createdAt = createdAt,
            updatedAt = updatedAt,
            isFavorite = true,
            categoryId = 1
        )
        val vaultData = VaultData.VaultBankCard(
            id = 42L,
            title = "T-Bank",
            cardNumber = "1234234534564567",
            expirationMonth = 3,
            expirationYear = 12,
            cardholderName = "Valery Petrov",
            cvv = "099",
            createdAt = createdAt,
            updatedAt = updatedAt,
            isFavorite = true,
            categoryId = 1
        )
        val expected = UpdateVaultResult.UPDATED

        coEvery { vaultDao.updateVault(vaultData) } returns true

        val actual = repository.updateVaultItem(vaultItem)

        Assert.assertEquals(expected, actual)

        coVerify(exactly = 1) { vaultDao.updateVault(vaultData) }
        coVerify(exactly = 0) { vaultDao.insertVaultBankCardItem(any(), any()) }
    }
}