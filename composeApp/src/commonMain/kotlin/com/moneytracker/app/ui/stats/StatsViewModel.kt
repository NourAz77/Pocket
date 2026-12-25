package com.moneytracker.app.ui.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.moneytracker.app.data.db.entity.TransactionType
import com.moneytracker.app.data.repository.CategoryRepository
import com.moneytracker.app.data.repository.TransactionRepository
import com.moneytracker.app.ui.appContainer
import com.moneytracker.app.util.DateUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil
import kotlinx.datetime.minus
import kotlinx.datetime.plus

enum class StatsPeriod { DAY, WEEK, MONTH, CUSTOM }

data class CategorySlice(
    val categoryName: String,
    val iconKey: String,
    val amountMillimes: Long,
    val fraction: Float,
)

data class DayAmount(val date: LocalDate, val expenseMillimes: Long)

data class StatsUiState(
    val period: StatsPeriod = StatsPeriod.MONTH,
    val rangeStart: LocalDate = DateUtils.today(),
    val rangeEnd: LocalDate = DateUtils.today(),
    val rangeLabel: String = "",
    val totalIncomeMillimes: Long = 0,
    val totalExpenseMillimes: Long = 0,
    val categorySlices: List<CategorySlice> = emptyList(),
    val dailyBars: List<DayAmount> = emptyList(),
)

class StatsViewModel(
    transactionRepository: TransactionRepository,
    categoryRepository: CategoryRepository,
) : ViewModel() {

    private val period = MutableStateFlow(StatsPeriod.MONTH)
    private val anchorDate = MutableStateFlow(DateUtils.today())
    private val customRange = MutableStateFlow<Pair<LocalDate, LocalDate>?>(null)

    val uiState: StateFlow<StatsUiState> = combine(
        transactionRepository.transactions,
        categoryRepository.categories,
        period,
        anchorDate,
        customRange,
    ) { transactions, categories, period, anchor, custom ->
        val (rangeStart, rangeEnd) = computeRange(period, anchor, custom)
        val (start, end) = DateUtils.dateRangeMillis(rangeStart, rangeEnd)
        val transferCategoryIds = categories.filter { it.isSystemTransfer }.map { it.id }.toSet()
        // Transfers move your own money between your own accounts — they're not real income or spending,
        // so they're excluded here even though they still affect each account's balance elsewhere in the app.
        val inRange = transactions.filter { it.timestamp in start..end && it.categoryId !in transferCategoryIds }

        val totalIncome = inRange.filter { it.type == TransactionType.INCOME }.sumOf { it.amountMillimes }
        val totalExpense = inRange.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amountMillimes }

        val expenseByCategory = inRange
            .filter { it.type == TransactionType.EXPENSE }
            .groupBy { it.categoryId }
            .mapValues { (_, txs) -> txs.sumOf { it.amountMillimes } }
            .entries
            .sortedByDescending { it.value }

        // Cap at 8 slices (the categorical palette's fixed slot count) — any remainder
        // folds into "Other" rather than generating an extra hue.
        val maxSlices = 8
        val topEntries = expenseByCategory.take(maxSlices)
        val overflowAmount = expenseByCategory.drop(maxSlices).sumOf { it.value }

        val slices = topEntries.map { (categoryId, amount) ->
            val category = categories.find { it.id == categoryId }
            CategorySlice(
                categoryName = category?.name ?: "Other",
                iconKey = category?.icon ?: "more_horiz",
                amountMillimes = amount,
                fraction = if (totalExpense > 0) amount.toFloat() / totalExpense else 0f,
            )
        } + if (overflowAmount > 0) {
            listOf(
                CategorySlice(
                    categoryName = "Other",
                    iconKey = "more_horiz",
                    amountMillimes = overflowAmount,
                    fraction = if (totalExpense > 0) overflowAmount.toFloat() / totalExpense else 0f,
                ),
            )
        } else {
            emptyList()
        }

        val days = generateSequence(rangeStart) { it.plus(1, DateTimeUnit.DAY) }.takeWhile { it <= rangeEnd }
        val bars = days.toList().map { date ->
            val dayExpense = inRange
                .filter { it.type == TransactionType.EXPENSE && DateUtils.toLocalDate(it.timestamp) == date }
                .sumOf { it.amountMillimes }
            DayAmount(date, dayExpense)
        }

        StatsUiState(
            period = period,
            rangeStart = rangeStart,
            rangeEnd = rangeEnd,
            rangeLabel = when (period) {
                StatsPeriod.MONTH -> DateUtils.formatMonth(rangeStart)
                else -> DateUtils.formatDateRange(rangeStart, rangeEnd)
            },
            totalIncomeMillimes = totalIncome,
            totalExpenseMillimes = totalExpense,
            categorySlices = slices,
            dailyBars = bars,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), StatsUiState())

    private fun computeRange(period: StatsPeriod, anchor: LocalDate, custom: Pair<LocalDate, LocalDate>?): Pair<LocalDate, LocalDate> =
        when (period) {
            StatsPeriod.DAY -> anchor to anchor
            StatsPeriod.WEEK -> {
                val start = DateUtils.startOfWeek(anchor)
                start to start.plus(6, DateTimeUnit.DAY)
            }
            StatsPeriod.MONTH -> {
                DateUtils.firstDayOfMonth(anchor) to DateUtils.lastDayOfMonth(anchor)
            }
            StatsPeriod.CUSTOM -> custom ?: (anchor to anchor)
        }

    fun setPeriod(newPeriod: StatsPeriod) {
        period.update { newPeriod }
    }

    fun setCustomRange(start: LocalDate, end: LocalDate) {
        val ordered = if (end < start) start to start else start to end
        customRange.update { ordered }
        period.update { StatsPeriod.CUSTOM }
    }

    fun previous() {
        when (period.value) {
            StatsPeriod.DAY -> anchorDate.update { it.minus(1, DateTimeUnit.DAY) }
            StatsPeriod.WEEK -> anchorDate.update { it.minus(1, DateTimeUnit.WEEK) }
            StatsPeriod.MONTH -> anchorDate.update { it.minus(1, DateTimeUnit.MONTH) }
            StatsPeriod.CUSTOM -> shiftCustomRange(-1)
        }
    }

    fun next() {
        when (period.value) {
            StatsPeriod.DAY -> anchorDate.update { it.plus(1, DateTimeUnit.DAY) }
            StatsPeriod.WEEK -> anchorDate.update { it.plus(1, DateTimeUnit.WEEK) }
            StatsPeriod.MONTH -> anchorDate.update { it.plus(1, DateTimeUnit.MONTH) }
            StatsPeriod.CUSTOM -> shiftCustomRange(1)
        }
    }

    private fun shiftCustomRange(direction: Int) {
        val (start, end) = customRange.value ?: return
        val lengthDays = start.daysUntil(end) + 1
        val shift = lengthDays * direction
        customRange.update { start.plus(shift, DateTimeUnit.DAY) to end.plus(shift, DateTimeUnit.DAY) }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = appContainer()
                StatsViewModel(app.transactionRepository, app.categoryRepository)
            }
        }
    }
}
