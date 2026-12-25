package com.moneytracker.app.ui.components

import com.moneytracker.app.data.db.entity.AccountColors
import com.moneytracker.app.data.db.entity.AccountEntity
import com.moneytracker.app.data.db.entity.CategoryEntity
import com.moneytracker.app.data.db.entity.PaymentMethod
import com.moneytracker.app.data.db.entity.TransactionEntity
import com.moneytracker.app.data.db.entity.TransactionType

data class TransactionUi(
    val id: Long,
    val accountId: Long,
    val categoryId: Long?,
    val categoryIconKey: String,
    val categoryName: String,
    val accountName: String,
    val accountColorHex: String,
    val paymentMethod: PaymentMethod,
    val type: TransactionType,
    val amountMillimes: Long,
    val timestamp: Long,
    val note: String?,
)

fun TransactionEntity.toUi(categories: List<CategoryEntity>, accounts: List<AccountEntity>): TransactionUi {
    val category = categories.find { it.id == categoryId }
    val account = accounts.find { it.id == accountId }
    return TransactionUi(
        id = id,
        accountId = accountId,
        categoryId = categoryId,
        categoryIconKey = category?.icon ?: "more_horiz",
        categoryName = category?.name ?: "Other",
        accountName = account?.name ?: "—",
        accountColorHex = account?.colorHex ?: AccountColors.default,
        paymentMethod = paymentMethod,
        type = type,
        amountMillimes = amountMillimes,
        timestamp = timestamp,
        note = note,
    )
}

fun List<TransactionEntity>.toUiList(categories: List<CategoryEntity>, accounts: List<AccountEntity>): List<TransactionUi> =
    map { it.toUi(categories, accounts) }
