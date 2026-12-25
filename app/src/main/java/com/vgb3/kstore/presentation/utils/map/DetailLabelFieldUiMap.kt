package com.vgb3.kstore.presentation.utils.map

import androidx.annotation.StringRes
import com.vgb3.kstore.R
import com.vgb3.kstore.domain.model.VaultField

@StringRes
fun VaultField.toLabelRes(): Int = when (this) {
    VaultField.LOGIN_VAULT_TITLE -> R.string.field_site_app
    VaultField.LOGIN_VAULT_URL -> R.string.field_url_title
    VaultField.LOGIN_VAULT_LOGIN -> R.string.field_login_email
    VaultField.LOGIN_VAULT_PASSWORD -> R.string.field_password

    VaultField.SECURE_NOTE_TITLE -> R.string.field_note_title
    VaultField.SECURE_NOTE_TEXT -> R.string.field_note_text

    VaultField.BANK_CARD_TITLE -> R.string.field_bank_title
    VaultField.BANK_CARD_NUMBER -> R.string.field_card_number
    VaultField.BANK_CARD_EXPIRY -> R.string.field_card_expiry
    VaultField.BANK_CARD_CVV -> R.string.field_cvv
    VaultField.BANK_CARD_HOLDER -> R.string.field_card_holder
    VaultField.CATEGORY -> R.string.field_category
}