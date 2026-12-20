package com.vgb3.kstore.presentation.utils.map

import com.vgb3.kstore.domain.model.CardExpiry
import com.vgb3.kstore.domain.model.VaultField
import com.vgb3.kstore.domain.model.VaultItem
import com.vgb3.kstore.domain.model.output.VaultItemDetails
import com.vgb3.kstore.domain.model.output.VaultRecordType
import com.vgb3.kstore.presentation.model.DetailDataUi
import com.vgb3.kstore.presentation.model.DetailFieldUi
import com.vgb3.kstore.presentation.model.DetailFieldsUi
import com.vgb3.kstore.presentation.model.DetailFooterUi
import com.vgb3.kstore.presentation.model.DetailHeaderUi
import com.vgb3.kstore.presentation.utils.formatDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class VaultDetailsUiMapTest {
    private fun genSecureNote(
        createdAt: Long = 1_700_000_000_000L,
        updatedAt: Long = createdAt,
        title: String = "Рабочий wi-fi",
        categoryId: Long? = 1,
        note: String = "qwerty123\nПодсказка: проверь Caps Lock"
    ): VaultItem.VaultSecureNote {
        return VaultItem.VaultSecureNote(
            id = 0L,
            title = title,
            createdAt = createdAt,
            updatedAt = updatedAt,
            isFavorite = false,
            categoryId = categoryId,
            note = note
        )
    }

    @Test
    fun `should map login details to detail data ui`() {
        val createdAt = 1_700_000_000_000L
        val vaultLogin = VaultItem.VaultLogin(
            id = 0L,
            title = "GitHub Work",
            url = "ya.ru",
            login = "foo",
            password = "bar",
            createdAt = createdAt,
            updatedAt = createdAt,
            isFavorite = true,
            categoryId = 1
        )
        val vaultLoginDetails = VaultItemDetails(
            vaultItem = vaultLogin,
            categoryKey = "WORK"
        )
        val expected = DetailDataUi(
            headerUi = DetailHeaderUi(
                title = vaultLogin.title,
                recordType = VaultRecordType.LOGIN,
                isFavorite = vaultLogin.isFavorite,
                categoryKey = vaultLoginDetails.categoryKey
            ),
            fieldsUi = DetailFieldsUi(
                listOf(
                    DetailFieldUi(
                        value = vaultLogin.url,
                        vaultField = VaultField.LOGIN_VAULT_URL
                    ),
                    DetailFieldUi(
                        value = vaultLogin.login,
                        vaultField = VaultField.LOGIN_VAULT_LOGIN
                    ),
                    DetailFieldUi(
                        value = vaultLogin.password,
                        vaultField = VaultField.LOGIN_VAULT_PASSWORD
                    )
                )
            ),
            footerUi = DetailFooterUi(
                updated = null,
                created = formatDateTime(createdAt)
            )
        )

        val actual = vaultLoginDetails.toDetailDataUi()

        assertEquals(expected, actual)
    }

    @Test
    fun `should map bank card details to detail data ui`() {
        val createdAt = 1_700_000_000_000L
        val vaultBankCard = VaultItem.VaultBankCard(
            id = 0L,
            title = "Основная карта",
            cardNumber = "1234567812345678",
            cardholderName = "John Doe",
            createdAt = createdAt,
            updatedAt = createdAt,
            cardExpiry = CardExpiry(
                expirationYear = 32,
                expirationMonth = 11
            ),
            cvv = "777",
            isFavorite = false,
            categoryId = 1
        )
        val vaultBankCardDetails = VaultItemDetails(
            vaultItem = vaultBankCard,
            categoryKey = "WORK"
        )
        val expected = DetailDataUi(
            headerUi = DetailHeaderUi(
                title = vaultBankCard.title,
                recordType = VaultRecordType.BANK_CARD,
                isFavorite = false,
                categoryKey = vaultBankCardDetails.categoryKey
            ),
            fieldsUi = DetailFieldsUi(
                listOf(
                    DetailFieldUi(
                        value = "JOHN DOE",
                        vaultField = VaultField.BANK_CARD_HOLDER
                    ),
                    DetailFieldUi(
                        value = vaultBankCard.cardNumber,
                        vaultField = VaultField.BANK_CARD_NUMBER
                    ),
                    DetailFieldUi(
                        value = "11/32",
                        vaultField = VaultField.BANK_CARD_EXPIRY
                    ),
                    DetailFieldUi(
                        value = vaultBankCard.cvv,
                        vaultField = VaultField.BANK_CARD_CVV
                    )
                )
            ),
            footerUi = DetailFooterUi(
                updated = null,
                created = formatDateTime(createdAt)
            )
        )

        val actual = vaultBankCardDetails.toDetailDataUi()

        assertEquals(expected, actual)
    }

    @Test
    fun `should return empty expiry when card expiry is null`() {
        val createdAt = 1_700_000_000_000L
        val vaultBankCard = VaultItem.VaultBankCard(
            id = 0L,
            title = "Основная карта",
            cardNumber = "1234567812345678",
            cardholderName = "John Doe",
            createdAt = createdAt,
            updatedAt = createdAt,
            cardExpiry = null,
            cvv = "777",
            isFavorite = false,
            categoryId = 1
        )
        val vaultBankCardDetails = VaultItemDetails(
            vaultItem = vaultBankCard,
            categoryKey = "WORK"
        )
        val expected = ""

        val actual = vaultBankCardDetails.toDetailDataUi()
        val fields = actual.fieldsUi.items
        val expiryField = fields.single {
            it.vaultField == VaultField.BANK_CARD_EXPIRY
        }

        assertEquals(expected, expiryField.value)
    }

    @Test
    fun `should map secure note details to detail data ui`() {
        val createdAt = 1_700_000_000_000L
        val vaultSecureNote = genSecureNote(createdAt = createdAt)
        val vaultSecureNoteDetails = VaultItemDetails(
            vaultItem = vaultSecureNote,
            categoryKey = "WORK"
        )
        val expected = DetailDataUi(
            headerUi = DetailHeaderUi(
                title = vaultSecureNote.title,
                recordType = VaultRecordType.SECURE_NOTE,
                isFavorite = false,
                categoryKey = "WORK"
            ),
            fieldsUi = DetailFieldsUi(
                items = listOf(
                    DetailFieldUi(
                        value = vaultSecureNote.note,
                        vaultField = VaultField.SECURE_NOTE_TEXT
                    )
                )
            ),
            footerUi = DetailFooterUi(
                updated = null,
                created = formatDateTime(createdAt)
            )
        )

        val actual = vaultSecureNoteDetails.toDetailDataUi()

        assertEquals(expected, actual)
    }

    @Test
    fun `should return null category key when category is absent`() {
        val vaultSecureNote = genSecureNote(categoryId = null)
        val vaultSecureNoteDetails = VaultItemDetails(
            vaultItem = vaultSecureNote,
            categoryKey = null
        )

        val actual = vaultSecureNoteDetails.toDetailDataUi()

        assertNull(actual.headerUi.categoryKey)
    }

    @Test
    fun `should return null updated date when timestamps are equal`() {
        val createdAt = 1_700_000_000_000L
        val vaultSecureNote = genSecureNote(
            createdAt = createdAt,
            updatedAt = createdAt
        )
        val vaultSecureNoteDetails = VaultItemDetails(
            vaultItem = vaultSecureNote,
            categoryKey = "WORK"
        )

        val actual = vaultSecureNoteDetails.toDetailDataUi()

        assertNull(actual.footerUi.updated)
    }

    @Test
    fun `should return formatted updated date when timestamps differ`() {
        val createdAt = 1_700_000_000_000L
        val updatedAt = createdAt + 86_400_000L
        val vaultSecureNote = genSecureNote(
            createdAt = createdAt,
            updatedAt = updatedAt
        )
        val expected = formatDateTime(updatedAt)

        val actual = VaultItemDetails(
            vaultItem = vaultSecureNote,
            categoryKey = "WORK"
        ).toDetailDataUi()

        assertEquals(formatDateTime(createdAt), actual.footerUi.created)
        assertEquals(expected, actual.footerUi.updated)
    }
}