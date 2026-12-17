package com.vgb3.kstore.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.vgb3.kstore.KStoreApplication
import com.vgb3.kstore.domain.interactor.VaultInteractor
import com.vgb3.kstore.domain.model.CreateVaultResult
import com.vgb3.kstore.domain.model.FieldErrorCode
import com.vgb3.kstore.domain.model.input.CreateVaultItem
import com.vgb3.kstore.domain.usecase.GetCategoriesUseCase
import com.vgb3.kstore.presentation.utils.map.toUi
import com.vgb3.kstore.presentation.model.RecordForm
import com.vgb3.kstore.presentation.model.RecordFormUiState
import com.vgb3.kstore.presentation.model.VaultFormInputs
import com.vgb3.kstore.presentation.model.VaultFormUiState
import com.vgb3.kstore.presentation.model.toPreview
import com.vgb3.kstore.presentation.ui.model.RecordFormType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.getAndUpdate
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class VaultFormViewModel(
    private val vaultInteractor: VaultInteractor,
    recordType: RecordFormType,
    getCategories: GetCategoriesUseCase
) : ViewModel() {
    private val formState = MutableStateFlow<RecordForm?>(null)
    private val isSaving = MutableStateFlow(false)

    init {
        start(recordType)
    }

    val uiState = combine(
        formState,
        getCategories(),
        isSaving
    ) { draftFormFields, categories, saving ->
        val form = when (draftFormFields) {
            is RecordForm.Login -> RecordFormUiState.Login(draftFormFields)
            is RecordForm.BankCard -> RecordFormUiState.BankCard(
                draftFields = draftFormFields,
                preview = draftFormFields.toPreview(),
            )

            is RecordForm.SecureNote -> RecordFormUiState.SecureNote(draftFormFields)
            null -> null
        }
        VaultFormUiState(
            form = form,
            categories = categories.map { it.toUi() },
            isSaving = saving,
            canSave = !saving && form != null
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = VaultFormUiState()
    )

    private fun start(formType: RecordFormType) {
        when (formType) {
            RecordFormType.LOGIN -> formState.value = RecordForm.Login()
            RecordFormType.BANK_CARD -> formState.value = RecordForm.BankCard()
            RecordFormType.SECURE_NOTE -> formState.value = RecordForm.SecureNote()
        }
    }

    fun onInput(inputField: VaultFormInputs, fieldValue: String) {
        formState.update { currentFormState ->
            currentFormState?.let { state ->
                when (state) {
                    is RecordForm.Login -> {
                        val field = inputField as? VaultFormInputs.Login ?: return@update state
                        when (field) {
                            VaultFormInputs.Login.APP_NAME_INPUT -> state.copy(
                                appNameInputState = state.appNameInputState.copy(
                                    value = fieldValue
                                )
                            )

                            VaultFormInputs.Login.URL_INPUT -> state.copy(
                                urlInputState = state.urlInputState.copy(
                                    value = fieldValue
                                )
                            )

                            VaultFormInputs.Login.LOGIN_INPUT -> {
                                val error = vaultInteractor.validateField(
                                    state.loginInputState.field,
                                    fieldValue
                                )
                                state.copy(
                                    loginInputState = state.loginInputState.copy(
                                        value = fieldValue,
                                        error = error
                                    )
                                )
                            }

                            VaultFormInputs.Login.PASSWORD_INPUT -> {
                                val error = vaultInteractor.validateField(
                                    state.passwordInputState.field,
                                    fieldValue
                                )
                                state.copy(
                                    passwordInputState = state.passwordInputState.copy(
                                        value = fieldValue,
                                        error = error
                                    )
                                )
                            }
                        }
                    }

                    is RecordForm.BankCard -> {
                        val field = inputField as? VaultFormInputs.BankCard ?: return@update state
                        when (field) {
                            VaultFormInputs.BankCard.TITLE -> state.copy(
                                cardTitle = state.cardTitle.copy(
                                    value = fieldValue
                                )
                            )

                            VaultFormInputs.BankCard.NUMBER -> {
                                val cardNumber = fieldValue
                                    .filter(Char::isDigit)
                                    .take(16)
                                val error = vaultInteractor.validateField(
                                    state.cardNumber.field,
                                    cardNumber
                                )
                                state.copy(
                                    cardNumber = state.cardNumber.copy(
                                        value = cardNumber,
                                        error = error
                                    ),
                                )
                            }

                            VaultFormInputs.BankCard.EXPIRY -> {
                                val error = vaultInteractor.validateField(
                                    state.cardExpiry.field,
                                    fieldValue
                                )
                                state.copy(
                                    cardExpiry = state.cardExpiry.copy(
                                        value = fieldValue,
                                        error = error
                                    )
                                )
                            }

                            VaultFormInputs.BankCard.CVV -> state.copy(
                                cardCvv = state.cardCvv.copy(
                                    value = fieldValue
                                        .filter(Char::isDigit)
                                        .take(4)
                                )
                            )

                            VaultFormInputs.BankCard.HOLDER -> state.copy(
                                cardHolder = state.cardHolder.copy(
                                    value = fieldValue
                                )
                            )
                        }
                    }

                    is RecordForm.SecureNote -> {
                        val field = inputField as? VaultFormInputs.SecureNote ?: return@update state
                        when (field) {
                            VaultFormInputs.SecureNote.TITLE -> state.copy(
                                secureTitle = state.secureTitle.copy(
                                    value = fieldValue
                                )
                            )

                            VaultFormInputs.SecureNote.TEXT -> {
                                val error = vaultInteractor.validateField(
                                    state.secureText.field,
                                    fieldValue
                                )
                                state.copy(
                                    secureText = state.secureText.copy(
                                        value = fieldValue,
                                        error = error
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    fun onCategorySelected(categoryId: Long?) {
        formState.update { currentFormState ->
            currentFormState?.let { state ->
                when (state) {
                    is RecordForm.Login -> state.copy(selectedCategoryId = categoryId)
                    is RecordForm.BankCard -> state.copy(selectedCategoryId = categoryId)
                    is RecordForm.SecureNote -> state.copy(selectedCategoryId = categoryId)
                }
            }
        }
    }

    fun createVault(onSaved: () -> Unit) {
        if (isSaving.value) return
        val submittedForm = formState.value ?: return
        isSaving.value = true
        viewModelScope.launch {
            try {
                val result = when (submittedForm) {
                    is RecordForm.Login -> {
                        vaultInteractor.createVaultItem(
                            CreateVaultItem.Login(
                                title = submittedForm.appNameInputState.value,
                                url = submittedForm.urlInputState.value,
                                login = submittedForm.loginInputState.value,
                                password = submittedForm.passwordInputState.value,
                                categoryId = submittedForm.selectedCategoryId
                            )
                        )
                    }

                    is RecordForm.BankCard -> {
                        //val (month, year) = parseCardExpiry(submittedForm.cardExpiry) ?: return@launch
                        vaultInteractor.createVaultItem(
                            CreateVaultItem.BankCard(
                                title = submittedForm.cardTitle.value,
                                cardNumber = submittedForm.cardNumber.value,
                                cardholderName = submittedForm.cardHolder.value,
                                cardExpiry = submittedForm.cardExpiry.value,
                                //expirationMonth = month,
                                //expirationYear = year,
                                cvv = submittedForm.cardCvv.value,
                                categoryId = submittedForm.selectedCategoryId
                            )
                        )
                    }

                    is RecordForm.SecureNote -> {
                        vaultInteractor.createVaultItem(
                            CreateVaultItem.SecureNote(
                                title = submittedForm.secureTitle.value,
                                categoryId = submittedForm.selectedCategoryId,
                                secret = submittedForm.secureText.value
                            )
                        )
                    }
                }
                when (result) {
                    is CreateVaultResult.Saved -> {
                        //тут пока не понятно что делать со state в случае успеха
                        val previous = formState.getAndUpdate { current ->
                            if (current === submittedForm) null else current
                        }
                        if (previous === submittedForm) onSaved()
                    }

                    is CreateVaultResult.InvalidFields -> {
                        formState.update { current ->
                            if (current != submittedForm) return@update current
                            when (current) {
                                is RecordForm.SecureNote -> {
                                    current.copy(
                                        secureText = current.secureText.copy(
                                            error = result.errors[current.secureText.field]
                                                ?: FieldErrorCode.NO_ERROR
                                        ),
                                    )
                                }

                                is RecordForm.Login -> {
                                    current.copy(
                                        loginInputState = current.loginInputState.copy(
                                            error = result.errors[current.loginInputState.field]
                                                ?: FieldErrorCode.NO_ERROR
                                        ),
                                        passwordInputState = current.passwordInputState.copy(
                                            error = result.errors[current.passwordInputState.field]
                                                ?: FieldErrorCode.NO_ERROR
                                        )
                                    )
                                }

                                is RecordForm.BankCard -> {
                                    current.copy(
                                        cardNumber = current.cardNumber.copy(
                                            error = result.errors[current.cardNumber.field]
                                                ?: FieldErrorCode.NO_ERROR
                                        ),
                                        cardExpiry = current.cardExpiry.copy(
                                            error = result.errors[current.cardExpiry.field]
                                                ?: FieldErrorCode.NO_ERROR
                                        )
                                    )
                                }
                            }

                        }
                    }

                    is CreateVaultResult.SavedFailed -> {
                        //по идее этот тип будет отобржать какой-то тост на ui пользователя
                    }
                }
            } finally {
                isSaving.value = false
            }

        }
    }

    companion object {
        fun factory(recordType: RecordFormType): ViewModelProvider.Factory {
            return viewModelFactory {
                initializer {
                    val vaultInteractor =
                        (this[APPLICATION_KEY] as KStoreApplication).diContainer.provideVaultInteractor()
                    val getCategories =
                        (this[APPLICATION_KEY] as KStoreApplication).diContainer.provideGetCategoriesUseCase()
                    VaultFormViewModel(vaultInteractor, recordType, getCategories)
                }
            }
        }
    }
}