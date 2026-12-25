package com.vgb3.kstore.presentation.utils.map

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
import com.vgb3.kstore.presentation.utils.formatExpiry
import java.util.Locale.getDefault

fun VaultItemDetails.toDetailDataUi(): DetailDataUi {
    val recordType = when (vaultItem) {
        is VaultItem.VaultBankCard -> VaultRecordType.BANK_CARD
        is VaultItem.VaultLogin -> VaultRecordType.LOGIN
        is VaultItem.VaultSecureNote -> VaultRecordType.SECURE_NOTE
    }
    val headerUi = DetailHeaderUi(
        title = vaultItem.title,
        isFavorite = vaultItem.isFavorite,
        recordType = recordType,
        categoryKey = categoryKey
    )
    val fieldsUi = DetailFieldsUi(
        when (vaultItem) {
            is VaultItem.VaultBankCard -> BuildFields.buildBankCardFields(vaultItem)
            is VaultItem.VaultLogin -> BuildFields.buildLoginFields(vaultItem)
            is VaultItem.VaultSecureNote -> BuildFields.buildSecureFields(vaultItem)
        }
    )
    val footerUi = DetailFooterUi(
        created = formatDateTime(vaultItem.createdAt),
        updated = vaultItem.updatedAt
            .takeIf { it != vaultItem.createdAt }
            ?.let(::formatDateTime)
    )
    return DetailDataUi(
        headerUi = headerUi,
        fieldsUi = fieldsUi,
        footerUi = footerUi
    )
}

private object BuildFields {
    fun buildBankCardFields(vaultItem: VaultItem.VaultBankCard): List<DetailFieldUi> {
        return listOf(
            DetailFieldUi(
                value = vaultItem.cardholderName.uppercase(getDefault()),
                vaultField = VaultField.BANK_CARD_HOLDER
            ),
            DetailFieldUi(
                value = vaultItem.cardNumber,
                vaultField = VaultField.BANK_CARD_NUMBER
            ),
            DetailFieldUi(
                value = vaultItem.cardExpiry?.formatExpiry().orEmpty(),
                vaultField = VaultField.BANK_CARD_EXPIRY
            ),
            DetailFieldUi(
                value = vaultItem.cvv,
                vaultField = VaultField.BANK_CARD_CVV
            )
        )
    }

    fun buildLoginFields(vaultItem: VaultItem.VaultLogin): List<DetailFieldUi> {
        return listOf(
            DetailFieldUi(
                value = vaultItem.url,
                vaultField = VaultField.LOGIN_VAULT_URL
            ),
            DetailFieldUi(
                value = vaultItem.login,
                vaultField = VaultField.LOGIN_VAULT_LOGIN
            ),
            DetailFieldUi(
                value = vaultItem.password,
                vaultField = VaultField.LOGIN_VAULT_PASSWORD
            )
        )
    }

    fun buildSecureFields(vaultItem: VaultItem.VaultSecureNote): List<DetailFieldUi> {
        return listOf(
            DetailFieldUi(
                value = vaultItem.note,
                vaultField = VaultField.SECURE_NOTE_TEXT
            )
        )
    }
}