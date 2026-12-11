package com.morozco.presentation.common

private val Whitespace = Regex("\\s+")

/** Trimmed, with inner whitespace collapsed; null when nothing is left to search for. */
internal fun normalizeSearchQuery(query: String): String? =
    query.trim().replace(Whitespace, " ").takeIf { it.isNotEmpty() }
