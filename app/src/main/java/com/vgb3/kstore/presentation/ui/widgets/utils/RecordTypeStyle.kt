package com.vgb3.kstore.presentation.ui.widgets.utils

import androidx.annotation.StringRes
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.vgb3.kstore.R
import com.vgb3.kstore.domain.model.output.VaultRecordType
import com.vgb3.kstore.ui.theme.KStoreIcons
import com.vgb3.kstore.ui.theme.KStoreTheme

data class RecordTypeStyle(
    @StringRes val title: Int,
    @StringRes val subtitle: Int,
    val icon: ImageVector,
    val tint: Color,
    val container: Color
)

@Composable
fun styleFor(key: String): RecordTypeStyle {
    val c = KStoreTheme.colors
    val cs = MaterialTheme.colorScheme
    return when (key) {
        "login" -> RecordTypeStyle(
            R.string.type_login,
            R.string.type_login_sub,
            KStoreIcons.Login,
            c.login.tint,
            c.login.container
        )
        "bank_card" -> RecordTypeStyle(
            R.string.type_card,
            R.string.type_card_sub,
            KStoreIcons.BankCard,
            c.bankCard.tint,
            c.bankCard.container
        )
        "secure_note" -> RecordTypeStyle(
            R.string.type_note,
            R.string.type_note_sub,
            KStoreIcons.SecureNote,
            c.secureNote.tint,
            c.secureNote.container
        )
        else -> RecordTypeStyle(
            R.string.type_unknown,
            R.string.type_unknown_sub,
            KStoreIcons.UnknownNote,
            cs.onSurfaceVariant,
            cs.surfaceVariant
        )
    }
}

@Composable
fun styleFor(type: VaultRecordType): RecordTypeStyle = when (type) {
    VaultRecordType.LOGIN -> styleFor("login")
    VaultRecordType.BANK_CARD -> styleFor("bank_card")
    VaultRecordType.SECURE_NOTE -> styleFor("secure_note")
}