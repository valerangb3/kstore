package com.vgb3.kstore.domain.model

sealed interface CreateVaultResult {
    data class Saved(val id: Long): CreateVaultResult
    data object SavedFailed: CreateVaultResult
    data class InvalidFields(val errors: Map<VaultField, FieldErrorCode>): CreateVaultResult
}