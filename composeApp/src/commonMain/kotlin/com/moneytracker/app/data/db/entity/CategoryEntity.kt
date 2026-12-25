package com.moneytracker.app.data.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val icon: String,
    val forIncome: Boolean,
    val forExpense: Boolean,
    val sortOrder: Int = 0,
    /** True only for the seeded "Transfer" category — lets Stats reliably exclude transfers even if renamed. */
    val isSystemTransfer: Boolean = false,
)
