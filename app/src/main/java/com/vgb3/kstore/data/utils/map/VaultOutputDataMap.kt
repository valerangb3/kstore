package com.vgb3.kstore.data.utils.map

import com.vgb3.kstore.data.datasource.local.db.entities.VaultLoginItemEntity
import com.vgb3.kstore.data.model.VaultData
import com.vgb3.kstore.data.model.VaultItemType
import com.vgb3.kstore.data.model.output.VaultSummaryRowData
import com.vgb3.kstore.domain.model.input.CardExpiry
import com.vgb3.kstore.domain.model.output.VaultItem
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
    password = this.password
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
    cvv = this.cvv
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

fun VaultLoginItemEntity.toVaultLoginData() = VaultData.VaultLogin(
    id = this.vaultItem.id,
    isFavorite = this.vaultItem.isFavorite,
    categoryId = this.vaultItem.categoryId,
    title = this.vaultItem.title,
    updatedAt = this.vaultItem.updatedAt,
    createdAt = this.vaultItem.createdAt,
    url = this.loginInfo.urlString,
    login = this.loginInfo.login,
    password = this.loginInfo.password
)

fun VaultData.toVaultItem(): VaultItem {
    return when (this) {
        is VaultData.VaultLogin -> this.toVaultLoginItem()
        is VaultData.VaultSecureNote -> this.toVaultSecureNoteItem()
        is VaultData.VaultBankCard -> this.toVaultBankCardItem()
    }
}