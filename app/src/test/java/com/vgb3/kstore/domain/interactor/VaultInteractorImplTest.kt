package com.vgb3.kstore.domain.interactor

import com.vgb3.kstore.domain.model.CreateVaultResult
import com.vgb3.kstore.domain.model.FieldErrorCode
import com.vgb3.kstore.domain.model.VaultField
import com.vgb3.kstore.domain.model.input.CreateVaultItem
import com.vgb3.kstore.domain.model.VaultItem
import com.vgb3.kstore.domain.model.output.VaultItemSummary
import com.vgb3.kstore.domain.model.output.VaultRecordType
import com.vgb3.kstore.domain.repository.VaultRepository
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

class VaultInteractorImplTest {

    private val repository = mockk<VaultRepository>()
    private val testDispatcher = StandardTestDispatcher()
    private lateinit var interactor: VaultInteractorImpl

    @Before
    fun setUp() {
        interactor = VaultInteractorImpl(
            vaultRepository = repository,
            coroutineDispatcher = testDispatcher
        )
    }

    @Test
    fun `should return saved result after create new row`() = runTest(context = testDispatcher) {
        val createVaultItem = CreateVaultItem.Login(
            title = "ya.ru",
            url = "ya.ru",
            login = "foo",
            password = "bar",
            categoryId = 1
        )

        coEvery { repository.createVaultItem(any()) } returns CreateVaultResult.Success(1L)

        val result = interactor.createVaultItem(createVaultItem)

        Assert.assertEquals(CreateVaultResult.Success(1L), result)

        coVerify(exactly = 1) {
            repository.createVaultItem(match {
                it is VaultItem.VaultLogin &&
                    it.login == createVaultItem.login &&
                    it.password == createVaultItem.password
            })
        }
    }

    @Test
    fun `should return flow VaultItem list`() = runTest(context = testDispatcher) {
        val now = System.currentTimeMillis()
        val items = listOf(
            VaultItemSummary(
                id = 1,
                title = "ya.ru",
                subTitle = "ya.ru",
                createdAt = now,
                updatedAt = now,
                isFavorite = false,
                categoryId = 1,
                type = VaultRecordType.LOGIN
            ),
            VaultItemSummary(
                id = 2,
                title = "google.com",
                subTitle = "google.com",
                createdAt = now,
                updatedAt = now,
                isFavorite = true,
                categoryId = 2,
                type = VaultRecordType.LOGIN
            ),
            VaultItemSummary(
                id = 3,
                title = "rambler.ru",
                subTitle = "rambler.ru",
                createdAt = now,
                updatedAt = now,
                isFavorite = false,
                categoryId = 1,
                type = VaultRecordType.LOGIN
            )
        )
        val flow = flowOf(items)

        every {
            repository.getVaultSummaryItems()
        } returns flow

        val result = interactor.getVaultSummaryItems().first()
        Assert.assertEquals(items, result)
    }

    @Test
    fun `should reject bank card when card number is blank`() = runTest {
        val errors = mapOf(VaultField.BANK_CARD_NUMBER to FieldErrorCode.REQUIRED)
        val createVaultItem = CreateVaultItem.BankCard(
            title = "t-bank",
            cardNumber = "",
            cardholderName = "valery",
            cvv = "",
            cardExpiry = "",
            categoryId = 1
        )
        val expected = CreateVaultResult.InvalidFields(
            errors = errors
        )
        val actual = interactor.createVaultItem(createVaultItem)
        Assert.assertEquals(expected, actual)
        coVerify(exactly = 0) {
            repository.createVaultItem(any())
        }
    }

    @Test
    fun `should reject secure note when text is blank`() = runTest {
        val errors = mapOf(VaultField.SECURE_NOTE_TEXT to FieldErrorCode.REQUIRED)
        val createVaultItem = CreateVaultItem.SecureNote(
            title = "wifi",
            secret = "",
            categoryId = 1
        )
        val expected = CreateVaultResult.InvalidFields(
            errors = errors
        )
        val actual = interactor.createVaultItem(createVaultItem)
        Assert.assertEquals(expected, actual)
        coVerify(exactly = 0) {
            repository.createVaultItem(any())
        }
    }

