package com.vgb3.kstore.data.utils.map

import com.vgb3.kstore.data.datasource.local.db.entities.VaultItemDetailsEntity
import com.vgb3.kstore.data.model.VaultItemType
import com.vgb3.kstore.domain.model.CardExpiry
import com.vgb3.kstore.domain.model.VaultItem
import com.vgb3.kstore.domain.model.output.VaultItemDetails
import org.junit.Assert.assertNull
import org.junit.Assert.assertEquals
import org.junit.Test

class VaultOutputDataMapTest {

    @Test
    fun `should map login entity to vault item details`() {
        val entity = VaultItemDetailsEntity(
            vaultItem = vaultEntity,
            loginInfo = loginInfo,
            cardInfo = null,
            noteInfo = null,
            categoryKey = "WORK"
        )
        val expected = VaultItemDetails(
            vaultItem = VaultItem.VaultLogin(
                id = entity.vaultItem.id,
                categoryId = entity.vaultItem.categoryId,
                title = entity.vaultItem.title,
                createdAt = entity.vaultItem.createdAt,
                updatedAt = entity.vaultItem.updatedAt,
                isFavorite = entity.vaultItem.isFavorite,
                url = loginInfo.urlString,
                login = loginInfo.login,
                password = loginInfo.password
            ),
            categoryKey = entity.categoryKey
        )

        val actual = entity.toVaultItemDetails()

        assertEquals(expected, actual)
    }

    @Test
    fun `should map bank card entity to vault item details`() {
        val entity = bankCardDetailsEntity()
        val expected = VaultItemDetails(
            vaultItem = VaultItem.VaultBankCard(
                id = entity.vaultItem.id,
                categoryId = entity.vaultItem.categoryId,
                title = entity.vaultItem.title,
                createdAt = entity.vaultItem.createdAt,
                updatedAt = entity.vaultItem.updatedAt,
                isFavorite = entity.vaultItem.isFavorite,
                cardNumber = bankCardInfo.cardNumber,
                cardholderName = bankCardInfo.cardholderName,
                cardExpiry = CardExpiry(
                    expirationMonth = 7,
                    expirationYear = 32
                ),
                cvv = bankCardInfo.cvv
            ),
            categoryKey = entity.categoryKey
        )

        val actual = entity.toVaultItemDetails()

        assertEquals(expected, actual)
    }

    @Test
    fun `should map secure note entity to vault item details`() {
        val entity = VaultItemDetailsEntity(
            vaultItem = vaultEntity.copy(type = VaultItemType.SECURE_NOTE),
            loginInfo = null,
            cardInfo = null,
            noteInfo = noteInfo,
            categoryKey = "WORK"
        )
        val expected = VaultItemDetails(
            vaultItem = VaultItem.VaultSecureNote(
                id = entity.vaultItem.id,
                categoryId = entity.vaultItem.categoryId,
                title = entity.vaultItem.title,
                createdAt = entity.vaultItem.createdAt,
                updatedAt = entity.vaultItem.updatedAt,
                isFavorite = entity.vaultItem.isFavorite,
                note = noteInfo.note,
            ),
            categoryKey = entity.categoryKey
        )

        val actual = entity.toVaultItemDetails()

        assertEquals(expected, actual)
    }

    @Test
    fun `should map vault item details without category`() {
        val card = bankCardDetailsEntity()
        val entity = card.copy(
            vaultItem = card.vaultItem.copy(categoryId = null),
            categoryKey = null
        )

        val actual = entity.toVaultItemDetails()

        assertNull(actual.categoryKey)
        assertNull(actual.vaultItem.categoryId)
    }
}