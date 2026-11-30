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
        val cardTitle: String = "",
        val cardNumber: String = "",
        val cardExpiry: String = "",
        val cardCvv: String = "",
        val cardHolder: String = "",
        override val selectedCategoryId: Long? = null
    ) : RecordForm

    data class SecureNote(
        val secureTitle: String = "",
        val secureText: String = "",
        override val selectedCategoryId: Long? = null
    ) : RecordForm
}

fun RecordForm.BankCard.toPreview(): BankCardPreviewUiState {
    val expiryDigits = cardExpiry.filter(Char::isDigit).take(4)
    val month = expiryDigits.take(2)
    val year = expiryDigits.drop(2)
    return BankCardPreviewUiState(
        lastFour = cardNumber.filter(Char::isDigit).drop(12).take(4),
        holderName = cardHolder,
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