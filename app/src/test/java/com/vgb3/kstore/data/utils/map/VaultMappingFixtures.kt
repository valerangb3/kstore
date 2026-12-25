package com.vgb3.kstore.data.utils.map

import com.vgb3.kstore.data.datasource.local.db.entities.VaultBankCardEntity
import com.vgb3.kstore.data.datasource.local.db.entities.VaultEntity
import com.vgb3.kstore.data.datasource.local.db.entities.VaultItemDetailsEntity
import com.vgb3.kstore.data.datasource.local.db.entities.VaultLoginEntity
import com.vgb3.kstore.data.datasource.local.db.entities.VaultSecureNoteEntity
import com.vgb3.kstore.data.model.VaultItemType

private const val createdAt = 1_700_000_000_000L

private const val updatedAt = createdAt + 345_879L

internal val vaultEntity = VaultEntity(
    id = 123,
    title = "tbank",
    createdAt = createdAt,
    updatedAt = updatedAt,
    isFavorite = true,
    categoryId = 1,
    type = VaultItemType.LOGIN
)

internal val loginInfo = VaultLoginEntity(
    vaultItemId = vaultEntity.id,
    login = "vgb3",
    password = "qwerty",
    urlString = "http://foo-bar.baz"
)

internal val noteInfo = VaultSecureNoteEntity(
    vaultItemId = vaultEntity.id,
    note = "pass\nnote1\nnote2\n\n\n\nnote3"
)

internal val bankCardInfo = VaultBankCardEntity(
    vaultItemId = vaultEntity.id,
    cardNumber = "1234567890123456",
    cardholderName = "Ivan Petrov",
    expirationMonth = 7,
    expirationYear = 32,
    cvv = "012"
)

internal fun bankCardDetailsEntity(
    cardInfo: VaultBankCardEntity? = bankCardInfo
) = VaultItemDetailsEntity(
    vaultItem = vaultEntity.copy(type = VaultItemType.BANK_CARD),
    cardInfo = cardInfo,
    loginInfo = null,
    noteInfo = null,
    categoryKey = "WORK"
)