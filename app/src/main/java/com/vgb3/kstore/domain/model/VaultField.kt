package com.vgb3.kstore.domain.model

enum class VaultField(val required: Boolean) {
    LOGIN_VAULT_TITLE(false),
    LOGIN_VAULT_URL(false),
    LOGIN_VAULT_LOGIN(true),
    LOGIN_VAULT_PASSWORD(true),
    CATEGORY(false);
}