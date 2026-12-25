package com.vgb3.kstore.data.utils.map

import com.vgb3.kstore.domain.model.VaultItem
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.Parameterized

@RunWith(Parameterized::class)
class BankCardExpiryMappingTest(
    private val expirationMonth: Int?,
    private val expirationYear: Int?
) {

    @Test
    fun `should return null card expiry when month or year is missing`() {
        val entity = bankCardDetailsEntity(
            cardInfo = bankCardInfo.copy(
                expirationMonth = expirationMonth,
                expirationYear = expirationYear
            )
        )

        val actual = entity.toVaultItemDetails()
        val card = actual.vaultItem as VaultItem.VaultBankCard

        assertNull(card.cardExpiry)
    }

    companion object {
        @JvmStatic
        @Parameterized.Parameters(name = "month={0}, year={1}")
        fun parameters() = listOf(
            arrayOf<Int?>(null, null),
            arrayOf(7, null),
            arrayOf(null, 32),
        )
    }
}