package com.moneytracker.app.ui.components

import androidx.compose.ui.graphics.Color
import com.moneytracker.app.data.db.entity.AccountColors

/** Parses "#RRGGBB" or "#AARRGGBB", falling back to the default account color. */
fun parseAccountColor(hex: String): Color =
    parseHexColor(hex) ?: parseHexColor(AccountColors.default) ?: Color.Magenta

private fun parseHexColor(hex: String): Color? {
    val digits = hex.removePrefix("#")
    val argb = when (digits.length) {
        6 -> digits.toLongOrNull(16)?.or(0xFF000000L)
        8 -> digits.toLongOrNull(16)
        else -> null
    } ?: return null
    return Color(argb.toInt())
}
