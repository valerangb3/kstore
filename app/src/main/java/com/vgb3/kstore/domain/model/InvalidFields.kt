package com.vgb3.kstore.domain.model

data class InvalidFields(
    val errors: Map<VaultField, FieldErrorCode>
)
