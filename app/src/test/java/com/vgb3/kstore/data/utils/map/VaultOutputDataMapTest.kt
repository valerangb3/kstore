package com.vgb3.kstore.data.utils.map

import com.vgb3.kstore.data.datasource.local.db.entities.VaultEntity
import com.vgb3.kstore.data.datasource.local.db.entities.VaultItemDetailsEntity
import com.vgb3.kstore.data.datasource.local.db.entities.VaultLoginEntity
import com.vgb3.kstore.data.model.VaultItemType
import com.vgb3.kstore.domain.model.VaultItem
import com.vgb3.kstore.domain.model.output.VaultItemDetails
import org.junit.Assert.assertEquals
import org.junit.Test

class VaultOutputDataMapTest {

    private val createdAt = 1_700_000_000_000L

    private val updatedAt = createdAt + 345_879L

    private val loginInfo = VaultLoginEntity(
        vaultItemId = 123,
        login = "vgb3",
        password = "qwerty",
        urlString = "http://foo-bar.baz"
    )

    private val vaultEntity = VaultEntity(
        id = 123,
        title = "tbank",
        createdAt = createdAt,
        updatedAt = updatedAt,
        isFavorite = true,
        categoryId = 1,
        type = VaultItemType.LOGIN
    )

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
}