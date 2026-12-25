package com.moneytracker.app.data.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Draft, hypothetical transactions used by the Planning screen only.
 * Intentionally has no foreign keys into the real ledger and is never
 * read by any balance calculation outside the Planning feature.
 */
@Entity(tableName = "planned_transactions")
data class PlannedTransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val accountId: Long,
    val categoryId: Long?,
    val type: TransactionType,
    val paymentMethod: PaymentMethod,
    val amountMillimes: Long,
    val timestamp: Long,
    val note: String? = null,
)
