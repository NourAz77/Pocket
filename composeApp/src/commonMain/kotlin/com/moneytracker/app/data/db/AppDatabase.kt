package com.moneytracker.app.data.db

import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.RoomDatabaseConstructor
import androidx.room.TypeConverters
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.moneytracker.app.data.db.dao.AccountDao
import com.moneytracker.app.data.db.dao.CategoryDao
import com.moneytracker.app.data.db.dao.PlannedTransactionDao
import com.moneytracker.app.data.db.dao.TicketDenominationDao
import com.moneytracker.app.data.db.dao.TransactionDao
import com.moneytracker.app.data.db.entity.AccountEntity
import com.moneytracker.app.data.db.entity.CategoryEntity
import com.moneytracker.app.data.db.entity.PlannedTransactionEntity
import com.moneytracker.app.data.db.entity.TicketDenominationEntity
import com.moneytracker.app.data.db.entity.TransactionEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO

const val DATABASE_FILE_NAME = "money_tracker.db"

@Database(
    entities = [
        AccountEntity::class,
        CategoryEntity::class,
        TransactionEntity::class,
        PlannedTransactionEntity::class,
        TicketDenominationEntity::class,
    ],
    version = 4,
    exportSchema = true,
)
@TypeConverters(Converters::class)
@ConstructedBy(AppDatabaseConstructor::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun accountDao(): AccountDao
    abstract fun categoryDao(): CategoryDao
    abstract fun transactionDao(): TransactionDao
    abstract fun plannedTransactionDao(): PlannedTransactionDao
    abstract fun ticketDenominationDao(): TicketDenominationDao
}

/** Implemented by Room's code generator for each platform. */
@Suppress("KotlinNoActualForExpect")
expect object AppDatabaseConstructor : RoomDatabaseConstructor<AppDatabase> {
    override fun initialize(): AppDatabase
}

/** Finishes a platform-specific builder the same way on every platform. */
fun RoomDatabase.Builder<AppDatabase>.buildAppDatabase(): AppDatabase =
    setDriver(BundledSQLiteDriver())
        .setQueryCoroutineContext(Dispatchers.IO)
        .build()