    @Test
    fun `should reject login row when login is blank`() = runTest {
        val errors = mapOf(VaultField.LOGIN_VAULT_LOGIN to FieldErrorCode.REQUIRED)
        val createVaultItem = CreateVaultItem.Login(
            title = "ya.ru",
            url = "ya.ru",
            login = "",
            password = "bar",
            categoryId = 1
        )
        val expected = CreateVaultResult.InvalidFields(
            errors = errors
        )
        val actual = interactor.createVaultItem(createVaultItem)
        Assert.assertEquals(expected, actual)
        coVerify(exactly = 0) {
            repository.createVaultItem(any())
        }
    }

    @Test
    fun `should reject login row when password is blank`() = runTest {
        val errors = mapOf(VaultField.LOGIN_VAULT_PASSWORD to FieldErrorCode.REQUIRED)
        val createVaultItem = CreateVaultItem.Login(
            title = "ya.ru",
            url = "ya.ru",
            login = "vgb3",
            password = "",
            categoryId = 1
        )
        val expected = CreateVaultResult.InvalidFields(
            errors = errors
        )
        val actual = interactor.createVaultItem(createVaultItem)
        Assert.assertEquals(expected, actual)
        coVerify(exactly = 0) {
            repository.createVaultItem(any())
        }
    }

    @Test
    fun `should save bank card with empty expiry`() = runTest(context = testDispatcher) {
        val createVaultItem = CreateVaultItem.BankCard(
            title = "t-bank",
            cardNumber = "3333444455557777",
            cardholderName = "valery",
            cvv = "",
            cardExpiry = "",
            categoryId = 1
        )
        val expected = CreateVaultResult.Success(1L)
        coEvery { repository.createVaultItem(any()) } returns CreateVaultResult.Success(1L)
        val actual = interactor.createVaultItem(createVaultItem)
        Assert.assertEquals(expected, actual)
        coVerify(exactly = 1) {
            repository.createVaultItem(match {
                it is VaultItem.VaultBankCard && it.cardExpiry == null
            })
        }
    }

    @Test
    fun `should save bank card with fill expiry`() = runTest(context = testDispatcher) {
        val createVaultItem = CreateVaultItem.BankCard(
            title = "t-bank",
            cardNumber = "3333444455557777",
            cardholderName = "valery",
            cvv = "",
            cardExpiry = "0312",
            categoryId = 1
        )
        val expected = CreateVaultResult.Success(1L)
        coEvery { repository.createVaultItem(any()) } returns CreateVaultResult.Success(1L)
        val actual = interactor.createVaultItem(createVaultItem)
        Assert.assertEquals(expected, actual)
        coVerify(exactly = 1) {
            repository.createVaultItem(match {
                it is VaultItem.VaultBankCard && it.cardExpiry?.expirationMonth == 3 &&
                        it.cardExpiry.expirationYear == 12
            })
        }
    }

    @Test
    fun `should reject bank card with incorrect expiry`() = runTest {
        val errors = mapOf(VaultField.BANK_CARD_EXPIRY to FieldErrorCode.INVALID_EXPIRY)
        val createVaultItem = CreateVaultItem.BankCard(
            title = "t-bank",
            cardNumber = "3333444455557777",
            cardholderName = "valery",
            cvv = "",
            cardExpiry = "13/26",
            categoryId = 1
        )
        val expected = CreateVaultResult.InvalidFields(
            errors = errors
        )
        val actual = interactor.createVaultItem(createVaultItem)
        Assert.assertEquals(expected, actual)
        coVerify(exactly = 0) {
            repository.createVaultItem(any())
        }
    }
}