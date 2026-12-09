package com.vgb3.kstore.presentation.ui.widgets.utils

import androidx.compose.runtime.Composable
import com.vgb3.kstore.domain.model.output.VaultRecordType
import com.vgb3.kstore.presentation.ui.widgets.RecordTypeStyle
import com.vgb3.kstore.presentation.ui.widgets.styleFor

@Composable
fun styleFor(type: VaultRecordType): RecordTypeStyle = when (type) {
    VaultRecordType.LOGIN -> styleFor("login")
    VaultRecordType.BANK_CARD -> styleFor("bank_card")
    VaultRecordType.SECURE_NOTE -> styleFor("secure_note")
}