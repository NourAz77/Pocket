package com.moneytracker.app.data.db.entity

enum class AccountType { CASH, BANK, TICKETS }

enum class TransactionType { INCOME, EXPENSE }

enum class PaymentMethod { CASH, ONLINE, TICKETS }

fun AccountType.defaultPaymentMethod(): PaymentMethod = when (this) {
    AccountType.CASH -> PaymentMethod.CASH
    AccountType.BANK -> PaymentMethod.ONLINE
    AccountType.TICKETS -> PaymentMethod.TICKETS
}
