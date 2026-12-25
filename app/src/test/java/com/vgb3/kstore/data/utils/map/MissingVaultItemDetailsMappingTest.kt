package com.vgb3.kstore.data.utils.map

import com.vgb3.kstore.data.datasource.local.db.entities.VaultItemDetailsEntity
import com.vgb3.kstore.data.model.VaultItemType
import org.junit.Assert.assertThrows
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.Parameterized

@RunWith(Parameterized::class)
class MissingVaultItemDetailsMappingTest(
    private val type: VaultItemType
) {

    @Test
    fun `should throw IllegalStateException when required record details are missing`() {
        val entity = VaultItemDetailsEntity(
            vaultItem = vaultEntity.copy(type = type),
            loginInfo = null,
            cardInfo = null,
            noteInfo = null,
            categoryKey = "WORK"
        )

        assertThrows(IllegalStateException::class.java) {
            entity.toVaultItemDetails()
        }
    }

    companion object {
        @JvmStatic
        @Parameterized.Parameters(name = "type={0}")
        fun parameters() = VaultItemType.entries
    }
}