package com.moneytracker.app.data.repository

import androidx.room.immediateTransaction
import androidx.room.useWriterConnection
import com.moneytracker.app.data.db.AppDatabase
import com.moneytracker.app.data.db.entity.AccountEntity
import com.moneytracker.app.data.db.entity.AccountType
import com.moneytracker.app.data.db.entity.CategoryEntity
import com.moneytracker.app.data.db.entity.PaymentMethod
import com.moneytracker.app.data.db.entity.PlannedTransactionEntity
import com.moneytracker.app.data.db.entity.TicketDenominationEntity
import com.moneytracker.app.data.db.entity.TransactionEntity
import com.moneytracker.app.data.db.entity.TransactionType
import com.moneytracker.app.util.DateUtils
import kotlinx.coroutines.flow.first
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.boolean
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.int
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.long
import kotlinx.serialization.json.put

private const val BACKUP_FORMAT_VERSION = 1

/** Full-database JSON backup/restore — used by Settings > Data (export/import). */
class BackupRepository(private val database: AppDatabase) {
    private val accountDao = database.accountDao()
    private val categoryDao = database.categoryDao()
    private val transactionDao = database.transactionDao()
    private val ticketDenominationDao = database.ticketDenominationDao()
    private val plannedTransactionDao = database.plannedTransactionDao()

    suspend fun exportJson(): String {
        val root = buildJsonObject {
            put("backupVersion", BACKUP_FORMAT_VERSION)
            put("exportedAt", DateUtils.nowMillis())

            put(
                "accounts",
                accountDao.getAll().first().toJsonArray { a ->
                    put("id", a.id)
                    put("name", a.name)
                    put("type", a.type.name)
                    put("initialBalanceMillimes", a.initialBalanceMillimes)
                    put("sortOrder", a.sortOrder)
                    put("colorHex", a.colorHex)
                },
            )

            put(
                "categories",
                categoryDao.getAll().first().toJsonArray { c ->
                    put("id", c.id)
                    put("name", c.name)
                    put("icon", c.icon)
                    put("forIncome", c.forIncome)
                    put("forExpense", c.forExpense)
                    put("sortOrder", c.sortOrder)
                    put("isSystemTransfer", c.isSystemTransfer)
                },
            )

            put(
                "ticketDenominations",
                ticketDenominationDao.getAll().first().toJsonArray { d ->
                    put("id", d.id)
                    put("accountId", d.accountId)
                    put("faceValueMillimes", d.faceValueMillimes)
                    put("sortOrder", d.sortOrder)
                },
            )

            put(
                "transactions",
                transactionDao.getAll().first().toJsonArray { t ->
                    put("id", t.id)
                    put("accountId", t.accountId)
                    put("categoryId", t.categoryId)
                    put("type", t.type.name)
                    put("paymentMethod", t.paymentMethod.name)
                    put("amountMillimes", t.amountMillimes)
                    put("timestamp", t.timestamp)
                    put("note", t.note)
                    put("ticketDenominationId", t.ticketDenominationId)
                    put("ticketQuantity", t.ticketQuantity)
                },
            )

            put(
                "plannedTransactions",
                plannedTransactionDao.getAll().first().toJsonArray { p ->
                    put("id", p.id)
                    put("accountId", p.accountId)
                    put("categoryId", p.categoryId)
                    put("type", p.type.name)
                    put("paymentMethod", p.paymentMethod.name)
                    put("amountMillimes", p.amountMillimes)
                    put("timestamp", p.timestamp)
                    put("note", p.note)
                },
            )
        }
        return root.toString()
    }

