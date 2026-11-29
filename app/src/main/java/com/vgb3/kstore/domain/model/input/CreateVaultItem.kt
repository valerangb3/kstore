package com.vgb3.kstore.domain.model.input

enum class VaultField(val required: Boolean) {
    LOGIN_VAULT_TITLE(false),
    LOGIN_VAULT_URL(false),
    LOGIN_VAULT_LOGIN(true),
    LOGIN_VAULT_PASSWORD(true),
    CATEGORY(true);
}

enum class FieldErrorCode {
    REQUIRED,
    INVALID_CARD_NUMBER_LENGTH,
    INVALID_EXPIRY,
}

data class VaultDraftField<T>(
    val field: VaultField,
    val value: T,
    val error: FieldErrorCode? = null,
)

sealed interface CreateVaultItem {
    data class Login(
        val title: String,
        val url: String,
        val categoryId: Long?,
        val login: String,
        val password: String,
    ) : CreateVaultItem

    data class BankCard(
        val title: String,
        val cardNumber: String,
        val cardholderName: String,
        val expirationMonth: Int,
        val expirationYear: Int,
        val cvv: String,
        val categoryId: Long?,
    ) : CreateVaultItem

    data class SecureNote(
        val title: String,
        val categoryId: Long?,
        val secret: String
    ) : CreateVaultItem
}