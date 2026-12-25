package com.vgb3.kstore.presentation.utils

import com.vgb3.kstore.domain.model.CardExpiry
import java.text.DateFormat
import java.util.Locale

private val titleWhiteSpace = Regex("""\s+""")

internal fun initialsForTitle(title: String) =
    title
        .split(titleWhiteSpace)
        .mapNotNull { word -> word.firstOrNull { it.isLetter() } }
        .take(2)
        .joinToString(separator = "") { it.uppercaseChar().toString() }

internal fun formatCardNumber(value: String, masked: Boolean): String {
    val digits = value.filter(Char::isDigit)
    val text = if (masked) "•".repeat(digits.length) else digits
    return text.chunked(4).joinToString(" ")
}

internal fun formatDateTime(timeStamp: Long): String {
    val formatter = DateFormat.getDateTimeInstance(
        DateFormat.MEDIUM,
        DateFormat.SHORT
    )
    return formatter.format(timeStamp)
}

internal fun CardExpiry.formatExpiry(): String = "%02d/%02d"
    .format(Locale.ROOT, expirationMonth, expirationYear)