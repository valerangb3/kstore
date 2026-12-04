package com.vgb3.kstore.presentation.model

import com.vgb3.kstore.domain.model.FieldErrorCode
import com.vgb3.kstore.domain.model.VaultField

data class FieldState<T>(
    val field: VaultField,
    val value: T,
    val error: FieldErrorCode
)

sealed interface RecordForm {
    val selectedCategoryId: Long?

    data class Login(
        val appNameInputState: FieldState<String> = FieldState(
            field = VaultField.LOGIN_VAULT_TITLE,
            value = "",
            error = FieldErrorCode.NO_ERROR
        ),
        val urlInputState: FieldState<String> = FieldState(
            field = VaultField.LOGIN_VAULT_URL,
            value = "",
            error = FieldErrorCode.NO_ERROR
        ),
        val loginInputState: FieldState<String> = FieldState(
            field = VaultField.LOGIN_VAULT_LOGIN,
            value = "",
            error = FieldErrorCode.NO_ERROR
        ),
        val passwordInputState: FieldState<String> = FieldState(
            field = VaultField.LOGIN_VAULT_PASSWORD,
            value = "",
            error = FieldErrorCode.NO_ERROR
        ),
        val categoryState: FieldState<Long?> = FieldState(
            field = VaultField.CATEGORY,
            value = null,
            error = FieldErrorCode.NO_ERROR
        ),
        override val selectedCategoryId: Long? = null
    ) : RecordForm

    data class BankCard(
        val cardTitle: FieldState<String> = FieldState(
            field = VaultField.BANK_CARD_TITLE,
            value = "",
            error = FieldErrorCode.NO_ERROR
        ),
        val cardNumber: FieldState<String> = FieldState(
            field = VaultField.BANK_CARD_NUMBER,
            value = "",
            error = FieldErrorCode.NO_ERROR
        ),
        val cardExpiry: FieldState<String> = FieldState(
            field = VaultField.BANK_CARD_EXPIRY,
            value = "",
            error = FieldErrorCode.NO_ERROR
        ),
        val cardCvv: FieldState<String> = FieldState(
            field = VaultField.BANK_CARD_CVV,
            value = "",
            error = FieldErrorCode.NO_ERROR
        ),
        val cardHolder: FieldState<String> = FieldState(
            field = VaultField.BANK_CARD_HOLDER,
            value = "",
            error = FieldErrorCode.NO_ERROR
        ),
        override val selectedCategoryId: Long? = null
    ) : RecordForm

    data class SecureNote(
        val secureTitle: FieldState<String> = FieldState(
            field = VaultField.SECURE_NOTE_TITLE,
            value = "",
            error = FieldErrorCode.NO_ERROR
        ),
        val secureText: FieldState<String> = FieldState(
            field = VaultField.SECURE_NOTE_TEXT,
            value = "",
            error = FieldErrorCode.NO_ERROR
        ),
        override val selectedCategoryId: Long? = null
    ) : RecordForm
}

fun RecordForm.BankCard.toPreview(): BankCardPreviewUiState {
    val expiryDigits = cardExpiry.value.filter(Char::isDigit).take(4)
    val month = expiryDigits.take(2)
    val year = expiryDigits.drop(2)
    return BankCardPreviewUiState(
        lastFour = cardNumber.value.filter(Char::isDigit).drop(12).take(4),
        holderName = cardHolder.value,
        expiry = if (year.isEmpty()) month else "$month/$year",
    )
}

data class BankCardPreviewUiState(
    val lastFour: String = "••••",
    val holderName: String = "",
    val expiry: String = "",
)

sealed interface RecordFormUiState {
    data class Login(
        val draftFields: RecordForm.Login
    ) : RecordFormUiState

    data class BankCard(
        val draftFields: RecordForm.BankCard,
        val preview: BankCardPreviewUiState
    ) : RecordFormUiState

    data class SecureNote(
        val draftFields: RecordForm.SecureNote
    ) : RecordFormUiState
}