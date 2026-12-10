package com.vgb3.kstore.presentation.utils

private val titleWhiteSpace = Regex("""\s+""")

internal fun initialsForTitle(title: String) =
    title
        .split(titleWhiteSpace)
        .mapNotNull { word -> word.firstOrNull { it.isLetter() } }
        .take(2)
        .joinToString(separator = "") { it.uppercaseChar().toString() }