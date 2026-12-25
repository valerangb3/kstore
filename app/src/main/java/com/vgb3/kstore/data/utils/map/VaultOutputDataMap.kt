package com.vgb3.kstore.data.utils.map

import com.vgb3.kstore.data.datasource.local.db.entities.VaultItemDetailsEntity
import com.vgb3.kstore.data.model.VaultData
import com.vgb3.kstore.data.model.VaultItemType
import com.vgb3.kstore.data.model.output.VaultSummaryRowData
import com.vgb3.kstore.domain.model.CardExpiry
import com.vgb3.kstore.domain.model.VaultItem
import com.vgb3.kstore.domain.model.output.VaultItemDetails
import com.vgb3.kstore.domain.model.output.VaultItemSummary
import com.vgb3.kstore.domain.model.output.VaultRecordType
import kotlin.String

private fun VaultItemType.getSubTitle(row: VaultSummaryRowData): String? = when (this) {
    VaultItemType.LOGIN -> row.login
    VaultItemType.BANK_CARD -> row.cardLastFour
        ?.let { "•••• $it" }
        ?: "••••"
    VaultItemType.SECURE_NOTE -> row.noteText
        ?.lineSequence()
        ?.firstOrNull()
        ?.takeIf { it.isNotBlank() }
}

private fun VaultItemType.toVaultRecordType(): VaultRecordType = when (this) {
    VaultItemType.SECURE_NOTE -> VaultRecordType.SECURE_NOTE
    VaultItemType.LOGIN -> VaultRecordType.LOGIN
    VaultItemType.BANK_CARD -> VaultRecordType.BANK_CARD
}

fun VaultSummaryRowData.toVaultItemSummary() = VaultItemSummary(
    id = this.id,
    title = this.title,
    subTitle = this.type.getSubTitle(this),
    createdAt = this.createdAt,
    updatedAt = this.updatedAt,
    isFavorite = this.isFavorite,
    categoryId = this.categoryId,
    type = this.type.toVaultRecordType()
)

private fun createCardExpiry(vaultItemData: VaultData.VaultBankCard): CardExpiry? {
    val month = vaultItemData.expirationMonth ?: return null
    val year = vaultItemData.expirationYear ?: return null
    return CardExpiry(month, year)
}

fun VaultData.VaultLogin.toVaultLoginItem() = VaultItem.VaultLogin(
    id = this.id,
    isFavorite = this.isFavorite,
    categoryId = this.categoryId,
    title = this.title,
    updatedAt = this.updatedAt,
    createdAt = this.createdAt,
    url = this.url,
    login = this.login,
    password = this.password,
)

fun VaultData.VaultSecureNote.toVaultSecureNoteItem() = VaultItem.VaultSecureNote(
    id = this.id,
    isFavorite = this.isFavorite,
    categoryId = this.categoryId,
    title = this.title,
    updatedAt = this.updatedAt,
    createdAt = this.createdAt,
    note = this.note
)

fun VaultData.VaultBankCard.toVaultBankCardItem() = VaultItem.VaultBankCard(
    id = this.id,
    isFavorite = this.isFavorite,
    categoryId = this.categoryId,
    title = this.title,
    updatedAt = this.updatedAt,
    createdAt = this.createdAt,
    cardNumber = this.cardNumber,
    cardholderName = this.cardholderName,
    cardExpiry = createCardExpiry(this),
    cvv = this.cvv,
)

fun VaultItemDetailsEntity.toVaultLoginData(): VaultData.VaultLogin {
    val info = checkNotNull(loginInfo) {
        "Missing login details for vault item ${vaultItem.id}"
    }

    return VaultData.VaultLogin(
        id = this.vaultItem.id,
        isFavorite = this.vaultItem.isFavorite,
        categoryId = this.vaultItem.categoryId,
        title = this.vaultItem.title,
        updatedAt = this.vaultItem.updatedAt,
        createdAt = this.vaultItem.createdAt,
        url = info.urlString,
        login = info.login,
        password = info.password,
    )
}

fun VaultItemDetailsEntity.toVaultBankCardData(): VaultData.VaultBankCard {
    val info = checkNotNull(cardInfo) {
        "Missing bank card details for vault item ${vaultItem.id}"
    }

    return VaultData.VaultBankCard(
        id = this.vaultItem.id,
        isFavorite = this.vaultItem.isFavorite,
        categoryId = this.vaultItem.categoryId,
        title = this.vaultItem.title,
        updatedAt = this.vaultItem.updatedAt,
        createdAt = this.vaultItem.createdAt,
        cardNumber = info.cardNumber,
        cardholderName = info.cardholderName,
        expirationYear = info.expirationYear,
        expirationMonth = info.expirationMonth,
        cvv = info.cvv
    )
}

fun VaultItemDetailsEntity.toVaultSecureNoteData(): VaultData.VaultSecureNote {
    val info = checkNotNull(noteInfo) {
        "Missing secure note details for vault item ${vaultItem.id}"
    }
    return VaultData.VaultSecureNote(
        id = this.vaultItem.id,
        isFavorite = this.vaultItem.isFavorite,
        categoryId = this.vaultItem.categoryId,
        title = this.vaultItem.title,
        updatedAt = this.vaultItem.updatedAt,
        createdAt = this.vaultItem.createdAt,
        note = info.note,
    )
}

fun VaultItemDetailsEntity.toVaultItemDetails(): VaultItemDetails {
    return VaultItemDetails(
        categoryKey = this.categoryKey,
        vaultItem = when (this.vaultItem.type) {
            VaultItemType.SECURE_NOTE -> toVaultSecureNoteData().toVaultSecureNoteItem()
            VaultItemType.LOGIN -> toVaultLoginData().toVaultLoginItem()
            VaultItemType.BANK_CARD -> toVaultBankCardData().toVaultBankCardItem()
        }
    )
}