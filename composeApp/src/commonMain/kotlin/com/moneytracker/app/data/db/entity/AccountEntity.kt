package com.moneytracker.app.data.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "accounts")
data class AccountEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val type: AccountType,
    val initialBalanceMillimes: Long = 0,
    val sortOrder: Int = 0,
    val colorHex: String = AccountColors.default,
)

/** Fixed preset swatches for account color-coding — no free-form color picker, per the "keep it simple" brief. */
object AccountColors {
    val presets = listOf(
        "#A374FF", // purple (default)
        "#4CD787", // green
        "#FF6B6B", // red
        "#FFB86B", // amber
        "#3987E5", // blue
        "#D55181", // magenta
        "#199E70", // teal
        "#D95926", // orange
    )
    val default: String = presets[0]
}
