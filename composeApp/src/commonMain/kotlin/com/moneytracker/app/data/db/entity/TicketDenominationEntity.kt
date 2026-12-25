package com.moneytracker.app.data.db.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/** One face value of ticket (e.g. a "7 DT" or "9 DT" meal ticket) belonging to a TICKETS-type account. */
@Entity(
    tableName = "ticket_denominations",
    foreignKeys = [
        ForeignKey(
            entity = AccountEntity::class,
            parentColumns = ["id"],
            childColumns = ["accountId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("accountId")],
)
data class TicketDenominationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val accountId: Long,
    val faceValueMillimes: Long,
    val sortOrder: Int = 0,
)

/**
 * Some merchants only credit a reduced amount toward a bill (e.g. a 9 DT ticket worth 8.1 DT there).
 * Whether that applies varies place to place, so it's entered per-payment rather than stored on the ticket itself.
 */
fun applyTicketReduction(valueMillimes: Long, reductionPercent: Int): Long =
    valueMillimes * (100 - reductionPercent) / 100
