package com.moneytracker.app.data.db.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "transactions",
    foreignKeys = [
        ForeignKey(
            entity = AccountEntity::class,
            parentColumns = ["id"],
            childColumns = ["accountId"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.SET_NULL,
        ),
    ],
    indices = [Index("accountId"), Index("categoryId"), Index("timestamp")],
)
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val accountId: Long,
    val categoryId: Long?,
    val type: TransactionType,
    val paymentMethod: PaymentMethod,
    val amountMillimes: Long,
    val timestamp: Long,
    val note: String? = null,
    /** Only set when paid from a TICKETS-type account — amountMillimes is always ticketQuantity * the denomination's faceValueMillimes. */
    val ticketDenominationId: Long? = null,
    val ticketQuantity: Int? = null,
)