    suspend fun importJson(json: String) {
        val root = Json.parseToJsonElement(json).jsonObject
        val backupVersion = root["backupVersion"]?.jsonPrimitive?.intOrNull ?: 1
        require(backupVersion <= BACKUP_FORMAT_VERSION) { "This backup was made by a newer version of the app." }

        val accounts = root.requireArray("accounts").mapObjects { o ->
            AccountEntity(
                id = o.long("id"),
                name = o.string("name"),
                type = AccountType.valueOf(o.string("type")),
                initialBalanceMillimes = o.long("initialBalanceMillimes"),
                sortOrder = o.int("sortOrder"),
                colorHex = o.string("colorHex"),
            )
        }

        val categories = root.requireArray("categories").mapObjects { o ->
            CategoryEntity(
                id = o.long("id"),
                name = o.string("name"),
                icon = o.string("icon"),
                forIncome = o.boolean("forIncome"),
                forExpense = o.boolean("forExpense"),
                sortOrder = o.int("sortOrder"),
                isSystemTransfer = o.optPrimitive("isSystemTransfer")?.booleanOrNull ?: false,
            )
        }

        val denominations = root.optArray("ticketDenominations")?.mapObjects { o ->
            TicketDenominationEntity(
                id = o.long("id"),
                accountId = o.long("accountId"),
                faceValueMillimes = o.long("faceValueMillimes"),
                sortOrder = o.int("sortOrder"),
            )
        } ?: emptyList()

        val transactions = root.requireArray("transactions").mapObjects { o ->
            TransactionEntity(
                id = o.long("id"),
                accountId = o.long("accountId"),
                categoryId = o.optPrimitive("categoryId")?.long,
                type = TransactionType.valueOf(o.string("type")),
                paymentMethod = PaymentMethod.valueOf(o.string("paymentMethod")),
                amountMillimes = o.long("amountMillimes"),
                timestamp = o.long("timestamp"),
                note = o.optPrimitive("note")?.content,
                ticketDenominationId = o.optPrimitive("ticketDenominationId")?.long,
                ticketQuantity = o.optPrimitive("ticketQuantity")?.int,
            )
        }

        val plannedTransactions = root.optArray("plannedTransactions")?.mapObjects { o ->
            PlannedTransactionEntity(
                id = o.long("id"),
                accountId = o.long("accountId"),
                categoryId = o.optPrimitive("categoryId")?.long,
                type = TransactionType.valueOf(o.string("type")),
                paymentMethod = PaymentMethod.valueOf(o.string("paymentMethod")),
                amountMillimes = o.long("amountMillimes"),
                timestamp = o.long("timestamp"),
                note = o.optPrimitive("note")?.content,
            )
        } ?: emptyList()

        database.useWriterConnection { transactor ->
            transactor.immediateTransaction {
                // Children before parents, to satisfy foreign-key constraints while clearing.
                transactionDao.deleteAll()
                plannedTransactionDao.clearAll()
                ticketDenominationDao.deleteAll()
                categoryDao.deleteAll()
                accountDao.deleteAll()

                // Parents before children, restoring the original ids so relationships stay intact.
                accountDao.insertAll(accounts)
                categoryDao.insertAll(categories)
                ticketDenominationDao.insertAll(denominations)
                transactionDao.insertAll(transactions)
                plannedTransactionDao.insertAll(plannedTransactions)
            }
        }
    }
}

private fun <T> List<T>.toJsonArray(fields: kotlinx.serialization.json.JsonObjectBuilder.(T) -> Unit): JsonArray =
    buildJsonArray { forEach { item -> add(buildJsonObject { fields(item) }) } }

private fun JsonObject.requireArray(key: String): JsonArray =
    this[key]?.jsonArray ?: throw IllegalArgumentException("Backup is missing \"$key\"")

private fun JsonObject.optArray(key: String): JsonArray? =
    this[key]?.takeUnless { it is JsonNull }?.jsonArray

private fun <T> JsonArray.mapObjects(transform: (JsonObject) -> T): List<T> = map { transform(it.jsonObject) }

private fun JsonObject.field(key: String): JsonElement =
    this[key] ?: throw IllegalArgumentException("Backup entry is missing \"$key\"")

private fun JsonObject.long(key: String): Long = field(key).jsonPrimitive.long
private fun JsonObject.int(key: String): Int = field(key).jsonPrimitive.int
private fun JsonObject.boolean(key: String): Boolean = field(key).jsonPrimitive.boolean
private fun JsonObject.string(key: String): String = field(key).jsonPrimitive.content

/** Null when the key is absent or holds JSON null. */
private fun JsonObject.optPrimitive(key: String): JsonPrimitive? =
    this[key]?.takeUnless { it is JsonNull }?.jsonPrimitive
