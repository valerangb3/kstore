package com.vgb3.kstore.domain.interactor

import com.vgb3.kstore.domain.model.CreateVaultResult
import com.vgb3.kstore.domain.model.FieldErrorCode
import com.vgb3.kstore.domain.model.VaultField
import com.vgb3.kstore.domain.model.CardExpiry
import com.vgb3.kstore.domain.model.input.CreateVaultItem
import com.vgb3.kstore.domain.model.VaultItem
import com.vgb3.kstore.domain.model.output.VaultItemDetails
import com.vgb3.kstore.domain.model.output.VaultItemSummary
import com.vgb3.kstore.domain.repository.VaultRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext

class VaultInteractorImpl(
    private val vaultRepository: VaultRepository,
    private val coroutineDispatcher: CoroutineDispatcher = Dispatchers.IO
) : VaultInteractor {

    private data class CardExpiryCheck(
        val value: CardExpiry?,
        val error: FieldErrorCode
    )

    private val cardExpiryPattern = Regex("[0-9]{2}/?[0-9]{2}")

    private fun validateLogin(vaultLogin: CreateVaultItem.Login): Map<VaultField, FieldErrorCode> {
        val errors = mutableMapOf<VaultField, FieldErrorCode>()
        val loginError = validateField(VaultField.LOGIN_VAULT_LOGIN, vaultLogin.login)
        if (loginError != FieldErrorCode.NO_ERROR) errors[VaultField.LOGIN_VAULT_LOGIN] = loginError
        val passwordError =
            validateField(VaultField.LOGIN_VAULT_PASSWORD, vaultLogin.password)
        if (passwordError != FieldErrorCode.NO_ERROR) errors[VaultField.LOGIN_VAULT_PASSWORD] =
            passwordError
        return errors
    }

    private fun validateSecureNote(vaultSecureNote: CreateVaultItem.SecureNote): Map<VaultField, FieldErrorCode> {
        val errors = mutableMapOf<VaultField, FieldErrorCode>()
        val secureNoteError =
            validateField(VaultField.SECURE_NOTE_TEXT, vaultSecureNote.secret)
        if (secureNoteError != FieldErrorCode.NO_ERROR) errors[VaultField.SECURE_NOTE_TEXT] =
            secureNoteError
        return errors
    }

    private fun validateRequiredText(field: VaultField, value: String): FieldErrorCode {
        return if (field.required && value.isBlank()) {
            FieldErrorCode.REQUIRED
        } else {
            FieldErrorCode.NO_ERROR
        }
    }

    private fun checkCardExpiry(value: String): CardExpiryCheck {
        return when {
            value.isBlank() -> CardExpiryCheck(
                value = null,
                error = if (value.isNotEmpty()) FieldErrorCode.INVALID_EXPIRY else FieldErrorCode.NO_ERROR
            )

            !cardExpiryPattern.matches(value) -> CardExpiryCheck(
                value = null,
                error = FieldErrorCode.INVALID_EXPIRY
            )

            else -> {
                val digits = value.replace("/", "")
                val month = digits.take(2).toInt()
                if (month !in 1..12) CardExpiryCheck(
                    value = null,
                    error = FieldErrorCode.INVALID_EXPIRY
                ) else CardExpiryCheck(
                    value = CardExpiry(
                        expirationMonth = month,
                        expirationYear = digits.drop(2).toInt()
                    ),
                    error = FieldErrorCode.NO_ERROR
                )
            }
        }
    }

    override suspend fun createVaultItem(createVaultItem: CreateVaultItem): CreateVaultResult {
        val now = System.currentTimeMillis()
        val item = when (createVaultItem) {
            is CreateVaultItem.Login -> {
                val errors = validateLogin(createVaultItem)
                if (errors.isNotEmpty()) return CreateVaultResult.InvalidFields(errors)
                VaultItem.VaultLogin(
                    id = 0,
                    title = createVaultItem.title,
                    createdAt = now,
                    updatedAt = now,
                    isFavorite = false,
                    categoryId = createVaultItem.categoryId,
                    login = createVaultItem.login,
                    password = createVaultItem.password,
                    url = createVaultItem.url
                )
            }

            is CreateVaultItem.BankCard -> {
                val checkCardExpiryResult = createVaultItem.cardExpiry?.let {
                    checkCardExpiry(it)
                } ?: CardExpiryCheck(
                    value = null,
                    error = FieldErrorCode.NO_ERROR
                )
                val cardNumberError =
                    validateField(VaultField.BANK_CARD_NUMBER, createVaultItem.cardNumber)
                val errors = buildMap {
                    if (cardNumberError != FieldErrorCode.NO_ERROR) put(
                        VaultField.BANK_CARD_NUMBER,
                        cardNumberError
                    )
                    if (checkCardExpiryResult.error != FieldErrorCode.NO_ERROR) put(
                        VaultField.BANK_CARD_EXPIRY,
                        checkCardExpiryResult.error
                    )
                }
                if (errors.isNotEmpty()) return CreateVaultResult.InvalidFields(errors)
                VaultItem.VaultBankCard(
                    id = 0,
                    title = createVaultItem.title,
                    createdAt = now,
                    updatedAt = now,
                    isFavorite = false,
                    categoryId = createVaultItem.categoryId,
                    cardholderName = createVaultItem.cardholderName,
                    cardNumber = createVaultItem.cardNumber,
                    cvv = createVaultItem.cvv,
                    cardExpiry = checkCardExpiryResult.value
                )
            }

            is CreateVaultItem.SecureNote -> {
                val errors = validateSecureNote(createVaultItem)
                if (errors.isNotEmpty()) return CreateVaultResult.InvalidFields(errors)
                VaultItem.VaultSecureNote(
                    id = 0,
                    title = createVaultItem.title,
                    createdAt = now,
                    updatedAt = now,
                    isFavorite = false,
                    categoryId = createVaultItem.categoryId,
                    note = createVaultItem.secret
                )
            }
        }
        return withContext(coroutineDispatcher) {
            try {
                CreateVaultResult.Saved(vaultRepository.createVaultItem(item))
            } catch (_: Exception) {

                CreateVaultResult.SavedFailed
            }
        }
    }

    override fun validateField(field: VaultField, value: String): FieldErrorCode {
        return when (field) {
            VaultField.BANK_CARD_EXPIRY -> checkCardExpiry(value).error
            else -> validateRequiredText(field, value)
        }

    }

    override fun getVaultSummaryItems(): Flow<List<VaultItemSummary>> {
        return vaultRepository
            .getVaultSummaryItems()
            .flowOn(coroutineDispatcher)
    }

    override suspend fun deleteVaultItem(id: Long) {
        withContext(coroutineDispatcher) {
            vaultRepository.deleteVaultItem(id)
        }
    }

    override fun observeVaultItem(id: Long): Flow<VaultItemDetails?> = vaultRepository.observeVaultItem(id)
}
