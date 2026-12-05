package com.vgb3.kstore.domain.model

enum class VaultField(val required: Boolean) {
    LOGIN_VAULT_TITLE(false),
    LOGIN_VAULT_URL(false),
    LOGIN_VAULT_LOGIN(true),
    LOGIN_VAULT_PASSWORD(true),

    SECURE_NOTE_TITLE(false),
    SECURE_NOTE_TEXT(true),

    BANK_CARD_TITLE(false),
    BANK_CARD_NUMBER(true),
    BANK_CARD_EXPIRY(false),
    BANK_CARD_CVV(false),
    BANK_CARD_HOLDER(false),
    CATEGORY(false);
}