package com.vgb3.kstore.domain.model

sealed interface CreateVaultResult {
    sealed interface Save: CreateVaultResult
    data class Success(val id: Long): Save
    data object Failure: Save
    data class InvalidFields(val errors: Map<VaultField, FieldErrorCode>): CreateVaultResult
}