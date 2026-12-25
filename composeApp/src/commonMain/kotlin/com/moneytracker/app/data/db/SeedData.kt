package com.moneytracker.app.data.db

import com.moneytracker.app.data.db.entity.AccountColors
import com.moneytracker.app.data.db.entity.AccountEntity
import com.moneytracker.app.data.db.entity.AccountType
import com.moneytracker.app.data.db.entity.CategoryEntity

object SeedData {
    fun defaultAccounts() = listOf(
        AccountEntity(name = "Cash", type = AccountType.CASH, sortOrder = 0, colorHex = AccountColors.presets[1]),
        AccountEntity(name = "Bank 1", type = AccountType.BANK, sortOrder = 1, colorHex = AccountColors.presets[4]),
        AccountEntity(name = "Bank 2", type = AccountType.BANK, sortOrder = 2, colorHex = AccountColors.presets[6]),
        AccountEntity(name = "Tickets", type = AccountType.TICKETS, sortOrder = 3, colorHex = AccountColors.presets[3]),
    )

    fun defaultCategories() = listOf(
        CategoryEntity(name = "Food", icon = "restaurant", forIncome = false, forExpense = true, sortOrder = 0),
        CategoryEntity(name = "Transport", icon = "directions_car", forIncome = false, forExpense = true, sortOrder = 1),
        CategoryEntity(name = "Bills", icon = "receipt_long", forIncome = false, forExpense = true, sortOrder = 2),
        CategoryEntity(name = "Shopping", icon = "shopping_bag", forIncome = false, forExpense = true, sortOrder = 3),
        CategoryEntity(name = "Health", icon = "local_hospital", forIncome = false, forExpense = true, sortOrder = 4),
        CategoryEntity(name = "Entertainment", icon = "movie", forIncome = false, forExpense = true, sortOrder = 5),
        CategoryEntity(name = "Education", icon = "school", forIncome = false, forExpense = true, sortOrder = 6),
        CategoryEntity(name = "Rent", icon = "home", forIncome = false, forExpense = true, sortOrder = 7),
        CategoryEntity(name = "Salary", icon = "payments", forIncome = true, forExpense = false, sortOrder = 8),
        CategoryEntity(name = "Transfer", icon = "swap_horiz", forIncome = true, forExpense = true, sortOrder = 9, isSystemTransfer = true),
        CategoryEntity(name = "Other", icon = "more_horiz", forIncome = true, forExpense = true, sortOrder = 10),
    )
}
